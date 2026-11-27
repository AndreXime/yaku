package com.yaku.app.relogio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AlarmIntents.ActionFire) return
        val alarmId = intent.getLongExtra(AlarmIntents.ExtraAlarmId, -1L)
        if (alarmId < 0L) return
        val name = intent.getStringExtra(AlarmIntents.ExtraAlarmName).orEmpty()
        val vibrate = intent.getBooleanExtra(AlarmIntents.ExtraVibrate, true)
        val snooze = intent.getBooleanExtra(AlarmIntents.ExtraSnooze, false)

        val serviceIntent = Intent(context, AlarmRingingService::class.java).apply {
            putExtra(AlarmIntents.ExtraAlarmId, alarmId)
            putExtra(AlarmIntents.ExtraAlarmName, name)
            putExtra(AlarmIntents.ExtraVibrate, vibrate)
            putExtra(AlarmIntents.ExtraSnooze, snooze)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
