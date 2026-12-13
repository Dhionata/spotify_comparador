package distance

/**
 * Metadata and implementation for a string distance comparator algorithm.
 */
data class ComparatorMethodInfo(
    val name: String,
    val description: String,
    val distanceFunction: (String, String) -> Double
)
