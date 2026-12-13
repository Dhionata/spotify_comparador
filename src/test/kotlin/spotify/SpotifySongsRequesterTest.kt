package spotify

import data.PreferencesCredentialsRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.RepeatedTest
import spotify.contract.ISpotifySongsRequester

class SpotifySongsRequesterTest {

    private val credentialsRepository = PreferencesCredentialsRepository()
    private val spotifySongsRequester: ISpotifySongsRequester = SpotifySongsRequester(credentialsRepository = credentialsRepository)
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"

    @RepeatedTest(5)
    fun makeRequest() {
        Assertions.assertDoesNotThrow {
            runBlocking {
                spotifySongsRequester.makeRequest(
                    url = spotifyPlaylistLink
                )
            }
        }
    }
}
