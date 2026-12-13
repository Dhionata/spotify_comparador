package spotify

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Resolves raw Spotify track identifiers (URIs, URLs, or IDs) into canonical Spotify Web URLs,
 * with a search URL fallback when no direct track identifier is available.
 */
object SpotifyTrackUrlResolver {

    private const val SPOTIFY_TRACK_BASE_URL = "https://open.spotify.com/track/"
    private const val SPOTIFY_SEARCH_BASE_URL = "https://open.spotify.com/search/"
    private const val SPOTIFY_TRACK_URI_PREFIX = "spotify:track:"

    private val SPOTIFY_TRACK_URL_REGEX = Regex("open\\.spotify\\.com/track/([A-Za-z0-9]+)")
    private val SPOTIFY_TRACK_ID_REGEX = Regex("^[A-Za-z0-9]{22}$")

    fun resolve(rawValue: String?): String? {
        val trimmed = rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        if (trimmed.startsWith(SPOTIFY_TRACK_URI_PREFIX, ignoreCase = true)) {
            val id = trimmed.substring(SPOTIFY_TRACK_URI_PREFIX.length).trim()
            return if (id.isNotEmpty() && id.all { it.isLetterOrDigit() }) {
                "$SPOTIFY_TRACK_BASE_URL$id"
            } else {
                null
            }
        }

        SPOTIFY_TRACK_URL_REGEX.find(trimmed)?.let { match ->
            return "$SPOTIFY_TRACK_BASE_URL${match.groupValues[1]}"
        }

        if (SPOTIFY_TRACK_ID_REGEX.matches(trimmed)) {
            return "$SPOTIFY_TRACK_BASE_URL$trimmed"
        }

        return null
    }

    fun searchUrl(trackTitle: String): String {
        val encoded = URLEncoder.encode(trackTitle.trim(), StandardCharsets.UTF_8.toString())
            .replace("+", "%20")
        return "$SPOTIFY_SEARCH_BASE_URL$encoded"
    }

    fun resolveOrSearch(rawValue: String?, fallbackTitle: String): String {
        return resolve(rawValue) ?: searchUrl(fallbackTitle)
    }
}
