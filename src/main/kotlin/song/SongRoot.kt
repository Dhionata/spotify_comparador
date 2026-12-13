package song

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import song.contract.ISongRoot
import ui.IFileChooser
import java.io.File
import java.util.logging.Level
import java.util.logging.Logger

class SongRoot : ISongRoot {
    private val logger = Logger.getLogger(this.javaClass.name)

    init {
        // Silence overly verbose jaudiotagger logs during bulk directory scans
        Logger.getLogger("org.jaudiotagger").level = Level.SEVERE
    }

    override fun fileTitles(directoryPath: String?, userFileChooser: IFileChooser): Set<String> = runBlocking {
        val root = if (directoryPath != null) {
            File(directoryPath)
        } else {
            val fileChooser = userFileChooser.fileChooser()
            File(fileChooser.selectedFile.absolutePath)
        }
        readTitlesFromDirectory(root)
    }

    fun readTitlesFromDirectory(root: File): Set<String> {
        return readTracksFromDirectory(root).mapTo(LinkedHashSet()) { it.title }
    }

    fun readTracksFromDirectory(root: File): List<LocalTrack> = runBlocking {
        require(root.exists() && root.isDirectory) {
            "Diretório inválido ou inexistente: ${root.absolutePath}"
        }
        logger.info("Lendo músicas locais em: ${root.absolutePath}")

        val files = root.walk()
            .filter { file -> file.isFile && file.extension.lowercase() in SUPPORTED_EXTENSIONS }
            .toList()

        files.map { file ->
            async(Dispatchers.IO) {
                val title = extractTitle(file)
                if (title.isNotBlank()) LocalTrack(title = title, file = file) else null
            }
        }.awaitAll().filterNotNull()
    }

    fun countAudioFiles(root: File): Int {
        if (!root.exists() || !root.isDirectory) return 0
        return root.walk().count { file ->
            file.isFile && file.extension.lowercase() in SUPPORTED_EXTENSIONS
        }
    }

    private fun extractTitle(file: File): String {
        return try {
            val audioFile = AudioFileIO.read(file)
            val title = audioFile.tag?.getFirst(FieldKey.TITLE)?.trim()
            if (!title.isNullOrEmpty()) title else file.nameWithoutExtension
        } catch (e: Exception) {
            logger.warning("Não foi possível ler metadados de '${file.name}', usando nome do arquivo.")
            file.nameWithoutExtension
        }
    }

    companion object {
        val SUPPORTED_EXTENSIONS = setOf("flac", "mp3")
    }
}
