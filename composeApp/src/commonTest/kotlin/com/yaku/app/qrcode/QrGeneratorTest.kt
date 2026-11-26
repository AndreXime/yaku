package com.yaku.app.qrcode

import kotlin.test.Test
import kotlin.test.assertTrue

class QrGeneratorTest {
    @Test
    fun renderProducesPngBytes() {
        val bytes = generateQrPng(
            payload = "https://yaku.app",
            outputSize = QrOutputSize.Small,
            margin = QrMargin.Normal,
            background = QrBackground.Washi,
        )
        assertTrue(bytes.size > 100)
        assertTrue(bytes[0] == 0x89.toByte())
        assertTrue(bytes[1] == 0x50.toByte()) // P
        assertTrue(bytes[2] == 0x4E.toByte()) // N
        assertTrue(bytes[3] == 0x47.toByte()) // G
    }
}
