import Client.client
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object RequestSpotifySongs {
    suspend fun makeRequest(): List<String> {
        val responseBody = SpotifyResponse.getResponse().body<String>()
        val json = responseBody.let { Json.parseToJsonElement(it).jsonObject }
        val tracksElement = json["tracks"]?.jsonObject

        if (tracksElement == null) {
            throw RuntimeException("tracksElement is \n$tracksElement")
        }

        if (tracksElement["items"] == null) {
            throw RuntimeException("tracksElement[items] is \n${tracksElement["items"]}")
        }

        val items = tracksElement["items"]?.jsonArray

        val songNames = mutableListOf<String>()
        songNames += items!!.mapNotNull { item ->
            val track = item.jsonObject["track"]!!.jsonObject
            val name = track["name"]!!.jsonPrimitive.content
            name
        }

        //o segundo next vem com "items" e cada item tem "track"  que tem "name"
        val next = tracksElement["next"]?.jsonPrimitive?.content

        val token = SpotifyResponse.getAccessToken()

        do {
            val nextResponse = client.get(next!!) {
                headers {
                    append("Authorization", "Bearer $token")
                }
            }
            val responseBodyNext = nextResponse.body<String>()
            val jsonNext = responseBodyNext.let { Json.parseToJsonElement(it).jsonObject }

            val itens = jsonNext["items"]?.jsonArray

            songNames += itens!!.mapNotNull { item ->
                val track = item.jsonObject["track"]!!.jsonObject
                val name = track["name"]!!.jsonPrimitive.content
                println("Música spotify adicionada: $name")
                name
            }

        } while (next != jsonNext["next"]?.jsonPrimitive?.content)
        return songNames.map { it.trim() } // Evitar operações desnecessárias
    }
}
