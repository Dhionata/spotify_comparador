package ui.system

import java.awt.Desktop
import java.net.URI
import java.util.logging.Logger

/**
 * Opens URLs using the JVM [Desktop] API.
 * Returns false cleanly if the environment is headless or does not support browsing,
 * allowing callers to fall back to an alternative UI.
 */
class DefaultBrowserLauncher : IBrowserLauncher {

    private val logger = Logger.getLogger(this.javaClass.name)

    override fun openUrl(url: String): Boolean {
        return try {
            if (!Desktop.isDesktopSupported()) {
                logger.warning("Desktop API não suportada neste ambiente.")
                return false
            }
            val desktop = Desktop.getDesktop()
            if (!desktop.isSupported(Desktop.Action.BROWSE)) {
                logger.warning("Ação BROWSE não suportada neste ambiente.")
                return false
            }
            desktop.browse(URI(url))
            true
        } catch (e: Exception) {
            logger.warning("Não foi possível abrir o navegador padrão: ${e.message}")
            false
        }
    }
}
