package com.yaku.app.relogio

expect object AlarmScheduler {
    fun schedule(alarm: AlarmItem)

    fun cancel(alarmId: Long)

    fun rescheduleAll(alarms: List<AlarmItem>)

    fun requestNotificationPermissionIfNeeded()

    fun canScheduleExactAlarms(): Boolean

    fun openExactAlarmSettings()
}
