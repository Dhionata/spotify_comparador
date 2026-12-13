package ui.web

import ui.IConfigurationProvider

/**
 * Non-interactive [IConfigurationProvider] backed by values submitted through the Web UI.
 */
class StaticConfigurationProvider(
    private val clientId: String,
    private val clientSecret: String,
    private val playlistUrl: String
) : IConfigurationProvider {
    override fun getClientId(): String = clientId
    override fun getClientSecret(): String = clientSecret
    override fun getPlaylistUrl(): String = playlistUrl
}
