package com.yaku.app.relogio

import android.content.Context
import android.content.Intent
import com.yaku.app.platform.AndroidAppContext

object AlarmActions {
    fun dismiss(context: Context, alarmId: Long) {
        AndroidAppContext.install(context.applicationContext)
        context.stopService(Intent(context, AlarmRingingService::class.java))
        val repository = alarmRepository(context)
        val alarm = repository.get(alarmId) ?: return
        when (alarm.repeatMode) {
            AlarmRepeatMode.Once -> {
                repository.setEnabled(alarmId, enabled = false)
                AlarmScheduler.cancel(alarmId)
            }
            AlarmRepeatMode.Daily, AlarmRepeatMode.Weekdays -> {
                AlarmScheduler.schedule(alarm.copy(enabled = true))
            }
        }
    }

    fun snooze(context: Context, alarmId: Long) {
        AndroidAppContext.install(context.applicationContext)
        context.stopService(Intent(context, AlarmRingingService::class.java))
        val repository = alarmRepository(context)
        val alarm = repository.get(alarmId) ?: return
        AlarmScheduler.scheduleSnooze(alarm)
        if (alarm.repeatMode != AlarmRepeatMode.Once) {
            AlarmScheduler.schedule(alarm)
        }
    }
}
