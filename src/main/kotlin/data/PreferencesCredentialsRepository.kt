package data

import java.util.logging.Logger
import java.util.prefs.Preferences

class PreferencesCredentialsRepository(
    private val preferences: Preferences = Preferences.userRoot()
        .node(PreferencesCredentialsRepository::class.java.name)
) : ICredentialsRepository {
    private val logger = Logger.getLogger(this.javaClass.name)

    override fun getClientId(): String? = preferences.get("SPOTIFY_CLIENT_ID", null)

    override fun getClientSecret(): String? = preferences.get("SPOTIFY_CLIENT_SECRET", null)

    override fun saveCredentials(clientId: String, clientSecret: String) {
        preferences.put("SPOTIFY_CLIENT_ID", clientId).also { logger.info("SPOTIFY_CLIENT_ID : $clientId") }
        preferences.put("SPOTIFY_CLIENT_SECRET", clientSecret).also {
            logger.info("SPOTIFY_CLIENT_SECRET : $clientSecret")
        }
    }
}
