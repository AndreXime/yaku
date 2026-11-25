package com.yaku.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiSheetHeader

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "役",
            style = MaterialTheme.typography.displayLarge,
            color = YakuLacquer,
        )
        Spacer(modifier = Modifier.height(4.dp))
        WashiSheetHeader(
            title = "Yaku",
            subtitle = "Versão 0.1.0",
        )
        Text(
            text = "Hub de mini apps para o dia a dia.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
