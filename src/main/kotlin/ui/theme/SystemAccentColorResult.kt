package ui.theme

import kotlinx.serialization.Serializable

/**
 * Represents the result of querying the OS predominant/accent color.
 */
@Serializable
data class SystemAccentColorResult(
    val available: Boolean,
    val hexColor: String? = null,
    val reason: String? = null
)
