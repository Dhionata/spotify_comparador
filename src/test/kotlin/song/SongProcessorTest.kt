package song

import distance.ComparatorMethodsRegistry
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.Test

class SongProcessorTest {

    private val processor = SongProcessor()

    @Test
    fun `normalizes accents, case and parenthetical suffixes`() {
        assertEquals("no voy a trabaja", processor.lowerCaseAndAccents("No Voy a Trabajá (Remix)"))
        assertEquals("everytime we touch", processor.lowerCaseAndAccents("Everytime We Touch - Radio Edit"))
    }

    @Test
    fun `filters exact matches and finds closest approximate match`() = runBlocking {
        val primary = setOf("Pompeii", "No Voy a Trabajá", "Completely Missing Song")
        val secondary = setOf("pompeii", "no voy a trabajar", "Other Unrelated Track")

        val cosine = ComparatorMethodsRegistry.findByName("Cosine")!!.distanceFunction
        val results = processor.processSongs(primary, secondary, cosine)

        // "Pompeii" is an exact match after normalization and should be excluded
        assertTrue(results.none { it.first == "pompeii" })
        assertEquals(2, results.size)
        val approx = results.first { it.first == "no voy a trabaja" }
        assertEquals("no voy a trabajar", approx.second)
    }
}
