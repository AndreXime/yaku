package com.yaku.app.calendario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.datas.DatasCalculator
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.rememberQuery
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

private enum class CalendarioTool {
    Month,
    Calculate,
}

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
    val notesQuery = rememberQuery(emptyList()) { noteRepository.list() }
    val notes = notesQuery.value
    var loadError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CalendarNote?>(null) }
    var creating by remember { mutableStateOf(false) }
    var tool by remember { mutableStateOf(CalendarioTool.Month) }

    fun refreshNotes() {
        notesQuery.refresh()
        scope.launch {
            val notifying = withContext(Dispatchers.IO) { noteRepository.listNotifying() }
            NoteScheduler.rescheduleAll(notifying)
        }
    }

    fun reloadYear(year: Int) {
        scope.launch {
            loading = true
            loadError = null
            val loaded = withContext(Dispatchers.IO) {
                val result = holidayRepository.ensureYear(year)
                YearLoad(
                    events = holidayRepository.eventsForYear(year),
                    failedWithoutCache = result.isFailure && !holidayRepository.hasCache(year),
                )
            }
            yearEvents = loaded.events
            if (loaded.failedWithoutCache) {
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
        indexEventsByDate(yearEvents, notes, visibleYear, visibleMonth)
    }
    val selectedIso = formatLocalDate(selected)

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Calendário",
            subtitle = "Feriados, anotações e cálculo de datas",
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WashiFilterChip(
                selected = tool == CalendarioTool.Month,
                onClick = { tool = CalendarioTool.Month },
                label = "Mês",
            )
            WashiFilterChip(
                selected = tool == CalendarioTool.Calculate,
                onClick = { tool = CalendarioTool.Calculate },
                label = "Calcular",
            )
        }

        if (tool == CalendarioTool.Calculate) {
            DatasCalculator()
        } else {
        MonthNavigation(
            monthLabel = monthTitlePt(visibleYear, visibleMonth),
            onPrevious = {
                if (visibleMonth == 1) {
                    visibleMonth = 12
                    visibleYear -= 1
                } else {
                    visibleMonth -= 1
                }
            },
            onNext = {
                if (visibleMonth == 12) {
                    visibleMonth = 1
                    visibleYear += 1
                } else {
                    visibleMonth += 1
                }
            },
            onToday = {
                visibleYear = today.year
                visibleMonth = today.month.number
                selected = today
            },
        )

        if (loading) {
            Text("Carregando feriados…", color = YakuSumi)
        }
        loadError?.let {
            Text(it, color = YakuLacquer, style = MaterialTheme.typography.bodyMedium)
        }

        MonthGrid(
            cells = cells,
            selected = selected,
            today = today,
            eventsByDate = eventsByDate,
            onSelect = { selected = it },
        )

        CalendarLegend()
        WashiHairline()

        Text(
            text = "Dia ${selected.day.toString().padStart(2, '0')}/" +
                "${selected.month.number.toString().padStart(2, '0')}/${selected.year}",
            style = MaterialTheme.typography.titleMedium,
        )

        DayEventList(
            events = eventsByDate[selectedIso].orEmpty(),
            onEditNote = { noteId ->
                creating = false
                editing = notes.firstOrNull { it.id == noteId }
            },
        )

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
            CalendarNoteEditor(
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
}

private class YearLoad(
    val events: List<CalendarDayEvent>,
    val failedWithoutCache: Boolean,
)

private fun indexEventsByDate(
    yearEvents: List<CalendarDayEvent>,
    notes: List<CalendarNote>,
    year: Int,
    month: Int,
): Map<String, List<CalendarDayEvent>> {
    val map = mutableMapOf<String, MutableList<CalendarDayEvent>>()
    yearEvents.forEach { event ->
        map.getOrPut(event.dateIso) { mutableListOf() }.add(event)
    }
    val monthStart = LocalDate(year, month, 1)
    val monthEnd = monthStart.plus(1, DateTimeUnit.MONTH).plus(-1, DateTimeUnit.DAY)
    var cursor = monthStart
    while (cursor <= monthEnd) {
        val iso = formatLocalDate(cursor)
        notesOccurringOn(notes, cursor).forEach { note ->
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
    return map
}
