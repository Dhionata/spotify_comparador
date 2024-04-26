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
    private val uriProvider: ISpotifyURIProvider = SpotifyURIProvider
) : ISpotifyResponse {
    private lateinit var token: String

    override suspend fun firstHttpResponse(urlParameter: String): HttpResponse {
        var response: HttpResponse
        var url = urlParameter

        do {
            if (url.isBlank()) {
                url = userInput.getPlaylistUrl()
            }
            if (!::token.isInitialized) {
                token = spotifyTokenProvider.getAccessToken()
            }
            val playlistID = uriProvider.playlistID(url)

            response = client.get("https://api.spotify.com/v1/playlists/$playlistID") {
                headers {
                    append("Authorization", "Bearer $token")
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

    override suspend fun secondHttpResponse(urlParameter: String): HttpResponse {
        return client.get(urlParameter) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }
    }
}
