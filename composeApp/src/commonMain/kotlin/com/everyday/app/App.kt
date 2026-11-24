package com.everyday.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.everyday.app.catalog.CatalogScreen
import com.everyday.app.converter.ConverterScreen
import com.everyday.app.data.EverydayDatabase
import com.everyday.app.expenses.ExpensesScreen
import com.everyday.app.hub.HomeScreen
import com.everyday.app.navigation.EverydayScreen
import com.everyday.app.passwords.PasswordsScreen
import com.everyday.app.profile.ProfileScreen
import com.everyday.app.theme.EverydayTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    database: EverydayDatabase,
    modifier: Modifier = Modifier,
) {
    EverydayTheme {
        var screen: EverydayScreen by remember { mutableStateOf(EverydayScreen.Home) }
        Surface(modifier = modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(screen.title) },
                        navigationIcon = {
                            if (screen !is EverydayScreen.Home) {
                                IconButton(onClick = { screen = EverydayScreen.Home }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Voltar",
                                    )
                                }
                            }
                        },
                    )
                },
            ) { innerPadding ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                when (screen) {
                    EverydayScreen.Home -> HomeScreen(
                        onOpen = { screen = it },
                        modifier = contentModifier,
                    )
                    EverydayScreen.Expenses -> ExpensesScreen(
                        database = database,
                        modifier = contentModifier,
                    )
                    EverydayScreen.Catalog -> CatalogScreen(
                        database = database,
                        modifier = contentModifier,
                    )
                    EverydayScreen.Passwords -> PasswordsScreen(modifier = contentModifier)
                    EverydayScreen.Converter -> ConverterScreen(modifier = contentModifier)
                    EverydayScreen.Profile -> ProfileScreen(modifier = contentModifier)
                }
            }
        }
    }
}
