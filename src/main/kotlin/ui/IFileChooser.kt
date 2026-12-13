package ui

import java.io.File
import java.nio.file.Paths
import javax.swing.JFileChooser

/**
 * Provides a mechanism for the user to select files from the filesystem.
 */
interface IFileChooser {
    /**
     * Displays a file chooser to the user.
     * @param currentDirectory to select the current Directory of JFileChooser
     * @return The file chooser.
     */
    fun fileChooser(currentDirectory: File? = Paths.get(System.getProperty("user.home") + "\\Music").toFile()): JFileChooser
}
