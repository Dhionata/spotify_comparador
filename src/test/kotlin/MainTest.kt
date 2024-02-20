import kotlinx.coroutines.runBlocking
import java.io.File
import javax.swing.JOptionPane
import kotlin.test.Test

class MainTest {
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val directoryPath = "C:\\Users\\xiyun\\Music"

    @Test
    fun main() {
        try {
            runBlocking {
                val trimmedSongNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse, spotifyPlaylistLink)

                val options = arrayOf("Levenshtein", "Damerau-Levenshtein", "Jaccard", "Cosine", "All Mixed")
                val choice = JOptionPane.showOptionDialog(
                    null,
                    "Escolha um método de similaridade.",
                    "Escolha de Similaridade",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
                )

                val matchedSongs = if (choice == 4) {
                    SongMatcher.processSongs(
                        trimmedSongNamesFromSpotify, directoryPath
                    ).toSet()
                } else {
                    SongMatcher.choiceComparatorMethod(choice, trimmedSongNamesFromSpotify, directoryPath)
                }
                File("unfoundedSongs").writeText(matchedSongs.joinToString("\n"))
            }
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
            e.stackTrace
        }
    }
}
