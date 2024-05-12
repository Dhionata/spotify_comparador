package spotify

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

/**
 * Utility class for interacting with the Spotify API.
 */
class Spotify {
    companion object {
        /**
         * HTTP client instance configured to make requests to the Spotify API.
         *
         * The client utilizes the CIO engine and has ContentNegotiation installed with JSON support.
         */
        val client: HttpClient = HttpClient(CIO) {
            install(ContentNegotiation) {
                json()
            }
        }
    }
}
