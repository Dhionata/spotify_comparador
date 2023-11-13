import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.util.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import kotlin.system.exitProcess

@Serializable
data class SpotifyTokenResponse(
    val access_token: String, val token_type: String, val expires_in: Int
)

@OptIn(InternalAPI::class)
suspend fun main() {

    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json()
        }
    }

    val clientId = "REDACTED_SPOTIFY_CLIENT_ID_00000" // Substitua pelo seu Client ID
    val clientSecret = "REDACTED_SPOTIFY_CLIENT_SECRET_0" // Substitua pelo seu Client Secret

    val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
        header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
        header(HttpHeaders.Authorization, "Basic ${"$clientId:$clientSecret".encodeBase64()}")
        body = listOf(
            "grant_type" to "client_credentials"
        ).formUrlEncode()
    }

    val token = tokenResponse.body<SpotifyTokenResponse>().access_token

    var url: String
    var playlistId: String
    var response: HttpResponse

    do {
        url = JOptionPane.showInputDialog("Insira a URL da playlist")

        if (url.isBlank()) {
            exitProcess(2)
        }

        playlistId = url.split("/").last() // Extrai a ID da playlist da URL

        response = client.get("https://api.spotify.com/v1/playlists/$playlistId/tracks") {
            headers {
                append("Authorization", "Bearer $token")
            }
        }

        if (response.status == HttpStatusCode.NotFound) {
            JOptionPane.showMessageDialog(
                null, "A playlist não foi encontrada. Por favor, verifique a URL e tente novamente."
            )
        }
    } while (response.status == HttpStatusCode.NotFound)


    val responseBody = response.body<String>()
    val json = responseBody.let { Json.parseToJsonElement(it).jsonObject }
    val tracksElement = json["tracks"]?.jsonObject

    if (tracksElement == null) {
        throw RuntimeException("tracksElement is \n$tracksElement")
    }

    if (tracksElement["items"] == null) {
        throw RuntimeException("tracksElement[items] is \n${tracksElement["items"]}")
    }

    val items = (tracksElement["items"] ?: return).jsonArray

    val songNames = mutableListOf<String>()
    songNames += items.mapNotNull { item ->
        val track = item.jsonObject["track"]!!.jsonObject
        val name = track["name"]!!.jsonPrimitive.content
        name
    }

    //o segundo next vem com "items" e cada item tem "track"  que tem "name"
    var next = (tracksElement["next"] ?: return).jsonPrimitive.content

    do {
        val nextResponse = client.get(next) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
        val responseBodyNext = nextResponse.body<String>()
        val jsonNext = responseBodyNext.let { Json.parseToJsonElement(it).jsonObject }

        val itemsElement = jsonNext["items"]?.jsonArray

        if (itemsElement == null) {
            System.err.println("No items found in the itemsElement\n$itemsElement")
            return
        }

        val itens = itemsElement.jsonArray

        songNames += itens.mapNotNull { item ->
            val track = item.jsonObject["track"]!!.jsonObject
            val name = track["name"]!!.jsonPrimitive.content
            println("Música spotify adicionada: $name")
            name
        }

        next = jsonNext["next"]?.jsonPrimitive?.content.toString()
    } while (next != "null")

    val fileChooser = JFileChooser().apply {
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        showOpenDialog(null)
    }

    val directoryPath = fileChooser.selectedFile.absolutePath

    val root = File(directoryPath)

    val files = root.walk().filter { file ->
        file.isFile && file.extension == "flac" || file.extension == "mp3"
    }.toList()

    val trimmedSongNames = songNames.map { it.trim() } // Evitar operações desnecessárias

    val fileTitles = files.associateWith { file ->
        val audioFile = AudioFileIO.read(file)
        val tag = audioFile.tag
        tag.getFirst(FieldKey.TITLE).trim() // Usar a tag TITLE do arquivo de áudio
    }.values.toList()

    val options = arrayOf("Levenshtein", "Damerau-Levenshtein", "Jaccard")
    val choice = JOptionPane.showOptionDialog(
        null,
        "Escolha um método de similaridade.",
        "Escolha de Similaridade",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]
    )

    val matchedSongs = when (choice) {
        0 -> processSongs(trimmedSongNames, fileTitles) { s1, s2 ->
            LevenshteinDistance.getDefaultInstance().apply(s1, s2).toDouble()
        }.let {
            confirmMatches(
                it, 5.0
            )
        }

        1 -> processSongs(trimmedSongNames, fileTitles) { s1, s2 ->
            DamerauLevenshtein().compute(s1, s2).toDouble()
        }.let {
            confirmMatches(
                it, 5.0
            )
        }

        2 -> processSongs(trimmedSongNames, fileTitles) { s1, s2 ->
            JaccardDistance().apply(s1, s2)
        }.let {
            confirmMatches(
                it, 0.5
            )
        }

        else -> {
            listOf()
        }
    }

    val unmatchedSongs = trimmedSongNames.filter { it !in matchedSongs }
    File("unmatched_songs.txt").writeText(unmatchedSongs.joinToString("\n"))
}

