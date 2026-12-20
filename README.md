# spotify_comparador

Ferramenta desktop em **Kotlin (JVM)** para comparar músicas de playlists do **Spotify** (via API oficial do Spotify ou arquivos `.csv` exportados) com a sua biblioteca local de arquivos `.flac` e outros formatos de áudio, oferecendo interface Web local (**Ktor**) e revisão interativa de correspondências.

---

## ✨ Funcionalidades

- **Comparação inteligente com biblioteca local:** analisa metadados de áudio (`jaudiotagger`) e similaridade textual (`commons-text`) para identificar faixas presentes, faltantes ou com pequenas divergências de título/artista.
- **Múltiplas fontes de playlist:** suporte a playlists via API do Spotify (OAuth Client Credentials) ou importação direta de `.csv`.
- **Interface Web local integrada (Ktor):** abre automaticamente no navegador padrão com tema integrado à cor de destaque do sistema, validação de diretórios, upload de CSV e revisão de candidatos (com fallback Swing).
- **Credenciais locais seguras:** armazena `SPOTIFY_CLIENT_ID` e `SPOTIFY_CLIENT_SECRET` localmente via `java.util.prefs.Preferences`, sem expor segredos em logs ou arquivos versionados.
- **Arquitetura SOLID & DRY:** separação clara entre domínio (`song`, `spotify`), dados (`data`) e interface (`ui`, `ui/web`), com testes automatizados em JUnit.

---

## 📦 Download e Instalação (Windows)

Acesse a página de [**Releases**](https://github.com/Dhionata/spotify_comparador/releases/latest) e escolha o formato preferido:

| Formato | Arquivo | Requisitos |
| :--- | :--- | :--- |
| **Instalador Windows (Recomendado)** | `spotify_comparador-*-windows-x64-installer.msi` | Nenhum (inclui mini-JRE 25 LTS embutida, instala por usuário sem UAC e cria atalhos) |
| **Portátil Windows** | `spotify_comparador-*-windows-x64-portable.zip` | Nenhum (extraia e execute `SpotifyComparador.exe`) |
| **Multiplataforma (Leve)** | `spotify_comparador-*.jar` | Java 21+ (`java -jar spotify_comparador-*.jar`) |

> Os hashes **BLAKE3** são publicados na tabela de integridade das notas de cada Release, os hashes **SHA-256** ficam disponíveis nativamente na seção **Assets** do GitHub e a proveniência **SLSA / Sigstore** pode ser verificada via:
> ```bash
> gh attestation verify spotify_comparador-*-windows-x64-installer.msi --owner Dhionata
> ```
>
> Free code signing provided by [SignPath.io](https://signpath.io/), certificate by [SignPath Foundation](https://signpath.org/). Consulte nossa [Política de Assinatura de Código](CODE_SIGNING_POLICY.md).

---

## 🛠️ Desenvolvimento e Build Local

### Pré-requisitos
- **JDK 21** (usado para compilação via Gradle toolchain).

### Comandos
```bash
# Executar a aplicação
./gradlew run                              # Linux/macOS
.\gradlew.bat run                          # Windows

# Executar testes automatizados (exclui testes manuais interativos por padrão)
./gradlew test                             # Linux/macOS
.\gradlew.bat test                         # Windows

# Incluir testes manuais interativos (opcional)
./gradlew test -PincludeManualTests

# Gerar o JAR executável reproduzível (em build/libs/)
./gradlew jar
```

---

## 🔒 Segurança

Consulte [SECURITY.md](SECURITY.md) para boas práticas com credenciais do Spotify, verificação de integridade dos artefatos e reporte de vulnerabilidades.

---

## 📄 Licença

Distribuído sob a licença **GNU General Public License v3.0 (GPL-3.0)**. Consulte [LICENSE](LICENSE) para detalhes.
Você pode usar, baixar e modificar livremente, mantendo os créditos originais, o registro de alterações e a mesma licença aberta em redistribuições.
