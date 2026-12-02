package com.yaku.app.sorteio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader

private val WinnersSaver = listSaver<List<String>, String>(
    save = { it },
    restore = { it },
)

@Composable
fun SorteioScreen(modifier: Modifier = Modifier) {
    var namesInput by rememberSaveable { mutableStateOf("") }
    var countInput by rememberSaveable { mutableStateOf("1") }
    var winners by rememberSaveable(stateSaver = WinnersSaver) { mutableStateOf(emptyList<String>()) }

    val names = parseSorteioNames(namesInput)

    VerticalScrollContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Sorteio",
            subtitle = "Sorteie nomes da lista",
        )
        OutlinedTextField(
            value = namesInput,
            onValueChange = {
                namesInput = it
                winners = emptyList()
            },
            label = { Text("Nomes (um por linha)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 6,
        )
        Text(
            text = "${names.size} nome(s) na lista",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = countInput,
            onValueChange = {
                countInput = it.filter(Char::isDigit).take(3)
                winners = emptyList()
            },
            label = { Text("Quantos sortear") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        WashiPrimaryButton(
            text = if (winners.isEmpty()) "Sortear" else "Sortear de novo",
            onClick = {
                winners = drawSorteio(names, countInput.toIntOrNull() ?: 1)
            },
            enabled = names.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )

        if (winners.isNotEmpty()) {
            WashiHairline()
            Text("Resultado", style = MaterialTheme.typography.titleMedium)
            winners.forEachIndexed { index, name ->
                Text(
                    text = "${index + 1}. $name",
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }
    }
}
