package ui.system

import java.io.File

/**
 * Contract for selecting a local directory via native OS dialog or Swing fallback.
 */
interface IDirectoryPicker {
    fun pickDirectory(initialDirectory: File? = null): File?
}
