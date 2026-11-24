# Everyday

Hub Kotlin Multiplatform (Compose) para Android e Desktop, com mini apps do dia a dia.

## Mini apps

- **Controle de gastos** — entradas, saídas, categorias e saldo persistido
- **Catálogo** — livros e filmes (quero / em andamento / concluído + nota)
- **Gerador de senhas** — tamanho e charset configuráveis, com cópia
- **Conversor** — Celsius/Fahrenheit, km/milhas e moedas (Frankfurter)
- **Perfil** — placeholder com versão do app

## Rodar

Desktop (precisa de JDK completo, não headless):

```bash
sudo apt install openjdk-21-jdk   # se ainda estiver só com openjdk-*-headless
./gradlew :composeApp:run
```

Android (APK debug):

```bash
./gradlew :composeApp:assembleDebug
```

Câmbio exige internet. Dados de gastos e catálogo ficam no SQLite local.

## Docs

- Spec: `docs/superpowers/specs/2026-11-24-everyday-mini-apps-design.md`
- Visual Quiet Paper: `docs/superpowers/specs/2026-11-24-everyday-quiet-paper-redesign.md`
