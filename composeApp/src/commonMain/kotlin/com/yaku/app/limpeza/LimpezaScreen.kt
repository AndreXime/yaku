package com.yaku.app.limpeza

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.platform.rememberCopyTextToClipboard
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton

private enum class LimpezaAction(val label: String) {
    Trim("Trim"),
    Spaces("Espaços"),
    BlankLines("Linhas vazias"),
    Upper("UPPER"),
    Lower("lower"),
    Title("Title"),
    Accents("Acentos"),
    Punctuation("Pontuação"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LimpezaScreen(modifier: Modifier = Modifier) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var activeAction by remember { mutableStateOf<LimpezaAction?>(null) }
    val copyText = rememberCopyTextToClipboard()

    fun apply(action: LimpezaAction) {
        val source = input
        output = when (action) {
            LimpezaAction.Trim -> trimEdges(source)
            LimpezaAction.Spaces -> collapseSpaces(source)
            LimpezaAction.BlankLines -> removeBlankLines(source)
            LimpezaAction.Upper -> toUpper(source)
            LimpezaAction.Lower -> toLower(source)
            LimpezaAction.Title -> toTitleCase(source)
            LimpezaAction.Accents -> stripAccents(source)
            LimpezaAction.Punctuation -> stripPunctuation(source)
        }
        activeAction = action
    }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Limpeza de texto",
            subtitle = "Espaços, acentos, maiúsculas",
        )

        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                activeAction = null
            },
            label = { Text("Entrada") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LimpezaAction.entries.forEach { action ->
                WashiFilterChip(
                    selected = activeAction == action,
                    onClick = { apply(action) },
                    label = action.label,
                )
            }
        }

        WashiHairline()

        OutlinedTextField(
            value = output,
            onValueChange = { output = it },
            label = { Text("Resultado") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
        )

        if (output.isNotEmpty()) {
            WashiTextButton(
                text = "Copiar resultado",
                onClick = { copyText(output) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
