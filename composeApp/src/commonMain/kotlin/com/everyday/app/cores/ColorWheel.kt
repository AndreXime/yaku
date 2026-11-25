package com.everyday.app.cores

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ColorWheelPanel(
    hex: String,
    onHexChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val rgb = parseHex(hex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsv = rgbToHsv(rgb)
    var harmony by remember { mutableStateOf(ColorHarmony.Analogous) }
    var hexInput by remember(hex) { mutableStateOf(hex) }
    var harmonyExpanded by remember { mutableStateOf(false) }

    val palette = remember(hex, harmony) {
        harmonyColors(rgbToHsl(rgb), harmony).map { rgbToHex(hslToRgb(it)) }
    }

    fun publishHsv(h: Float, s: Float, v: Float = hsv.v.coerceIn(0.35f, 1f)) {
        onHexChange(
            rgbToHex(
                hsvToRgb(
                    HsvColor(
                        h = h.coerceIn(0f, 360f),
                        s = s.coerceIn(0f, 1f),
                        v = v.coerceIn(0f, 1f),
                    ),
                ),
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ColorWheelCanvas(
                    hue = hsv.h,
                    saturation = hsv.s,
                    harmonyHues = palette.map { rgbToHsv(parseHex(it)!!).h },
                    onPick = { h, s -> publishHsv(h, s) },
                    modifier = Modifier.size(220.dp),
                )
                Row(
                    modifier = Modifier.width(220.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(hex.toComposeColor())
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { value ->
                            hexInput = value
                            parseHex(value)?.let { onHexChange(rgbToHex(it)) }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Hex") },
                    )
                    IconButton(onClick = { clipboard.setText(AnnotatedString(hex)) }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar")
                    }
                }
                OutlinedButton(
                    onClick = {
                        publishHsv(
                            h = Random.nextFloat() * 360f,
                            s = 0.45f + Random.nextFloat() * 0.5f,
                            v = 0.55f + Random.nextFloat() * 0.4f,
                        )
                    },
                    modifier = Modifier.width(220.dp),
                ) {
                    Text("Paleta aleatória")
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(palette.joinToString(", ")))
                    },
                    modifier = Modifier.width(220.dp),
                ) {
                    Text("Exportar cores")
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HarmonyDropdown(
                    selected = harmony,
                    expanded = harmonyExpanded,
                    onExpandedChange = { harmonyExpanded = it },
                    onSelect = {
                        harmony = it
                        harmonyExpanded = false
                    },
                )
                palette.forEach { swatchHex ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(swatchHex.toComposeColor())
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .clickableNoIndication { onHexChange(swatchHex) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = swatchHex.removePrefix("#"),
                            style = MaterialTheme.typography.titleMedium,
                            color = contrastingLabel(swatchHex),
                        )
                    }
                }
            }
        }

        Text("Harmonias", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorHarmony.entries.forEach { type ->
                val colors = harmonyColors(rgbToHsl(rgb), type).map { rgbToHex(hslToRgb(it)) }
                HarmonyStrip(
                    title = type.wheelLabel(),
                    colors = colors,
                    activeHex = hex,
                    onSelect = onHexChange,
                    selected = harmony == type,
                    onSelectHarmony = { harmony = type },
                )
            }
        }
    }
}

@Composable
private fun ColorWheelCanvas(
    hue: Float,
    saturation: Float,
    harmonyHues: List<Float>,
    onPick: (hue: Float, saturation: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hueStops = remember {
        listOf(
            0.00f to Color(0xFFFF0000),
            0.17f to Color(0xFFFFFF00),
            0.33f to Color(0xFF00FF00),
            0.50f to Color(0xFF00FFFF),
            0.67f to Color(0xFF0000FF),
            0.83f to Color(0xFFFF00FF),
            1.00f to Color(0xFFFF0000),
        )
    }

    fun pickFromOffset(offset: Offset, size: Float) {
        val center = size / 2f
        val dx = offset.x - center
        val dy = offset.y - center
        val radius = center * 0.92f
        val distance = hypot(dx, dy)
        if (distance > radius * 1.05f) return
        val sat = (distance / radius).coerceIn(0f, 1f)
        var degrees = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        if (degrees < 0f) degrees += 360f
        onPick(degrees, sat)
    }

    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures { pickFromOffset(it, size.width.toFloat()) }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    pickFromOffset(change.position, size.width.toFloat())
                }
            },
    ) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val wheelRadius = radius * 0.92f

        drawCircle(
            brush = Brush.sweepGradient(colorStops = hueStops.toTypedArray(), center = center),
            radius = wheelRadius,
            center = center,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.Transparent),
                center = center,
                radius = wheelRadius,
            ),
            radius = wheelRadius,
            center = center,
        )

        val primaryIndex = harmonyHues.indices.minByOrNull { index ->
            hueDistance(harmonyHues[index], hue)
        } ?: 0

        harmonyHues.forEachIndexed { index, markerHue ->
            val markerSat = saturation.coerceIn(0.08f, 1f)
            val rad = markerHue * (PI.toFloat() / 180f)
            val dist = wheelRadius * markerSat
            val position = Offset(
                x = center.x + cos(rad) * dist,
                y = center.y + sin(rad) * dist,
            )
            val markerRadius = if (index == primaryIndex) 10.dp.toPx() else 7.dp.toPx()
            val fill = hsvToRgb(
                HsvColor(markerHue.coerceIn(0f, 360f), markerSat, 1f),
            ).toComposeColor()
            drawCircle(color = Color.White, radius = markerRadius + 2.dp.toPx(), center = position)
            drawCircle(color = fill, radius = markerRadius, center = position)
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = markerRadius,
                center = position,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HarmonyDropdown(
    selected: ColorHarmony,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (ColorHarmony) -> Unit,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selected.wheelLabel(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Harmonia") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            ColorHarmony.entries.forEach { value ->
                DropdownMenuItem(
                    text = { Text(value.wheelLabel()) },
                    onClick = { onSelect(value) },
                )
            }
        }
    }
}

@Composable
private fun HarmonyStrip(
    title: String,
    colors: List<String>,
    activeHex: String,
    onSelect: (String) -> Unit,
    selected: Boolean,
    onSelectHarmony: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = selected,
                onClick = onSelectHarmony,
                label = { Text(title) },
            )
            Text(
                text = "${colors.size} cores",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp)),
        ) {
            colors.forEach { colorHex ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(colorHex.toComposeColor())
                        .clickableNoIndication { onSelect(colorHex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (colorHex.equals(activeHex, ignoreCase = true)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.7f)),
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.pointerInput(onClick) {
            detectTapGestures { onClick() }
        },
    )

private fun ColorHarmony.wheelLabel(): String = when (this) {
    ColorHarmony.Complementary -> "Complementar"
    ColorHarmony.Analogous -> "Análoga"
    ColorHarmony.SplitComplementary -> "Split"
    ColorHarmony.Triad -> "Tríade"
    ColorHarmony.Tetradic -> "Tetrádica"
    ColorHarmony.Square -> "Quadrada"
}

private fun hueDistance(a: Float, b: Float): Float {
    val diff = kotlin.math.abs(a - b) % 360f
    return min(diff, 360f - diff)
}

private fun contrastingLabel(hex: String): Color {
    val rgb = parseHex(hex) ?: return Color.White
    val luminance = (0.299f * rgb.r + 0.587f * rgb.g + 0.114f * rgb.b) / 255f
    return if (luminance > 0.55f) Color(0xFF1A1C1B) else Color.White
}
