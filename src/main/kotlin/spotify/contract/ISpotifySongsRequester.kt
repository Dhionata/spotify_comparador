package spotify.contract

interface ISpotifySongsRequester {
    /**
     * This method is responsible for making a request to a specified URL with a given limit.
     *
     * @param url The URL for the request.
     * @param limit The limit for the request.
     * @return List<String> The result of the request as a list of strings.
     */
    suspend fun makeRequest(url: String = "", limit: Int = 100): List<String>
}
