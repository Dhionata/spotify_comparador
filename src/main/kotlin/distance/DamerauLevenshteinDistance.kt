package distance

import kotlin.collections.set
import kotlin.text.isEmpty

class DamerauLevenshteinDistance(
    private val deleteCost: Int = 1,
    private val insertCost: Int = 1,
    private val replaceCost: Int = 1,
    private val swapCost: Int = 1
) {

    init {
        check(deleteCost >= 0)
        check(insertCost >= 0)
        check(replaceCost >= 0)
        check(swapCost >= 0)
        check(2 * swapCost >= insertCost + deleteCost)
    }

    /**
     * Compute the Damerau-Levenshtein distance between the specified source
     * string and the specified target string.
     */
    fun apply(source: CharSequence, target: CharSequence): Int {
        if (source.isEmpty()) {
            return target.length * insertCost
        }
        if (target.isEmpty()) {
            return source.length * deleteCost
        }
        val table = Array(source.length) { IntArray(target.length) }
        val sourceIndexByCharacter = mutableMapOf<Char, Int>()
        if (source[0] != target[0]) {
            table[0][0] = minOf(replaceCost, deleteCost + insertCost)
        }
        sourceIndexByCharacter[source[0]] = 0
        for (i in 1..<source.length) {
            val deleteDistance = table[i - 1][0] + deleteCost
            val insertDistance = (i + 1) * deleteCost + insertCost
            val matchDistance = i * deleteCost + if (source[i] == target[0]) 0 else replaceCost
            table[i][0] = minOf(deleteDistance, insertDistance, matchDistance)
        }
        for (j in 1..<target.length) {
            val deleteDistance = table[0][j - 1] + insertCost
            val insertDistance = (j + 1) * insertCost + deleteCost
            val matchDistance = j * insertCost + if (source[0] == target[j]) 0 else replaceCost
            table[0][j] = minOf(deleteDistance, insertDistance, matchDistance)
        }
        for (i in 1..<source.length) {
            var maxSourceLetterMatchIndex = if (source[i] == target[0]) 0 else -1
            for (j in 1..<target.length) {
                val candidateSwapIndex = sourceIndexByCharacter[target[j]] ?: -1
                val jSwap = maxSourceLetterMatchIndex
                val deleteDistance = table[i - 1][j] + deleteCost
                val insertDistance = table[i][j - 1] + insertCost
                var matchDistance = table[i - 1][j - 1]
                if (source[i] != target[j]) {
                    matchDistance += replaceCost
                } else {
                    maxSourceLetterMatchIndex = j
                }
                var swapDistance = Integer.MAX_VALUE
                if (jSwap != -1) {
                    val preSwapCost =
                        if (candidateSwapIndex > 0 && jSwap > 0) table[candidateSwapIndex - 1][jSwap - 1] else 0
                    swapDistance =
                        preSwapCost + (i - candidateSwapIndex - 1) * deleteCost + (j - jSwap - 1) * insertCost + swapCost
                }
                table[i][j] = minOf(deleteDistance, insertDistance, matchDistance, swapDistance)
            }
            sourceIndexByCharacter[source[i]] = i
        }
        return table[source.length - 1][target.length - 1]
    }
}
