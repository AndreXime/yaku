package com.yaku.app.settings

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class BackupRepositoryTest {
    private class FakeHubVisibilityStore(hidden: Set<String> = emptySet()) : HubVisibilityStore {
        private val hiddenKeys = hidden.toMutableSet()

        override fun isVisible(key: String): Boolean = key !in hiddenKeys

        override fun setVisible(key: String, visible: Boolean) {
            if (visible) hiddenKeys -= key else hiddenKeys += key
        }
    }

    private fun repository(store: HubVisibilityStore = FakeHubVisibilityStore()): BackupRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return BackupRepository(YakuDatabase(driver), store)
    }

    private fun sampleBackup() = YakuBackup(
        version = 1,
        exportedAt = "2026-11-26T12:00:00Z",
        expenses = listOf(
            ExpenseBackupDto(20.0, "2026-11-01", "Mercado", "Expense"),
            ExpenseBackupDto(100.0, "2026-11-02", "Salário", "Income"),
        ),
        catalog = listOf(
            CatalogBackupDto("Duna", "Filme", "WantTo", rating = null),
        ),
        checklist = listOf(
            ChecklistBackupDto("Ler capítulo", done = false),
            ChecklistBackupDto("Enviar prova", done = true),
        ),
    )

    @Test
    fun replaceClearsAndLoads() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.replaceWith(
            sampleBackup().copy(
                expenses = listOf(
                    ExpenseBackupDto(5.0, "2026-11-26", "Bonde", "Expense"),
                ),
                catalog = emptyList(),
                checklist = emptyList(),
            ),
        )
        val exported = repository.exportBackup()
        assertEquals(1, exported.expenses.size)
        assertEquals(0, exported.catalog.size)
        assertEquals(0, exported.checklist.size)
        assertEquals(5.0, exported.expenses.single().amount)
    }

    @Test
    fun mergeAppends() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.mergeWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(4, exported.expenses.size)
        assertEquals(2, exported.catalog.size)
        assertEquals(4, exported.checklist.size)
    }

    @Test
    fun workoutsAndNotesSurviveExportAndImport() {
        val source = repository()
        val backup = sampleBackup().copy(
            quickNotes = listOf(QuickNoteBackupDto("Lista", "Pão e leite", 1_000L)),
            workoutPlans = listOf(
                WorkoutPlanBackupDto(
                    name = "Treino A",
                    exercises = listOf(
                        WorkoutExerciseBackupDto("Supino", sets = 3, reps = 10, loadKg = 40.0),
                        WorkoutExerciseBackupDto("Remada", sets = 4, reps = 8, loadKg = 32.5),
                    ),
                    finishedAtEpochMillis = listOf(2_000L, 3_000L),
                ),
            ),
        )
        source.mergeWith(backup)
        val exported = source.exportBackup()

        assertEquals(backup.quickNotes, exported.quickNotes)
        assertEquals(backup.workoutPlans, exported.workoutPlans)

        val target = repository()
        target.replaceWith(exported)
        assertEquals(backup.workoutPlans, target.exportBackup().workoutPlans)
    }

    @Test
    fun performedSetsSurviveRoundTripAndLegacyDatesStillLoad() {
        val backup = sampleBackup().copy(
            workoutPlans = listOf(
                WorkoutPlanBackupDto(
                    name = "Treino A",
                    exercises = listOf(WorkoutExerciseBackupDto("Supino", 3, 10, 40.0)),
                    finishedAtEpochMillis = listOf(1_000L),
                    detailedSessions = listOf(
                        WorkoutSessionBackupDto(
                            finishedAtEpochMillis = 2_000L,
                            sets = listOf(PerformedSetBackupDto("Supino", 1, 9, 42.5)),
                        ),
                    ),
                ),
            ),
        )
        val source = repository()
        source.replaceWith(backup)
        val exported = source.exportBackup()
        assertEquals(backup.workoutPlans, exported.workoutPlans)

        val target = repository()
        target.replaceWith(decodeBackup(encodeBackup(exported)))
        assertEquals(backup.workoutPlans, target.exportBackup().workoutPlans)
    }

    @Test
    fun expenseAmountsRoundTripWithoutDrift() {
        val repository = repository()
        repository.replaceWith(
            sampleBackup().copy(
                expenses = listOf(
                    ExpenseBackupDto(12.34, "2026-11-01", "Mercado", "Expense"),
                    ExpenseBackupDto(19.99, "2026-11-02", "Lanche", "Expense"),
                ),
            ),
        )
        assertEquals(listOf(19.99, 12.34), repository.exportBackup().expenses.map { it.amount })
    }

    @Test
    fun alarmsCalendarNotesAndHubPreferencesSurviveRoundTrip() {
        val source = repository(FakeHubVisibilityStore(hidden = setOf("pdf", "qrcode")))
        val backup = sampleBackup().copy(
            alarms = listOf(
                AlarmBackupDto("Acordar", 6, 30, "weekdays", vibrate = true, enabled = true),
                AlarmBackupDto("Remédio", 21, 0, "daily", vibrate = false, enabled = false),
            ),
            calendarNotes = listOf(
                CalendarNoteBackupDto("Dentista", "2026-12-10", "once", allDay = false, hour = 14, minute = 30),
                CalendarNoteBackupDto("Aniversário", "2026-12-25", "yearly"),
            ),
        )
        source.mergeWith(backup)
        val exported = source.exportBackup()

        assertEquals(backup.alarms.sortedBy { it.hour }, exported.alarms)
        assertEquals(backup.calendarNotes, exported.calendarNotes)
        assertEquals(listOf("qrcode", "pdf").sorted(), exported.hiddenHubKeys.orEmpty().sorted())

        val targetStore = FakeHubVisibilityStore()
        val target = repository(targetStore)
        target.replaceWith(exported)
        val restored = target.exportBackup()
        assertEquals(exported.alarms, restored.alarms)
        assertEquals(exported.calendarNotes, restored.calendarNotes)
        assertEquals(false, targetStore.isVisible("pdf"))
        assertEquals(true, targetStore.isVisible("expenses"))
    }

    @Test
    fun replaceKeepsHubPreferencesWhenBackupHasNone() {
        val store = FakeHubVisibilityStore(hidden = setOf("pdf"))
        val repository = repository(store)
        repository.replaceWith(sampleBackup())
        assertEquals(false, store.isVisible("pdf"))
    }

    @Test
    fun replaceClearsAlarmsAndCalendarNotes() {
        val repository = repository()
        repository.mergeWith(
            sampleBackup().copy(
                alarms = listOf(AlarmBackupDto("Acordar", 6, 30, "daily")),
                calendarNotes = listOf(CalendarNoteBackupDto("Dentista", "2026-12-10", "once")),
            ),
        )
        repository.replaceWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(0, exported.alarms.size)
        assertEquals(0, exported.calendarNotes.size)
    }

    @Test
    fun replaceClearsWorkoutsAndNotes() {
        val repository = repository()
        repository.mergeWith(
            sampleBackup().copy(
                quickNotes = listOf(QuickNoteBackupDto("Nota", "Texto", 1_000L)),
                workoutPlans = listOf(WorkoutPlanBackupDto("Treino B")),
            ),
        )
        repository.replaceWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(0, exported.quickNotes.size)
        assertEquals(0, exported.workoutPlans.size)
    }
}
