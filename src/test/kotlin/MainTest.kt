import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import song.contract.ISongMatcher
import song.contract.ISongProcessor
import song.contract.ISongRoot
import spotify.SpotifySongsRequester
import spotify.contract.ISpotifySongsRequester
import ui.IUserInput
import ui.JOptionPaneUserInput
import java.io.File
import java.util.logging.Logger
import kotlin.test.Test

class MainTest {
    private val logger = Logger.getLogger(this.javaClass.name)
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val userInput: IUserInput = JOptionPaneUserInput()
    private val songMatcher: ISongMatcher = SongMatcher()
    private val spotifySongsRequester: ISpotifySongsRequester = SpotifySongsRequester()
    private val songRoot: ISongRoot = SongRoot()
    private val songProcessor: ISongProcessor = SongProcessor()

    @Test
    fun main() {
        Assertions.assertDoesNotThrow {
            try {
                runBlocking {
                    val songNamesFromSpotify = spotifySongsRequester.makeRequest(spotifyPlaylistLink)

                    logger.info {
                        songNamesFromSpotify.joinToString("\n")
                    }

                    val fileTitles = songRoot.fileTitles(userInput = userInput)

                    val options = arrayOf(
                        "Levenshtein",
                        "Damerau-Levenshtein",
                        "Jaccard",
                        "Cosine",
                        "Longest Common Subsequence",
                        "Jaro-Winkler"
                    )
                    val method = userInput.optionsList(options)
                    val function = songMatcher.choiceComparatorMethod(method)
                    val methodName = options[method]

                    val choice = userInput.choice(arrayOf("Spotify", "Root"))

                    val (primaryList, secondaryList) = if (choice == 0) {
                        songNamesFromSpotify to fileTitles
                    } else {
                        fileTitles to songNamesFromSpotify
                    }

                    val songsWithoutMatch = songMatcher.confirmMatches(
                        songProcessor.processSongs(primaryList, secondaryList, function), choice, userInput
                    )

                    if (songsWithoutMatch.isNotEmpty()) {
                        logger.info("Set das músicas já processadas\n$songsWithoutMatch")
                        File(
                            "${
                                if (choice == 0) "Spotify" else "Root"
                            }SongsWithoutMatch$methodName${songsWithoutMatch.hashCode()}.txt"
                        ).writeText(songsWithoutMatch.joinToString("\n"))
                    }
                }
            } catch (e: Exception) {
                userInput.error(e)
            }
        }
    }
}
