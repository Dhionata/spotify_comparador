package song.contract

interface ISongProcessor {

    /**
     * Processes a song.
     *
     * @param primaryElement The primary element to process.
     * @param secondaryList The secondary list to process.
     * @param distanceFunction The distance function to use in processing.
     * @return A Triple containing the primary element, the secondary element, and the distance between them.
     */
    fun processSong(
        primaryElement: String, secondaryList: List<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double>

    /**
     * Processes multiple songs.
     *
     * @param primaryList The primary list of songs to process.
     * @param secondaryList The secondary list of songs to process.
     * @param distanceFunction The distance function to use in processing.
     * @return A list of Triple containing the primary element, the secondary element, and the distance between them
     * for each song.
     */
    suspend fun processSongs(
        primaryList: List<String>,
        secondaryList: List<String>,
        distanceFunction: (String, String) -> Double,
    ): List<Triple<String, String, Double>>

    /**
     * Removes perfect pairs from two lists.
     *
     * @param primaryListMap The primary list of elements.
     * @param secondaryListMap The secondary list of elements.
     * @return A pair of lists, each containing the elements that are not perfect pairs.
     */
    fun removePerfectPairs(
        primaryListMap: List<String>, secondaryListMap: List<String>
    ): Pair<List<String>, List<String>>

    /**
     * Lowercase and remove accents.
     *
     * @param title the name of the song
     * @return A String without accents and in lowercase
     */
    fun lowerCaseAndAccents(title: String): String
}
