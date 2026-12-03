package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader

private enum class RelogioMode {
    Alarm,
    Stopwatch,
    Countdown,
}

expect fun relogioSupportsAlarms(): Boolean

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RelogioScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val supportsAlarms = relogioSupportsAlarms()
    var mode by remember {
        mutableStateOf(if (supportsAlarms) RelogioMode.Alarm else RelogioMode.Stopwatch)
    }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Relógio",
            subtitle = if (supportsAlarms) {
                "Alarme, cronômetro e timer"
            } else {
                "Cronômetro e timer"
            },
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (supportsAlarms) {
                WashiFilterChip(
                    selected = mode == RelogioMode.Alarm,
                    label = "Alarme",
                    onClick = { mode = RelogioMode.Alarm },
                )
            }
            WashiFilterChip(
                selected = mode == RelogioMode.Stopwatch,
                label = "Cronômetro",
                onClick = { mode = RelogioMode.Stopwatch },
            )
            WashiFilterChip(
                selected = mode == RelogioMode.Countdown,
                label = "Timer",
                onClick = { mode = RelogioMode.Countdown },
            )
        }

        WashiHairline()

        when (mode) {
            RelogioMode.Alarm -> AlarmPanel(database = database)
            RelogioMode.Stopwatch -> StopwatchPanel()
            RelogioMode.Countdown -> CountdownPanel()
        }
    }
}
