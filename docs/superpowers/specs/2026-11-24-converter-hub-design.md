# Everyday — Conversor com hub de categorias

Data: 2026-11-24  
Status: aprovado em brainstorming

## Objetivo

Trocar a tela única do Conversor (seções empilhadas) por um **hub interno de cards**. Cada card abre um conversor De/Para. Incluir categorias novas: Massa, Área, Tempo, Dados, Volume, Sistema numérico, Velocidade. Unificar Temperatura e Distância no mesmo padrão.

## Escopo

**Inclui**

- Grade de cards Quiet Paper dentro de `EverydayScreen.Converter`
- Navegação local: lista ↔ detalhe (voltar às categorias no conteúdo; top bar global continua “Conversor” e Voltar global vai ao hub do app)
- UI De/Para + valor para todas as categorias lineares e temperatura
- Sistema numérico: Bin / Oct / Dec / Hex
- Moeda: comportamento atual (API + cache 12h), só muda o acesso via card
- Fórmulas em `UnitConversions` (+ testes)

**Fora de escopo**

- Destinos `EverydayScreen` por categoria
- Unidades exóticas / científicas além da lista aprovada
- Dados em base 1000 (usar 1024)
- Histórico de conversões

## Decisões

| Tema | Escolha |
|---|---|
| Navegação | Estado local na `ConverterScreen` (opção A) |
| Campos | De / Para + valor (como Moeda) |
| Temperatura/Distância | Migram para De/Para |
| Arquitetura | Hub + conversor genérico por fatores; Moeda e numérico especiais |

## Categorias e unidades

| Categoria | Unidades |
|---|---|
| Temperatura | °C, °F, K |
| Distância | m, km, mi, ft |
| Moeda | USD, BRL, EUR, GBP (atual) |
| Massa | g, kg, lb, oz |
| Área | m², km², ha, ft² |
| Tempo | s, min, h, d |
| Dados | B, KB, MB, GB, TB (1024) |
| Volume | mL, L, cup US, gal US |
| Sistema numérico | Bin, Oct, Dec, Hex |
| Velocidade | km/h, m/s, mph, kn |

## Cálculo

- Lineares: `base = value * factorFrom`, `out = base / factorTo` (fator = quanto vale 1 unidade na base).
- Temperatura: converter para °C, depois para destino (com offsets).
- Numérico: parse na base origem → `BigInteger`/Long seguro → string na base destino. Entrada inválida → null/mensagem.
- Moeda: `ExchangeRateRepository` inalterado.

## UI

- Lista: cards com ícone, título, descrição, `QuietCard(onClick)`.
- Detalhe: controle “Categorias” no topo, título da categoria, card com valor + dropdowns De/Para + resultado.
- Formatação numérica: truncar sensato (até 6 casas úteis), no espírito do `formatResult` atual.

## Arquivos

- `converter/ConverterCategory.kt` — enum + metadados do hub
- `converter/UnitConversions.kt` — fatores, temperatura, bases
- `converter/ConverterScreen.kt` — hub + detalhe + moeda
- Testes em `commonTest/.../converter/`

## Critério de pronto

- Abrir Conversor mostra cards (não mais as 3 seções empilhadas)
- Cada categoria calcula De/Para
- Testes de conversão passam
- `./gradlew :composeApp:run` sobe sem erro
