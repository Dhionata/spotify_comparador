package ui.system

/**
 * Contract for opening a URL in the user's default web browser.
 */
interface IBrowserLauncher {
    /**
     * Attempts to open [url] in the system's default browser.
     * @return true if the browser launch succeeded, false otherwise.
     */
    fun openUrl(url: String): Boolean
}
