package ui.web.model

import kotlinx.serialization.Serializable
import ui.theme.SystemAccentColorResult

@Serializable
data class AppBootstrapResponse(
    val exportifyUrl: String,
    val systemAccent: SystemAccentColorResult,
    val methods: List<MethodOptionDto>,
    val hasSavedCredentials: Boolean,
    val defaultMusicDirectory: String
)
