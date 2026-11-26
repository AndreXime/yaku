package com.yaku.app.datas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader

private enum class DatasSection {
    Diff,
    Shift,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatasScreen(modifier: Modifier = Modifier) {
    var section by remember { mutableStateOf(DatasSection.Diff) }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Datas",
            subtitle = "Diferença e soma de dias",
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DatasSection.entries.forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { section = item },
                    label = { Text(item.label()) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = YakuLacquer.copy(alpha = 0.16f),
                        selectedLabelColor = YakuLacquer,
                    ),
                )
            }
        }

        WashiHairline()

        when (section) {
            DatasSection.Diff -> DiffSection()
            DatasSection.Shift -> ShiftSection()
        }
    }
}

@Composable
private fun DiffSection() {
    var start by remember { mutableStateOf("2026-01-01") }
    var end by remember { mutableStateOf("2026-11-25") }
    val startDate = parseIsoDate(start)
    val endDate = parseIsoDate(end)
    val result = if (startDate != null && endDate != null) {
        val days = daysBetween(startDate, endDate)
        val abs = kotlin.math.abs(days)
        val direction = when {
            days > 0 -> "depois"
            days < 0 -> "antes"
            else -> "igual"
        }
        if (days == 0L) {
            "Mesma data (0 dias)"
        } else {
            "$abs dia(s) $direction"
        }
    } else {
        "Use datas no formato AAAA-MM-DD"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = start,
            onValueChange = { start = it },
            label = { Text("Data inicial (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = end,
            onValueChange = { end = it },
            label = { Text("Data final (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text(text = result, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ShiftSection() {
    var base by remember { mutableStateOf("2026-11-25") }
    var daysText by remember { mutableStateOf("7") }
    val baseDate = parseIsoDate(base)
    val days = daysText.toLongOrNull()
    val result = when {
        baseDate == null -> "Data inválida (AAAA-MM-DD)"
        days == null -> "Informe um número de dias (pode ser negativo)"
        else -> formatIsoDate(addDays(baseDate, days))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = base,
            onValueChange = { base = it },
            label = { Text("Data (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = daysText,
            onValueChange = { daysText = it },
            label = { Text("Dias (+/−)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text(text = "Resultado: $result", style = MaterialTheme.typography.titleMedium)
    }
}

private fun DatasSection.label(): String = when (this) {
    DatasSection.Diff -> "Diferença"
    DatasSection.Shift -> "Somar dias"
}
