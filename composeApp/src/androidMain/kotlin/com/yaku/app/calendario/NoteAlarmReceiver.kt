package com.yaku.app.calendario

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.yaku.app.MainActivity
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase
import com.yaku.app.platform.AndroidAppContext

class NoteAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != NoteIntents.ActionFire) return
        AndroidAppContext.install(context.applicationContext)
        val noteId = intent.getLongExtra(NoteIntents.ExtraNoteId, -1L)
        if (noteId < 0L) return
        val title = intent.getStringExtra(NoteIntents.ExtraTitle).orEmpty().ifBlank { "Anotação" }

        val open = PendingIntent.getActivity(
            context,
            noteId.toInt() xor 0xABCDEF,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, NoteIntents.ChannelId)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(title)
            .setContentText("Lembrete do calendário")
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context)
            .notify(NoteIntents.NotificationIdBase + noteId.toInt(), notification)

        val db = createDatabase(DriverFactory(context.applicationContext))
        val repository = NoteRepository(db)
        val note = repository.get(noteId) ?: return
        if (note.notify && note.recurrence != NoteRecurrence.Once) {
            NoteScheduler.schedule(note)
        }
    }
}
