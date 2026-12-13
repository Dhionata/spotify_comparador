package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class DirectoryValidationRequest(
    val path: String
)
