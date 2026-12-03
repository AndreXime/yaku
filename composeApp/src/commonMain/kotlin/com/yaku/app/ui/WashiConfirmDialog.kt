package com.yaku.app.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun WashiConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancelar",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            WashiTextButton(text = confirmLabel, onClick = onConfirm, lacquer = true)
        },
        dismissButton = {
            WashiTextButton(text = dismissLabel, onClick = onDismiss, lacquer = false)
        },
    )
}
