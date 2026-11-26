package com.yaku.app.pdf

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuBackground
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PdfRenderScale = 2.5f

private sealed class PdfUiState {
    data object Empty : PdfUiState()
    data class NeedsPassword(val source: PdfSource, val error: String? = null) : PdfUiState()
    data class Ready(val session: PdfSession) : PdfUiState()
    data class Failed(val message: String) : PdfUiState()
}

@Composable
fun PdfScreen(
    modifier: Modifier = Modifier,
    onImmersiveChange: (Boolean) -> Unit = {},
) {
    var ui by remember { mutableStateOf<PdfUiState>(PdfUiState.Empty) }
    var passwordDraft by remember { mutableStateOf("") }
    var picking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val immersive = ui is PdfUiState.Ready

    LaunchedEffect(immersive) {
        onImmersiveChange(immersive)
    }

    fun closeSession() {
        val current = ui
        if (current is PdfUiState.Ready) {
            current.session.close()
        }
    }

    fun applyOpenResult(result: PdfOpenResult) {
        closeSession()
        ui = when (result) {
            is PdfOpenResult.Ready -> PdfUiState.Ready(session = result.session)
            is PdfOpenResult.NeedsPassword -> {
                passwordDraft = ""
                PdfUiState.NeedsPassword(result.source)
            }
            is PdfOpenResult.Failed -> PdfUiState.Failed(result.message)
        }
    }

    fun openSource(source: PdfSource, password: String? = null) {
        scope.launch {
            applyOpenResult(PdfToolkit.open(source, password))
        }
    }

    fun consumePending() {
        consumeInboundPdf()?.let { source -> openSource(source) }
    }

    fun exitViewer() {
        closeSession()
        ui = PdfUiState.Empty
    }

    DisposableEffect(Unit) {
        val stop = observeInboundPdf { consumePending() }
        consumePending()
        onDispose {
            stop()
            closeSession()
            onImmersiveChange(false)
        }
    }

    when (val state = ui) {
        is PdfUiState.Ready -> {
            PdfImmersiveViewer(
                session = state.session,
                onClose = ::exitViewer,
                onFatalError = { message ->
                    closeSession()
                    ui = PdfUiState.Failed(message)
                },
                modifier = modifier,
            )
        }
        else -> {
            VerticalScrollContainer(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                WashiSheetHeader(
                    title = "PDF",
                    subtitle = "Abrir e visualizar páginas",
                )

                when (state) {
                    PdfUiState.Empty -> {
                        WashiPrimaryButton(
                            text = if (picking) "Abrindo…" else "Abrir PDF",
                            onClick = {
                                scope.launch {
                                    picking = true
                                    val source = PdfToolkit.pickPdf()
                                    picking = false
                                    if (source != null) {
                                        openSource(source)
                                    }
                                }
                            },
                            enabled = !picking,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    is PdfUiState.NeedsPassword -> {
                        Text(
                            text = state.source.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        OutlinedTextField(
                            value = passwordDraft,
                            onValueChange = { passwordDraft = it },
                            label = { Text("Senha") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (state.error != null) {
                            Text(
                                text = state.error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        WashiPrimaryButton(
                            text = "Desbloquear",
                            onClick = {
                                scope.launch {
                                    when (
                                        val result = PdfToolkit.open(state.source, passwordDraft)
                                    ) {
                                        is PdfOpenResult.Ready -> applyOpenResult(result)
                                        is PdfOpenResult.NeedsPassword -> {
                                            ui = PdfUiState.NeedsPassword(
                                                source = state.source,
                                                error = "Senha incorreta.",
                                            )
                                        }
                                        is PdfOpenResult.Failed -> {
                                            ui = PdfUiState.NeedsPassword(
                                                source = state.source,
                                                error = result.message,
                                            )
                                        }
                                    }
                                }
                            },
                            enabled = passwordDraft.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        WashiTextButton(
                            text = "Abrir outro",
                            onClick = ::exitViewer,
                            lacquer = false,
                        )
                    }

                    is PdfUiState.Failed -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                        WashiPrimaryButton(
                            text = "Abrir PDF",
                            onClick = {
                                scope.launch {
                                    picking = true
                                    val source = PdfToolkit.pickPdf()
                                    picking = false
                                    if (source != null) {
                                        openSource(source)
                                    } else {
                                        ui = PdfUiState.Empty
                                    }
                                }
                            },
                            enabled = !picking,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    is PdfUiState.Ready -> Unit
                }
            }
        }
    }
}

@Composable
private fun PdfImmersiveViewer(
    session: PdfSession,
    onClose: () -> Unit,
    onFatalError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { session.pageCount },
    )
    var bitmaps by remember(session) { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }
    var loadingPages by remember(session) { mutableStateOf<Set<Int>>(emptySet()) }
    var zoom by remember(session) { mutableFloatStateOf(PdfDefaultZoom) }
    var offset by remember(session) { mutableStateOf(Offset.Zero) }
    val pagerScrollEnabled = zoom <= 1.05f
    val currentPage = pagerState.currentPage

    LaunchedEffect(pagerState.settledPage) {
        zoom = PdfDefaultZoom
        offset = Offset.Zero
    }

    LaunchedEffect(session, pagerState.settledPage) {
        val targets = listOf(
            pagerState.settledPage - 1,
            pagerState.settledPage,
            pagerState.settledPage + 1,
        ).filter { it in 0 until session.pageCount }
        targets.forEach { page ->
            if (page in bitmaps || page in loadingPages) return@forEach
            loadingPages = loadingPages + page
            val result = withContext(Dispatchers.Default) {
                runCatching { session.renderPage(page, PdfRenderScale) }
            }
            loadingPages = loadingPages - page
            result.fold(
                onSuccess = { bitmap -> bitmaps = bitmaps + (page to bitmap) },
                onFailure = { error ->
                    if (page == pagerState.settledPage) {
                        onFatalError(
                            error.message ?: "Não foi possível renderizar a página.",
                        )
                    }
                },
            )
        }
    }

    fun setZoom(newZoom: Float) {
        val coerced = coercePdfZoom(newZoom)
        zoom = coerced
        if (abs(coerced - PdfDefaultZoom) < 0.01f) {
            offset = Offset.Zero
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YakuBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .widthIn(max = PdfPageMaxWidth)
                    .fillMaxWidth()
                    .fillMaxHeight(),
                userScrollEnabled = pagerScrollEnabled,
                beyondViewportPageCount = 1,
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val bitmap = bitmaps[page]
                    when {
                        bitmap == null -> CircularProgressIndicator()
                        else -> {
                            val isCurrent = page == currentPage
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Página ${page + 1}",
                                contentScale = PdfPageContentScale,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        if (isCurrent) {
                                            scaleX = zoom
                                            scaleY = zoom
                                            translationX = -offset.x * zoom
                                            translationY = -offset.y * zoom
                                            transformOrigin = TransformOrigin(0f, 0f)
                                        }
                                    }
                                    .then(
                                        if (isCurrent) {
                                            Modifier.pointerInput(session, page, zoom) {
                                                detectPdfZoomPanGestures(
                                                    zoomedIn = zoom > 1.05f,
                                                    onGesture = { centroid, pan, gestureZoom ->
                                                        val oldZoom = zoom
                                                        val newZoom = coercePdfZoom(oldZoom * gestureZoom)
                                                        if (abs(gestureZoom - 1f) > 0.001f || zoom > 1.05f) {
                                                            offset = (offset + centroid / oldZoom) -
                                                                (centroid / newZoom + pan / oldZoom)
                                                            zoom = newZoom
                                                            if (abs(newZoom - PdfDefaultZoom) < 0.01f) {
                                                                offset = Offset.Zero
                                                            }
                                                        }
                                                    },
                                                )
                                            }
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WashiTextButton(
                text = "Fechar",
                onClick = onClose,
                lacquer = false,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WashiTextButton(
                    text = "Ant.",
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(currentPage - 1)
                        }
                    },
                    enabled = currentPage > 0 && pagerScrollEnabled,
                    lacquer = false,
                )
                Text(
                    text = "${currentPage + 1}/${session.pageCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                WashiTextButton(
                    text = "Próx.",
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(currentPage + 1)
                        }
                    },
                    enabled = currentPage < session.pageCount - 1 && pagerScrollEnabled,
                    lacquer = false,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WashiTextButton(
                    text = "−",
                    onClick = { setZoom(previousPdfZoom(zoom)) },
                    enabled = zoom > PdfMinZoom + 0.01f,
                    lacquer = false,
                )
                Text(
                    text = formatPdfZoomLabel(zoom),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                WashiTextButton(
                    text = "+",
                    onClick = { setZoom(nextPdfZoom(zoom)) },
                    enabled = zoom < PdfMaxZoom - 0.01f,
                    lacquer = false,
                )
            }
        }
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.detectPdfZoomPanGestures(
    zoomedIn: Boolean,
    onGesture: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var lastDistance = 0f
        var pinching = false
        while (true) {
            val event = awaitPointerEvent()
            val pressed = event.changes.filter { it.pressed }
            if (pressed.isEmpty()) break

            if (pressed.size >= 2) {
                pinching = true
                val a = pressed[0].position
                val b = pressed[1].position
                val centroid = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
                val distance = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
                val zoomChange = if (lastDistance > 0f) distance / lastDistance else 1f
                lastDistance = distance
                onGesture(centroid, Offset.Zero, zoomChange)
                pressed.forEach { change ->
                    if (change.positionChange() != Offset.Zero) change.consume()
                }
            } else if (pinching || zoomedIn) {
                lastDistance = 0f
                val change = pressed.first()
                val pan = change.positionChange()
                if (pan != Offset.Zero) {
                    onGesture(change.position, pan, 1f)
                    change.consume()
                }
            } else {
                lastDistance = 0f
            }
        }
    }
}
