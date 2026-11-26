package com.yaku.app.qrcode

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QrPayloadTest {
    @Test
    fun textAndUrl() {
        assertEquals("ola", buildQrPayload(QrMode.Text, text = "  ola  "))
        assertNull(buildQrPayload(QrMode.Text, text = "   "))
        assertEquals("https://yaku.app", buildQrPayload(QrMode.Url, url = "yaku.app"))
        assertEquals("http://yaku.app", buildQrPayload(QrMode.Url, url = "http://yaku.app"))
    }

    @Test
    fun wifiAndPhone() {
        assertEquals(
            "WIFI:T:WPA;S:Casa;P:segredo;;",
            buildQrPayload(
                mode = QrMode.Wifi,
                wifiSsid = "Casa",
                wifiPassword = "segredo",
                wifiSecurity = WifiSecurity.Wpa,
            ),
        )
        assertEquals(
            "WIFI:T:nopass;S:Livre;;",
            buildQrPayload(
                mode = QrMode.Wifi,
                wifiSsid = "Livre",
                wifiSecurity = WifiSecurity.Open,
            ),
        )
        val escaped = buildQrPayload(
            mode = QrMode.Wifi,
            wifiSsid = "A;B",
            wifiPassword = "p:x",
            wifiSecurity = WifiSecurity.Wpa,
        )
        assertTrue(escaped!!.contains("S:A\\;B;"))
        assertTrue(escaped.contains("P:p\\:x;"))
        assertEquals("tel:+5511999999999", buildQrPayload(QrMode.Phone, phone = "5511999999999"))
        assertNull(buildQrPayload(QrMode.Phone, phone = "abc"))
    }
}
