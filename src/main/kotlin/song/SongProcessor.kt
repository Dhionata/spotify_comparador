package song

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

object SongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private const val ALMOST_ZERO: Double = 2.220446049250313E-16

    private fun processSong(
        primaryElement: String, secondaryList: List<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double> {
        val pairWithDistances = mutableSetOf<Triple<String, String, Double>>()

        for (secondaryElement in secondaryList) {
            val distance = distanceFunction(primaryElement, secondaryElement)
            pairWithDistances.add(Triple(primaryElement, secondaryElement, distance))
            if (distance <= ALMOST_ZERO) {
                return pairWithDistances.last()
            }
        }
        return if (pairWithDistances.distinctBy { it.third }.size > 1) {
            pairWithDistances.minByOrNull { it.third }!!
        } else {
            Triple(primaryElement, "", Double.POSITIVE_INFINITY)
        }
    }

    /**
     * Runs the song processing algorithm.
     *
     * @param primaryList the primary list of song names or file titles
     * @param secondaryList the secondary list of song names or file titles
     * @param distanceFunction the distance calculator function
     *
     * This function takes two lists of strings and a distance function as input. It processes each string in the
     * primary list against all strings in the secondary list using the provided distance function. The function returns
     * a list of triples, where each triple contains a string from the primary list, a string from the secondary list,
     * and the calculated distance between them.
     *
     * The function is designed to be flexible and can process either a list of song names from Spotify or a list of
     * file titles from the root directory as the primary list. The secondary list is the other list that is not chosen
     * as the primary list.
     *
     * The function uses Kotlin coroutines for efficient processing, especially when dealing with large lists.
     */
    suspend fun processSongs(
        primaryList: List<String>,
        secondaryList: List<String>,
        distanceFunction: (String, String) -> Double,
    ): List<Triple<String, String, Double>> = coroutineScope {
        val primaryListMap = primaryList.map {
            it.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
        }
        val mapSecondaryList = secondaryList.map {
            it.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
        }

        primaryListMap.map { primaryElement ->
            async {
                processSong(primaryElement, mapSecondaryList, distanceFunction)
            }
        }.awaitAll().filter { it.third > ALMOST_ZERO && it.second != "" }
    }
}
