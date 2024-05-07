import kotlinx.coroutines.runBlocking
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import spotify.SpotifySongsRequester
import ui.JOptionPaneUserInput
import java.io.File

fun main() {
    try {
        runBlocking {
            val songNamesFromSpotify = SpotifySongsRequester().makeRequest()
            val fileTitles = SongRoot.fileTitles()

            val options = arrayOf(
                "Levenshtein", "Damerau-Levenshtein", "Jaccard", "Cosine", "Longest Common Subsequence", "Jaro-Winkler"
            )
            val function = SongMatcher.choiceComparatorMethod(JOptionPaneUserInput.optionsList(options))

            val choice = JOptionPaneUserInput.choice(arrayOf("Spotify", "Root"))

            val (primaryList, secondaryList) = when (choice) {
                0 -> songNamesFromSpotify to fileTitles
                1 -> fileTitles to songNamesFromSpotify
                else -> throw Exception("Como diria o Thanos: \"impossível!\"")
            }

            val songWithoutMatch = SongMatcher.confirmMatches(
                SongProcessor.processSongs(primaryList, secondaryList, function), choice
            )

            if (songWithoutMatch.isNotEmpty()) {
                File("songsWithoutMatch.txt").writeText(songWithoutMatch.joinToString("\n"))
            }
        }
    } catch (e: Exception) {
        JOptionPaneUserInput.error(e)
    }
}
