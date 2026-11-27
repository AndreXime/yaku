package com.yaku.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuLacquer

val LocalNavigateHome = compositionLocalOf<(() -> Unit)?> { null }

@Composable
fun WashiBackLink(
    label: String = "Voltar para início",
    onClick: (() -> Unit)? = LocalNavigateHome.current,
    modifier: Modifier = Modifier,
) {
    if (onClick == null) return
    val textStyle = MaterialTheme.typography.labelLarge
    val iconSize = with(LocalDensity.current) { textStyle.fontSize.toDp() }
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = YakuLacquer,
            modifier = Modifier.size(iconSize),
        )
        Text(
            text = label,
            style = textStyle,
            color = YakuLacquer,
        )
    }
}
