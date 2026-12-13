package ui.web

import io.ktor.client.statement.HttpResponse
import ui.IUserNotifier

/**
 * Non-interactive [IUserNotifier] for Web API calls that converts Spotify HTTP errors
 * into descriptive exceptions instead of opening blocking Swing dialogs.
 */
class ThrowingUserNotifier : IUserNotifier {
    override fun playlistNotFound(): Int {
        throw IllegalArgumentException("Playlist não encontrada no Spotify. Verifique a URL informada.")
    }

    override fun unexpectedFlow(response: HttpResponse): Int {
        throw IllegalStateException(
            "Erro na Spotify API (${response.status}). " +
                "Lembre-se que a API exige assinatura Premium no app Developer — use a opção CSV como alternativa gratuita."
        )
    }

    override fun error(e: Exception) {
        throw e
    }
}
