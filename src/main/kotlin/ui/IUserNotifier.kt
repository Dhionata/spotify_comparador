package ui

import io.ktor.client.statement.HttpResponse

/**
 * Notifies the user about events, such as errors or application status.
 */
interface IUserNotifier {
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
     * Displays an error dialog to the user.
     * @param e The exception that caused the error.
     */
    fun error(e: Exception)
}
