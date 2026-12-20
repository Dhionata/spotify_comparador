# Política de Segurança

## Versões Suportadas

As correções de segurança e atualizações de dependências são aplicadas continuamente na **release mais recente** da branch principal (`main`).

| Versão | Suportada |
| :--- | :---: |
| Última release (`latest`) | :white_check_mark: |
| Versões anteriores | :x: |

## Boas Práticas com Credenciais

- Nunca faça commit de `SPOTIFY_CLIENT_ID`, `SPOTIFY_CLIENT_SECRET`, tokens OAuth ou arquivos `.env` no repositório.
- As credenciais informadas na aplicação são armazenadas apenas localmente via `java.util.prefs.Preferences` do usuário atual e não são gravadas em logs.

## Verificação de Artefatos Oficiais

Todos os artefatos oficiais (`.msi`, `.zip` portátil e `.jar`) são gerados via **GitHub Actions** com:

1. **Hash BLAKE3:** publicado na tabela de integridade das notas de cada Release.
2. **Hash SHA-256:** exibido nativamente pelo GitHub na lista de *Assets* da Release.
3. **GitHub Artifact Attestations (SLSA / Sigstore):** habilitado automaticamente quando o repositório está público (`gh attestation verify <arquivo> --owner Dhionata`).

## Como Reportar uma Vulnerabilidade

Por favor, **não** inclua credenciais, tokens ou detalhes de exploração em issues públicas.

- Utilize **Security → Advisories → Report a vulnerability** no GitHub sempre que disponível.
- Caso o reporte privado não esteja disponível, abra uma issue com o título `Security report` contendo apenas uma descrição breve solicitando contato privado.
