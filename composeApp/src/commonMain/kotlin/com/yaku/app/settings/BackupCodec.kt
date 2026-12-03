package com.yaku.app.settings

import com.yaku.app.calendario.NoteRecurrence
import com.yaku.app.platform.isIsoDate
import com.yaku.app.relogio.AlarmRepeatMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val MaxExpenseAmount = 1.0e12

private val backupJson = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun encodeBackup(backup: YakuBackup): String =
    backupJson.encodeToString(backup)

fun decodeBackup(text: String): YakuBackup =
    backupJson.decodeFromString(YakuBackup.serializer(), text)

fun validateBackup(backup: YakuBackup): String? {
    if (backup.version < 1) return "Versão de backup inválida"
    backup.expenses.forEachIndexed { index, item ->
        if (!item.amount.isFinite() || item.amount < 0.01 || item.amount > MaxExpenseAmount) {
            return "Gasto #$index com valor inválido"
        }
        if (item.dateIso.isBlank()) return "Gasto #$index sem data"
        if (item.category.isBlank()) return "Gasto #$index sem categoria"
        if (item.type !in setOf("Income", "Expense")) return "Gasto #$index com tipo inválido"
    }
    backup.catalog.forEachIndexed { index, item ->
        if (item.title.isBlank()) return "Catálogo #$index sem título"
        if (item.category.isBlank()) return "Catálogo #$index sem tipo"
        if (item.status !in setOf("WantTo", "InProgress", "Done")) {
            return "Catálogo #$index com status inválido"
        }
        val rating = item.rating
        if (rating != null && rating !in 1..5) return "Catálogo #$index com nota inválida"
    }
    backup.checklist.forEachIndexed { index, item ->
        if (item.body.isBlank()) return "Checklist #$index sem texto"
    }
    backup.alarms.forEachIndexed { index, item ->
        if (item.hour !in 0..23 || item.minute !in 0..59) return "Alarme #$index com horário inválido"
        if (AlarmRepeatMode.entries.none { it.storage == item.repeatMode }) {
            return "Alarme #$index com repetição inválida"
        }
    }
    backup.calendarNotes.forEachIndexed { index, item ->
        if (item.title.isBlank()) return "Anotação do calendário #$index sem título"
        if (!isIsoDate(item.anchorDateIso)) return "Anotação do calendário #$index com data inválida"
        if (NoteRecurrence.entries.none { it.storage == item.recurrence }) {
            return "Anotação do calendário #$index com recorrência inválida"
        }
        if (item.hour !in 0..23 || item.minute !in 0..59) {
            return "Anotação do calendário #$index com horário inválido"
        }
    }
    backup.quickNotes.forEachIndexed { index, item ->
        if (item.title.isBlank() && item.body.isBlank()) return "Nota #$index sem conteúdo"
    }
    backup.workoutPlans.forEachIndexed { index, plan ->
        if (plan.name.isBlank()) return "Treino #$index sem nome"
        plan.exercises.forEachIndexed { exerciseIndex, exercise ->
            if (exercise.name.isBlank()) return "Treino #$index, exercício #$exerciseIndex sem nome"
            if (exercise.sets < 1 || exercise.reps < 1) {
                return "Treino #$index, exercício #$exerciseIndex com séries ou repetições inválidas"
            }
            if (exercise.loadKg < 0.0 || !exercise.loadKg.isFinite()) {
                return "Treino #$index, exercício #$exerciseIndex com carga inválida"
            }
        }
        plan.detailedSessions.forEachIndexed { sessionIndex, session ->
            session.sets.forEach { set ->
                if (set.exerciseName.isBlank() || set.setNumber < 1 || set.reps < 0) {
                    return "Treino #$index, sessão #$sessionIndex com série inválida"
                }
                if (set.loadKg < 0.0 || !set.loadKg.isFinite()) {
                    return "Treino #$index, sessão #$sessionIndex com carga inválida"
                }
            }
        }
    }
    return null
}
