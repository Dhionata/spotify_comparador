package spotify

import io.ktor.client.call.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifySongsRequester
import spotify.contract.ISpotifyURIProvider
import java.util.logging.Logger

class SpotifySongsRequester(
    private val spotifyResponse: ISpotifyResponse = SpotifyResponse(),
    private val spotifyURIProvider: ISpotifyURIProvider = SpotifyURIProvider()
) : ISpotifySongsRequester {
    private val logger = Logger.getLogger(this.javaClass.name)

    override suspend fun makeRequest(url: String, limit: Int): Set<String> {
        val initialResponse = spotifyResponse.firstHttpResponse(url).body<String>()
        val json = Json.parseToJsonElement(initialResponse).jsonObject

        val idFromJson = json["id"]?.jsonPrimitive?.content.toString()
        val totalTracksFromJson = json["tracks"]?.jsonObject?.get("total")?.jsonPrimitive?.intOrNull ?: 0
        val numRequests = calculateNumRequests(totalTracksFromJson, limit).also {
            logger.info("Número de requisições calculada: $it")
        }

        return getSongNames(idFromJson, numRequests, limit)
    }

    private fun calculateNumRequests(totalTracks: Int, limit: Int): Int {
        val requests = (totalTracks / limit) + if (totalTracks % limit > 0) 1 else 0
        return requests.also {
            logger.info("Número de requisições calculada: $it")
        }
    }

    private suspend fun getSongNames(id: String, numRequests: Int, limit: Int): Set<String> = coroutineScope {
        val uris = (0 until numRequests).map { offset ->
            async(Dispatchers.IO) { spotifyURIProvider.getNextURI(id, offset * limit) }
        }.awaitAll()

        return@coroutineScope uris.map { uri ->
            async(Dispatchers.IO) {
                val response = spotifyResponse.httpResponse(uri).body<String>()
                val jsonResponse = Json.parseToJsonElement(response).jsonObject
                val items = (jsonResponse["items"] ?: jsonResponse["tracks"]?.jsonObject?.get("items"))?.jsonArray
                items?.mapNotNull { item ->
                    item.jsonObject["track"]?.jsonObject?.get("name")?.jsonPrimitive?.content.also { trackName ->
                        logger.info("Música vinda da playlist do Spotify\n$trackName")
                    }
                } ?: emptyList()
            }
        }.awaitAll().flatten().toSet()

    }
}
