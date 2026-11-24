package com.everyday.app.passwords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp

@Composable
fun PasswordsScreen(modifier: Modifier = Modifier) {
    var length by remember { mutableFloatStateOf(16f) }
    var uppercase by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
        Button(
            onClick = {
                password = generatePassword(
                    length = length.toInt(),
                    uppercase = uppercase,
                    digits = digits,
                    symbols = symbols,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Gerar")
        }
        if (password.isNotEmpty()) {
            Text(
                text = password,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Button(
                onClick = { clipboard.setText(AnnotatedString(password)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Copiar")
            }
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
        Text(text = label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
