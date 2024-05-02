package spotify.contract

import io.ktor.client.statement.*

/**
 * Interface for Spotify API responses.
 *
 * @see "https://developer.spotify.com/documentation/web-api/"
 */
interface ISpotifyResponse {

    /**
     * This function is responsible for making an HTTP request to the Spotify API.
     * It takes a URL as input and returns an HttpResponse.
     * It sets the 'Authorization' header with the bearer token before making the request.
     *
     * @param url The URL for the Spotify API request.
     * @return HttpResponse The HTTP response from the Spotify API.
     */
    suspend fun httpResponse(url: String): HttpResponse

    /**
     * This function is responsible for getting the first HTTP response from the Spotify API.
     * It takes a URL parameter as input and returns an HttpResponse.
     * If the URL is blank, it asks the user for a playlist URL.
     * If the token is not initialized, it gets an access token.
     * It then gets the playlist ID from the URL and makes an HTTP request to the Spotify API.
     * If the response status is 'NotFound', it informs the user that the playlist was not found.
     * If the response status is not 'OK', it informs the user about the unexpected flow.
     * It continues this process until the response status is 'OK'.
     *
     * @param urlParameter The URL parameter for the Spotify API request.
     * @return HttpResponse The HTTP response from the Spotify API.
     */
    suspend fun firstHttpResponse(urlParameter: String = ""): HttpResponse
}
