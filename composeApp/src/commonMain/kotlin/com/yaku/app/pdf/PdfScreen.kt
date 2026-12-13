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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuBackground
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PdfRenderScale = 2.5f
private const val PdfPagerZoomThreshold = 1.05f

private enum class PdfBrowseMode {
    Pages,
    Continuous,
}

private data class PdfViewTransform(
    val zoom: Float = PdfDefaultZoom,
    val offset: Offset = Offset.Zero,
)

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
    var browseMode by remember(session) { mutableStateOf(PdfBrowseMode.Pages) }
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { session.pageCount },
    )
    val listState = rememberLazyListState()
    var continuousPage by remember(session) { mutableStateOf(0) }
    var bitmaps by remember(session) { mutableStateOf<Map<Int, ImageBitmap>>(emptyMap()) }
    var loadingPages by remember(session) { mutableStateOf<Set<Int>>(emptySet()) }
    var transform by remember(session) { mutableStateOf(PdfViewTransform()) }
    val zoom = transform.zoom
    val offset = transform.offset
    val pagerScrollEnabled = zoom <= PdfPagerZoomThreshold
    val currentPage = when (browseMode) {
        PdfBrowseMode.Pages -> pagerState.currentPage
        PdfBrowseMode.Continuous -> continuousPage
    }
    val pageIndexes = remember(session.pageCount) { (0 until session.pageCount).toList() }

    LaunchedEffect(pagerState.settledPage, browseMode) {
        if (browseMode == PdfBrowseMode.Pages) {
            transform = PdfViewTransform()
        }
    }

    LaunchedEffect(listState, browseMode) {
        if (browseMode != PdfBrowseMode.Continuous) return@LaunchedEffect
        snapshotFlow {
            listState.firstVisibleItemIndex.coerceIn(0, (session.pageCount - 1).coerceAtLeast(0))
        }
            .distinctUntilChanged()
            .collect { continuousPage = it }
    }

    LaunchedEffect(session, browseMode, currentPage) {
        val window = if (browseMode == PdfBrowseMode.Continuous) 2 else 1
        val targets = ((currentPage - window)..(currentPage + window))
            .filter { it in 0 until session.pageCount }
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
                    if (page == currentPage) {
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
        transform = if (abs(coerced - PdfDefaultZoom) < 0.01f) {
            PdfViewTransform(zoom = coerced)
        } else {
            transform.copy(zoom = coerced)
        }
    }

    fun switchBrowseMode() {
        val page = currentPage
        transform = PdfViewTransform()
        when (browseMode) {
            PdfBrowseMode.Pages -> {
                browseMode = PdfBrowseMode.Continuous
                continuousPage = page
                scope.launch { listState.scrollToItem(page) }
            }
            PdfBrowseMode.Continuous -> {
                browseMode = PdfBrowseMode.Pages
                scope.launch { pagerState.scrollToPage(page) }
            }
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
            when (browseMode) {
                PdfBrowseMode.Pages -> {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .widthIn(max = PdfPageMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        userScrollEnabled = pagerScrollEnabled,
                        beyondViewportPageCount = 1,
                    ) { page ->
                        PdfPagedPage(
                            page = page,
                            pageCount = session.pageCount,
                            bitmap = bitmaps[page],
                            isCurrent = page == currentPage,
                            zoom = zoom,
                            offset = offset,
                            transform = transform,
                            sessionKey = session,
                            onTransformChange = { transform = it },
                        )
                    }
                }
                PdfBrowseMode.Continuous -> {
                    val latestTransform by rememberUpdatedState(transform)
                    Box(
                        modifier = Modifier
                            .widthIn(max = PdfPageMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offset.x
                                translationY = offset.y
                            }
                            .pointerInput(session) {
                                detectPdfZoomPanGestures(
                                    isZoomedIn = { latestTransform.zoom > PdfPagerZoomThreshold },
                                    onGesture = { pan, gestureZoom ->
                                        val current = latestTransform
                                        val newZoom = coercePdfZoom(current.zoom * gestureZoom)
                                        if (
                                            abs(gestureZoom - 1f) <= 0.001f &&
                                            pan == Offset.Zero
                                        ) {
                                            return@detectPdfZoomPanGestures
                                        }
                                        transform = if (newZoom <= PdfPagerZoomThreshold) {
                                            PdfViewTransform(zoom = newZoom)
                                        } else {
                                            PdfViewTransform(
                                                zoom = newZoom,
                                                offset = current.offset + pan * current.zoom,
                                            )
                                        }
                                    },
                                )
                            },
                    ) {
                        LazyColumn(
                            state = listState,
                            userScrollEnabled = zoom <= PdfPagerZoomThreshold,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(pageIndexes, key = { it }) { page ->
                                PdfContinuousPage(
                                    page = page,
                                    pageCount = session.pageCount,
                                    bitmap = bitmaps[page],
                                )
                            }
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
                if (PdfShowsPageButtons && browseMode == PdfBrowseMode.Pages) {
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
                }
                Text(
                    text = "${currentPage + 1}/${session.pageCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (PdfShowsPageButtons && browseMode == PdfBrowseMode.Pages) {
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
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (PdfShowsZoomButtons) {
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
                WashiTextButton(
                    text = when (browseMode) {
                        PdfBrowseMode.Pages -> "Contínuo"
                        PdfBrowseMode.Continuous -> "Páginas"
                    },
                    onClick = ::switchBrowseMode,
                    lacquer = browseMode == PdfBrowseMode.Continuous,
                )
            }
        }
    }
}

@Composable
private fun PdfPagedPage(
    page: Int,
    pageCount: Int,
    bitmap: ImageBitmap?,
    isCurrent: Boolean,
    zoom: Float,
    offset: Offset,
    transform: PdfViewTransform,
    sessionKey: PdfSession,
    onTransformChange: (PdfViewTransform) -> Unit,
) {
    val latestTransform by rememberUpdatedState(transform)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap == null -> CircularProgressIndicator()
            else -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Página ${page + 1} de $pageCount",
                    contentScale = PdfPageContentScale,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (isCurrent) {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offset.x
                                translationY = offset.y
                            }
                        }
                        .then(
                            if (isCurrent) {
                                Modifier.pointerInput(sessionKey, page) {
                                    detectPdfZoomPanGestures(
                                        isZoomedIn = { latestTransform.zoom > PdfPagerZoomThreshold },
                                        onGesture = { pan, gestureZoom ->
                                            val current = latestTransform
                                            val newZoom = coercePdfZoom(current.zoom * gestureZoom)
                                            if (
                                                abs(gestureZoom - 1f) <= 0.001f &&
                                                pan == Offset.Zero
                                            ) {
                                                return@detectPdfZoomPanGestures
                                            }
                                            onTransformChange(
                                                if (newZoom <= PdfPagerZoomThreshold) {
                                                    PdfViewTransform(zoom = newZoom)
                                                } else {
                                                    PdfViewTransform(
                                                        zoom = newZoom,
                                                        offset = current.offset + pan * current.zoom,
                                                    )
                                                },
                                            )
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

@Composable
private fun PdfContinuousPage(
    page: Int,
    pageCount: Int,
    bitmap: ImageBitmap?,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                val ratio = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
                Image(
                    bitmap = bitmap,
                    contentDescription = "Página ${page + 1} de $pageCount",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio),
                )
            }
        }
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.detectPdfZoomPanGestures(
    isZoomedIn: () -> Boolean,
    onGesture: (pan: Offset, zoom: Float) -> Unit,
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
                val distance = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
                if (lastDistance > 0f && distance > 0f) {
                    onGesture(Offset.Zero, distance / lastDistance)
                }
                lastDistance = distance
                pressed.forEach { change ->
                    if (change.positionChange() != Offset.Zero) change.consume()
                }
            } else if (pinching || isZoomedIn()) {
                // Rebaseline if a finger left mid-pinch, so the next two-finger
                // frame does not jump from a stale distance.
                lastDistance = 0f
                val change = pressed.first()
                val pan = change.positionChange()
                if (pan != Offset.Zero) {
                    onGesture(pan, 1f)
                    change.consume()
                }
            } else {
                lastDistance = 0f
            }
        }
    }
}
