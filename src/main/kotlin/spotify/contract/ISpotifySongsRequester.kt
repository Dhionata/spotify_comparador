package spotify.contract

interface ISpotifySongsRequester {
    suspend fun makeRequest(url: String = "", limit: Int = 100): List<String>
}
