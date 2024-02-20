import Client.client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.*
import javax.swing.JOptionPane

object SpotifyResponse : ISpotifyResponse {

    override suspend fun httpResponse(urlParameter: String): HttpResponse {
        var url: String = urlParameter
        lateinit var playlistId: String
        lateinit var response: HttpResponse

        do {
            if (url == "") {
                url = JOptionPane.showInputDialog("Insira a URL da playlist")
            }

            if (url.isBlank()) {
                throw Exception("URL/link não pode ser vazio.")
            }

            val token = getAccessToken()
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
        return response
    }

    @OptIn(InternalAPI::class)
    override suspend fun getAccessToken(): String {
        val clientId = "5cfcd66819094d43b95101fa3e530781" // Substitua pelo seu Client ID
        val clientSecret = "b280e3de2c7a49b581ffd43e949b474b" // Substitua pelo seu Client Secret

        val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, "Basic ${"$clientId:$clientSecret".encodeBase64()}")
            body = listOf(
                "grant_type" to "client_credentials"
            ).formUrlEncode()
        }

        return tokenResponse.body<SpotifyTokenResponse>().access_token
    }
}

interface ISpotifyResponse {
    suspend fun getAccessToken(): String
    suspend fun httpResponse(urlParameter: String = ""): HttpResponse
}
