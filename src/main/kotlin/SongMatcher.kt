import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object SongMatcher {

    private fun confirmMatches(
        matches: List<Pair<String, String>>
    ): List<String> {
        val confirmedSongs = mutableListOf<String>()
        val totalSongs = matches.size
        matches.forEachIndexed { index, (songFromSpotify, titleFromRoot) ->
            if (songFromSpotify !in confirmedSongs) {
                val currentSongNumber = index + 1
                val dialogResult = if (songFromSpotify.equals(titleFromRoot, true)) {
                    JOptionPane.YES_OPTION
                } else {
                    confirmDialog(songFromSpotify, titleFromRoot, currentSongNumber, totalSongs)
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

    suspend fun processSongs(
        trimmedSongNamesFromSpotify: List<String>, directoryPath: String? = null
    ): List<String> {
        val algorithms = listOf(
            Pair({ song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }, 5.0),
            Pair({ song1: String, song2: String -> DamerauLevenshtein.apply(song1, song2).toDouble() }, 5.0),
            Pair({ song1: String, song2: String -> JaccardDistance().apply(song1, song2) }, 0.5),
            Pair({ song1: String, song2: String -> CosineDistance().apply(song1, song2).toDouble() }, 2.0)
        )
        val rootTitles = SongRoot.fileTitles(directoryPath)
        val ranks = algorithms.mapIndexed { index, (algorithm, _) ->
            SongProcessor.processSongs(trimmedSongNamesFromSpotify, rootTitles, algorithm).sortedBy { it.third }
                .mapIndexed { rank, triple -> triple.copy(third = rank.toDouble()) to index }
        }

        val superRank = ranks.flatten().groupBy { it.first.first to it.first.second }.mapValues { (_, pairs) ->
            pairs.sumOf { (first, _) -> first.third.toInt() }
        }.toList().sortedBy { (_, value) -> value }.map { it.first }

        return confirmMatches(superRank)
    }

    suspend fun choiceComparatorMethod(
        choice: Int, trimmedSongNamesFromSpotify: List<String>, directoryPath: String? = null
    ): List<String> {
        val distanceCalculator = when (choice) {
            0 -> { song1: String, song2: String -> LevenshteinDistance().apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> DamerauLevenshtein.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> JaccardDistance().apply(song1, song2) }
            3 -> { song1: String, song2: String -> CosineDistance().apply(song1, song2).toDouble() }
            else -> return listOf()
        }

        val threshold = if (choice in listOf(0, 1)) 5.0 else if (choice in listOf(2)) 0.5 else 2.0
        return confirmMatchesWithMethod(
            SongProcessor.processSongs(
                trimmedSongNamesFromSpotify, SongRoot.fileTitles(directoryPath), distanceCalculator
            ), threshold
        )
    }

    private fun confirmMatchesWithMethod(
        matches: List<Triple<String, String, Double>>, thresholdDistance: Double
    ): List<String> {
        val confirmedSongs = mutableListOf<String>()
        val totalSongs = matches.size
        matches.forEachIndexed { index, (songFromSpotify, titleFromRoot, distance) ->
            val isPerfectMatch = distance == 0.0
            val isMatch = distance <= thresholdDistance
            if ((isPerfectMatch || isMatch) && songFromSpotify !in confirmedSongs) {
                val currentSongNumber = index + 1
                val dialogResult = if (songFromSpotify.equals(titleFromRoot, true)) {
                    JOptionPane.YES_OPTION
                } else {
                    confirmDialog(songFromSpotify, titleFromRoot, currentSongNumber, totalSongs)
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
        songFromSpotify: String, titleFromRoot: String, currentSongNumber: Int, totalSongs: Int
    ): Int {
        val remainingSongs = totalSongs - currentSongNumber
        return if (songFromSpotify.equals(titleFromRoot, true)) {
            JOptionPane.YES_OPTION
        } else {
            JOptionPane.showConfirmDialog(
                null,
                "Possible match for\n{Spotify}\n$songFromSpotify\nisfile\n{Root}\n${titleFromRoot}\nDo you agree?",
                "Song $currentSongNumber/$totalSongs/$remainingSongs",
                JOptionPane.YES_NO_OPTION
            )
        }
    }
}
