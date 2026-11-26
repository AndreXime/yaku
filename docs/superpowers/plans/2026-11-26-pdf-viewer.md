# PDF Viewer Implementation Plan

> **For agentic workers:** Implement task-by-task. Steps use checkbox syntax.

**Goal:** Mini-app PDF com picker, Abrir com (Android), páginas, zoom e senha.

**Architecture:** expect/actual `PdfToolkit` + `PdfInbound`; UI washi em `PdfScreen`; Android PdfBox-Android; Desktop Apache PDFBox.

**Tech Stack:** KMP Compose, PdfBox-Android 2.0.27.0, Apache PDFBox 3.x, Activity Result API.

## Global Constraints

- Copy e UI em português (BR)
- Sem em dash / ponto e vírgula em textos de produto
- Zero `any` em Kotlin
- Listas curtas do hub não entram neste plano

---

### Task 1: Modelos + testes puros

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/pdf/PdfModels.kt`
- Create: `composeApp/src/commonTest/kotlin/com/yaku/app/pdf/PdfModelsTest.kt`

- [ ] Zoom steps + coerce page
- [ ] Testes passam

### Task 2: Expect API + stubs de plataforma

**Files:**
- Create: `PdfToolkit.kt`, `PdfInbound.kt` (common)
- Create: actuals android/desktop (mínimo que compile)
- Modify: `libs.versions.toml`, `build.gradle.kts`

### Task 3: Android toolkit + Abrir com

**Files:**
- `PdfToolkit.android.kt`, `PdfInbound.android.kt`
- `MainActivity.kt`, `AndroidManifest.xml`

### Task 4: Desktop toolkit

**Files:**
- `PdfToolkit.desktop.kt`, `PdfInbound.desktop.kt`

### Task 5: UI + hub

**Files:**
- `PdfScreen.kt`, `YakuScreen.kt`, `HubCard.kt`, `App.kt`, `YakuScreenTest.kt`

- [ ] AssembleRelease / install smoke
