package spotify

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.*
import spotify.Client.client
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

    /**
     * The `getAccessToken` function is a suspend function that retrieves an access token from Spotify's API.
     *
     * @return A string representing the access token.
     *
     * This function sends a POST request to Spotify's token endpoint with the client ID and client secret. The client ID and client secret are base64 encoded and included in the Authorization header of the request. The grant type for the request is set to "client_credentials". The function then retrieves the access token from the response body and returns it.
     */
    override suspend fun getAccessToken(): String {
        val clientId = "5cfcd66819094d43b95101fa3e530781" // Substitua pelo seu spotify.Client ID
        val clientSecret = "b280e3de2c7a49b581ffd43e949b474b" // Substitua pelo seu spotify.Client Secret

        val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, "Basic ${"$clientId:$clientSecret".encodeBase64()}")
            parameter("grant_type", "client_credentials")
        }

        return tokenResponse.body<SpotifyTokenResponse>().access_token
    }
}
