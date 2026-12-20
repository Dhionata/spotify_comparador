package spotify.csv

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import java.io.File
import kotlin.test.Test

class CsvPlaylistSongsProviderTest {

    private val provider = CsvPlaylistSongsProvider()

    @Test
    fun `parses Exportify style CSV with quotes, commas and BOM`() {
        val csv = "\uFEFF\"Track URI\",\"Track Name\",\"Artist Name(s)\",\"Album Name\"\n" +
            "\"spotify:track:1\",\"E.T.\",\"Katy Perry, Kanye West\",\"Teenage Dream\"\n" +
            "\"spotify:track:2\",\"No Voy a Trabajá\",\"Bermudas\",\"Bermudas\"\n" +
            "\"spotify:track:3\",\"Song with \"\"Quotes\"\", and Comma\",\"Artist\",\"Album\"\n" +
            "\"spotify:track:4\",\"E.T.\",\"Katy Perry\",\"Duplicate\"\n"

        val result = provider.parseFromContent(csv)

        assertEquals(4, result.totalRows)
        assertEquals(3, result.tracks.size)
        assertEquals("Track Name", result.trackColumnName)
        assertTrue("E.T." in result.tracks)
        assertTrue("No Voy a Trabajá" in result.tracks)
        assertTrue("Song with \"Quotes\", and Comma" in result.tracks)
        assertEquals("https://open.spotify.com/track/1", result.trackUrls["E.T."])
        assertEquals("https://open.spotify.com/track/2", result.trackUrls["No Voy a Trabajá"])
    }

    @Test
    fun `throws descriptive error when Track Name column is missing`() {
        val csv = "\"Artist\",\"Album\"\n\"Katy Perry\",\"PRISM\"\n"
        val ex = assertThrows(IllegalArgumentException::class.java) {
            provider.parseFromContent(csv)
        }
        assertTrue(ex.message!!.contains("Track Name"))
        assertTrue(ex.message!!.contains(CsvPlaylistSongsProvider.EXPORTIFY_URL))
    }

    @Test
    fun `throws error when CSV content is empty`() {
        assertThrows(IllegalArgumentException::class.java) {
            provider.parseFromContent("   ")
        }
    }

    @Test
    fun `parses real downloaded liked_songs_playlist csv when available`() {
        val downloaded = File(System.getProperty("user.home"), "Downloads/liked_songs_playlist.csv")
        if (!downloaded.exists()) return

        val result = provider.parseFromFile(downloaded)
        assertTrue(result.totalRows > 1000, "Expected >1000 rows, got ${result.totalRows}")
        assertTrue(result.tracks.isNotEmpty())
        assertTrue("E.T." in result.tracks)
        assertTrue("No Voy a Trabajá" in result.tracks)
    }
}
