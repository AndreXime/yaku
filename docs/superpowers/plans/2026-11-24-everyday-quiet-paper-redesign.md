# Everyday Quiet Paper Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Aplicar o redesign Quiet Paper (cores, layout, tipografia e motion) em shell, hub e mini apps sem mudar regras de negócio.

**Architecture:** Atualizar tokens em `theme/`, extrair componentes reutilizáveis (`QuietCard`, motion helpers), redesenhar `App`/`HomeScreen` e polir cada mini app para o mesmo idioma visual. Sem gradientes.

**Tech Stack:** Compose Multiplatform Material 3, `AnimatedContent` / `animate*AsState`, ícones Material, tema Quiet Paper

## Global Constraints

- Sem gradientes, glow, glassmorphism ou purple themes
- Tokens Quiet Paper exatos do spec `2026-11-24-everyday-quiet-paper-redesign.md`
- Funcionalidade e SQL/API intactos
- Motion: AnimatedContent ~220ms, hub staggered, press scale 0.98
- Commits Conventional Commits em pt-BR
- Zero `any`

## File Map

| Path | Role |
|---|---|
| `theme/Color.kt` | tokens Quiet Paper + tiles |
| `theme/Type.kt` | tipografia elevada |
| `theme/EverydayTheme.kt` | ColorScheme + Typography + shapes |
| `ui/QuietCard.kt` | card bordered padrão |
| `ui/Motion.kt` | durations / easing helpers |
| `App.kt` | top bar flat + AnimatedContent |
| `hub/HomeScreen.kt` + `HubCard.kt` | hub Quiet Paper |
| mini app screens | polish visual |
| `ColorTest.kt` | asserts dos novos tokens |

---

### Task 1: Tokens Quiet Paper + tipografia

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/theme/Color.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/theme/Type.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/theme/EverydayTheme.kt`
- Modify: `composeApp/src/commonTest/kotlin/com/everyday/app/theme/ColorTest.kt`

**Interfaces:**
- Produces: tokens `EverydayPrimary` `#0B5C55`, `EverydayBackground` `#F7F6F3`, `EverydayOutline` `#E4E1DB`, `EverydayMuted` `#6B716E`, `EverydayError` `#B42318`, `EverydaySecondary` `#8B6B4A`, tiles `TileExpenses`…`TileProfile`; `EverydayTypography`; `EverydayTheme` aplica scheme + typography

- [ ] **Step 1: Atualizar teste para Quiet Paper**

```kotlin
package com.everyday.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun quietPaperTokensMatchSpec() {
        assertEquals(Color(0xFF0B5C55), EverydayPrimary)
        assertEquals(Color(0xFFF7F6F3), EverydayOnPrimary)
        assertEquals(Color(0xFF8B6B4A), EverydaySecondary)
        assertEquals(Color(0xFFF7F6F3), EverydayBackground)
        assertEquals(Color(0xFFFFFFFF), EverydaySurface)
        assertEquals(Color(0xFF1A1C1B), EverydayOnBackground)
        assertEquals(Color(0xFFE4E1DB), EverydayOutline)
        assertEquals(Color(0xFF6B716E), EverydayMuted)
        assertEquals(Color(0xFFB42318), EverydayError)
        assertEquals(Color(0xFF0B5C55), TileExpenses)
        assertEquals(Color(0xFF3D4F5F), TileCatalog)
        assertEquals(Color(0xFF5C6B4A), TilePasswords)
        assertEquals(Color(0xFF6B5A3E), TileConverter)
        assertEquals(Color(0xFF5A5E5C), TileProfile)
    }
}
```

- [ ] **Step 2: Rodar e confirmar falha**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.theme.ColorTest"`  
Expected: FAIL

- [ ] **Step 3: Implementar Color.kt**

```kotlin
package com.everyday.app.theme

import androidx.compose.ui.graphics.Color

val EverydayPrimary = Color(0xFF0B5C55)
val EverydayOnPrimary = Color(0xFFF7F6F3)
val EverydaySecondary = Color(0xFF8B6B4A)
val EverydayBackground = Color(0xFFF7F6F3)
val EverydaySurface = Color(0xFFFFFFFF)
val EverydayOnBackground = Color(0xFF1A1C1B)
val EverydayOutline = Color(0xFFE4E1DB)
val EverydayMuted = Color(0xFF6B716E)
val EverydayError = Color(0xFFB42318)
val EverydaySurfaceVariant = Color(0xFFF0EEE9)

val TileExpenses = Color(0xFF0B5C55)
val TileCatalog = Color(0xFF3D4F5F)
val TilePasswords = Color(0xFF5C6B4A)
val TileConverter = Color(0xFF6B5A3E)
val TileProfile = Color(0xFF5A5E5C)
```

