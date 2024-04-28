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
import spotify.contract.ISpotifyURIProvider

object RequestSpotifySongs {
    /**
     * Makes a request to the Spotify API to get the songs from a playlist.
     *
     * @param spotifyResponse the interface to get the `HttpResponse`
     * @param url the next url to request from
     * @param limit the limit of items on the request
     * @param spotifyURIProvider the firstHttpResponse and httpResponse provider
     * @return the list of songs from the playlist
     */
    suspend fun makeRequest(
        url: String = "",
        limit: Int = 100,
        spotifyResponse: ISpotifyResponse = SpotifyResponse(),
        spotifyURIProvider: ISpotifyURIProvider = SpotifyURIProvider
    ): List<String> {
        val songNames = mutableListOf<String>()
        val initialResponse = spotifyResponse.firstHttpResponse(url).body<String>()
        val json = Json.parseToJsonElement(initialResponse).jsonObject

        val idFromJson = json["id"]?.jsonPrimitive?.content.toString()
        val totalTracksFromJson = json["tracks"]?.jsonObject?.get("total").toString().toIntOrNull() ?: 0
        val numRequests = (totalTracksFromJson / limit) + (if (totalTracksFromJson % limit > 0) 1 else 0)

        val uriChannel = Channel<String>()
        val consumerJob = CoroutineScope(Dispatchers.IO).launch {
            repeat(numRequests) { offset ->
                uriChannel.send(spotifyURIProvider.getNextURI(idFromJson, offset * limit))
            }
            uriChannel.close()
        }

        val producerJob = CoroutineScope(Dispatchers.IO).launch {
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
        }

        producerJob.join()
        consumerJob.join()

        return songNames
    }
}
