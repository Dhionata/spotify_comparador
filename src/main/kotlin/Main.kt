import java.io.File
import javax.swing.JOptionPane

suspend fun main() {

    val trimmedSongNames = RequestSpotifySongs.makeRequest()

    val options = arrayOf("Levenshtein", "Damerau-Levenshtein", "Jaccard")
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

    val matchedSongs = Songs.choiceComparatorMethod(choice, trimmedSongNames)

    val unmatchedSongs = trimmedSongNames.filter { it !in matchedSongs }
    File("unmatched_songs.txt").writeText(unmatchedSongs.joinToString("\n"))
}
