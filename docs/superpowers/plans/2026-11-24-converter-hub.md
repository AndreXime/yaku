# Converter Hub Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Hub de cards no Conversor com De/Para para todas as categorias (incluindo Massa, Área, Tempo, Dados, Volume, Sistema numérico, Velocidade).

**Architecture:** Estado local `ConverterCategory?` na `ConverterScreen`. Conversões lineares por fator para unidade base; temperatura com offset; numérico por bases; moeda via repository existente.

**Tech Stack:** Kotlin Multiplatform, Compose Material3, `kotlin.test`

## Global Constraints

- Navegação interna na `ConverterScreen` (top bar global = “Conversor”)
- Dados em base 1024
- Copy pt-BR
- Quiet Paper, sem gradientes
- Commits Conventional Commits pt-BR

## File Map

| File | Responsibility |
|---|---|
| `converter/ConverterCategory.kt` | Enum + título/descrição/ícone |
| `converter/UnitConversions.kt` | Unidades, fatores, convert*, number bases |
| `converter/ConverterScreen.kt` | Hub + detalhe + moeda |
| `commonTest/.../converter/UnitConversionsTest.kt` | Testes |

---

### Task 1: Math + testes

**Files:**
- Modify: `UnitConversions.kt`
- Modify: `UnitConversionsTest.kt`

**Interfaces:**
- Produces:
  - `data class MeasureUnit(val id: String, val label: String, val toBase: Double)`
  - `fun unitsFor(category: ConverterCategory): List<MeasureUnit>` (exceto Currency/NumberSystem)
  - `fun convertMeasure(value: Double, from: MeasureUnit, to: MeasureUnit): Double`
  - `fun convertTemperature(value: Double, fromId: String, toId: String): Double?`
  - `fun convertNumber(input: String, fromBase: Int, toBase: Int): String?`
  - Manter `celsiusToFahrenheit` / `fahrenheitToCelsius` / km-mi como wrappers ou atualizar testes

- [ ] **Step 1: Expandir testes** (round-trips kg↔lb, m²↔ha, B↔KB, km/h↔m/s, bin↔hex, °C↔K)

- [ ] **Step 2: Implementar UnitConversions + ConverterCategory**

- [ ] **Step 3: `./gradlew :composeApp:desktopTest --tests "com.everyday.app.converter.UnitConversionsTest"` PASS**

- [ ] **Step 4: Commit** `feat(converter): expande unidades e conversões De/Para`

---

### Task 2: UI hub + painéis

**Files:**
- Rewrite: `ConverterScreen.kt`

- [ ] **Step 1: Hub de cards** listando `ConverterCategory.entries`

- [ ] **Step 2: Detalhe genérico** De/Para para categorias lineares + temperatura

- [ ] **Step 3: Detalhe numérico** (texto + bases)

- [ ] **Step 4: Detalhe moeda** (extrair `CurrencySection` atual)

- [ ] **Step 5: Compilar** `./gradlew :composeApp:compileKotlinDesktop`

- [ ] **Step 6: Commit** `feat(converter): hub de cards com conversor De/Para`

---

### Task 3: Smoke

- [ ] **Step 1: desktopTest + run breve sem Exception**
