# Everyday KMP Scaffold Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Scaffold do app Everyday em Compose Multiplatform (Android + Desktop) com tema Deep Ink Teal light e três abas (Início, Explorar, Perfil).

**Architecture:** Um módulo `composeApp` com UI em `commonMain`. Android (`MainActivity`) e Desktop (`main` + `Window`) chamam o mesmo `App()`. Abas via `selectedTab` local. Sem Navigation Compose, DI, rede ou persistência.

**Tech Stack:** Kotlin 2.2.21, Compose Multiplatform 1.12.2, Material 3, AGP 8.11.2, Gradle 8.14.3, package `com.everyday.app`

## Global Constraints

- Package: `com.everyday.app`
- Targets: Android + Desktop JVM only (sem iOS)
- Tema: light-only Deep Ink Teal (cores exatas na Task 3)
- Abas: Início · Explorar · Perfil
- `minSdk` 26, `compileSdk`/`targetSdk` 36
- Sem dark theme, Navigation Compose, DI, rede, persistência
- Commits em Conventional Commits, mensagens em português (pt-BR)
- Zero `any` / sem `@Suppress` desnecessários

## File Map

| File | Responsibility |
|---|---|
| `settings.gradle.kts` | Root name + include `composeApp` |
| `build.gradle.kts` | Root plugins block (apply false) |
| `gradle.properties` | JVM / AndroidX / CMP flags |
| `gradle/libs.versions.toml` | Version catalog |
| `gradle/wrapper/*` | Gradle Wrapper 8.14.3 |
| `composeApp/build.gradle.kts` | KMP + Compose + Android + Desktop |
| `composeApp/src/commonMain/.../theme/Color.kt` | Tokens Deep Ink Teal |
| `composeApp/src/commonMain/.../theme/EverydayTheme.kt` | `EverydayTheme` + `ColorScheme` |
| `composeApp/src/commonMain/.../navigation/AppTab.kt` | Enum das abas |
| `composeApp/src/commonMain/.../ui/HomeTab.kt` | Conteúdo Início |
| `composeApp/src/commonMain/.../ui/ExploreTab.kt` | Conteúdo Explorar |
| `composeApp/src/commonMain/.../ui/ProfileTab.kt` | Conteúdo Perfil |
| `composeApp/src/commonMain/.../App.kt` | Scaffold + NavigationBar |
| `composeApp/src/commonTest/.../theme/ColorTest.kt` | Asserts das cores |
| `composeApp/src/androidMain/.../MainActivity.kt` | Entry Android |
| `composeApp/src/androidMain/AndroidManifest.xml` | Manifest |
| `composeApp/src/androidMain/res/values/strings.xml` | App name |
| `composeApp/src/androidMain/res/values/themes.xml` | Theme splash |
| `composeApp/src/androidMain/res/mipmap-anydpi-v26/ic_launcher.xml` | Ícone adaptativo simples |
| `composeApp/src/desktopMain/.../main.kt` | Entry Desktop |

---

### Task 1: Bootstrap Gradle (root + wrapper + catalog)

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/libs.versions.toml`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradlew`, `gradlew.bat` (via `gradle wrapper`)

**Interfaces:**
- Consumes: nothing
- Produces: version catalog aliases used by Task 2 (`libs.plugins.*`, `libs.versions.*`, `libs.androidx.activity.compose`, `libs.compose.material.icons.core`)

- [ ] **Step 1: Criar `settings.gradle.kts`**

```kotlin
rootProject.name = "Everyday"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":composeApp")
```

- [ ] **Step 2: Criar `build.gradle.kts`**

```kotlin
plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}
```

- [ ] **Step 3: Criar `gradle.properties`**

```properties
org.gradle.jvmargs=-Xmx2048M -Dfile.encoding=UTF-8 -Dkotlin.daemon.jvm.options\="-Xmx2048M"
org.gradle.caching=true
org.gradle.configuration-cache=false
kotlin.code.style=official
android.useAndroidX=true
kotlin.mpp.androidSourceSetLayoutVersion=2
```

- [ ] **Step 4: Criar `gradle/libs.versions.toml`**

```toml
[versions]
agp = "8.11.2"
android-compileSdk = "36"
android-minSdk = "26"
android-targetSdk = "36"
androidx-activity = "1.10.1"
compose-multiplatform = "1.12.2"
compose-material-icons = "1.7.3"
kotlin = "2.2.21"

[libraries]
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "androidx-activity" }
compose-material-icons-core = { module = "org.jetbrains.compose.material:material-icons-core", version.ref = "compose-material-icons" }

[plugins]
androidApplication = { id = "com.android.application", version.ref = "agp" }
composeCompiler = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
composeMultiplatform = { id = "org.jetbrains.compose", version.ref = "compose-multiplatform" }
kotlinMultiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
```

