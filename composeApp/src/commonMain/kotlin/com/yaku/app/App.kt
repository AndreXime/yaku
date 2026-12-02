package com.yaku.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.calculadora.CalculatorScreen
import com.yaku.app.calendario.CalendarioScreen
import com.yaku.app.catalog.CatalogScreen
import com.yaku.app.checklist.ChecklistScreen
import com.yaku.app.contas.ContasScreen
import com.yaku.app.converter.ConverterScreen
import com.yaku.app.cores.CoresScreen
import com.yaku.app.data.YakuDatabase
import com.yaku.app.datas.DatasScreen
import com.yaku.app.expenses.ExpensesScreen
import com.yaku.app.hub.HomeScreen
import com.yaku.app.hub.yakuScreenFromTitle
import com.yaku.app.imagens.ImagensScreen
import com.yaku.app.limpeza.LimpezaScreen
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.notas.QuickNotesScreen
import com.yaku.app.passwords.PasswordsScreen
import com.yaku.app.pdf.hasInboundPdf
import com.yaku.app.pdf.observeInboundPdf
import com.yaku.app.pdf.PdfScreen
import com.yaku.app.settings.SettingsScreen
import com.yaku.app.sorteio.SorteioScreen
import com.yaku.app.treino.WorkoutScreen
import com.yaku.app.qrcode.QrCodeScreen
import com.yaku.app.theme.YakuContentMaxWidth
import com.yaku.app.theme.YakuTheme
import com.yaku.app.relogio.RelogioScreen
import com.yaku.app.ui.LocalNavigateHome
import com.yaku.app.ui.YakuBackHandler
import com.yaku.app.ui.YakuMotion

private val YakuScreenSaver = Saver<YakuScreen, Any>(
    save = { it.title },
    restore = { yakuScreenFromTitle(it as String) },
)

@Composable
fun App(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
    titleBar: (@Composable (screenTitle: String) -> Unit)? = null,
) {
    YakuTheme {
        var screen: YakuScreen by rememberSaveable(stateSaver = YakuScreenSaver) {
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
        YakuBackHandler(enabled = showBack, onBack = onBack)
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (immersivePdf) {
                WindowInsets(0, 0, 0, 0)
            } else {
                WindowInsets.safeDrawing
            },
            topBar = {
                when {
                    titleBar == null -> Unit
                    immersivePdf -> titleBar("")
                    else -> titleBar(screen.title)
                }
            },
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .then(
                    if (immersivePdf) Modifier else Modifier.padding(innerPadding),
                )
            CompositionLocalProvider(
                LocalNavigateHome provides if (showBack) onBack else null,
            ) {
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
                                YakuScreen.Calculator -> CalculatorScreen(modifier = Modifier.fillMaxSize())
                                YakuScreen.Limpeza -> LimpezaScreen(modifier = Modifier.fillMaxSize())
                                YakuScreen.Relogio -> RelogioScreen(
                                    database = database,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                YakuScreen.Datas -> DatasScreen(modifier = Modifier.fillMaxSize())
                                YakuScreen.Calendario -> CalendarioScreen(
                                    database = database,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                YakuScreen.QuickNotes -> QuickNotesScreen(
                                    database = database,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                YakuScreen.Treino -> WorkoutScreen(
                                    database = database,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                YakuScreen.Sorteio -> SorteioScreen(modifier = Modifier.fillMaxSize())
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
}