fun confirmMatches(
    matches: List<Triple<String, String, Double>>, thresholdDistance: Double
): List<String> {
    println("confirmMatches foi chamado")
    val confirmedSongs = mutableListOf<String>()
    val totalSongs = matches.size

    matches.forEachIndexed { index, (song, title, distance) ->
        println("\nsong: $song\ntitle: $title\ndistance: $distance")
        val isPerfectMatch = distance == 0.0
        println("isPerfectMatch: $isPerfectMatch")
        val isMatch = distance <= thresholdDistance
        println("isMatch: $isMatch")
        if ((isPerfectMatch || isMatch) && song !in confirmedSongs) {
            val currentSongNumber = index + 1
            val remainingSongs = totalSongs - currentSongNumber
            val dialogResult = if (isPerfectMatch) {
                JOptionPane.YES_OPTION
            } else {
                JOptionPane.showConfirmDialog(
                    null,
                    "Possible match for song\n\'$song\'\nis file\n\'${title}\'\nwith a similarity of\n$distance\nDo you agree?",
                    "Song $currentSongNumber/$totalSongs/$remainingSongs",
                    JOptionPane.YES_NO_OPTION
                )
            }
            println("dialogResult: $dialogResult")
            if (dialogResult == JOptionPane.YES_OPTION) {
                confirmedSongs.add(song)
            } else if (dialogResult != JOptionPane.NO_OPTION) {
                exitProcess(74)
            }
        }
    }

    return confirmedSongs
}

suspend fun processSongs(
    trimmedSongNames: List<String>, fileTitles: List<String>, distanceFunction: (String, String) -> Double
) = runBlocking {
    println(distanceFunction.javaClass)
    val commonTitles = trimmedSongNames.filter { songName ->
        fileTitles.any { title -> title.equals(songName, ignoreCase = true) }
    }
    val filteredSongNames = trimmedSongNames.filterNot { it in commonTitles }
    val filteredFileTitles = fileTitles.filterNot { it in commonTitles }
    val totalSongs = filteredSongNames.size
    var currentSongNumber = 0

    val cache = mutableMapOf<Pair<String, String>, Double>() // Caching

    filteredSongNames.map { songName ->
        async {
            currentSongNumber++
            val remainingSongs = totalSongs - currentSongNumber

            println("\nProcessing song $currentSongNumber of $totalSongs: $songName\nleft: $remainingSongs") // Log

            val distances = DoubleArray(filteredFileTitles.size) // Evitar a criação de objetos desnecessários

            filteredFileTitles.mapIndexed { titlesIndex, title ->
                val key = Pair(songName, title).also { println(it) }
                val dist = cache[key] ?: distanceFunction(songName, title).also { cache[key] = it } // Caching

                distances[titlesIndex] = dist.also { println("Distance = [$it]\n") }
            }
            val distanceIndex = distances.indices.minBy {
                distances[it]
            }.also {
                println(
                    "\nBest Distance for \"$songName\" is \"${filteredFileTitles[it]}\" with ${distances[it]} distance.\n"
                )
            }

            Triple(
                songName, filteredFileTitles[distanceIndex], distances[distanceIndex]
            )

        }
    }.awaitAll()
}
