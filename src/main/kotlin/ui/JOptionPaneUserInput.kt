package ui

import io.ktor.client.statement.*
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object JOptionPaneUserInput : UserInput {

    private fun handleCloseOption(result: Int) {
        if (result == JOptionPane.CLOSED_OPTION) {
            exitProcess(0)
        }
    }

    override fun getClientId(): String {
        return JOptionPane.showInputDialog(
            "Digite o Spotify Spotify ID\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
        )
    }

    override fun getClientSecret(): String {
        return JOptionPane.showInputDialog(
            "Digite o Spotify Spotify Secret\nSe necessário, crie uma conta em\nhttps://developer.spotify.com/"
        )
    }

    override fun getPlaylistUrl(): String {
        return JOptionPane.showInputDialog(null, "Insira a URL da playlist")
    }

    /**
     * The `confirmDialog` function is used to display a dialog to the user to confirm a match between a song from
     * Spotify and a song from the root source.
     *
     * @param song1 The title of the song from Spotify.
     * @param song2 The title of the song from the root source.
     * @param currentSongNumber The current song number in the list of matches.
     * @param totalSongs The total number of songs in the list of matches.
     * @param distance The distance metric between the song from Spotify and the song from the root source.
     * @param choice The choice between Spotify and Root as a basis for comparison
     * @return An integer representing the option chosen by the user in the dialog.
     *
     * This function displays a dialog to the user with the titles of the songs and the distance metric. The user can
     * confirm the match or reject it. If the titles of the songs are equal, the function automatically confirms the
     * match.
     */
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
            "Escolha um método de similaridade.",
            "Escolha de Similaridade",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        )
        handleCloseOption(result)
        return result
    }

    override fun choice2(options2: Array<String>): Int {
        val result = JOptionPane.showOptionDialog(
            null,
            "Escolha qual deve ser a lista base de comparação",
            "Escolha de lista",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options2,
            options2[0]
        )
        handleCloseOption(result)
        return result
    }

    override fun playlistNotFound() {
        JOptionPane.showMessageDialog(
            null, "A playlist não foi encontrada. Por favor, verifique a URL e tente novamente."
        )
    }

    override fun unexpectedFlow(response: HttpResponse) {
        JOptionPane.showMessageDialog(
            null, response.toString(), "Fluxo inesperado ao fazer a requisição", JOptionPane.WARNING_MESSAGE
        )
    }
}
