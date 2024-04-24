package ui

import io.ktor.client.statement.*
import javax.swing.JFileChooser

interface IUserInput {
    fun getClientId(): String
    fun getClientSecret(): String
    fun getPlaylistUrl(): String
    fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int

    fun withoutConfirmDialog(): Boolean
    fun choice(options: Array<String>): Int
    fun choice2(options2: Array<String>): Int
    fun playlistNotFound(): Int
    fun unexpectedFlow(response: HttpResponse): Int
    fun fileChooser(): JFileChooser
    fun error(e: Exception)
}
