package com.yaku.app.settings

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatUtcDateTime
import com.yaku.app.platform.localIsoDate
import kotlinx.datetime.TimeZone

class BackupRepository(
    private val db: YakuDatabase,
    private val hubVisibility: HubVisibilityStore = PlatformHubVisibilityStore,
) {
    fun exportBackup(): YakuBackup {
        val expenses = db.yakuQueries.selectAllExpenses().executeAsList().map { row ->
            ExpenseBackupDto(
                amount = row.amount,
                dateIso = row.entry_date,
                category = row.category,
                type = row.entry_type,
            )
        }
        val catalog = db.yakuQueries.selectAllCatalog().executeAsList().map { row ->
            CatalogBackupDto(
                title = row.title,
                category = row.media_type,
                status = row.status,
                rating = row.rating?.toInt(),
            )
        }
        val checklist = db.yakuQueries.selectAllChecklist().executeAsList().map { row ->
            ChecklistBackupDto(
                body = row.body,
                done = row.done != 0L,
            )
        }
        val quickNotes = db.yakuQueries.selectAllQuickNotes().executeAsList().map { row ->
            QuickNoteBackupDto(
                title = row.title,
                body = row.body,
                updatedAtEpochMillis = row.updated_at,
            )
        }
        val sessionsByPlan = db.yakuQueries.selectAllWorkoutSessions().executeAsList()
            .groupBy({ it.plan_id }, { it.finished_at })
        val workoutPlans = db.yakuQueries.selectAllWorkoutPlans().executeAsList().map { plan ->
            WorkoutPlanBackupDto(
                name = plan.name,
                exercises = db.yakuQueries.selectExercisesByPlan(plan.id).executeAsList().map { exercise ->
                    WorkoutExerciseBackupDto(
                        name = exercise.name,
                        sets = exercise.sets.toInt(),
                        reps = exercise.reps.toInt(),
                        loadKg = exercise.load_kg,
                    )
                },
                finishedAtEpochMillis = sessionsByPlan[plan.id].orEmpty(),
            )
        }
        val alarms = db.yakuQueries.selectAllAlarms().executeAsList().map { row ->
            AlarmBackupDto(
                name = row.name,
                hour = row.hour.toInt(),
                minute = row.minute.toInt(),
                repeatMode = row.repeat_mode,
                vibrate = row.vibrate != 0L,
                enabled = row.enabled != 0L,
            )
        }
        val calendarNotes = db.yakuQueries.selectAllCalendarNotes().executeAsList().map { row ->
            CalendarNoteBackupDto(
                title = row.title,
                anchorDateIso = row.anchor_date,
                recurrence = row.recurrence,
                allDay = row.all_day != 0L,
                hour = row.hour.toInt(),
                minute = row.minute.toInt(),
                notify = row.notify != 0L,
            )
        }
        return YakuBackup(
            version = 1,
            exportedAt = formatUtcDateTime(epochNowMillis()),
            expenses = expenses,
            catalog = catalog,
            checklist = checklist,
            quickNotes = quickNotes,
            workoutPlans = workoutPlans,
            alarms = alarms,
            calendarNotes = calendarNotes,
            hiddenHubKeys = toggleableHubKeys.filterNot(hubVisibility::isVisible),
        )
    }

    fun replaceWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            db.yakuQueries.deleteAllExpenses()
            db.yakuQueries.deleteAllCatalog()
            db.yakuQueries.deleteAllChecklist()
            db.yakuQueries.deleteAllQuickNotes()
            db.yakuQueries.deleteAllWorkoutSessions()
            db.yakuQueries.deleteAllWorkoutExercises()
            db.yakuQueries.deleteAllWorkoutPlans()
            db.yakuQueries.deleteAllAlarms()
            db.yakuQueries.deleteAllCalendarNotes()
            insertAll(backup)
        }
        backup.hiddenHubKeys?.let { hidden ->
            toggleableHubKeys.forEach { key -> hubVisibility.setVisible(key, key !in hidden) }
        }
    }

    fun mergeWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            insertAll(backup)
        }
    }

    private fun insertAll(backup: YakuBackup) {
        backup.expenses.forEach { item ->
            db.yakuQueries.insertExpense(
                amount = item.amount,
                entry_date = item.dateIso,
                category = item.category,
                entry_type = item.type,
            )
        }
        backup.catalog.forEach { item ->
            db.yakuQueries.insertCatalog(
                title = item.title,
                media_type = item.category,
                status = item.status,
                rating = item.rating?.toLong(),
            )
        }
        backup.checklist.forEach { item ->
            db.yakuQueries.insertChecklistFull(
                body = item.body,
                done = if (item.done) 1 else 0,
            )
        }
        backup.quickNotes.forEach { item ->
            db.yakuQueries.insertQuickNote(
                title = item.title,
                body = item.body,
                updated_at = item.updatedAtEpochMillis,
            )
        }
        backup.alarms.forEach { item ->
            db.yakuQueries.insertAlarm(
                name = item.name.trim().ifBlank { "Alarme" },
                hour = item.hour.toLong(),
                minute = item.minute.toLong(),
                repeat_mode = item.repeatMode,
                vibrate = if (item.vibrate) 1L else 0L,
                enabled = if (item.enabled) 1L else 0L,
            )
        }
        backup.calendarNotes.forEach { item ->
            db.yakuQueries.insertCalendarNote(
                title = item.title,
                anchor_date = item.anchorDateIso,
                recurrence = item.recurrence,
                all_day = if (item.allDay) 1L else 0L,
                hour = item.hour.toLong(),
                minute = item.minute.toLong(),
                notify = if (item.notify) 1L else 0L,
            )
        }
        backup.workoutPlans.forEach { plan ->
            db.yakuQueries.insertWorkoutPlan(name = plan.name)
            val planId = db.yakuQueries.selectLastInsertRowId().executeAsOne()
            plan.exercises.forEachIndexed { position, exercise ->
                db.yakuQueries.insertWorkoutExercise(
                    plan_id = planId,
                    name = exercise.name,
                    sets = exercise.sets.toLong(),
                    reps = exercise.reps.toLong(),
                    load_kg = exercise.loadKg,
                    position = position.toLong(),
                )
            }
            plan.finishedAtEpochMillis.forEach { finishedAt ->
                db.yakuQueries.insertWorkoutSession(plan_id = planId, finished_at = finishedAt)
            }
        }
    }
}

fun suggestedBackupFileName(
    epochMillis: Long = epochNowMillis(),
    zone: TimeZone = TimeZone.currentSystemDefault(),
): String = "yaku-backup-${localIsoDate(epochMillis, zone)}.json"
