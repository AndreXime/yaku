# Yaku (役)

Hub Kotlin Multiplatform (Compose) para Android e Desktop, com mini apps do dia a dia.

## Mini apps

- **Controle de gastos** — entradas, saídas, categorias e saldo persistido
- **Catálogo** — qualquer item para acompanhar e avaliar
- **Gerador de senhas** — tamanho e charset configuráveis, com cópia
- **Conversor** — unidades, moedas e bases numéricas
- **Contas** — porcentagem e juros
- **Calculadora** — básica com faixa científica
- **Limpeza de texto** — espaços, acentos, maiúsculas
- **Relógio** — alarme (Android), cronômetro e timer
- **Datas** — diferença e soma de dias
- **Calendário** — feriados, datas comemorativas e anotações com lembrete
- **Notas rápidas** — textos curtos salvos no aparelho
- **Treino** — planos de academia com séries, repetições, cargas e histórico
- **Sorteio** — sorteia nomes de uma lista
- **Checklist rápida** — lista local persistida
- **QR Code** — gerar e salvar PNG
- **Cores** — seletor, roda, cartelas e nomes HTML
- **Imagens** — comprimir, redimensionar e converter (PNG / JPG / WebP)
- **Configurações** — miniapps no hub, exportar e importar dados

## Rodar em modo debug

Precisa de **JDK 17+** no PATH. No Debian/Ubuntu:

```bash
sudo apt install openjdk-21-jdk
```

Desktop:

```bash
./gradlew :composeApp:run
```

Android:

```bash
./gradlew :composeApp:assembleDebug
```

## Release Desktop

No **Linux**, a distribuição oficial é **AppImage** gerado localmente:

```bash
./scripts/package-appimage.sh
```

No **Windows**, o build roda no CI com runner Windows.

Para testar a pasta intermediária:

```bash
./gradlew :composeApp:runReleaseDistributable
```

## Release Android (mobile)

Assinatura local: `keystore/yaku-local.jks` + `keystore.properties`. Só para instalar no aparelho.

```bash
./gradlew :composeApp:assembleRelease
adb install -r composeApp/build/outputs/apk/release/*.apk
```
