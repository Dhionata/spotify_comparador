package spotify

import data.ICredentialsRepository
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import spotify.contract.ISpotifyResponse
import spotify.contract.ISpotifyTokenProvider
import spotify.contract.ISpotifyURIProvider
import ui.IConfigurationProvider
import ui.IUserNotifier
import java.util.logging.Logger

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val userInput: IConfigurationProvider,
    private val userNotifier: IUserNotifier,
    private val uriProvider: ISpotifyURIProvider = SpotifyURIProvider(),
    credentialsRepository: ICredentialsRepository
) : ISpotifyResponse {
    private val spotifyTokenProvider: ISpotifyTokenProvider = SpotifyTokenProvider(userInput, credentialsRepository, client)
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
                userNotifier.playlistNotFound()
                url = "" // Reset URL to ask again
            } else if (response.status != HttpStatusCode.OK) {
                val action = userNotifier.unexpectedFlow(response)
                if (action == 0) { // Try again
                    url = "" // Reset URL
                    // Force re-initialization of token on next loop
                    token = spotifyTokenProvider.getAccessToken()
                } else {
                    // Stop or something else
                    break
                }
            } else {
                url = "" // Reset for next iteration (though it shouldn't loop again if OK)
            }
        } while (response.status != HttpStatusCode.OK)

        return response
    }

    override suspend fun httpResponse(url: String): HttpResponse {
        return client.get(url) {
            headers {
                append("Authorization", "Bearer $token")
            }
        }.also {
            logger.info(it.toString())
        }
    }
}
