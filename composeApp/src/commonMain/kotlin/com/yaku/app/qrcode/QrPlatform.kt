package com.yaku.app.qrcode

import androidx.compose.ui.graphics.ImageBitmap

sealed class QrSaveResult {
    data class Saved(val pathLabel: String) : QrSaveResult()
    data object Cancelled : QrSaveResult()
    data class Failed(val message: String) : QrSaveResult()
}

expect fun pngBytesToImageBitmap(bytes: ByteArray): ImageBitmap?

expect suspend fun saveQrPng(bytes: ByteArray, suggestedName: String): QrSaveResult