- [ ] **Step 5: Gerar Gradle Wrapper 8.14.3**

Se `gradle` estiver no PATH:

```bash
cd /home/andre/Projetos/app
gradle wrapper --gradle-version 8.14.3
```

Se não estiver, baixar o wrapper oficial:

```bash
cd /home/andre/Projetos/app
mkdir -p gradle/wrapper
curl -fsSL -o gradle/wrapper/gradle-wrapper.jar \
  https://raw.githubusercontent.com/gradle/gradle/v8.14.3/gradle/wrapper/gradle-wrapper.jar
# Preferir copiar jar de uma instalação local se curl raw falhar:
# alternativa: instalar gradle via sdkman/apt e rodar `gradle wrapper --gradle-version 8.14.3`
```

Criar `gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.3-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

Garantir `gradlew` executável (`chmod +x gradlew`).

- [ ] **Step 6: Verificar que o wrapper sobe**

Run: `./gradlew --version`  
Expected: Gradle 8.14.3 e JVM 21 (ou 17+)

- [ ] **Step 7: Commit**

```bash
git add settings.gradle.kts build.gradle.kts gradle.properties gradle/ libs.versions.toml gradlew gradlew.bat
git commit -m "$(cat <<'EOF'
chore: bootstrap Gradle do Everyday

Adiciona wrapper, version catalog e settings do projeto KMP.
EOF
)"
```

---

### Task 2: Módulo `composeApp` (targets Android + Desktop)

**Files:**
- Create: `composeApp/build.gradle.kts`
- Create: `composeApp/src/androidMain/AndroidManifest.xml`
- Create: `composeApp/src/androidMain/res/values/strings.xml`
- Create: `composeApp/src/androidMain/res/values/themes.xml`
- Create: `composeApp/src/androidMain/res/mipmap-anydpi-v26/ic_launcher.xml`
- Create: `composeApp/src/androidMain/kotlin/com/everyday/app/MainActivity.kt` (stub)
- Create: `composeApp/src/desktopMain/kotlin/com/everyday/app/main.kt` (stub)
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/App.kt` (stub mínimo)

**Interfaces:**
- Consumes: aliases do catalog (Task 1)
- Produces: targets `androidTarget` + `jvm("desktop")`, stubs `App()`, `MainActivity`, `main()`

- [ ] **Step 1: Criar `composeApp/build.gradle.kts`**

```kotlin
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    jvm("desktop")

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.compose.material.icons.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

android {
    namespace = "com.everyday.app"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.everyday.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "com.everyday.app.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Everyday"
            packageVersion = "0.1.0"
        }
    }
}
```

- [ ] **Step 2: Criar Manifest e resources Android**

`composeApp/src/androidMain/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.Everyday">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.Everyday">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`composeApp/src/androidMain/res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Everyday</string>
</resources>
```

`composeApp/src/androidMain/res/values/themes.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Everyday" parent="android:Theme.Material.Light.NoActionBar">
        <item name="android:statusBarColor">#0F5C54</item>
        <item name="android:navigationBarColor">#FFFFFF</item>
        <item name="android:windowBackground">#F4F6F5</item>
    </style>
</resources>
```

`composeApp/src/androidMain/res/mipmap-anydpi-v26/ic_launcher.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@android:color/white" />
    <foreground android:drawable="@android:color/darker_gray" />
</adaptive-icon>
```

- [ ] **Step 3: Criar stubs Compose**

`composeApp/src/commonMain/kotlin/com/everyday/app/App.kt`:

```kotlin
package com.everyday.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun App(modifier: Modifier = Modifier) {
    Text(text = "Everyday", modifier = modifier)
}
```

`composeApp/src/androidMain/kotlin/com/everyday/app/MainActivity.kt`:

```kotlin
package com.everyday.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App()
        }
    }
}
```

`composeApp/src/desktopMain/kotlin/com/everyday/app/main.kt`:

```kotlin
package com.everyday.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Everyday",
    ) {
        App()
    }
}
```

- [ ] **Step 4: Compilar Android debug**

Run: `./gradlew :composeApp:assembleDebug`  
Expected: `BUILD SUCCESSFUL` e APK em `composeApp/build/outputs/apk/debug/`

- [ ] **Step 5: Compilar Desktop**

Run: `./gradlew :composeApp:compileKotlinDesktop`  
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 6: Commit**

```bash
git add composeApp
git commit -m "$(cat <<'EOF'
chore: adiciona módulo composeApp Android e Desktop

Configura targets KMP e entry points stub do Everyday.
EOF
)"
```

---

### Task 3: Tema Deep Ink Teal

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/theme/Color.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/theme/EverydayTheme.kt`
- Create: `composeApp/src/commonTest/kotlin/com/everyday/app/theme/ColorTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/App.kt` (envolver com tema)

