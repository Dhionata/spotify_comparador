import kotlinx.serialization.Serializable

@Serializable
class SpotifyTokenResponse(
    val access_token: String, val token_type: String, val expires_in: Int
)
