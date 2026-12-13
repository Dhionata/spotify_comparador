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
}
