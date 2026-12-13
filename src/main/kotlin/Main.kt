import data.PreferencesCredentialsRepository
import song.SongProcessor
import song.SongRoot
import spotify.csv.CsvPlaylistSongsProvider
import ui.SwingFallbackRunner
import ui.system.DefaultBrowserLauncher
import ui.system.DefaultLocalFileOpener
import ui.system.NativeDirectoryPicker
import ui.theme.SystemAccentColorProvider
import ui.web.WebApplicationServer
import ui.web.WebComparisonService
import java.util.logging.Logger

fun main() {
    val logger = Logger.getGlobal()

    val credentialsRepository = PreferencesCredentialsRepository()
    val csvProvider = CsvPlaylistSongsProvider()
    val songProcessor = SongProcessor()
    val songRoot = SongRoot()
    val accentColorProvider = SystemAccentColorProvider()
    val directoryPicker = NativeDirectoryPicker()
    val localFileOpener = DefaultLocalFileOpener()
    val browserLauncher = DefaultBrowserLauncher()

    val webService = WebComparisonService(
        csvProvider = csvProvider,
        songProcessor = songProcessor,
        songRoot = songRoot,
        credentialsRepository = credentialsRepository,
        accentColorProvider = accentColorProvider,
        directoryPicker = directoryPicker,
        localFileOpener = localFileOpener
    )

    val webServer = WebApplicationServer(service = webService)

    val launchedWeb = try {
        val url = webServer.start()
        if (browserLauncher.openUrl(url)) {
            true
        } else {
            webServer.stop()
            false
        }
    } catch (e: Exception) {
        logger.warning("Falha ao iniciar interface Web: ${e.message}. Usando fallback Swing.")
        webServer.stop()
        false
    }

    if (launchedWeb) {
        Runtime.getRuntime().addShutdownHook(Thread { webServer.stop() })
        webServer.awaitShutdown()
        webServer.stop()
    } else {
        logger.info("Navegador padrão indisponível. Iniciando interface Swing de reserva.")
        SwingFallbackRunner(
            credentialsRepository = credentialsRepository,
            csvProvider = csvProvider,
            songRoot = songRoot,
            songProcessor = songProcessor
        ).run()
    }
}
