package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class FinalizeReviewRequest(
    val unmatchedSongs: List<String>,
    val baseList: String,
    val methodName: String
)
