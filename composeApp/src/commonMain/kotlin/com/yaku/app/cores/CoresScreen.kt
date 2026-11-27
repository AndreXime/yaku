package com.yaku.app.cores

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yaku.app.platform.rememberCopyTextToClipboard
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.VerticalLazyGridContainer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiBackLink
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiIndexRow
import com.yaku.app.ui.WashiListRow
import com.yaku.app.ui.WashiPanel
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlin.math.roundToInt

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CoresScreen(modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<CoresCategory?>(null) }
    var currentHex by remember { mutableStateOf(loadColorHex()) }
    BackHandler(enabled = selected != null) {
        selected = null
    }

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
        val categories = CoresCategory.entries
        VerticalScrollContainer(
            modifier = Modifier.fillMaxSize(),
            contentPadding = if (useGrid) {
                PaddingValues(horizontal = 28.dp, vertical = 24.dp)
            } else {
                PaddingValues(24.dp)
            },
            verticalArrangement = Arrangement.Top,
        ) {
            if (useGrid) {
                WashiBackLink()
            } else {
                WashiSheetHeader(
                    title = "Cores",
                    subtitle = "Picker, cartelas e nomes",
                )
            }
            if (useGrid) {
                categories.chunked(2).forEach { rowCategories ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                    ) {
                        rowCategories.forEach { category ->
                            WashiIndexRow(
                                title = category.title,
                                subtitle = category.description,
                                icon = category.icon,
                                onClick = { onOpen(category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowCategories.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                categories.forEach { category ->
                    WashiIndexRow(
                        title = category.title,
                        subtitle = category.description,
                        icon = category.icon,
                        onClick = { onOpen(category) },
                    )
                }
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
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                WashiSheetHeader(
                    title = category.title,
                    subtitle = category.description,
                    backLabel = "Voltar para cores",
                    onBack = onBack,
                )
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                WashiSheetHeader(
                    title = category.title,
                    subtitle = category.description,
                    backLabel = "Voltar para cores",
                    onBack = onBack,
                )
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
    val copyText = rememberCopyTextToClipboard()
    val rgb = parseHex(currentHex) ?: parseHex(DEFAULT_COLOR_HEX)!!
    val hsl = rgbToHsl(rgb)
    var harmony by remember { mutableStateOf(ColorHarmony.Analogous) }

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        WashiPanel {
            NativeColorPicker(
                hex = currentHex,
                onHexChange = onColorChange,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ColorPreview(hex = currentHex)
            Text(
                text = "RGB ${rgb.r}, ${rgb.g}, ${rgb.b} · HSL ${hsl.h.roundToInt()}, ${(hsl.s * 100f).roundToInt()}, ${(hsl.l * 100f).roundToInt()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        WashiHairline()

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Harmonias", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ColorHarmony.entries.forEach { value ->
                    WashiFilterChip(
                        selected = harmony == value,
                        onClick = { harmony = value },
                        label = value.label(),
                    )
                }
            }
            SwatchRow(
                colors = harmonyColors(hsl, harmony).map { rgbToHex(hslToRgb(it)) },
                onSelect = onColorChange,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tints", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = tints(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
            Text("Shades", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = shades(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
            Text("Tones", style = MaterialTheme.typography.titleMedium)
            SwatchRow(colors = tones(hsl).map { rgbToHex(hslToRgb(it)) }, onSelect = onColorChange)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Estilos", style = MaterialTheme.typography.titleMedium)
            Text(
                text = cssBlock(currentHex),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WashiTextButton(
                text = "Copiar CSS / SCSS / HTML",
                onClick = { copyText(cssBlock(currentHex)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun WheelSection(
    currentHex: String,
    onColorChange: (String) -> Unit,
) {
    WashiPanel {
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
    val copyText = rememberCopyTextToClipboard()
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
                WashiFilterChip(
                    selected = family == value,
                    onClick = { family = value },
                    label = value.title,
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
                        copyText(swatch.hex)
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
    val copyText = rememberCopyTextToClipboard()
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
                    WashiListRow(
                        title = swatch.name,
                        subtitle = swatch.hex,
                        onClick = {
                            onColorChange(swatch.hex)
                            copyText(swatch.hex)
                        },
                    )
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
