package com.yaku.app.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.WashiTextButton
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

private val ColorOptional = Color(0xFF8B6914)
private val ColorCommemorative = Color(0xFF4A6FA5)
private val ColorNote = Color(0xFF2F6B4F)

@Composable
internal fun MonthNavigation(
    monthLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WashiTextButton(text = "Anterior", onClick = onPrevious, lacquer = false)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleLarge,
                color = YakuInk,
            )
            WashiTextButton(text = "Hoje", onClick = onToday, lacquer = true)
        }
        WashiTextButton(text = "Próximo", onClick = onNext, lacquer = false)
    }
}

@Composable
internal fun MonthGrid(
    cells: List<CalendarCell>,
    selected: LocalDate,
    today: LocalDate,
    eventsByDate: Map<String, List<CalendarDayEvent>>,
    onSelect: (LocalDate) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        weekdayLabelsPt().forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = YakuSumi,
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { cell ->
                    DayCell(
                        cell = cell,
                        isSelected = cell.date != null && cell.date == selected,
                        isToday = cell.date == today,
                        eventTypes = cell.date
                            ?.let { eventsByDate[formatLocalDate(it)].orEmpty().map { event -> event.type }.toSet() }
                            .orEmpty(),
                        onSelect = onSelect,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: CalendarCell,
    isSelected: Boolean,
    isToday: Boolean,
    eventTypes: Set<CalendarEventType>,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = cell.date
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (isSelected) {
                    Modifier.border(1.5.dp, YakuLacquer, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                },
            )
            .clickable(enabled = date != null) {
                if (date != null) onSelect(date)
            }
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (date == null) return@Box
        val marker = eventColorTypePriority(eventTypes)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    isToday -> YakuLacquer
                    cell.inMonth -> YakuInk
                    else -> YakuSumi.copy(alpha = 0.4f)
                },
            )
            if (marker != null) {
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colorForType(marker)),
                )
            }
        }
    }
}

@Composable
internal fun CalendarLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LegendItem("Feriado", colorForType(CalendarEventType.National))
        LegendItem("Facultativo", colorForType(CalendarEventType.Optional))
        LegendItem("Comemorativa", colorForType(CalendarEventType.Commemorative))
        LegendItem("Anotação", colorForType(CalendarEventType.Note))
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = YakuSumi)
    }
}

internal fun colorForType(type: CalendarEventType): Color =
    when (type) {
        CalendarEventType.National -> YakuLacquer
        CalendarEventType.Optional -> ColorOptional
        CalendarEventType.Commemorative -> ColorCommemorative
        CalendarEventType.Note -> ColorNote
    }
