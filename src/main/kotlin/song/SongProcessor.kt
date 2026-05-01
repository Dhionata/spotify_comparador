package song

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import song.contract.ISongProcessor
import java.text.Normalizer
import java.util.logging.Logger

class SongProcessor : ISongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private val almostZeroForCosineDistance: Double = 2.220446049250313E-16
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun processSong(
        primaryElement: String, secondarySet: Set<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double> {
        var minDistance = Double.POSITIVE_INFINITY
        var bestMatch = ""

        for (secondaryElement in secondarySet) {
            val distance = distanceFunction(primaryElement, secondaryElement).also {
                logger.info("Distância dos pares <$primaryElement,$secondaryElement>: $it")
            }
            if (distance <= almostZeroForCosineDistance) {
                logger.info("Melhor par encontrado com distância $distance <= $almostZeroForCosineDistance")
                return Triple(primaryElement, secondaryElement, distance)
            }
            if (distance < minDistance) {
                minDistance = distance
                bestMatch = secondaryElement
            }
        }
        
        return if (minDistance != Double.POSITIVE_INFINITY) {
            val bestPair = Triple(primaryElement, bestMatch, minDistance)
            logger.info("Par com menor distância $bestPair")
            bestPair
        } else {
            logger.info(
                "Não foram encontrados pares satisfatórios para $primaryElement com ${distanceFunction.javaClass.name}"
            )
            Triple(primaryElement, "", Double.POSITIVE_INFINITY)
        }
    }

    override suspend fun processSongs(
        primarySet: Set<String>,
        secondarySet: Set<String>,
        distanceFunction: (String, String) -> Double,
    ): Set<Triple<String, String, Double>> = coroutineScope {
        val primarySetTransformed = primarySet.map { lowerCaseAndAccents(it) }.toSet()
        val secondarySetTransformed = secondarySet.map { lowerCaseAndAccents(it) }.toSet()

        val subtractedPrimarySet = primarySetTransformed.subtract(secondarySetTransformed)
        val subtractedSecondarySet = secondarySetTransformed.subtract(primarySetTransformed)

        val deferredResults = subtractedPrimarySet.map { primaryElement ->
            async(Dispatchers.Default) {
                val bestPairDistance = processSong(primaryElement, subtractedSecondarySet, distanceFunction)
                if (bestPairDistance.third > almostZeroForCosineDistance) {
                    logger.info("Adicionado Tripla $bestPairDistance")
                    bestPairDistance
                } else {
                    null
                }
            }
        }

        deferredResults.awaitAll().filterNotNull().toSet()
    }

    override fun lowerCaseAndAccents(title: String): String {
        return title.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
            .let { Normalizer.normalize(it, Normalizer.Form.NFD) }
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
