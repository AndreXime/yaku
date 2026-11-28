package com.yaku.app.calendario

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase
import com.yaku.app.platform.AndroidAppContext

class NoteBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        AndroidAppContext.install(context.applicationContext)
        val notes = NoteRepository(createDatabase(DriverFactory(context.applicationContext)))
            .listNotifying()
        NoteScheduler.rescheduleAll(notes)
    }
}
