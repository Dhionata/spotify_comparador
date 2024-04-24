package spotify

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifyTokenProvider
import spotify.contract.ISpotifyURIProvider
import ui.IUserInput
import ui.JOptionPaneUserInput

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val spotifyTokenProvider: ISpotifyTokenProvider = SpotifyTokenProvider(),
    private val userInput: IUserInput = JOptionPaneUserInput,
    private val playlistSuffix: ISpotifyURIProvider = SpotifyURIProvider
) : ISpotifyResponse {
    private lateinit var token: String
    private lateinit var playlistIdPrincipal: String

    override suspend fun httpResponse(urlParameter: String): HttpResponse {
        var response: HttpResponse
        var url = urlParameter

        if (!::playlistIdPrincipal.isInitialized) {
            playlistIdPrincipal = urlParameter
        }

        do {
            if (url.isBlank()) {
                url = userInput.getPlaylistUrl()
            }
            if (!::token.isInitialized) {
                token = spotifyTokenProvider.getAccessToken()
            }
            val playlistSuffix = if (urlParameter.contains("open.spotify")) {
                playlistSuffix.getPlaylistSuffix(url)
            } else {
                url
            }
            // cru: "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
            // requisiçao next: "https://api.spotify
            // .com/v1/playlists/02BUWqOkkAWvpq9PX80ipF/tracks?offset=100&limit=100"

            response = if (url.contains("playlist/")) {
                client.get("https://api.spotify.com/v1/playlists/$playlistSuffix") {
                    headers {
                        append("Authorization", "Bearer $token")
                    }
                }
            } else {
                client.get("https://api.spotify.com/v1/playlist/$playlistSuffix") {
                    headers {
                        append("Authorization", "Bearer $token")
                    }
                }
            }

            if (response.status == HttpStatusCode.NotFound) {
                userInput.playlistNotFound()
            } else if (response.status != HttpStatusCode.OK) {
                userInput.unexpectedFlow(response)
            }
            url = ""
        } while (response.status != HttpStatusCode.OK)

        return response
    }
}
