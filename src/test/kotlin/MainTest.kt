import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import spotify.SpotifySongsRequester
import ui.JOptionPaneUserInput
import java.io.File
import java.nio.file.Paths
import kotlin.test.Test

class MainTest {
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val directoryPath = Paths.get(System.getProperty("user.home") + "\\Music").toString()

    @Test
    fun main() {
        Assertions.assertDoesNotThrow {
            try {
                runBlocking {
                    val songNamesFromSpotify = SpotifySongsRequester().makeRequest(spotifyPlaylistLink)
                    val fileTitles = SongRoot.fileTitles(directoryPath)

                    val options = arrayOf(
                        "Levenshtein",
                        "Damerau-Levenshtein",
                        "Jaccard",
                        "Cosine",
                        "Longest Common Subsequence",
                        "Jaro-Winkler"
                    )
                    val method = JOptionPaneUserInput.optionsList(options)
                    val function = SongMatcher.choiceComparatorMethod(method)
                    val methodName = options[method]

                    val choice = JOptionPaneUserInput.choice(arrayOf("Spotify", "Root"))

                    val (primaryList, secondaryList) = if (choice == 0) {
                        songNamesFromSpotify to fileTitles
                    } else {
                        fileTitles to songNamesFromSpotify
                    }

                    val songsWithoutMatch = SongMatcher.confirmMatches(
                        SongProcessor.processSongs(primaryList, secondaryList, function), choice
                    )

                    if (songsWithoutMatch.isNotEmpty()) {
                        File(
                            "${
                                if (choice == 0) "Spotify" else "Root"
                            }SongsWithoutMatch$methodName${songsWithoutMatch.hashCode()}.txt"
                        ).writeText(songsWithoutMatch.joinToString("\n"))
                    }
                }
            } catch (e: Exception) {
                JOptionPaneUserInput.error(e)
            }
        }
    }
}
