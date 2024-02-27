import java.io.File
import javax.swing.JOptionPane

suspend fun main() {
    try {
        val trimmedSongNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse)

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

        val matchedSongs = SongMatcher.choiceComparatorMethod(choice, trimmedSongNamesFromSpotify)
        File("unfoundedSongs").writeText(matchedSongs.joinToString("\n"))
    } catch (e: Exception) {
        JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
    }
}
