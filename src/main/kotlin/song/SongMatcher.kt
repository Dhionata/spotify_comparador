package song

import distance.DamerauLevenshteinDistance
import org.apache.commons.text.similarity.*
import song.contract.ISongMatcher
import ui.IUserInput
import java.util.logging.Logger
import javax.swing.JOptionPane

class SongMatcher : ISongMatcher {

    private val logger = Logger.getLogger(this.javaClass.name)
    private val levenshtein = LevenshteinDistance.getDefaultInstance()
    private val damerauLevenshtein = DamerauLevenshteinDistance()
    private val jaccard = JaccardDistance()
    private val cosine = CosineDistance()
    private val lcs = LongestCommonSubsequenceDistance()
    private val jaroWinkler = JaroWinklerDistance()

    override fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        return when (choice) {
            0 -> { song1: String, song2: String -> levenshtein.apply(song1, song2).toDouble() }
            1 -> { song1: String, song2: String -> damerauLevenshtein.apply(song1, song2).toDouble() }
            2 -> { song1: String, song2: String -> jaccard.apply(song1, song2) }
            3 -> { song1: String, song2: String -> cosine.apply(song1, song2) }
            4 -> { song1: String, song2: String -> lcs.apply(song1, song2).toDouble() }
            5 -> { song1: String, song2: String -> jaroWinkler.apply(song1, song2) }
            else -> throw IllegalStateException("'Como isso foi parar ai?!'")
        }
    }

    override fun confirmMatches(
        matches: Set<Triple<String, String, Double>>, choice: Int, userInput: IUserInput
    ): Set<String> {
        return if (userInput.withoutConfirmDialog()) {
            val immediateMatches =
                matches.filter { it.second == "" || it.third == Double.POSITIVE_INFINITY }.map { it.first }.also {
                    logger.info(it.toString())
                }

            val otherMatches = matches.filterNot { it.second == "" || it.third == Double.POSITIVE_INFINITY }
                .filterIndexed { index, (song1, song2, distance) ->
                    val currentSongNumber = index + 1
                    val dialogResult = userInput.confirmDialog(
                        song1, song2, currentSongNumber, matches.size, distance, choice
                    ).also {
                        logger.info(
                            if (it == 1) {
                                "$song2\nNão foi aceita como par de \n$song1"
                            } else if (it == 0) {
                                "\"$song2\nFoi aceita como par de \n$song1\""
                            } else {
                                "Programa encerrado em comparação de $song1 e $song2"
                            }
                        )
                    }
                    dialogResult != JOptionPane.YES_OPTION
                }.map { it.first }

            immediateMatches.union(otherMatches)
        } else {
            matches.map { it.first }.toSet()
        }
    }
}
