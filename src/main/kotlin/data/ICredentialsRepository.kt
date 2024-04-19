package data

interface ICredentialsRepository {
    fun getClientId(): String?
    fun getClientSecret(): String?
    fun saveCredentials(clientId: String, clientSecret: String)
}
