package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class ComparisonResultResponse(
    val totalSpotify: Int,
    val totalLocal: Int,
    val exactMatches: Int,
    val candidatesForReview: List<MatchCandidateDto>,
    val immediateUnmatched: List<String>,
    val unmatchedSongs: List<String>,
    val unmatchedItems: List<UnmatchedSongDto> = emptyList(),
    val savedFileName: String? = null,
    val elapsedMs: Long
)
