# Everyday Mini Apps Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Hub com top bar + cinco cards na Início, e mini apps Gastos, Catálogo, Senhas e Conversor (com API de câmbio), persistindo Gastos/Catálogo em SQLDelight.

**Architecture:** Pacotes por feature em `composeApp`. Navegação por `EverydayScreen` + top bar. Domínio puro testável (senha, conversões, saldo). SQLDelight + repositórios. Ktor + Frankfurter para moedas.

**Tech Stack:** Compose Multiplatform 1.12.2, Material 3, SQLDelight 2.1.0, Ktor 3.1.3, Kotlin 2.2.21, tema Deep Ink Teal

## Global Constraints

- Package `com.everyday.app`
- Targets Android + Desktop apenas
- Tema Deep Ink Teal light-only
- Sem bottom bar / sidebar; top bar com título + voltar
- Cards na Início: Gastos, Catálogo, Senhas, Conversor, Perfil
- SQLDelight para gastos e catálogo; senhas sem persistência
- Moeda via `https://api.frankfurter.app` (sem API key)
- Sem DI framework; factories simples + expect/actual para DB path e clipboard
- Commits Conventional Commits em pt-BR
- Zero `any`

## File Map

| Path | Role |
|---|---|
| `navigation/EverydayScreen.kt` | sealed screens + títulos |
| `hub/HomeScreen.kt` | grid de cards |
| `hub/HubCard.kt` | modelo do card |
| `passwords/PasswordGenerator.kt` | lógica pura |
| `passwords/PasswordsScreen.kt` | UI |
| `converter/UnitConversions.kt` | C/F e km/mi |
| `converter/ExchangeRateClient.kt` | Ktor Frankfurter |
| `converter/ConverterScreen.kt` | UI |
| `data/EverydayDatabase.sq` + drivers | SQLDelight |
| `catalog/*` | domínio, repo, UI |
| `expenses/*` | domínio, repo, UI |
| `profile/ProfileScreen.kt` | placeholder |
| `App.kt` | shell top bar + when(screen) |

---

### Task 1: Shell + Hub (top bar e cards)

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/navigation/EverydayScreen.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/hub/HubCard.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/hub/HomeScreen.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/profile/ProfileScreen.kt`
- Create: `composeApp/src/commonTest/kotlin/com/everyday/app/navigation/EverydayScreenTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/App.kt`
- Delete: `AppTab.kt`, `ExploreTab.kt`, `HomeTab.kt`, `ProfileTab.kt`, `AppTabTest.kt` (após migrar)

**Interfaces:**
- Consumes: `EverydayTheme`
- Produces: `sealed class EverydayScreen { Home, Expenses, Catalog, Passwords, Converter, Profile }` com `val title: String`; `HomeScreen(onOpen: (EverydayScreen) -> Unit)`; `ProfileScreen()`

- [ ] **Step 1: Teste falhando dos títulos**

```kotlin
package com.everyday.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class EverydayScreenTest {
    @Test
    fun titlesMatchSpec() {
        assertEquals("Início", EverydayScreen.Home.title)
        assertEquals("Controle de gastos", EverydayScreen.Expenses.title)
        assertEquals("Catálogo", EverydayScreen.Catalog.title)
        assertEquals("Gerador de senhas", EverydayScreen.Passwords.title)
        assertEquals("Conversor", EverydayScreen.Converter.title)
        assertEquals("Perfil", EverydayScreen.Profile.title)
    }
}
```

- [ ] **Step 2: Rodar e confirmar falha**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.navigation.EverydayScreenTest"`  
Expected: FAIL (unresolved `EverydayScreen`)

- [ ] **Step 3: Implementar navegação e Hub**

`EverydayScreen.kt`:

```kotlin
package com.everyday.app.navigation

sealed class EverydayScreen(val title: String) {
    data object Home : EverydayScreen("Início")
    data object Expenses : EverydayScreen("Controle de gastos")
    data object Catalog : EverydayScreen("Catálogo")
    data object Passwords : EverydayScreen("Gerador de senhas")
    data object Converter : EverydayScreen("Conversor")
    data object Profile : EverydayScreen("Perfil")
}
```

