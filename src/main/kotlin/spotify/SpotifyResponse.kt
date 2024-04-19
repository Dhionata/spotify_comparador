package spotify

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import spotify.SpotifySpotifyPlaylistIdProvider.getPlaylistID
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifyTokenProvider
import ui.JOptionPaneUserInput
import ui.UserInput
import javax.swing.JOptionPane

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val spotifyTokenProvider: ISpotifyTokenProvider = SpotifySpotifyTokenProvider(),
    private val userInput: UserInput = JOptionPaneUserInput
) : ISpotifyResponse {
    private var token: String? = null
    private lateinit var playlistIdPrincipal: String

    override suspend fun httpResponse(urlParameter: String): HttpResponse {
        var response: HttpResponse
        var url = urlParameter

        if (!::playlistIdPrincipal.isInitialized) {
            playlistIdPrincipal = urlParameter
        }

        do {
            if (url.isBlank()) {
                do {
                    url = userInput.getPlaylistUrl()
                } while (url.isBlank())
            }
            if (token == null) {
                token = spotifyTokenProvider.getAccessToken()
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
}
