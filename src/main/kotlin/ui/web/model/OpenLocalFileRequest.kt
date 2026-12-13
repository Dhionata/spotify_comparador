package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class OpenLocalFileRequest(
    val path: String
)