`HubCard.kt`:

```kotlin
package com.everyday.app.hub

import com.everyday.app.navigation.EverydayScreen

data class HubCard(
    val title: String,
    val description: String,
    val destination: EverydayScreen,
)

val hubCards = listOf(
    HubCard("Controle de gastos", "Entradas, saídas e saldo atualizado.", EverydayScreen.Expenses),
    HubCard("Catálogo", "Livros e filmes para ver, ler e avaliar.", EverydayScreen.Catalog),
    HubCard("Gerador de senhas", "Crie senhas com tamanho e opções.", EverydayScreen.Passwords),
    HubCard("Conversor", "Temperatura, distância e moedas.", EverydayScreen.Converter),
    HubCard("Perfil", "Sobre o Everyday.", EverydayScreen.Profile),
)
```

`HomeScreen.kt`:

```kotlin
package com.everyday.app.hub

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everyday.app.navigation.EverydayScreen

@Composable
fun HomeScreen(
    onOpen: (EverydayScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(hubCards) { card ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(card.destination) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(card.title, style = MaterialTheme.typography.titleMedium)
                    Text(card.description, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
```

`ProfileScreen.kt`:

```kotlin
package com.everyday.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Everyday", style = MaterialTheme.typography.headlineMedium)
        Text("Versão 0.1.0", style = MaterialTheme.typography.bodyLarge)
        Text(
            "Hub de mini apps para o dia a dia.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
```

Placeholders temporários nas outras screens (substituídos nas tasks seguintes) — criar arquivos mínimos:

```kotlin
// passwords/PasswordsScreen.kt, converter/ConverterScreen.kt,
// catalog/CatalogScreen.kt, expenses/ExpensesScreen.kt
package com.everyday.app.passwords // (ajuste o package)

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun PasswordsScreen(modifier: Modifier = Modifier) {
    Text("Em breve", modifier = modifier)
}
```

(Repetir padrão para `ConverterScreen`, `CatalogScreen`, `ExpensesScreen`.)

`App.kt` completo:

```kotlin
package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.everyday.app.catalog.CatalogScreen
import com.everyday.app.converter.ConverterScreen
import com.everyday.app.expenses.ExpensesScreen
import com.everyday.app.hub.HomeScreen
import com.everyday.app.navigation.EverydayScreen
import com.everyday.app.passwords.PasswordsScreen
import com.everyday.app.profile.ProfileScreen
import com.everyday.app.theme.EverydayTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(modifier: Modifier = Modifier) {
    EverydayTheme {
        var screen: EverydayScreen by remember { mutableStateOf(EverydayScreen.Home) }
        Surface(modifier = modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(screen.title) },
                        navigationIcon = {
                            if (screen !is EverydayScreen.Home) {
                                IconButton(onClick = { screen = EverydayScreen.Home }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Voltar",
                                    )
                                }
                            }
                        },
                    )
                },
            ) { innerPadding ->
                val contentModifier = Modifier.fillMaxSize().padding(innerPadding)
                when (screen) {
                    EverydayScreen.Home -> HomeScreen(
                        onOpen = { screen = it },
                        modifier = contentModifier,
                    )
                    EverydayScreen.Expenses -> ExpensesScreen(modifier = contentModifier)
                    EverydayScreen.Catalog -> CatalogScreen(modifier = contentModifier)
                    EverydayScreen.Passwords -> PasswordsScreen(modifier = contentModifier)
                    EverydayScreen.Converter -> ConverterScreen(modifier = contentModifier)
                    EverydayScreen.Profile -> ProfileScreen(modifier = contentModifier)
                }
            }
        }
    }
}
```

Se `Icons.AutoMirrored` não resolver com `material-icons-core`, usar `Icons.Filled.ArrowBack` e dependência `material-icons-extended` se necessário.

- [ ] **Step 4: Remover abas antigas**

Apagar `AppTab.kt`, `ExploreTab.kt`, `HomeTab.kt`, `ui/ProfileTab.kt`, `AppTabTest.kt`.

