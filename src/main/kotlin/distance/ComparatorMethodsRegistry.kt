package distance

import org.apache.commons.text.similarity.CosineDistance
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.JaroWinklerDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import org.apache.commons.text.similarity.LongestCommonSubsequenceDistance

/**
 * Single source of truth for all supported string similarity algorithms (DRY).
 */
object ComparatorMethodsRegistry {
    private val levenshtein = LevenshteinDistance.getDefaultInstance()
    private val damerauLevenshtein = DamerauLevenshteinDistance()
    private val jaccard = JaccardDistance()
    private val cosine = CosineDistance()
    private val lcs = LongestCommonSubsequenceDistance()
    private val jaroWinkler = JaroWinklerDistance()

    val methods: List<ComparatorMethodInfo> = listOf(
        ComparatorMethodInfo(
            name = "Cosine",
            description = "Ótimo para títulos com palavras semelhantes ou em ordem diferente (0 = igual, 1 = diferente).",
            distanceFunction = { s1, s2 -> cosine.apply(s1, s2) }
        ),
        ComparatorMethodInfo(
            name = "Jaro-Winkler",
            description = "Prioriza prefixos iguais; rápido e eficaz para nomes curtos (0 = igual, 1 = diferente).",
            distanceFunction = { s1, s2 -> jaroWinkler.apply(s1, s2) }
        ),
        ComparatorMethodInfo(
            name = "Jaccard",
            description = "Compara a interseção de caracteres entre os títulos (0 = igual, 1 = diferente).",
            distanceFunction = { s1, s2 -> jaccard.apply(s1, s2) }
        ),
        ComparatorMethodInfo(
            name = "Levenshtein",
            description = "Conta inserções, remoções e substituições de caracteres.",
            distanceFunction = { s1, s2 -> levenshtein.apply(s1, s2).toDouble() }
        ),
        ComparatorMethodInfo(
            name = "Damerau-Levenshtein",
            description = "Similar a Levenshtein, mas também considera letras trocadas (erros de digitação).",
            distanceFunction = { s1, s2 -> damerauLevenshtein.apply(s1, s2).toDouble() }
        ),
        ComparatorMethodInfo(
            name = "Longest Common Subsequence",
            description = "Mede a diferença com base na maior subsequência comum de caracteres.",
            distanceFunction = { s1, s2 -> lcs.apply(s1, s2).toDouble() }
        )
    )

    val methodMap: Map<String, (String, String) -> Double> = methods.associate { it.name to it.distanceFunction }

    fun findByName(name: String): ComparatorMethodInfo? =
        methods.firstOrNull { it.name.equals(name, ignoreCase = true) }
}
