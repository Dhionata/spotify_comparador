package spotify

import spotify.contract.ISpotifyPlaylistIdProvider


object SpotifySpotifyPlaylistIdProvider : ISpotifyPlaylistIdProvider {
    override fun getPlaylistID(urlParameter: String?): String? {
        return urlParameter?.let {
            when {
                it.contains("playlists/", true) -> it.substringAfter("playlists/")
                it.contains("playlist/", true) -> it.substringAfter("playlist/").substringBefore("/tracks")
                else -> it
            }
        }
    }
}
