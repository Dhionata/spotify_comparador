package spotify.csv

import spotify.SpotifyTrackUrlResolver
import spotify.contract.ISpotifySongsRequester
import java.io.BufferedReader
import java.io.File
import java.io.StringReader
import java.nio.charset.StandardCharsets
import java.util.logging.Logger

/**
 * Reads Spotify playlist tracks from an exported CSV file (e.g., Exportify).
 * Implements [ISpotifySongsRequester] so it can be used interchangeably with the Spotify API requester.
 */
class CsvPlaylistSongsProvider(
    private val csvParser: ICsvParser = Rfc4180CsvParser()
) : ISpotifySongsRequester {

    private val logger = Logger.getLogger(this.javaClass.name)

    override suspend fun makeRequest(url: String, limit: Int): Set<String> {
        require(url.isNotBlank()) { "O caminho do arquivo CSV não pode estar vazio." }
        return parseFromFile(File(url.trim().removeSurrounding("\""))).tracks
    }

    fun parseFromFile(file: File): CsvPlaylistResult {
        require(file.exists() && file.isFile) {
            "Arquivo CSV não encontrado: ${file.absolutePath}"
        }
        require(file.extension.equals("csv", ignoreCase = true)) {
            "O arquivo selecionado precisa ter extensão .csv"
        }
        require(file.length() > 0L) {
            "O arquivo CSV está vazio."
        }

        return file.bufferedReader(StandardCharsets.UTF_8).use { reader ->
            parseFromReader(reader)
        }
    }

    fun parseFromContent(content: String): CsvPlaylistResult {
        require(content.isNotBlank()) { "O conteúdo do arquivo CSV está vazio." }
        return BufferedReader(StringReader(content)).use { reader ->
            parseFromReader(reader)
        }
    }

    fun parseFromReader(reader: BufferedReader): CsvPlaylistResult {
        val rowIterator = csvParser.parseRows(reader).iterator()
        if (!rowIterator.hasNext()) {
            throw IllegalArgumentException("O arquivo CSV não possui cabeçalho.")
        }

        val headers = rowIterator.next()
        val trackColIndex = findColumnIndex(headers, ACCEPTED_TRACK_COLUMNS)
        require(trackColIndex >= 0) {
            "Coluna 'Track Name' não encontrada no CSV. Certifique-se de exportar a playlist pelo Exportify ($EXPORTIFY_URL)."
        }

        val trackUrlColIndex = findColumnIndex(headers, ACCEPTED_TRACK_URL_COLUMNS)
        val trackColumnName = headers[trackColIndex].trim()
        val tracks = LinkedHashSet<String>(512)
        val trackUrls = HashMap<String, String>(512)
        var totalRows = 0

        while (rowIterator.hasNext()) {
            val row = rowIterator.next()
            totalRows++
            if (trackColIndex < row.size) {
                val trackName = row[trackColIndex].trim()
                if (trackName.isNotEmpty()) {
                    tracks.add(trackName)
                    if (trackUrlColIndex >= 0 && trackUrlColIndex < row.size) {
                        val resolvedUrl = SpotifyTrackUrlResolver.resolve(row[trackUrlColIndex])
                        if (resolvedUrl != null) {
                            trackUrls.putIfAbsent(trackName, resolvedUrl)
                        }
                    }
                }
            }
        }

        require(tracks.isNotEmpty()) {
            "Nenhuma música encontrada na coluna '$trackColumnName' do CSV."
        }

        logger.info("CSV carregado com sucesso: ${tracks.size} músicas únicas ($totalRows linhas).")
        return CsvPlaylistResult(
            tracks = tracks,
            totalRows = totalRows,
            trackColumnName = trackColumnName,
            trackUrls = trackUrls
        )
    }

    private fun findColumnIndex(headers: List<String>, acceptedColumns: List<String>): Int {
        val normalizedHeaders = headers.map { it.trim().lowercase() }
        for (candidate in acceptedColumns) {
            val idx = normalizedHeaders.indexOf(candidate)
            if (idx >= 0) return idx
        }
        return -1
    }

    companion object {
        const val EXPORTIFY_URL = "https://exportify.app"

        private val ACCEPTED_TRACK_COLUMNS = listOf(
            "track name",
            "track",
            "name",
            "song",
            "song name",
            "title",
            "titulo",
            "título",
            "nome da faixa",
            "musica",
            "música"
        )

        private val ACCEPTED_TRACK_URL_COLUMNS = listOf(
            "track uri",
            "spotify uri",
            "track url",
            "spotify url",
            "uri",
            "url",
            "link",
            "track id"
        )
    }
}
