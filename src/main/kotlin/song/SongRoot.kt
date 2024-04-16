package song

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import javax.swing.JFileChooser
import kotlin.apply
import kotlin.collections.filter
import kotlin.collections.map
import kotlin.io.extension
import kotlin.io.walk
import kotlin.sequences.filter
import kotlin.sequences.toList
import kotlin.text.isNotBlank

object SongRoot {
    /**
     * Returns a list of file titles in the given directory, or the user's directory if no directory is given.
     *
     * The supported file formats are FLAC and MP3.
     *
     * @param directoryPath the path of the directory to search for files (optional)
     * @return a list of file titles
     */
    fun fileTitles(directoryPath: String? = null): List<String> = runBlocking {
        val root = if (directoryPath != null) {
            File(directoryPath)
        } else {
            val fileChooser = JFileChooser().apply {
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                showOpenDialog(null)
            }
            File(fileChooser.selectedFile.absolutePath)
        }

        val files = root.walk().filter { file ->
            file.isFile && (file.extension == "flac" || file.extension == "mp3")
        }.toList()

        files.map { file ->
            async(Dispatchers.IO) {
                val audioFile = AudioFileIO.read(file)
                val tag = audioFile.tag
                tag.getFirst(FieldKey.TITLE)
            }
        }.awaitAll().filter { it.isNotBlank() }
    }
}
