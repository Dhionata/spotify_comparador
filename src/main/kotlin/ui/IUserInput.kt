package ui

import io.ktor.client.statement.*
import javax.swing.JFileChooser

interface IUserInput {
    fun getClientId(): String
    fun getClientSecret(): String
    fun getPlaylistUrl(): String

    /**
     * The `confirmDialog` function is used to display a dialog to the user to confirm a match between a song from
     * Spotify and a song from the root source.
     *
     * @param song1 The title of the song from Spotify.
     * @param song2 The title of the song from the root source.
     * @param currentSongNumber The current song number in the list of matches.
     * @param totalSongs The total number of songs in the list of matches.
     * @param distance The distance metric between the song from Spotify and the song from the root source.
     * @param choice The choice between Spotify and Root as a basis for comparison
     * @return An integer representing the option chosen by the user in the dialog.
     *
     * This function displays a dialog to the user with the titles of the songs and the distance metric. The user can
     * confirm the match or reject it. If the titles of the songs are equal, the function automatically confirms the
     * match.
     */
    fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int

    fun withoutConfirmDialog(): Boolean
    fun optionsList(options: Array<String>): Int
    fun choice(options: Array<String>): Int
    fun playlistNotFound(): Int
    fun unexpectedFlow(response: HttpResponse): Int
    fun fileChooser(): JFileChooser
    fun error(e: Exception)
}
