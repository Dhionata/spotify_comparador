package song

import DamerauLevenshteinDistance
import org.apache.commons.text.similarity.*
import ui.IUserInput
import ui.JOptionPaneUserInput
import ui.JOptionPaneUserInput.confirmDialog
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SongMatcher {
    /**
     * This function `choiceComparatorMethod` is used to select a specific method for comparing two songs based on the input choice.
     *
     * @param choice An integer representing the user's choice of comparison method.
     * @return A lambda function that takes two strings (representing songs) and returns a Double representing the comparison result.
     *
     * The choice parameter determines the comparison method as follows:
     * - 0: Levenshtein Distance - Measures the minimum number of single-character edits (insertions, deletions or substitutions) required to change one word into the other.
     * - 1: Damerau-Levenshtein Distance - Similar to Levenshtein but allows transposition of two adjacent characters.
     * - 2: Jaccard Distance - Measures dissimilarity between sample sets, defined as the size of the intersection divided by the size of the union of the sample sets.
     * - 3: Cosine Distance - Measures the cosine of the angle between two vectors, providing a measure of how similar they are.
     * - 4: Longest Common Subsequence Distance - Measures the length of the longest common subsequence between two strings. The higher the value, the more dissimilar the strings are.
     * - 5: Jaro-Winkler Distance - Measures the similarity between two strings, taking into account transpositions
     * of characters.
     *
     * @exception exitProcess If an invalid choice is provided.
     */
    fun choiceComparatorMethod(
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

    /**
     * The `confirmMatches` function is used to confirm the matches between songs.
     *
     * @param matches A list of triples where each triple contains two song titles (one from Spotify and one from the
     * root source, not necessarily in that order) and a distance metric.
     * @return A list of song titles that did not have match.
     *
     * This function iterates over the list of matches and for each match, it calls the `confirmDialog` function to
     * confirm the match.
     * If the user does not confirm the match, the song is added to the list of songs without a match.
     */
    fun confirmMatches(
        matches: List<Triple<String, String, Double>>, choice: Int, userInput: IUserInput = JOptionPaneUserInput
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
