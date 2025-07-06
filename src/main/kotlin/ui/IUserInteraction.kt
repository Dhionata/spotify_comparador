package ui

/**
 * Handles direct interaction with the user for choices and confirmations.
 */
interface IUserInteraction {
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
     * Handles the closing of the dialog. If the result is JOptionPane.CLOSED_OPTION, the program will exit.
     * @param result The result of the dialog interaction.
     */
    fun handleCloseOption(result: Int)
}
