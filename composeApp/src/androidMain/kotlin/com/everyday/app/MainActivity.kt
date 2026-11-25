package com.everyday.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.everyday.app.data.DriverFactory
import com.everyday.app.data.createDatabase
import com.everyday.app.platform.AndroidAppContext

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
