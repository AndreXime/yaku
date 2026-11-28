# Calendário — design

Data: 2026-11-28  
Status: aprovado em conversa (abordagem 1)

## Objetivo

Miniapp **Calendário** no hub Yaku: grade mensal com feriados oficiais (BrasilAPI), datas comemorativas calculadas/fixas e anotações pessoais (única ou recorrente) com notificação no dia, no Android e no Desktop.

Não substitui a miniapp **Datas** (diferença/soma de dias).

## Escopo v1

### UI

- Hub card **Calendário**, ícone distinto de Datas, prefs key `"calendario"`.
- Grade do mês (semana começa no domingo), navegação mês anterior/próximo e atalho “Hoje”.
- Marcadores por tipo no dia:
  - `national` — feriado oficial (lacquer)
  - `optional` — ponto facultativo (tom secundário)
  - `commemorative` — data comemorativa (tinta suave)
  - `note` — anotação do usuário (marca própria)
- Toque no dia abre painel: lista do dia + criar/editar/excluir anotação.
- Sem arrastar eventos, sem vista semanal/anual, sem sync com calendário do SO.

### Feriados (BrasilAPI)

- `GET https://brasilapi.com.br/api/feriados/v1/{ano}` (sem chave).
- Cache SQLDelight por ano (JSON ou linhas). Offline usa cache. Falha de rede: mostra cache se houver, senão mensagem curta.
- Busca sob demanda ao abrir um mês cujo ano ainda não está em cache (e ao trocar de ano).

### Comemorativas

Derivadas dos feriados ou calendário civil:

- Quarta-feira de Cinzas = dia seguinte ao Carnaval (tipo `optional`, se Carnaval vier da API).
- Dia das Mães = 2º domingo de maio (`commemorative`).
- Dia dos Pais = 2º domingo de agosto (`commemorative`).
- Black Friday = última sexta de novembro (`commemorative`).

Fixas todo ano (`commemorative`):

- 08/03 Dia Internacional da Mulher
- 12/06 Dia dos Namorados
- 15/10 Dia do Professor
- 31/10 Halloween
- 24/12 Véspera de Natal
- 31/12 Véspera de Ano Novo

### Anotações

Campos:

- Título (obrigatório)
- Data âncora (dia selecionado)
- Recorrência: `once` | `weekly` | `monthly` | `yearly`
- Dia todo (boolean) **ou** horário (hora/minuto)
- Notificar (boolean, default ligado)

Regras:

- Dia todo + notificar → dispara às **09:00** no fuso local.
- Com horário → dispara nesse horário no dia da ocorrência.
- `once`: uma ocorrência na data âncora. Depois de notificar, pode permanecer no histórico do dia (não some sozinha).
- `weekly`: mesmo dia da semana.
- `monthly`: mesmo dia do mês (se o mês não tiver o dia, usar o último dia do mês).
- `yearly`: mesmo dia/mês.

Persistência: SQLDelight (`calendarNote` ou nome equivalente).

### Notificações

- Android: `AlarmManager` (exato / `setAlarmClock` ou equivalente seguro) + notificação; reagendar no `BOOT_COMPLETED` como no Relógio.
- Desktop: notificação do sistema (`SystemTray` / API disponível) enquanto o processo estiver vivo; ao abrir o app, reagendar próximas ocorrências.
- Conteúdo: título da anotação + data. Toque abre o Calendário (Android). Sem som de alarme contínuo (diferente do Relógio): só notificação.

## Arquitetura

| Peça | Papel |
|------|--------|
| `calendario/CalendarioScreen.kt` | UI grade + painel do dia |
| `calendario/HolidayClient.kt` | HTTP BrasilAPI |
| `calendario/HolidayRepository.kt` | cache + merge com comemorativas |
| `calendario/CommemorativeDates.kt` | nth/last weekday + fixas + Cinzas |
| `calendario/NoteRepository.kt` | CRUD anotações |
| `calendario/NoteScheduler` expect/actual | agenda/cancela notificações |
| SQLDelight | tabelas de cache de feriados e notas |
| Registro | `YakuScreen.Calendario`, HubCard, HubVisibilityPrefs, App.kt, README, teste de título |

Reuse: `createHttpClient()`, `kotlinx-datetime` / helpers de `DatasMath` onde couber, padrões visuais Washi.

## Fora de escopo (v1)

- Integração CalendarContract / Google Calendar
- Lembrete antecipado (N dias antes)
- Anexos, localização, convidados
- Vista de agenda contínua (só mês + painel do dia)
- Som/vibração estilo despertador

## Critérios de sucesso

1. Grade mensal navegável com “hoje” destacado.
2. Feriados nacionais do ano aparecem com cor `national` (com rede ou cache).
3. Comemorativas listadas e marcadas com cor distinta.
4. Criar anotação única/semanal/mensal/anual com horário ou dia todo.
5. No horário (ou 9h se dia todo), chega notificação no Android; no Desktop, com o app em execução.
6. App offline ainda mostra feriados em cache e anotações locais.
