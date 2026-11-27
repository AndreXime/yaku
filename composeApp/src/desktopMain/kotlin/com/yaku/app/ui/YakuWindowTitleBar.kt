package com.yaku.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuSumi

@Composable
fun WindowScope.YakuWindowTitleBar(
    screenTitle: String,
    windowState: WindowState,
    onClose: () -> Unit,
) {
    val title = if (screenTitle.isNotBlank() && screenTitle != "Início") {
        "Yaku · $screenTitle"
    } else {
        "Yaku"
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        WindowDraggableArea(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = YakuInk,
                    modifier = Modifier.align(Alignment.Center),
                )
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { windowState.isMinimized = true }) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Minimizar",
                            tint = YakuSumi,
                        )
                    }
                    IconButton(
                        onClick = {
                            windowState.placement =
                                if (windowState.placement == WindowPlacement.Maximized) {
                                    WindowPlacement.Floating
                                } else {
                                    WindowPlacement.Maximized
                                }
                        },
                    ) {
                        Icon(
                            imageVector = if (windowState.placement == WindowPlacement.Maximized) {
                                Icons.Filled.FilterNone
                            } else {
                                Icons.Filled.CropSquare
                            },
                            contentDescription = if (windowState.placement == WindowPlacement.Maximized) {
                                "Restaurar"
                            } else {
                                "Maximizar"
                            },
                            tint = YakuSumi,
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Fechar",
                            tint = YakuInk,
                        )
                    }
                }
            }
        }
        WashiHairline()
    }
}
