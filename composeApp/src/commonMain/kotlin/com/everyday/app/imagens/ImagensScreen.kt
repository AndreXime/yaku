package com.everyday.app.imagens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everyday.app.ui.QuietCard
import com.everyday.app.ui.VerticalScrollContainer
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImagensScreen(modifier: Modifier = Modifier) {
    var images by remember { mutableStateOf<List<PickedImage>>(emptyList()) }
    var quality by remember { mutableIntStateOf(ImageOptionDefaults.qualityPercent) }
    var maxWidth by remember { mutableStateOf(ImageOptionDefaults.maxWidth) }
    var format by remember { mutableStateOf(ImageOptionDefaults.format) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var outcomes by remember { mutableStateOf<List<ProcessOutcome>>(emptyList()) }
    val scope = rememberCoroutineScope()

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        QuietCard {
            Text("Arquivos", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = {
                    scope.launch {
                        images = ImageToolkit.pickImages()
                        outcomes = emptyList()
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Escolher imagens")
            }
            if (images.isEmpty()) {
                Text(
                    text = "Nenhuma imagem selecionada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                images.forEach { image ->
                    Text(
                        text = "${image.displayName} · ${formatByteSize(image.byteSize)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(
                    onClick = {
                        images = emptyList()
                        outcomes = emptyList()
                        progress = null
                    },
                    enabled = !busy,
                ) {
                    Text("Limpar")
                }
            }
        }

        QuietCard {
            Text("Qualidade", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (quality == 100) "Original (100%)" else "$quality%",
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = quality.toFloat(),
                onValueChange = { quality = it.roundToInt() },
                valueRange = 0f..100f,
                enabled = !busy,
            )
            Text(
                text = "PNG ignora a qualidade (sempre lossless).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        QuietCard {
            Text("Largura máxima", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MaxWidth.entries.forEach { option ->
                    FilterChip(
                        selected = maxWidth == option,
                        onClick = { maxWidth = option },
                        enabled = !busy,
                        label = { Text(option.label()) },
                    )
                }
            }
        }

        QuietCard {
            Text("Formato", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutputFormat.entries.forEach { option ->
                    FilterChip(
                        selected = format == option,
                        onClick = { format = option },
                        enabled = !busy,
                        label = { Text(option.label()) },
                    )
                }
            }
        }

        QuietCard {
            val qualityLabel = if (quality == 100) "Original" else "$quality%"
            Text(
                text = "${images.size} imagem(ns) · ${format.label()} · ${maxWidth.label()} · $qualityLabel",
                style = MaterialTheme.typography.bodyMedium,
            )
            progress?.let { (done, total) ->
                Text(
                    text = "Processando $done de $total…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = {
                    scope.launch {
                        busy = true
                        outcomes = emptyList()
                        progress = 0 to images.size
                        outcomes = ImageToolkit.processAndSave(
                            images = images,
                            request = ProcessRequest(
                                qualityPercent = coerceQuality(quality),
                                maxWidth = maxWidth,
                                format = format,
                            ),
                            onProgress = { done, total ->
                                scope.launch { progress = done to total }
                            },
                        )
                        busy = false
                        progress = null
                    }
                },
                enabled = images.isNotEmpty() && !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(if (busy) "Processando…" else "Processar")
            }
        }

        if (outcomes.isNotEmpty()) {
            QuietCard {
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
