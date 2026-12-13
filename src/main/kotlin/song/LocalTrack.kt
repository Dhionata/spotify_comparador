package song

import java.io.File

/**
 * Represents a local audio track with its extracted title and underlying file on disk.
 */
data class LocalTrack(
    val title: String,
    val file: File
)
