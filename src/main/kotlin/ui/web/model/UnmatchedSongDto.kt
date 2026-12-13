package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class UnmatchedSongDto(
    val title: String,
    val spotifyUrl: String? = null,
    val localFilePath: String? = null
)
