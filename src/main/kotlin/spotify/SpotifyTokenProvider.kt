package spotify

import data.ICredentialsRepository
import data.PreferencesCredentialsRepository
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.*
import spotify.contract.ISpotifyTokenProvider
import ui.IUserInput
import ui.JOptionPaneUserInput

class SpotifyTokenProvider(
    private val userInput: IUserInput = JOptionPaneUserInput(),
    private val credentialsRepository: ICredentialsRepository = PreferencesCredentialsRepository(),
    private val client: HttpClient = Spotify.client
) : ISpotifyTokenProvider {
    override suspend fun getAccessToken(): String {
        val clientId = credentialsRepository.getClientId() ?: userInput.getClientId()
        val clientSecret = credentialsRepository.getClientSecret() ?: userInput.getClientSecret()

        val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, "Basic ${"$clientId:$clientSecret".encodeBase64()}")
            parameter("grant_type", "client_credentials")
        }

        if (tokenResponse.status == HttpStatusCode.OK) {
            val tokenData = tokenResponse.body<SpotifyTokenResponse>()
            credentialsRepository.saveCredentials(clientId, clientSecret)
            return tokenData.access_token
        } else {
            throw Exception("Failed to obtain access token: ${tokenResponse.status}")
        }
    }
}
