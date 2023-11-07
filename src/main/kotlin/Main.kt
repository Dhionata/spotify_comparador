import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.util.*
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.apache.commons.text.similarity.LevenshteinDistance
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import java.util.concurrent.Executors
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

    var url: String?
    var playlistId: String?
    var response: HttpResponse?

    do {
        url = JOptionPane.showInputDialog("Insira a URL da playlist")

        if (url.isNullOrEmpty()) {
            exitProcess(0)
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
    } while (response?.status == HttpStatusCode.NotFound)


    val responseBody = response?.body<String>()
    val json = responseBody.let { Json.parseToJsonElement(it!!).jsonObject }
    val tracksElement = json["tracks"]?.jsonObject

    if (tracksElement == null) {
        throw RuntimeException("tracksElement is null\n$tracksElement")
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
            println("Música adicionada: $name")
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
        file.isFile && file.extension == "flac"
    }.toList()
    val options = arrayOf("Levenshtein", "Jaccard")
    val choice = JOptionPane.showOptionDialog(
        null,
        "Escolha um método de similaridade",
        "Escolha de Similaridade",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.INFORMATION_MESSAGE,
        null,
        options,
        options[0]
    )

    val unmatchedSongs = when (choice) {
        0 -> levenshteinDistance(songNames, files).also { confirmMatches(it, 5.0f, false) }
        1 -> jaccardSimilarityFunction(songNames, files).also { confirmMatches(it, 0.5f, true) }
        else -> {
            listOf()
        }
    }

    File("unmatched_songs.txt").writeText(unmatchedSongs.joinToString("\n"))
}

fun confirmMatches(
    matches: List<Pair<String, Pair<File, Float>?>>, similarityThreshold: Float, maximizeSimilarity: Boolean
): List<String> {
    val confirmedSongs = mutableListOf<String>()
    val totalSongs = matches.size

    matches.forEachIndexed { index, (song, match) ->
        match?.let { (file, similarity) ->
            val isPerfectMatch = if (maximizeSimilarity) similarity == 1.0f else similarity == 0.0f
            val isMatch =
                if (maximizeSimilarity) similarity >= similarityThreshold else similarity <= similarityThreshold
            if ((isPerfectMatch || isMatch) && !confirmedSongs.contains(song)) {
                val currentSongNumber = index + 1
                val remainingSongs = totalSongs - currentSongNumber
                val dialogResult = if (isPerfectMatch) {
                    confirmedSongs.add(song)
                    JOptionPane.YES_OPTION
                } else {
                    JOptionPane.showConfirmDialog(
                        null,
                        "Possible match for song\n$song\nis file\n${file.nameWithoutExtension}\nwith a similarity of\n$similarity\nDo you agree?",
                        "Song $currentSongNumber/$totalSongs/$remainingSongs",
                        JOptionPane.YES_NO_OPTION
                    )
                }
                if (dialogResult == JOptionPane.YES_OPTION) {
                    confirmedSongs.add(song)
                }
            }
        }
    }
    return confirmedSongs
}

suspend fun jaccardSimilarityFunction(
    songNames: MutableList<String>, files: List<File>
): List<Pair<String, Pair<File, Float>?>> = runBlocking {
    val matchedSongs = mutableListOf<String>()
    val totalSongs = songNames.size
    var currentSongNumber = 0

    val trimmedSongNames = songNames.map { it.trim() }.toMutableList() // Evitar operações desnecessárias
    val cache = mutableMapOf<Pair<String, String>, Float>() // Caching

    val fileTitles = files.associateWith { file ->
        val audioFile = AudioFileIO.read(file)
        val tag = audioFile.tag
        tag.getFirst(FieldKey.TITLE).trim() // Usar a tag TITLE do arquivo de áudio
    }

    trimmedSongNames.map { song ->
        async {
            currentSongNumber++
            val remainingSongs = totalSongs - currentSongNumber
            println("Processing song $currentSongNumber of $totalSongs: $song\nleft: $remainingSongs") // Log
            val similarities = FloatArray(files.size) // Evitar a criação de objetos desnecessários
            files.mapIndexed { fileIndex, file ->
                val title = fileTitles[file] ?: ""
                val key = Pair(song, title)
                val similarity = if (song.equals(title, ignoreCase = true)) {
                    matchedSongs.add(song)
                    1.0f
                } else {
                    cache[key] ?: jaccardSimilarity(song, title).also { cache[key] = it } // Caching
                }
                similarities[fileIndex] = similarity
            }
            val maxSimilarityIndex = similarities.indices.maxByOrNull { similarities[it] }
            Pair(
                song, if (maxSimilarityIndex != null) Pair(
                    files[maxSimilarityIndex], similarities[maxSimilarityIndex]
                ) else null
            )
        }
    }.awaitAll()
}

suspend fun levenshteinDistance(
    songNames: MutableList<String>, files: List<File>
): List<Pair<String, Pair<File, Float>?>> = runBlocking {
    val matchedSongs = mutableListOf<String>()
    val totalSongs = songNames.size
    var currentSongNumber = 0

    val trimmedSongNames = songNames.map { it.trim() }.toMutableList() // Evitar operações desnecessárias
    val cache = mutableMapOf<Pair<String, String>, Int>() // Caching

    val fileTitles = files.associateWith { file ->
        val audioFile = AudioFileIO.read(file)
        val tag = audioFile.tag
        tag.getFirst(FieldKey.TITLE).trim() // Usar a tag TITLE do arquivo de áudio
    }

    val executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors())

    trimmedSongNames.map { song ->
        async(executor.asCoroutineDispatcher()) {
            currentSongNumber++
            val remainingSongs = totalSongs - currentSongNumber
            println("Processing song $currentSongNumber of $totalSongs: $song\nleft: $remainingSongs") // Log
            val distances = IntArray(files.size) // Evitar a criação de objetos desnecessários
            files.mapIndexed { fileIndex, file ->
                val title = fileTitles[file] ?: ""
                val key = Pair(song, title)
                val dist = if (song.equals(title, ignoreCase = true)) {
                    matchedSongs.add(song)
                    0
                } else {
                    cache[key] ?: LevenshteinDistance().apply(song, title).also { cache[key] = it } // Caching
                }
                distances[fileIndex] = dist
            }
            val minDistanceIndex = distances.indices.minByOrNull { distances[it] }
            Pair(
                song, if (minDistanceIndex != null) Pair(
                    files[minDistanceIndex], distances[minDistanceIndex].toFloat()
                ) else null
            )
        }
    }.awaitAll()
}

// Similaridade de Jaccard
fun jaccardSimilarity(str1: String, str2: String): Float {
    val set1 = str1.toSet()
    val set2 = str2.toSet()
    val intersection = set1.intersect(set2).size
    val union = set1.union(set2).size
    return if (union == 0) 0.0f else intersection.toFloat() / union.toFloat()
}
