package com.yaku.app.relogio

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yaku.app.platform.AndroidAppContext

actual object AlarmScheduler {
    actual fun schedule(alarm: AlarmItem) {
        if (!alarm.enabled) {
            cancel(alarm.id)
            return
        }
        val context = AndroidAppContext.context
        ensureNotificationChannel(context)
        val triggerAt = nextAlarmTriggerEpochMillis(
            hour = alarm.hour,
            minute = alarm.minute,
            repeatMode = alarm.repeatMode,
        )
        scheduleAt(
            context = context,
            alarmId = alarm.id,
            alarmName = alarm.name,
            vibrate = alarm.vibrate,
            triggerAtMillis = triggerAt,
            snooze = false,
        )
    }

    actual fun cancel(alarmId: Long) {
        val context = AndroidAppContext.context
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(firePendingIntent(context, alarmId, snooze = false))
        alarmManager.cancel(firePendingIntent(context, alarmId, snooze = true))
    }

    actual fun rescheduleAll(alarms: List<AlarmItem>) {
        alarms.filter { it.enabled }.forEach { schedule(it) }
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
            1101,
        )
    }

    actual fun canScheduleExactAlarms(): Boolean {
        val context = AndroidAppContext.context
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    actual fun openExactAlarmSettings() {
        val context = AndroidAppContext.context
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun scheduleSnooze(alarm: AlarmItem) {
        val context = AndroidAppContext.context
        ensureNotificationChannel(context)
        val triggerAt = System.currentTimeMillis() + AlarmSnoozeMinutes * 60_000L
        scheduleAt(
            context = context,
            alarmId = alarm.id,
            alarmName = alarm.name,
            vibrate = alarm.vibrate,
            triggerAtMillis = triggerAt,
            snooze = true,
        )
    }

    private fun scheduleAt(
        context: Context,
        alarmId: Long,
        alarmName: String,
        vibrate: Boolean,
        triggerAtMillis: Long,
        snooze: Boolean,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val operation = firePendingIntent(
            context = context,
            alarmId = alarmId,
            snooze = snooze,
            alarmName = alarmName,
            vibrate = vibrate,
        )
        val showIntent = PendingIntent.getActivity(
            context,
            AlarmIntents.requestCode(alarmId, snooze) xor 0x11111111,
            Intent(context, com.yaku.app.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
        alarmManager.setAlarmClock(info, operation)
    }

    private fun firePendingIntent(
        context: Context,
        alarmId: Long,
        snooze: Boolean,
        alarmName: String = "",
        vibrate: Boolean = true,
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmIntents.ActionFire
            putExtra(AlarmIntents.ExtraAlarmId, alarmId)
            putExtra(AlarmIntents.ExtraAlarmName, alarmName)
            putExtra(AlarmIntents.ExtraVibrate, vibrate)
            putExtra(AlarmIntents.ExtraSnooze, snooze)
        }
        return PendingIntent.getBroadcast(
            context,
            AlarmIntents.requestCode(alarmId, snooze),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureNotificationChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            AlarmIntents.NotificationChannelId,
            "Alarmes",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Despertadores do Yaku"
            enableVibration(true)
            setBypassDnd(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }
}
