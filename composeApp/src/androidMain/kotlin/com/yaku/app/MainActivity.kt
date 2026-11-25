package com.yaku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase
import com.yaku.app.platform.AndroidAppContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidAppContext.install(applicationContext)
        enableEdgeToEdge()
        setContent {
            val database = remember {
                createDatabase(DriverFactory(applicationContext))
            }
            App(database = database)
        }
    }

    override fun onStart() {
        super.onStart()
        AndroidAppContext.attachActivity(this)
    }

    override fun onStop() {
        AndroidAppContext.detachActivity(this)
        super.onStop()
    }
}
