package song

import song.contract.ISongMatcher
import ui.IUserInteraction
import java.util.logging.Logger
import javax.swing.JOptionPane

class SongMatcher(
    private val comparatorMethods: Map<String, (String, String) -> Double>
) : ISongMatcher {

    private val logger = Logger.getLogger(this.javaClass.name)

    override fun choiceComparatorMethod(
        choice: Int
    ): (String, String) -> Double {
        val methodName = comparatorMethods.keys.toTypedArray()[choice]
        return comparatorMethods[methodName] ?: throw IllegalStateException("Invalid choice")
    }

    override fun confirmMatches(
        matches: Set<Triple<String, String, Double>>, choice: Int, userInteraction: IUserInteraction
    ): Set<String> {
        return if (userInteraction.withoutConfirmDialog()) {
            val immediateMatches =
                matches.filter { it.second == "" || it.third == Double.POSITIVE_INFINITY }.map { it.first }.also {
                    logger.info(it.toString())
                }

            val otherMatches = matches.filterNot { it.second == "" || it.third == Double.POSITIVE_INFINITY }
                .filterIndexed { index, (song1, song2, distance) ->
                    val currentSongNumber = index + 1
                    val dialogResult = userInteraction.confirmDialog(
                        song1, song2, currentSongNumber, matches.size, distance, choice
                    ).also {
                        logger.info(
                            when (it) {
                                1 -> {
                                    "$song2\nNão foi aceita como par de \n$song1"
                                }

                                0 -> {
                                    "\"$song2\nFoi aceita como par de \n$song1\""
                                }

                                else -> {
                                    "Programa encerrado em comparação de $song1 e $song2"
                                }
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
