import java.io.File
import javax.swing.JOptionPane

suspend fun main() {
    try {
        val trimmedSongNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse)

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
            SongMatcher.processSongs(trimmedSongNamesFromSpotify)
        } else {
            SongMatcher.choiceComparatorMethod(choice, trimmedSongNamesFromSpotify)
        }
        File("unfoundedSongs").writeText(matchedSongs.joinToString("\n"))
    } catch (e: Exception) {
        JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
    }
}
