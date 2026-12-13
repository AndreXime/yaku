package com.yaku.app.calculadora

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.contas.InvestmentSection
import com.yaku.app.contas.PercentageSection
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.theme.YakuOnLacquer
import com.yaku.app.theme.YakuSumi
import com.yaku.app.theme.YakuSurface
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader

private val KeypadMaxWidth = 360.dp
private val KeyHeight = 52.dp

private enum class CalculatorTool {
    Basic,
    Scientific,
    Percentage,
    Investment,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var tool by remember { mutableStateOf(CalculatorTool.Basic) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WashiSheetHeader(
            title = "Calculadora",
            subtitle = "Básica, científica, porcentagem e juros",
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WashiFilterChip(
                selected = tool == CalculatorTool.Basic,
                onClick = { tool = CalculatorTool.Basic },
                label = "Básica",
            )
            WashiFilterChip(
                selected = tool == CalculatorTool.Scientific,
                onClick = { tool = CalculatorTool.Scientific },
                label = "Científica",
            )
            WashiFilterChip(
                selected = tool == CalculatorTool.Percentage,
                onClick = { tool = CalculatorTool.Percentage },
                label = "Porcentagem",
            )
            WashiFilterChip(
                selected = tool == CalculatorTool.Investment,
                onClick = { tool = CalculatorTool.Investment },
                label = "Juros",
            )
        }
        WashiHairline()
        when (tool) {
            CalculatorTool.Basic, CalculatorTool.Scientific -> CalculatorKeypad(
                scientificOpen = tool == CalculatorTool.Scientific,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            CalculatorTool.Percentage -> VerticalScrollContainer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                PercentageSection()
            }
            CalculatorTool.Investment -> VerticalScrollContainer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                InvestmentSection()
            }
        }
    }
}

@Composable
private fun CalculatorKeypad(
    scientificOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    val engine = remember { CalculatorEngine() }
    var state by remember { mutableStateOf(engine.snapshot()) }
    val historyState = rememberLazyListState()

    LaunchedEffect(state.history.size) {
        if (state.history.isNotEmpty()) {
            historyState.animateScrollToItem(state.history.lastIndex)
        }
    }

    fun press(key: CalculatorKey) {
        state = engine.input(key)
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.history.isNotEmpty()) {
            LazyColumn(
                state = historyState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(state.history) { entry ->
                    Text(
                        text = "${entry.expression} = ${entry.result}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = YakuSumi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                state = engine.loadResult(entry.result)
                            }
                            .padding(vertical = 4.dp),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            WashiHairline()
        }

        Text(
            text = state.display,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = if (state.error != null) YakuLacquer else YakuInk,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = KeypadMaxWidth)
                .align(Alignment.CenterHorizontally),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = KeypadMaxWidth)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(
                visible = scientificOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyRow(
                        keys = listOf(
                            "sin" to CalculatorKey.Sin,
                            "cos" to CalculatorKey.Cos,
                            "tan" to CalculatorKey.Tan,
                            "√" to CalculatorKey.Sqrt,
                        ),
                        onPress = ::press,
                        accent = KeyAccent.Muted,
                    )
                    KeyRow(
                        keys = listOf(
                            "x²" to CalculatorKey.Square,
                            "xʸ" to CalculatorKey.Power,
                            "ln" to CalculatorKey.Ln,
                            "log" to CalculatorKey.Log,
                        ),
                        onPress = ::press,
                        accent = KeyAccent.Muted,
                    )
                    KeyRow(
                        keys = listOf(
                            "π" to CalculatorKey.Pi,
                            "e" to CalculatorKey.E,
                            "(" to CalculatorKey.OpenParen,
                            ")" to CalculatorKey.CloseParen,
                            "1/x" to CalculatorKey.Reciprocal,
                        ),
                        onPress = ::press,
                        accent = KeyAccent.Muted,
                    )
                }
            }

            KeyRow(
                keys = listOf(
                    "C" to CalculatorKey.Clear,
                    "⌫" to CalculatorKey.Backspace,
                    "%" to CalculatorKey.Percent,
                    "÷" to CalculatorKey.Divide,
                ),
                onPress = ::press,
                accent = KeyAccent.Operator,
            )
            KeyRow(
                keys = listOf(
                    "7" to CalculatorKey.Digit7,
                    "8" to CalculatorKey.Digit8,
                    "9" to CalculatorKey.Digit9,
                    "×" to CalculatorKey.Multiply,
                ),
                onPress = ::press,
                accentFor = { label ->
                    if (label == "×") KeyAccent.Operator else KeyAccent.Number
                },
            )
            KeyRow(
                keys = listOf(
                    "4" to CalculatorKey.Digit4,
                    "5" to CalculatorKey.Digit5,
                    "6" to CalculatorKey.Digit6,
                    "−" to CalculatorKey.Subtract,
                ),
                onPress = ::press,
                accentFor = { label ->
                    if (label == "−") KeyAccent.Operator else KeyAccent.Number
                },
            )
            KeyRow(
                keys = listOf(
                    "1" to CalculatorKey.Digit1,
                    "2" to CalculatorKey.Digit2,
                    "3" to CalculatorKey.Digit3,
                    "+" to CalculatorKey.Add,
                ),
                onPress = ::press,
                accentFor = { label ->
                    if (label == "+") KeyAccent.Operator else KeyAccent.Number
                },
            )
            KeyRow(
                keys = listOf(
                    "±" to CalculatorKey.Negate,
                    "0" to CalculatorKey.Digit0,
                    "," to CalculatorKey.Decimal,
                    "=" to CalculatorKey.Equals,
                ),
                onPress = ::press,
                accentFor = { label ->
                    when (label) {
                        "=" -> KeyAccent.Equals
                        "0", "," -> KeyAccent.Number
                        else -> KeyAccent.Operator
                    }
                },
            )
        }
    }
}

private enum class KeyAccent {
    Number,
    Operator,
    Equals,
    Muted,
}

@Composable
private fun KeyRow(
    keys: List<Pair<String, CalculatorKey>>,
    onPress: (CalculatorKey) -> Unit,
    modifier: Modifier = Modifier,
    accent: KeyAccent = KeyAccent.Number,
    accentFor: ((String) -> KeyAccent)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        keys.forEach { (label, key) ->
            CalcKey(
                label = label,
                accent = accentFor?.invoke(label) ?: accent,
                onClick = { onPress(key) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    accent: KeyAccent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val container = when (accent) {
        KeyAccent.Number -> YakuSurface
        KeyAccent.Operator -> YakuInk.copy(alpha = 0.08f)
        KeyAccent.Equals -> YakuLacquer
        KeyAccent.Muted -> YakuInk.copy(alpha = 0.05f)
    }
    val content = when (accent) {
        KeyAccent.Equals -> YakuOnLacquer
        KeyAccent.Operator -> YakuLacquer
        else -> YakuInk
    }
    Surface(
        modifier = modifier
            .height(KeyHeight)
            .graphicsLayer {
                val scale = if (pressed) 0.96f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(10.dp),
        color = container,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = content,
            )
        }
    }
}