**Interfaces:**
- Consumes: Material 3 `lightColorScheme` / `MaterialTheme`
- Produces:
  - `EverydayPrimary`, `EverydayOnPrimary`, `EverydaySecondary`, `EverydayBackground`, `EverydaySurface`, `EverydayOnBackground`, `EverydaySurfaceVariant` (`Color`)
  - `@Composable fun EverydayTheme(content: @Composable () -> Unit)`

- [ ] **Step 1: Escrever teste falhando das cores**

`composeApp/src/commonTest/kotlin/com/everyday/app/theme/ColorTest.kt`:

```kotlin
package com.everyday.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun deepInkTealTokensMatchSpec() {
        assertEquals(Color(0xFF0F5C54), EverydayPrimary)
        assertEquals(Color(0xFFF4F6F5), EverydayOnPrimary)
        assertEquals(Color(0xFFB8896A), EverydaySecondary)
        assertEquals(Color(0xFFF4F6F5), EverydayBackground)
        assertEquals(Color(0xFFFFFFFF), EverydaySurface)
        assertEquals(Color(0xFF14241F), EverydayOnBackground)
        assertEquals(Color(0xFFDEE8E4), EverydaySurfaceVariant)
    }
}
```

- [ ] **Step 2: Rodar teste e confirmar falha**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.theme.ColorTest"`  
Expected: FAIL (símbolos não resolvidos / compilation error)

- [ ] **Step 3: Implementar `Color.kt`**

```kotlin
package com.everyday.app.theme

import androidx.compose.ui.graphics.Color

val EverydayPrimary = Color(0xFF0F5C54)
val EverydayOnPrimary = Color(0xFFF4F6F5)
val EverydaySecondary = Color(0xFFB8896A)
val EverydayBackground = Color(0xFFF4F6F5)
val EverydaySurface = Color(0xFFFFFFFF)
val EverydayOnBackground = Color(0xFF14241F)
val EverydaySurfaceVariant = Color(0xFFDEE8E4)
```

- [ ] **Step 4: Implementar `EverydayTheme.kt`**

```kotlin
package com.everyday.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EverydayLightColorScheme = lightColorScheme(
    primary = EverydayPrimary,
    onPrimary = EverydayOnPrimary,
    secondary = EverydaySecondary,
    onSecondary = EverydayOnBackground,
    background = EverydayBackground,
    onBackground = EverydayOnBackground,
    surface = EverydaySurface,
    onSurface = EverydayOnBackground,
    surfaceVariant = EverydaySurfaceVariant,
    onSurfaceVariant = EverydayOnBackground,
)

@Composable
fun EverydayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EverydayLightColorScheme,
        content = content,
    )
}
```

- [ ] **Step 5: Envolver `App` com o tema**

Substituir `App.kt` por:

```kotlin
package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.everyday.app.theme.EverydayTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    EverydayTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            Text(text = "Everyday")
        }
    }
}
```

- [ ] **Step 6: Rodar teste e confirmar sucesso**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.theme.ColorTest"`  
Expected: `BUILD SUCCESSFUL`, testes PASS

- [ ] **Step 7: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/everyday/app/theme \
  composeApp/src/commonTest/kotlin/com/everyday/app/theme \
  composeApp/src/commonMain/kotlin/com/everyday/app/App.kt
git commit -m "$(cat <<'EOF'
feat: adiciona tema Deep Ink Teal

Define tokens light-only e EverydayTheme Material 3.
EOF
)"
```

---

### Task 4: Abas Início · Explorar · Perfil

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/navigation/AppTab.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/ui/HomeTab.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/ui/ExploreTab.kt`
- Create: `composeApp/src/commonMain/kotlin/com/everyday/app/ui/ProfileTab.kt`
- Create: `composeApp/src/commonTest/kotlin/com/everyday/app/navigation/AppTabTest.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/everyday/app/App.kt`

**Interfaces:**
- Consumes: `EverydayTheme`, Material 3 `Scaffold` / `NavigationBar`
- Produces:
  - `enum class AppTab { Home, Explore, Profile }` com `label: String`
  - `@Composable fun HomeTab()`, `ExploreTab()`, `ProfileTab()`
  - `App()` com bottom bar e troca por `var selectedTab by remember { mutableStateOf(AppTab.Home) }`

- [ ] **Step 1: Teste falhando do enum**

`composeApp/src/commonTest/kotlin/com/everyday/app/navigation/AppTabTest.kt`:

```kotlin
package com.everyday.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class AppTabTest {
    @Test
    fun labelsMatchSpec() {
        assertEquals("Início", AppTab.Home.label)
        assertEquals("Explorar", AppTab.Explore.label)
        assertEquals("Perfil", AppTab.Profile.label)
        assertEquals(3, AppTab.entries.size)
    }
}
```

- [ ] **Step 2: Rodar teste e confirmar falha**

