package com.everyday.app.platform

import android.content.Context

object AndroidAppContext {
    lateinit var context: Context
        private set

    fun install(appContext: Context) {
        context = appContext.applicationContext
    }
}
