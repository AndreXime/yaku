package com.everyday.app.cores

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private enum class PickerFormat {
    Hex,
    Rgb,
    Hsl,
}

@Composable
fun NativeColorPicker(
    hex: String,
    onHexChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val rgb = parseHex(hex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsv = rgbToHsv(rgb)
    val hsl = rgbToHsl(rgb)

    var hue by remember(hex) { mutableFloatStateOf(hsv.h) }
    var saturation by remember(hex) { mutableFloatStateOf(hsv.s) }
    var value by remember(hex) { mutableFloatStateOf(hsv.v) }
    var format by remember { mutableStateOf(PickerFormat.Hex) }
    var formatExpanded by remember { mutableStateOf(false) }
    var textValue by remember(hex, format) {
        mutableStateOf(formatValue(format, hex, rgb, hsl))
    }

    fun publish(h: Float, s: Float, v: Float) {
        val next = hsvToRgb(
            HsvColor(
                h = h.coerceIn(0f, 360f),
                s = s.coerceIn(0f, 1f),
                v = v.coerceIn(0f, 1f),
            ),
        )
        onHexChange(rgbToHex(next))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SaturationValuePanel(
            hue = hue,
            saturation = saturation,
            value = value,
            onChange = { s, v ->
                saturation = s
                value = v
                publish(hue, s, v)
            },
            modifier = Modifier.size(width = 240.dp, height = 148.dp),
        )
        HueBar(
            hue = hue,
            onHueChange = { h ->
                hue = h
                publish(h, saturation, value)
            },
            modifier = Modifier.width(240.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(hex.toComposeColor())
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            )
            OutlinedTextField(
                value = textValue,
                onValueChange = { typed ->
                    textValue = typed
                    parseFormatInput(format, typed)?.let(onHexChange)
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text(format.label()) },
            )
            IconButton(
                onClick = { clipboard.setText(AnnotatedString(hex)) },
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copiar hex",
                )
            }
            FormatDropdown(
                selected = format,
                expanded = formatExpanded,
                onExpandedChange = { formatExpanded = it },
                onSelect = {
                    format = it
                    formatExpanded = false
                    textValue = formatValue(it, hex, rgb, hsl)
                },
            )
        }
    }
}

@Composable
private fun SaturationValuePanel(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (saturation: Float, value: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val thumbSize = 14.dp
    val pureHue = hsvToRgb(HsvColor(hue.coerceIn(0f, 360f), 1f, 1f)).toComposeColor()

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        fun updateFromOffset(offset: Offset) {
            val s = (offset.x / widthPx).coerceIn(0f, 1f)
            val v = (1f - offset.y / heightPx).coerceIn(0f, 1f)
            onChange(s, v)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pureHue)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.White, Color.Transparent),
                    ),
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                    ),
                )
                .pointerInput(hue) {
                    detectTapGestures { updateFromOffset(it) }
                }
                .pointerInput(hue) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        updateFromOffset(change.position)
                    }
                },
        )

        val thumbOffsetX = with(density) {
            (saturation * widthPx).toDp() - thumbSize / 2
        }
        val thumbOffsetY = with(density) {
            ((1f - value) * heightPx).toDp() - thumbSize / 2
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetX.roundToPx(), thumbOffsetY.roundToPx()) }
                .size(thumbSize)
                .border(2.dp, Color.White, CircleShape)
                .background(Color.Transparent, CircleShape),
        )
    }
}

@Composable
private fun HueBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val rainbow = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000),
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .height(14.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp)),
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)

        fun updateFromX(x: Float) {
            onHueChange(((x / widthPx) * 360f).coerceIn(0f, 360f))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(rainbow))
                .pointerInput(Unit) {
                    detectTapGestures { updateFromX(it.x) }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    }
                },
        )

        val thumbX = with(density) {
            ((hue / 360f) * widthPx).toDp() - 8.dp
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(thumbX.roundToPx(), 0) }
                .size(16.dp)
                .border(2.dp, Color.White, CircleShape)
                .background(hsvToRgb(HsvColor(hue.coerceIn(0f, 360f), 1f, 1f)).toComposeColor(), CircleShape),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormatDropdown(
    selected: PickerFormat,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (PickerFormat) -> Unit,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = Modifier.width(108.dp),
    ) {
        OutlinedTextField(
            value = selected.label(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            PickerFormat.entries.forEach { format ->
                DropdownMenuItem(
                    text = { Text(format.label()) },
                    onClick = { onSelect(format) },
                )
            }
        }
    }
}

private fun formatValue(
    format: PickerFormat,
    hex: String,
    rgb: RgbColor,
    hsl: HslColor,
): String = when (format) {
    PickerFormat.Hex -> hex
    PickerFormat.Rgb -> "${rgb.r}, ${rgb.g}, ${rgb.b}"
    PickerFormat.Hsl -> "${hsl.h.roundToInt()}, ${(hsl.s * 100f).roundToInt()}, ${(hsl.l * 100f).roundToInt()}"
}

private fun parseFormatInput(format: PickerFormat, raw: String): String? {
    return when (format) {
        PickerFormat.Hex -> parseHex(raw)?.let(::rgbToHex)
        PickerFormat.Rgb -> {
            val parts = raw.split(",").map { it.trim() }
            if (parts.size != 3) return null
            val r = parts[0].toIntOrNull() ?: return null
            val g = parts[1].toIntOrNull() ?: return null
            val b = parts[2].toIntOrNull() ?: return null
            if (r !in 0..255 || g !in 0..255 || b !in 0..255) return null
            rgbToHex(RgbColor(r, g, b))
        }
        PickerFormat.Hsl -> {
            val parts = raw.split(",").map { it.trim() }
            if (parts.size != 3) return null
            val h = parts[0].toFloatOrNull() ?: return null
            val s = parts[1].toFloatOrNull() ?: return null
            val l = parts[2].toFloatOrNull() ?: return null
            if (h !in 0f..360f || s !in 0f..100f || l !in 0f..100f) return null
            rgbToHex(
                hslToRgb(
                    HslColor(
                        h = h,
                        s = (s / 100f).coerceIn(0f, 1f),
                        l = (l / 100f).coerceIn(0f, 1f),
                    ),
                ),
            )
        }
    }
}

private fun PickerFormat.label(): String = when (this) {
    PickerFormat.Hex -> "Hex"
    PickerFormat.Rgb -> "RGB"
    PickerFormat.Hsl -> "HSL"
}

internal fun String.toComposeColor(): Color {
    val rgb = parseHex(this) ?: return Color.Gray
    return rgb.toComposeColor()
}

internal fun RgbColor.toComposeColor(): Color =
    Color(red = r, green = g, blue = b)
