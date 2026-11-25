package com.yaku.app.passwords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton

@Composable
fun PasswordsScreen(modifier: Modifier = Modifier) {
    var length by remember { mutableFloatStateOf(16f) }
    var uppercase by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Senhas",
            subtitle = "Gerador com opções ajustáveis",
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (password.isEmpty()) "Nenhuma senha ainda" else password,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = if (password.isEmpty()) FontFamily.Default else FontFamily.Monospace,
                ),
                color = if (password.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            if (password.isEmpty()) {
                Text(
                    text = "Ajuste as opções e toque em Gerar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        WashiHairline()

        Text(
            text = "Tamanho: ${length.toInt()}",
            style = MaterialTheme.typography.bodyLarge,
        )
        Slider(
            value = length,
            onValueChange = { length = it },
            valueRange = 4f..64f,
        )
        LabeledSwitch(label = "Maiúsculas", checked = uppercase, onChange = { uppercase = it })
        LabeledSwitch(label = "Números", checked = digits, onChange = { digits = it })
        LabeledSwitch(label = "Símbolos", checked = symbols, onChange = { symbols = it })

        Spacer(modifier = Modifier.height(4.dp))
        WashiPrimaryButton(
            text = "Gerar",
            onClick = {
                password = generatePassword(
                    length = length.toInt(),
                    uppercase = uppercase,
                    digits = digits,
                    symbols = symbols,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (password.isNotEmpty()) {
            WashiTextButton(
                text = "Copiar",
                onClick = { clipboard.setText(AnnotatedString(password)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LabeledSwitch(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}