Run: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.navigation.AppTabTest"`  
Expected: FAIL (unresolved `AppTab`)

- [ ] **Step 3: Implementar `AppTab.kt`**

```kotlin
package com.everyday.app.navigation

enum class AppTab(val label: String) {
    Home("Início"),
    Explore("Explorar"),
    Profile("Perfil"),
}
```

- [ ] **Step 4: Implementar telas placeholder**

`HomeTab.kt`:

```kotlin
package com.everyday.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun HomeTab(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Início",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Seu dia começa aqui.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
    }
}
```

`ExploreTab.kt`:

```kotlin
package com.everyday.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun ExploreTab(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Explorar",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Descubra o que importa hoje.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
    }
}
```

`ProfileTab.kt`:

```kotlin
package com.everyday.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun ProfileTab(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Perfil",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Suas preferências e conta.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
    }
}
```

- [ ] **Step 5: Implementar shell em `App.kt`**

```kotlin
package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.everyday.app.navigation.AppTab
import com.everyday.app.theme.EverydayTheme
import com.everyday.app.ui.ExploreTab
import com.everyday.app.ui.HomeTab
import com.everyday.app.ui.ProfileTab

@Composable
fun App(modifier: Modifier = Modifier) {
    EverydayTheme {
        var selectedTab by remember { mutableStateOf(AppTab.Home) }
        Surface(modifier = modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                when (selectedTab) {
                    AppTab.Home -> HomeTab(modifier = contentModifier)
                    AppTab.Explore -> ExploreTab(modifier = contentModifier)
                    AppTab.Profile -> ProfileTab(modifier = contentModifier)
                }
            }
        }
    }
}

private val AppTab.icon: ImageVector
    get() = when (this) {
        AppTab.Home -> Icons.Filled.Home
        AppTab.Explore -> Icons.Filled.Search
        AppTab.Profile -> Icons.Filled.Person
    }
```

- [ ] **Step 6: Rodar testes**

Run: `./gradlew :composeApp:desktopTest`  
Expected: todos PASS (`ColorTest` + `AppTabTest`)

- [ ] **Step 7: Verificar builds**

Run: `./gradlew :composeApp:assembleDebug :composeApp:compileKotlinDesktop`  
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 8: Smoke Desktop (opcional se display disponível)**

Run: `./gradlew :composeApp:run`  
Expected: janela "Everyday" com bottom bar; clicar Explorar/Perfil troca o título da área de conteúdo.

- [ ] **Step 9: Commit**

```bash
git add composeApp/src/commonMain composeApp/src/commonTest
git commit -m "$(cat <<'EOF'
feat: adiciona abas Início, Explorar e Perfil

Shell com NavigationBar e placeholders por aba.
EOF
)"
```

---

### Task 5: Verificação final e README mínimo

**Files:**
- Create: `README.md`

**Interfaces:**
- Consumes: builds das tasks anteriores
- Produces: instruções de run Desktop/Android alinhadas ao spec

- [ ] **Step 1: Criar `README.md`**

```markdown
# Everyday

Scaffold Kotlin Multiplatform (Compose) para Android e Desktop.

## Rodar

Desktop:

```bash
./gradlew :composeApp:run
```

Android (APK debug):

```bash
./gradlew :composeApp:assembleDebug
```

## Tema

Deep Ink Teal (light only). Spec: `docs/superpowers/specs/2026-11-24-everyday-kmp-scaffold-design.md`
```

- [ ] **Step 2: Suite completa**

Run: `./gradlew :composeApp:desktopTest :composeApp:assembleDebug :composeApp:compileKotlinDesktop`  
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Conferir critérios do spec**

1. Desktop sobe com três abas e tema Deep Ink Teal  
2. `assembleDebug` gera APK  
3. Troca de aba atualiza conteúdo  
4. Cores batem com a tabela (`ColorTest` verde)

- [ ] **Step 4: Commit**

```bash
git add README.md
git commit -m "$(cat <<'EOF'
docs: README com comandos de run do Everyday

Instruções Desktop e Android do scaffold.
EOF
)"
```

---

## Self-review (plan vs spec)

| Spec requirement | Task |
|---|---|
| Módulo único `composeApp` Android+Desktop | 1–2 |
| Compose MP + Material 3 | 2–4 |
| Deep Ink Teal light tokens | 3 |
| Abas Início/Explorar/Perfil | 4 |
| Entry Android + Desktop | 2, 4 |
| Wrapper + Version Catalog | 1 |
| minSdk 26 | 1–2 (`libs.versions.toml`) |
| Sem iOS/DI/nav/dark | respeitado em todas |
| Critérios de sucesso | 4–5 |

Placeholders: nenhum TBD. Signatures consistentes (`AppTab.label`, `EverydayTheme`, `HomeTab`/`ExploreTab`/`ProfileTab`).
