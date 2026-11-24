# Everyday — Scaffold KMP (Android + Desktop)

Data: 2026-11-24  
Status: aprovado em brainstorming

## Objetivo

Scaffold de app Kotlin Multiplatform chamado **Everyday** (nome provisório), com UI compartilhada via Compose Multiplatform, targets **Android** e **Desktop**, tema **Deep Ink Teal** em fundo claro, e shell com três abas simples.

## Escopo

**Inclui**

- Projeto Gradle KMP com módulo único `composeApp`
- Targets `android` e `desktop` (JVM)
- Compose Multiplatform + Material 3
- Tema light-only Deep Ink Teal
- Bottom navigation: Início · Explorar · Perfil
- Placeholders de conteúdo por aba
- Gradle Wrapper + Version Catalog
- Package provisório: `com.everyday.app`

**Fora de escopo**

- iOS
- Dark theme
- Navigation Compose
- DI, rede, persistência
- Features de domínio reais

## Arquitetura

- Um módulo `composeApp` com código UI em `commonMain`
- Entry points finos:
  - Android: `MainActivity` chama `App()`
  - Desktop: `main()` abre `Window` e chama `App()`
- Navegação de abas por estado local (`selectedTab`), sem grafo de rotas
- Sem camadas de data/domain neste scaffold

```
app/
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  composeApp/
    build.gradle.kts
    src/commonMain/kotlin/com/everyday/app/
      App.kt
      theme/EverydayTheme.kt
      theme/Color.kt
      ui/HomeTab.kt
      ui/ExploreTab.kt
      ui/ProfileTab.kt
      navigation/AppTab.kt
    src/androidMain/kotlin/com/everyday/app/MainActivity.kt
    src/androidMain/AndroidManifest.xml
    src/androidMain/res/...
    src/desktopMain/kotlin/com/everyday/app/main.kt
```

Android: `minSdk` 26, `targetSdk`/`compileSdk` atuais estáveis. Desktop: janela título "Everyday".

## UI e tema

Paleta **Deep Ink Teal** (Material 3 light):

| Token | Hex | Uso |
|---|---|---|
| `primary` | `#0F5C54` | botões, aba ativa, destaques |
| `onPrimary` | `#F4F6F5` | texto/ícone sobre primary |
| `secondary` | `#B8896A` | acentos quentes |
| `background` | `#F4F6F5` | fundo da app |
| `surface` | `#FFFFFF` | barras e superfícies elevadas |
| `onBackground` / `onSurface` | `#14241F` | texto principal |
| `surfaceVariant` | `#DEE8E4` | placeholders / chips |

Shell:

- `Scaffold` + `NavigationBar` inferior
- Abas com ícones Material e labels: Início, Explorar, Perfil
- Cada aba: título, frase curta, bloco placeholder em `surfaceVariant`
- Sem dark theme neste scaffold

## Critérios de sucesso

1. `./gradlew :composeApp:run` abre a janela Desktop com as três abas e tema Deep Ink Teal
2. `./gradlew :composeApp:assembleDebug` gera APK Android debug
3. Trocar de aba atualiza o conteúdo sem crash
4. Cores aplicadas batem com a tabela acima

## Como rodar (previsto)

- Desktop: `./gradlew :composeApp:run`
- Android: `./gradlew :composeApp:assembleDebug` ou Run no Android Studio / IDE com dispositivo/emulador
