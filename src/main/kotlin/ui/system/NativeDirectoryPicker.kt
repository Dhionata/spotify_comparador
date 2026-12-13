package ui.system

import java.io.File
import java.util.logging.Logger
import javax.swing.JFileChooser
import javax.swing.UIManager

/**
 * Cross-platform native directory picker with Swing JFileChooser fallback.
 */
class NativeDirectoryPicker : IDirectoryPicker {

    private val logger = Logger.getLogger(this.javaClass.name)

    override fun pickDirectory(initialDirectory: File?): File? {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        return when {
            os.contains("win") -> pickWindowsDirectory() ?: pickWithSwing(initialDirectory)
            os.contains("mac") -> pickMacDirectory() ?: pickWithSwing(initialDirectory)
            os.contains("nix") || os.contains("nux") || os.contains("aix") -> pickLinuxDirectory() ?: pickWithSwing(initialDirectory)
            else -> pickWithSwing(initialDirectory)
        }
    }

    private fun pickWindowsDirectory(): File? {
        val script = """
            Add-Type -AssemblyName System.Windows.Forms
            ${'$'}dialog = New-Object System.Windows.Forms.FolderBrowserDialog
            ${'$'}dialog.Description = 'Selecione a pasta com suas músicas locais'
            ${'$'}dialog.ShowNewFolderButton = ${'$'}false
            if (${'$'}dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
                Write-Output ${'$'}dialog.SelectedPath
            }
        """.trimIndent()

        return try {
            val process = ProcessBuilder(
                "powershell.exe", "-NoProfile", "-STA", "-WindowStyle", "Hidden", "-Command", script
            ).start()
            val output = process.inputStream.bufferedReader().use { it.readText().trim() }
            process.waitFor()
            if (output.isNotBlank()) File(output).takeIf { it.exists() && it.isDirectory } else null
        } catch (e: Exception) {
            logger.warning("Falha ao abrir seletor nativo do Windows: ${e.message}")
            null
        }
    }

    private fun pickMacDirectory(): File? {
        return try {
            val process = ProcessBuilder(
                "osascript", "-e", "POSIX path of (choose folder with prompt \"Selecione a pasta das músicas\")"
            ).start()
            val output = process.inputStream.bufferedReader().use { it.readText().trim() }
            process.waitFor()
            if (process.exitValue() == 0 && output.isNotBlank()) {
                File(output).takeIf { it.exists() && it.isDirectory }
            } else {
                null
            }
        } catch (e: Exception) {
            logger.warning("Falha ao abrir seletor nativo do macOS: ${e.message}")
            null
        }
    }

    private fun pickLinuxDirectory(): File? {
        val commands = listOf(
            listOf("zenity", "--file-selection", "--directory", "--title=Selecione a pasta das músicas"),
            listOf("kdialog", "--getexistingdirectory", System.getProperty("user.home"), "--title", "Selecione a pasta das músicas")
        )
        for (cmd in commands) {
            try {
                val process = ProcessBuilder(cmd).start()
                val output = process.inputStream.bufferedReader().use { it.readText().trim() }
                process.waitFor()
                if (process.exitValue() == 0 && output.isNotBlank()) {
                    return File(output).takeIf { it.exists() && it.isDirectory }
                }
                if (process.exitValue() == 1) return null
            } catch (_: Exception) {
                // Try next tool
            }
        }
        return null
    }

    private fun pickWithSwing(initialDirectory: File?): File? {
        return try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
            val chooser = JFileChooser().apply {
                currentDirectory = initialDirectory
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                dialogTitle = "Selecione a pasta das músicas"
            }
            val result = chooser.showOpenDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
        } catch (e: Exception) {
            logger.warning("Fallback Swing falhou: ${e.message}")
            null
        }
    }
}
