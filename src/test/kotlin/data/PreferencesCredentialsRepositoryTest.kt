package data

import java.util.UUID
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import java.util.prefs.Preferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PreferencesCredentialsRepositoryTest {
    @Test
    fun `saveCredentials stores values without logging plaintext secrets`() {
        val nodeName = "test-spotify-creds-${UUID.randomUUID()}"
        val testNode = Preferences.userRoot().node(nodeName)
        val repository = PreferencesCredentialsRepository(testNode)
        val logger = Logger.getLogger(PreferencesCredentialsRepository::class.java.name)
        val messages = mutableListOf<String>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                messages.add(record.message.orEmpty())
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)
        try {
            val secret = "super-secret-value-98765"
            val clientId = "client-id-12345"
            repository.saveCredentials(clientId, secret)

            assertEquals(clientId, repository.getClientId())
            assertEquals(secret, repository.getClientSecret())
            assertFalse(messages.any { it.contains(secret) }, "Client secret must never be written to logs")
            assertFalse(messages.any { it.contains(clientId) }, "Client ID should not be written to logs")
        } finally {
            logger.removeHandler(handler)
            testNode.removeNode()
        }
    }
}
