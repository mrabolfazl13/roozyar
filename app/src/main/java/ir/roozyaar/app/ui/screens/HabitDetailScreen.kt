package ir.roozyaar.app.ui.screens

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.ColorKey
import ir.roozyaar.app.data.Habit
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarDialog
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.components.SoftIcon
import ir.roozyaar.app.ui.theme.RoozyaarTheme

private val habitEmojis = listOf("🌿", "📖", "💧", "🚶", "🧘", "☀️", "🏋️", "🎨", "🎧", "✍️")

private fun bestStreak(days: Set<Long>): Int {
    if (days.isEmpty()) return 0
    var best = 0
    for (day in days.sorted()) {
        if (!days.contains(day - 1)) {
            var cursor = day
            var length = 0
            while (days.contains(cursor)) {
                length++
                cursor++
            }
            if (length > best) best = length
        }
    }
    return best
}

@Composable
fun HabitDetailScreen(
    vm: AppViewModel,
    data: AppData,
    habitId: Long,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    val existing = data.habit(habitId)
    var title by remember(habitId) { mutableStateOf(existing?.title ?: "") }
    var note by remember(habitId) { mutableStateOf(existing?.note ?: "") }
    var emoji by remember(habitId) { mutableStateOf(existing?.emoji ?: "🌿") }
    var color by remember(habitId) { mutableStateOf(existing?.color ?: ColorKey.INDIGO) }
    var target by remember(habitId) { mutableIntStateOf(existing?.targetPerWeek ?: 7) }
    var titleError by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    val today = PersianDate.todayEpochDay()
    val habitColor = palette.color(color)
    val logs = remember(existing, data.habitLogs) {
        data.habitLogs.filter { it.habitId == habitId }.map { it.epochDay }.toSet()
    }
    val streak = if (existing != null) data.habitStreak(existing.id) else 0
    val best = bestStreak(logs)
    val last30 = (29 downTo 0).map { today - it }

    fun save() {
        if (title.isBlank()) {
            titleError = "عنوان عادت را بنویس"
            return
        }
        val habit = existing?.copy(
            title = title.trim(),
            note = note.trim(),
            emoji = emoji,
            color = color,
            targetPerWeek = target
        ) ?: Habit(
            title = title.trim(),
            note = note.trim(),
            emoji = emoji,
            color = color,
            targetPerWeek = target
        )
        vm.saveHabit(habit)
        onBack()
    }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = if (existing == null) "عادت تازه" else "عادت من",
            subtitle = if (existing == null) "کوچک شروع کن" else PersianDate.toPersianDigits(streak.toString()) + " روز پیوسته",
            onBack = onBack,
            actions = {
                if (existing != null) {
                    RoozyaarIconButton(
                        RoozyaarIcons.Trash,
                        "حذف عادت",
                        { showDelete = true },
                        tint = palette.coral,
                        container = palette.coral.copy(alpha = 0.10f)
                    )
                }
                RoozyaarIconButton(RoozyaarIcons.Check, "ذخیره", { save() }, tint = palette.onPrimary, container = palette.primary)
            }
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 30.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(habitColor.copy(alpha = if (palette.isDark) 0.12f else 0.07f))
                    .border(1.dp, habitColor.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(habitColor.copy(alpha = if (palette.isDark) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (title.isBlank()) "عادت بی‌نام" else title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        PersianDate.toPersianDigits(target.toString()) + " بار در هفته · " + color.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            RoozyaarTextField(
                value = title,
                onValueChange = { title = it; if (titleError != null) titleError = null },
                label = "عنوان عادت",
                placeholder = "مثلاً: ده دقیقه پیاده‌روی",
                singleLine = true,
                error = titleError
            )
            Spacer(Modifier.height(16.dp))
            Text("نشان", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                habitEmojis.take(6).forEach { item ->
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (emoji == item) habitColor.copy(alpha = 0.18f) else palette.card)
                            .border(
                                1.dp,
                                if (emoji == item) habitColor.copy(alpha = 0.65f) else palette.outlineSoft,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { emoji = item },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                habitEmojis.drop(6).forEach { item ->
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (emoji == item) habitColor.copy(alpha = 0.18f) else palette.card)
                            .border(
                                1.dp,
                                if (emoji == item) habitColor.copy(alpha = 0.65f) else palette.outlineSoft,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { emoji = item },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("رنگ عادت", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ColorKey.entries.forEach { key ->
                    val c = palette.color(key)
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(
                                if (color == key) Modifier.border(2.dp, palette.ink, CircleShape) else Modifier
                            )
                            .clickable { color = key },
                        contentAlignment = Alignment.Center
                    ) {
                        if (color == key) Icon(RoozyaarIcons.Check, key.label, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("چند بار در هفته؟", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..7).forEach { n ->
                    RoozyaarChip(
                        PersianDate.toPersianDigits(n.toString()),
                        target == n,
                        onClick = { target = n }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (target == 7) "هر روز، بدون استثنا" else "انعطاف دارد؛ روزهای جبران هم حساب می‌شوند",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
                modifier = Modifier.padding(start = 4.dp)
            )
            Spacer(Modifier.height(20.dp))
            RoozyaarTextField(
                value = note,
                onValueChange = { note = it },
                label = "چرا این عادت؟",
                placeholder = "یک جمله که یادت بیندازد چرا شروع کردی…",
                singleLine = false,
                minHeight = 96.dp
            )

            if (existing != null) {
                Spacer(Modifier.height(22.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        value = PersianDate.toPersianDigits(streak.toString()),
                        label = "زنجیره فعلی",
                        icon = RoozyaarIcons.Flame,
                        tint = palette.amber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(best.toString()),
                        label = "بهترین زنجیره",
                        tint = palette.mint,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(logs.size.toString()),
                        label = "کل ثبت‌ها",
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("سی روز اخیر", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("برای ثبت، روی روز بزن", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                }
                Spacer(Modifier.height(10.dp))
                RoozyaarCard(contentPadding = PaddingValues(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        last30.chunked(7).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                row.forEach { day ->
                                    val done = logs.contains(day)
                                    Box(
                                        Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    done -> habitColor
                                                    day == today -> habitColor.copy(alpha = 0.14f)
                                                    else -> palette.surfaceVariant.copy(alpha = 0.6f)
                                                }
                                            )
                                            .clickable { vm.toggleHabit(existing, day) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            PersianDate.toPersianDigits(PersianDate.fromEpochDay(day).day.toString()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) Color.White else palette.muted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            RoozyaarButton(
                if (existing == null) "ساختن عادت" else "ذخیره تغییرها",
                { save() },
                fullWidth = true,
                icon = RoozyaarIcons.Check
            )
            if (existing != null) {
                Spacer(Modifier.height(10.dp))
                RoozyaarButton(
                    "حذف عادت",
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
            title = "عادت حذف شود؟",
            message = "همه ثبت‌های «" + existing.title + "» هم پاک می‌شوند. این کار قابل بازگشت نیست.",
            confirmLabel = "حذف عادت",
            destructive = true,
            icon = RoozyaarIcons.Trash,
            onConfirm = {
                showDelete = false
                vm.deleteHabit(existing)
                onBack()
            },
            onDismiss = { showDelete = false }
        )
    }
}
