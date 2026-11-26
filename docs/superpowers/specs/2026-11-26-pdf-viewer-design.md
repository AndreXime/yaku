# Yaku — Mini-app PDF

Data: 2026-11-26  
Status: aprovado em brainstorming (começar imediatamente)

## Objetivo

Mini-app **PDF** para abrir e visualizar PDFs no Android e no Desktop, com senha quando necessário. No Android, o Yaku aparece em **Abrir com** para `application/pdf`.

## Escopo

**Inclui**

- `YakuScreen.Pdf` + card no hub
- Abrir via picker (Android + Desktop)
- Abrir via intent `VIEW` / `application/pdf` (Android)
- Página anterior / próxima
- Zoom em degraus: 75%, 100%, 125%, 150% (default 100%)
- PDF com senha: campo + desbloquear
- expect/actual de pick / open / render
- Testes da lógica pura (zoom e índice de página)

**Fora de escopo**

- Scroll contínuo, pinch-zoom, busca de texto, anotações
- Histórico / recentes / persistência do arquivo
- iOS
- Compartilhar / editar / salvar PDF

## Decisões

| Tema | Escolha |
|---|---|
| Plataformas | Android + Desktop |
| Viewer | Página única renderizada como imagem |
| Zoom | Degraus fixos, re-render da página |
| Senha | Sim no v1 |
| Abrir com | Intent-filter no `MainActivity`, `launchMode=singleTop` |
| Persistência | Só sessão atual |
| Android render | PdfBox-Android (senha + páginas; unifica o caminho criptografado) |
| Desktop render | Apache PDFBox |

## Arquitetura

Pacote `com.yaku.app.pdf`:

```
pdf/
  PdfModels.kt      # PdfSource, PdfOpenResult, zoom/página puros
  PdfToolkit.kt     # expect API
  PdfInbound.kt     # expect: consumir PDF aberto pelo sistema
  PdfScreen.kt      # UI washi
```

Actuals: `androidMain` / `desktopMain`.

Registro: `YakuScreen`, `HubCard`, `App.kt`, testes.

### Contrato

```kotlin
data class PdfSource(val id: String, val displayName: String)

interface PdfSession {
    val pageCount: Int
    val displayName: String
    suspend fun renderPage(pageIndex: Int, scale: Float): ImageBitmap
    fun close()
}

sealed class PdfOpenResult {
    data class Ready(val session: PdfSession) : PdfOpenResult()
    data class NeedsPassword(val source: PdfSource) : PdfOpenResult()
    data class Failed(val message: String) : PdfOpenResult()
}

expect object PdfToolkit {
    suspend fun pickPdf(): PdfSource?
    suspend fun open(source: PdfSource, password: String? = null): PdfOpenResult
}

expect fun consumeInboundPdf(): PdfSource?
```

### Fluxo Abrir com (Android)

1. Intent `VIEW` + URI PDF chega no `MainActivity` (`onCreate` / `onNewIntent`).
2. URI fica em pending inbound.
3. `App` inicia (ou navega) em `YakuScreen.Pdf`.
4. `PdfScreen` consome o inbound e chama `PdfToolkit.open`.

## UI

Estados: vazio → (senha) → leitura | erro.  
Leitura: bitmap da página, “página X de Y”, anterior/próxima, zoom −/+.  
Voltar ao hub fecha a sessão.

## Erros

Cancelou picker → permanece vazio.  
Arquivo inválido / senha errada / render falhou → mensagem + abrir outro.
