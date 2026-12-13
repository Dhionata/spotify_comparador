package ui.web

import data.ICredentialsRepository
import distance.ComparatorMethodsRegistry
import song.SongRoot
import song.contract.ISongProcessor
import spotify.SpotifyResponse
import spotify.SpotifySongsRequester
import spotify.SpotifyTrackUrlResolver
import spotify.csv.CsvPlaylistSongsProvider
import ui.system.IDirectoryPicker
import ui.system.ILocalFileOpener
import ui.theme.ISystemAccentColorProvider
import ui.web.model.AppBootstrapResponse
import ui.web.model.ComparisonResultResponse
import ui.web.model.ComparisonStartRequest
import ui.web.model.CsvUploadResponse
import ui.web.model.DirectoryValidationResponse
import ui.web.model.FinalizeReviewRequest
import ui.web.model.FinalizeReviewResponse
import ui.web.model.MatchCandidateDto
import ui.web.model.MethodOptionDto
import ui.web.model.UnmatchedSongDto
import java.io.File
import java.nio.file.Paths
import java.util.concurrent.atomic.AtomicReference

/**
 * Coordinates business operations for the Web UI, keeping HTTP routing decoupled from domain logic.
 */
class WebComparisonService(
    private val csvProvider: CsvPlaylistSongsProvider,
    private val songProcessor: ISongProcessor,
    private val songRoot: SongRoot,
    private val credentialsRepository: ICredentialsRepository,
    private val accentColorProvider: ISystemAccentColorProvider,
    private val directoryPicker: IDirectoryPicker,
    private val localFileOpener: ILocalFileOpener
) {
    private val loadedCsvTracks = AtomicReference<Set<String>>(emptySet())
    private val loadedCsvTrackUrls = AtomicReference<Map<String, String>>(emptyMap())
    private val allowedLocalFilePaths = AtomicReference<Set<String>>(emptySet())
    private val lastSpotifyUrlsByNormalized = AtomicReference<Map<String, String>>(emptyMap())
    private val lastLocalPathsByNormalized = AtomicReference<Map<String, String>>(emptyMap())

    fun getBootstrapData(): AppBootstrapResponse {
        val defaultMusicDir = Paths.get(System.getProperty("user.home"), "Music").toFile()
        val hasCreds = !credentialsRepository.getClientId().isNullOrBlank() &&
            !credentialsRepository.getClientSecret().isNullOrBlank()

        return AppBootstrapResponse(
            exportifyUrl = CsvPlaylistSongsProvider.EXPORTIFY_URL,
            systemAccent = accentColorProvider.getSystemAccentColor(),
            methods = ComparatorMethodsRegistry.methods.map {
                MethodOptionDto(name = it.name, description = it.description)
            },
            hasSavedCredentials = hasCreds,
            defaultMusicDirectory = if (defaultMusicDir.exists()) defaultMusicDir.absolutePath else ""
        )
    }

    fun uploadCsv(content: String): CsvUploadResponse {
        val result = csvProvider.parseFromContent(content)
        loadedCsvTracks.set(result.tracks)
        loadedCsvTrackUrls.set(result.trackUrls)
        return CsvUploadResponse(
            trackCount = result.tracks.size,
            totalRows = result.totalRows,
            trackColumn = result.trackColumnName,
            sampleTracks = result.tracks.take(5)
        )
    }

    fun pickDirectory(currentPath: String?): DirectoryValidationResponse {
        val initial = currentPath?.takeIf { it.isNotBlank() }?.let { File(it) }
            ?.takeIf { it.exists() && it.isDirectory }
            ?: Paths.get(System.getProperty("user.home"), "Music").toFile().takeIf { it.exists() }

        val selected = directoryPicker.pickDirectory(initial)
            ?: return DirectoryValidationResponse(
                valid = false,
                path = currentPath.orEmpty(),
                audioFileCount = 0,
                message = "Nenhuma pasta selecionada."
            )

        return validateDirectory(selected.absolutePath)
    }

    fun validateDirectory(rawPath: String): DirectoryValidationResponse {
        val cleanedPath = rawPath.trim().removeSurrounding("\"")
        if (cleanedPath.isBlank()) {
            return DirectoryValidationResponse(
                valid = false,
                path = "",
                audioFileCount = 0,
                message = "Informe o caminho da pasta com suas músicas."
            )
        }
        val dir = File(cleanedPath)
        if (!dir.exists() || !dir.isDirectory) {
            return DirectoryValidationResponse(
                valid = false,
                path = cleanedPath,
                audioFileCount = 0,
                message = "Diretório não encontrado ou inválido."
            )
        }
        val count = songRoot.countAudioFiles(dir)
        return if (count > 0) {
            DirectoryValidationResponse(
                valid = true,
                path = dir.absolutePath,
                audioFileCount = count,
                message = "$count arquivo(s) de áudio (.mp3 / .flac) encontrado(s)."
            )
        } else {
            DirectoryValidationResponse(
                valid = false,
                path = dir.absolutePath,
                audioFileCount = 0,
                message = "Nenhum arquivo .mp3 ou .flac encontrado nesta pasta."
            )
        }
    }

    suspend fun runComparison(request: ComparisonStartRequest): ComparisonResultResponse {
        val startTime = System.currentTimeMillis()

        val methodInfo = ComparatorMethodsRegistry.findByName(request.methodName)
            ?: throw IllegalArgumentException("Método de comparação inválido: ${request.methodName}")

        val dirValidation = validateDirectory(request.directoryPath)
        require(dirValidation.valid) { dirValidation.message }

        val (spotifySongs, spotifyTrackUrls) = resolveSpotifySongsWithUrls(request)
        require(spotifySongs.isNotEmpty()) { "Nenhuma música encontrada na lista do Spotify." }

        val localTracks = songRoot.readTracksFromDirectory(File(dirValidation.path))
        val localSongs = localTracks.mapTo(LinkedHashSet(localTracks.size)) { it.title }
        require(localSongs.isNotEmpty()) { "Nenhuma música válida encontrada na pasta local." }

        val spotifyUrlsByNormalized = HashMap<String, String>(spotifySongs.size)
        for (title in spotifySongs) {
            val normalized = songProcessor.lowerCaseAndAccents(title)
            val url = spotifyTrackUrls[title] ?: SpotifyTrackUrlResolver.searchUrl(title)
            spotifyUrlsByNormalized.putIfAbsent(normalized, url)
        }

        val localPathsByNormalized = HashMap<String, String>(localTracks.size)
        val canonicalPaths = HashSet<String>(localTracks.size)
        for (track in localTracks) {
            val normalized = songProcessor.lowerCaseAndAccents(track.title)
            val canonicalPath = track.file.canonicalPath
            localPathsByNormalized.putIfAbsent(normalized, canonicalPath)
            canonicalPaths.add(canonicalPath)
        }

        allowedLocalFilePaths.set(canonicalPaths)
        lastSpotifyUrlsByNormalized.set(spotifyUrlsByNormalized)
        lastLocalPathsByNormalized.set(localPathsByNormalized)

        val isSpotifyBase = !request.baseList.equals("Root", ignoreCase = true)
        val (primarySet, secondarySet) = if (isSpotifyBase) {
            spotifySongs to localSongs
        } else {
            localSongs to spotifySongs
        }

        val primaryNormalizedCount = primarySet.mapTo(HashSet(primarySet.size)) {
            songProcessor.lowerCaseAndAccents(it)
        }.size

        val nonExactResults = songProcessor.processSongs(primarySet, secondarySet, methodInfo.distanceFunction)
        val exactMatches = (primaryNormalizedCount - nonExactResults.size).coerceAtLeast(0)

        val immediateUnmatched = nonExactResults
            .filter { it.second.isEmpty() || it.third.isInfinite() }
            .map { it.first }
            .sorted()

        val candidates = nonExactResults
            .filterNot { it.second.isEmpty() || it.third.isInfinite() }
            .sortedBy { it.third }
            .map { (primary, secondary, distance) ->
                val spotifyUrl = if (isSpotifyBase) {
                    spotifyUrlsByNormalized[primary] ?: SpotifyTrackUrlResolver.searchUrl(primary)
                } else {
                    spotifyUrlsByNormalized[secondary] ?: SpotifyTrackUrlResolver.searchUrl(secondary)
                }
                val localFilePath = if (isSpotifyBase) {
                    localPathsByNormalized[secondary]
                } else {
                    localPathsByNormalized[primary]
                }
                MatchCandidateDto(
                    primarySong = primary,
                    secondarySong = secondary,
                    distance = distance,
                    spotifyUrl = spotifyUrl,
                    localFilePath = localFilePath
                )
            }

        val elapsed = System.currentTimeMillis() - startTime

        return if (!request.reviewManually || candidates.isEmpty()) {
            val allUnmatched = (immediateUnmatched + candidates.map { it.primarySong }).distinct().sorted()
            val savedFileName = saveUnmatchedFile(
                unmatchedSongs = allUnmatched,
                baseList = if (isSpotifyBase) "Spotify" else "Root",
                methodName = methodInfo.name
            )
            ComparisonResultResponse(
                totalSpotify = spotifySongs.size,
                totalLocal = localSongs.size,
                exactMatches = exactMatches,
                candidatesForReview = emptyList(),
                immediateUnmatched = immediateUnmatched,
                unmatchedSongs = allUnmatched,
                unmatchedItems = buildUnmatchedItems(allUnmatched, isSpotifyBase),
                savedFileName = savedFileName,
                elapsedMs = elapsed
            )
        } else {
            ComparisonResultResponse(
                totalSpotify = spotifySongs.size,
                totalLocal = localSongs.size,
                exactMatches = exactMatches,
                candidatesForReview = candidates,
                immediateUnmatched = immediateUnmatched,
                unmatchedSongs = emptyList(),
                unmatchedItems = emptyList(),
                savedFileName = null,
                elapsedMs = elapsed
            )
        }
    }

    fun finalizeReview(request: FinalizeReviewRequest): FinalizeReviewResponse {
        val isSpotifyBase = !request.baseList.equals("Root", ignoreCase = true)
        val baseLabel = if (isSpotifyBase) "Spotify" else "Root"
        val cleaned = request.unmatchedSongs.map { it.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
        val savedFileName = saveUnmatchedFile(cleaned, baseLabel, request.methodName)
        return FinalizeReviewResponse(
            savedFileName = savedFileName,
            totalUnmatched = cleaned.size,
            unmatchedSongs = cleaned,
            unmatchedItems = buildUnmatchedItems(cleaned, isSpotifyBase)
        )
    }

    fun openLocalFile(rawPath: String) {
        val cleaned = rawPath.trim()
        require(cleaned.isNotEmpty()) { "Caminho do arquivo local não informado." }

        val canonicalFile = File(cleaned).canonicalFile
        require(canonicalFile.canonicalPath in allowedLocalFilePaths.get()) {
            "Arquivo não pertence à pasta de músicas comparada."
        }
        require(canonicalFile.exists() && canonicalFile.isFile) {
            "Arquivo local não encontrado: ${canonicalFile.name}"
        }
        require(canonicalFile.extension.lowercase() in SongRoot.SUPPORTED_EXTENSIONS) {
            "Formato de arquivo não suportado para reprodução."
        }

        val opened = localFileOpener.openFile(canonicalFile)
        if (!opened) {
            throw IllegalStateException("Não foi possível abrir '${canonicalFile.name}' no player padrão do sistema.")
        }
    }

    private fun buildUnmatchedItems(unmatchedSongs: List<String>, isSpotifyBase: Boolean): List<UnmatchedSongDto> {
        val spotifyUrls = lastSpotifyUrlsByNormalized.get()
        val localPaths = lastLocalPathsByNormalized.get()
        return unmatchedSongs.map { title ->
            if (isSpotifyBase) {
                UnmatchedSongDto(
                    title = title,
                    spotifyUrl = spotifyUrls[title] ?: SpotifyTrackUrlResolver.searchUrl(title)
                )
            } else {
                UnmatchedSongDto(
                    title = title,
                    localFilePath = localPaths[title]
                )
            }
        }
    }

    private suspend fun resolveSpotifySongsWithUrls(request: ComparisonStartRequest): Pair<Set<String>, Map<String, String>> {
        return when (request.sourceType.lowercase()) {
            "csv" -> {
                val tracks = loadedCsvTracks.get()
                require(tracks.isNotEmpty()) {
                    "Nenhum arquivo CSV foi carregado. Selecione um arquivo .csv antes de comparar."
                }
                tracks to loadedCsvTrackUrls.get()
            }
            "api" -> {
                val url = request.playlistUrl.trim()
                require(SPOTIFY_PLAYLIST_URL_REGEX.containsMatchIn(url)) {
                    "URL da playlist do Spotify inválida. Exemplo: https://open.spotify.com/playlist/..."
                }
                val clientId = request.clientId.trim().ifBlank { credentialsRepository.getClientId().orEmpty() }
                val clientSecret = request.clientSecret.trim().ifBlank { credentialsRepository.getClientSecret().orEmpty() }
                require(clientId.isNotBlank() && clientSecret.isNotBlank()) {
                    "Informe o Client ID e o Client Secret do Spotify."
                }
                if (request.clientId.isNotBlank() && request.clientSecret.isNotBlank()) {
                    credentialsRepository.saveCredentials(clientId, clientSecret)
                }
                val configProvider = StaticConfigurationProvider(clientId, clientSecret, url)
                val notifier = ThrowingUserNotifier()
                val response = SpotifyResponse(
                    userInput = configProvider,
                    userNotifier = notifier,
                    credentialsRepository = credentialsRepository
                )
                val requester = SpotifySongsRequester(
                    credentialsRepository = credentialsRepository,
                    spotifyResponse = response
                )
                val tracksWithUrls = requester.makeRequestWithUrls(url)
                tracksWithUrls.keys to tracksWithUrls
            }
            else -> throw IllegalArgumentException("Tipo de fonte inválido: ${request.sourceType}")
        }
    }

    private fun saveUnmatchedFile(unmatchedSongs: List<String>, baseList: String, methodName: String): String? {
        if (unmatchedSongs.isEmpty()) return null
        val safeMethod = methodName.replace(Regex("[^A-Za-z0-9_-]"), "")
        val fileName = "${baseList}SongsWithoutMatch$safeMethod${unmatchedSongs.toSet().hashCode()}.txt"
        File(fileName).writeText(unmatchedSongs.joinToString("\n"))
        return fileName
    }

    companion object {
        private val SPOTIFY_PLAYLIST_URL_REGEX = Regex("open\\.spotify\\.com/playlist/[A-Za-z0-9]+")
    }
}
