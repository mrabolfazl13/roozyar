package ir.roozkav.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.Note
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.ui.components.RoozkavChip
import ir.roozkav.app.ui.components.RoozkavEmptyState
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavSearchField
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.navigation.Routes
import ir.roozkav.app.ui.theme.RoozkavTheme

private fun noteDay(updatedAt: Long): Long =
    java.time.Instant.ofEpochMilli(updatedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()

@Composable
fun NotesScreen(
    vm: AppViewModel,
    data: AppData,
    onNavigate: (String) -> Unit
) {
    val palette = RoozkavTheme.colors
    var query by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("همه") }
    val tags = remember(data.notes) { listOf("همه") + data.notes.map { it.tag }.filter { it.isNotBlank() }.distinct() }
    val filtered = remember(data.notes, query, tag) {
        data.notes.filter { note ->
            val matchQuery = query.isBlank() || note.title.contains(query, ignoreCase = true) || note.content.contains(query, ignoreCase = true)
            val matchTag = tag == "همه" || note.tag == tag
            matchQuery && matchTag
        }
    }
    val pinned = filtered.filter { it.pinned }
    val others = filtered.filter { !it.pinned }

    Column(Modifier.fillMaxSize()) {
        RoozkavTopBar(
            title = "یادداشت‌ها",
            subtitle = "ذهن سبک، تصمیم روشن",
            actions = {
                androidx.compose.material3.IconButton(
                    onClick = { onNavigate(Routes.note(0)) },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.primary)
                ) {
                    Icon(RoozkavIcons.Plus, "یادداشت تازه", tint = palette.onPrimary, modifier = Modifier.size(20.dp))
                }
            }
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 154.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    RoozkavSearchField(query, { query = it }, placeholder = "در یادداشت‌ها بگرد…")
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(tags) { item ->
                            RoozkavChip(item, tag == item, onClick = { tag = item })
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
            if (filtered.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    RoozkavEmptyState(
                        icon = RoozkavIcons.Notes,
                        title = if (data.notes.isEmpty()) "اولین صفحه را باز کن" else "یادداشتی پیدا نشد",
                        message = if (data.notes.isEmpty()) "یک فکر، یک جمله، یک لیست. هر چیزی که در ذهنت می‌چرخد را بنویس."
                        else "عبارت یا برچسب دیگری را امتحان کن.",
                        actionLabel = if (data.notes.isEmpty()) "نوشتن یادداشت" else null,
                        onAction = if (data.notes.isEmpty()) ({ onNavigate(Routes.note(0)) }) else null,
                        accent = palette.lavender
                    )
                }
            }
            if (pinned.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(RoozkavIcons.Pin, null, tint = palette.amber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("سنجاق‌شده", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text(PersianDate.toPersianDigits(pinned.size.toString()), style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    }
                }
                items(pinned, key = { it.id }, span = { GridItemSpan(1) }) { note ->
                    NoteTile(note, onClick = { onNavigate(Routes.note(note.id)) }, onPin = { vm.togglePin(note) })
                }
            }
            if (others.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier.padding(top = if (pinned.isEmpty()) 0.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (pinned.isEmpty()) "همه یادداشت‌ها" else "دیگر یادداشت‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            PersianDate.toPersianDigits(others.size.toString()) + " یادداشت",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                }
                items(others, key = { it.id }) { note ->
                    NoteTile(note, onClick = { onNavigate(Routes.note(note.id)) }, onPin = { vm.togglePin(note) })
                }
            }
        }
    }
}

@Composable
private fun NoteTile(note: Note, onClick: () -> Unit, onPin: () -> Unit) {
    val palette = RoozkavTheme.colors
    val noteColor = palette.color(note.color)
    Column(
        Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (palette.isDark) palette.card
                else noteColor.copy(alpha = 0.055f).compositeOver(palette.card)
            )
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(noteColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(RoozkavIcons.Notes, null, tint = noteColor, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPin),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    RoozkavIcons.Pin,
                    if (note.pinned) "برداشتن سنجاق" else "سنجاق",
                    tint = if (note.pinned) palette.amber else palette.muted.copy(alpha = 0.45f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            note.title.ifBlank { "بدون عنوان" },
            style = MaterialTheme.typography.titleSmall,
            color = palette.ink,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            note.content.ifBlank { "خالی" },
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkSecondary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (note.tag.isNotBlank()) {
                Text(
                    note.tag,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = noteColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(noteColor.copy(alpha = 0.10f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                PersianDate.relativeDay(noteDay(note.updatedAt)),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.muted
            )
        }
    }
}
