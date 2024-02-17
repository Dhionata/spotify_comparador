import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import javax.swing.JFileChooser

object SongRoot {

    fun fileTitles(): List<String> {
        val fileChooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            showOpenDialog(null)
        }

        //diretório de músicas.
        val directoryPath = fileChooser.selectedFile.absolutePath
        val root = File(directoryPath)

        val files = root.walk().filter { file ->
            file.isFile && file.extension == "flac" || file.extension == "mp3"
        }.toList()

        return files.associateWith { file ->
            val audioFile = AudioFileIO.read(file)
            val tag = audioFile.tag
            tag.getFirst(FieldKey.TITLE).trim() // Usar a tag TITLE do arquivo de áudio
        }.values.toList()
    }
}
