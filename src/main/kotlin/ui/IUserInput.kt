package ui

import io.ktor.client.statement.*

interface UserInput {
    fun getClientId(): String
    fun getClientSecret(): String
    fun getPlaylistUrl(): String
    fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int

    fun withoutConfirmDialog(): Boolean
    fun choice(options: Array<String>): Int
    fun choice2(options2: Array<String>): Int
    fun playlistNotFound()
    fun unexpectedFlow(response: HttpResponse)
}
