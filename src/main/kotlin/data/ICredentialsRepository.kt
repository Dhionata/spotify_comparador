package data

/**
 * This interface provides methods for managing Spotify credentials.
 */
interface ICredentialsRepository {
    /**
     * Retrieves the Spotify Client ID.
     * @return The Spotify Client ID, or null if it does not exist.
     */
    fun getClientId(): String?

    /**
     * Retrieves the Spotify Client Secret.
     * @return The Spotify Client Secret, or null if it does not exist.
     */
    fun getClientSecret(): String?

    /**
     * Saves the Spotify Client ID and Client Secret.
     * @param clientId The Spotify Client ID to be saved.
     * @param clientSecret The Spotify Client Secret to be saved.
     */
    fun saveCredentials(clientId: String, clientSecret: String)
}
