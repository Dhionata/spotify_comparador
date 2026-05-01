package ui

import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.awt.Desktop
import java.io.File
import java.net.URI
import java.time.Duration
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import javax.swing.JFileChooser
import kotlin.system.exitProcess
import kotlin.time.toKotlinDuration

/**
 * A modern, single-page web interface using WebSockets for real-time interaction and logging.
 */
class WebUserInterface : IConfigurationProvider, IUserInteraction, IUserNotifier, IFileChooser {

    private var port = 8080
    private val server: EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration>

    // Channel to receive user input from WebSocket
    private val inputChannel = Channel<String>(Channel.UNLIMITED)

    // Channel to broadcast logs to WebSocket
    private val logChannel = Channel<String>(Channel.UNLIMITED)

    // Active WebSocket session
    private var activeSession: DefaultWebSocketServerSession? = null

    // Store last command to resend on reconnect
    private var lastCommand: String? = null
    private var lastData: String? = null

    // Deferred to wait for the first connection before proceeding
    private val connectionEstablished = CompletableDeferred<Unit>()

    init {
        setupLogger()

        var startedServer: EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration>? = null
        try {
            startedServer = embeddedServer(Netty, port = 8080) {
                setupServer()
            }
            startedServer.start(wait = false)
            port = 8080
        } catch (e: Exception) {
            println("Port 8080 in use, trying random port...")
            startedServer = embeddedServer(Netty, port = 0) {
                setupServer()
            }
            startedServer.start(wait = false)
            runBlocking {
                port = startedServer.engine.resolvedConnectors().first().port
            }
        }
        server = startedServer
        println("WebUserInterface started on port $port")

        openBrowser()

        // Block main thread until UI is connected to avoid "headless" execution
        runBlocking {
            println("Waiting for browser connection...")
            connectionEstablished.await()
            println("Browser connected!")
        }
    }

    private fun setupLogger() {
        val logger = Logger.getGlobal()
        val handler = object : Handler() {
            override fun publish(record: LogRecord?) {
                record?.let {
                    val msg = "[${it.level}] ${it.message}"
                    // Send to channel non-blocking
                    logChannel.trySend(msg)
                }
            }

            override fun flush() {}
            override fun close() {}
        }
        logger.addHandler(handler)
        // Also add to root logger to catch everything
        Logger.getLogger("").addHandler(handler)
    }

