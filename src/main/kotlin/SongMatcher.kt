import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SongMatcher {

    suspend fun choiceComparatorMethod(
        choice: Int, trimmedSongNamesFromSpotify: List<String>, directoryPath: String? = null
    ): List<String> {
        val distanceMethod = when (choice) {
            0 -> Pair({ song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }, 5.0)
            1 -> Pair({ song1: String, song2: String -> DamerauLevenshtein.apply(song1, song2).toDouble() }, 5.0)
            2 -> Pair({ song1: String, song2: String -> JaccardDistance().apply(song1, song2) }, 0.5)
            3 -> Pair({ song1: String, song2: String -> CosineDistance().apply(song1, song2).toDouble() }, 2.0)

            else -> return listOf()
        }
        val fileTitles = SongRoot.fileTitles(directoryPath)

        return confirmMatchesWithMethod(
            SongProcessor.processSongs(
                trimmedSongNamesFromSpotify, fileTitles, distanceMethod.first
            ), distanceMethod.second
        )
    }

    private fun confirmMatchesWithMethod(
        matches: List<Triple<String, String, Double?>>, thresholdDistance: Double
    ): List<String> {
        val confirmedSongs = mutableListOf<String>()
        val totalSongs = matches.size
        matches.forEachIndexed { index, (songFromSpotify, titleFromRoot, distance) ->
            val isPerfectMatch = distance == 0.0
            val isMatch = (distance ?: return@forEachIndexed) <= thresholdDistance
            if ((isPerfectMatch || isMatch) && songFromSpotify !in confirmedSongs) {
                val currentSongNumber = index + 1
                val dialogResult = if (songFromSpotify.equals(titleFromRoot, true)) {
                    JOptionPane.YES_OPTION
                } else {
                    confirmDialog(songFromSpotify, titleFromRoot, currentSongNumber, totalSongs, distance)
                }

                if (dialogResult == JOptionPane.NO_OPTION) {
                    confirmedSongs.add(songFromSpotify)
                } else if (dialogResult != JOptionPane.YES_OPTION) {
                    exitProcess(0)
                }
            }
        }
        return confirmedSongs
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
                "Song $currentSongNumber/$totalSongs/$remainingSongs",
                JOptionPane.YES_NO_OPTION
            )
        }
    }
}
