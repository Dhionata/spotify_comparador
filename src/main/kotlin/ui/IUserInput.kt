package ui

import io.ktor.client.statement.*
import java.io.File
import java.nio.file.Paths
import javax.swing.JFileChooser

interface IUserInput {
    /**
     * Prompts the user to enter their Spotify ID.
     * @return The Spotify ID entered by the user.
     */
    fun getClientId(): String

    /**
     * Prompts the user to enter their Spotify Secret.
     * @return The Spotify Secret entered by the user.
     */
    fun getClientSecret(): String

    /**
     * Prompts the user to enter the URL of the playlist.
     * @return The URL of the playlist entered by the user.
     */
    fun getPlaylistUrl(): String

    /**
     * Displays a confirmation dialog to the user about a possible song match.
     * @param song1 The first song.
     * @param song2 The second song.
     * @param currentSongNumber The current song number.
     * @param totalSongs The total number of songs.
     * @param distance The distance between the two songs.
     * @param choice The choice of the user.
     * @return The result of the confirmation dialog.
     */
    fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int

    /**
     * Displays a confirmation dialog to the user asking if they want to save all non-perfect pairs without checking
     * one by one.
     * @return True if the user wants to save all non-perfect pairs without checking, false otherwise.
     */
    fun withoutConfirmDialog(): Boolean

    /**
     * Displays a list of options to the user.
     * @param options The options to be displayed.
     * @return The index of the selected option.
     */
    fun optionsList(options: Array<String>): Int

    /**
     * Displays a choice dialog to the user.
     * @param options The options to be displayed.
     * @return The index of the selected option.
     */
    fun choice(options: Array<String>): Int

    /**
     * Displays a dialog to the user indicating that the playlist was not found.
     * @return The result of the dialog.
     */
    fun playlistNotFound(): Int

    /**
     * Displays a dialog to the user indicating an unexpected flow when making a request.
     * @param response The response of the request.
     * @return The result of the dialog.
     */
    fun unexpectedFlow(response: HttpResponse): Int

    /**
     * Displays a file chooser to the user.
     * @param currentDirectory to select the current Directory of JFileChooser
     * @return The file chooser.
     */
    fun fileChooser(currentDirectory: File? = Paths.get(System.getProperty("user.home") + "\\Music").toFile()): JFileChooser

    /**
     * Displays an error dialog to the user.
     * @param e The exception that caused the error.
     */
    fun error(e: Exception)

    /**
     * Handles the closing of the dialog. If the result is JOptionPane.CLOSED_OPTION, the program will exit.
     * @param result The result of the dialog interaction.
     */
    fun handleCloseOption(result: Int)
}
