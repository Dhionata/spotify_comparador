import Client.client
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object RequestSpotifySongs {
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

        //o segundo next vem com "items" e cada item tem "track"  que tem "name"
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
                item.jsonObject["track"]!!.jsonObject["name"]!!.jsonPrimitive.content.also {
                    println("Música spotify adicionada: $it")
                }
            }
            next = json["next"]?.jsonPrimitive?.content
        } while (next != "null")
        return songNames
    }
}
