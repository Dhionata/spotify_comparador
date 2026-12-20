package ui.web

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import ui.web.model.ComparisonStartRequest
import ui.web.model.DirectoryValidationRequest
import ui.web.model.ErrorResponse
import ui.web.model.FinalizeReviewRequest
import ui.web.model.OpenLocalFileRequest
import java.util.logging.Logger

/**
 * Lightweight embedded Ktor CIO server serving the modern Web UI and REST API.
 */
class WebApplicationServer(
    private val service: WebComparisonService,
    private val preferredPort: Int = 8080
) {
    private val logger = Logger.getLogger(this.javaClass.name)
    private var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null
    private val shutdownSignal = CompletableDeferred<Unit>()

    var actualPort: Int = preferredPort
        private set

    fun start(): String {
        val started = try {
            createServer(preferredPort).also {
                it.start(wait = false)
                actualPort = preferredPort
            }
        } catch (_: Exception) {
            logger.info("Porta $preferredPort indisponível, escolhendo porta aleatória.")
            createServer(0).also {
                it.start(wait = false)
                actualPort = runBlocking { it.engine.resolvedConnectors().first().port }
            }
        }
        server = started
        val url = "http://127.0.0.1:$actualPort"
        logger.info("Servidor Web iniciado em $url")
        return url
    }

    fun awaitShutdown() {
        runBlocking {
            shutdownSignal.await()
        }
    }

    fun stop() {
        if (!shutdownSignal.isCompleted) {
            shutdownSignal.complete(Unit)
        }
        server?.stop(gracePeriodMillis = 500, timeoutMillis = 1500)
        server = null
    }

    private fun createServer(port: Int): EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration> {
        return embeddedServer(CIO, host = "127.0.0.1", port = port) {
            configureApplication()
        }
    }

    private fun Application.configureApplication() {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = false
                ignoreUnknownKeys = true
                encodeDefaults = true
            })
        }

        install(StatusPages) {
            exception<IllegalArgumentException> { call, cause ->
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Requisição inválida."))
            }
            exception<IllegalStateException> { call, cause ->
                call.respond(HttpStatusCode.UnprocessableEntity, ErrorResponse(cause.message ?: "Erro ao processar solicitação."))
            }
            exception<Throwable> { call, cause ->
                logger.severe("Erro interno na API Web: ${cause.message}")
                call.respond(HttpStatusCode.InternalServerError, ErrorResponse(cause.message ?: "Erro interno inesperado."))
            }
        }

        routing {
            get("/") {
                call.respondText(loadResource("web/index.html"), ContentType.Text.Html)
            }
            get("/styles.css") {
                call.respondText(loadResource("web/styles.css"), ContentType.Text.CSS)
            }
            get("/app.js") {
                call.respondText(loadResource("web/app.js"), ContentType.Application.JavaScript)
            }
            get("/favicon.svg") {
                val bytes = ui.AppWindowIconLoader.loadFaviconSvgBytes()
                if (bytes != null) {
                    call.respondBytes(bytes, ContentType.Image.SVG)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }
            get("/favicon.ico") {
                val bytes = ui.AppWindowIconLoader.loadFaviconIcoBytes()
                if (bytes != null) {
                    call.respondBytes(bytes, ContentType("image", "x-icon"))
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            get("/api/bootstrap") {
                call.respond(service.getBootstrapData())
            }

            post("/api/csv/upload") {
                val csvContent = call.receiveText()
                call.respond(service.uploadCsv(csvContent))
            }

            post("/api/directory/pick") {
                val body = runCatching { call.receive<DirectoryValidationRequest>() }.getOrNull()
                call.respond(service.pickDirectory(body?.path))
            }

            post("/api/directory/validate") {
                val body = call.receive<DirectoryValidationRequest>()
                call.respond(service.validateDirectory(body.path))
            }

            post("/api/compare") {
                val request = call.receive<ComparisonStartRequest>()
                call.respond(service.runComparison(request))
            }

            post("/api/compare/finalize") {
                val request = call.receive<FinalizeReviewRequest>()
                call.respond(service.finalizeReview(request))
            }

            post("/api/local/open") {
                val request = call.receive<OpenLocalFileRequest>()
                service.openLocalFile(request.path)
                call.respond(mapOf("status" to "opened"))
            }

            post("/api/shutdown") {
                call.respond(mapOf("status" to "shutting_down"))
                shutdownSignal.complete(Unit)
            }
        }
    }

    private fun loadResource(path: String): String {
        val stream = this::class.java.classLoader.getResourceAsStream(path)
            ?: throw IllegalStateException("Recurso estático não encontrado: $path")
        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
