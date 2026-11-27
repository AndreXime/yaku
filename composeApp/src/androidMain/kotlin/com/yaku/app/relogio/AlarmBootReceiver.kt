package com.yaku.app.relogio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yaku.app.platform.AndroidAppContext

class AlarmBootReceiver : BroadcastReceiver() {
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
        val enabled = alarmRepository(context).listEnabled()
        AlarmScheduler.rescheduleAll(enabled)
    }
}
