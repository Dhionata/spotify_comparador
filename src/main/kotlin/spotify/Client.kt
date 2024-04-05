package spotify

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

/**
 * The `spotify.Client` object contains a single property, `client`, which is an instance of `HttpClient`.
 *
 * The `HttpClient` is configured with the `CIO` engine and has the `ContentNegotiation` feature installed. This feature is configured to use JSON.
 *
 * This setup allows the `client` to send HTTP requests and handle responses with JSON content.
 */
object Client {
    val client: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json()
        }
    }
}
