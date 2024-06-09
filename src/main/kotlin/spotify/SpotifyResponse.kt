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
import java.util.logging.Logger

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val spotifyTokenProvider: ISpotifyTokenProvider = SpotifyTokenProvider(),
    private val userInput: IUserInput = JOptionPaneUserInput(),
    private val uriProvider: ISpotifyURIProvider = SpotifyURIProvider()
) : ISpotifyResponse {
    private lateinit var token: String
    private val logger = Logger.getLogger(this.javaClass.name)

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

            response = httpResponse("https://api.spotify.com/v1/playlists/$playlistID")

            if (response.status == HttpStatusCode.NotFound) {
                userInput.playlistNotFound()
            } else if (response.status != HttpStatusCode.OK) {
                userInput.unexpectedFlow(response)
            }
            url = ""
        } while (response.status != HttpStatusCode.OK)

        return response
    }

    override suspend fun httpResponse(url: String): HttpResponse {
        return client.get(url) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }.also {
            logger.info("HttpResponse: $it")
        }
    }
}
