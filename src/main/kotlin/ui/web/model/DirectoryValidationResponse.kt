package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class DirectoryValidationResponse(
    val valid: Boolean,
    val path: String,
    val audioFileCount: Int,
    val message: String
)
