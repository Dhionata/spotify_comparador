package song

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import song.contract.ISongProcessor
import java.text.Normalizer

object SongProcessor : ISongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private const val ALMOST_ZERO_FOR_COSINE_DISTANCE: Double = 2.220446049250313E-16

    override fun processSong(
        primaryElement: String, secondaryList: List<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double> {
        val pairWithDistances = mutableSetOf<Triple<String, String, Double>>()

        for (secondaryElement in secondaryList) {
            val distance = distanceFunction(primaryElement, secondaryElement)
            pairWithDistances.add(Triple(primaryElement, secondaryElement, distance))
            if (distance <= ALMOST_ZERO_FOR_COSINE_DISTANCE) {
                return pairWithDistances.last()
            }
        }
        return if (pairWithDistances.distinctBy { it.third }.size > 1) {
            pairWithDistances.minByOrNull { it.third }!!
        } else {
            Triple(primaryElement, "", Double.POSITIVE_INFINITY)
        }
    }

    override suspend fun processSongs(
        primaryList: List<String>,
        secondaryList: List<String>,
        distanceFunction: (String, String) -> Double,
    ): List<Triple<String, String, Double>> = coroutineScope {
        var primaryListMap = primaryList.map { lowerCaseAndAccents(it) }
        var secondaryListMap = secondaryList.map { lowerCaseAndAccents(it) }

        val (filteredPrimaryListMap, filteredSecondaryListMap) = removePerfectPairs(primaryListMap, secondaryListMap)

        filteredPrimaryListMap.map { primaryElement ->
            async {
                processSong(primaryElement, filteredSecondaryListMap, distanceFunction)
            }
        }.awaitAll().filter { it.third > ALMOST_ZERO_FOR_COSINE_DISTANCE }
    }

    override fun removePerfectPairs(
        primaryListMap: List<String>, secondaryListMap: List<String>
    ): Pair<List<String>, List<String>> {
        val perfectPairs = primaryListMap.filter { primaryElement ->
            secondaryListMap.any { secondaryElement ->
                primaryElement.equals(secondaryElement, true)
            }
        }

        return Pair(primaryListMap.filterNot { it in perfectPairs }, secondaryListMap.filterNot { it in perfectPairs })
    }

    override fun lowerCaseAndAccents(input: String): String {
        return input.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
            .let { Normalizer.normalize(it, Normalizer.Form.NFD) }
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
