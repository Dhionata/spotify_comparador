package spotify.contract

interface ISpotifyURIProvider {
    /**
     * This method extracts the playlist ID from a given Spotify playlist URL.
     * The playlist ID is the string that comes after "playlist/" and before "?si=" in the URL.
     *
     * @param urlParameter The Spotify playlist URL.
     * @return String The extracted playlist ID.
     */
    fun playlistID(urlParameter: String): String

    /**
     * This method constructs a Spotify API URI for fetching tracks from a playlist.
     * The URI includes the playlist ID, offset, and limit as parameters.
     *
     * @param playlistID The ID of the Spotify playlist.
     * @param offset The offset for the tracks to be fetched.
     * @param limit The limit for the number of tracks to be fetched.
     * @return String The constructed Spotify API URI.
     */
    fun getNextURI(playlistID: String, offset: Int, limit: Int = 100): String
}
