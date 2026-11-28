package com.yaku.app.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuHairline
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.theme.YakuSumi
import com.yaku.app.theme.YakuSurface
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

private val ColorOptional = Color(0xFF8B6914)
private val ColorCommemorative = Color(0xFF4A6FA5)
private val ColorNote = Color(0xFF2F6B4F)

@OptIn(ExperimentalTime::class, ExperimentalLayoutApi::class)
@Composable
fun CalendarioScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val holidayClient = remember { HolidayClient() }
    val holidayRepository = remember(database) { HolidayRepository(database, holidayClient) }
    val noteRepository = remember(database) { NoteRepository(database) }
    val scope = rememberCoroutineScope()

    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }
    var visibleYear by remember { mutableStateOf(today.year) }
    var visibleMonth by remember { mutableStateOf(today.month.number) }
    var selected by remember { mutableStateOf(today) }
    var yearEvents by remember { mutableStateOf<List<CalendarDayEvent>>(emptyList()) }
    var notes by remember { mutableStateOf(noteRepository.list()) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CalendarNote?>(null) }
    var creating by remember { mutableStateOf(false) }

    fun refreshNotes() {
        notes = noteRepository.list()
        NoteScheduler.rescheduleAll(noteRepository.listNotifying())
    }

    fun reloadYear(year: Int) {
        scope.launch {
            loading = true
            loadError = null
            val result = withContext(Dispatchers.Default) {
                holidayRepository.ensureYear(year)
            }
            yearEvents = holidayRepository.eventsForYear(year)
            if (result.isFailure && !holidayRepository.hasCache(year)) {
                loadError = "Não deu para carregar feriados. Tente de novo com internet."
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        NoteScheduler.requestNotificationPermissionIfNeeded()
        refreshNotes()
    }

    LaunchedEffect(visibleYear) {
        reloadYear(visibleYear)
    }

    val cells = remember(visibleYear, visibleMonth) { monthCells(visibleYear, visibleMonth) }
    val eventsByDate = remember(yearEvents, notes, visibleYear, visibleMonth) {
        val map = mutableMapOf<String, MutableList<CalendarDayEvent>>()
        yearEvents.forEach { event ->
            map.getOrPut(event.dateIso) { mutableListOf() }.add(event)
        }
        val monthStart = LocalDate(visibleYear, visibleMonth, 1)
        val monthEnd = monthStart.plus(1, DateTimeUnit.MONTH).plus(-1, DateTimeUnit.DAY)
        var cursor = monthStart
        while (cursor <= monthEnd) {
            notesOccurringOn(notes, cursor).forEach { note ->
                val iso = formatLocalDate(cursor)
                map.getOrPut(iso) { mutableListOf() }.add(
                    CalendarDayEvent(
                        dateIso = iso,
                        name = note.title,
                        type = CalendarEventType.Note,
                        noteId = note.id,
                    ),
                )
            }
            cursor = cursor.plus(1, DateTimeUnit.DAY)
        }
        map
    }

    val selectedIso = formatLocalDate(selected)
    val selectedEvents = eventsByDate[selectedIso].orEmpty()

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Calendário",
            subtitle = "Feriados, datas e anotações",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WashiTextButton(
                text = "Anterior",
                onClick = {
                    if (visibleMonth == 1) {
                        visibleMonth = 12
                        visibleYear -= 1
                    } else {
                        visibleMonth -= 1
                    }
                },
                lacquer = false,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = monthTitlePt(visibleYear, visibleMonth),
                    style = MaterialTheme.typography.titleLarge,
                    color = YakuInk,
                )
                WashiTextButton(
                    text = "Hoje",
                    onClick = {
                        visibleYear = today.year
                        visibleMonth = today.month.number
                        selected = today
                    },
                    lacquer = true,
                )
            }
            WashiTextButton(
                text = "Próximo",
                onClick = {
                    if (visibleMonth == 12) {
                        visibleMonth = 1
                        visibleYear += 1
                    } else {
                        visibleMonth += 1
                    }
                },
                lacquer = false,
            )
        }

        if (loading) {
            Text("Carregando feriados…", color = YakuSumi)
        }
        loadError?.let {
            Text(it, color = YakuLacquer, style = MaterialTheme.typography.bodyMedium)
        }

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
                        val date = cell.date
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (date != null && date == selected) {
                                        Modifier.border(1.5.dp, YakuLacquer, RoundedCornerShape(8.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable(enabled = date != null) {
                                    if (date != null) selected = date
                                }
                                .padding(2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (date != null) {
                                val iso = formatLocalDate(date)
                                val types = eventsByDate[iso].orEmpty().map { it.type }.toSet()
                                val marker = eventColorTypePriority(types)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = date.day.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            date == today -> YakuLacquer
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
                    }
                }
            }
        }

        LegendRow()
        WashiHairline()

        Text(
            text = "Dia ${selected.day.toString().padStart(2, '0')}/" +
                "${selected.month.number.toString().padStart(2, '0')}/${selected.year}",
            style = MaterialTheme.typography.titleMedium,
        )

        if (selectedEvents.isEmpty()) {
            Text("Nada neste dia.", color = YakuSumi)
        } else {
            selectedEvents.forEach { event ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colorForType(event.type)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = typeLabel(event.type),
                            style = MaterialTheme.typography.bodySmall,
                            color = YakuSumi,
                        )
                    }
                    if (event.noteId != null) {
                        WashiTextButton(
                            text = "Editar",
                            onClick = {
                                creating = false
                                editing = notes.firstOrNull { it.id == event.noteId }
                            },
                            lacquer = false,
                        )
                    }
                }
            }
        }

        WashiPrimaryButton(
            text = "Nova anotação",
            onClick = {
                creating = true
                editing = CalendarNote(
                    title = "",
                    anchorDateIso = selectedIso,
                    recurrence = NoteRecurrence.Once,
                    allDay = true,
                    hour = AllDayNotifyHour,
                    minute = AllDayNotifyMinute,
                    notify = true,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        val draft = editing
        if (draft != null) {
            WashiHairline()
            NoteEditor(
                draft = draft,
                onDraftChange = { editing = it },
                onSave = { saved ->
                    if (creating || saved.id == 0L) {
                        val id = noteRepository.insert(saved)
                        val withId = saved.copy(id = id)
                        if (withId.notify) NoteScheduler.schedule(withId)
                    } else {
                        noteRepository.update(saved)
                        if (saved.notify) NoteScheduler.schedule(saved) else NoteScheduler.cancel(saved.id)
                    }
                    creating = false
                    editing = null
                    refreshNotes()
                },
                onCancel = {
                    creating = false
                    editing = null
                },
                onDelete = if (!creating && draft.id != 0L) {
                    {
                        NoteScheduler.cancel(draft.id)
                        noteRepository.delete(draft.id)
                        creating = false
                        editing = null
                        refreshNotes()
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun LegendRow() {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteEditor(
    draft: CalendarNote,
    onDraftChange: (CalendarNote) -> Unit,
    onSave: (CalendarNote) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    var hourInput by remember(draft.id) { mutableStateOf(draft.hour.toString()) }
    var minuteInput by remember(draft.id) {
        mutableStateOf(draft.minute.toString().padStart(2, '0'))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(YakuSurface)
            .border(1.dp, YakuHairline, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Anotação", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onDraftChange(draft.copy(title = it.take(80))) },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text("Recorrência", style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NoteRecurrence.entries.forEach { mode ->
                WashiFilterChip(
                    selected = draft.recurrence == mode,
                    label = mode.label,
                    onClick = { onDraftChange(draft.copy(recurrence = mode)) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dia todo")
            Switch(
                checked = draft.allDay,
                onCheckedChange = { onDraftChange(draft.copy(allDay = it)) },
            )
        }
        if (!draft.allDay) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hourInput,
                    onValueChange = {
                        hourInput = it.filter(Char::isDigit).take(2)
                        val hour = hourInput.toIntOrNull()?.coerceIn(0, 23) ?: draft.hour
                        onDraftChange(draft.copy(hour = hour))
                    },
                    label = { Text("Hora") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = minuteInput,
                    onValueChange = {
                        minuteInput = it.filter(Char::isDigit).take(2)
                        val minute = minuteInput.toIntOrNull()?.coerceIn(0, 59) ?: draft.minute
                        onDraftChange(draft.copy(minute = minute))
                    },
                    label = { Text("Min") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
        } else {
            Text(
                text = "Notificação às ${AllDayNotifyHour.toString().padStart(2, '0')}:" +
                    AllDayNotifyMinute.toString().padStart(2, '0'),
                style = MaterialTheme.typography.bodySmall,
                color = YakuSumi,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Notificar")
            Switch(
                checked = draft.notify,
                onCheckedChange = { onDraftChange(draft.copy(notify = it)) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = "Salvar",
                onClick = {
                    val hour = if (draft.allDay) {
                        AllDayNotifyHour
                    } else {
                        hourInput.toIntOrNull()?.coerceIn(0, 23) ?: draft.hour
                    }
                    val minute = if (draft.allDay) {
                        AllDayNotifyMinute
                    } else {
                        minuteInput.toIntOrNull()?.coerceIn(0, 59) ?: draft.minute
                    }
                    onSave(draft.copy(hour = hour, minute = minute))
                },
                modifier = Modifier.weight(1f),
            )
            WashiTextButton(
                text = "Cancelar",
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                lacquer = false,
            )
        }
        if (onDelete != null) {
            WashiTextButton(
                text = "Excluir",
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                lacquer = true,
            )
        }
    }
}

private fun colorForType(type: CalendarEventType): Color =
    when (type) {
        CalendarEventType.National -> YakuLacquer
        CalendarEventType.Optional -> ColorOptional
        CalendarEventType.Commemorative -> ColorCommemorative
        CalendarEventType.Note -> ColorNote
    }

private fun typeLabel(type: CalendarEventType): String =
    when (type) {
        CalendarEventType.National -> "Feriado nacional"
        CalendarEventType.Optional -> "Ponto facultativo"
        CalendarEventType.Commemorative -> "Data comemorativa"
        CalendarEventType.Note -> "Anotação"
    }
