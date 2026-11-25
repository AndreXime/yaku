package com.yaku.app.imagens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPanel
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImagensScreen(modifier: Modifier = Modifier) {
    var images by remember { mutableStateOf<List<PickedImage>>(emptyList()) }
    var processed by remember { mutableStateOf<List<ProcessedImage>>(emptyList()) }
    var processFailures by remember { mutableStateOf<List<ProcessResult.Failed>>(emptyList()) }
    var quality by remember { mutableIntStateOf(ImageOptionDefaults.qualityPercent) }
    var maxWidth by remember { mutableStateOf(ImageOptionDefaults.maxWidth) }
    var format by remember { mutableStateOf(ImageOptionDefaults.format) }
    var picking by remember { mutableStateOf(false) }
    var previewBusy by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var outcomes by remember { mutableStateOf<List<ProcessOutcome>>(emptyList()) }
    val scope = rememberCoroutineScope()

    val request = ProcessRequest(
        qualityPercent = coerceQuality(quality),
        maxWidth = maxWidth,
        format = format,
    )

    LaunchedEffect(images, quality, maxWidth, format) {
        outcomes = emptyList()
        processFailures = emptyList()
        if (images.isEmpty()) {
            processed = emptyList()
            previewBusy = false
            progress = null
            return@LaunchedEffect
        }
        delay(120)
        previewBusy = true
        progress = 0 to images.size
        val results = ImageToolkit.processImages(
            images = images,
            request = request,
            onProgress = { done, total -> progress = done to total },
        )
        processed = results.filterIsInstance<ProcessResult.Success>().map { it.image }
        processFailures = results.filterIsInstance<ProcessResult.Failed>()
        previewBusy = false
        progress = null
    }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        WashiSheetHeader(
            title = "Imagens",
            subtitle = "Compressão e conversão em lote",
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Arquivos", style = MaterialTheme.typography.titleMedium)
            WashiPrimaryButton(
                text = "Escolher imagens",
                onClick = {
                    scope.launch {
                        picking = true
                        outcomes = emptyList()
                        processFailures = emptyList()
                        images = ImageToolkit.pickImages()
                        picking = false
                    }
                },
                enabled = !picking && !saving,
                modifier = Modifier.fillMaxWidth(),
            )

            when {
                images.isEmpty() -> Text(
                    text = "Nenhuma imagem selecionada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                processed.isEmpty() && previewBusy -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text(
                            text = progress?.let { "Gerando preview ${it.first}/${it.second}…" }
                                ?: "Gerando preview…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                processed.isNotEmpty() -> processed.forEach { item ->
                    Text(
                        text = "${item.source.displayName} → ${item.fileName} · ${formatByteSize(item.bytes.size.toLong())}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    WashiPanel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                PreviewBlock(
                                    title = "Upload",
                                    bitmap = item.originalPreview,
                                    loading = false,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                PreviewBlock(
                                    title = "Resultado",
                                    bitmap = item.processedPreview,
                                    loading = previewBusy,
                                )
                            }
                        }
                    }
                }
            }

            if (images.isNotEmpty() && !picking && !saving) {
                WashiTextButton(
                    text = "Limpar",
                    onClick = {
                        images = emptyList()
                        processed = emptyList()
                        processFailures = emptyList()
                        outcomes = emptyList()
                        progress = null
                    },
                    lacquer = false,
                )
            }
        }

        WashiHairline()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Qualidade", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (quality == 100) "Original (100%)" else "$quality%",
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = quality.toFloat(),
                onValueChange = { quality = it.roundToInt() },
                valueRange = 0f..100f,
                enabled = !saving,
            )
            Text(
                text = "PNG ignora a qualidade (sempre lossless).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Largura máxima", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MaxWidth.entries.forEach { option ->
                    FilterChip(
                        selected = maxWidth == option,
                        onClick = { maxWidth = option },
                        enabled = !saving,
                        label = { Text(option.label()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = YakuLacquer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Formato", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutputFormat.entries.forEach { option ->
                    FilterChip(
                        selected = format == option,
                        onClick = { format = option },
                        enabled = !saving,
                        label = { Text(option.label()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = YakuLacquer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        }

        WashiHairline()

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val qualityLabel = if (quality == 100) "Original" else "$quality%"
            Text(
                text = "${images.size} imagem(ns) · ${format.label()} · ${maxWidth.label()} · $qualityLabel",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (saving) {
                progress?.let { (done, total) ->
                    Text(
                        text = "Salvando $done de $total…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            WashiPrimaryButton(
                text = if (saving) "Salvando…" else "Salvar",
                onClick = {
                    scope.launch {
                        saving = true
                        outcomes = emptyList()
                        progress = 0 to processed.size
                        outcomes = ImageToolkit.saveProcessed(
                            images = processed,
                            onProgress = { done, total -> progress = done to total },
                        )
                        saving = false
                        progress = null
                    }
                },
                enabled = processed.isNotEmpty() && !previewBusy && !saving && !picking,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (processFailures.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Falhas", style = MaterialTheme.typography.titleMedium)
                processFailures.forEach { failure ->
                    Text(
                        text = "${failure.displayName}: ${failure.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        if (outcomes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resultado", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    outcomes.forEach { outcome ->
                        when (outcome) {
                            is ProcessOutcome.Saved -> Text(
                                text = "Salvo: ${outcome.pathLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            is ProcessOutcome.Failed -> Text(
                                text = "${outcome.displayName}: ${outcome.message}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            ProcessOutcome.Cancelled -> Text(
                                text = "Cancelado",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewBlock(
    title: String,
    bitmap: ImageBitmap,
    loading: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

private fun MaxWidth.label(): String = when (this) {
    MaxWidth.Original -> "Original"
    MaxWidth.W1280 -> "1280px"
    MaxWidth.W1920 -> "1920px"
    MaxWidth.W2560 -> "2560px"
}

private fun OutputFormat.label(): String = when (this) {
    OutputFormat.Original -> "Original"
    OutputFormat.Png -> "PNG"
    OutputFormat.Jpeg -> "JPG"
    OutputFormat.Webp -> "WebP"
}

private fun formatByteSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${kb.roundToInt()} KB"
    val mb = kb / 1024.0
    return "${(mb * 10).roundToInt() / 10.0} MB"
}