package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class FinalizeReviewResponse(
    val savedFileName: String?,
    val totalUnmatched: Int,
    val unmatchedSongs: List<String>,
    val unmatchedItems: List<UnmatchedSongDto> = emptyList()
)
