package ui

import data.ICredentialsRepository
import distance.ComparatorMethodsRegistry
import kotlinx.coroutines.runBlocking
import song.SongMatcher
import song.contract.ISongProcessor
import song.contract.ISongRoot
import spotify.SpotifySongsRequester
import spotify.csv.CsvPlaylistSongsProvider
import java.io.File
import java.util.logging.Logger

/**
 * Runs the legacy Swing (JOptionPane) workflow as a fallback when the default browser cannot be opened.
 */
class SwingFallbackRunner(
    private val credentialsRepository: ICredentialsRepository,
    private val csvProvider: CsvPlaylistSongsProvider,
    private val songRoot: ISongRoot,
    private val songProcessor: ISongProcessor,
    private val userInput: JOptionPaneUserInput = JOptionPaneUserInput()
) {
    private val logger = Logger.getLogger(this.javaClass.name)

    fun run() {
        val comparatorMethods = ComparatorMethodsRegistry.methodMap
        val songMatcher = SongMatcher(comparatorMethods)

        try {
            runBlocking {
                val sourceChoice = userInput.choosePlaylistSource()
                val songNamesFromSpotify = if (sourceChoice == 0) {
                    val csvFile = userInput.chooseCsvFile()
                    csvProvider.parseFromFile(csvFile).tracks
                } else {
                    val spotifySongsRequester = SpotifySongsRequester(credentialsRepository = credentialsRepository)
                    spotifySongsRequester.makeRequest()
                }

                val fileTitles = songRoot.fileTitles(userFileChooser = userInput)

                val options = comparatorMethods.keys.toTypedArray()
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
                    File("${if (choice == 0) "Spotify" else "Root"}SongsWithoutMatch$methodName${songsWithoutMatch.hashCode()}.txt")
                        .writeText(songsWithoutMatch.joinToString("\n"))
                }
            }
        } catch (e: Exception) {
            userInput.error(e)
            logger.info(e.toString())
        }
    }
}
