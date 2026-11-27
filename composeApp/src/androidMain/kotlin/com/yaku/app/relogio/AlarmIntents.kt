package com.yaku.app.relogio

internal object AlarmIntents {
    const val ActionFire = "com.yaku.app.relogio.ACTION_FIRE"
    const val ActionDismiss = "com.yaku.app.relogio.ACTION_DISMISS"
    const val ActionSnooze = "com.yaku.app.relogio.ACTION_SNOOZE"

    const val ExtraAlarmId = "alarm_id"
    const val ExtraAlarmName = "alarm_name"
    const val ExtraVibrate = "alarm_vibrate"
    const val ExtraSnooze = "alarm_snooze"

    const val NotificationChannelId = "yaku_alarms"
    const val NotificationIdBase = 41000
    const val ServiceNotificationId = 41999

    fun requestCode(alarmId: Long, snooze: Boolean): Int {
        val base = alarmId.toInt() xor if (snooze) 0x5A5A5A5A else 0
        return base
    }
}
