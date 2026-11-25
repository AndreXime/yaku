# Yaku — Redesign Washi studio / Índice washi

## Objetivo

Substituir a identidade Quiet Paper (teal, cards outline, tiles coloridos, hub tipo scaffold Material) por um sistema visual **Washi studio**, com hub em forma de **índice** centrado no kanji **役**. Redesign visual completo do hub, chrome e todas as mini apps. Sem mudança de regras de negócio, APIs, SQL ou packaging.

## Decisões

| Tema | Escolha |
|------|---------|
| Relação com Quiet Paper | Substituir (anti-referência) |
| Clima | Washi studio (papel japonês claro, acento terroso/lacquer, 役 no centro) |
| Composição do hub | Índice washi (não grade de cards iguais) |
| Escopo visual | Todas as telas, pixel a pixel no sistema novo |
| Entrega | Hub + tema + chrome primeiro até travar o visual. Depois as mini apps no mesmo sistema |

## Mundo visual (tokens)

- **Background:** `#F3EFE6` (washi)
- **Ink (texto):** `#1C1915`
- **Accent (lacquer / hanko):** `#B8422A` — só marca 役, foco e CTA primário
- **Sumi (meta):** `#6E675C`
- **Surface (folha):** `#FAF7F0`
- **Hairline (quando preciso):** tinta a baixa opacidade, não cinza frio Quiet Paper
- **Tipografia:** display com presença para Yaku / 役 e títulos de seção. Sans legível no corpo. Números tabulares em contas/gastos
- **Sai:** `#0B5C55`, cards brancos com outline 16dp, tiles coloridos por app, fila de QuietCard idênticos

## Hub e chrome

### Hub

- Topo: **役** grande em lacquer + **Yaku** em display. Sem subtítulo genérico (“Seus mini apps”)
- Índice vertical. Em desktop largo: no máximo duas colunas **desalinhadas**, nunca grade uniforme de cards
- Cada destino: título + uma linha. Ícone monocromático sumi (não tile colorido)
- Separação por tipografia / hairline ocasional, não card-borda
- Motion: stagger leve na entrada do índice

### Chrome

- Title bar Desktop: fundo washi, tipografia Yaku, controles discretos
- Top bar Android / fallback: título da tela, voltar limpo
- Fundo washi global em todas as rotas

## Padrão das mini apps

Cada tela é uma **folha**:

- Cabeçalho: título display + linha de contexto quando fizer sentido
- Corpo: espaçamento generoso, labels sumi, inputs sem aparência Material densa. Preferir underline / bloco washi a OutlinedTextField em massa
- CTA: um botão lacquer por contexto. Secundárias em texto/sumi
- Listas (gastos, catálogo): linhas tipográficas com filete, não card-por-item
- Telas densas (cores, imagens, conversor): seções como capítulos. Painéis só onde a interação exige
- `QuietCard` some ou vira `WashiPanel` raro (surface, sem borda, ou hairline só)
- Diferenciação entre apps: tipografia + ícone monocromo, não cor de tile

## Motion e acessibilidade

- 2–3 movimentos: entrada do índice, press (`scale` leve), transição de tela afinada. Sem bounce/glow
- Contraste tinta/washi, alvos ≥ 44dp, foco no Desktop, `contentDescription` em ações

## Fora de escopo

- Lógica de negócio, rede, SQLDelight, packaging AppImage/CI
- Dark mode
- Novo ícone de launcher (pode ser follow-up)

## Critérios de sucesso

1. Hub não parece lista Material de cards scaffold
2. **役** e tipografia carregam a marca Yaku
3. Mini apps leem como o mesmo caderno washi
4. Comportamento funcional permanece o mesmo

## Ordem de implementação (após o plano)

1. Tokens + `YakuTheme` + tipografia (remover Quiet Paper)
2. Componentes base (`WashiPanel`, botões, campos, linhas de lista) e chrome
3. Hub índice
4. Mini apps uma a uma no sistema (gastos, catálogo, senhas, conversor, contas, cores, imagens, perfil)
