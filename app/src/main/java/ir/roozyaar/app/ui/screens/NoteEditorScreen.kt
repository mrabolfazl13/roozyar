package ir.roozyaar.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.ColorKey
import ir.roozyaar.app.data.Note
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarDialog
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.theme.RoozyaarTheme

private val noteTags = listOf("ایده", "روزانه", "کاری", "شخصی", "آموزش")

@Composable
fun NoteEditorScreen(
    vm: AppViewModel,
    data: AppData,
    noteId: Long,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    val existing = data.notes.firstOrNull { it.id == noteId }
    var title by remember(noteId) { mutableStateOf(existing?.title ?: "") }
    var content by remember(noteId) { mutableStateOf(existing?.content ?: "") }
    var color by remember(noteId) { mutableStateOf(existing?.color ?: ColorKey.LAVENDER) }
    var tag by remember(noteId) { mutableStateOf(existing?.tag ?: "") }
    var pinned by remember(noteId) { mutableStateOf(existing?.pinned ?: false) }
    var showDelete by remember { mutableStateOf(false) }
    val noteColor = palette.color(color)
    val wordCount = content.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    fun persist() {
        if (title.isBlank() && content.isBlank()) {
            onBack()
            return
        }
        val note = existing?.copy(
            title = title.trim(),
            content = content.trim(),
            color = color,
            pinned = pinned,
            tag = tag,
            updatedAt = System.currentTimeMillis()
        ) ?: Note(
            title = title.trim(),
            content = content.trim(),
            color = color,
            pinned = pinned,
            tag = tag
        )
        vm.saveNote(note)
        onBack()
    }

    BackHandler { persist() }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = if (existing == null) "یادداشت تازه" else "ویرایش یادداشت",
            subtitle = if (existing == null) "هر چه در ذهن داری، اینجا" else PersianDate.relativeDay(
                java.time.Instant.ofEpochMilli(existing.updatedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()
            ),
            onBack = { persist() },
            actions = {
                if (existing != null) {
                    RoozyaarIconButton(
                        RoozyaarIcons.Pin,
                        if (pinned) "برداشتن سنجاق" else "سنجاق",
                        { pinned = !pinned },
                        tint = if (pinned) palette.amber else palette.muted,
                        container = if (pinned) palette.amber.copy(alpha = 0.12f) else palette.surfaceVariant
                    )
                    RoozyaarIconButton(
                        RoozyaarIcons.Trash,
                        "حذف",
                        { showDelete = true },
                        tint = palette.coral,
                        container = palette.coral.copy(alpha = 0.10f)
                    )
                }
                RoozyaarIconButton(RoozyaarIcons.Check, "ذخیره", { persist() }, tint = palette.onPrimary, container = palette.primary)
            }
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(noteColor.copy(alpha = if (palette.isDark) 0.13f else 0.08f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(RoozyaarIcons.Quote, null, tint = noteColor, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "این صفحه فقط برای توست",
                    style = MaterialTheme.typography.labelSmall,
                    color = noteColor
                )
                Spacer(Modifier.weight(1f))
                ColorKey.entries.forEach { key ->
                    val c = palette.color(key)
                    Box(
                        Modifier
                            .padding(start = 7.dp)
                            .size(if (color == key) 18.dp else 14.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(if (color == key) Modifier.border(2.dp, palette.ink, CircleShape) else Modifier)
                            .clickable { color = key }
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 38.sp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(noteColor),
                decorationBox = { inner ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                "عنوان یادداشت…",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.muted.copy(alpha = 0.55f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        inner()
                    }
                }
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                noteTags.forEach { item ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (tag == item) noteColor.copy(alpha = 0.16f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (tag == item) noteColor.copy(alpha = 0.35f) else palette.outlineSoft,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable { tag = if (tag == item) "" else item }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            item,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (tag == item) noteColor else palette.muted
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            BasicTextDivider(noteColor)
            Spacer(Modifier.height(14.dp))
            RoozyaarTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = "بنویس… بدون قضاوت، بدون ویرایش. فقط فکرها را روی کاغذ بریز.",
                singleLine = false,
                minHeight = 330.dp,
                textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 29.sp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    PersianDate.toPersianDigits(wordCount.toString()) + " کلمه",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (title.isBlank() && content.isBlank()) "هنوز چیزی نوشته نشده" else "تغییرها با زدن ذخیره ثبت می‌شوند",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.muted.copy(alpha = 0.7f)
                )
            }
            Spacer(Modifier.height(20.dp))
            RoozyaarButton(
                text = if (existing == null) "ذخیره یادداشت" else "ذخیره تغییرها",
                onClick = { persist() },
                fullWidth = true,
                icon = RoozyaarIcons.Check,
                enabled = title.isNotBlank() || content.isNotBlank()
            )
            if (existing != null) {
                Spacer(Modifier.height(8.dp))
                RoozyaarButton(
                    "حذف یادداشت",
                    { showDelete = true },
                    fullWidth = true,
                    variant = RoozyaarButtonVariant.GHOST,
                    icon = RoozyaarIcons.Trash
                )
            }
        }
    }

    if (showDelete && existing != null) {
        RoozyaarDialog(
            title = "یادداشت حذف شود؟",
            message = "«" + existing.title.ifBlank { "بدون عنوان" } + "» برای همیشه پاک می‌شود.",
            confirmLabel = "حذف",
            destructive = true,
            icon = RoozyaarIcons.Trash,
            onConfirm = {
                showDelete = false
                vm.deleteNote(existing)
                onBack()
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun BasicTextDivider(color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color.copy(alpha = 0.25f))
    )
}
