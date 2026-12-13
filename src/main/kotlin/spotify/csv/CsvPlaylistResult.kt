package spotify.csv

/**
 * Result of parsing a Spotify playlist CSV file.
 */
data class CsvPlaylistResult(
    val tracks: Set<String>,
    val totalRows: Int,
    val trackColumnName: String,
    val trackUrls: Map<String, String> = emptyMap()
)
