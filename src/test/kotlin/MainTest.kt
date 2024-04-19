import kotlinx.coroutines.runBlocking
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import spotify.RequestSpotifySongs
import spotify.SpotifyResponse
import ui.JOptionPaneUserInput
import java.io.File
import java.nio.file.Paths
import javax.swing.JOptionPane
import kotlin.test.Test

class MainTest {
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val directoryPath = Paths.get(System.getProperty("user.home") + "\\Music").toString()

    @Test
    fun main() {
        try {
            runBlocking {
                val songNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse(), spotifyPlaylistLink)
                val fileTitles = SongRoot.fileTitles(directoryPath)

                val choice = JOptionPaneUserInput.choice(
                    arrayOf("Levenshtein", "Damerau-Levenshtein", "Jaccard", "Cosine")
                )

                val function = SongMatcher.choiceComparatorMethod(choice)

                val choice2 = JOptionPaneUserInput.choice2(arrayOf("Spotify", "Root"))

                val (primaryList, secondaryList) = when (choice2) {
                    0 -> songNamesFromSpotify to fileTitles
                    1 -> fileTitles to songNamesFromSpotify
                    else -> throw IllegalArgumentException("Opção inválida!")
                }

                val songWithoutMatch = SongMatcher.confirmMatches(
                    SongProcessor.processSongs(primaryList, secondaryList, function), choice2
                )

                if (songWithoutMatch.isNotEmpty()) {
                    File("songsWithoutMatch").writeText(songWithoutMatch.joinToString("\n"))
                }
            }
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
            e.stackTrace
        }
    }
}
