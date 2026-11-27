package com.yaku.app.calculadora

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class CalculatorHistoryEntry(
    val expression: String,
    val result: String,
)

data class CalculatorState(
    val display: String = "0",
    val history: List<CalculatorHistoryEntry> = emptyList(),
    val error: String? = null,
)

enum class CalculatorKey {
    Digit0, Digit1, Digit2, Digit3, Digit4,
    Digit5, Digit6, Digit7, Digit8, Digit9,
    Decimal,
    Clear,
    Backspace,
    Negate,
    Percent,
    Add, Subtract, Multiply, Divide, Power,
    Equals,
    Sin, Cos, Tan,
    Sqrt, Square, Reciprocal,
    Ln, Log,
    Pi, E,
    OpenParen, CloseParen,
}

class CalculatorEngine {
    private var display: String = "0"
    private var accumulator: Double? = null
    private var pendingOp: BinaryOp? = null
    private var overwrite: Boolean = true
    private var error: String? = null
    private val history = mutableListOf<CalculatorHistoryEntry>()
    private val parenStack = mutableListOf<ParenFrame>()

    fun snapshot(): CalculatorState =
        CalculatorState(
            display = error ?: inlineExpression(),
            history = history.toList(),
            error = error,
        )

    private fun inlineExpression(): String {
        val parts = StringBuilder()
        parenStack.forEach { frame ->
            val frameAcc = frame.accumulator
            val frameOp = frame.pendingOp
            if (frameAcc != null && frameOp != null) {
                parts.append(formatNumber(frameAcc))
                parts.append(frameOp.symbol())
            }
            parts.append("(")
        }
        val acc = accumulator
        val op = pendingOp
        if (acc != null && op != null) {
            parts.append(formatNumber(acc))
            parts.append(op.symbol())
            if (!overwrite) {
                parts.append(display)
            }
        } else {
            parts.append(display)
        }
        return parts.toString()
    }

    fun input(key: CalculatorKey): CalculatorState {
        if (error != null && key != CalculatorKey.Clear) {
            clearAll()
        }
        when (key) {
            CalculatorKey.Clear -> clearAll()
            CalculatorKey.Backspace -> backspace()
            CalculatorKey.Decimal -> inputDecimal()
            CalculatorKey.Negate -> negate()
            CalculatorKey.Percent -> percent()
            CalculatorKey.Equals -> equals()
            CalculatorKey.Add -> setBinary(BinaryOp.Add)
            CalculatorKey.Subtract -> setBinary(BinaryOp.Subtract)
            CalculatorKey.Multiply -> setBinary(BinaryOp.Multiply)
            CalculatorKey.Divide -> setBinary(BinaryOp.Divide)
            CalculatorKey.Power -> setBinary(BinaryOp.Power)
            CalculatorKey.Sin -> applyUnary("sin") { sin(degToRad(it)) }
            CalculatorKey.Cos -> applyUnary("cos") { cos(degToRad(it)) }
            CalculatorKey.Tan -> applyUnary("tan") { tan(degToRad(it)) }
            CalculatorKey.Sqrt -> applyUnary("√") { value ->
                if (value < 0.0) null else sqrt(value)
            }
            CalculatorKey.Square -> applyUnary("sqr") { it * it }
            CalculatorKey.Reciprocal -> applyUnary("1/x") { value ->
                if (value == 0.0) null else 1.0 / value
            }
            CalculatorKey.Ln -> applyUnary("ln") { value ->
                if (value <= 0.0) null else ln(value)
            }
            CalculatorKey.Log -> applyUnary("log") { value ->
                if (value <= 0.0) null else log10(value)
            }
            CalculatorKey.Pi -> setConstant(PI)
            CalculatorKey.E -> setConstant(E_CONST)
            CalculatorKey.OpenParen -> openParen()
            CalculatorKey.CloseParen -> closeParen()
            CalculatorKey.Digit0 -> inputDigit("0")
            CalculatorKey.Digit1 -> inputDigit("1")
            CalculatorKey.Digit2 -> inputDigit("2")
            CalculatorKey.Digit3 -> inputDigit("3")
            CalculatorKey.Digit4 -> inputDigit("4")
            CalculatorKey.Digit5 -> inputDigit("5")
            CalculatorKey.Digit6 -> inputDigit("6")
            CalculatorKey.Digit7 -> inputDigit("7")
            CalculatorKey.Digit8 -> inputDigit("8")
            CalculatorKey.Digit9 -> inputDigit("9")
        }
        return snapshot()
    }

    fun loadResult(resultText: String): CalculatorState {
        error = null
        display = resultText
        overwrite = true
        accumulator = null
        pendingOp = null
        parenStack.clear()
        return snapshot()
    }

    private fun clearAll() {
        display = "0"
        accumulator = null
        pendingOp = null
        overwrite = true
        error = null
        parenStack.clear()
    }

    private fun backspace() {
        if (overwrite || display.length <= 1) {
            display = "0"
            overwrite = true
            return
        }
        display = display.dropLast(1)
        if (display == "-" || display.isEmpty()) {
            display = "0"
            overwrite = true
        }
    }

    private fun inputDigit(digit: String) {
        if (overwrite) {
            display = digit
            overwrite = false
        } else if (display == "0") {
            display = digit
        } else if (display == "-0") {
            display = "-$digit"
        } else {
            display += digit
        }
    }

