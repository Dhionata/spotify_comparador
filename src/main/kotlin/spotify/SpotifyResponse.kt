package spotify

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import spotify.contract.ISpotifyPlaylistIdProvider
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifyTokenProvider
import ui.JOptionPaneUserInput
import ui.UserInput

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val spotifyTokenProvider: ISpotifyTokenProvider = SpotifyTokenProvider(),
    private val userInput: UserInput = JOptionPaneUserInput,
    private val playlistID: ISpotifyPlaylistIdProvider = SpotifySpotifyPlaylistIdProvider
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

            val playlistId = playlistID.getPlaylistID(url)

            response = client.get("https://api.spotify.com/v1/playlists/$playlistId") {
                headers {
                    append("Authorization", "Bearer $token")
                }
            }

            if (response.status == HttpStatusCode.NotFound) {
                userInput.playlistNotFound()
                url = ""
            } else if (response.status != HttpStatusCode.OK) {
                userInput.unexpectedFlow(response)
            }
        } while (response.status == HttpStatusCode.NotFound)
        return response
    }
}
