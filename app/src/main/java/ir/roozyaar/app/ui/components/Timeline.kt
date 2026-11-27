package ir.roozyaar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.ui.theme.RoozyaarTheme

data class TimelineEntry(
    val id: Long,
    val time: String,
    val title: String,
    val subtitle: String,
    val done: Boolean = false,
    val color: Color = Color.Unspecified
)

@Composable
fun RoozyaarTimeline(
    entries: List<TimelineEntry>,
    onEntryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onToggle: ((Long) -> Unit)? = null
) {
    val palette = RoozyaarTheme.colors
    Column(modifier.fillMaxWidth()) {
        entries.forEachIndexed { index, entry ->
            val accent = if (entry.color == Color.Unspecified) palette.primary else entry.color
            val first = index == 0
            val last = index == entries.lastIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clickable { onEntryClick(entry.id) }
            ) {
                Text(
                    entry.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (entry.done) palette.muted else palette.inkSecondary,
                    modifier = Modifier
                        .width(44.dp)
                        .padding(top = 6.dp)
                )
                Box(
                    Modifier
                        .width(22.dp)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                ) {
                    Canvas(Modifier.fillMaxHeight().width(22.dp)) {
                        val cx = size.width / 2f
                        val cy = 13.dp.toPx()
                        if (!first) {
                            drawLine(
                                color = palette.outline,
                                start = Offset(cx, 0f),
                                end = Offset(cx, cy - 5.dp.toPx()),
                                strokeWidth = 1.6.dp.toPx()
                            )
                        }
                        if (!last) {
                            drawLine(
                                color = palette.outline,
                                start = Offset(cx, cy + 5.dp.toPx()),
                                end = Offset(cx, size.height),
                                strokeWidth = 1.6.dp.toPx()
                            )
                        }
                        drawCircle(
                            color = if (entry.done) accent.copy(alpha = 0.18f) else palette.card,
                            radius = 5.5.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = if (entry.done) accent else accent.copy(alpha = 0.55f),
                            radius = 3.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp, top = 1.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (entry.done) palette.muted else palette.ink,
                            fontWeight = if (entry.done) FontWeight.Normal else FontWeight.Medium,
                            textDecoration = if (entry.done) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            entry.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    if (onToggle != null) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (entry.done) accent.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { onToggle(entry.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(
                                if (entry.done) RoozyaarIcons.Check else RoozyaarIcons.Plus,
                                contentDescription = null,
                                tint = if (entry.done) accent else palette.muted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
