package com.yaku.app.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.WashiTextButton

@Composable
internal fun DayEventList(
    events: List<CalendarDayEvent>,
    onEditNote: (noteId: Long) -> Unit,
) {
    if (events.isEmpty()) {
        Text("Nada neste dia.", color = YakuSumi)
        return
    }
    events.forEach { event ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(colorForType(event.type)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(event.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    text = typeLabel(event.type),
                    style = MaterialTheme.typography.bodySmall,
                    color = YakuSumi,
                )
            }
            val noteId = event.noteId
            if (noteId != null) {
                WashiTextButton(
                    text = "Editar",
                    onClick = { onEditNote(noteId) },
                    lacquer = false,
                )
            }
        }
    }
}

private fun typeLabel(type: CalendarEventType): String =
    when (type) {
        CalendarEventType.National -> "Feriado nacional"
        CalendarEventType.Optional -> "Ponto facultativo"
        CalendarEventType.Commemorative -> "Data comemorativa"
        CalendarEventType.Note -> "Anotação"
    }
