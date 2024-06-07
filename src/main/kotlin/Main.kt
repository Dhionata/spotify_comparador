import kotlinx.coroutines.runBlocking
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import song.contract.ISongMatcher
import song.contract.ISongProcessor
import song.contract.ISongRoot
import spotify.SpotifySongsRequester
import spotify.contract.ISpotifySongsRequester
import ui.IUserInput
import ui.JOptionPaneUserInput
import java.io.File

fun main() {
    val userInput: IUserInput = JOptionPaneUserInput()
    val songMatcher: ISongMatcher = SongMatcher()
    val spotifySongsRequester: ISpotifySongsRequester = SpotifySongsRequester()
    val songRoot: ISongRoot = SongRoot()
    val songProcessor: ISongProcessor = SongProcessor()

    try {
        runBlocking {
            val songNamesFromSpotify = spotifySongsRequester.makeRequest()
            val fileTitles = songRoot.fileTitles()

            val options = arrayOf(
                "Levenshtein", "Damerau-Levenshtein", "Jaccard", "Cosine", "Longest Common Subsequence", "Jaro-Winkler"
            )
            val method = userInput.optionsList(options)
            val function = songMatcher.choiceComparatorMethod(method)
            val methodName = options[method]

            val choice = userInput.choice(arrayOf("Spotify", "Root"))

            val (primaryList, secondaryList) = if (choice == 0) {
                songNamesFromSpotify to fileTitles
            } else {
                fileTitles to songNamesFromSpotify
            }

            val songsWithoutMatch = songMatcher.confirmMatches(
                songProcessor.processSongs(primaryList, secondaryList, function), choice
            )

            if (songsWithoutMatch.isNotEmpty()) {
                File(
                    "${
                        if (choice == 0) "Spotify" else "Root"
                    }SongsWithoutMatch$choice$methodName${songsWithoutMatch.hashCode()}.txt"
                ).writeText(songsWithoutMatch.joinToString("\n"))
            }
        }
    } catch (e: Exception) {
        userInput.error(e)
    }
}
