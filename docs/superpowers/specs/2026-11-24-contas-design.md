# Everyday — Mini-app Contas

Data: 2026-11-24  
Status: aprovado em brainstorming

## Objetivo

Novo mini-app **Contas** no Everyday: calculadora cotidiana de porcentagem, desconto e investimento (juros compostos), sem histórico e sem banco.

## Escopo

**Inclui**

- Um destino no hub: `EverydayScreen.Contas` (título “Contas”)
- Três seções na mesma tela: Porcentagem, Desconto, Investimento
- Math pura em `commonMain` + testes em `commonTest`
- UI Quiet Paper (chips, `QuietCard`, resultado ao vivo)
- Formatação de moeda no espírito do Expenses (`R$ 1.234,56` estilo local simples)
- Tile de cor nova no tema

**Fora de escopo**

- Persistência / histórico / favoritos
- Juros simples
- Aportes mensais, IR, inflação, CDI
- Taxa ao mês como entrada alternativa
- iOS

## Decisões

| Tema | Escolha |
|---|---|
| Empacotamento | Um mini-app com 3 seções (padrão Conversor) |
| Porcentagem | Três modos: X% de Y, quanto % X é de Y, variação % |
| Investimento | Juros compostos |
| Taxa | Ao ano (a.a.), capitalização mensal |
| Persistência | Nenhuma |

## Arquitetura

Pacote `com.everyday.app.contas`:

```
contas/
  ContasMath.kt      # fórmulas puras + tipos de resultado
  ContasScreen.kt    # UI (sem database)
```

Registro (mesmo padrão dos outros mini-apps):

- `navigation/EverydayScreen.kt` → `data object Contas`
- `hub/HubCard.kt` → card no `hubCards`
- `theme/Color.kt` → `TileContas`
- `App.kt` → branch no `when` (sem passar `database`)
- `commonTest/.../navigation/EverydayScreenTest.kt` → título
- `commonTest/.../contas/ContasMathTest.kt` → fórmulas

## Cálculos

### Porcentagem

1. `percentOf(percent, value)` → `value * percent / 100`
2. `whatPercent(part, whole)` → `part / whole * 100` (inválido se `whole == 0`)
3. `percentChange(initial, final)` → `(final - initial) / initial * 100` (inválido se `initial == 0`)

### Desconto

Entrada: preço original, desconto %.  
Saída: valor do desconto + preço final.

- `discountAmount = original * percent / 100`
- `finalPrice = original - discountAmount`

Inválido se preço ou % negativos. % > 100 é permitido (preço final negativo só se fizer sentido matemático; UI mostra o número calculado).

### Investimento

Entrada: principal `P`, taxa anual % `R`, anos `Y`, meses `M` (inteiros ≥ 0).

- `r = R / 100`
- `i = (1 + r).pow(1.0 / 12.0) - 1` (taxa mensal equivalente)
- `n = Y * 12 + M`
- `finalAmount = P * (1 + i).pow(n)`
- `interestEarned = finalAmount - P`

Inválido se `P < 0`, `R < 0`, `Y < 0`, `M < 0`, ou `M`/`Y` não inteiros na UI. `n == 0` → montante = P, juros = 0.

## UI

- Hub: título “Contas”, descrição “Porcentagem, desconto e juros.”, ícone `Icons.Filled.Calculate` (ou `Percent` se Calculate indisponível), `TileContas = Color(0xFF4A5C6B)`
- Tela: `Column` + `verticalScroll` + padding 20dp
- Chips principais: Porcentagem | Desconto | Investimento
- Em Porcentagem: segunda fileira de chips (X% de Y | Quanto % | Variação)
- Campos `OutlinedTextField` singleLine
- Resultado em `titleMedium` / `headlineSmall` dentro do `QuietCard`
- Top bar global (não recriar)
- Sem gradientes, sem cards decorativos vazios

## Erros e estados vazios

Campos vazios ou não numéricos: não mostrar resultado (ou texto muted “Preencha os campos”).  
Divisão por zero / valores inválidos: mensagem curta no lugar do resultado, sem crash.

## Testes

- Math: casos felizes + divisão por zero / negativos / n=0
- Navegação: `EverydayScreen.Contas.title == "Contas"`

## Critério de pronto

- Tile Contas no hub abre a tela
- Três seções calculam ao vivo
- `./gradlew :composeApp:desktopTest` passa nos testes novos
- `./gradlew :composeApp:run` sobe sem exceção
