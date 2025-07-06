import data.PreferencesCredentialsRepository
import distance.DamerauLevenshteinDistance
import kotlinx.coroutines.runBlocking
import org.apache.commons.text.similarity.*
import org.junit.jupiter.api.Assertions
import song.SongMatcher
import song.SongProcessor
import song.SongRoot
import song.contract.ISongMatcher
import song.contract.ISongProcessor
import song.contract.ISongRoot
import spotify.SpotifySongsRequester
import spotify.contract.ISpotifySongsRequester
import ui.JOptionPaneUserInput
import java.io.File
import java.util.logging.Logger
import kotlin.test.Test

class MainTest {
    private val logger = Logger.getLogger(this.javaClass.name)
    private val spotifyPlaylistLink = "https://open.spotify.com/playlist/02BUWqOkkAWvpq9PX80ipF?si=2813086dc6354ed3"
    private val userInput = JOptionPaneUserInput()

    private val comparatorMethods: Map<String, (String, String) -> Double> = mapOf(
        "Levenshtein" to { s1: String, s2: String -> LevenshteinDistance.getDefaultInstance().apply(s1, s2).toDouble() },
        "Damerau-Levenshtein" to { s1: String, s2: String -> DamerauLevenshteinDistance().apply(s1, s2).toDouble() },
        "Jaccard" to { s1: String, s2: String -> JaccardDistance().apply(s1, s2) },
        "Cosine" to { s1: String, s2: String -> CosineDistance().apply(s1, s2) },
        "Longest Common Subsequence" to { s1: String, s2: String -> LongestCommonSubsequenceDistance().apply(s1, s2).toDouble() },
        "Jaro-Winkler" to { s1: String, s2: String -> JaroWinklerDistance().apply(s1, s2) }
    )

    private val songMatcher: ISongMatcher = SongMatcher(comparatorMethods)
    private val credentialsRepository = PreferencesCredentialsRepository()
    private val spotifySongsRequester: ISpotifySongsRequester = SpotifySongsRequester(credentialsRepository = credentialsRepository)
    private val songRoot: ISongRoot = SongRoot()
    private val songProcessor: ISongProcessor = SongProcessor()

    @Test
    fun main() {
        Assertions.assertDoesNotThrow {
            try {
                runBlocking {
                    val songNamesFromSpotify = spotifySongsRequester.makeRequest(spotifyPlaylistLink)

                    logger.info {
                        songNamesFromSpotify.joinToString("\n")
                    }

                    val fileTitles = songRoot.fileTitles(userFileChooser = userInput)

                    val options = arrayOf(
                        "Levenshtein",
                        "Damerau-Levenshtein",
                        "Jaccard",
                        "Cosine",
                        "Longest Common Subsequence",
                        "Jaro-Winkler"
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
                        songProcessor.processSongs(primaryList, secondaryList, function), choice, userInput
                    )

                    if (songsWithoutMatch.isNotEmpty()) {
                        logger.info("Set das músicas já processadas\n$songsWithoutMatch")
                        File(
                            "${
                                if (choice == 0) "Spotify" else "Root"
                            }SongsWithoutMatch$methodName${songsWithoutMatch.hashCode()}.txt"
                        ).writeText(songsWithoutMatch.joinToString("\n"))
                    }
                }
            } catch (e: Exception) {
                userInput.error(e)
            }
        }
    }
}
