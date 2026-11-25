# Everyday — Mini-app Imagens

Data: 2026-11-25  
Status: aprovado em brainstorming

## Objetivo

Mini-app **Imagens** para redimensionar, ajustar qualidade e converter formato (PNG / JPG / WebP), com seleção de uma ou várias imagens e salvamento via diálogo nativo.

## Escopo

**Inclui**

- `EverydayScreen.Imagens` + tile no hub
- Tela única Quiet Paper (controles em sequência, sem abas internas)
- Escolher 1 ou N imagens
- Qualidade 0–100% (default 100% = Original)
- Largura máxima: Original / 1280 / 1920 / 2560 px (default Original)
- Formato de saída: Original / PNG / JPG / WebP (default Original)
- 1 arquivo → diálogo “Salvar como…”
- N arquivos → escolher pasta de destino (um arquivo por origem)
- expect/actual de pick / process / save (Android + Desktop)
- Testes da lógica pura de opções e nomes de saída

**Fora de escopo**

- Crop, filtros, metadados EXIF avançados, lote com opções por arquivo
- iOS
- Upload / rede
- Preview lado a lado antes/depois (pode vir depois)
- HEIC como formato de saída (entrada: o que o decoder da plataforma abrir)

## Decisões

| Tema | Escolha |
|---|---|
| Empacotamento | Um mini-app, tela única (não hub interno) |
| Abordagem técnica | expect/actual nativo (opção 1) |
| Defaults | Tudo Original (qualidade 100%, largura Original, formato Original) |
| Multi | Picker multi-select; 1 arquivo também válido |
| Salvar | 1 → Save As; N → pasta de destino |
| Qualidade | Aplicada em JPG e WebP; PNG ignora (sempre lossless) |
| Largura | Só reduz se a imagem for mais larga que o limite; nunca aumenta |
| Nome no lote | `{stem}_everyday.{ext}` na pasta escolhida |
| Conflito de nome | Sufixo numérico `_2`, `_3`, … se já existir |

## Arquitetura

Pacote `com.everyday.app.imagens`:

```
imagens/
  ImageOptions.kt     # enums/tipos + defaults + nome de saída (puro)
  ImageToolkit.kt     # expect API de plataforma
  ImagensScreen.kt    # UI Quiet Paper
```

Actuals:

- `androidMain/.../imagens/ImageToolkit.android.kt`
- `desktopMain/.../imagens/ImageToolkit.desktop.kt`

Registro (padrão dos outros mini-apps):

- `navigation/EverydayScreen.kt` → `data object Imagens`
- `hub/HubCard.kt` → card no `hubCards`
- `theme/Color.kt` → `TileImagens`
- `App.kt` → branch no `when` (sem database)
- `EverydayScreenTest` / `ColorTest` atualizados
- `commonTest/.../imagens/ImageOptionsTest.kt`

### Contrato expect

```kotlin
enum class OutputFormat { Original, Png, Jpeg, Webp }
enum class MaxWidth { Original, W1280, W1920, W2560 }

data class PickedImage(
    val id: String,
    val displayName: String,
    val byteSize: Long,
    // handle opaco por plataforma (URI/path) fica no actual via id
)

data class ProcessRequest(
    val qualityPercent: Int, // 0..100
    val maxWidth: MaxWidth,
    val format: OutputFormat,
)

sealed class ProcessOutcome {
    data class Saved(val pathLabel: String) : ProcessOutcome()
    data class Failed(val displayName: String, val message: String) : ProcessOutcome()
    data object Cancelled : ProcessOutcome()
}

expect object ImageToolkit {
    suspend fun pickImages(): List<PickedImage>
    suspend fun processAndSave(
        images: List<PickedImage>,
        request: ProcessRequest,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<ProcessOutcome>
}
```

Comportamento de `processAndSave`:

1. Se `images.size == 1` → diálogo Save As (nome sugerido com extensão alvo)
2. Se `images.size > 1` → diálogo de pasta; grava cada arquivo com regra de nome
3. Cancelar diálogo → `Cancelled` (não trata como erro fatal da UI)
4. Falha por arquivo → `Failed` daquele item; segue os demais no lote

### Pipeline por arquivo (actual)

1. Decode bytes → bitmap
2. Se `maxWidth != Original` e `width > limite` → scale proporcional (altura automática)
3. Encode:
   - Formato Original → mantém tipo de origem quando possível; se origem desconhecida, PNG
   - PNG → lossless (qualidade ignorada)
   - JPG → quality 0–100
   - WebP → quality 0–100 (Android: `WEBP_LOSSY` / Desktop: Skia ou encoder disponível)
4. Escreve no destino escolhido

## UI

`VerticalScrollContainer` + `QuietCard`, chips no estilo Contas/Cores:

1. Escolher imagens + lista (nome, tamanho) + limpar
2. Slider Qualidade (rótulo “Original” quando 100%)
3. Chips largura máxima
4. Chips formato
5. Texto resumo + botão Processar (desabilitado sem imagens / enquanto processa)
6. Resultado: caminhos salvos / erros

Ícone do hub: `Icons.Filled.Image` (ou `Photo`). Tile: tom Quiet Paper distinto dos existentes.

## Erros e edge cases

- Arquivo ilegível / formato não decodificável → `Failed` com mensagem curta
- Sem permissão / cancelamento → `Cancelled` ou mensagem amigável
- Qualidade fora de 0–100 → coerce na camada pura
- Imagem já menor que o limite → não reescala
- JPG sem alpha: fundo branco se a origem tiver transparência

## Testes

- Defaults: qualidade 100, largura Original, formato Original
- `suggestedFileName(stem, format, sourceExt)` → extensão correta
- `uniqueName(existing)` → sufixos
- `targetWidth(sourceWidth, maxWidth)` → só reduz
- Registro: título `Imagens` e tile presente

## Fora / depois

- Preview visual
- Arrastar e soltar no Desktop
- Mais formatos de saída (AVIF, etc.)
