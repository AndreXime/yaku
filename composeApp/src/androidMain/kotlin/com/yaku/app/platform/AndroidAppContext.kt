package com.yaku.app.platform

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

    fun currentActivity(): ComponentActivity? = activityRef?.get()

    fun requireActivity(): ComponentActivity =
        currentActivity()
            ?: error("Activity do Yaku não está disponível para o picker")
}
