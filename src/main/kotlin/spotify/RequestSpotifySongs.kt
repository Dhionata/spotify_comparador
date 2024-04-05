package spotify

import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import spotify.Client.client

object RequestSpotifySongs {
    /**
     * Makes a request to the Spotify API to get the songs from a playlist.
     *
     * @param iSpotifyResponse the interface to get the access token from
     * @param url the next url to request from
     * @return the list of songs from the playlist
     */
    suspend fun makeRequest(iSpotifyResponse: ISpotifyResponse, url: String = ""): List<String> {
        var responseBody = iSpotifyResponse.httpResponse(url).body<String>()
        var json = responseBody.let { Json.parseToJsonElement(it).jsonObject }
        val tracksElement = json["tracks"]?.jsonObject

        var itens = tracksElement!!["items"]?.jsonArray

        val songNames = mutableListOf<String>()
        songNames += itens!!.mapNotNull { item ->
            val track = item.jsonObject["track"]!!.jsonObject
            val name = track["name"]!!.jsonPrimitive.content
            name
        }

        //o segundo next vem com "items" e cada "item" tem "track" que tem "name"
        var next = tracksElement["next"]?.jsonPrimitive?.content

        val token = iSpotifyResponse.getAccessToken()

        do {
            val nextResponse = client.get(next!!) {
                headers {
                    append("Authorization", "Bearer $token")
                }
            }
            responseBody = nextResponse.body<String>()
            json = responseBody.let { Json.parseToJsonElement(it).jsonObject }

            itens = json["items"]?.jsonArray

            songNames += itens!!.mapNotNull { item ->
                item.jsonObject["track"]!!.jsonObject["name"]!!.jsonPrimitive.content
            }
            next = json["next"]?.jsonPrimitive?.content
        } while (next != "null")
        return songNames
    }
}