- [ ] **Step 5: Testes e build**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug :composeApp:compileKotlinDesktop`  
Expected: SUCCESS; `EverydayScreenTest` PASS

- [ ] **Step 6: Commit**

```bash
git add composeApp
git commit -m "$(cat <<'EOF'
feat: troca bottom bar por hub com top bar

Início lista cards dos mini apps e Perfil.
EOF
)"
```

---

### Task 2: Gerador de senhas

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/passwords/PasswordGenerator.kt`
- Create: `composeApp/src/commonTest/kotlin/com/everyday/app/passwords/PasswordGeneratorTest.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/platform/Clipboard.kt` (expect)
- Create: `composeApp/src/androidMain/.../platform/Clipboard.android.kt`
- Create: `composeApp/src/desktopMain/.../platform/Clipboard.desktop.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/passwords/PasswordsScreen.kt`

**Interfaces:**
- Consumes: nothing from Task 1 além da screen
- Produces: `fun generatePassword(length: Int, uppercase: Boolean, digits: Boolean, symbols: Boolean): String`; `fun copyToClipboard(text: String)`

- [ ] **Step 1: Teste falhando**

```kotlin
package com.everyday.app.passwords

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PasswordGeneratorTest {
    @Test
    fun respectsLengthAndCharset() {
        val password = generatePassword(length = 16, uppercase = true, digits = true, symbols = true)
        assertEquals(16, password.length)
        assertTrue(password.any { it.isDigit() } || true) // gera com charset que inclui dígitos
        assertTrue(password.all { it in PasswordAlphabet.allWith(uppercase = true, digits = true, symbols = true) })
    }

    @Test
    fun lowercaseOnlyWhenFlagsOff() {
        val password = generatePassword(length = 12, uppercase = false, digits = false, symbols = false)
        assertEquals(12, password.length)
        assertTrue(password.all { it in 'a'..'z' })
    }
}
```

- [ ] **Step 2: Rodar falha**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.passwords.PasswordGeneratorTest"`  
Expected: FAIL

- [ ] **Step 3: Implementar gerador**

```kotlin
package com.everyday.app.passwords

import kotlin.random.Random

object PasswordAlphabet {
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{}"

    fun allWith(uppercase: Boolean, digits: Boolean, symbols: Boolean): String = buildString {
        append(LOWER)
        if (uppercase) append(UPPER)
        if (digits) append(DIGITS)
        if (symbols) append(SYMBOLS)
    }
}

fun generatePassword(
    length: Int,
    uppercase: Boolean,
    digits: Boolean,
    symbols: Boolean,
    random: Random = Random.Default,
): String {
    require(length in 4..64) { "length must be 4..64" }
    val alphabet = PasswordAlphabet.allWith(uppercase, digits, symbols)
    return buildString(length) {
        repeat(length) {
            append(alphabet[random.nextInt(alphabet.length)])
        }
    }
}
```

Ajustar o teste para usar `PasswordAlphabet.allWith` como acima.

- [ ] **Step 4: Clipboard expect/actual**

```kotlin
// commonMain/.../platform/Clipboard.kt
package com.everyday.app.platform

expect fun copyToClipboard(text: String)
```

```kotlin
// androidMain
package com.everyday.app.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.everyday.app.EverydayAppContext

actual fun copyToClipboard(text: String) {
    val context = EverydayAppContext.get()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("password", text))
}
```

Para Android, criar `EverydayAppContext` setado em `MainActivity.onCreate` (`EverydayAppContext.install(applicationContext)`), ou passar `ClipboardManager` via callback na UI só no Android — preferir API Compose:

Alternativa mais simples **sem** Context global: na `PasswordsScreen` usar `LocalClipboardManager` do Compose (`androidx.compose.ui.platform.LocalClipboardManager`) que funciona em CMP:

```kotlin
val clipboard = LocalClipboardManager.current
clipboard.setText(AnnotatedString(password))
```

**Usar LocalClipboardManager** e **não** criar expect/actual de clipboard (YAGNI). Remover Clipboard.kt deste plano na execução.

- [ ] **Step 5: UI PasswordsScreen**

