package song.contract

interface ISongProcessor {

    fun processSong(
        primaryElement: String, secondaryList: List<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double>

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
    ): List<Triple<String, String, Double>>
}
