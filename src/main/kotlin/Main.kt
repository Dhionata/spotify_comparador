import java.io.File
import javax.swing.JOptionPane

suspend fun main() {
    try {
        val songNamesFromSpotify = RequestSpotifySongs.makeRequest(SpotifyResponse)
        val fileTitles = SongRoot.fileTitles()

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
    } catch (e: Exception) {
        JOptionPane.showMessageDialog(null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE)
    }
}
