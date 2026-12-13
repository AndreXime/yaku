package com.yaku.app.pdf

import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp

expect val PdfPageContentScale: ContentScale

expect val PdfPageMaxWidth: Dp

expect val PdfShowsPageButtons: Boolean

expect val PdfShowsZoomButtons: Boolean
