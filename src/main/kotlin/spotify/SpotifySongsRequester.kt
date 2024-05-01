package spotify

import io.ktor.client.call.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifySongsRequester
import spotify.contract.ISpotifyURIProvider

class SpotifySongsRequester(
    private val spotifyResponse: ISpotifyResponse = SpotifyResponse(),
    private val spotifyURIProvider: ISpotifyURIProvider = SpotifyURIProvider
) : ISpotifySongsRequester {

    override suspend fun makeRequest(url: String, limit: Int): List<String> {
        val initialResponse = spotifyResponse.firstHttpResponse(url).body<String>()
        val json = Json.parseToJsonElement(initialResponse).jsonObject

        val idFromJson = json["id"]?.jsonPrimitive?.content.toString()
        val totalTracksFromJson = json["tracks"]?.jsonObject?.get("total").toString().toIntOrNull() ?: 0
        val numRequests = calculateNumRequests(totalTracksFromJson, limit)

        val uriChannel = createUriChannel(idFromJson, numRequests, limit)
        val songNames = getSongNames(uriChannel)

        return songNames
    }

    private fun calculateNumRequests(totalTracks: Int, limit: Int): Int {
        return (totalTracks / limit) + (if (totalTracks % limit > 0) 1 else 0)
    }

    private suspend fun createUriChannel(id: String, numRequests: Int, limit: Int): Channel<String> {
        val uriChannel = Channel<String>()
        CoroutineScope(Dispatchers.IO).launch {
            repeat(numRequests) { offset ->
                uriChannel.send(spotifyURIProvider.getNextURI(id, offset * limit))
            }
            uriChannel.close()
        }
        return uriChannel
    }

    private suspend fun getSongNames(uriChannel: Channel<String>): MutableList<String> {
        val songNames = mutableListOf<String>()
        CoroutineScope(Dispatchers.IO).launch {
            for (nextUrl in uriChannel) {
                launch {
                    val response = spotifyResponse.httpResponse(nextUrl).body<String>()
                    val jsonResponse = Json.parseToJsonElement(response).jsonObject
                    val items = (jsonResponse["items"] ?: jsonResponse["tracks"]?.jsonObject?.get("items"))?.jsonArray
                    items?.let {
                        songNames += it.mapNotNull { item ->
                            item.jsonObject["track"]?.jsonObject?.get("name")?.jsonPrimitive?.content
                        }
                    }
                }
            }
        }.join()
        return songNames
    }
}
