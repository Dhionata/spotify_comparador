package spotify

import data.ICredentialsRepository
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import spotify.contract.ISpotifyTokenProvider
import ui.IConfigurationProvider
import java.util.logging.Logger
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class SpotifyTokenProvider(
    private val userInput: IConfigurationProvider,
    private val credentialsRepository: ICredentialsRepository,
    private val client: HttpClient = Spotify.client
) : ISpotifyTokenProvider {
    private val logger = Logger.getLogger(this.javaClass.name)

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun getAccessToken(): String {
        val authMethod = userInput.getAuthMethod()
        
        if (authMethod == 1) {
            // Manual Access Token
            val manualToken = userInput.getManualAccessToken()
            logger.info("Using manual access token")
            return manualToken
        }

        // Client Credentials flow
        val clientId = credentialsRepository.getClientId() ?: userInput.getClientId()
        val clientSecret = credentialsRepository.getClientSecret() ?: userInput.getClientSecret()

        val tokenResponse: HttpResponse = client.post("https://accounts.spotify.com/api/token") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded)
            header(HttpHeaders.Authorization, "Basic ${Base64.encode("$clientId:$clientSecret".encodeToByteArray())}")
            parameter("grant_type", "client_credentials")
        }.also { logger.info("TokenResponse: $it") }

        if (tokenResponse.status == HttpStatusCode.OK) {
            val tokenData = tokenResponse.body<SpotifyTokenResponse>()
            if (credentialsRepository.getClientId() == null || credentialsRepository.getClientSecret() == null) {
                credentialsRepository.saveCredentials(clientId, clientSecret)
            }
            return tokenData.access_token
        } else {
            throw Exception("Failed to obtain access token: ${tokenResponse.status}")
        }
    }
}
