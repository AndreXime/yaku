package com.yaku.app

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
import com.yaku.app.catalog.CatalogScreen
import com.yaku.app.contas.ContasScreen
import com.yaku.app.converter.ConverterScreen
import com.yaku.app.cores.CoresScreen
import com.yaku.app.data.YakuDatabase
import com.yaku.app.expenses.ExpensesScreen
import com.yaku.app.hub.HomeScreen
import com.yaku.app.imagens.ImagensScreen
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.passwords.PasswordsScreen
import com.yaku.app.profile.ProfileScreen
import com.yaku.app.theme.YakuTheme
import com.yaku.app.ui.YakuMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
    titleBar: (@Composable (
        screenTitle: String,
        showBack: Boolean,
        onBack: () -> Unit,
    ) -> Unit)? = null,
) {
    YakuTheme {
        var screen: YakuScreen by remember { mutableStateOf(YakuScreen.Home) }
        val showBack = screen !is YakuScreen.Home
        val onBack = { screen = YakuScreen.Home }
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
                        fadeIn(animationSpec = tween(YakuMotion.ScreenMillis)) +
                            slideInHorizontally(animationSpec = tween(YakuMotion.ScreenMillis)) { it / 24 }
                        ).togetherWith(
                        fadeOut(animationSpec = tween(YakuMotion.ScreenMillis)) +
                            slideOutHorizontally(animationSpec = tween(YakuMotion.ScreenMillis)) { -it / 24 },
                    )
                },
                label = "screen",
                modifier = contentModifier,
                contentAlignment = Alignment.TopStart,
            ) { target ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (target) {
                        YakuScreen.Home -> HomeScreen(
                            onOpen = { screen = it },
                            modifier = Modifier.fillMaxSize(),
                        )
                        YakuScreen.Expenses -> ExpensesScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        YakuScreen.Catalog -> CatalogScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        YakuScreen.Passwords -> PasswordsScreen(modifier = Modifier.fillMaxSize())
                        YakuScreen.Converter -> ConverterScreen(
                            database = database,
                            modifier = Modifier.fillMaxSize(),
                        )
                        YakuScreen.Contas -> ContasScreen(modifier = Modifier.fillMaxSize())
                        YakuScreen.Cores -> CoresScreen(modifier = Modifier.fillMaxSize())
                        YakuScreen.Imagens -> ImagensScreen(modifier = Modifier.fillMaxSize())
                        YakuScreen.Profile -> ProfileScreen(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}
