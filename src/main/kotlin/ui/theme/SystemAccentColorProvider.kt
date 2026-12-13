package ui.theme

import java.io.File
import java.util.concurrent.TimeUnit
import java.util.logging.Logger

/**
 * Safely detects the operating system's accent/predominant color.
 * Never throws; returns [SystemAccentColorResult.available] = false if detection is unsupported or fails.
 */
class SystemAccentColorProvider(
    private val osNameProvider: () -> String = { System.getProperty("os.name").orEmpty() }
) : ISystemAccentColorProvider {

    private val logger = Logger.getLogger(this.javaClass.name)

    override fun getSystemAccentColor(): SystemAccentColorResult {
        return try {
            val os = osNameProvider().lowercase()
            val hex = when {
                os.contains("win") -> detectWindowsAccentColor()
                os.contains("mac") -> detectMacAccentColor()
                os.contains("nix") || os.contains("nux") || os.contains("aix") -> detectLinuxAccentColor()
                else -> null
            }

            if (hex != null && HEX_COLOR_REGEX.matches(hex)) {
                SystemAccentColorResult(available = true, hexColor = hex.lowercase())
            } else {
                SystemAccentColorResult(
                    available = false,
                    hexColor = null,
                    reason = "Cor predominante do sistema não disponível neste ambiente."
                )
            }
        } catch (e: Exception) {
            logger.warning("Falha ao detectar cor predominante do sistema: ${e.message}")
            SystemAccentColorResult(
                available = false,
                hexColor = null,
                reason = "Não foi possível detectar a cor predominante do sistema."
            )
        }
    }

    internal fun parseWindowsAbgrHex(rawOutput: String): String? {
        val hexValue = REG_DWORD_REGEX.find(rawOutput)?.groupValues?.getOrNull(1) ?: return null
        val dword = hexValue.toLongOrNull(16) ?: return null
        val r = (dword and 0xFF).toInt()
        val g = ((dword shr 8) and 0xFF).toInt()
        val b = ((dword shr 16) and 0xFF).toInt()
        return formatHex(r, g, b)
    }

    internal fun parseWindowsArgbHex(rawOutput: String): String? {
        val hexValue = REG_DWORD_REGEX.find(rawOutput)?.groupValues?.getOrNull(1) ?: return null
        val dword = hexValue.toLongOrNull(16) ?: return null
        val r = ((dword shr 16) and 0xFF).toInt()
        val g = ((dword shr 8) and 0xFF).toInt()
        val b = (dword and 0xFF).toInt()
        return formatHex(r, g, b)
    }

    private fun detectWindowsAccentColor(): String? {
        val accentOut = runCommand("reg", "query", "HKCU\\Software\\Microsoft\\Windows\\DWM", "/v", "AccentColor")
        if (accentOut != null) {
            parseWindowsAbgrHex(accentOut)?.let { return it }
        }
        val colorizationOut = runCommand("reg", "query", "HKCU\\Software\\Microsoft\\Windows\\DWM", "/v", "ColorizationColor")
        if (colorizationOut != null) {
            parseWindowsArgbHex(colorizationOut)?.let { return it }
        }
        return null
    }

    private fun detectMacAccentColor(): String? {
        val output = runCommand("defaults", "read", "-g", "AppleAccentColor")?.trim() ?: return null
        return MAC_ACCENT_MAP[output]
    }

    private fun detectLinuxAccentColor(): String? {
        val gnomeOutput = runCommand("gsettings", "get", "org.gnome.desktop.interface", "accent-color")
            ?.trim()
            ?.removeSurrounding("'")
            ?.lowercase()
        if (gnomeOutput != null) {
            GNOME_ACCENT_MAP[gnomeOutput]?.let { return it }
        }

        val kdeGlobals = File(System.getProperty("user.home"), ".config/kdeglobals")
        if (kdeGlobals.exists() && kdeGlobals.isFile) {
            val line = kdeGlobals.useLines { lines ->
                lines.firstOrNull { it.trim().startsWith("AccentColor=") }
            }
            if (line != null) {
                val rgb = line.substringAfter('=').split(',').mapNotNull { it.trim().toIntOrNull() }
                if (rgb.size >= 3 && rgb.all { it in 0..255 }) {
                    return formatHex(rgb[0], rgb[1], rgb[2])
                }
            }
        }
        return null
    }

    private fun runCommand(vararg command: String): String? {
        val process = ProcessBuilder(*command)
            .redirectErrorStream(true)
            .start()
        val finished = process.waitFor(2, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            return null
        }
        if (process.exitValue() != 0) return null
        return process.inputStream.bufferedReader().use { it.readText() }
    }

    private fun formatHex(r: Int, g: Int, b: Int): String =
        String.format("#%02x%02x%02x", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))

    companion object {
        private val REG_DWORD_REGEX = Regex("REG_DWORD\\s+0x([0-9a-fA-F]+)")
        private val HEX_COLOR_REGEX = Regex("^#[0-9a-fA-F]{6}$")

        private val MAC_ACCENT_MAP = mapOf(
            "-1" to "#8e8e93",
            "0" to "#ff3b30",
            "1" to "#ff9500",
            "2" to "#ffcc00",
            "3" to "#28cd41",
            "4" to "#007aff",
            "5" to "#af52de",
            "6" to "#ff2d55"
        )

        private val GNOME_ACCENT_MAP = mapOf(
            "blue" to "#3584e4",
            "teal" to "#2190a4",
            "green" to "#3a944a",
            "yellow" to "#c88800",
            "orange" to "#ed5b00",
            "red" to "#e62d42",
            "pink" to "#d56199",
            "purple" to "#9141ac",
            "slate" to "#6f8396"
        )
    }
}
