package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.everyday.app.theme.EverydayTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    EverydayTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            Text(text = "Everyday")
        }
    }
}
