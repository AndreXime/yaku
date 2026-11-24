package com.everyday.app.cores

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.everyday.app.ui.QuietCard
import kotlin.math.roundToInt

@Composable
fun CoresScreen(modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<CoresCategory?>(null) }
    var currentHex by remember { mutableStateOf(loadColorHex()) }

    fun updateColor(hex: String) {
        val normalized = parseHex(hex)?.let { rgbToHex(it) } ?: return
        currentHex = normalized
        saveColorHex(normalized)
    }

    when (val category = selected) {
        null -> CoresHub(onOpen = { selected = it }, modifier = modifier)
        else -> CoresDetail(
            category = category,
            currentHex = currentHex,
            onColorChange = ::updateColor,
            onBack = { selected = null },
            modifier = modifier,
        )
    }
}

@Composable
private fun CoresHub(
    onOpen: (CoresCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useGrid = maxWidth >= 840.dp
        if (useGrid) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(CoresCategory.entries) { category ->
                    CategoryCard(category = category, onOpen = onOpen)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(CoresCategory.entries) { category ->
                    CategoryCard(category = category, onOpen = onOpen)
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: CoresCategory,
    onOpen: (CoresCategory) -> Unit,
) {
    QuietCard(onClick = { onOpen(category) }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CoresDetail(
    category: CoresCategory,
    currentHex: String,
    onColorChange: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Text("Categorias")
        }
        Text(text = category.title, style = MaterialTheme.typography.headlineSmall)
        when (category) {
            CoresCategory.Picker -> PickerSection(
                currentHex = currentHex,
                onColorChange = onColorChange,
                modifier = Modifier.weight(1f),
            )
            CoresCategory.Wheel -> WheelSection(
                currentHex = currentHex,
                onColorChange = onColorChange,
                modifier = Modifier.weight(1f),
            )
            CoresCategory.Chart -> ChartSection(
                onColorChange = onColorChange,
                modifier = Modifier.weight(1f),
            )
            CoresCategory.Names -> NamesSection(
                onColorChange = onColorChange,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerSection(
    currentHex: String,
    onColorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val rgb = parseHex(currentHex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsl = rgbToHsl(rgb)
    var hexInput by remember(currentHex) { mutableStateOf(currentHex) }
    var rInput by remember(currentHex) { mutableStateOf(rgb.r.toString()) }
    var gInput by remember(currentHex) { mutableStateOf(rgb.g.toString()) }
    var bInput by remember(currentHex) { mutableStateOf(rgb.b.toString()) }
    var hInput by remember(currentHex) { mutableStateOf(hsl.h.roundToInt().toString()) }
    var sInput by remember(currentHex) { mutableStateOf((hsl.s * 100f).roundToInt().toString()) }
    var lInput by remember(currentHex) { mutableStateOf((hsl.l * 100f).roundToInt().toString()) }
    var harmony by remember { mutableStateOf(ColorHarmony.Complementary) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuietCard {
            ColorPreview(hex = currentHex)
            OutlinedTextField(
                value = hexInput,
                onValueChange = { value ->
                    hexInput = value
                    parseHex(value)?.let { onColorChange(rgbToHex(it)) }
                },
                label = { Text("Hex") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RgbField("R", rInput, Modifier.weight(1f)) {
                    rInput = it
                    applyRgbInputs(it, gInput, bInput, onColorChange)
                }
                RgbField("G", gInput, Modifier.weight(1f)) {
                    gInput = it
                    applyRgbInputs(rInput, it, bInput, onColorChange)
                }
                RgbField("B", bInput, Modifier.weight(1f)) {
                    bInput = it
                    applyRgbInputs(rInput, gInput, it, onColorChange)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RgbField("H", hInput, Modifier.weight(1f)) {
                    hInput = it
                    applyHslInputs(it, sInput, lInput, onColorChange)
                }
                RgbField("S%", sInput, Modifier.weight(1f)) {
                    sInput = it
                    applyHslInputs(hInput, it, lInput, onColorChange)
                }
                RgbField("L%", lInput, Modifier.weight(1f)) {
                    lInput = it
                    applyHslInputs(hInput, sInput, it, onColorChange)
                }
            }
        }

        QuietCard {
            Text("Harmonia", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ColorHarmony.entries.forEach { value ->
                    FilterChip(
                        selected = harmony == value,
                        onClick = { harmony = value },
                        label = { Text(value.label()) },
                    )
                }
            }
            SwatchRow(
                colors = harmonyColors(hsl, harmony).map { rgbToHex(hslToRgb(it)) },
                onSelect = onColorChange,
            )
        }

        QuietCard {
            Text("Tints", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = tints(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
            Text("Shades", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = shades(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
            Text("Tones", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = tones(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
        }

        QuietCard {
            Text("Estilos", style = MaterialTheme.typography.titleMedium)
            Text(
                text = cssBlock(currentHex),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { clipboard.setText(AnnotatedString(cssBlock(currentHex))) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Copiar CSS / SCSS / HTML")
            }
        }
    }
}

@Composable
private fun WheelSection(
    currentHex: String,
    onColorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rgb = parseHex(currentHex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsl = rgbToHsl(rgb)
    var hue by remember(currentHex) { mutableFloatStateOf(hsl.h) }
    var sat by remember(currentHex) { mutableFloatStateOf(hsl.s) }
    var light by remember(currentHex) { mutableFloatStateOf(hsl.l) }

    fun publish(h: Float, s: Float, l: Float) {
        val next = HslColor(
            h = h.coerceIn(0f, 360f),
            s = s.coerceIn(0f, 1f),
            l = l.coerceIn(0f, 1f),
        )
        onColorChange(rgbToHex(hslToRgb(next)))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuietCard {
            ColorPreview(hex = currentHex)
            Text("Matiz ${hue.roundToInt()}°")
            Slider(
                value = hue,
                onValueChange = {
                    hue = it
                    publish(it, sat, light)
                },
                valueRange = 0f..360f,
            )
            Text("Saturação ${(sat * 100f).roundToInt()}%")
            Slider(
                value = sat,
                onValueChange = {
                    sat = it
                    publish(hue, it, light)
                },
                valueRange = 0f..1f,
            )
            Text("Luminosidade ${(light * 100f).roundToInt()}%")
            Slider(
                value = light,
                onValueChange = {
                    light = it
                    publish(hue, sat, it)
                },
                valueRange = 0f..1f,
            )
            Text("Harmonia análoga", style = MaterialTheme.typography.titleMedium)
            SwatchRow(
                colors = harmonyColors(
                    HslColor(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), light.coerceIn(0f, 1f)),
                    ColorHarmony.Analogous,
                ).map { rgbToHex(hslToRgb(it)) },
                onSelect = onColorChange,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChartSection(
    onColorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var family by remember { mutableStateOf(PaletteFamily.Tailwind) }
    val swatches = remember(family) { swatchesFor(family) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PaletteFamily.entries.forEach { value ->
                FilterChip(
                    selected = family == value,
                    onClick = { family = value },
                    label = { Text(value.title) },
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 88.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(swatches, key = { "${it.name}-${it.hex}" }) { swatch ->
                SwatchTile(
                    name = swatch.name,
                    hex = swatch.hex,
                    onClick = {
                        onColorChange(swatch.hex)
                        clipboard.setText(AnnotatedString(swatch.hex))
                    },
                )
            }
        }
    }
}

@Composable
private fun NamesSection(
    onColorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var query by remember { mutableStateOf("") }
    val groups = remember(query) { filterHtmlColorGroups(query) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar nome ou hex") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            groups.forEach { group ->
                item(key = "header-${group.title}") {
                    Text(text = group.title, style = MaterialTheme.typography.titleMedium)
                }
                items(group.colors, key = { "${group.title}-${it.name}" }) { swatch ->
                    QuietCard(
                        onClick = {
                            onColorChange(swatch.hex)
                            clipboard.setText(AnnotatedString(swatch.hex))
                        },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(swatch.hex.toComposeColor())
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                            )
                            Column {
                                Text(swatch.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    swatch.hex,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPreview(hex: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(hex.toComposeColor())
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwatchRow(
    colors: List<String>,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        colors.forEach { hex ->
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(hex.toComposeColor())
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .clickable { onSelect(hex) },
            )
        }
    }
}

@Composable
private fun SwatchTile(
    name: String,
    hex: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(hex.toComposeColor()),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
        Text(
            text = hex,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun RgbField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
    )
}

private fun applyRgbInputs(
    rText: String,
    gText: String,
    bText: String,
    onColorChange: (String) -> Unit,
) {
    val r = rText.toIntOrNull() ?: return
    val g = gText.toIntOrNull() ?: return
    val b = bText.toIntOrNull() ?: return
    if (r !in 0..255 || g !in 0..255 || b !in 0..255) return
    onColorChange(rgbToHex(RgbColor(r, g, b)))
}

private fun applyHslInputs(
    hText: String,
    sText: String,
    lText: String,
    onColorChange: (String) -> Unit,
) {
    val h = hText.toFloatOrNull() ?: return
    val s = sText.toFloatOrNull() ?: return
    val l = lText.toFloatOrNull() ?: return
    if (h !in 0f..360f || s !in 0f..100f || l !in 0f..100f) return
    onColorChange(
        rgbToHex(
            hslToRgb(
                HslColor(
                    h = h,
                    s = (s / 100f).coerceIn(0f, 1f),
                    l = (l / 100f).coerceIn(0f, 1f),
                ),
            ),
        ),
    )
}

private fun ColorHarmony.label(): String = when (this) {
    ColorHarmony.Complementary -> "Complementar"
    ColorHarmony.Analogous -> "Análoga"
    ColorHarmony.Triad -> "Tríade"
    ColorHarmony.Tetradic -> "Tetrádica"
}

private fun String.toComposeColor(): Color {
    val rgb = parseHex(this) ?: return Color.Gray
    return Color(red = rgb.r, green = rgb.g, blue = rgb.b)
}
