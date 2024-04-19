package spotify.contract

interface ISpotifyPlaylistIdProvider {
    fun getPlaylistID(urlParameter: String?): String?
}
