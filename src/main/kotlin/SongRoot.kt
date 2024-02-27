import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import javax.swing.JFileChooser

object SongRoot {

    fun fileTitles(directoryPath: String? = null): List<String> = runBlocking {
        val root = if (directoryPath != null) {
            File(directoryPath)
        } else {
            val fileChooser = JFileChooser().apply {
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                showOpenDialog(null)
            }
            File(fileChooser.selectedFile.absolutePath).also { println(it) }
        }

        val files = root.walk().filter { file ->
            file.isFile && (file.extension == "flac" || file.extension == "mp3")
        }.toList()

        files.map { file ->
            async(Dispatchers.IO) {
                val audioFile = AudioFileIO.read(file)
                val tag = audioFile.tag
                tag.getFirst(FieldKey.TITLE).trim()
            }
        }.awaitAll().filter { it.isNotBlank() }
    }
}
