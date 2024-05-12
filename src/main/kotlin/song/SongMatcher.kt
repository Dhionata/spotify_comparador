package song

import distance.DamerauLevenshteinDistance
import org.apache.commons.text.similarity.*
import song.contract.ISongMatcher
import ui.IUserInput
import javax.swing.JOptionPane

open class SongMatcher : ISongMatcher {

    override fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        return when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshteinDistance().apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2) }
            4 -> { song1: String, song2: String -> LongestCommonSubsequenceDistance().apply(song1, song2).toDouble() }
            5 -> { song1: String, song2: String -> JaroWinklerDistance().apply(song1, song2) }

            else -> throw IllegalStateException("'Como isso foi parar ai?!'")
        }
    }

    override fun confirmMatches(
        matches: List<Triple<String, String, Double>>, choice: Int, userInput: IUserInput
    ): List<String> {
        return if (userInput.withoutConfirmDialog()) {
            val immediateMatches =
                matches.filter { it.second == "" || it.third == Double.POSITIVE_INFINITY }.map { it.first }
            val otherMatches = matches.filterNot { it.second == "" || it.third == Double.POSITIVE_INFINITY }
                .filterIndexed { index, (song1, song2, distance) ->
                    val currentSongNumber = index + 1
                    val dialogResult = userInput.confirmDialog(
                        song1, song2, currentSongNumber, matches.size, distance, choice
                    )
                    dialogResult != JOptionPane.YES_OPTION
                }.map { it.first }
            immediateMatches + otherMatches
        } else {
            matches.map { it.first }
        }
    }
}
