package com.yaku.app.qrcode

enum class QrMode {
    Text,
    Url,
    Wifi,
    Phone,
}

enum class WifiSecurity {
    Wpa,
    Wep,
    Open,
}

fun buildQrPayload(
    mode: QrMode,
    text: String = "",
    url: String = "",
    wifiSsid: String = "",
    wifiPassword: String = "",
    wifiSecurity: WifiSecurity = WifiSecurity.Wpa,
    phone: String = "",
): String? {
    return when (mode) {
        QrMode.Text -> text.trim().takeIf { it.isNotEmpty() }
        QrMode.Url -> normalizeUrl(url)
        QrMode.Wifi -> {
            val ssid = wifiSsid.trim()
            if (ssid.isEmpty()) return null
            val type = when (wifiSecurity) {
                WifiSecurity.Wpa -> "WPA"
                WifiSecurity.Wep -> "WEP"
                WifiSecurity.Open -> "nopass"
            }
            val passwordPart = when (wifiSecurity) {
                WifiSecurity.Open -> ""
                else -> "P:${escapeWifiField(wifiPassword)};"
            }
            "WIFI:T:$type;S:${escapeWifiField(ssid)};$passwordPart;"
        }
        QrMode.Phone -> {
            val digits = phone.filter { it.isDigit() || it == '+' }
            if (digits.isEmpty()) return null
            val normalized = if (digits.startsWith("+")) digits else "+$digits"
            "tel:$normalized"
        }
    }
}

fun normalizeUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val hasScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)
    return if (hasScheme) trimmed else "https://$trimmed"
}

internal fun escapeWifiField(value: String): String =
    value
        .replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\"", "\\\"")
        .replace(":", "\\:")
