package spotify

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.RepeatedTest
import spotify.contract.ISpotifySongsRequester
import java.util.logging.Logger
import kotlin.time.measureTime

class SpotifySongsRequesterTest {
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val spotifySongsRequester: ISpotifySongsRequester = SpotifySongsRequester()

    @RepeatedTest(5)
    fun makeRequest() {
        Logger.getGlobal().info {
            measureTime {
                runBlocking {
                    Assertions.assertDoesNotThrow {
                        runBlocking {
                            spotifySongsRequester.makeRequest(
                                url = spotifyPlaylistLink
                            )
                        }
                    }
                }
            }.toString()
        }
    }
}
