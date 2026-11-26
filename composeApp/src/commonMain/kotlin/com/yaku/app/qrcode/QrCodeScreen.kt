package com.yaku.app.qrcode

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuBackground
import com.yaku.app.theme.YakuHairline
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrCodeScreen(modifier: Modifier = Modifier) {
    var mode by remember { mutableStateOf(QrMode.Text) }
    var text by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var wifiSsid by remember { mutableStateOf("") }
    var wifiPassword by remember { mutableStateOf("") }
    var wifiSecurity by remember { mutableStateOf(WifiSecurity.Wpa) }
    var phone by remember { mutableStateOf("") }
    var outputSize by remember { mutableStateOf(QrOutputSize.Medium) }
    var margin by remember { mutableStateOf(QrMargin.Normal) }
    var background by remember { mutableStateOf(QrBackground.White) }
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }
    var pngBytes by remember { mutableStateOf<ByteArray?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val payload = remember(mode, text, url, wifiSsid, wifiPassword, wifiSecurity, phone) {
        buildQrPayload(
            mode = mode,
            text = text,
            url = url,
            wifiSsid = wifiSsid,
            wifiPassword = wifiPassword,
            wifiSecurity = wifiSecurity,
            phone = phone,
        )
    }

    LaunchedEffect(payload, outputSize, margin, background) {
        if (payload == null) {
            preview = null
            pngBytes = null
            error = null
            return@LaunchedEffect
        }
        val result = withContext(Dispatchers.Default) {
            runCatching {
                val bytes = generateQrPng(
                    payload = payload,
                    outputSize = outputSize,
                    margin = margin,
                    background = background,
                )
                bytes to pngBytesToImageBitmap(bytes)
            }
        }
        result.fold(
            onSuccess = { (bytes, bitmap) ->
                pngBytes = bytes
                preview = bitmap
                error = if (bitmap == null) "Não foi possível pré-visualizar" else null
            },
            onFailure = { throwable ->
                pngBytes = null
                preview = null
                error = throwable.message ?: "Falha ao gerar QR"
            },
        )
    }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "QR Code",
            subtitle = "Gerar e salvar como PNG",
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QrMode.entries.forEach { item ->
                ModeChip(
                    selected = mode == item,
                    label = item.label(),
                    onClick = {
                        mode = item
                        status = null
                    },
                )
            }
        }

        when (mode) {
            QrMode.Text -> OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Texto") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            QrMode.Url -> OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("exemplo.com") },
            )
            QrMode.Wifi -> {
                OutlinedTextField(
                    value = wifiSsid,
                    onValueChange = { wifiSsid = it },
                    label = { Text("SSID") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wifiPassword,
                    onValueChange = { wifiPassword = it },
                    label = { Text("Senha") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = wifiSecurity != WifiSecurity.Open,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WifiSecurity.entries.forEach { item ->
                        ModeChip(
                            selected = wifiSecurity == item,
                            label = item.label(),
                            onClick = { wifiSecurity = item },
                        )
                    }
                }
            }
            QrMode.Phone -> OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Telefone") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("+5511999999999") },
            )
        }

        WashiHairline()

        Text("Tamanho", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QrOutputSize.entries.forEach { item ->
                ModeChip(
                    selected = outputSize == item,
                    label = item.label,
                    onClick = { outputSize = item },
                )
            }
        }

        Text("Margem", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QrMargin.entries.forEach { item ->
                ModeChip(
                    selected = margin == item,
                    label = item.label,
                    onClick = { margin = item },
                )
            }
        }

        Text("Fundo", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QrBackground.entries.forEach { item ->
                ModeChip(
                    selected = background == item,
                    label = item.label,
                    onClick = { background = item },
                )
            }
        }

        WashiHairline()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(YakuBackground)
                .border(1.dp, YakuHairline, RoundedCornerShape(8.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val bitmap = preview
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Pré-visualização do QR Code",
                    modifier = Modifier.size(200.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Text(
                    text = error ?: "Digite o conteúdo para gerar o QR",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        WashiPrimaryButton(
            text = "Salvar PNG",
            onClick = {
                val bytes = pngBytes ?: return@WashiPrimaryButton
                scope.launch {
                    status = null
                    when (val result = saveQrPng(bytes, suggestedFileName(mode))) {
                        is QrSaveResult.Saved -> status = "Salvo: ${result.pathLabel}"
                        QrSaveResult.Cancelled -> status = "Salvamento cancelado"
                        is QrSaveResult.Failed -> status = result.message
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = pngBytes != null,
        )

        status?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ModeChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = YakuLacquer.copy(alpha = 0.16f),
            selectedLabelColor = YakuLacquer,
        ),
    )
}

private fun suggestedFileName(mode: QrMode): String =
    when (mode) {
        QrMode.Text -> "yaku-qr-texto.png"
        QrMode.Url -> "yaku-qr-url.png"
        QrMode.Wifi -> "yaku-qr-wifi.png"
        QrMode.Phone -> "yaku-qr-telefone.png"
    }

private fun QrMode.label(): String = when (this) {
    QrMode.Text -> "Texto"
    QrMode.Url -> "URL"
    QrMode.Wifi -> "Wi-Fi"
    QrMode.Phone -> "Telefone"
}

private fun WifiSecurity.label(): String = when (this) {
    WifiSecurity.Wpa -> "WPA"
    WifiSecurity.Wep -> "WEP"
    WifiSecurity.Open -> "Aberta"
}