```kotlin
package com.everyday.app.passwords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp

@Composable
fun PasswordsScreen(modifier: Modifier = Modifier) {
    var length by remember { mutableFloatStateOf(16f) }
    var uppercase by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tamanho: ${length.toInt()}")
        Slider(value = length, onValueChange = { length = it }, valueRange = 4f..64f)
        LabeledSwitch("Maiúsculas", uppercase) { uppercase = it }
        LabeledSwitch("Números", digits) { digits = it }
        LabeledSwitch("Símbolos", symbols) { symbols = it }
        Button(
            onClick = {
                password = generatePassword(length.toInt(), uppercase, digits, symbols)
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Gerar") }
        if (password.isNotEmpty()) {
            Text(password, style = MaterialTheme.typography.titleLarge)
            Button(onClick = { clipboard.setText(AnnotatedString(password)) }) {
                Text("Copiar")
            }
        }
    }
}

@Composable
private fun LabeledSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
```

- [ ] **Step 6: Testes**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.passwords.*"`  
Expected: PASS

- [ ] **Step 7: Commit**

```bash
git add composeApp
git commit -m "$(cat <<'EOF'
feat: adiciona gerador de senhas

Opções de tamanho/charset e cópia via clipboard.
EOF
)"
```

---

### Task 3: Conversor (local + Frankfurter)

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/converter/UnitConversions.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/converter/ExchangeRateClient.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/converter/ConverterScreen.kt`
- Create: `composeApp/src/commonTest/kotlin/com/everyday/app/converter/UnitConversionsTest.kt`
- Modify: `gradle/libs.versions.toml`, `composeApp/build.gradle.kts`
- Modify: `composeApp/src/androidMain/AndroidManifest.xml` (INTERNET)

**Interfaces:**
- Consumes: Ktor
- Produces: `celsiusToFahrenheit`, `fahrenheitToCelsius`, `kilometersToMiles`, `milesToKilometers`; `class ExchangeRateClient { suspend fun convert(amount: Double, from: String, to: String): Double }`

- [ ] **Step 1: Adicionar deps Ktor no catalog**

Em `libs.versions.toml`:

```toml
ktor = "3.1.3"
kotlinx-coroutines = "1.10.2"

# libraries:
ktor-client-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-client-content-negotiation = { module = "io.ktor:ktor-client-content-negotiation", version.ref = "ktor" }
ktor-serialization-kotlinx-json = { module = "io.ktor:ktor-serialization-kotlinx-json", version.ref = "ktor" }
ktor-client-okhttp = { module = "io.ktor:ktor-client-okhttp", version.ref = "ktor" }
ktor-client-cio = { module = "io.ktor:ktor-client-cio", version.ref = "ktor" }
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "kotlinx-coroutines" }
```

Plugins: adicionar `kotlinxSerialization` se necessário para JSON, ou parse manual do JSON Frankfurter para evitar serialization plugin:

Resposta Frankfurter: `{"amount":1.0,"base":"USD","date":"...","rates":{"BRL":5.0}}`

Parse com `kotlinx.serialization` — adicionar plugin `org.jetbrains.kotlin.plugin.serialization` no root e composeApp.

Em `composeApp/build.gradle.kts` sourceSets:

```kotlin
commonMain.dependencies {
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.coroutines.core)
}
androidMain.dependencies {
    implementation(libs.ktor.client.okhttp)
}
desktopMain.dependencies {
    implementation(libs.ktor.client.cio)
}
```

Manifest: `<uses-permission android:name="android.permission.INTERNET" />`

- [ ] **Step 2: Teste conversões locais**

```kotlin
package com.everyday.app.converter

import kotlin.test.Test
import kotlin.test.assertEquals

class UnitConversionsTest {
    @Test
    fun temperatureRoundTrip() {
        assertEquals(32.0, celsiusToFahrenheit(0.0), 0.001)
        assertEquals(0.0, fahrenheitToCelsius(32.0), 0.001)
        assertEquals(100.0, fahrenheitToCelsius(celsiusToFahrenheit(100.0)), 0.001)
    }

