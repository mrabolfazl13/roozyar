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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarEmptyState
import ir.roozyaar.app.ui.components.RoozyaarHabitCard
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarProgressRing
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

private val habitFilters = listOf("همه", "مانده امروز", "انجام‌شده")

@Composable
fun HabitsScreen(
    vm: AppViewModel,
    data: AppData,
    onNavigate: (String) -> Unit
) {
    val palette = RoozyaarTheme.colors
    val today = PersianDate.todayEpochDay()
    var filter by remember { mutableStateOf("همه") }
    val habits = data.habits.filter { !it.archived }.sortedBy { it.sortOrder }
    val doneToday = habits.count { data.isHabitDone(it.id, today) }
    val bestStreak = habits.maxOfOrNull { data.habitStreak(it.id) } ?: 0
    val progress = if (habits.isEmpty()) 0f else doneToday.toFloat() / habits.size
    val visible = when (filter) {
        "مانده امروز" -> habits.filter { !data.isHabitDone(it.id, today) }
        "انجام‌شده" -> habits.filter { data.isHabitDone(it.id, today) }
        else -> habits
    }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = "عادت‌ها",
            subtitle = "روزهای پیوسته، ساخته می‌شوند",
            actions = {
                androidx.compose.material3.IconButton(
                    onClick = { onNavigate(Routes.habit(0)) },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.primary)
                ) {
                    Icon(RoozyaarIcons.Plus, "عادت تازه", tint = palette.onPrimary, modifier = Modifier.size(20.dp))
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 154.dp)
        ) {
            item {
                RoozyaarCard(
                    color = if (palette.isDark) palette.cardElevated else palette.card,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("امروز، " + PersianDate.weekdayNames[PersianDate.weekdayIndex(today)], style = MaterialTheme.typography.labelMedium, color = palette.muted)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (habits.isEmpty()) "شروع یک عادت" else if (doneToday == habits.size) "همه‌چیز کامل است" else PersianDate.toPersianDigits((habits.size - doneToday).toString()) + " عادت مانده",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.ink,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "کوچک بمان، پیوسته بمان.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.muted
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.mint)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "بهترین زنجیره: " + PersianDate.toPersianDigits(bestStreak.toString()) + " روز",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                        RoozyaarProgressRing(
                            progress = progress,
                            size = 100.dp,
                            strokeWidth = 8.dp,
                            color = palette.mint,
                            trackColor = palette.outlineSoft
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    PersianDate.toPersianDigits(doneToday.toString()) + "/" + PersianDate.toPersianDigits(habits.size.toString()),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("امروز", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        value = PersianDate.toPersianDigits(habits.size.toString()),
                        label = "عادت فعال",
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(bestStreak.toString()),
                        label = "روز پیوسته",
                        icon = RoozyaarIcons.Flame,
                        tint = palette.amber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(habits.sumOf { data.habitStreak(it.id) }.toString()),
                        label = "مجموع زنجیره",
                        tint = palette.mint,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(18.dp))
                if (habits.isNotEmpty()) {
                    Text("هفته تو", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(9.dp))
                    WeekMatrix(
                        data = data,
                        habits = habits.take(4),
                        onToggle = { habit, day -> vm.toggleHabit(habit, day) }
                    )
                    Spacer(Modifier.height(20.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    habitFilters.forEach { label ->
                        RoozyaarChip(label, filter == label, onClick = { filter = label })
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            if (visible.isEmpty()) {
                item {
                    RoozyaarEmptyState(
                        icon = RoozyaarIcons.Habits,
                        title = if (habits.isEmpty()) "با یک عادت کوچک شروع کن" else "برای امروز تمام شد",
                        message = if (habits.isEmpty()) "دو دقیقه تمرین تنفس، یک لیوان آب یا سه خط نوشتن. همین کافی است."
                        else "همه عادت‌های امروز را انجام دادی؛ فردا دوباره ادامه بده.",
                        actionLabel = if (habits.isEmpty()) "ساخت عادت" else null,
                        onAction = if (habits.isEmpty()) ({ onNavigate(Routes.habit(0)) }) else null,
                        accent = palette.mint
                    )
                }
            } else {
                items(visible, key = { it.id }) { habit ->
                    val week = (6 downTo 0).map { offset ->
                        val day = today - offset
                        day to data.isHabitDone(habit.id, day)
                    }
                    RoozyaarHabitCard(
                        habit = habit,
                        doneToday = data.isHabitDone(habit.id, today),
                        streak = data.habitStreak(habit.id),
                        week = week,
                        onToggle = { vm.toggleHabit(habit, today) },
                        onClick = { onNavigate(Routes.habit(habit.id)) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekMatrix(
    data: AppData,
    habits: List<ir.roozyaar.app.data.Habit>,
    onToggle: (ir.roozyaar.app.data.Habit, Long) -> Unit
) {
    val palette = RoozyaarTheme.colors
    val today = PersianDate.todayEpochDay()
    val days = (6 downTo 0).map { today - it }
    RoozyaarCard(contentPadding = PaddingValues(14.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.width(96.dp))
            days.forEach { day ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        PersianDate.weekdayShort[PersianDate.weekdayIndex(day)],
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day == today) palette.primary else palette.muted
                    )
                    Text(
                        PersianDate.toPersianDigits(PersianDate.fromEpochDay(day).day.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day == today) palette.primary else palette.muted.copy(alpha = 0.7f)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        habits.forEach { habit ->
            val color = palette.color(habit.color)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    habit.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(96.dp)
                )
                days.forEach { day ->
                    Box(
                        Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val done = data.isHabitDone(habit.id, day)
                        Box(
                            Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .then(
                                    if (day == today) Modifier.border(
                                        1.dp,
                                        if (done) Color.Transparent else color.copy(alpha = 0.45f),
                                        CircleShape
                                    ) else Modifier
                                )
                                .background(if (done) color else color.copy(alpha = if (palette.isDark) 0.10f else 0.07f))
                                .clickable { onToggle(habit, day) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(RoozyaarIcons.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            } else {
                                Box(Modifier.size(4.dp).clip(CircleShape).background(color.copy(alpha = 0.35f)))
                            }
                        }
                    }
                }
            }
        }
    }
}
