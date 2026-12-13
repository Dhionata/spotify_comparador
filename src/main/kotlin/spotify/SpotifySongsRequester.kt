package spotify

import data.ICredentialsRepository
import io.ktor.client.call.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.*
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifySongsRequester
import spotify.contract.ISpotifyURIProvider
import java.util.logging.Logger

class SpotifySongsRequester(
    private val spotifyURIProvider: ISpotifyURIProvider = SpotifyURIProvider(),
    private val credentialsRepository: ICredentialsRepository,
    private val spotifyResponse: ISpotifyResponse = SpotifyResponse(credentialsRepository = credentialsRepository)
) : ISpotifySongsRequester {
    private val logger = Logger.getLogger(this.javaClass.name)

    override suspend fun makeRequest(url: String, limit: Int): Set<String> {
        return makeRequestWithUrls(url, limit).keys
    }

    suspend fun makeRequestWithUrls(url: String = "", limit: Int = 100): Map<String, String> {
        val initialResponse = spotifyResponse.firstHttpResponse(url).body<String>()
        val json = Json.parseToJsonElement(initialResponse).jsonObject

        val idFromJson = json["id"]?.jsonPrimitive?.content.toString()
        val totalTracksFromJson = json["tracks"]?.jsonObject?.get("total")?.jsonPrimitive?.intOrNull ?: 0
        val numRequests = calculateNumRequests(totalTracksFromJson, limit)

        return getSongNamesWithUrls(idFromJson, numRequests, limit)
    }

    private fun calculateNumRequests(totalTracks: Int, limit: Int): Int {
        val requests = (totalTracks / limit) + if (totalTracks % limit > 0) 1 else 0
        return requests.also {
            logger.info("Número de requisições calculada: $it")
        }
    }

    private suspend fun getSongNamesWithUrls(id: String, numRequests: Int, limit: Int): Map<String, String> = coroutineScope {
        val uris = (0 until numRequests).map { offset ->
            async(Dispatchers.IO) { spotifyURIProvider.getNextURI(id, offset * limit) }
        }.awaitAll()

        val tracksMap = LinkedHashMap<String, String>()
        val pages = uris.map { uri ->
            async(Dispatchers.IO) {
                val response = spotifyResponse.httpResponse(uri).body<String>()
                val jsonResponse = Json.parseToJsonElement(response).jsonObject
                val items = (jsonResponse["items"] ?: jsonResponse["tracks"]?.jsonObject?.get("items"))?.jsonArray
                items?.mapNotNull { item ->
                    val trackObj = item.jsonObject["track"]?.jsonObject ?: return@mapNotNull null
                    val trackName = trackObj["name"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null
                    logger.info("Música vinda da playlist do Spotify\n$trackName")
                    val rawUrl = trackObj["external_urls"]?.jsonObject?.get("spotify")?.jsonPrimitive?.contentOrNull
                        ?: trackObj["uri"]?.jsonPrimitive?.contentOrNull
                        ?: trackObj["id"]?.jsonPrimitive?.contentOrNull
                    val resolvedUrl = SpotifyTrackUrlResolver.resolveOrSearch(rawUrl, trackName)
                    trackName to resolvedUrl
                } ?: emptyList()
            }
        }.awaitAll()

        for (page in pages) {
            for ((name, trackUrl) in page) {
                tracksMap.putIfAbsent(name, trackUrl)
            }
        }
        return@coroutineScope tracksMap
    }
}
