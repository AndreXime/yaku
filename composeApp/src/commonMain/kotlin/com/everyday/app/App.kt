package com.everyday.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everyday.app.catalog.CatalogScreen
import com.everyday.app.contas.ContasScreen
import com.everyday.app.converter.ConverterScreen
import com.everyday.app.cores.CoresScreen
import com.everyday.app.data.EverydayDatabase
import com.everyday.app.expenses.ExpensesScreen
import com.everyday.app.hub.HomeScreen
import com.everyday.app.imagens.ImagensScreen
import com.everyday.app.navigation.EverydayScreen
import com.everyday.app.passwords.PasswordsScreen
import com.everyday.app.profile.ProfileScreen
import com.everyday.app.theme.EverydayTheme
import com.everyday.app.ui.EverydayMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    database: EverydayDatabase,
    modifier: Modifier = Modifier,
    titleBar: (@Composable (
        screenTitle: String,
        showBack: Boolean,
        onBack: () -> Unit,
    ) -> Unit)? = null,
) {
    EverydayTheme {
        var screen: EverydayScreen by remember { mutableStateOf(EverydayScreen.Home) }
        val showBack = screen !is EverydayScreen.Home
        val onBack = { screen = EverydayScreen.Home }
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (titleBar != null) {
                    titleBar(screen.title, showBack, onBack)
                } else {
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            },
                            navigationIcon = {
                                if (showBack) {
                                    IconButton(onClick = onBack) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Voltar",
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            },
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    (
                        fadeIn(animationSpec = tween(EverydayMotion.ScreenMillis)) +
                            slideInHorizontally(animationSpec = tween(EverydayMotion.ScreenMillis)) { it / 24 }
                        ).togetherWith(
                        fadeOut(animationSpec = tween(EverydayMotion.ScreenMillis)) +
                            slideOutHorizontally(animationSpec = tween(EverydayMotion.ScreenMillis)) { -it / 24 },
                    )
                },
                label = "screen",
                modifier = contentModifier,
                contentAlignment = Alignment.TopStart,
            ) { target ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (target) {
                        EverydayScreen.Home -> HomeScreen(
                            onOpen = { screen = it },
                            modifier = Modifier.fillMaxSize(),
                        )
                        EverydayScreen.Expenses -> ExpensesScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        EverydayScreen.Catalog -> CatalogScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        EverydayScreen.Passwords -> PasswordsScreen(modifier = Modifier.fillMaxSize())
                        EverydayScreen.Converter -> ConverterScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        EverydayScreen.Contas -> ContasScreen(modifier = Modifier.fillMaxSize())
                        EverydayScreen.Cores -> CoresScreen(modifier = Modifier.fillMaxSize())
                        EverydayScreen.Imagens -> ImagensScreen(modifier = Modifier.fillMaxSize())
                        EverydayScreen.Profile -> ProfileScreen(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}
