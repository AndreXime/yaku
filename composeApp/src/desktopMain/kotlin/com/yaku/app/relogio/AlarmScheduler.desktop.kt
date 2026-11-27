package com.yaku.app.relogio

actual object AlarmScheduler {
    actual fun schedule(alarm: AlarmItem) = Unit

    actual fun cancel(alarmId: Long) = Unit

    actual fun rescheduleAll(alarms: List<AlarmItem>) = Unit

    actual fun requestNotificationPermissionIfNeeded() = Unit

    actual fun canScheduleExactAlarms(): Boolean = false

    actual fun openExactAlarmSettings() = Unit
}