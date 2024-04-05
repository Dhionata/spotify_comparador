package spotify

import io.ktor.client.statement.*

/**
 * Interface for Spotify API responses.
 *
 * @see "https://developer.spotify.com/documentation/web-api/"
 */
interface ISpotifyResponse {
    /**
     * Get an access token for the Spotify API.
     *
     * @return the access token
     */
    suspend fun getAccessToken(): String

    /**
     * Make an HTTP request to the Spotify API.
     *
     * @param urlParameter the query parameter to append to the URL
     * @return the HTTP response
     */
    suspend fun httpResponse(urlParameter: String = ""): HttpResponse
}
