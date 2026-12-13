package ui

import io.ktor.client.statement.*
import java.io.File
import java.util.Scanner
import javax.swing.JFileChooser

/**
 * A console-based implementation of the user interface interfaces.
 * This class replaces JOptionPaneUserInput to provide a text-based interaction.
 */
class ConsoleUserInterface : IConfigurationProvider, IUserInteraction, IUserNotifier, IFileChooser {

    private val scanner = Scanner(System.`in`)

    // IConfigurationProvider Implementation

    override fun getClientId(): String {
        println("Digite o Spotify Client ID:")
        println("(Se necessário, crie uma conta em https://developer.spotify.com/)")
        return readNonEmptyString()
    }

    override fun getClientSecret(): String {
        println("Digite o Spotify Client Secret:")
        println("(Se necessário, crie uma conta em https://developer.spotify.com/)")
        return readNonEmptyString()
    }

    override fun getPlaylistUrl(): String {
        println("Insira a URL da playlist:")
        return readNonEmptyString()
    }

    fun getAuthMethod(): Int {
        println("Escolha o método de autenticação:")
        println("0: Client Credentials (Automático)")
        println("1: Manual Access Token")
        return readIntInRange(0, 1)
    }

    fun getManualAccessToken(): String {
        println("Digite o Access Token manualmente:")
        return readNonEmptyString()
    }

    // IUserInteraction Implementation

    override fun confirmDialog(
        song1: String,
        song2: String,
        currentSongNumber: Int,
        totalSongs: Int,
        distance: Double,
        choice: Int
    ): Int {
        totalSongs - currentSongNumber
        val source1 = if (choice == 0) "{Spotify}" else "{Root}"
        val source2 = if (choice == 1) "{Spotify}" else "{Root}"

        println("\n--- Possible Match ($currentSongNumber/$totalSongs) ---")
        println("$source1 $song1")
        println("$source2 $song2")
        println("Distance: $distance")
        println("Do you agree? (y/n)")

        while (true) {
            val input = scanner.nextLine().trim().lowercase()
            if (input == "y" || input == "yes") return 0 // YES_OPTION
            if (input == "n" || input == "no") return 1 // NO_OPTION
            println("Please enter 'y' or 'n'.")
        }
    }

    override fun withoutConfirmDialog(): Boolean {
        println("Deseja salvar todos os pares não perfeitos sem verificar um por um? (y/n)")
        while (true) {
            val input = scanner.nextLine().trim().lowercase()
            if (input == "y" || input == "yes") return true
            if (input == "n" || input == "no") return false
            println("Please enter 'y' or 'n'.")
        }
    }

    override fun optionsList(options: Array<String>): Int {
        println("\nEscolha o método de distância:")
        options.forEachIndexed { index, option ->
            println("$index: $option")
        }
        return readIntInRange(0, options.size - 1)
    }

    override fun choice(options: Array<String>): Int {
        println("\nEscolha qual deve ser a lista base de comparação:")
        options.forEachIndexed { index, option ->
            println("$index: $option")
        }
        return readIntInRange(0, options.size - 1)
    }

    override fun handleCloseOption(result: Int) {
        if (result == -1) {
            println("Exiting...")
            kotlin.system.exitProcess(0)
        }
    }

    // IUserNotifier Implementation

    override fun playlistNotFound(): Int {
        println("ERRO: A playlist não foi encontrada. Por favor, verifique a URL e tente novamente.")
        return 0 // OK_OPTION equivalent
    }

    override fun unexpectedFlow(response: HttpResponse): Int {
        println("AVISO: Fluxo inesperado ao fazer a requisição. Erro: ${response.status}")
        println("Isso geralmente ocorre por falta de permissão ou token expirado.")
        println("Deseja tentar outro método de autenticação? (y/n)")
        
        while (true) {
            val input = scanner.nextLine().trim().lowercase()
            if (input == "y" || input == "yes") return 0 // YES_OPTION equivalent
            if (input == "n" || input == "no") {
                kotlin.system.exitProcess(0)
            }
            println("Please enter 'y' or 'n'.")
        }
    }

    override fun error(e: Exception) {
        println("\n--- ERROR ---")
        println("Type: ${e.javaClass.name}")
        println("Message: ${e.message}")
        e.printStackTrace()
    }

    // IFileChooser Implementation

    override fun fileChooser(currentDirectory: File?): JFileChooser {
        val dir = chooseDirectory(currentDirectory)
        return JFileChooser().apply { selectedFile = dir }
    }

    fun chooseDirectory(currentDirectory: File?): File? {
        println("Please enter the directory path to scan for music files:")
        while (true) {
            val path = scanner.nextLine().trim()
            if (path.isEmpty()) {
                println("Path cannot be empty. Please try again:")
                continue
            }
            val file = File(path)
            if (file.exists() && file.isDirectory) {
                return file
            } else {
                println("Invalid directory. Please try again:")
            }
        }
    }

    // Helper methods

    private fun readNonEmptyString(): String {
        while (true) {
            val input = scanner.nextLine().trim()
            if (input.isNotEmpty()) return input
            println("Input cannot be empty. Please try again:")
        }
    }

    private fun readIntInRange(min: Int, max: Int): Int {
        while (true) {
            print("> ")
            val input = scanner.nextLine().trim()
            try {
                val value = input.toInt()
                if (value in min..max) return value
                println("Please enter a number between $min and $max.")
            } catch (e: NumberFormatException) {
                println("Invalid number. Please try again.")
            }
        }
    }
}
