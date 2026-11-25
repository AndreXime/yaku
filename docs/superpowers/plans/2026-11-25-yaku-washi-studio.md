# Yaku Washi Studio Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Substituir Quiet Paper pelo sistema Washi studio (índice 役, folhas tipográficas) em tema, chrome, hub e todas as mini apps, sem mudar regras de negócio.

**Architecture:** Trocar tokens/tema primeiro. Introduzir componentes `Washi*` e aposentar `QuietCard`/tiles. Redesign do hub em índice. Depois aplicar o padrão “folha” tela a tela. Fontes OFL em `composeResources/font` com fallback de plataforma para glifos CJK (役).

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform Material3, composeResources, testes `desktopTest` (`kotlin.test`).

## Global Constraints

- Tokens: bg `#F3EFE6`, ink `#1C1915`, lacquer `#B8422A`, sumi `#6E675C`, surface `#FAF7F0`
- Quiet Paper é anti-referência: sem teal `#0B5C55`, sem cards outline iguais, sem tiles coloridos por app
- Hub: 役 + Yaku, índice (não grade de QuietCard), ícones monocromáticos sumi
- Mini apps: folhas tipográficas, um CTA lacquer, listas com filete
- Sem mudança de SQL, rede, packaging, dark mode ou ícone de launcher
- Commits Conventional Commits em PT-BR
- Rodar testes: `./gradlew :composeApp:desktopTest --tests "…" --console=plain`

## File map

| Arquivo | Papel |
|---------|--------|
| `theme/Color.kt` | Tokens Washi (remove tiles Quiet Paper) |
| `theme/Type.kt` + `theme/YakuFonts.kt` | Display/body + tabular |
| `theme/YakuTheme.kt` | ColorScheme/Shapes Washi |
| `commonTest/.../ColorTest.kt` | Asserts dos tokens |
| `ui/QuietCard.kt` → `ui/WashiPanel.kt` | Surface rara sem borda |
| `ui/WashiComponents.kt` | Botão lacquer, campo underline, linha de índice/lista |
| `ui/Motion.kt` | Tempos (manter/ajustar) |
| `hub/HubCard.kt` + `HomeScreen.kt` | Modelo + UI índice |
| `App.kt` + `YakuWindowTitleBar.kt` | Chrome |
| `expenses|catalog|passwords|converter|contas|cores|imagens|profile/*Screen.kt` | Folhas |

---

### Task 1: Tokens de cor Washi

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/theme/Color.kt`
- Modify: `composeApp/src/commonTest/kotlin/com/yaku/app/theme/ColorTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/hub/HubCard.kt` (remover `tileColor` do modelo)

**Interfaces:**
- Produces: `YakuBackground`, `YakuInk` (alias ou rename de onBackground), `YakuLacquer`, `YakuSumi`, `YakuSurface`, `YakuHairline`, `YakuOnLacquer`. Remove `Tile*` publics.
- Consumes: nenhum

- [ ] **Step 1: Atualizar teste para tokens Washi (falha no estado atual)**

Em `ColorTest.kt`, substituir o teste por:

```kotlin
package com.yaku.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun washiTokensMatchSpec() {
        assertEquals(Color(0xFFF3EFE6), YakuBackground)
        assertEquals(Color(0xFF1C1915), YakuInk)
        assertEquals(Color(0xFFB8422A), YakuLacquer)
        assertEquals(Color(0xFF6E675C), YakuSumi)
        assertEquals(Color(0xFFFAF7F0), YakuSurface)
        assertEquals(Color(0xFF1C1915).copy(alpha = 0.12f), YakuHairline)
        assertEquals(Color(0xFFFAF7F0), YakuOnLacquer)
    }
}
```

- [ ] **Step 2: Rodar teste (espera FAIL)**

Run: `./gradlew :composeApp:desktopTest --tests "com.yaku.app.theme.ColorTest" --console=plain`  
Expected: FAIL (símbolos/valores Quiet Paper)

- [ ] **Step 3: Reescrever `Color.kt`**

```kotlin
package com.yaku.app.theme

import androidx.compose.ui.graphics.Color

val YakuBackground = Color(0xFFF3EFE6)
val YakuInk = Color(0xFF1C1915)
val YakuLacquer = Color(0xFFB8422A)
val YakuSumi = Color(0xFF6E675C)
val YakuSurface = Color(0xFFFAF7F0)
val YakuHairline = YakuInk.copy(alpha = 0.12f)
val YakuOnLacquer = Color(0xFFFAF7F0)

