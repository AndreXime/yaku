# Yaku — Utilitários offline (Limpeza, Timer, Datas, Checklist)

Data: 2026-11-25  
Status: aprovado em brainstorming (abordagem 1, persistência B, 4 cards no hub)

## Objetivo

Quatro mini-apps utilitários offline no hub 役, no padrão Contas/Senhas (pacote por domínio, UI Washi), sem rede.

## Escopo

**Inclui**

- Quatro destinos no hub: Limpeza de texto, Timer, Datas, Checklist rápida
- Pacotes separados: `limpeza/`, `timer/`, `datas/`, `checklist/`
- Lógica pura testável onde fizer sentido (`LimpezaText`, `DatasMath`, regras de Timer em estado)
- Checklist com SQLDelight (`checklistItem` + Repository)
- Limpeza, Timer e Datas só em sessão (sem persistência)
- Copy pt-BR, Washi (`WashiSheetHeader`, chips, `WashiPrimaryButton` / `WashiTextButton`)
- Desktop + Android (sem iOS)

**Fora de escopo**

- Notificação de sistema / alarmes do SO
- Som nativo obrigatório no Timer (v1: alerta visual na UI)
- Histórico de limpezas, presets de timer, consultas de data salvas
- Sync, conta, cloud
- Regex lab, Base64, hash, JWT (outros utilitários)

## Decisões

| Tema | Escolha |
|---|---|
| Hub | 4 cards separados (não sub-hub) |
| Persistência | Só Checklist (SQLDelight). Demais sessão |
| Empacotamento | Um pacote Kotlin por mini-app |
| Datas | ISO `YYYY-MM-DD` (diferença e soma de dias) |
| Timer | Cronômetro e countdown na mesma tela (chips/abas) |
| Limpeza | Transformações aplicadas sob demanda (chips/ações), entrada → saída, copiar |

## Arquitetura

```
limpeza/
  LimpezaText.kt
  LimpezaScreen.kt
timer/
  TimerModels.kt      # estado puro / ticks testáveis onde couber
  TimerScreen.kt
datas/
  DatasMath.kt
  DatasScreen.kt
checklist/
  ChecklistModels.kt
  ChecklistRepository.kt
  ChecklistScreen.kt
```

Registro (padrão existente):

- `navigation/YakuScreen.kt` → 4 `data object`
- `hub/HubCard.kt` → 4 cards + ícones Material
- `App.kt` → branches (`database` só em Checklist)
- `Yaku.sq` + migration `2.sqm` + idempotência no `DriverFactory.desktop.kt`
- Testes em `commonTest` (math/text/repo + títulos de navegação)

## Detalhe por app

### Limpeza de texto

Entrada (multiline) + saída (multiline, read-only ou editável). Ações (aplicam sobre a entrada e preenchem a saída, ou encadeiam na saída atual — v1: **sempre a partir da entrada**, resultado na saída):

1. Trim (bordas)
2. Espaços duplos → um
3. Remover linhas vazias
4. UPPER / lower / Title Case (palavras)
5. Remover acentos (mapa pt-BR + latinos comuns)
6. Remover pontuação (mantém letras, dígitos, espaços e quebras)

Botão **Copiar** resultado (clipboard Compose). Sem histórico.

### Timer

Chips: **Cronômetro** | **Countdown**.

**Cronômetro:** start / pause / reset. Tempo decorrido `HH:MM:SS` (ou `MM:SS` se < 1h). Laps opcionais em memória (lista simples).

**Countdown:** campos mm + ss (ou um campo `mm:ss`). start / pause / reset. Ao zerar: estado `finished` + banner/texto lacquer “Tempo esgotado”. Sem notificação de SO no v1.

Tick via `LaunchedEffect` + coroutines. Estado some ao sair da tela / fechar app.

### Datas

Três seções (chips, padrão Contas):

1. **Diferença** — duas datas ISO → dias totais + rótulo legível
2. **Somar / subtrair** — data + N dias (N pode ser negativo) → data ISO

Parsing inválido → mensagem curta, sem crash. Sem calendário gráfico no v1 (campos de texto). Sem epoch.

### Checklist rápida

- Item: `id`, `text`, `done` (0/1)
- Add (texto não vazio), toggle done, delete, “Limpar concluídos”
- Lista: pendentes e concluídos juntos, ordem por `id` ASC
- Persistência imediata via Repository

Schema:

```sql
CREATE TABLE checklistItem (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  body TEXT NOT NULL,
  done INTEGER NOT NULL DEFAULT 0
);
```

## UI / hub

| Card | Subtitle | Ícone (sugestão) |
|---|---|---|
| Limpeza de texto | Espaços, acentos, maiúsculas. | `Notes` / `ContentPaste` |
| Timer | Cronômetro e countdown. | `Timer` |
| Datas | Diferença e soma de dias. | `CalendarMonth` |
| Checklist rápida | Lista local simples. | `Checklist` |

Ordem no hub: após Contas (antes de Cores), ou no fim antes de Perfil. Preferência: **depois de Contas**, bloco utilitário junto.

## Testes

- `LimpezaTextTest` — cada transformação + composição básica
- `DatasMathTest` — diferença, addDays
- `ChecklistRepositoryTest` — insert/toggle/delete/clearDone (JdbcSqliteDriver in-memory)
- `YakuScreenTest` — títulos dos 4 destinos
- Timer: preferir funções puras de formatação / advance state se extrair; UI tick sem teste instrumentado no v1

## Migração desktop

`DriverFactory.desktop.kt` já cria tabelas legadas de forma idempotente. Incluir `checklistItem` no mesmo padrão quando a tabela não existir, além de `2.sqm` / schema SQLDelight.

## Não fazer

- Sub-hub “Utilitários”
- Persistência em Limpeza/Timer/Datas
- Dependência nova só para datas se math civil + epoch UTC bastar
- Cards no hero / mudança de tema Washi