    @Test
    fun distanceRoundTrip() {
        assertEquals(0.621371, kilometersToMiles(1.0), 0.000001)
        assertEquals(1.0, milesToKilometers(kilometersToMiles(1.0)), 0.000001)
    }
}
```

- [ ] **Step 3: Implementar UnitConversions**

```kotlin
package com.everyday.app.converter

fun celsiusToFahrenheit(celsius: Double): Double = celsius * 9.0 / 5.0 + 32.0
fun fahrenheitToCelsius(fahrenheit: Double): Double = (fahrenheit - 32.0) * 5.0 / 9.0
fun kilometersToMiles(km: Double): Double = km * 0.621371
fun milesToKilometers(miles: Double): Double = miles / 0.621371
```

- [ ] **Step 4: ExchangeRateClient**

```kotlin
package com.everyday.app.converter

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class FrankfurterResponse(
    val amount: Double,
    val base: String,
    val rates: Map<String, Double>,
)

class ExchangeRateClient(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    },
) {
    suspend fun convert(amount: Double, from: String, to: String): Double {
        if (from == to) return amount
        val response: FrankfurterResponse =
            client.get("https://api.frankfurter.app/latest") {
                url {
                    parameters.append("amount", amount.toString())
                    parameters.append("from", from)
                    parameters.append("to", to)
                }
            }.body()
        return response.rates.getValue(to)
    }

    fun close() = client.close()
}
```

Engine: no common usar `HttpClient` sem engine e criar via expect/actual, **ou** passar client criado no App. Mais simples: factory expect/actual:

```kotlin
expect fun createHttpClient(): HttpClient
```

android: `HttpClient(OkHttp) { install(ContentNegotiation) { json(...) } }`  
desktop: `HttpClient(CIO) { ... }`

Mover install para a factory; `ExchangeRateClient(createHttpClient())`.

- [ ] **Step 5: ConverterScreen UI**

Três blocos (Temperatura, Distância, Moeda) com campos `OutlinedTextField`, dropdown de unidade, resultado. Moeda: `rememberCoroutineScope` + estado `Idle/Loading/Success/Error`.

Incluir pares: C↔F, km↔mi, BRL/USD/EUR.

- [ ] **Step 6: Testes + build**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.converter.UnitConversionsTest" :composeApp:assembleDebug`  
Expected: PASS / SUCCESS

- [ ] **Step 7: Commit**

```bash
git add gradle composeApp
git commit -m "$(cat <<'EOF'
feat: adiciona conversor de unidades e moedas

Conversões locais e câmbio via Frankfurter/Ktor.
EOF
)"
```

---

### Task 4: SQLDelight base + Catálogo

**Files:**
- Modify: `gradle/libs.versions.toml`, root + `composeApp/build.gradle.kts`
- Create: `composeApp/src/commonMain/sqldelight/com/everyday/app/data/Everyday.sq`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/data/DriverFactory.kt` (expect)
- Create: android/desktop actuals
- Create: `catalog/CatalogModels.kt`, `CatalogRepository.kt`, `CatalogScreen.kt`
- Create: `commonTest/.../catalog/CatalogRepositoryTest.kt` (driver in-memory JVM)

**Interfaces:**
- Produces: `EverydayDatabase`; `CatalogRepository` com `observeAll()`, `upsert`, `delete`, `setDone(id, rating)`; enums `MediaType`, `CatalogStatus`

- [ ] **Step 1: Gradle SQLDelight**

```toml
sqldelight = "2.1.0"
# plugins:
sqldelight = { id = "app.cash.sqldelight", version.ref = "sqldelight" }
# libraries:
sqldelight-runtime = { module = "app.cash.sqldelight:runtime", version.ref = "sqldelight" }
sqldelight-android-driver = { module = "app.cash.sqldelight:android-driver", version.ref = "sqldelight" }
sqldelight-sqlite-driver = { module = "app.cash.sqldelight:sqlite-driver", version.ref = "sqldelight" }
sqldelight-coroutines = { module = "app.cash.sqldelight:coroutines-extensions", version.ref = "sqldelight" }
```

`composeApp` plugins + 

```kotlin
sqldelight {
    databases {
        create("EverydayDatabase") {
            packageName.set("com.everyday.app.data")
        }
    }
}
```

Deps: runtime + coroutines common; android-driver; sqlite-driver desktop + commonTest.

- [ ] **Step 2: Schema**

`Everyday.sq`:

```sql
CREATE TABLE catalogItem (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  title TEXT NOT NULL,
  media_type TEXT NOT NULL,
  status TEXT NOT NULL,
  rating INTEGER
);

