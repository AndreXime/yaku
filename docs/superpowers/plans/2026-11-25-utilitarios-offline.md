# Utilitários offline Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Quatro mini-apps offline no hub: Limpeza de texto, Timer, Datas e Checklist rápida (só checklist persiste).

**Architecture:** Pacotes `limpeza`, `timer`, `datas`, `checklist` no padrão Contas. Math/texto puros + Screens Washi. Checklist usa SQLDelight (`checklistItem`) + Repository. Registro em `YakuScreen`, `HubCard`, `App.kt`.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform Material3, SQLDelight 2.1, `kotlin.test`, package `com.yaku.app`

## Global Constraints

- Package raiz: `com.yaku.app`
- Copy e labels em pt-BR
- UI Washi (sem QuietCard legado): `WashiSheetHeader`, chips, botões Washi
- Só Checklist toca `YakuDatabase`
- Datas epoch em UTC com rótulo explícito
- Timer v1: alerta visual ao zerar (sem notificação SO)
- Commits Conventional Commits em pt-BR
- Zero `any` / `@ts-ignore` equivalente Kotlin
- Spec: `docs/superpowers/specs/2026-11-25-utilitarios-offline-design.md`

## File Map

| File | Responsibility |
|---|---|
| `.../limpeza/LimpezaText.kt` | Transformações de texto |
| `.../limpeza/LimpezaScreen.kt` | UI limpeza |
| `.../timer/TimerFormat.kt` | Formatação de duração |
| `.../timer/TimerScreen.kt` | Cronômetro + countdown |
| `.../datas/DatasMath.kt` | Datas ISO + epoch UTC |
| `.../datas/DatasScreen.kt` | UI datas |
| `.../checklist/ChecklistModels.kt` | Modelo |
| `.../checklist/ChecklistRepository.kt` | CRUD SQLDelight |
| `.../checklist/ChecklistScreen.kt` | UI lista |
| `.../data/Yaku.sq` | Tabela + queries checklist |
| `.../sqldelight/migrations/2.sqm` | Migration checklistItem |
| `.../desktopMain/.../DriverFactory.desktop.kt` | CREATE idempotente |
| `.../navigation/YakuScreen.kt` | 4 destinos |
| `.../hub/HubCard.kt` | 4 cards |
| `.../App.kt` | Branches de navegação |
| Testes espelhados em `commonTest` | |

---

### Task 1: LimpezaText + testes + screen + nav parcial

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/limpeza/LimpezaText.kt`
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/limpeza/LimpezaScreen.kt`
- Create: `composeApp/src/commonTest/kotlin/com/yaku/app/limpeza/LimpezaTextTest.kt`
- Modify: `YakuScreen.kt`, `HubCard.kt`, `App.kt`, `YakuScreenTest.kt`

**Interfaces:**
- Produces:
  - `fun trimEdges(text: String): String`
  - `fun collapseSpaces(text: String): String`
  - `fun removeBlankLines(text: String): String`
  - `fun toUpper(text: String): String`
  - `fun toLower(text: String): String`
  - `fun toTitleCase(text: String): String`
  - `fun stripAccents(text: String): String`
  - `fun stripPunctuation(text: String): String`

- [x] **Step 1: Escrever LimpezaTextTest (falha)**
- [x] **Step 2: Implementar LimpezaText.kt**
- [x] **Step 3: Rodar** `./gradlew :composeApp:desktopTest --tests "com.yaku.app.limpeza.LimpezaTextTest" --console=plain`
- [x] **Step 4: LimpezaScreen + registrar YakuScreen.Limpeza + hub + App + teste de título**
- [ ] **Step 5: Commit** `feat(limpeza): adicionar mini-app limpeza de texto`

---

### Task 2: Timer (format + screen + nav)

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/timer/TimerFormat.kt`
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/timer/TimerScreen.kt`
- Create: `composeApp/src/commonTest/kotlin/com/yaku/app/timer/TimerFormatTest.kt`
- Modify: navegação/hub/App/teste

**Interfaces:**
- Produces: `fun formatDuration(totalSeconds: Long): String` → `HH:MM:SS` ou `MM:SS` se `< 3600`

- [x] **Step 1: TimerFormatTest + TimerFormat**
- [x] **Step 2: TimerScreen** (chips Cronômetro/Countdown, laps, banner esgotado)
- [x] **Step 3: Registrar `YakuScreen.Timer`**
- [ ] **Step 4: Commit** `feat(timer): adicionar cronômetro e countdown`

---

### Task 3: DatasMath + screen + nav

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/datas/DatasMath.kt`
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/datas/DatasScreen.kt`
- Create: `composeApp/src/commonTest/kotlin/com/yaku/app/datas/DatasMathTest.kt`
- Modify: navegação/hub/App/teste

**Interfaces:**
- Produces:
  - `data class IsoDate(val year: Int, val month: Int, val day: Int)`
  - `fun parseIsoDate(text: String): IsoDate?`
  - `fun formatIsoDate(date: IsoDate): String`
  - `fun daysBetween(a: IsoDate, b: IsoDate): Long` (b - a)
  - `fun addDays(date: IsoDate, days: Long): IsoDate`
  - `fun epochSecondsToUtcDateTime(epochSeconds: Long): String` // `YYYY-MM-DD HH:mm:ss`
  - `fun utcDateTimeToEpochSeconds(text: String): Long?`

Usar algoritmo civil days (Hinnant) em Kotlin puro, sem dependência nova.

- [x] **Step 1: DatasMathTest + DatasMath**
- [x] **Step 2: DatasScreen** (Diferença / Somar / Epoch)
- [x] **Step 3: Registrar `YakuScreen.Datas`**
- [ ] **Step 4: Commit** `feat(datas): adicionar utilitário de datas e epoch`

---

### Task 4: Checklist SQLDelight + repo + screen + nav

**Files:**
- Modify: `composeApp/src/commonMain/sqldelight/com/yaku/app/data/Yaku.sq`
- Create: `composeApp/src/commonMain/sqldelight/migrations/2.sqm`
- Modify: `DriverFactory.desktop.kt`
- Create: models/repo/screen + `ChecklistRepositoryTest`
- Modify: navegação/hub/App (`database` no screen)

**Schema/queries:**
```sql
CREATE TABLE checklistItem (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  body TEXT NOT NULL,
  done INTEGER NOT NULL DEFAULT 0
);

selectAllChecklist:
SELECT * FROM checklistItem ORDER BY id ASC;

insertChecklist:
INSERT INTO checklistItem(body, done) VALUES (?, 0);

setChecklistDone:
UPDATE checklistItem SET done = ? WHERE id = ?;

deleteChecklist:
DELETE FROM checklistItem WHERE id = ?;

deleteDoneChecklist:
DELETE FROM checklistItem WHERE done = 1;
```

- [x] **Step 1: Schema + migration + desktop idempotente**
- [x] **Step 2: ChecklistRepositoryTest + implementação**
- [x] **Step 3: ChecklistScreen**
- [x] **Step 4: Registrar `YakuScreen.Checklist`**
- [ ] **Step 5: Commit** `feat(checklist): adicionar checklist rápida persistente`

---

### Task 5: Verificação final

- [x] **Step 1:** `./gradlew :composeApp:desktopTest --console=plain`
- [x] **Step 2:** Confirmar 4 cards no hub e títulos em `YakuScreenTest`
- [ ] **Step 3:** Commit de ajustes se necessário `fix`/`test`/`chore`
