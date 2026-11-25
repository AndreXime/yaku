package com.everyday.app.platform

import android.content.Context
import androidx.activity.ComponentActivity
import java.lang.ref.WeakReference

object AndroidAppContext {
    lateinit var context: Context
        private set

    private var activityRef: WeakReference<ComponentActivity>? = null

    fun install(appContext: Context) {
        context = appContext.applicationContext
    }

    fun attachActivity(activity: ComponentActivity) {
        activityRef = WeakReference(activity)
    }

    fun detachActivity(activity: ComponentActivity) {
        if (activityRef?.get() === activity) {
            activityRef = null
        }
    }

    fun requireActivity(): ComponentActivity =
        activityRef?.get()
            ?: error("Activity do Everyday não está disponível para o picker")
}
