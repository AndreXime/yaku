# Everyday — Mini-app Cores

Data: 2026-11-24  
Status: aprovado em brainstorming

## Objetivo

Mini-app **Cores** com hub interno de quatro ferramentas: Seletor, Roda, Cartela e Nomes. Conversões Hex/RGB/HSL, harmonia, tints/shades/tones, paletas amplas e nomes HTML. Lembra a última cor entre aberturas.

## Escopo

**Inclui**

- `EverydayScreen.Cores` + tile no hub
- Hub interno (cards → detalhe → “Categorias”)
- Seletor: Hex/RGB/HSL, preview, harmonia, tints/shades/tones, CSS/SCSS/HTML + copiar
- Roda: hue + lightness (+ saturação), harmonia, define cor atual
- Cartela: Tailwind, Flat, Material, Web Safe (amplas) com Hex
- Nomes: ~140 HTML names agrupados + busca
- Prefs da última cor (expect/actual)
- Testes de ColorMath

**Fora de escopo**

- Favoritos, export de arquivo, eyedropper nativo, rede

## Decisões

| Tema | Escolha |
|---|---|
| Empacotamento | Um mini-app com hub interno |
| Persistência | Só Hex da cor atual |
| Chart | Paletas amplas (opção B) |
| UI | Quiet Paper, sem gradientes na shell |

## Arquitetura

Pacote `com.everyday.app.cores`:

- `ColorMath.kt` — conversões e harmonia
- `ColorPalettes.kt` — Tailwind / Flat / Material + Web Safe gerado
- `HtmlColorNames.kt` — nomes agrupados
- `ColorPrefs.kt` (expect) + actual Android/Desktop
- `CoresScreen.kt` — hub + quatro detalhes
- `CoresCategory.kt` — metadados dos cards

Cor atual compartilhada em estado na `CoresScreen` e persistida ao mudar.
