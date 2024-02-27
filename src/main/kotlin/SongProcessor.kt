import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

object SongProcessor {
    suspend fun processSongs(
        songNamesFromSpotify: List<String>,
        fileTitlesFromRoot: List<String>,
        distanceCalculator: (String, String) -> Double,
    ) = coroutineScope {
        val trimmedSongNamesFromSpotify = songNamesFromSpotify.map { it.trim().lowercase() }
        val trimmedFileTitlesFromRoot = fileTitlesFromRoot.map { it.trim().lowercase() }

        val commonTitles = trimmedSongNamesFromSpotify.intersect(trimmedFileTitlesFromRoot.toSet())
        val filteredSongNamesFromSpotify = trimmedSongNamesFromSpotify - commonTitles
        val filteredFileTitlesFromRoot = trimmedFileTitlesFromRoot - commonTitles

        filteredSongNamesFromSpotify.map { songNameFromSpotify ->
            async {
                val distances = DoubleArray(filteredFileTitlesFromRoot.size)

                filteredFileTitlesFromRoot.mapIndexed { titlesIndex, title ->
                    val distance = distanceCalculator(songNameFromSpotify, title)
                    distances[titlesIndex] = distance
                }
                val distanceIndex = distances.indices.minByOrNull { distances[it] }
                Triple(
                    songNameFromSpotify, filteredFileTitlesFromRoot[distanceIndex!!], distances[distanceIndex]
                ).also { println(it) }
            }
        }.awaitAll()
    }
}
