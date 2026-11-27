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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import com.yaku.app.catalog.CatalogScreen
import com.yaku.app.checklist.ChecklistScreen
import com.yaku.app.contas.ContasScreen
import com.yaku.app.converter.ConverterScreen
import com.yaku.app.cores.CoresScreen
import com.yaku.app.data.YakuDatabase
import com.yaku.app.datas.DatasScreen
import com.yaku.app.expenses.ExpensesScreen
import com.yaku.app.hub.HomeScreen
import com.yaku.app.imagens.ImagensScreen
import com.yaku.app.limpeza.LimpezaScreen
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.passwords.PasswordsScreen
import com.yaku.app.pdf.hasInboundPdf
import com.yaku.app.pdf.observeInboundPdf
import com.yaku.app.pdf.PdfScreen
import com.yaku.app.settings.SettingsScreen
import com.yaku.app.qrcode.QrCodeScreen
import com.yaku.app.theme.YakuContentMaxWidth
import com.yaku.app.theme.YakuTheme
import com.yaku.app.timer.TimerScreen
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.YakuMotion

@OptIn(ExperimentalComposeUiApi::class)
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
        var screen: YakuScreen by remember {
            mutableStateOf(if (hasInboundPdf()) YakuScreen.Pdf else YakuScreen.Home)
        }
        var immersivePdf by remember { mutableStateOf(false) }
        DisposableEffect(Unit) {
            val stop = observeInboundPdf {
                screen = YakuScreen.Pdf
            }
            onDispose(stop)
        }
        DisposableEffect(screen) {
            if (screen !is YakuScreen.Pdf) {
                immersivePdf = false
            }
            onDispose { }
        }
        val showBack = screen !is YakuScreen.Home
        val onBack = {
            immersivePdf = false
            screen = YakuScreen.Home
        }
        BackHandler(enabled = showBack, onBack = onBack)
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (immersivePdf) {
                WindowInsets(0, 0, 0, 0)
            } else {
                WindowInsets.safeDrawing
            },
            topBar = {
                if (immersivePdf) {
                    if (titleBar != null) {
                        titleBar("", true, onBack)
                    }
                } else if (titleBar != null) {
                    titleBar(screen.title, showBack, onBack)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (showBack) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Voltar",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                            Text(
                                text = screen.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(start = if (showBack) 0.dp else 12.dp),
                            )
                        }
                        WashiHairline()
                    }
                }
            },
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .then(
                    if (immersivePdf) Modifier else Modifier.padding(innerPadding),
                )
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
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .then(
                                if (immersivePdf) {
                                    Modifier.fillMaxSize()
                                } else {
                                    Modifier
                                        .widthIn(max = YakuContentMaxWidth)
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                },
                            ),
                    ) {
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
                            YakuScreen.Limpeza -> LimpezaScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Timer -> TimerScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Datas -> DatasScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Checklist -> ChecklistScreen(
                                database = database,
                                modifier = Modifier.fillMaxSize(),
                            )
                            YakuScreen.QrCode -> QrCodeScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Cores -> CoresScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Imagens -> ImagensScreen(modifier = Modifier.fillMaxSize())
                            YakuScreen.Pdf -> PdfScreen(
                                modifier = Modifier.fillMaxSize(),
                                onImmersiveChange = { immersivePdf = it },
                            )
                            YakuScreen.Settings -> SettingsScreen(
                                database = database,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}
