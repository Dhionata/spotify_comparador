import java.util.prefs.Preferences

fun saveEnvironmentVariables(preferences: Preferences, clientId: String, clientSecret: String) {
    try {
        if (preferences.get("SPOTIFY_CLIENT_ID", null) == null) {
            preferences.put("SPOTIFY_CLIENT_ID", clientId)
            if (!preferences.get("SPOTIFY_CLIENT_ID", null).isNullOrBlank()) {
                println(
                    "Variável SPOTIFY_CLIENT_ID com valor ${
                        preferences.get("SPOTIFY_CLIENT_ID", null)
                    } armazenada com sucesso!"
                )
            }
        }
        if (preferences.get("SPOTIFY_CLIENT_SECRET", null) == null) {
            preferences.put("SPOTIFY_CLIENT_SECRET", clientSecret)
            if (!preferences.get("SPOTIFY_CLIENT_SECRET", null).isNullOrBlank()) {
                println(
                    "Variável SPOTIFY_CLIENT_SECRET com valor ${
                        preferences.get("SPOTIFY_CLIENT_SECRET", null)
                    } armazenada com sucesso!"
                )
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
