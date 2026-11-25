package com.everyday.app.imagens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everyday.app.ui.QuietCard
import com.everyday.app.ui.VerticalScrollContainer

@Composable
fun ImagensScreen(modifier: Modifier = Modifier) {
    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        QuietCard {
            Text("Imagens", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Em breve: escolher, comprimir e converter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
