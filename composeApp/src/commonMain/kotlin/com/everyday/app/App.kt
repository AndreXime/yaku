package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.everyday.app.navigation.AppTab
import com.everyday.app.theme.EverydayTheme
import com.everyday.app.ui.ExploreTab
import com.everyday.app.ui.HomeTab
import com.everyday.app.ui.ProfileTab

@Composable
fun App(modifier: Modifier = Modifier) {
    EverydayTheme {
        var selectedTab by remember { mutableStateOf(AppTab.Home) }
        Surface(modifier = modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                when (selectedTab) {
                    AppTab.Home -> HomeTab(modifier = contentModifier)
                    AppTab.Explore -> ExploreTab(modifier = contentModifier)
                    AppTab.Profile -> ProfileTab(modifier = contentModifier)
                }
            }
        }
    }
}

private val AppTab.icon: ImageVector
    get() = when (this) {
        AppTab.Home -> Icons.Filled.Home
        AppTab.Explore -> Icons.Filled.Search
        AppTab.Profile -> Icons.Filled.Person
    }
