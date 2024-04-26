package spotify

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import kotlin.time.measureTime

class RequestSpotifySongsTest {
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"

    @Test
    fun makeRequest() {
        println(measureTime {
            runBlocking {
                Assertions.assertTrue(RequestSpotifySongs.makeRequest(url = spotifyPlaylistLink).size >= 1658)
            }
        })
    }
}
