package ui

import java.io.File
import java.nio.file.Paths

/**
 * Provides a mechanism for the user to select files from the filesystem.
 */
interface IFileChooser {
    /**
     * Displays a mechanism for the user to select a directory.
     * @param currentDirectory to select the current Directory
     * @return The selected directory as a File object, or null if no selection was made.
     */
    fun chooseDirectory(currentDirectory: File? = Paths.get(System.getProperty("user.home") + "\\Music").toFile()): File?
}