    private fun Application.setupServer() {
        install(WebSockets) {
            pingPeriod = Duration.ofSeconds(60).toKotlinDuration()
            timeout = Duration.ofSeconds(60).toKotlinDuration()
            maxFrameSize = Long.MAX_VALUE
            masking = false
        }

        routing {
            get("/") {
                call.respondText(getIndexHtml(), ContentType.Text.Html)
            }

            webSocket("/ws") {
                activeSession = this
                connectionEstablished.complete(Unit)

                // Resend last command if it exists
                if (lastCommand != null && lastData != null) {
                    send(Frame.Text("$lastCommand:$lastData"))
                }

                // Launch a coroutine to send logs to this session
                val logJob = launch {
                    for (msg in logChannel) {
                        send(Frame.Text("LOG:$msg"))
                    }
                }

                try {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            inputChannel.send(text)
                        }
                    }
                } catch (e: Exception) {
                    Logger.getGlobal().severe("WebSocket Error: ${e.message}")
                    e.printStackTrace()
                } finally {
                    activeSession = null
                    logJob.cancel()
                }
            }
        }
    }

    private fun openBrowser() {
        val url = "http://localhost:$port"
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(URI(url))
        } else {
            println("Open this URL in your browser: $url")
        }
    }

    private suspend fun sendCommand(command: String, data: String = "") {
        lastCommand = command
        lastData = data
        activeSession?.send(Frame.Text("$command:$data")) ?: println("No active UI session to send command: $command")
    }

    private fun waitForInput(): String = runBlocking {
        inputChannel.receive()
    }

    // --- Interface Implementations ---

    override fun getClientId(): String = runBlocking {
        sendCommand("SHOW_INPUT", "Enter Spotify Client ID")
        waitForInput()
    }

    override fun getClientSecret(): String = runBlocking {
        sendCommand("SHOW_INPUT", "Enter Spotify Client Secret")
        waitForInput()
    }

    override fun getPlaylistUrl(): String = runBlocking {
        sendCommand("SHOW_INPUT", "Enter Playlist URL")
        waitForInput()
    }

    override fun getAuthMethod(): Int = runBlocking {
        sendCommand("SHOW_OPTIONS", "Escolha o método de autenticação|Client Credentials (Automático)|Manual Access Token")
        waitForInput().toInt()
    }

    override fun getManualAccessToken(): String = runBlocking {
        sendCommand("SHOW_INPUT", "Digite o Access Token manualmente")
        waitForInput()
    }

    override fun confirmDialog(
        song1: String, song2: String, currentSongNumber: Int, totalSongs: Int, distance: Double, choice: Int
    ): Int = runBlocking {
        val data = "$song1|$song2|$distance|$currentSongNumber|$totalSongs"
        sendCommand("SHOW_CONFIRM", data)
        val result = waitForInput()
        if (result == "YES") 0 else 1
    }

    override fun withoutConfirmDialog(): Boolean = runBlocking {
        sendCommand("SHOW_YESNO", "Deseja salvar todos os pares não perfeitos sem verificar um por um?")
        val result = waitForInput()
        result == "YES"
    }

    override fun optionsList(options: Array<String>): Int = runBlocking {
        sendCommand("SHOW_OPTIONS", "Escolha o método de distância|" + options.joinToString("|"))
        waitForInput().toInt()
    }

    override fun choice(options: Array<String>): Int = runBlocking {
        sendCommand("SHOW_OPTIONS", "Escolha qual deve ser a lista base de comparação|" + options.joinToString("|"))
        waitForInput().toInt()
    }

    override fun handleCloseOption(result: Int) {
        if (result == -1) {
            stop()
            exitProcess(0)
        }
    }

    override fun playlistNotFound(): Int = runBlocking {
        sendCommand("SHOW_ALERT", "error|Playlist não encontrada. Verifique a URL.")
        0
    }

    override fun unexpectedFlow(response: HttpResponse): Int = runBlocking {
        sendCommand("SHOW_OPTIONS", "Erro na Autenticação (${response.status})|Tentar outro método de login|Sair")
        val result = waitForInput().toInt()
        if (result == 1) {
            stop()
            exitProcess(0)
        }
        result
    }

    override fun error(e: Exception): Unit = runBlocking {
        sendCommand("SHOW_ALERT", "error|Erro: ${e.message}")
    }

    fun finishProcess(fileName: String?): Int = runBlocking {
        val msg = if (fileName != null) "Processo finalizado. Arquivo criado: $fileName" else "Processo finalizado. Todas as músicas deram match perfeito!"
        sendCommand("SHOW_OPTIONS", "$msg|Refazer processo (outra playlist)|Sair")
        waitForInput().toInt()
    }

    override fun chooseDirectory(currentDirectory: File?): File? = runBlocking {
        sendCommand("SHOW_OPTIONS", "Selecionar pasta de músicas|Digitar caminho manualmente|Abrir explorador de arquivos")
        val choice = waitForInput().toInt()
        if (choice == 0) {
            sendCommand("SHOW_INPUT", "Enter absolute path to music directory")
            var path = waitForInput()
            path = path.replace("\"", "")
            val file = File(path)
            if (file.exists() && file.isDirectory) file else null
        } else {
            val os = System.getProperty("os.name").lowercase()

            if (os.contains("win")) {
                val tempScript = File.createTempFile("folderpicker", ".ps1")
                tempScript.writeText("""
                    Add-Type -TypeDefinition @"
                    using System;
                    using System.Runtime.InteropServices;
                    public class FolderPicker {
                        [ComImport, Guid("DC1C5A9C-E88A-4dde-A5A1-60F82A20AEF7")] private class FileOpenDialog { }
                        [ComImport, Guid("42f85136-db7e-439c-85f1-e4075d135fc8"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
                        private interface IFileOpenDialog {
                            [PreserveSig] int Show([In] IntPtr parent);
                            void SetFileTypes(); void SetFileTypeIndex(); void GetFileTypeIndex(); void Advise(); void Unadvise();
                            void SetOptions([In] uint fos); void GetOptions(out uint fos); void SetDefaultFolder(); void SetFolder(); void GetFolder(); void GetCurrentSelection(); void SetFileName(); void GetFileName();
                            void SetTitle([In, MarshalAs(UnmanagedType.LPWStr)] string pszTitle); void SetOkButtonLabel(); void SetFileNameLabel();
                            void GetResult(out IShellItem ppsi);
                        }
                        [ComImport, Guid("43826D1E-E718-42EE-BC55-A1E261C37BFE"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
                        private interface IShellItem { void BindToHandler(); void GetParent(); void GetDisplayName([In] uint sigdnName, out IntPtr ppszName); }
                        public static string PickFolder() {
                            IFileOpenDialog dialog = (IFileOpenDialog)new FileOpenDialog();
                            uint options;
                            dialog.GetOptions(out options);
                            dialog.SetOptions(options | 0x00000020); // FOS_PICKFOLDERS
                            dialog.SetTitle("Selecione o diretorio das musicas");
                            if (dialog.Show(IntPtr.Zero) == 0) {
                                IShellItem item;
                                dialog.GetResult(out item);
                                IntPtr pathPtr;
                                item.GetDisplayName(0x80058000, out pathPtr); // SIGDN_FILESYSPATH
                                string path = Marshal.PtrToStringAuto(pathPtr);
                                Marshal.FreeCoTaskMem(pathPtr);
                                return path;
                            }
                            return "";
                        }
                    }
"@
                    [FolderPicker]::PickFolder()
                """.trimIndent())

                try {
                    val process = ProcessBuilder("powershell.exe", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", tempScript.absolutePath).start()
                    val output = process.inputStream.bufferedReader().readText().trim()
                    process.waitFor()
                    tempScript.delete()

                    if (output.isNotBlank()) {
                        val selectedFile = File(output)
                        if (selectedFile.exists() && selectedFile.isDirectory) return@runBlocking selectedFile
                    }
                    return@runBlocking null
                } catch (e: Exception) {
                    Logger.getGlobal().severe("Erro ao abrir explorador nativo do Windows: ${e.message}")
                    tempScript.delete()
                }
            } else if (os.contains("nix") || os.contains("nux") || os.contains("aix")) {
                try {
                    val process = ProcessBuilder("zenity", "--file-selection", "--directory", "--title=Selecione o diretório das músicas").start()
                    val output = process.inputStream.bufferedReader().readText().trim()
                    process.waitFor()
                    if (process.exitValue() == 0 && output.isNotBlank()) {
                        val selectedFile = File(output)
                        if (selectedFile.exists() && selectedFile.isDirectory) return@runBlocking selectedFile
                    }
                    // Retorna null caso usuário tenha fechado a janela (exitValue = 1)
                    if (process.exitValue() == 1 || process.exitValue() == 0) return@runBlocking null 
                } catch (e: Exception) {
                    try {
                        val process = ProcessBuilder("kdialog", "--getexistingdirectory", "/", "--title", "Selecione o diretório das músicas").start()
                        val output = process.inputStream.bufferedReader().readText().trim()
                        process.waitFor()
                        if (process.exitValue() == 0 && output.isNotBlank()) {
                            val selectedFile = File(output)
                            if (selectedFile.exists() && selectedFile.isDirectory) return@runBlocking selectedFile
                        }
                        if (process.exitValue() == 1 || process.exitValue() == 0) return@runBlocking null
                    } catch (e2: Exception) {
                        Logger.getGlobal().warning("Ferramentas nativas do Linux (zenity/kdialog) não encontradas. Usando Fallback Java Swing.")
                    }
                }
            } else if (os.contains("mac")) {
                try {
                    val process = ProcessBuilder("osascript", "-e", "POSIX path of (choose folder with prompt \"Selecione o diretório das músicas\")").start()
                    val output = process.inputStream.bufferedReader().readText().trim()
                    process.waitFor()
                    if (process.exitValue() == 0 && output.isNotBlank()) {
                        val selectedFile = File(output)
                        if (selectedFile.exists() && selectedFile.isDirectory) return@runBlocking selectedFile
                    }
                    return@runBlocking null
                } catch (e: Exception) {
                    Logger.getGlobal().warning("Ferramenta nativa do macOS (osascript) falhou. Usando Fallback Java Swing.")
                }
            }

            // --- FALLBACK PARA JAVA SWING ---
            // Se falhar o método nativo ou se estiver em um SO desconhecido
            try {
                javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName())
            } catch (e: Exception) {}
            
            val chooser = JFileChooser().apply {
                this.currentDirectory = currentDirectory
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                dialogTitle = "Selecione o diretório das músicas"
            }
            chooser.requestFocus()
            val result = chooser.showOpenDialog(null)

            if (result == JFileChooser.APPROVE_OPTION) {
                chooser.selectedFile
            } else {
                null
            }
        }
    }

    fun stop() {
        server.stop(1000, 2000)
    }

    private fun getIndexHtml(): String {
        return $$"""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Spotify Comparador</title>
                <style>
                    :root { --primary: #1db954; --dark: #191414; --light: #ffffff; --gray: #f0f2f5; }
                    body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 0; padding: 0; background-color: var(--gray); display: flex; height: 100vh; }
                    
                    /* Layout */
                    .main-content { flex: 1; padding: 2rem; display: flex; flex-direction: column; align-items: center; justify-content: center; overflow-y: auto; }
                    .log-panel { width: 400px; background-color: var(--dark); color: #0f0; font-family: 'Consolas', monospace; padding: 1rem; overflow-y: auto; display: flex; flex-direction: column; font-size: 0.9rem; border-left: 2px solid #333; }
                    
                    /* Components */
                    .card { background: var(--light); padding: 2rem; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 100%; max-width: 500px; text-align: center; transition: all 0.3s ease; }
                    h2 { color: var(--dark); margin-bottom: 1.5rem; }
                    input[type="text"] { width: 100%; padding: 12px; margin: 10px 0; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; font-size: 1rem; }
                    button { background-color: var(--primary); color: var(--light); border: none; padding: 12px 24px; border-radius: 25px; cursor: pointer; font-weight: bold; font-size: 1rem; margin: 5px; transition: transform 0.1s; }
                    button:hover { background-color: #1ed760; transform: scale(1.05); }
                    button.secondary { background-color: #6c757d; }
                    button.danger { background-color: #dc3545; }
                    
                    /* Dynamic Sections */
                    .hidden { display: none !important; }
                    .log-entry { margin-bottom: 4px; border-bottom: 1px solid #333; padding-bottom: 2px; word-wrap: break-word; }
                    
                    /* Specific Views */
                    .song-compare { display: flex; flex-direction: column; gap: 10px; }
                    .song-box { background: #f8f9fa; padding: 10px; border-radius: 6px; border: 1px solid #eee; }
                    .distance-badge { background: #e9ecef; padding: 5px 10px; border-radius: 15px; font-size: 0.8rem; display: inline-block; margin: 10px 0; }
                </style>
            </head>
            <body>
                <div class="main-content" id="mainArea">
                    <div class="card" id="loadingCard">
                        <h2>Waiting for application...</h2>
                        <div class="loader"></div>
                    </div>

                    <!-- Input Form -->
                    <div class="card hidden" id="inputCard">
                        <h2 id="inputLabel">Input Required</h2>
                        <input type="text" id="inputField" placeholder="Type here...">
                        <button onclick="submitInput()">Submit</button>
                    </div>

                    <!-- Options Form -->
                    <div class="card hidden" id="optionsCard">
                        <h2 id="optionsLabel">Choose an Option</h2>
                        <div id="optionsContainer"></div>
                    </div>

                    <!-- Confirm Match -->
                    <div class="card hidden" id="confirmCard">
                        <h3>Match Confirmation <span id="matchCounter" style="font-size:0.8em; color:#666"></span></h3>
                        <div class="song-compare">
                            <div class="song-box"><strong>Song 1:</strong> <span id="song1"></span></div>
                            <div class="song-box"><strong>Song 2:</strong> <span id="song2"></span></div>
                        </div>
                        <div class="distance-badge">Distance: <span id="distance"></span></div>
                        <h4>Do you agree?</h4>
                        <div>
                            <button onclick="sendResponse('YES')">YES</button>
                            <button class="danger" onclick="sendResponse('NO')">NO</button>
                        </div>
                    </div>
                    
                    <!-- Yes/No Dialog -->
                    <div class="card hidden" id="yesNoCard">
                        <h2 id="yesNoLabel">Question</h2>
                        <div>
                            <button onclick="sendResponse('YES')">YES</button>
                            <button class="secondary" onclick="sendResponse('NO')">NO</button>
                        </div>
                    </div>

                    <!-- Alert -->
                    <div class="card hidden" id="alertCard">
                        <h2 id="alertTitle">Alert</h2>
                        <p id="alertMessage"></p>
                        <button onclick="hideAlert()">OK</button>
                    </div>
                </div>

                <div class="log-panel" id="logPanel">
                    <div style="margin-bottom:10px; font-weight:bold; border-bottom:1px solid #fff;">SYSTEM LOGS</div>
                </div>

                <script>
                    let ws;
                    
                    function connect() {
                        ws = new WebSocket("ws://" + window.location.host + "/ws");
                        
                        ws.onopen = () => {
                            console.log("Connected to server");
                            // If it's a fresh load, show loading. If reconnect, state will be pushed by server.
                            if (document.getElementById('loadingCard').innerHTML.includes("Waiting")) {
                                document.getElementById('loadingCard').innerHTML = "<h2>Connected!</h2><p>Check logs for progress...</p>";
                            }
                        };

                        ws.onmessage = (event) => {
                            const msg = event.data;
                            if (msg.startsWith("LOG:")) {
                                addLog(msg.substring(4));
                            } else {
                                handleCommand(msg);
                            }
                        };
                        
                        ws.onclose = () => {
                            console.log("Disconnected. Reconnecting in 2 seconds...");
                            setTimeout(connect, 2000);
                        };
                        
                        ws.onerror = (err) => {
                            console.error("WebSocket error", err);
                        };
                    }

                    connect();

                    const logPanel = document.getElementById('logPanel');

                    function addLog(text) {
                        const div = document.createElement('div');
                        div.className = 'log-entry';
                        div.textContent = text;
                        logPanel.appendChild(div);
                        logPanel.scrollTop = logPanel.scrollHeight;
                    }

                    function hideAllCards() {
                        document.querySelectorAll('.card').forEach(el => el.classList.add('hidden'));
                    }

                    function handleCommand(raw) {
                        const parts = raw.split(':');
                        const cmd = parts[0];
                        const data = raw.substring(cmd.length + 1);

                        hideAllCards();

                        if (cmd === "SHOW_INPUT") {
                            document.getElementById('inputLabel').textContent = data;
                            document.getElementById('inputField').value = "";
                            document.getElementById('inputCard').classList.remove('hidden');
                            document.getElementById('inputField').focus();
                        } 
                        else if (cmd === "SHOW_OPTIONS") {
                            const opts = data.split('|');
                            document.getElementById('optionsLabel').textContent = opts[0];
                            const container = document.getElementById('optionsContainer');
                            container.innerHTML = '';
                            for (let i = 1; i < opts.length; i++) {
                                const btn = document.createElement('button');
                                btn.textContent = opts[i];
                                btn.className = 'secondary';
                                btn.style.width = '100%';
                                btn.onclick = () => sendResponse((i-1).toString());
                                container.appendChild(btn);
                            }
                            document.getElementById('optionsCard').classList.remove('hidden');
                        }
                        else if (cmd === "SHOW_CONFIRM") {
                            const [s1, s2, dist, curr, total] = data.split('|');
                            document.getElementById('song1').textContent = s1;
                            document.getElementById('song2').textContent = s2;
                            document.getElementById('distance').textContent = dist;
                            document.getElementById('matchCounter').textContent = `(\${curr}/\${total})`;
                            document.getElementById('confirmCard').classList.remove('hidden');
                        }
                        else if (cmd === "SHOW_YESNO") {
                            document.getElementById('yesNoLabel').textContent = data;
                            document.getElementById('yesNoCard').classList.remove('hidden');
                        }
                        else if (cmd === "SHOW_ALERT") {
                            const [type, msg] = data.split('|');
                            document.getElementById('alertTitle').textContent = type.toUpperCase();
                            document.getElementById('alertTitle').style.color = type === 'error' ? 'red' : 'black';
                            document.getElementById('alertMessage').textContent = msg;
                            document.getElementById('alertCard').classList.remove('hidden');
                        }
                    }

                    function submitInput() {
                        const val = document.getElementById('inputField').value;
                        sendResponse(val);
                        document.getElementById('inputCard').classList.add('hidden');
                        document.getElementById('loadingCard').classList.remove('hidden');
                    }

                    function sendResponse(val) {
                        ws.send(val);
                        hideAllCards();
                        document.getElementById('loadingCard').classList.remove('hidden');
                    }
                    
                    function hideAlert() {
                        document.getElementById('alertCard').classList.add('hidden');
                        document.getElementById('loadingCard').classList.remove('hidden');
                    }
                    
                    // Allow Enter key for input
                    document.getElementById('inputField').addEventListener("keypress", function(event) {
                        if (event.key === "Enter") {
                            submitInput();
                        }
                    });
                </script>
            </body>
            </html>
        """.trimIndent()
    }
}
