package spotify.contract

interface ISpotifyURIProvider {
    fun getPlaylistSuffix(urlParameter: String): String
    fun getNextURI(urlParameter: String, offset: Int, limit: Int = 100): String
}
