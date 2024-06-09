package song.contract

/**
 * Interface for processing songs.
 */
interface ISongProcessor {

    /**
     * Processes a single song by comparing it to a set of other songs.
     *
     * @param primaryElement The primary song to be processed.
     * @param secondaryList The set of secondary songs to compare against.
     * @param distanceFunction The function to calculate the distance between two songs.
     * @return A Triple containing the primary song, the best matching secondary song, and the distance between them.
     */
    fun processSong(
        primaryElement: String, secondaryList: Set<String>, distanceFunction: (String, String) -> Double
    ): Triple<String, String, Double>

    /**
     * Processes multiple songs by comparing each song in the primary list to the secondary list.
     *
     * @param primaryList The set of primary songs to be processed.
     * @param secondaryList The set of secondary songs to compare against.
     * @param distanceFunction The function to calculate the distance between two songs.
     * @return A set of Triples, each containing a primary song, the best matching secondary song, and the distance
     * between them.
     */
    suspend fun processSongs(
        primaryList: Set<String>,
        secondaryList: Set<String>,
        distanceFunction: (String, String) -> Double,
    ): Set<Triple<String, String, Double>>

    /**
     * Converts a song title to lowercase and removes accents.
     *
     * @param title The name of the song.
     * @return The processed song title, in lowercase and without accents.
     */
    fun lowerCaseAndAccents(title: String): String
}