// Aliases Material3 mapping
val YakuPrimary = YakuLacquer
val YakuOnPrimary = YakuOnLacquer
val YakuSecondary = YakuSumi
val YakuOnBackground = YakuInk
val YakuOutline = YakuHairline
val YakuMuted = YakuSumi
val YakuError = YakuLacquer
val YakuSurfaceVariant = YakuSurface
```

Remover todos os `Tile*`.

- [ ] **Step 4: Remover `tileColor` de `HubCard`**

Em `HubCard.kt`, deixar só `title`, `description`, `icon`, `destination`. Remover imports de `Tile*`.

- [ ] **Step 5: Rodar teste (PASS) e commit**

Run: `./gradlew :composeApp:desktopTest --tests "com.yaku.app.theme.ColorTest" --console=plain`  
Expected: PASS

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/theme/Color.kt \
  composeApp/src/commonTest/kotlin/com/yaku/app/theme/ColorTest.kt \
  composeApp/src/commonMain/kotlin/com/yaku/app/hub/HubCard.kt
git commit -m "$(cat <<'EOF'
refactor(theme): troca tokens Quiet Paper por Washi studio

EOF
)"
```

---

### Task 2: Tipografia e tema

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/theme/YakuFonts.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/theme/Type.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/theme/YakuTheme.kt`
- Optional fonts: `composeApp/src/commonMain/composeResources/font/*.ttf` (Literata + Source Sans 3 OFL). Se o download falhar no ambiente, usar `FontFamily.Default` com pesos/letterSpacing fortes e documentar no commit.

**Interfaces:**
- Produces: `YakuFontFamily` (display + body), `YakuTypography` atualizado, `YakuTheme` mapeando scheme Washi
- Consumes: tokens Task 1

- [ ] **Step 1: Criar `YakuFonts.kt`**

```kotlin
package com.yaku.app.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Sem arquivos de fonte: Default com hierarquia.
// Se composeResources/font estiver presente, trocar por Font(Res.font…).
val YakuDisplayFontFamily: FontFamily = FontFamily.Serif
val YakuBodyFontFamily: FontFamily = FontFamily.SansSerif
```

- [ ] **Step 2: Reescrever `Type.kt`**

```kotlin
package com.yaku.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.sp

val YakuTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 56.sp,
        lineHeight = 60.sp,
        letterSpacing = (-1).sp,
        color = YakuInk,
    ),
    headlineMedium = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        color = YakuInk,
    ),
    titleLarge = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = YakuInk,
    ),
    titleMedium = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = YakuInk,
    ),
    bodyLarge = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        color = YakuInk,
    ),
    bodyMedium = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = YakuSumi,
    ),
    labelLarge = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        color = YakuSumi,
    ),
)
```

Remover import não usado de `BaselineShift` se não usar.

- [ ] **Step 3: Atualizar `YakuTheme.kt`**

```kotlin
private val WashiColorScheme = lightColorScheme(
    primary = YakuLacquer,
    onPrimary = YakuOnLacquer,
    secondary = YakuSumi,
    onSecondary = YakuInk,
    background = YakuBackground,
    onBackground = YakuInk,
    surface = YakuSurface,
    onSurface = YakuInk,
    surfaceVariant = YakuSurface,
    onSurfaceVariant = YakuSumi,
    outline = YakuHairline,
    error = YakuLacquer,
    onError = YakuOnLacquer,
)

private val WashiShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
)
```

Renomear referências QuietPaper* → Washi*.

- [ ] **Step 4: Compilar**

Run: `./gradlew :composeApp:compileKotlinDesktop --console=plain`  
Expected: SUCCESS (avisos de HubCard sem tileColor já tratados na Task 1)

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/theme/
git commit -m "$(cat <<'EOF'
refactor(theme): tipografia e ColorScheme Washi studio

EOF
)"
```

---

### Task 3: Componentes Washi

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/ui/WashiPanel.kt`
- Create: `composeApp/src/commonMain/kotlin/com/yaku/app/ui/WashiComponents.kt`
- Modify or delete usages: `ui/QuietCard.kt` (manter arquivo como deprecated wrapper → `WashiPanel` por uma tarefa, depois remover)

**Interfaces:**
- Produces:
  - `WashiPanel(modifier, content)`
  - `WashiPrimaryButton(text, onClick, modifier)`
  - `WashiTextButton(text, onClick, modifier)`
  - `WashiIndexRow(title, subtitle, icon, onClick, modifier)`
  - `WashiListRow(title, subtitle?, trailing?, onClick?, modifier)`
  - `WashiSheetHeader(title, subtitle?, modifier)`
  - `WashiHairline(modifier)`
- Consumes: tokens + typography

- [ ] **Step 1: Implementar `WashiPanel.kt`**

```kotlin
@Composable
fun WashiPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), content = content)
    }
}
```

Sem `BorderStroke`.

- [ ] **Step 2: Implementar `WashiComponents.kt`**

Incluir:
- `WashiPrimaryButton`: fundo `YakuLacquer`, texto `YakuOnLacquer`, min height 48.dp, press scale 0.98
- `WashiTextButton`: texto lacquer ou sumi, sem fundo
- `WashiIndexRow`: Row 56.dp min, ícone sumi 22.dp, título `titleMedium`, subtítulo `bodyMedium`, hairline inferior, clickable + press scale
- `WashiListRow`: similar, para listas de dados
- `WashiSheetHeader`: `headlineMedium` + opcional `bodyMedium` sumi
- `WashiHairline`: `Box(Modifier.fillMaxWidth().height(1.dp).background(YakuHairline))`

- [ ] **Step 3: Fazer `QuietCard` delegar a `WashiPanel` (compat temporária)**

```kotlin
@Composable
fun QuietCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Compat: telas ainda não migradas
    WashiPanel(modifier = modifier.then(
        if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ), content = content)
}
```

- [ ] **Step 4: Compilar**

Run: `./gradlew :composeApp:compileKotlinDesktop --console=plain`  
Expected: SUCCESS

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/ui/
git commit -m "$(cat <<'EOF'
feat(ui): adiciona painéis e controles Washi

EOF
)"
```

---

### Task 4: Chrome (App + title bar)

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/App.kt`
- Modify: `composeApp/src/desktopMain/kotlin/com/yaku/app/ui/YakuWindowTitleBar.kt`

**Interfaces:**
- Consumes: `YakuBackground`, tipografia, lacquer
- Produces: top bar leve (sem Surface Material pesada), title bar washi

- [ ] **Step 1: Redesign top bar fallback em `App.kt`**

Quando `titleBar == null`: Column com fundo transparente/washi, título `titleLarge`, IconButton voltar com tint ink, `WashiHairline` abaixo. Sem `TopAppBar` defaults coloridos.

- [ ] **Step 2: `YakuWindowTitleBar`**

Fundo `YakuBackground`, marca “Yaku” em display pequeno ou título da tela, botões sumi, hairline inferior. Remover visual Quiet Paper residual.

- [ ] **Step 3: Rodar Desktop**

Run: `./gradlew :composeApp:run --console=plain`  
Expected: janela abre com chrome washi (smoke manual)

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/App.kt \
  composeApp/src/desktopMain/kotlin/com/yaku/app/ui/YakuWindowTitleBar.kt
git commit -m "$(cat <<'EOF'
feat(ui): chrome Washi no App e title bar Desktop

EOF
)"
```

---

### Task 5: Hub índice 役

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/hub/HomeScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/hub/HubCard.kt` (já sem tileColor)

**Interfaces:**
- Consumes: `WashiIndexRow`, `displayLarge` / lacquer
- Produces: hub sem QuietCard

- [ ] **Step 1: Reescrever header**

```kotlin
@Composable
private fun HubHeader() {
    Column(Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
        Text("役", style = MaterialTheme.typography.displayLarge, color = YakuLacquer)
        Spacer(Modifier.height(8.dp))
        Text("Yaku", style = MaterialTheme.typography.headlineMedium, color = YakuInk)
    }
}
```

Sem “Seus mini apps”.

- [ ] **Step 2: Lista índice**

Mobile: `VerticalLazyContainer` de `WashiIndexRow`.  
Desktop (`maxWidth >= 840.dp`): duas colunas com `itemsIndexed` e `Modifier.padding(top = if (index % 2 == 1) 24.dp else 0.dp)` para desalinho (não grid de cards iguais).

Cada row: `card.icon` tint `YakuSumi`, `card.title`, `card.description`, `onOpen(card.destination)`.

Stagger: manter `YakuMotion` + `AnimatedVisibility` como hoje.

- [ ] **Step 3: Remover uso de `QuietCard` no hub**

- [ ] **Step 4: Smoke `./gradlew :composeApp:run`**

Expected: hub com 役 lacquer + índice tipográfico

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/hub/
git commit -m "$(cat <<'EOF'
feat(hub): redesenha home como índice Washi com 役

EOF
)"
```

---

### Task 6: Folha — Perfil (mais simples, valida o padrão)

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/profile/ProfileScreen.kt`

- [ ] **Step 1: Reescrever ProfileScreen**

Usar `VerticalScrollContainer` + `WashiSheetHeader(title = "Yaku", subtitle = "Versão 0.1.0")` + corpo `bodyLarge` “Hub de mini apps para o dia a dia.” + 役 pequeno em lacquer. Sem `QuietCard`.

- [ ] **Step 2: Compilar + smoke visual**

Run: `./gradlew :composeApp:compileKotlinDesktop --console=plain`

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/profile/ProfileScreen.kt
git commit -m "$(cat <<'EOF'
feat(profile): aplica layout folha Washi

EOF
)"
```

---

### Task 7: Folha — Gastos

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/expenses/ExpensesScreen.kt`

**Constraints:** manter `ExpenseRepository` / fluxos. Só UI.

- [ ] **Step 1: Trocar QuietCards por `WashiSheetHeader` + seções**

- Saldo: tipografia grande tabular (`bodyLarge`/`headline` + `FontFeatureSettings("tnum")` se disponível, senão monospace numérico)
- Formulário: labels sumi, campos em bloco washi/underline, `WashiPrimaryButton` para salvar
- Lista: `WashiListRow` + hairline, sem card por item

- [ ] **Step 2: Compilar**

Run: `./gradlew :composeApp:compileKotlinDesktop --console=plain`

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/yaku/app/expenses/ExpensesScreen.kt
git commit -m "$(cat <<'EOF'
feat(expenses): aplica folha Washi na tela de gastos

EOF
)"
```

---

### Task 8: Folha — Catálogo

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/catalog/CatalogScreen.kt`

- [ ] **Step 1:** Mesmo padrão Task 7: header, formulário, lista `WashiListRow`. Sem QuietCard. Lógica `CatalogRepository` intacta.

- [ ] **Step 2: Compilar**

- [ ] **Step 3: Commit** `feat(catalog): aplica folha Washi no catálogo`

---

### Task 9: Folha — Senhas

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/passwords/PasswordsScreen.kt`

- [ ] **Step 1:** Header + controles + resultado tipográfico + `WashiPrimaryButton` copiar. Sem QuietCard.

- [ ] **Step 2: Compilar + commit** `feat(passwords): aplica folha Washi no gerador`

---

### Task 10: Folha — Contas

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/contas/ContasScreen.kt`

- [ ] **Step 1:** Capítulos por modo (porcentagem/desconto/juros), números tabulares, CTA lacquer. Math (`ContasMath`) intacta.

- [ ] **Step 2: Compilar + commit** `feat(contas): aplica folha Washi na calculadora`

---

### Task 11: Folha — Conversor

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/converter/ConverterScreen.kt`

- [ ] **Step 1:** Hub interno de categorias como mini-índice (não cards outline). Telas de conversão como folhas. Manter Frankfurter/repos.

- [ ] **Step 2: Compilar + commit** `feat(converter): aplica índice/folha Washi no conversor`

---

### Task 12: Folha — Cores

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/cores/CoresScreen.kt` (+ subcomposables no mesmo pacote se necessário)

- [ ] **Step 1:** Capítulos (seletor, roda, cartelas, nomes). Painéis só onde o picker exige. Sem QuietCard em massa. Prefs intactas.

- [ ] **Step 2: Compilar + commit** `feat(cores): aplica folha Washi no mini-app de cores`

---

### Task 13: Folha — Imagens

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/yaku/app/imagens/ImagensScreen.kt`

- [ ] **Step 1:** Header, controles, preview Upload/Resultado como blocos washi (sem card-borda). Loading/CTA lacquer. Toolkit expect/actual intacto.

- [ ] **Step 2: Compilar + commit** `feat(imagens): aplica folha Washi na tela de imagens`

---

### Task 14: Remover QuietCard e limpar

**Files:**
- Delete: `composeApp/src/commonMain/kotlin/com/yaku/app/ui/QuietCard.kt` (após zero referências)
- Grep: `QuietCard|TileExpenses|YakuPrimary` legado se sobrar

- [ ] **Step 1:** `rg "QuietCard|TileExpenses|QuietPaper" composeApp/src` → zero hits (exceto histórico docs)

- [ ] **Step 2:** Remover `QuietCard.kt`

- [ ] **Step 3:** `./gradlew :composeApp:desktopTest :composeApp:compileKotlinDesktop --console=plain`  
Expected: SUCCESS

- [ ] **Step 4: Commit** `refactor(ui): remove QuietCard após migração Washi`

---

## Spec coverage check

| Spec | Task |
|------|------|
| Tokens Washi | 1–2 |
| Tipografia display/body | 2 |
| Hub 役 índice | 5 |
| Chrome | 4 |
| Componentes / sem QuietCard | 3, 14 |
| Mini apps folhas | 6–13 |
| Motion press/stagger | 3, 5 |
| Fora de escopo negócio | respeitado em todas |

## Execution Handoff

Plan complete and saved to `docs/superpowers/plans/2026-11-25-yaku-washi-studio.md`. Two execution options:

**1. Subagent-Driven (recommended)** — subagente novo por task, review entre tasks  
**2. Inline Execution** — executar nesta sessão com checkpoints  

Which approach?
