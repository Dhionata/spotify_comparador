package distance

import kotlin.collections.set
import kotlin.text.isEmpty

object DamerauLevenshteinDistance {
    private const val DELETE_COST: Int = 1
    private const val INSERT_COST: Int = 1
    private const val REPLACE_COST: Int = 1
    private const val SWAP_COST: Int = 1

    init {
        check(DELETE_COST >= 0)
        check(INSERT_COST >= 0)
        check(REPLACE_COST >= 0)
        check(SWAP_COST >= 0)
        check(2 * SWAP_COST >= INSERT_COST + DELETE_COST)
    }

    /**
     * Compute the Damerau-Levenshtein distance between the specified source
     * string and the specified target string.
     */
    fun apply(source: String, target: String): Int {
        if (source.isEmpty()) {
            return target.length * INSERT_COST
        }
        if (target.isEmpty()) {
            return source.length * DELETE_COST
        }
        val table = Array(source.length) { IntArray(target.length) }
        val sourceIndexByCharacter = mutableMapOf<Char, Int>()
        if (source[0] != target[0]) {
            table[0][0] = minOf(REPLACE_COST, DELETE_COST + INSERT_COST)
        }
        sourceIndexByCharacter[source[0]] = 0
        for (i in 1..<source.length) {
            val deleteDistance = table[i - 1][0] + DELETE_COST
            val insertDistance = (i + 1) * DELETE_COST + INSERT_COST
            val matchDistance = i * DELETE_COST + if (source[i] == target[0]) 0 else REPLACE_COST
            table[i][0] = minOf(deleteDistance, insertDistance, matchDistance)
        }
        for (j in 1..<target.length) {
            val deleteDistance = table[0][j - 1] + INSERT_COST
            val insertDistance = (j + 1) * INSERT_COST + DELETE_COST
            val matchDistance = j * INSERT_COST + if (source[0] == target[j]) 0 else REPLACE_COST
            table[0][j] = minOf(deleteDistance, insertDistance, matchDistance)
        }
        for (i in 1..<source.length) {
            var maxSourceLetterMatchIndex = if (source[i] == target[0]) 0 else -1
            for (j in 1..<target.length) {
                val candidateSwapIndex = sourceIndexByCharacter[target[j]] ?: -1
                val jSwap = maxSourceLetterMatchIndex
                val deleteDistance = table[i - 1][j] + DELETE_COST
                val insertDistance = table[i][j - 1] + INSERT_COST
                var matchDistance = table[i - 1][j - 1]
                if (source[i] != target[j]) {
                    matchDistance += REPLACE_COST
                } else {
                    maxSourceLetterMatchIndex = j
                }
                var swapDistance = Integer.MAX_VALUE
                if (jSwap != -1) {
                    val preSwapCost =
                        if (candidateSwapIndex > 0 && jSwap > 0) table[candidateSwapIndex - 1][jSwap - 1] else 0
                    swapDistance =
                        preSwapCost + (i - candidateSwapIndex - 1) * DELETE_COST + (j - jSwap - 1) * INSERT_COST + SWAP_COST
                }
                table[i][j] = minOf(deleteDistance, insertDistance, matchDistance, swapDistance)
            }
            sourceIndexByCharacter[source[i]] = i
        }
        return table[source.length - 1][target.length - 1]
    }
}