- [ ] **Step 4: Type.kt + EverydayTheme**

```kotlin
package com.everyday.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EverydayTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = EverydayOnBackground,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)
```

```kotlin
package com.everyday.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QuietPaperColorScheme = lightColorScheme(
    primary = EverydayPrimary,
    onPrimary = EverydayOnPrimary,
    secondary = EverydaySecondary,
    onSecondary = EverydayOnBackground,
    background = EverydayBackground,
    onBackground = EverydayOnBackground,
    surface = EverydaySurface,
    onSurface = EverydayOnBackground,
    surfaceVariant = EverydaySurfaceVariant,
    onSurfaceVariant = EverydayMuted,
    outline = EverydayOutline,
    error = EverydayError,
    onError = EverydayOnPrimary,
)

private val QuietPaperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun EverydayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuietPaperColorScheme,
        typography = EverydayTypography,
        shapes = QuietPaperShapes,
        content = content,
    )
}
```

- [ ] **Step 5: Teste PASS**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.theme.ColorTest"`  
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app/theme composeApp/src/commonTest/kotlin/com/everyday/app/theme
git commit -m "$(cat <<'EOF'
feat: aplica tokens Quiet Paper e tipografia

Atualiza paleta sólida e escala tipográfica do tema.
EOF
)"
```

---

### Task 2: Componentes QuietCard + motion

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/ui/QuietCard.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/ui/Motion.kt`

**Interfaces:**
- Produces: `@Composable fun QuietCard(modifier, onClick?, content)`; `object EverydayMotion { val Screen = 220, val Press = 100, val Stagger = 40 }`

- [ ] **Step 1: QuietCard**

```kotlin
package com.everyday.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun QuietCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val scale = if (pressed && onClick != null) 0.98f else 1f
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}
```

- [ ] **Step 2: Motion.kt**

```kotlin
package com.everyday.app.ui

object EverydayMotion {
    const val ScreenMillis = 220
    const val PressMillis = 100
    const val StaggerMillis = 40
    const val ListItemMillis = 180
}
```

- [ ] **Step 3: Compilar**

Run: `./gradlew :composeApp:compileKotlinDesktop`  
Expected: SUCCESS

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app/ui
git commit -m "$(cat <<'EOF'
feat: adiciona QuietCard e tokens de motion

Card bordered sem sombra e constantes de animação.
EOF
)"
```

---

### Task 3: Shell com top bar flat + AnimatedContent

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/App.kt`

**Interfaces:**
- Consumes: `EverydayTheme`, `EverydayMotion`, screens existentes
- Produces: top bar surface + divider; `AnimatedContent(targetState = screen)` com fade+slide

- [ ] **Step 1: Reescrever App.kt**

Usar `TopAppBarDefaults.topAppBarColors(containerColor = surface, …)`, `HorizontalDivider` abaixo da bar, `Scaffold` com `containerColor = background`.

Troca de conteúdo:

```kotlin
AnimatedContent(
    targetState = screen,
    transitionSpec = {
        (fadeIn(tween(EverydayMotion.ScreenMillis)) +
            slideInHorizontally(tween(EverydayMotion.ScreenMillis)) { it / 24 })
            .togetherWith(
                fadeOut(tween(EverydayMotion.ScreenMillis)) +
                    slideOutHorizontally(tween(EverydayMotion.ScreenMillis)) { -it / 24 },
            )
    },
    label = "screen",
) { target ->
    when (target) { /* screens */ }
}
```

Manter injeção de `database` e callbacks `onOpen` / voltar.

- [ ] **Step 2: Build**

Run: `./gradlew :composeApp:compileKotlinDesktop :composeApp:assembleDebug`  
Expected: SUCCESS

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app/App.kt
git commit -m "$(cat <<'EOF'
feat: shell Quiet Paper com transição de telas

