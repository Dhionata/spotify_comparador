package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class MethodOptionDto(
    val name: String,
    val description: String
)
