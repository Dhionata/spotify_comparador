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
                val songNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse, spotifyPlaylistLink)
                val fileTitles = SongRoot.fileTitles(directoryPath)

                val options = arrayOf("Levenshtein", "Damerau-Levenshtein", "Jaccard", "Cosine")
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

                val function = SongMatcher.choiceComparatorMethod(choice)
                val songWithoutMatch =
                    SongMatcher.confirmMatches(SongProcessor.processSongs(songNamesFromSpotify, fileTitles, function))
                File("songsWithoutMatch").writeText(songWithoutMatch.joinToString("\n"))
            }
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
            e.stackTrace
        }
    }
}
