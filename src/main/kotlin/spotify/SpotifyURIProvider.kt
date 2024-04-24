package spotify

import spotify.contract.ISpotifyURIProvider

object SpotifyURIProvider : ISpotifyURIProvider {
    override fun getPlaylistSuffix(urlParameter: String): String {
        val url = urlParameter.substringBefore("?si=") // Remove query parameters
        return url.let {
            when {
                it.contains("playlists/", true) -> it.substringAfter("playlists/")
                it.contains("playlist/", true) -> it.substringAfter("playlist/").substringBefore("/tracks")
                else -> it
            }
        }
    }

    override fun getNextURI(urlParameter: String, offset: Int, limit: Int): String {
        // Extract base URL without query parameters and trailing paths
        val baseUrl = urlParameter.substringBefore("?")
            .replaceAfterLast("/", "") // Remove everything after the last slash
            .removeSuffix("/")         // Remove trailing slash if present

        // Extract playlist ID
        val playlistId = getPlaylistSuffix(urlParameter)

        // Build URL with playlist ID and tracks path, always using "playlists/"
        val baseUrlWithIdAndTracks = "$baseUrl/playlists/$playlistId/tracks"

        val params = listOf("offset=$offset", "limit=$limit") // Create parameters list

        return "$baseUrlWithIdAndTracks?${params.joinToString("&")}"
    }
}
