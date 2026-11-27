package com.yaku.app.relogio

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuBackground
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuSumi
import com.yaku.app.theme.YakuTheme
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val alarmId = intent.getLongExtra(AlarmIntents.ExtraAlarmId, -1L)
        val name = intent.getStringExtra(AlarmIntents.ExtraAlarmName).orEmpty().ifBlank { "Alarme" }

        setContent {
            YakuTheme {
                val title by remember { mutableStateOf(name) }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(YakuBackground)
                        .safeDrawingPadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = YakuInk,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Alarme tocando",
                        style = MaterialTheme.typography.bodyLarge,
                        color = YakuSumi,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    WashiPrimaryButton(
                        text = "Desligar",
                        onClick = {
                            if (alarmId >= 0L) {
                                AlarmActions.dismiss(this@AlarmRingingActivity, alarmId)
                            }
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WashiTextButton(
                        text = "Soneca (+$AlarmSnoozeMinutes min)",
                        onClick = {
                            if (alarmId >= 0L) {
                                AlarmActions.snooze(this@AlarmRingingActivity, alarmId)
                            }
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        lacquer = false,
                    )
                }
            }
        }
    }
}
