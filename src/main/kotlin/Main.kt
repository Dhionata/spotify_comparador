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
            val method = JOptionPaneUserInput.optionsList(options)
            val function = SongMatcher.choiceComparatorMethod(method)
            val methodName = options[method]

            val choice = JOptionPaneUserInput.choice(arrayOf("Spotify", "Root"))

            val (primaryList, secondaryList) = if (choice == 0) {
                songNamesFromSpotify to fileTitles
            } else {
                fileTitles to songNamesFromSpotify
            }

            val songWithoutMatch = SongMatcher.confirmMatches(
                SongProcessor.processSongs(primaryList, secondaryList, function), choice
            )

            if (songWithoutMatch.isNotEmpty()) {
                File(
                    "${
                        if (choice == 0) "Spotify" else "Root"
                    }SongsWithoutMatch$methodName${songWithoutMatch.hashCode()}.txt"
                ).writeText(songWithoutMatch.joinToString("\n"))
            }
        }
    } catch (e: Exception) {
        JOptionPaneUserInput.error(e)
    }
}
