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
     *
     * @param urlParameter the query parameter to append to the URL
     * @return the HTTP response
     */
    suspend fun firstHttpResponse(urlParameter: String = ""): HttpResponse
    suspend fun secondHttpResponse(urlParameter: String): HttpResponse
}
