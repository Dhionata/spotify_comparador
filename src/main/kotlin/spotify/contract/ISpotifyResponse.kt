package spotify.contract

import io.ktor.client.statement.*

/**
 * Interface for Spotify API responses.
 *
 * @see "https://developer.spotify.com/documentation/web-api/"
 */
interface ISpotifyResponse {

    /**
     * Make an HTTP request to the Spotify API.
     *     * @param url the query parameter to append to the URL
     * @return the HTTP response
     */
    suspend fun httpResponse(url: String): HttpResponse
    suspend fun firstHttpResponse(urlParameter: String = ""): HttpResponse
}
