import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SongMatcher {
    suspend fun choiceComparatorMethod(
        choice: Int, songNamesFromSpotify: List<String>, directoryPath: String? = null
    ): List<String> {
        val distanceMethod = when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshtein.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2) }

            else -> return listOf()
        }
        val fileTitles = SongRoot.fileTitles(directoryPath)

        return confirmMatches(
            SongProcessor.processSongs(
                songNamesFromSpotify, fileTitles, distanceMethod
            )
        )
    }

    private fun confirmMatches(
        matches: List<Triple<String, String, Double>>
    ): List<String> {
        val songsWithoutMatch = mutableListOf<String>()
        val totalSongs = matches.size
        matches.forEachIndexed { index, (songFromSpotify, titleFromRoot, distance) ->
            if (songFromSpotify !in songsWithoutMatch) {
                val currentSongNumber = index + 1
                val dialogResult =
                    confirmDialog(songFromSpotify, titleFromRoot, currentSongNumber, totalSongs, distance)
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
                "Song $currentSongNumber/$totalSongs/$remainingSongs",
                JOptionPane.YES_NO_OPTION
            )
        }
    }
}
