package song

import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import javax.swing.JOptionPane
import kotlin.collections.forEachIndexed
import kotlin.system.exitProcess
import kotlin.text.equals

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
     *
     * @throws IllegalArgumentException If an invalid choice is provided.
     */
    fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        return when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshteinDistance.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2) }

            else -> exitProcess(0)
        }
    }

    /**
     * The `confirmMatches` function is used to confirm the matches between songs from Spotify and a root source.
     *
     * @param matches A list of triples where each triple contains two song titles (one from Spotify and one from the
     * root source, not necessarily in that order) and a distance metric.
     * @return A list of song titles from Spotify that did not match with the root source.
     *
     * This function iterates over the list of matches and for each match, it checks if the song from Spotify is already
     * in the list of songs without a match. If it's not, it calls the `confirmDialog` function to confirm the match.
     * If the user does not confirm the match, the song from Spotify is added to the list of songs without a match.
     */
    fun confirmMatches(
        matches: List<Triple<String, String, Double>>, choice: Int
    ): List<String> {
        val songsWithoutMatch = mutableListOf<String>()

        matches.forEachIndexed { index, (song1, song2, distance) ->
            if (song1 !in songsWithoutMatch) {
                val currentSongNumber = index + 1
                if (song2 == "") {
                    songsWithoutMatch.add(song1)
                } else {
                    val dialogResult = confirmDialog(song1, song2, currentSongNumber, matches.size, distance, choice)
                    if (dialogResult == JOptionPane.NO_OPTION) {
                        songsWithoutMatch.add(song1)
                    } else if (dialogResult != JOptionPane.YES_OPTION) {
                        exitProcess(0)
                    }
                }
            }
        }
        return songsWithoutMatch
    }

    /**
     * The `confirmDialog` function is used to display a dialog to the user to confirm a match between a song from
     * Spotify and a song from the root source.
     *
     * @param song1 The title of the song from Spotify.
     * @param song2 The title of the song from the root source.
     * @param currentSongNumber The current song number in the list of matches.
     * @param totalSongs The total number of songs in the list of matches.
     * @param distance The distance metric between the song from Spotify and the song from the root source.
     * @param choice The choice between Spotify and Root as a basis for comparison
     * @return An integer representing the option chosen by the user in the dialog.
     *
     * This function displays a dialog to the user with the titles of the songs and the distance metric. The user can
     * confirm the match or reject it. If the titles of the songs are equal, the function automatically confirms the
     * match.
     */
    private fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int {
        val remainingSongs = totalSongs - currentSongNumber
        return if (song1.equals(song2, true)) {
            JOptionPane.YES_OPTION
        } else {
            JOptionPane.showConfirmDialog(
                null,
                "Possible match for\n${
                    if (choice == 0) {
                        "{Spotify}"
                    } else {
                        "{Root}"
                    }
                }\n$song1\n${
                    if (choice == 1) {
                        "{Spotify}"
                    } else {
                        "{Root}"
                    }
                }\n${song2}\nDistance $distance\nDo you agree ?",
                "Song $currentSongNumber/$remainingSongs/$totalSongs",
                JOptionPane.YES_NO_OPTION
            )
        }
    }
}
