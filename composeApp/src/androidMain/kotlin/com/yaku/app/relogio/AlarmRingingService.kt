package com.yaku.app.relogio

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.yaku.app.platform.AndroidAppContext

class AlarmRingingService : Service() {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var alarmId: Long = -1L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AndroidAppContext.install(applicationContext)
        alarmId = intent?.getLongExtra(AlarmIntents.ExtraAlarmId, -1L) ?: -1L
        val name = intent?.getStringExtra(AlarmIntents.ExtraAlarmName).orEmpty().ifBlank { "Alarme" }
        val vibrate = intent?.getBooleanExtra(AlarmIntents.ExtraVibrate, true) ?: true

        val notification = buildNotification(alarmId, name)
        ServiceCompat.startForeground(
            this,
            AlarmIntents.ServiceNotificationId,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            },
        )

        startSound()
        if (vibrate) startVibration()

        val activityIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
            putExtra(AlarmIntents.ExtraAlarmId, alarmId)
            putExtra(AlarmIntents.ExtraAlarmName, name)
        }
        startActivity(activityIntent)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopSound()
        stopVibration()
        super.onDestroy()
    }

    private fun buildNotification(alarmId: Long, name: String): Notification {
        val fullScreen = PendingIntent.getActivity(
            this,
            AlarmIntents.requestCode(alarmId, snooze = false) xor 0x22222222,
            Intent(this, AlarmRingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AlarmIntents.ExtraAlarmId, alarmId)
                putExtra(AlarmIntents.ExtraAlarmName, name)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val dismiss = PendingIntent.getBroadcast(
            this,
            AlarmIntents.requestCode(alarmId, snooze = false) xor 0x33333333,
            Intent(this, AlarmActionReceiver::class.java).apply {
                action = AlarmIntents.ActionDismiss
                putExtra(AlarmIntents.ExtraAlarmId, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            this,
            AlarmIntents.requestCode(alarmId, snooze = false) xor 0x44444444,
            Intent(this, AlarmActionReceiver::class.java).apply {
                action = AlarmIntents.ActionSnooze
                putExtra(AlarmIntents.ExtraAlarmId, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, AlarmIntents.NotificationChannelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(name)
            .setContentText("Alarme tocando")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreen)
            .setFullScreenIntent(fullScreen, true)
            .addAction(0, "Desligar", dismiss)
            .addAction(0, "Soneca +$AlarmSnoozeMinutes min", snooze)
            .build()
    }

    private fun startSound() {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ringtone = RingtoneManager.getRingtone(applicationContext, uri)?.also { tone ->
            tone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                tone.isLooping = true
            }
            tone.play()
        }
    }

    private fun stopSound() {
        runCatching { ringtone?.stop() }
        ringtone = null
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
        val pattern = longArrayOf(0, 800, 400, 800, 400)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun stopVibration() {
        runCatching { vibrator?.cancel() }
        vibrator = null
    }
}
