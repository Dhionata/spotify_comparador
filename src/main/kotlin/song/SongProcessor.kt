package song

import song.contract.ISongProcessor
import java.text.Normalizer
import java.util.Collections
import java.util.logging.Logger

class SongProcessor : ISongProcessor {
    /* ALMOST ZERO is the value that the cosine distance can produce for identical strings due to floating-point math. */
    private val almostZeroForCosineDistance: Double = 2.220446049250313E-16
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun processSong(
        primaryElement: String,
        secondarySet: Set<String>,
        distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double> {
        if (secondarySet.isEmpty()) {
            return Triple(primaryElement, "", Double.POSITIVE_INFINITY)
        }

        var bestElement = ""
        var bestDistance = Double.POSITIVE_INFINITY
        var firstDistance = Double.NaN
        var hasDistinctDistances = false

        for (secondaryElement in secondarySet) {
            val distance = distanceFunction(primaryElement, secondaryElement)
            if (distance <= almostZeroForCosineDistance) {
                return Triple(primaryElement, secondaryElement, distance)
            }
            if (firstDistance.isNaN()) {
                firstDistance = distance
            } else if (distance != firstDistance) {
                hasDistinctDistances = true
            }
            if (distance < bestDistance) {
                bestDistance = distance
                bestElement = secondaryElement
            }
        }

        return if (hasDistinctDistances) {
            Triple(primaryElement, bestElement, bestDistance)
        } else {
            Triple(primaryElement, "", Double.POSITIVE_INFINITY)
        }
    }

    override suspend fun processSongs(
        primarySet: Set<String>,
        secondarySet: Set<String>,
        distanceFunction: (String, String) -> Double,
    ): Set<Triple<String, String, Double>> {
        val primarySetTransformed = primarySet.mapTo(HashSet(primarySet.size)) { lowerCaseAndAccents(it) }
        val secondarySetTransformed = secondarySet.mapTo(HashSet(secondarySet.size)) { lowerCaseAndAccents(it) }

        val subtractedPrimarySet = primarySetTransformed.subtract(secondarySetTransformed)
        val subtractedSecondarySet = secondarySetTransformed.subtract(primarySetTransformed)

        logger.info(
            "Processando ${subtractedPrimarySet.size} músicas contra ${subtractedSecondarySet.size} candidatas " +
                "(descartados ${primarySetTransformed.size - subtractedPrimarySet.size} matches exatos)."
        )

        val finalSet = Collections.synchronizedSet(HashSet<Triple<String, String, Double>>())

        subtractedPrimarySet.parallelStream().forEach { primaryElement ->
            val bestPairDistance = processSong(primaryElement, subtractedSecondarySet, distanceFunction)
            if (bestPairDistance.third > almostZeroForCosineDistance) {
                finalSet.add(bestPairDistance)
            }
        }

        return finalSet.toSet()
    }

    override fun lowerCaseAndAccents(title: String): String {
        val cleaned = title.lowercase()
            .replace(PARENTHESES_OR_DASH_REGEX, "")
            .trim()
        return Normalizer.normalize(cleaned, Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
    }

    companion object {
        private val PARENTHESES_OR_DASH_REGEX = Regex("\\(.*?\\)| - .*")
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }
}
