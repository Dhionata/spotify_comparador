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

                    val function = SongMatcher.choiceComparatorMethod(JOptionPaneUserInput.optionsList(options))

                    val choice = JOptionPaneUserInput.choice(arrayOf("Spotify", "Root"))

                    val (primaryList, secondaryList) = when (choice) {
                        0 -> songNamesFromSpotify to fileTitles
                        1 -> fileTitles to songNamesFromSpotify
                        else -> throw Exception("Como diria o Thanos: 'impossível!'")
                    }

                    val songWithoutMatch = SongMatcher.confirmMatches(
                        SongProcessor.processSongs(primaryList, secondaryList, function), choice
                    )

                    if (songWithoutMatch.isNotEmpty()) {
                        File("songsWithoutMatch.txt").writeText(songWithoutMatch.joinToString("\n"))
                    }
                }
            } catch (e: Exception) {
                JOptionPaneUserInput.error(e)
            }
        }
    }
}
