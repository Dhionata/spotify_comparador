(() => {
    "use strict";

    const state = {
        sourceType: "csv",
        csvLoaded: false,
        csvTrackCount: 0,
        directoryValid: false,
        directoryPath: "",
        hasSavedCredentials: false,
        methods: [],
        systemAccent: { available: false, hexColor: null, reason: null },
        reviewQueue: [],
        reviewIndex: 0,
        rejectedSongs: [],
        immediateUnmatched: [],
        lastResult: null,
        finalUnmatchedSongs: [],
        finalUnmatchedItems: []
    };

    const el = {
        globalAlert: document.getElementById("globalAlert"),
        themeButtons: document.querySelectorAll(".theme-btn"),
        adaptiveThemeBtn: document.getElementById("adaptiveThemeBtn"),
        adaptiveSwatch: document.getElementById("adaptiveSwatch"),
        adaptiveLabel: document.getElementById("adaptiveLabel"),
        shutdownBtn: document.getElementById("shutdownBtn"),

        setupView: document.getElementById("setupView"),
        loadingView: document.getElementById("loadingView"),
        loadingTitle: document.getElementById("loadingTitle"),
        loadingSubtitle: document.getElementById("loadingSubtitle"),
        reviewView: document.getElementById("reviewView"),
        resultsView: document.getElementById("resultsView"),

        sourceTabs: document.querySelectorAll(".segment[data-source]"),
        csvSourcePanel: document.getElementById("csvSourcePanel"),
        apiSourcePanel: document.getElementById("apiSourcePanel"),
        exportifyLink: document.getElementById("exportifyLink"),
        csvDropzone: document.getElementById("csvDropzone"),
        csvFileInput: document.getElementById("csvFileInput"),
        csvStatus: document.getElementById("csvStatus"),

        playlistUrlInput: document.getElementById("playlistUrlInput"),
        playlistUrlHint: document.getElementById("playlistUrlHint"),
        clientIdInput: document.getElementById("clientIdInput"),
        clientSecretInput: document.getElementById("clientSecretInput"),
        savedCredsHint: document.getElementById("savedCredsHint"),

        directoryInput: document.getElementById("directoryInput"),
        pickDirectoryBtn: document.getElementById("pickDirectoryBtn"),
        validateDirBtn: document.getElementById("validateDirBtn"),
        directoryStatus: document.getElementById("directoryStatus"),

        methodSelect: document.getElementById("methodSelect"),
        methodDescription: document.getElementById("methodDescription"),
        baseListSelect: document.getElementById("baseListSelect"),
        reviewManuallyCheckbox: document.getElementById("reviewManuallyCheckbox"),
        formValidationHint: document.getElementById("formValidationHint"),
        compareBtn: document.getElementById("compareBtn"),

        reviewCounter: document.getElementById("reviewCounter"),
        reviewProgressFill: document.getElementById("reviewProgressFill"),
        primaryLabel: document.getElementById("primaryLabel"),
        secondaryLabel: document.getElementById("secondaryLabel"),
        reviewPrimarySong: document.getElementById("reviewPrimarySong"),
        reviewSecondarySong: document.getElementById("reviewSecondarySong"),
        primarySpotifyLink: document.getElementById("primarySpotifyLink"),
        primaryLocalBtn: document.getElementById("primaryLocalBtn"),
        secondarySpotifyLink: document.getElementById("secondarySpotifyLink"),
        secondaryLocalBtn: document.getElementById("secondaryLocalBtn"),
        reviewDistance: document.getElementById("reviewDistance"),
        acceptMatchBtn: document.getElementById("acceptMatchBtn"),
        rejectMatchBtn: document.getElementById("rejectMatchBtn"),
        skipReviewBtn: document.getElementById("skipReviewBtn"),

        resultsSummaryText: document.getElementById("resultsSummaryText"),
        statSpotify: document.getElementById("statSpotify"),
        statLocal: document.getElementById("statLocal"),
        statExact: document.getElementById("statExact"),
        statUnmatched: document.getElementById("statUnmatched"),
        savedFileBanner: document.getElementById("savedFileBanner"),
        unmatchedSection: document.getElementById("unmatchedSection"),
        searchUnmatchedInput: document.getElementById("searchUnmatchedInput"),
        downloadTxtBtn: document.getElementById("downloadTxtBtn"),
        unmatchedList: document.getElementById("unmatchedList"),
        newComparisonBtn: document.getElementById("newComparisonBtn")
    };

    const SPOTIFY_PLAYLIST_REGEX = /open\.spotify\.com\/playlist\/[A-Za-z0-9]+/;

    /* ======================================================================
       Theme Management (Light, Strict AMOLED, Adaptive)
       ====================================================================== */

    function computeContrastColor(hex) {
        const clean = hex.replace("#", "");
        const r = parseInt(clean.substring(0, 2), 16) / 255;
        const g = parseInt(clean.substring(2, 4), 16) / 255;
        const b = parseInt(clean.substring(4, 6), 16) / 255;
        const toLinear = (c) => (c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4));
        const luminance = 0.2126 * toLinear(r) + 0.7152 * toLinear(g) + 0.0722 * toLinear(b);
        return luminance > 0.42 ? "#000000" : "#ffffff";
    }

    function applyTheme(theme) {
        let resolvedTheme = theme;
        if (resolvedTheme === "adaptive" && !state.systemAccent.available) {
            resolvedTheme = "amoled";
        }
        document.documentElement.setAttribute("data-theme", resolvedTheme);
        localStorage.setItem("spotify_comparador_theme", resolvedTheme);

        el.themeButtons.forEach((btn) => {
            btn.classList.toggle("active", btn.dataset.themeChoice === resolvedTheme);
        });
    }

    function configureAdaptiveTheme(systemAccent) {
        state.systemAccent = systemAccent || { available: false };
        if (state.systemAccent.available && state.systemAccent.hexColor) {
            const hex = state.systemAccent.hexColor;
            document.documentElement.style.setProperty("--system-accent", hex);
            document.documentElement.style.setProperty("--system-accent-contrast", computeContrastColor(hex));
            el.adaptiveSwatch.style.backgroundColor = hex;
            el.adaptiveSwatch.style.borderColor = hex;
            el.adaptiveThemeBtn.disabled = false;
            el.adaptiveThemeBtn.title = `Cor predominante detectada do sistema: ${hex}`;
            el.adaptiveLabel.textContent = "Adaptativo";
        } else {
            el.adaptiveThemeBtn.disabled = true;
            el.adaptiveSwatch.style.display = "none";
            el.adaptiveLabel.textContent = "Adaptativo (Indisponível)";
            el.adaptiveThemeBtn.title = state.systemAccent.reason || "Cor do sistema indisponível neste ambiente.";
        }

        const saved = localStorage.getItem("spotify_comparador_theme") || "amoled";
        applyTheme(saved);
    }

    /* ======================================================================
       UI Helpers & Validation
       ====================================================================== */

    function showAlert(message) {
        if (!message) {
            el.globalAlert.classList.add("hidden");
            el.globalAlert.textContent = "";
            return;
        }
        el.globalAlert.textContent = message;
        el.globalAlert.classList.remove("hidden");
    }

    function setView(viewName) {
        el.setupView.classList.toggle("hidden", viewName !== "setup");
        el.loadingView.classList.toggle("hidden", viewName !== "loading");
        el.reviewView.classList.toggle("hidden", viewName !== "review");
        el.resultsView.classList.toggle("hidden", viewName !== "results");
    }

    function setStatusBox(node, ok, message) {
        node.classList.remove("hidden", "status-ok", "status-error");
        node.classList.add(ok ? "status-ok" : "status-error");
        node.textContent = message;
    }

    function validateForm() {
        let sourceOk = false;
        let hint = "";

        if (state.sourceType === "csv") {
            sourceOk = state.csvLoaded;
            if (!sourceOk) hint = "Selecione um arquivo .csv exportado da sua playlist.";
        } else {
            const url = el.playlistUrlInput.value.trim();
            const urlValid = SPOTIFY_PLAYLIST_REGEX.test(url);
            const hasCreds = state.hasSavedCredentials ||
                (el.clientIdInput.value.trim().length > 0 && el.clientSecretInput.value.trim().length > 0);

            if (url.length > 0 && !urlValid) {
                el.playlistUrlHint.textContent = "URL inválida. Use o formato https://open.spotify.com/playlist/...";
                el.playlistUrlHint.classList.add("error");
            } else {
                el.playlistUrlHint.textContent = "";
                el.playlistUrlHint.classList.remove("error");
            }

            sourceOk = urlValid && hasCreds;
            if (!urlValid) hint = "Informe uma URL válida da playlist do Spotify.";
            else if (!hasCreds) hint = "Informe Client ID e Client Secret do Spotify.";
        }

        if (sourceOk && !state.directoryValid) {
            hint = "Escolha e valide uma pasta local contendo arquivos .mp3 ou .flac.";
        }

        const ready = sourceOk && state.directoryValid;
        el.compareBtn.disabled = !ready;
        el.formValidationHint.textContent = ready ? "Tudo pronto para comparar." : hint;
    }

    /* ======================================================================
       API Calls
       ====================================================================== */

    async function apiFetch(url, options = {}) {
        const response = await fetch(url, options);
        const contentType = response.headers.get("content-type") || "";
        const data = contentType.includes("application/json") ? await response.json() : await response.text();
        if (!response.ok) {
            const msg = (data && data.error) ? data.error : `Erro HTTP ${response.status}`;
            throw new Error(msg);
        }
        return data;
    }

    async function loadBootstrap() {
        try {
            const data = await apiFetch("/api/bootstrap");
            if (data.exportifyUrl) {
                el.exportifyLink.href = data.exportifyUrl;
            }
            configureAdaptiveTheme(data.systemAccent);

            state.methods = data.methods || [];
            el.methodSelect.innerHTML = "";
            state.methods.forEach((m) => {
                const option = document.createElement("option");
                option.value = m.name;
                option.textContent = m.name;
                el.methodSelect.appendChild(option);
            });
            updateMethodDescription();

            state.hasSavedCredentials = Boolean(data.hasSavedCredentials);
            el.savedCredsHint.classList.toggle("hidden", !state.hasSavedCredentials);

            if (data.defaultMusicDirectory) {
                el.directoryInput.value = data.defaultMusicDirectory;
                await validateDirectory(data.defaultMusicDirectory, true);
            }
            validateForm();
        } catch (err) {
            showAlert("Falha ao inicializar aplicação: " + err.message);
        }
    }

    function updateMethodDescription() {
        const selected = state.methods.find((m) => m.name === el.methodSelect.value);
        el.methodDescription.textContent = selected ? selected.description : "";
    }

    async function handleCsvFile(file) {
        showAlert(null);
        if (!file) return;
        if (!file.name.toLowerCase().endsWith(".csv")) {
            state.csvLoaded = false;
            setStatusBox(el.csvStatus, false, "Formato inválido: selecione um arquivo com extensão .csv.");
            validateForm();
            return;
        }

        try {
            const text = await file.text();
            const res = await apiFetch("/api/csv/upload", {
                method: "POST",
                headers: { "Content-Type": "text/csv; charset=utf-8" },
                body: text
            });
            state.csvLoaded = true;
            state.csvTrackCount = res.trackCount;
            setStatusBox(
                el.csvStatus,
                true,
                `${file.name} carregado — ${res.trackCount} músicas únicas encontradas (coluna "${res.trackColumn}").`
            );
        } catch (err) {
            state.csvLoaded = false;
            setStatusBox(el.csvStatus, false, err.message);
        } finally {
            validateForm();
        }
    }

    async function validateDirectory(path, silentIfInvalid = false) {
        const cleaned = (path || "").trim();
        if (!cleaned) {
            state.directoryValid = false;
            state.directoryPath = "";
            if (!silentIfInvalid) {
                setStatusBox(el.directoryStatus, false, "Informe o caminho da pasta com suas músicas.");
            }
            validateForm();
            return;
        }
        try {
            const res = await apiFetch("/api/directory/validate", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ path: cleaned })
            });
            state.directoryValid = res.valid;
            state.directoryPath = res.path;
            el.directoryInput.value = res.path;
            if (res.valid || !silentIfInvalid) {
                setStatusBox(el.directoryStatus, res.valid, res.message);
            }
        } catch (err) {
            state.directoryValid = false;
            setStatusBox(el.directoryStatus, false, err.message);
        } finally {
            validateForm();
        }
    }

    async function pickDirectory() {
        showAlert(null);
        el.pickDirectoryBtn.disabled = true;
        el.pickDirectoryBtn.textContent = "Abrindo...";
        try {
            const res = await apiFetch("/api/directory/pick", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ path: el.directoryInput.value.trim() })
            });
            if (res.path) {
                el.directoryInput.value = res.path;
                state.directoryValid = res.valid;
                state.directoryPath = res.path;
                setStatusBox(el.directoryStatus, res.valid, res.message);
            }
        } catch (err) {
            showAlert("Não foi possível abrir o seletor de pastas: " + err.message);
        } finally {
            el.pickDirectoryBtn.disabled = false;
            el.pickDirectoryBtn.textContent = "Escolher pasta";
            validateForm();
        }
    }

    /* ======================================================================
       Comparison & Review Flow
       ====================================================================== */

    async function startComparison() {
        showAlert(null);
        setView("loading");
        el.loadingTitle.textContent = "Comparando músicas...";
        el.loadingSubtitle.textContent = "Lendo metadados locais e calculando similaridades.";

        try {
            const payload = {
                sourceType: state.sourceType,
                playlistUrl: el.playlistUrlInput.value.trim(),
                clientId: el.clientIdInput.value.trim(),
                clientSecret: el.clientSecretInput.value.trim(),
                directoryPath: state.directoryPath,
                methodName: el.methodSelect.value,
                baseList: el.baseListSelect.value,
                reviewManually: el.reviewManuallyCheckbox.checked
            };

            const res = await apiFetch("/api/compare", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });

            state.lastResult = res;

            if (res.candidatesForReview && res.candidatesForReview.length > 0) {
                state.reviewQueue = res.candidatesForReview;
                state.reviewIndex = 0;
                state.rejectedSongs = [];
                state.immediateUnmatched = res.immediateUnmatched || [];
                const isSpotifyBase = el.baseListSelect.value === "Spotify";
                el.primaryLabel.textContent = isSpotifyBase ? "Spotify" : "Pasta Local";
                el.secondaryLabel.textContent = isSpotifyBase ? "Pasta Local" : "Spotify";
                setView("review");
                renderCurrentReviewItem();
            } else {
                renderResults(res.unmatchedSongs || [], res.unmatchedItems || [], res.savedFileName);
            }
        } catch (err) {
            setView("setup");
            showAlert(err.message);
        }
    }

    function configureCompareAction(spotifyLinkEl, localBtnEl, spotifyUrl, localFilePath) {
        if (spotifyUrl) {
            spotifyLinkEl.href = spotifyUrl;
            spotifyLinkEl.classList.remove("hidden");
        } else {
            spotifyLinkEl.removeAttribute("href");
            spotifyLinkEl.classList.add("hidden");
        }

        if (localFilePath) {
            localBtnEl.dataset.localPath = localFilePath;
            localBtnEl.title = localFilePath;
            localBtnEl.classList.remove("hidden");
        } else {
            delete localBtnEl.dataset.localPath;
            localBtnEl.removeAttribute("title");
            localBtnEl.classList.add("hidden");
        }
    }

    async function openLocalAudioFile(filePath, triggerBtn) {
        if (!filePath) return;
        showAlert(null);
        const originalText = triggerBtn ? triggerBtn.textContent : "";
        if (triggerBtn) {
            triggerBtn.disabled = true;
            triggerBtn.textContent = "Abrindo...";
        }
        try {
            await apiFetch("/api/local/open", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ path: filePath })
            });
        } catch (err) {
            showAlert("Não foi possível abrir a música local: " + err.message);
        } finally {
            if (triggerBtn) {
                triggerBtn.disabled = false;
                triggerBtn.textContent = originalText;
            }
        }
    }

    function renderCurrentReviewItem() {
        const total = state.reviewQueue.length;
        const item = state.reviewQueue[state.reviewIndex];
        const isSpotifyBase = el.baseListSelect.value === "Spotify";

        el.reviewCounter.textContent = `${state.reviewIndex + 1} / ${total}`;
        el.reviewProgressFill.style.width = `${((state.reviewIndex + 1) / total) * 100}%`;
        el.reviewPrimarySong.textContent = item.primarySong;
        el.reviewSecondarySong.textContent = item.secondarySong;
        el.reviewDistance.textContent = Number.isFinite(item.distance) ? item.distance.toFixed(4) : "∞";

        if (isSpotifyBase) {
            configureCompareAction(el.primarySpotifyLink, el.primaryLocalBtn, item.spotifyUrl, null);
            configureCompareAction(el.secondarySpotifyLink, el.secondaryLocalBtn, null, item.localFilePath);
        } else {
            configureCompareAction(el.primarySpotifyLink, el.primaryLocalBtn, null, item.localFilePath);
            configureCompareAction(el.secondarySpotifyLink, el.secondaryLocalBtn, item.spotifyUrl, null);
        }
    }

    async function handleReviewDecision(accepted) {
        const item = state.reviewQueue[state.reviewIndex];
        if (!accepted) {
            state.rejectedSongs.push(item.primarySong);
        }
        state.reviewIndex++;
        if (state.reviewIndex < state.reviewQueue.length) {
            renderCurrentReviewItem();
        } else {
            await finalizeReview();
        }
    }

    async function skipRemainingReview() {
        for (let i = state.reviewIndex; i < state.reviewQueue.length; i++) {
            state.rejectedSongs.push(state.reviewQueue[i].primarySong);
        }
        await finalizeReview();
    }

    async function finalizeReview() {
        setView("loading");
        el.loadingTitle.textContent = "Salvando resultado...";
        el.loadingSubtitle.textContent = "Gerando lista de músicas sem correspondência.";

        try {
            const allUnmatched = [...state.immediateUnmatched, ...state.rejectedSongs];
            const res = await apiFetch("/api/compare/finalize", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    unmatchedSongs: allUnmatched,
                    baseList: el.baseListSelect.value,
                    methodName: el.methodSelect.value
                })
            });
            renderResults(res.unmatchedSongs || [], res.unmatchedItems || [], res.savedFileName);
        } catch (err) {
            setView("setup");
            showAlert("Erro ao finalizar revisão: " + err.message);
        }
    }

    function renderResults(unmatchedSongs, unmatchedItems, savedFileName) {
        state.finalUnmatchedSongs = unmatchedSongs;
        state.finalUnmatchedItems = (unmatchedItems && unmatchedItems.length > 0)
            ? unmatchedItems
            : unmatchedSongs.map((title) => ({ title, spotifyUrl: null, localFilePath: null }));
        const res = state.lastResult;

        el.statSpotify.textContent = res.totalSpotify;
        el.statLocal.textContent = res.totalLocal;
        el.statExact.textContent = res.exactMatches;
        el.statUnmatched.textContent = unmatchedSongs.length;
        el.resultsSummaryText.textContent = `Algoritmo: ${el.methodSelect.value} · Concluído em ${(res.elapsedMs / 1000).toFixed(2)}s`;

        if (savedFileName) {
            setStatusBox(el.savedFileBanner, true, `Arquivo salvo automaticamente na pasta do projeto: ${savedFileName}`);
        } else {
            setStatusBox(el.savedFileBanner, true, "Todas as músicas tiveram correspondência!");
        }

        el.unmatchedSection.classList.toggle("hidden", unmatchedSongs.length === 0);
        el.searchUnmatchedInput.value = "";
        renderUnmatchedList(state.finalUnmatchedItems);
        setView("results");
    }

    function renderUnmatchedList(items) {
        el.unmatchedList.innerHTML = "";
        const fragment = document.createDocumentFragment();
        items.forEach((item) => {
            const li = document.createElement("li");
            const titleSpan = document.createElement("span");
            titleSpan.className = "song-item-title";
            titleSpan.textContent = item.title;
            li.appendChild(titleSpan);

            if (item.spotifyUrl || item.localFilePath) {
                const actions = document.createElement("div");
                actions.className = "song-item-actions";

                if (item.spotifyUrl) {
                    const link = document.createElement("a");
                    link.href = item.spotifyUrl;
                    link.target = "_blank";
                    link.rel = "noopener noreferrer";
                    link.className = "btn-outline btn-xs compare-action-btn";
                    link.textContent = "Spotify ↗";
                    actions.appendChild(link);
                }

                if (item.localFilePath) {
                    const btn = document.createElement("button");
                    btn.type = "button";
                    btn.className = "btn-outline btn-xs compare-action-btn";
                    btn.textContent = "▶ Tocar";
                    btn.title = item.localFilePath;
                    btn.addEventListener("click", () => openLocalAudioFile(item.localFilePath, btn));
                    actions.appendChild(btn);
                }

                li.appendChild(actions);
            }

            fragment.appendChild(li);
        });
        el.unmatchedList.appendChild(fragment);
    }

    function downloadTxt() {
        const blob = new Blob([state.finalUnmatchedSongs.join("\n")], { type: "text/plain;charset=utf-8" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `SongsWithoutMatch_${el.baseListSelect.value}_${el.methodSelect.value}.txt`;
        a.click();
        URL.revokeObjectURL(url);
    }

    /* ======================================================================
       Event Listeners
       ====================================================================== */

    el.themeButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            if (!btn.disabled) applyTheme(btn.dataset.themeChoice);
        });
    });

    el.sourceTabs.forEach((tab) => {
        tab.addEventListener("click", () => {
            state.sourceType = tab.dataset.source;
            el.sourceTabs.forEach((t) => {
                const active = t === tab;
                t.classList.toggle("active", active);
                t.setAttribute("aria-selected", String(active));
            });
            el.csvSourcePanel.classList.toggle("hidden", state.sourceType !== "csv");
            el.apiSourcePanel.classList.toggle("hidden", state.sourceType !== "api");
            validateForm();
        });
    });

    el.csvDropzone.addEventListener("click", () => el.csvFileInput.click());
    el.csvDropzone.addEventListener("keydown", (e) => {
        if (e.key === "Enter" || e.key === " ") {
            e.preventDefault();
            el.csvFileInput.click();
        }
    });
    el.csvFileInput.addEventListener("change", (e) => handleCsvFile(e.target.files[0]));

    el.csvDropzone.addEventListener("dragover", (e) => {
        e.preventDefault();
        el.csvDropzone.classList.add("drag-over");
    });
    el.csvDropzone.addEventListener("dragleave", () => el.csvDropzone.classList.remove("drag-over"));
    el.csvDropzone.addEventListener("drop", (e) => {
        e.preventDefault();
        el.csvDropzone.classList.remove("drag-over");
        if (e.dataTransfer.files.length > 0) {
            handleCsvFile(e.dataTransfer.files[0]);
        }
    });

    [el.playlistUrlInput, el.clientIdInput, el.clientSecretInput].forEach((input) => {
        input.addEventListener("input", validateForm);
    });

    el.pickDirectoryBtn.addEventListener("click", pickDirectory);
    el.validateDirBtn.addEventListener("click", () => validateDirectory(el.directoryInput.value));
    el.directoryInput.addEventListener("keydown", (e) => {
        if (e.key === "Enter") validateDirectory(el.directoryInput.value);
    });
    el.directoryInput.addEventListener("input", () => {
        state.directoryValid = false;
        validateForm();
    });

    el.methodSelect.addEventListener("change", updateMethodDescription);
    el.compareBtn.addEventListener("click", startComparison);

    el.primaryLocalBtn.addEventListener("click", () => {
        openLocalAudioFile(el.primaryLocalBtn.dataset.localPath, el.primaryLocalBtn);
    });
    el.secondaryLocalBtn.addEventListener("click", () => {
        openLocalAudioFile(el.secondaryLocalBtn.dataset.localPath, el.secondaryLocalBtn);
    });

    el.acceptMatchBtn.addEventListener("click", () => handleReviewDecision(true));
    el.rejectMatchBtn.addEventListener("click", () => handleReviewDecision(false));
    el.skipReviewBtn.addEventListener("click", skipRemainingReview);

    document.addEventListener("keydown", (e) => {
        if (el.reviewView.classList.contains("hidden")) return;
        const key = e.key.toLowerCase();
        if (key === "s" || key === "y") handleReviewDecision(true);
        else if (key === "n") handleReviewDecision(false);
    });

    el.searchUnmatchedInput.addEventListener("input", () => {
        const q = el.searchUnmatchedInput.value.trim().toLowerCase();
        const filtered = q
            ? state.finalUnmatchedItems.filter((item) => item.title.toLowerCase().includes(q))
            : state.finalUnmatchedItems;
        renderUnmatchedList(filtered);
    });

    el.downloadTxtBtn.addEventListener("click", downloadTxt);
    el.newComparisonBtn.addEventListener("click", () => {
        showAlert(null);
        setView("setup");
    });

    el.shutdownBtn.addEventListener("click", async () => {
        try {
            await fetch("/api/shutdown", { method: "POST" });
        } catch (_) {
            // Expected as server closes
        }
        document.body.innerHTML = `
            <main class="container">
                <section class="card center-card">
                    <h2>Servidor encerrado</h2>
                    <p class="muted">Você já pode fechar esta aba do navegador.</p>
                </section>
            </main>
        `;
    });

    loadBootstrap();
})();
