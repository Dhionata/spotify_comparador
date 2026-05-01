package ui

import io.ktor.client.statement.*
import java.io.File
import javax.swing.*
import kotlin.system.exitProcess

class JOptionPaneUserInput : IConfigurationProvider, IUserInteraction, IUserNotifier, IFileChooser {

    /**
     * Initializes the look and feel of the UI to match the system's.
     */
    init {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    }

    override fun handleCloseOption(result: Int) {
        if (result == JOptionPane.CLOSED_OPTION) {
            exitProcess(0)
        }
    }

    private fun getInput(message: String): String {
        var result: String
        do {
            val input = JOptionPane.showInputDialog(null, message)
            if (input == null) {
                handleCloseOption(-1)
            }
            result = input ?: ""
        } while (result.isBlank())
        return result
    }

    override fun getClientId(): String =
        getInput("Digite o Spotify Spotify ID\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/")

    override fun getClientSecret(): String = getInput(
        "Digite o Spotify Spotify Secret\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
    )

    override fun getPlaylistUrl(): String = getInput("Insira a URL da playlist")

    override fun getAuthMethod(): Int {
        val options = arrayOf("Client Credentials (Automático)", "Manual Access Token")
        val result = JOptionPane.showOptionDialog(
            null,
            "Como deseja autenticar?",
            "Autenticação",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        )
        handleCloseOption(result)
        return result
    }

    override fun getManualAccessToken(): String = getInput("Digite o Access Token manualmente")

    override fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int {
        val remainingSongs = totalSongs - currentSongNumber
        val result = JOptionPane.showConfirmDialog(
            null,
            "Possible match for\n${
                if (choice == 0) {
                    "{Spotify}"
                } else {
                    "{Root}"
                }
            }\n$song1\n${
                if (choice == 1) {
                    "{Spotify}"
                } else {
                    "{Root}"
                }
            }\n${song2}\nDistance $distance\nDo you agree ?",
            "Song $currentSongNumber/$remainingSongs/$totalSongs",
            JOptionPane.YES_NO_OPTION
        )
        handleCloseOption(result)
        return result
    }

    override fun optionsList(options: Array<String>): Int {
        val list = JList(options)
        list.selectedIndex = 0
        val scrollPane = JScrollPane(list)
        val result = JOptionPane.showOptionDialog(
            null,
            scrollPane,
            "Escolha o método de distância",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null, // Sem ícone
            null, // Sem opções de botões
            null // Opção padrão (nenhuma)
        )
        handleCloseOption(result)
        return list.selectedIndex
    }

    override fun withoutConfirmDialog(): Boolean {
        val result = JOptionPane.showConfirmDialog(
            null,
            "Deseja salvar todas os pares não perfeitos sem verificar um por um?",
            "Sem confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        )
        handleCloseOption(result)
        return result == 1
    }

    override fun choice(options: Array<String>): Int {
        val result = JOptionPane.showOptionDialog(
            null,
            "Escolha qual deve ser a lista base de comparação",
            "Escolha de lista",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        )
        handleCloseOption(result)
        return result
    }

    override fun playlistNotFound(): Int {
        val result = JOptionPane.showConfirmDialog(
            null,
            "A playlist não foi encontrada. Por favor, verifique a URL e tente novamente.",
            "Playlist não encontrada",
            JOptionPane.DEFAULT_OPTION
        )
        handleCloseOption(result)
        return result
    }

    override fun unexpectedFlow(response: HttpResponse): Int {
        val options = arrayOf("Tentar outro método de login", "Sair")
        val result = JOptionPane.showOptionDialog(
            null,
            "Erro ao processar: ${response.status}\nIsso geralmente ocorre por falta de permissão ou token expirado.\nDeseja tentar outro método de autenticação?",
            "Falha na Autenticação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[0]
        )
        handleCloseOption(if (result == -1) JOptionPane.CLOSED_OPTION else result)
        return result
    }

    override fun chooseDirectory(currentDirectory: File?): File? {
        val chooser = JFileChooser().apply {
            this.currentDirectory = currentDirectory
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        }
        val result = chooser.showOpenDialog(null)

        if (result != JFileChooser.APPROVE_OPTION) {
            exitProcess(0)
        }
        return chooser.selectedFile
    }

    override fun error(e: Exception) {
        e.stackTrace
        JOptionPane.showMessageDialog(
            null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE
        )
    }
}
