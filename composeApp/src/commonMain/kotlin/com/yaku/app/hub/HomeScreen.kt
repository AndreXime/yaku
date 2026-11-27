package com.yaku.app.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiIndexRow

@Composable
fun HomeScreen(
    onOpen: (YakuScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cards = visibleHubCards()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useGrid = maxWidth >= 840.dp
        VerticalScrollContainer(
            modifier = Modifier.fillMaxSize(),
            contentPadding = if (useGrid) {
                PaddingValues(horizontal = 28.dp, vertical = 24.dp)
            } else {
                PaddingValues(horizontal = 24.dp, vertical = 20.dp)
            },
            verticalArrangement = Arrangement.Top,
        ) {
            HubHeader()
            if (useGrid) {
                cards.chunked(2).forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                    ) {
                        rowCards.forEach { card ->
                            HubIndexItem(
                                card = card,
                                onOpen = onOpen,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowCards.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                cards.forEach { card ->
                    HubIndexItem(card = card, onOpen = onOpen)
                }
            }
        }
    }
}

@Composable
private fun HubHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = "役",
            style = MaterialTheme.typography.displayLarge,
            color = YakuLacquer,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Yaku",
            style = MaterialTheme.typography.headlineMedium,
            color = YakuInk,
        )
    }
}

@Composable
private fun HubIndexItem(
    card: HubCard,
    onOpen: (YakuScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    WashiIndexRow(
        title = card.title,
        subtitle = card.description,
        icon = card.icon,
        onClick = { onOpen(card.destination) },
        modifier = modifier,
    )
}
