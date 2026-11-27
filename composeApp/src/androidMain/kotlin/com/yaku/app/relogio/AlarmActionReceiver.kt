package com.yaku.app.relogio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val alarmId = intent?.getLongExtra(AlarmIntents.ExtraAlarmId, -1L) ?: return
        if (alarmId < 0L) return
        when (intent.action) {
            AlarmIntents.ActionDismiss -> AlarmActions.dismiss(context, alarmId)
            AlarmIntents.ActionSnooze -> AlarmActions.snooze(context, alarmId)
        }
    }
}
