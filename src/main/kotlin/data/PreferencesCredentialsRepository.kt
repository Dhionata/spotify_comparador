package data

import java.util.prefs.Preferences

object PreferencesCredentialsRepository : ICredentialsRepository {
    private val preferences = Preferences.userRoot().node(this::class.java.name)

    override fun getClientId(): String? = preferences.get("SPOTIFY_CLIENT_ID", null)

    override fun getClientSecret(): String? = preferences.get("SPOTIFY_CLIENT_SECRET", null)

    override fun saveCredentials(clientId: String, clientSecret: String) {
        preferences.put("SPOTIFY_CLIENT_ID", clientId)
        preferences.put("SPOTIFY_CLIENT_SECRET", clientSecret)
    }
}
