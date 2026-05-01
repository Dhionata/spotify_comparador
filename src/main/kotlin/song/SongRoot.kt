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
import java.util.logging.Logger
import kotlin.system.exitProcess

class SongRoot : ISongRoot {
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun fileTitles(directoryPath: String?, userFileChooser: IFileChooser): Set<String> = runBlocking {
        val root = if (directoryPath != null) {
            File(directoryPath)
        } else {
            val selectedDirectory = userFileChooser.chooseDirectory() ?: exitProcess(0)
            selectedDirectory
        }
        logger.info("Root: $root")

        val files = root.walk().filter { file ->
            file.isFile && (file.extension == "flac" || file.extension == "mp3")
        }.toList()

        files.map { file ->
            async(Dispatchers.IO) {
                val audioFile = AudioFileIO.read(file)
                val tag = audioFile.tag
                tag.getFirst(FieldKey.TITLE)
            }
        }.awaitAll().filter { it.isNotBlank() }.toSet()
    }
}
