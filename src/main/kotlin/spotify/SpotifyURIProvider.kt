package spotify

import spotify.contract.ISpotifyURIProvider
import java.util.logging.Logger

class SpotifyURIProvider : ISpotifyURIProvider {
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun playlistID(urlParameter: String): String {
        return urlParameter.substringAfter("playlist/").substringBefore("?si=").also {
            logger.info(it)
        }
    }

    override fun getNextURI(playlistID: String, offset: Int, limit: Int): String {
        return "https://api.spotify.com/v1/playlists/$playlistID/tracks?offset=$offset&limit=$limit".also {
            logger.info(it)
        }
    }
}
