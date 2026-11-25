package com.everyday.app.cores

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

data class RgbColor(
    val r: Int,
    val g: Int,
    val b: Int,
) {
    init {
        require(r in 0..255 && g in 0..255 && b in 0..255) {
            "RGB out of range: $r,$g,$b"
        }
    }
}

data class HslColor(
    val h: Float,
    val s: Float,
    val l: Float,
) {
    init {
        require(h in 0f..360f && s in 0f..1f && l in 0f..1f) {
            "HSL out of range: $h,$s,$l"
        }
    }
}

data class HsvColor(
    val h: Float,
    val s: Float,
    val v: Float,
) {
    init {
        require(h in 0f..360f && s in 0f..1f && v in 0f..1f) {
            "HSV out of range: $h,$s,$v"
        }
    }
}

enum class ColorHarmony {
    Complementary,
    Analogous,
    SplitComplementary,
    Triad,
    Tetradic,
    Square,
}

fun parseHex(raw: String): RgbColor? {
    val hex = raw.trim().removePrefix("#")
    val normalized = when (hex.length) {
        3 -> hex.map { "$it$it" }.joinToString("")
        6 -> hex
        else -> return null
    }
    if (normalized.any { it !in "0123456789abcdefABCDEF" }) return null
    val value = normalized.toIntOrNull(16) ?: return null
    return RgbColor(
        r = (value shr 16) and 0xFF,
        g = (value shr 8) and 0xFF,
        b = value and 0xFF,
    )
}

fun rgbToHex(rgb: RgbColor): String {
    fun byte(v: Int): String {
        val digits = "0123456789ABCDEF"
        return "${digits[v shr 4]}${digits[v and 0xF]}"
    }
    return "#${byte(rgb.r)}${byte(rgb.g)}${byte(rgb.b)}"
}

fun rgbToHsl(rgb: RgbColor): HslColor {
    val r = rgb.r / 255f
    val g = rgb.g / 255f
    val b = rgb.b / 255f
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val l = (maxC + minC) / 2f
    if (maxC == minC) {
        return HslColor(h = 0f, s = 0f, l = l)
    }
    val d = maxC - minC
    val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
    val h = when (maxC) {
        r -> ((g - b) / d + if (g < b) 6f else 0f) / 6f
        g -> ((b - r) / d + 2f) / 6f
        else -> ((r - g) / d + 4f) / 6f
    }
    return HslColor(h = (h * 360f).normalizeHue(), s = s.coerceIn(0f, 1f), l = l.coerceIn(0f, 1f))
}

fun hslToRgb(hsl: HslColor): RgbColor {
    val h = hsl.h.normalizeHue() / 360f
    val s = hsl.s.coerceIn(0f, 1f)
    val l = hsl.l.coerceIn(0f, 1f)
    if (s == 0f) {
        val v = round(l * 255f).toInt().coerceIn(0, 255)
        return RgbColor(v, v, v)
    }
    val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
    val p = 2f * l - q
    return RgbColor(
        r = round(hueToRgb(p, q, h + 1f / 3f) * 255f).toInt().coerceIn(0, 255),
        g = round(hueToRgb(p, q, h) * 255f).toInt().coerceIn(0, 255),
        b = round(hueToRgb(p, q, h - 1f / 3f) * 255f).toInt().coerceIn(0, 255),
    )
}

fun rgbToHsv(rgb: RgbColor): HsvColor {
    val r = rgb.r / 255f
    val g = rgb.g / 255f
    val b = rgb.b / 255f
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val h = when {
        delta == 0f -> 0f
        maxC == r -> 60f * (((g - b) / delta + 6f) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    val s = if (maxC == 0f) 0f else delta / maxC
    return HsvColor(
        h = h.normalizeHue(),
        s = s.coerceIn(0f, 1f),
        v = maxC.coerceIn(0f, 1f),
    )
}

fun hsvToRgb(hsv: HsvColor): RgbColor {
    val h = hsv.h.normalizeHue()
    val s = hsv.s.coerceIn(0f, 1f)
    val v = hsv.v.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - abs(((h / 60f) % 2f) - 1f))
    val m = v - c
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return RgbColor(
        r = round((r1 + m) * 255f).toInt().coerceIn(0, 255),
        g = round((g1 + m) * 255f).toInt().coerceIn(0, 255),
        b = round((b1 + m) * 255f).toInt().coerceIn(0, 255),
    )
}

fun harmonyColors(base: HslColor, harmony: ColorHarmony): List<HslColor> {
    val h = base.h.normalizeHue()
    val offsets = when (harmony) {
        ColorHarmony.Complementary -> listOf(0f, 180f)
        ColorHarmony.Analogous -> listOf(-30f, 0f, 30f)
        ColorHarmony.SplitComplementary -> listOf(0f, 150f, 210f)
        ColorHarmony.Triad -> listOf(0f, 120f, 240f)
        ColorHarmony.Tetradic -> listOf(0f, 90f, 180f, 270f)
        ColorHarmony.Square -> listOf(0f, 90f, 180f, 270f)
    }
    return offsets.map { offset ->
        base.copy(h = (h + offset).normalizeHue())
    }
}

fun tints(base: HslColor, steps: Int = 5): List<HslColor> {
    require(steps > 0)
    return (1..steps).map { step ->
        val t = step / (steps + 1f)
        base.copy(l = (base.l + (1f - base.l) * t).coerceIn(0f, 1f))
    }
}

fun shades(base: HslColor, steps: Int = 5): List<HslColor> {
    require(steps > 0)
    return (1..steps).map { step ->
        val t = step / (steps + 1f)
        base.copy(l = (base.l * (1f - t)).coerceIn(0f, 1f))
    }
}

fun tones(base: HslColor, steps: Int = 5): List<HslColor> {
    require(steps > 0)
    return (1..steps).map { step ->
        val t = step / (steps + 1f)
        base.copy(s = (base.s * (1f - t)).coerceIn(0f, 1f))
    }
}

fun cssBlock(hex: String): String =
    """
    /* CSS */
    color: $hex;
    background-color: $hex;

    /* SCSS */
    ${'$'}color: $hex;

    /* HTML */
    <div style="background:$hex"></div>
    """.trimIndent()

private fun hueToRgb(p: Float, q: Float, tRaw: Float): Float {
    var t = tRaw
    if (t < 0f) t += 1f
    if (t > 1f) t -= 1f
    return when {
        t < 1f / 6f -> p + (q - p) * 6f * t
        t < 1f / 2f -> q
        t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
        else -> p
    }
}

private fun Float.normalizeHue(): Float {
    var h = this % 360f
    if (h < 0f) h += 360f
    return h
}
