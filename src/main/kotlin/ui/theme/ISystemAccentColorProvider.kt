package ui.theme

/**
 * Contract for detecting the operating system's predominant/accent color.
 */
interface ISystemAccentColorProvider {
    fun getSystemAccentColor(): SystemAccentColorResult
}