    private fun inputDecimal() {
        if (overwrite) {
            display = "0,"
            overwrite = false
            return
        }
        if (!display.contains(',')) {
            display += ","
        }
    }

    private fun negate() {
        val value = currentValue() ?: return
        setDisplayValue(-value)
        overwrite = true
    }

    private fun percent() {
        val value = currentValue() ?: return
        val base = accumulator
        val op = pendingOp
        val result = if (base != null && op != null) {
            when (op) {
                BinaryOp.Add, BinaryOp.Subtract -> base * value / 100.0
                BinaryOp.Multiply, BinaryOp.Divide, BinaryOp.Power -> value / 100.0
            }
        } else {
            value / 100.0
        }
        setDisplayValue(result)
        overwrite = true
    }

    private fun setBinary(op: BinaryOp) {
        val value = currentValue() ?: return
        val acc = accumulator
        val pending = pendingOp
        if (acc != null && pending != null && !overwrite) {
            val computed = applyBinary(acc, pending, value)
            if (computed == null) {
                fail(pending)
                return
            }
            accumulator = computed
            setDisplayValue(computed)
        } else {
            accumulator = value
        }
        pendingOp = op
        overwrite = true
    }

    private fun equals() {
        val value = currentValue() ?: return
        val acc = accumulator
        val pending = pendingOp
        if (acc == null || pending == null) {
            overwrite = true
            return
        }
        val computed = applyBinary(acc, pending, value)
        if (computed == null) {
            fail(pending)
            return
        }
        val expression = "${formatNumber(acc)}${pending.symbol()}${formatNumber(value)}"
        setDisplayValue(computed)
        history.add(
            CalculatorHistoryEntry(
                expression = expression,
                result = formatNumber(computed),
            ),
        )
        if (history.size > 40) {
            history.removeAt(0)
        }
        accumulator = null
        pendingOp = null
        overwrite = true
    }

    private fun applyUnary(label: String, transform: (Double) -> Double?) {
        val value = currentValue() ?: return
        val computed = transform(value)
        if (computed == null || computed.isNaN() || computed.isInfinite()) {
            error = "Valor inválido"
            accumulator = null
            pendingOp = null
            return
        }
        val expression = "$label(${formatNumber(value)})"
        setDisplayValue(computed)
        history.add(
            CalculatorHistoryEntry(
                expression = expression,
                result = formatNumber(computed),
            ),
        )
        if (history.size > 40) {
            history.removeAt(0)
        }
        overwrite = true
    }

    private fun setConstant(value: Double) {
        setDisplayValue(value)
        overwrite = true
    }

    private fun openParen() {
        parenStack.add(
            ParenFrame(
                accumulator = accumulator,
                pendingOp = pendingOp,
            ),
        )
        accumulator = null
        pendingOp = null
        display = "0"
        overwrite = true
    }

    private fun closeParen() {
        if (parenStack.isEmpty()) return
        val value = currentValue() ?: return
        var inner = value
        val pending = pendingOp
        val acc = accumulator
        if (acc != null && pending != null) {
            val computed = applyBinary(acc, pending, value) ?: run {
                fail(pending)
                return
            }
            inner = computed
        }
        val frame = parenStack.removeLast()
        accumulator = frame.accumulator
        pendingOp = frame.pendingOp
        setDisplayValue(inner)
        overwrite = pendingOp == null
    }

    private fun applyBinary(left: Double, op: BinaryOp, right: Double): Double? {
        val result = when (op) {
            BinaryOp.Add -> left + right
            BinaryOp.Subtract -> left - right
            BinaryOp.Multiply -> left * right
            BinaryOp.Divide -> if (right == 0.0) null else left / right
            BinaryOp.Power -> left.pow(right)
        }
        return if (result == null || result.isNaN() || result.isInfinite()) null else result
    }

    private fun fail(op: BinaryOp) {
        error = if (op == BinaryOp.Divide) "Divisão por zero" else "Valor inválido"
        accumulator = null
        pendingOp = null
        parenStack.clear()
        overwrite = true
    }

    private fun currentValue(): Double? =
        parseNumber(display) ?: run {
            error = "Valor inválido"
            null
        }

    private fun setDisplayValue(value: Double) {
        display = formatNumber(value)
    }
}

private data class ParenFrame(
    val accumulator: Double?,
    val pendingOp: BinaryOp?,
)

private enum class BinaryOp {
    Add, Subtract, Multiply, Divide, Power,
}

private fun BinaryOp.symbol(): String = when (this) {
    BinaryOp.Add -> "+"
    BinaryOp.Subtract -> "−"
    BinaryOp.Multiply -> "×"
    BinaryOp.Divide -> "÷"
    BinaryOp.Power -> "^"
}

private const val E_CONST = 2.718281828459045

private fun degToRad(degrees: Double): Double = degrees * PI / 180.0

fun parseNumber(text: String): Double? {
    val normalized = text.trim().replace('.', ',').replace(',', '.')
    return normalized.toDoubleOrNull()
}

fun formatNumber(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Erro"
    val rounded = round(value * 1_000_000_000.0) / 1_000_000_000.0
    if (rounded == round(rounded)) {
        return rounded.toLong().toString()
    }
    val raw = rounded.toString()
    return if (raw.contains('E') || raw.contains('e')) {
        raw.replace('.', ',')
    } else {
        raw.trimEnd('0').trimEnd('.').replace('.', ',')
    }
}
