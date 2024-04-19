package spotify

import io.ktor.client.call.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import spotify.contract.ISpotifyResponse

object RequestSpotifySongs {
    /**
     * Makes a request to the Spotify API to get the songs from a playlist.
     *
     * @param iSpotifyResponse the interface to get the access token from
     * @param url the next url to request from
     * @return the list of songs from the playlist
     */
    suspend fun makeRequest(iSpotifyResponse: ISpotifyResponse, url: String = ""): List<String> {
        val songNames = mutableListOf<String>()
        var next: String? = url

        while (next != null && next != "null") {
            val response = iSpotifyResponse.httpResponse(next).body<String>()
            val json = Json.parseToJsonElement(response).jsonObject
            val items = json["items"]?.jsonArray ?: json["tracks"]?.jsonObject?.get("items")?.jsonArray

            items?.let {
                songNames += it.mapNotNull { item ->
                    item.jsonObject["track"]?.jsonObject?.get("name")?.jsonPrimitive?.content
                }
            }

            next =
                json["next"]?.jsonPrimitive?.content ?: json["tracks"]?.jsonObject?.get("next")?.jsonPrimitive?.content

        }

        return songNames
    }
}
