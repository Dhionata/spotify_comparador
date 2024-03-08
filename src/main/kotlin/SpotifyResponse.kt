import Client.client
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.*
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SpotifyResponse : ISpotifyResponse {
    /**
     * Performs an HTTP request to the Spotify API using the Ktor client.
     *
     * @param urlParameter the URL parameter to be appended to the base URL
     * @return the HTTP response from the API
     */
    override suspend fun httpResponse(urlParameter: String): HttpResponse {
        var response: HttpResponse

        do {
            var url = urlParameter
            if (url.isBlank()) {
                do {
                    url = JOptionPane.showInputDialog(null, "Insira a URL da playlist")
                    if (url == null) {
                        exitProcess(0)
                    }
                    if (url.isBlank()) System.err.println("URL/link não pode ser vazio.")
                } while (url.isBlank())
            }
            val token = getAccessToken()
            val playlistId = url.split("/").last() // Extrai a ID da playlist da URL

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
        val clientId = "REDACTED_SPOTIFY_CLIENT_ID_00000" // Substitua pelo seu Client ID
        val clientSecret = "REDACTED_SPOTIFY_CLIENT_SECRET_0" // Substitua pelo seu Client Secret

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
