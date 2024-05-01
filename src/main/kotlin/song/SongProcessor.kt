package song

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import song.contract.ISongProcessor

object SongProcessor : ISongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private const val ALMOST_ZERO: Double = 2.220446049250313E-16

    override fun processSong(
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

    override suspend fun processSongs(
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
