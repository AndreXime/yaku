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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.everyday.app.ui.QuietCard
import com.everyday.app.ui.VerticalLazyContainer
import com.everyday.app.ui.VerticalLazyGridContainer
import com.everyday.app.ui.VerticalScrollContainer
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
            VerticalLazyGridContainer(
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
            VerticalLazyContainer(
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
    when (category) {
        CoresCategory.Picker, CoresCategory.Wheel -> {
            VerticalScrollContainer(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Text("Categorias")
                }
                Text(text = category.title, style = MaterialTheme.typography.headlineSmall)
                if (category == CoresCategory.Picker) {
                    PickerSection(
                        currentHex = currentHex,
                        onColorChange = onColorChange,
                    )
                } else {
                    WheelSection(
                        currentHex = currentHex,
                        onColorChange = onColorChange,
                    )
                }
            }
        }
        CoresCategory.Chart, CoresCategory.Names -> {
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
                if (category == CoresCategory.Chart) {
                    ChartSection(
                        onColorChange = onColorChange,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    NamesSection(
                        onColorChange = onColorChange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerSection(
    currentHex: String,
    onColorChange: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val rgb = parseHex(currentHex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsl = rgbToHsl(rgb)
    var harmony by remember { mutableStateOf(ColorHarmony.Analogous) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuietCard {
            NativeColorPicker(
                hex = currentHex,
                onHexChange = onColorChange,
            )
        }

        QuietCard {
            ColorPreview(hex = currentHex)
            Text(
                text = "RGB ${rgb.r}, ${rgb.g}, ${rgb.b} · HSL ${hsl.h.roundToInt()}, ${(hsl.s * 100f).roundToInt()}, ${(hsl.l * 100f).roundToInt()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        QuietCard {
            Text("Harmonias", style = MaterialTheme.typography.titleMedium)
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
) {
    QuietCard {
        ColorWheelPanel(
            hex = currentHex,
            onHexChange = onColorChange,
        )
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
        VerticalLazyGridContainer(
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
        VerticalLazyContainer(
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
            .height(56.dp)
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

private fun ColorHarmony.label(): String = when (this) {
    ColorHarmony.Complementary -> "Complementar"
    ColorHarmony.Analogous -> "Análoga"
    ColorHarmony.SplitComplementary -> "Split"
    ColorHarmony.Triad -> "Tríade"
    ColorHarmony.Tetradic -> "Tetrádica"
    ColorHarmony.Square -> "Quadrada"
}
