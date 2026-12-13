package spotify

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import kotlin.test.Test

class SpotifyTrackUrlResolverTest {

    @Test
    fun `resolves Spotify track URI to canonical web URL`() {
        val url = SpotifyTrackUrlResolver.resolve("spotify:track:4cOdK2wGLETKBW3PvgPWqT")
        assertEquals("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT", url)
    }

    @Test
    fun `resolves Spotify track URL with query params to canonical web URL`() {
        val url = SpotifyTrackUrlResolver.resolve("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=abcdef123456")
        assertEquals("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT", url)
    }

    @Test
    fun `resolves raw 22-char track ID to canonical web URL`() {
        val url = SpotifyTrackUrlResolver.resolve("4cOdK2wGLETKBW3PvgPWqT")
        assertEquals("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT", url)
    }

    @Test
    fun `returns null for local spotify URI and falls back to search URL`() {
        assertNull(SpotifyTrackUrlResolver.resolve("spotify:local:Artist:Album:Song:180"))
        val fallback = SpotifyTrackUrlResolver.resolveOrSearch("spotify:local:Artist:Album:Song:180", "Bohemian Rhapsody")
        assertEquals("https://open.spotify.com/search/Bohemian%20Rhapsody", fallback)
    }
}
