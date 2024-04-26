package spotify

import spotify.contract.ISpotifyURIProvider

object SpotifyURIProvider : ISpotifyURIProvider {

    override fun playlistID(urlParameter: String): String {
        return urlParameter.substringAfter("playlist/").substringBefore("?si=")
    }

    override fun getNextURI(playlistID: String, offset: Int, limit: Int): String {
        return "https://api.spotify.com/v1/playlists/$playlistID/tracks?offset=$offset&limit=$limit"
    }
}
