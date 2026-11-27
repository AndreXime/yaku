package com.yaku.app.relogio

import android.content.Context
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase

internal fun alarmRepository(context: Context): AlarmRepository =
    AlarmRepository(createDatabase(DriverFactory(context.applicationContext)))
