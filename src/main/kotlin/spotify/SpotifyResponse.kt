package spotify

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.*
import saveEnvironmentVariables
import spotify.Client.client
import java.util.prefs.Preferences
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SpotifyResponse : ISpotifyResponse {
    private var token: String? = null

    /**
     * Performs an HTTP request to the Spotify API using the Ktor client.
     *
     * @param urlParameter the URL parameter to be appended to the base URL
     * @return the HTTP response from the API
     */
    override suspend fun httpResponse(urlParameter: String): HttpResponse {
        var response: HttpResponse
        var url = urlParameter

        do {
            if (url.isBlank()) {
                do {
                    url = JOptionPane.showInputDialog(null, "Insira a URL da playlist")
                    if (url == null) {
                        exitProcess(0)
                    }
                    if (url.isBlank()) System.err.println("URL/link não pode ser vazio.")
                } while (url.isBlank())
            }
            if (token == null) {
                token = getAccessToken()
            }

            val playlistId = getPlaylistID(url)

            response = client.get("https://api.spotify.com/v1/playlists/$playlistId") {
                headers {
                    append("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.NotFound) {
                JOptionPane.showMessageDialog(
                    null, "A playlist não foi encontrada. Por favor, verifique a URL e tente novamente."
                )
                url = ""
            } else if (response.status != HttpStatusCode.OK) {
                JOptionPane.showMessageDialog(
                    null, response.toString(), "Fluxo inesperado ao fazer a requisição", JOptionPane.WARNING_MESSAGE
                )
            }
        } while (response.status == HttpStatusCode.NotFound)
        return response
    }

    suspend fun getPlaylistID(urlParameter: String?): String? {
        return urlParameter?.let {
            when {
                it.contains("playlists/", true) -> it.substringAfter("playlists/")
                it.contains("playlist/", true) -> it.substringAfter("playlist/").substringBefore("/tracks")
                else -> it
            }
        }
    }

    /**
     * The `getAccessToken` function is a suspend function that retrieves an access token from Spotify's API.
     *
     * @return A string representing the access token.
     *
     * This function sends a POST request to Spotify's token endpoint with the client ID and client secret. The client ID and client secret are base64 encoded and included in the Authorization header of the request. The grant type for the request is set to "client_credentials". The function then retrieves the access token from the response body and returns it.
     */
    override suspend fun getAccessToken(): String {
        val preferences = Preferences.userRoot().node(this::class.java.name)

        var clientId = preferences.get("SPOTIFY_CLIENT_ID", null) ?: JOptionPane.showInputDialog(
            "Digite o Spotify Client ID\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
        )
        while (clientId.isBlank()) {
            clientId = JOptionPane.showInputDialog(
                "Client ID inválido. Digite o Spotify Client ID novamente\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
            )
        }
        if (clientId == null) exitProcess(0)

        var clientSecret = preferences.get("SPOTIFY_CLIENT_SECRET", null) ?: JOptionPane.showInputDialog(
            "Digite o Spotify Client Secret\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
        )
        while (clientSecret.isBlank()) {
            clientSecret = JOptionPane.showInputDialog(
                "Client Secret inválido. Digite o Spotify Client Secret novamente\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
            )
        }
        if (clientSecret == null) exitProcess(0)

        val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, "Basic ${"$clientId:$clientSecret".encodeBase64()}")
            parameter("grant_type", "client_credentials")
        }

        if (tokenResponse.status == HttpStatusCode.OK) {
            saveEnvironmentVariables(preferences, clientId, clientSecret)
        }

        return tokenResponse.body<SpotifyTokenResponse>().access_token
    }
}