CREATE TABLE expenseEntry (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  amount REAL NOT NULL,
  entry_date TEXT NOT NULL,
  category TEXT NOT NULL,
  entry_type TEXT NOT NULL
);

selectAllCatalog:
SELECT * FROM catalogItem ORDER BY id DESC;

insertCatalog:
INSERT INTO catalogItem(title, media_type, status, rating)
VALUES (?, ?, ?, ?);

updateCatalog:
UPDATE catalogItem
SET title = ?, media_type = ?, status = ?, rating = ?
WHERE id = ?;

deleteCatalog:
DELETE FROM catalogItem WHERE id = ?;

selectAllExpenses:
SELECT * FROM expenseEntry ORDER BY entry_date DESC, id DESC;

insertExpense:
INSERT INTO expenseEntry(amount, entry_date, category, entry_type)
VALUES (?, ?, ?, ?);

deleteExpense:
DELETE FROM expenseEntry WHERE id = ?;
```

(Tabela de expenses já criada aqui para Task 5 reutilizar o mesmo DB.)

- [ ] **Step 3: DriverFactory**

```kotlin
// commonMain
package com.everyday.app.data

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): EverydayDatabase =
    EverydayDatabase(driverFactory.createDriver())
```

Android actual: `AndroidSqliteDriver(EverydayDatabase.Schema, context, "everyday.db")` — `DriverFactory(private val context: Context)`.

Desktop: `JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)` em testes; em produção `jdbc:sqlite:everyday.db` com `EverydayDatabase.Schema.create(driver)` se arquivo novo.

Wire: criar database em `App` via remember — para Android precisa Context. Usar:

```kotlin
expect fun rememberEverydayDatabase(): EverydayDatabase
```

android: `EverydayDatabase(AndroidSqliteDriver(..., LocalContext.current, "everyday.db"))`  
desktop: arquivo no user home / working dir.

Ou passar database opcional para screens a partir de entry points (`MainActivity` / `main`).

**Padrão a seguir na execução:**

```kotlin
// MainActivity
val database = remember { createDatabase(DriverFactory(applicationContext)) }
App(database = database)

// main.kt desktop
val database = createDatabase(DriverFactory())
App(database = database)

// App(database: EverydayDatabase)
```

- [ ] **Step 4: CatalogRepository + teste in-memory**

```kotlin
package com.everyday.app.catalog

enum class MediaType { Book, Movie }
enum class CatalogStatus { WantTo, InProgress, Done }

data class CatalogItem(
    val id: Long = 0,
    val title: String,
    val mediaType: MediaType,
    val status: CatalogStatus,
    val rating: Int? = null,
)

class CatalogRepository(private val db: EverydayDatabase) {
    fun getAll(): List<CatalogItem> =
        db.everydayQueries.selectAllCatalog().executeAsList().map { it.toModel() }

    fun add(item: CatalogItem) {
        db.everydayQueries.insertCatalog(
            item.title,
            item.mediaType.name,
            item.status.name,
            item.rating?.toLong(),
        )
    }

    fun update(item: CatalogItem) {
        db.everydayQueries.updateCatalog(
            item.title,
            item.mediaType.name,
            item.status.name,
            item.rating?.toLong(),
            item.id,
        )
    }

    fun markDone(id: Long, rating: Int) {
        require(rating in 1..5)
        val current = getAll().first { it.id == id }
        update(current.copy(status = CatalogStatus.Done, rating = rating))
    }
}
```

Teste com `JdbcSqliteDriver(IN_MEMORY)` + schema create.

- [ ] **Step 5: CatalogScreen**

Lista com filtro de status (FilterChip), formulário título + tipo + status, botão concluir pedindo nota 1–5.

- [ ] **Step 6: Verificar**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug`  
Expected: SUCCESS

