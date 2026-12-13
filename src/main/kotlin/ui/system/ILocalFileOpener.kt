package ui.system

import java.io.File

/**
 * Contract for opening a local file in the user's default system application (e.g., default media player).
 */
interface ILocalFileOpener {
    /**
     * Attempts to open [file] using the OS default handler.
     * @return true if the launch succeeded, false otherwise.
     */
    fun openFile(file: File): Boolean
}
