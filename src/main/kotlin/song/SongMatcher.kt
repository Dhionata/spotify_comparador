package song

import DamerauLevenshteinDistance
import org.apache.commons.text.similarity.*
import song.contract.ISongMatcher
import ui.IUserInput
import ui.JOptionPaneUserInput.confirmDialog
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SongMatcher : ISongMatcher {

    override fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        return when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshteinDistance.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2) }
            4 -> { song1: String, song2: String -> LongestCommonSubsequenceDistance().apply(song1, song2).toDouble() }
            5 -> { song1: String, song2: String -> JaroWinklerDistance().apply(song1, song2) }

            else -> exitProcess(-1)
        }
    }

    override fun confirmMatches(
        matches: List<Triple<String, String, Double>>, choice: Int, userInput: IUserInput
    ): List<String> {
        return if (userInput.withoutConfirmDialog()) {
            matches.filterIndexed { index, (song1, song2, distance) ->
                val currentSongNumber = index + 1
                val dialogResult = confirmDialog(song1, song2, currentSongNumber, matches.size, distance, choice)
                dialogResult == JOptionPane.YES_OPTION
            }.map { it.first }
        } else {
            matches.map { it.first }
        }
    }
}