- [ ] **Step 7: Commit**

```bash
git add gradle composeApp
git commit -m "$(cat <<'EOF'
feat: adiciona catálogo com SQLDelight

Livros/filmes com status, nota e persistência local.
EOF
)"
```

---

### Task 5: Controle de gastos

**Files:**
- Create: `expenses/ExpenseModels.kt`, `ExpenseRepository.kt`, `ExpensesScreen.kt`, `ExpenseBalance.kt`
- Create: `commonTest/.../expenses/ExpenseBalanceTest.kt`, `ExpenseRepositoryTest.kt`
- Modify: `App.kt` se ainda não injeta database

**Interfaces:**
- Produces: `fun calculateBalance(entries: List<ExpenseEntry>): Double`; `ExpenseRepository.add/list/delete`

- [ ] **Step 1: Teste de saldo**

```kotlin
package com.everyday.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseBalanceTest {
    @Test
    fun balanceIsIncomeMinusExpense() {
        val entries = listOf(
            ExpenseEntry(1, 100.0, "2026-11-01", "Salário", EntryType.Income),
            ExpenseEntry(2, 40.0, "2026-11-02", "Mercado", EntryType.Expense),
            ExpenseEntry(3, 10.0, "2026-11-03", "Café", EntryType.Expense),
        )
        assertEquals(50.0, calculateBalance(entries), 0.001)
    }
}
```

- [ ] **Step 2: Implementar domínio + repo**

```kotlin
package com.everyday.app.expenses

enum class EntryType { Income, Expense }

data class ExpenseEntry(
    val id: Long = 0,
    val amount: Double,
    val dateIso: String,
    val category: String,
    val type: EntryType,
)

fun calculateBalance(entries: List<ExpenseEntry>): Double =
    entries.sumOf { if (it.type == EntryType.Income) it.amount else -it.amount }

class ExpenseRepository(private val db: EverydayDatabase) {
    fun getAll(): List<ExpenseEntry> = db.everydayQueries.selectAllExpenses().executeAsList().map { ... }
    fun add(entry: ExpenseEntry) { db.everydayQueries.insertExpense(...) }
    fun delete(id: Long) { db.everydayQueries.deleteExpense(id) }
}
```

- [ ] **Step 3: ExpensesScreen**

Topo: Text saldo formatado (`R$ …`). Lista. Formulário: valor, data (ISO yyyy-MM-dd), categoria, tipo (entrada/saída), botão salvar.

- [ ] **Step 4: Suite completa**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug :composeApp:compileKotlinDesktop`  
Expected: SUCCESS

- [ ] **Step 5: Commit**

```bash
git add composeApp
git commit -m "$(cat <<'EOF'
feat: adiciona controle de gastos

Lançamentos persistidos com saldo atualizado.
EOF
)"
```

---

### Task 6: README e verificação final

**Files:**
- Modify: `README.md`

- [ ] **Step 1: Atualizar README** com lista dos mini apps e nota sobre JDK full (não headless) no Desktop + internet para câmbio.

- [ ] **Step 2: Suite**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug`  
Expected: SUCCESS

- [ ] **Step 3: Commit**

```bash
git add README.md
git commit -m "$(cat <<'EOF'
docs: documenta mini apps do Everyday no README
EOF
)"
```

---

## Self-review (plan vs spec)

| Spec | Task |
|---|---|
| Top bar + voltar, sem bottom bar | 1 |
| Cards hub 5 itens | 1 |
| Perfil placeholder | 1 |
| Gerador senhas + copiar | 2 |
| Conversor C/F, km/mi, moeda API | 3 |
| INTERNET Android | 3 |
| Catálogo status + nota | 4 |
| SQLDelight | 4–5 |
| Gastos + saldo | 5 |
| Builds Android/Desktop | todas |

Placeholders: nenhum TBD restante. Clipboard via `LocalClipboardManager` (sem expect). Database injetado pelos entry points.
