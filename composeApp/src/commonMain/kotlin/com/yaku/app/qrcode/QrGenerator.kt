package com.yaku.app.qrcode

import qrcode.QRCode
import qrcode.color.Colors

enum class QrOutputSize(val cellSize: Int, val label: String) {
    Small(8, "256 px"),
    Medium(16, "512 px"),
    Large(25, "1024 px"),
}

enum class QrMargin(val cells: Int, val label: String) {
    None(0, "Sem margem"),
    Normal(1, "Normal"),
    Wide(2, "Larga"),
}

enum class QrBackground(val label: String) {
    White("Branco"),
    Washi("Washi"),
}

fun generateQrPng(
    payload: String,
    outputSize: QrOutputSize = QrOutputSize.Medium,
    margin: QrMargin = QrMargin.Normal,
    background: QrBackground = QrBackground.White,
): ByteArray {
    val bg = when (background) {
        QrBackground.White -> Colors.rgba(255, 255, 255)
        QrBackground.Washi -> Colors.rgba(0xF3, 0xEF, 0xE6)
    }
    val ink = Colors.rgba(0x1C, 0x19, 0x15)
    val marginPx = margin.cells * outputSize.cellSize
    return QRCode.ofSquares()
        .withColor(ink)
        .withBackgroundColor(bg)
        .withSize(outputSize.cellSize)
        .withMargin(marginPx)
        .build(payload)
        .renderToBytes()
}
