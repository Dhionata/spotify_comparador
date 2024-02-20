import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

object SongProcessor {
    suspend fun processSongs(
        trimmedSongNamesFromSpotify: List<String>,
        fileTitlesFromRoot: List<String>,
        distanceCalculator: (String, String) -> Double
    ) = coroutineScope {
        val commonTitles = trimmedSongNamesFromSpotify.intersect(fileTitlesFromRoot.toSet())
        val filteredSongNamesFromSpotify = trimmedSongNamesFromSpotify - commonTitles
        val filteredFileTitlesFromRoot = fileTitlesFromRoot - commonTitles

        filteredSongNamesFromSpotify.map { songNameFromSpotify ->
            async {
                val distances = DoubleArray(filteredFileTitlesFromRoot.size)

                filteredFileTitlesFromRoot.mapIndexed { titlesIndex, title ->
                    val distance = distanceCalculator(songNameFromSpotify, title)
                    distances[titlesIndex] = distance
                }
                val distanceIndex = distances.indices.minByOrNull { distances[it] }
                Triple(
                    songNameFromSpotify, filteredFileTitlesFromRoot[distanceIndex ?: 0], distances[distanceIndex ?: 0]
                ).also { println(it) }
            }
        }.awaitAll()
    }
}
