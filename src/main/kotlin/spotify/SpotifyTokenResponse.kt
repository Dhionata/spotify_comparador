package spotify

import kotlinx.serialization.Serializable

/**
 * A data class that represents the response from the Spotify API when requesting an access token.
 *
 * @param access_token The access token granted by the Spotify API.
 * @param token_type The type of the access token.
 * @param expires_in The number of seconds until the access token expires.
 */
@Serializable
data class SpotifyTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int
)