Top bar flat e AnimatedContent na navegação.
EOF
)"
```

---

### Task 4: Hub Quiet Paper

**Files:**
- Modify: `hub/HubCard.kt` (adicionar `tileColor`, `icon`)
- Modify: `hub/HomeScreen.kt`

**Interfaces:**
- Consumes: `QuietCard`, tiles, Material Icons
- Produces: header Everyday + cards staggered; Desktop 2 colunas via `BoxWithConstraints` width ≥ 840.dp

- [ ] **Step 1: Estender HubCard**

```kotlin
data class HubCard(
    val title: String,
    val description: String,
    val destination: EverydayScreen,
    val tileColor: Color,
    val icon: ImageVector,
)
```

Mapear ícones: Wallet/Payments, MenuBook, Key, SwapHoriz, Person (usar ícones disponíveis em `material-icons-core`; se faltar, `Icons.Filled.Home` / `Search` / `Person` / `Star` / `Settings` como fallback estável).

- [ ] **Step 2: HomeScreen**

- Header `headlineMedium` “Everyday” + `bodyMedium` muted “Seus mini apps”
- `LazyVerticalGrid` cells Fixed(2) se `maxWidth >= 840.dp`, senão 1 coluna (`LazyColumn`)
- Cada item: `QuietCard(onClick)` com Row: Box 44dp tile + Column textos + Icon ChevronRight
- Stagger: `Animatable`/`AnimatedVisibility` com `delayMillis = index * EverydayMotion.StaggerMillis` OU `Modifier.graphicsLayer` + `LaunchedEffect` por item

Padrão recomendado por item:

```kotlin
var visible by remember { mutableStateOf(false) }
LaunchedEffect(Unit) {
    delay(index * EverydayMotion.StaggerMillis.toLong())
    visible = true
}
AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(EverydayMotion.ListItemMillis)) +
        slideInVertically(tween(EverydayMotion.ListItemMillis)) { it / 4 },
) { QuietCard(...) }
```

- [ ] **Step 3: Build + testes existentes**

Run: `./gradlew :composeApp:desktopTest :composeApp:compileKotlinDesktop`  
Expected: SUCCESS

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app/hub
git commit -m "$(cat <<'EOF'
feat: redesenha hub Quiet Paper

Cards com tile sólido, grade Desktop e entrada staggered.
EOF
)"
```

---

### Task 5: Polish dos mini apps + Perfil

**Files:**
- Modify: `expenses/ExpensesScreen.kt`
- Modify: `catalog/CatalogScreen.kt`
- Modify: `passwords/PasswordsScreen.kt`
- Modify: `converter/ConverterScreen.kt`
- Modify: `profile/ProfileScreen.kt`

**Interfaces:**
- Consumes: `QuietCard`, theme tokens
- Produces: mesmas APIs públicas das screens; UI Quiet Paper

- [ ] **Step 1: Padrão visual em todas**

Para cada screen:

1. Padding 20–24dp, fundo herdado do scaffold
2. Hero/resumo em `QuietCard` (saldo, senha, resultado de conversão, título Perfil)
3. Campos `OutlinedTextField` padrão Material (outline do theme)
4. Chips: `selected` → `colors = FilterChipDefaults.filterChipColors(selectedContainerColor = primary, selectedLabelColor = onPrimary)`
5. Botão primário `Modifier.fillMaxWidth().height(48.dp)`
6. Empty state se lista vazia: Text muted + Text curto
7. Gastos: saldo primary; saídas `error`
8. Sem novos gradientes / shadows

- [ ] **Step 2: Suite**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug`  
Expected: SUCCESS

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app
git commit -m "$(cat <<'EOF'
feat: aplica Quiet Paper nos mini apps

Hero cards, chips e empty states alinhados ao tema.
EOF
)"
```

---

### Task 6: Verificação final

**Files:**
- Modify: `README.md` (nota sobre Quiet Paper, opcional 2 linhas)

- [ ] **Step 1: Checklist do spec**

1. Sem gradientes no código (`rg "Brush|verticalGradient|horizontalGradient" composeApp`)
2. ColorTest verde
3. desktopTest + assembleDebug OK

- [ ] **Step 2: Commit README se alterado**

```bash
git add README.md
git commit -m "$(cat <<'EOF'
docs: menciona redesign Quiet Paper no README
EOF
)"
```

---

## Self-review (plan vs spec)

| Spec | Task |
|---|---|
| Tokens Quiet Paper | 1 |
| Tipografia elevada | 1 |
| QuietCard / sem sombra | 2 |
| Top bar flat + AnimatedContent | 3 |
| Hub tiles / stagger / grade | 4 |
| Mini apps polish | 5 |
| Sem gradientes + builds | 6 |

Sem TBD. Signatures consistentes com screens atuais (`database` onde já existe).
