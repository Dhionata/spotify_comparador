import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

object SongProcessor {
    /*ALMOST ZERO is the value, in my tests, that the cosine distance gives in some equal words.*/
    private const val ALMOST_ZERO: Double = 2.220446049250313E-16

    /**
     * Runs the song processing algorithm.
     *
     * @param songNamesFromSpotify the list of song names from Spotify
     * @param fileTitlesFromRoot the list of file titles from the root directory
     * @param distanceFunction the distance calculator function
     */
    suspend fun processSongs(
        songNamesFromSpotify: List<String>,
        fileTitlesFromRoot: List<String>,
        distanceFunction: (String, String) -> Double,
    ): List<Triple<String, String, Double>> = coroutineScope {
        val mapSongNamesFromSpotify = songNamesFromSpotify.map {
            it.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
        }
        val mapFileTitlesFromRoot = fileTitlesFromRoot.map {
            it.lowercase().replace(Regex("\\(.*?\\)| - .*"), "").trim()
        }

        mapSongNamesFromSpotify.map { songNameFromSpotify ->
            async {
                val pairWithDistances = mutableSetOf<Triple<String, String, Double>>()

                for (title in mapFileTitlesFromRoot) {
                    val distance = distanceFunction(songNameFromSpotify, title)
                    pairWithDistances.add(Triple(songNameFromSpotify, title, distance))
                    if (distance <= ALMOST_ZERO) {
                        return@async pairWithDistances.last()
                    }
                }

                return@async pairWithDistances.minByOrNull { it.third }!!
            }
        }.awaitAll().filter { it.third > ALMOST_ZERO }
    }
}
