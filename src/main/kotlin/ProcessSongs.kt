import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.apache.commons.text.similarity.JaccardDistance
import org.apache.commons.text.similarity.LevenshteinDistance
import javax.swing.JOptionPane
import kotlin.system.exitProcess


object Songs {
    private suspend fun processSongs(
        trimmedSongNames: List<String>, fileTitles: List<String>, distanceFunction: (String, String) -> Double
    ) = runBlocking {
        println(distanceFunction.javaClass)
        val commonTitles = trimmedSongNames.filter { songName ->
            fileTitles.any { title -> title.equals(songName, ignoreCase = true) }
        }
        val filteredSongNames = trimmedSongNames.filterNot { it in commonTitles }
        val filteredFileTitles = fileTitles.filterNot { it in commonTitles }
        val totalSongs = filteredSongNames.size

        val cache = mutableMapOf<Pair<String, String>, Double>() // Caching

        filteredSongNames.mapIndexed { index, songName ->
            async {
                val remainingSongs = totalSongs - index + 1

                println("\nProcessing song ${index + 1} of $totalSongs: $songName\nleft: $remainingSongs") // Log

                val distances = DoubleArray(filteredFileTitles.size) // Evitar a criação de objetos desnecessários.

                filteredFileTitles.mapIndexed { titlesIndex, title ->
                    val key = Pair(songName, title).also { println(it) }
                    val dist = cache[key] ?: distanceFunction(songName, title).also { cache[key] = it } // Caching

                    distances[titlesIndex] = dist.also { println("Distance = [$it]\n") }
                }

                val distanceIndex = distances.indices.minBy {
                    distances[it]
                }.also {
                    println(
                        "\nBest Distance for \"$songName\" is \"${filteredFileTitles[it]}\" with ${distances[it]} distance.\n"
                    )
                }

                Triple(
                    songName, filteredFileTitles[distanceIndex], distances[distanceIndex]
                )

            }
        }.awaitAll()
    }

    private fun confirmMatches(
        matches: List<Triple<String, String, Double>>, thresholdDistance: Double
    ): List<String> {
        println("confirmMatches foi chamado")
        val confirmedSongs = mutableListOf<String>()
        val totalSongs = matches.size

        matches.forEachIndexed { index, (song, title, distance) ->
            println("\nsong: $song\ntitle: $title\ndistance: $distance")
            val isPerfectMatch = distance == 0.0
            println("isPerfectMatch: $isPerfectMatch")
            val isMatch = distance <= thresholdDistance
            println("isMatch: $isMatch")
            if ((isPerfectMatch || isMatch) && song !in confirmedSongs) {
                val currentSongNumber = index + 1
                val remainingSongs = totalSongs - currentSongNumber
                val dialogResult = if (isPerfectMatch) {
                    JOptionPane.YES_OPTION
                } else {
                    JOptionPane.showConfirmDialog(
                        null,
                        "Possible match for song\n\'$song\'\nis file\n\'${title}\'\nwith a similarity of\n$distance\nDo you agree?",
                        "Song $currentSongNumber/$totalSongs/$remainingSongs",
                        JOptionPane.YES_NO_OPTION
                    )
                }
                println("dialogResult: $dialogResult")
                if (dialogResult == JOptionPane.YES_OPTION) {
                    confirmedSongs.add(song)
                } else if (dialogResult != JOptionPane.NO_OPTION) {
                    exitProcess(JOptionPane.NO_OPTION.hashCode())
                }
            }
        }

        return confirmedSongs
    }

    suspend fun choiceComparatorMethod(choice: Int, trimmedSongNames: List<String>): List<String> {
        return when (choice) {
            0 -> processSongs(trimmedSongNames, SongRoot.fileTitles()) { song1, song2 ->
                LevenshteinDistance.getDefaultInstance().apply(song1, song2).toDouble()
            }.let {
                confirmMatches(it, 5.0)
            }

            1 -> processSongs(trimmedSongNames, SongRoot.fileTitles()) { song1, song2 ->
                DamerauLevenshtein.compute(song1, song2).toDouble()
            }.let {
                confirmMatches(it, 5.0)
            }

            2 -> processSongs(trimmedSongNames, SongRoot.fileTitles()) { song1, song2 ->
                JaccardDistance().apply(song1, song2)
            }.let {
                confirmMatches(it, 0.5)
            }

            else -> {
                listOf()
            }
        }
    }

}
