package ui.theme

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import kotlin.test.Test

class SystemAccentColorProviderTest {

    @Test
    fun `converts Windows DWM AccentColor ABGR DWORD to hex RGB`() {
        val provider = SystemAccentColorProvider()
        // ABGR 0xffd77800 -> R=00, G=78, B=d7 -> #0078d7
        val raw = "    AccentColor    REG_DWORD    0xffd77800"
        assertEquals("#0078d7", provider.parseWindowsAbgrHex(raw))
    }

    @Test
    fun `converts Windows DWM ColorizationColor ARGB DWORD to hex RGB`() {
        val provider = SystemAccentColorProvider()
        // ARGB 0xc40078d7 -> R=00, G=78, B=d7 -> #0078d7
        val raw = "    ColorizationColor    REG_DWORD    0xc40078d7"
        assertEquals("#0078d7", provider.parseWindowsArgbHex(raw))
    }

    @Test
    fun `returns unavailable cleanly on unsupported OS without throwing`() {
        val provider = SystemAccentColorProvider(osNameProvider = { "UnknownOS" })
        val result = provider.getSystemAccentColor()
        assertFalse(result.available)
        assertNull(result.hexColor)
    }

    @Test
    fun `detects accent color on current host without crashing`() {
        val provider = SystemAccentColorProvider()
        val result = provider.getSystemAccentColor()
        if (result.available) {
            assertEquals(7, result.hexColor?.length)
        } else {
            assertNull(result.hexColor)
        }
    }
}
