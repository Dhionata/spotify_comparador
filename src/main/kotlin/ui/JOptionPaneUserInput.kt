package ui

import io.ktor.client.statement.*
import javax.swing.*
import kotlin.system.exitProcess

object JOptionPaneUserInput : IUserInput {
    init {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    }

    private fun handleCloseOption(result: Int) {
        if (result == JOptionPane.CLOSED_OPTION) {
            exitProcess(0)
        }
    }

    override fun getClientId(): String {
        var result: String
        do {
            result = JOptionPane.showInputDialog(
                "Digite o Spotify Spotify ID\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
            )
        } while (result.isBlank())
        return result
    }

    override fun getClientSecret(): String {
        var result: String
        do {
            result = JOptionPane.showInputDialog(
                "Digite o Spotify Spotify Secret\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
            )
        } while (result.isBlank())
        return result
    }

    override fun getPlaylistUrl(): String {
        var result: String
        do {
            result = JOptionPane.showInputDialog(null, "Insira a URL da playlist")
        } while (result.isBlank())
        return result
    }

    override fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int {
        val remainingSongs = totalSongs - currentSongNumber
        return if (song1.equals(song2, true)) {
            JOptionPane.YES_OPTION
        } else {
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
    }

    override fun optionsList(options: Array<String>): Int {
        val list = JList(options)
        val scrollPane = JScrollPane(list)
        val result = JOptionPane.showOptionDialog(
            null,
            scrollPane,
            "Escolha de Similaridade",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            null, // Sem opções de botões
            null // Opção padrão (nenhuma)
        )
        handleCloseOption(result)
        return list.selectedIndex
    }

    override fun withoutConfirmDialog(): Boolean {
        val result = JOptionPane.showConfirmDialog(
            null,
            "Deseja salvar todas os pares não perfeitos sem verificar um " + "por um?",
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
        val result = JOptionPane.showConfirmDialog(
            null,
            response.toString(),
            "Fluxo inesperado ao fazer a requisição",
            JOptionPane.WARNING_MESSAGE,
            JOptionPane.DEFAULT_OPTION
        )
        handleCloseOption(result)
        return result
    }

    override fun fileChooser(): JFileChooser {
        return JFileChooser().apply {
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            val result = showOpenDialog(null)
            handleCloseOption(result)
        }
    }

    override fun error(e: Exception) {
        e.stackTrace
        JOptionPane.showMessageDialog(
            null, e.message, e.javaClass.toString(), JOptionPane.ERROR_MESSAGE
        )
    }
}
