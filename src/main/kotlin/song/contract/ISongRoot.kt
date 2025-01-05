package song.contract

import ui.IUserInput
import ui.JOptionPaneUserInput

interface ISongRoot {
    /**
     * Returns a list of file titles in the given directory, or the user's directory if no directory is given.
     *
     * The supported file formats are FLAC and MP3.
     *
     * @param directoryPath the path of the directory to search for files (optional)
     * @return a list of file titles
     */
    fun fileTitles(
        directoryPath: String? = null,
        userInput: IUserInput = JOptionPaneUserInput()
    ): Set<String>
}
