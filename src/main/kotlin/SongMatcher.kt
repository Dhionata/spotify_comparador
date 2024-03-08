import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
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
     *
     * @throws IllegalArgumentException If an invalid choice is provided.
     */
    fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        return when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshtein.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2) }

            else -> throw IllegalArgumentException("Invalid choice")
        }
    }

    fun confirmMatches(
        matches: List<Triple<String, String, Double>>
    ): List<String> {
        val songsWithoutMatch = mutableListOf<String>()

        matches.forEachIndexed { index, (songFromSpotify, titleFromRoot, distance) ->
            if (songFromSpotify !in songsWithoutMatch) {
                val currentSongNumber = index + 1
                val dialogResult =
                    confirmDialog(songFromSpotify, titleFromRoot, currentSongNumber, matches.size, distance)
                if (dialogResult == JOptionPane.NO_OPTION) {
                    songsWithoutMatch.add(songFromSpotify)
                } else if (dialogResult != JOptionPane.YES_OPTION) {
                    exitProcess(0)
                }
            }
        }
        return songsWithoutMatch
    }

    private fun confirmDialog(
        songFromSpotify: String, titleFromRoot: String, currentSongNumber: Int, totalSongs: Int, distance: Double
    ): Int {
        val remainingSongs = totalSongs - currentSongNumber
        return if (songFromSpotify.equals(titleFromRoot, true)) {
            JOptionPane.YES_OPTION
        } else {
            JOptionPane.showConfirmDialog(
                null,
                "Possible match for\n{Spotify}\n$songFromSpotify\n{Root}\n${titleFromRoot}\nDistance $distance\nDo you agree ?",
                "Song $currentSongNumber/$remainingSongs/$totalSongs",
                JOptionPane.YES_NO_OPTION
            )
        }
    }
}
