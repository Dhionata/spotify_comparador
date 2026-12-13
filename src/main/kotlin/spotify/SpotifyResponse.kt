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
import ui.JOptionPaneUserInput
import java.util.logging.Logger

class SpotifyResponse(
    private val client: HttpClient = Spotify.client,
    private val userInput: IConfigurationProvider = JOptionPaneUserInput(),
    private val userNotifier: IUserNotifier = JOptionPaneUserInput(),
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
            } else if (response.status != HttpStatusCode.OK) {
                userNotifier.unexpectedFlow(response)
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
            logger.info(it.toString())
        }
    }
}
