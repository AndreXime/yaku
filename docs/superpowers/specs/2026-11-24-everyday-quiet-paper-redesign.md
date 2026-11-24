# Everyday — Redesign Quiet Paper

Data: 2026-11-24  
Status: aprovado em brainstorming  
Base: hub e mini apps (`docs/superpowers/specs/2026-11-24-everyday-mini-apps-design.md`)

## Objetivo

Redesenhar layout, cores e motion do Everyday para UX Operate forte e visual Quiet Paper: calmo, legível, premium sem “AI slop” e **sem gradientes**.

## Escopo

**Inclui**

- Novo tema Quiet Paper (tokens, tipografia Material 3 elevada)
- Shell: top bar flat com borda, fundo papel
- Hub: header + cards com tile de ícone sólido, lista/grade responsiva, press scale, entrada staggered
- Transição de tela com `AnimatedContent` (fade + slide curto)
- Polish visual das telas Gastos, Catálogo, Senhas, Conversor, Perfil (cards bordered, chips, empty states, CTAs)
- Cores semânticas: primary para saldo positivo / ações; error para saídas

**Fora de escopo**

- Gradientes, glow, blur pesado, purple themes, glassmorphism
- Fontes custom / download de typefaces
- Mudança de regras de negócio ou schemas SQL
- Sidebar / bottom bar (permanece top bar)
- Novos mini apps

## Sistema visual

| Token | Hex | Uso |
|---|---|---|
| `background` | `#F7F6F3` | fundo app |
| `surface` | `#FFFFFF` | cards, top bar, campos |
| `outline` | `#E4E1DB` | bordas 1dp |
| `primary` | `#0B5C55` | CTAs, ícones ativos, saldo + |
| `onPrimary` | `#F7F6F3` | texto em primary |
| `secondary` | `#8B6B4A` | acento raro |
| `onBackground` | `#1A1C1B` | texto principal |
| `muted` | `#6B716E` | descrições / meta |
| `error` | `#B42318` | saídas / erros |

Tiles do hub (sólidos):

| App | Tile |
|---|---|
| Gastos | `#0B5C55` |
| Catálogo | `#3D4F5F` |
| Senhas | `#5C6B4A` |
| Conversor | `#6B5A3E` |
| Perfil | `#5A5E5C` |

Tipografia: Material 3 com display/title maiores no hub (headline ~28sp). Body em `muted` para descrições.

Cantos: 16dp cards, 12dp campos, 8dp chips. Sem `RoundedCornerShape(50%)` em elementos estruturais.

## Layout

### Shell

- `TopAppBar` surface branca, divider `outline` inferior, sem elevação
- Título à esquerda; voltar com ripple discreto
- Conteúdo padding 20–24dp sobre `background`

### Hub

- Header: “Everyday” + subtítulo “Seus mini apps”
- Mobile: coluna única; Desktop (≥840dp): grade 2 colunas
- Card: surface + border outline + raio 16; tile 44dp + título + descrição + chevron
- Press: `scale(0.98)` ~100ms
- Entrada: staggered fade + translateY(8dp), delay ~40ms por item

### Mini apps

- Hero/resumo no topo em card bordered (saldo, senha, resultado)
- `OutlinedTextField` com outline tokenizado
- Filter chips: selected = primary preenchido; unselected = outline
- Listas: cards compactos ou rows com divisor
- Empty state: texto curto + CTA quando lista vazia
- Botão primário full-width 48dp

## Motion

| Momento | Comportamento |
|---|---|
| Troca de tela | `AnimatedContent` fade + slide horizontal curto, ~220ms ease-out |
| Cards hub | staggered enter |
| Press card/botão | scale 0.98 |
| Itens de lista | fade enter suave ao aparecer |
| Teclado / ações repetidas | sem animação decorativa |

Sem bounce exagerado, sem spring ocioso, sem glow.

## Critérios de sucesso

1. Nenhuma tela usa gradiente
2. Hub e mini apps seguem tokens Quiet Paper
3. Troca de tela e entrada do hub animam conforme tabela
4. Funcionalidade (CRUD, gerador, conversor, saldo) intacta
5. `desktopTest` e `assembleDebug` passam
