package data

import java.util.prefs.Preferences

class PreferencesCredentialsRepository(
    private val preferences: Preferences = Preferences.userRoot()
        .node(PreferencesCredentialsRepository::class.java.name)
) : ICredentialsRepository {
    override fun getClientId(): String? = preferences.get("SPOTIFY_CLIENT_ID", null)

    override fun getClientSecret(): String? = preferences.get("SPOTIFY_CLIENT_SECRET", null)

    override fun saveCredentials(clientId: String, clientSecret: String) {
        preferences.put("SPOTIFY_CLIENT_ID", clientId)
        preferences.put("SPOTIFY_CLIENT_SECRET", clientSecret)
    }
}
