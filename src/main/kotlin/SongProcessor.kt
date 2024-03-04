import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.apache.commons.text.similarity.CosineDistance

object SongProcessor {
    /**
     * Runs the song processing algorithm.
     *
     * @param songNamesFromSpotify the list of song names from Spotify
     * @param fileTitlesFromRoot the list of file titles from the root directory
     * @param distanceCalculator the distance calculator function
     */
    suspend fun processSongs(
        songNamesFromSpotify: List<String>,
        fileTitlesFromRoot: List<String>,
        distanceCalculator: (String, String) -> Double,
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

                mapFileTitlesFromRoot.map { title ->
                    val distance = distanceCalculator(songNameFromSpotify, title)
                    pairWithDistances.add(Triple(songNameFromSpotify, title, distance))
                }
                val minDistance = pairWithDistances.minByOrNull { it.third }!!.third

                val minDistances = pairWithDistances.filter { it.third == minDistance }

                val betterDistance = if (minDistances.size == 1) {
                    minDistances.first()
                } else {
                    minDistances.minByOrNull {
                        CosineDistance().apply(it.first, it.second)
                    }!!
                }

                betterDistance
            }
        }.awaitAll().filter { it.third != 0.0 }
    }
}
