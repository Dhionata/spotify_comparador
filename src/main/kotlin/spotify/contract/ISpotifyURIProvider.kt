package spotify.contract

interface ISpotifyURIProvider {
    fun playlistID(urlParameter: String): String
    fun getNextURI(playlistID: String, offset: Int, limit: Int = 100): String
}
