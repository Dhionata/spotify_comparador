package spotify.contract

interface ISpotifyTokenProvider {
    /**
     * The `getAccessToken` function is a suspend function that retrieves an access token from Spotify's API.
     *
     * @return A string representing the access token.
     *
     * This function sends a POST request to Spotify's token endpoint with the client ID and client secret. The
     * client ID and client secret are base64 encoded and included in the Authorization header of the request. The
     * grant type for the request is set to "client_credentials". The function then retrieves the access token from
     * the response body and returns it.
     */
    suspend fun getAccessToken(): String
}
