package com.yaku.app.settings

import com.yaku.app.calendario.NoteRepository
import com.yaku.app.calendario.NoteScheduler
import com.yaku.app.data.YakuDatabase
import com.yaku.app.relogio.AlarmRepository
import com.yaku.app.relogio.AlarmScheduler

class ScheduledReminderIds(
    val alarmIds: List<Long>,
    val noteIds: List<Long>,
)

fun scheduledReminderIds(db: YakuDatabase): ScheduledReminderIds =
    ScheduledReminderIds(
        alarmIds = AlarmRepository(db).list().map { it.id },
        noteIds = NoteRepository(db).list().map { it.id },
    )

fun resyncReminders(db: YakuDatabase, previous: ScheduledReminderIds) {
    previous.alarmIds.forEach(AlarmScheduler::cancel)
    previous.noteIds.forEach(NoteScheduler::cancel)
    AlarmScheduler.rescheduleAll(AlarmRepository(db).listEnabled())
    NoteScheduler.rescheduleAll(NoteRepository(db).listNotifying())
}
