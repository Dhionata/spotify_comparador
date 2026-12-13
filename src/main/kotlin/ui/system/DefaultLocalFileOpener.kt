package ui.system

import java.awt.Desktop
import java.io.File
import java.util.logging.Logger

/**
 * Opens local files using the JVM [Desktop] API so audio files play in the OS default media player.
 */
class DefaultLocalFileOpener : ILocalFileOpener {

    private val logger = Logger.getLogger(this.javaClass.name)

    override fun openFile(file: File): Boolean {
        if (!file.exists() || !file.isFile) {
            logger.warning("Arquivo local não encontrado para reprodução: ${file.absolutePath}")
            return false
        }
        return try {
            if (!Desktop.isDesktopSupported()) {
                logger.warning("Desktop API não suportada neste ambiente.")
                return false
            }
            val desktop = Desktop.getDesktop()
            if (!desktop.isSupported(Desktop.Action.OPEN)) {
                logger.warning("Ação OPEN não suportada neste ambiente.")
                return false
            }
            desktop.open(file)
            true
        } catch (e: Exception) {
            logger.warning("Não foi possível abrir o arquivo no player padrão: ${e.message}")
            false
        }
    }
}
