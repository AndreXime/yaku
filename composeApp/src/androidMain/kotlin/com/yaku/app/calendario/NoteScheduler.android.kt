package com.yaku.app.calendario

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yaku.app.MainActivity
import com.yaku.app.platform.AndroidAppContext

actual object NoteScheduler {
    actual fun schedule(note: CalendarNote) {
        if (!note.notify) {
            cancel(note.id)
            return
        }
        val triggerAt = nextNoteTriggerEpochMillis(note) ?: run {
            cancel(note.id)
            return
        }
        val context = AndroidAppContext.context
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val operation = pendingIntent(context, note)
        val show = PendingIntent.getActivity(
            context,
            note.id.toInt() xor 0x55AA55AA,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, show), operation)
    }

    actual fun cancel(noteId: Long) {
        val context = AndroidAppContext.context
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(
            PendingIntent.getBroadcast(
                context,
                requestCode(noteId),
                Intent(context, NoteAlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
    }

    actual fun rescheduleAll(notes: List<CalendarNote>) {
        notes.filter { it.notify }.forEach { schedule(it) }
    }

    actual fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val context = AndroidAppContext.context
        if (
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val activity = AndroidAppContext.currentActivity() ?: return
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            1201,
        )
    }

    private fun pendingIntent(context: Context, note: CalendarNote): PendingIntent {
        val intent = Intent(context, NoteAlarmReceiver::class.java).apply {
            action = NoteIntents.ActionFire
            putExtra(NoteIntents.ExtraNoteId, note.id)
            putExtra(NoteIntents.ExtraTitle, note.title)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(note.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun requestCode(noteId: Long): Int = noteId.toInt() xor 0x0CA11E

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                NoteIntents.ChannelId,
                "Calendário",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Lembretes de anotações do calendário"
            },
        )
    }
}

internal object NoteIntents {
    const val ActionFire = "com.yaku.app.calendario.ACTION_FIRE"
    const val ExtraNoteId = "note_id"
    const val ExtraTitle = "note_title"
    const val ChannelId = "yaku_calendar_notes"
    const val NotificationIdBase = 52000
}
