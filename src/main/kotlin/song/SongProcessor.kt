package song

import song.contract.ISongProcessor
import java.text.Normalizer
import java.util.Collections
import java.util.logging.Logger

class SongProcessor : ISongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private val almostZeroForCosineDistance: Double = 2.220446049250313E-16
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun processSong(
        primaryElement: String, secondaryList: Set<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double> {
        val pairWithDistances = mutableSetOf<Triple<String, String, Double>>()

        for (secondaryElement in secondaryList) {
            val distance = distanceFunction(primaryElement, secondaryElement).also {
                logger.info("Distância dos pares <$primaryElement,$secondaryElement>: $it")
            }
            pairWithDistances.add(Triple(primaryElement, secondaryElement, distance))
            if (distance <= almostZeroForCosineDistance) {
                return pairWithDistances.last().also {
                    logger.info("Melhor par encontrado com distância $distance <= $almostZeroForCosineDistance")
                }
            }
        }
        return if (pairWithDistances.distinctBy { it.third }.size > 1) {
            pairWithDistances.minByOrNull { it.third }!!.also {
                logger.info("Par com menor distância $it")
            }
        } else {
            Triple(primaryElement, "", Double.POSITIVE_INFINITY).also {
                logger.info(
                    "Não foram encontrados pares satisfatórios para $primaryElement com ${
                        distanceFunction.javaClass.name
                    }"
                )
            }
        }
    }

    override suspend fun processSongs(
        primarySet: Set<String>,
        secondarySet: Set<String>,
        distanceFunction: (String, String) -> Double,
    ): Set<Triple<String, String, Double>> {
        val primarySetTransformed = primarySet.map { lowerCaseAndAccents(it) }.toSet()
        val secondarySetTransformed = secondarySet.map { lowerCaseAndAccents(it) }.toSet()

        val subtractedPrimarySet = primarySetTransformed.subtract(secondarySetTransformed)
        val subtractedSecondarySet = secondarySetTransformed.subtract(primarySetTransformed)

        val finalSet = Collections.synchronizedSet(mutableSetOf<Triple<String, String, Double>>())

        subtractedPrimarySet.parallelStream().forEach { primaryElement ->
            val bestPairDistance = processSong(primaryElement, subtractedSecondarySet, distanceFunction)
            if (bestPairDistance.third > almostZeroForCosineDistance) {
                finalSet.add(bestPairDistance).also { logger.info("Adicionado Tripla $it") }
            }
        }

        return finalSet.toSet()
    }

    override fun lowerCaseAndAccents(input: String): String {
        return input.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
            .let { Normalizer.normalize(it, Normalizer.Form.NFD) }
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
