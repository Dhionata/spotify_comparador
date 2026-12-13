package ui.web.model

import kotlinx.serialization.Serializable

@Serializable
data class MatchCandidateDto(
    val primarySong: String,
    val secondarySong: String,
    val distance: Double,
    val spotifyUrl: String? = null,
    val localFilePath: String? = null
)
