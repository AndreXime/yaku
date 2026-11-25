package com.everyday.app.imagens

enum class OutputFormat {
    Original,
    Png,
    Jpeg,
    Webp,
}

enum class MaxWidth {
    Original,
    W1280,
    W1920,
    W2560,
}

object ImageOptionDefaults {
    const val qualityPercent: Int = 100
    val maxWidth: MaxWidth = MaxWidth.Original
    val format: OutputFormat = OutputFormat.Original
}

fun MaxWidth.pixelLimit(): Int? = when (this) {
    MaxWidth.Original -> null
    MaxWidth.W1280 -> 1280
    MaxWidth.W1920 -> 1920
    MaxWidth.W2560 -> 2560
}

fun targetWidth(sourceWidth: Int, maxWidth: MaxWidth): Int {
    val limit = maxWidth.pixelLimit() ?: return sourceWidth
    return minOf(sourceWidth, limit)
}

fun coerceQuality(percent: Int): Int = percent.coerceIn(0, 100)

fun OutputFormat.fileExtension(sourceExtension: String): String {
    val source = sourceExtension.trim().lowercase().removePrefix(".")
    return when (this) {
        OutputFormat.Png -> "png"
        OutputFormat.Jpeg -> "jpg"
        OutputFormat.Webp -> "webp"
        OutputFormat.Original -> source.ifBlank { "png" }.let { ext ->
            when (ext) {
                "jpeg" -> "jpg"
                else -> ext
            }
        }
    }
}

fun suggestedFileName(originalName: String, format: OutputFormat): String {
    val trimmed = originalName.trim().substringAfterLast('/').substringAfterLast('\\')
    val dot = trimmed.lastIndexOf('.')
    val stem = if (dot > 0) trimmed.substring(0, dot) else trimmed.ifBlank { "imagem" }
    val sourceExt = if (dot > 0) trimmed.substring(dot + 1) else ""
    return "${stem}_everyday.${format.fileExtension(sourceExt)}"
}

fun uniqueFileName(desiredName: String, existingNames: Set<String>): String {
    if (desiredName !in existingNames) return desiredName
    val dot = desiredName.lastIndexOf('.')
    val stem = if (dot > 0) desiredName.substring(0, dot) else desiredName
    val ext = if (dot > 0) desiredName.substring(dot) else ""
    var index = 2
    while (true) {
        val candidate = "${stem}_$index$ext"
        if (candidate !in existingNames) return candidate
        index += 1
    }
}
