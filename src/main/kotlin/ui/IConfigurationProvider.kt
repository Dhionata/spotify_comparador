package ui

/**
 * Provides configuration values, typically from the user.
 */
interface IConfigurationProvider {
    /**
     * Prompts the user to enter their Spotify ID.
     * @return The Spotify ID entered by the user.
     */
    fun getClientId(): String

    /**
     * Prompts the user to enter their Spotify Secret.
     * @return The Spotify Secret entered by the user.
     */
    fun getClientSecret(): String

    /**
     * Prompts the user to enter the URL of the playlist.
     * @return The URL of the playlist entered by the user.
     */
    fun getPlaylistUrl(): String

    /**
     * Prompts the user to select the authentication method.
     * @return 0 for Client Credentials, 1 for Manual Token.
     */
    fun getAuthMethod(): Int

    /**
     * Prompts the user to enter a manual access token.
     * @return The manual access token.
     */
    fun getManualAccessToken(): String
}
