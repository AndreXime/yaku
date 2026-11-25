package com.yaku.app.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.theme.YakuInk
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.WashiIndexRow
import com.yaku.app.ui.YakuMotion
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.VerticalLazyGridContainer
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onOpen: (YakuScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useGrid = maxWidth >= 840.dp
        if (useGrid) {
            VerticalLazyGridContainer(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                item(span = { GridItemSpan(2) }) {
                    HubHeader()
                }
                itemsIndexed(hubCards) { index, card ->
                    HubIndexItem(
                        card = card,
                        index = index,
                        staggered = index % 2 == 1,
                        onOpen = onOpen,
                    )
                }
            }
        } else {
            VerticalLazyContainer(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                item { HubHeader() }
                itemsIndexed(hubCards) { index, card ->
                    HubIndexItem(
                        card = card,
                        index = index,
                        staggered = false,
                        onOpen = onOpen,
                    )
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
    index: Int,
    staggered: Boolean,
    onOpen: (YakuScreen) -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(card.destination) {
        delay(index * YakuMotion.StaggerMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(YakuMotion.ListItemMillis)) +
            slideInVertically(animationSpec = tween(YakuMotion.ListItemMillis)) { it / 4 },
        modifier = if (staggered) Modifier.padding(top = 24.dp) else Modifier,
    ) {
        WashiIndexRow(
            title = card.title,
            subtitle = card.description,
            icon = card.icon,
            onClick = { onOpen(card.destination) },
        )
    }
}
