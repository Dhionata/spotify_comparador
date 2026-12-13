package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class CsvUploadResponse(
    val trackCount: Int,
    val totalRows: Int,
    val trackColumn: String,
    val sampleTracks: List<String>
)
