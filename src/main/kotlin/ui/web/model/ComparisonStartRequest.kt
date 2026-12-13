package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class ComparisonStartRequest(
    val sourceType: String,
    val playlistUrl: String = "",
    val clientId: String = "",
    val clientSecret: String = "",
    val directoryPath: String,
    val methodName: String,
    val baseList: String,
    val reviewManually: Boolean = true
)
