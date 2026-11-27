package ir.roozyaar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarProgressBar
import ir.roozyaar.app.ui.components.RoozyaarSegmented
import ir.roozyaar.app.ui.components.RoozyaarSparkline
import ir.roozyaar.app.ui.components.RoozyaarStatisticsChart
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.theme.RoozyaarTheme
import java.time.Instant
import java.time.ZoneId

private fun millisDay(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

@Composable
fun StatsScreen(data: AppData, onBack: () -> Unit) {
    val palette = RoozyaarTheme.colors
    val today = PersianDate.todayEpochDay()
    var rangeIndex by remember { mutableStateOf(0) }
    val range = if (rangeIndex == 0) 7 else 30
    val dayList = (range - 1 downTo 0).map { today - it }
    val focusByDay = remember(data.focusSessions, rangeIndex) {
        dayList.associateWith { day ->
            data.focusSessions.filter { it.completed && millisDay(it.startedAt) == day }.sumOf { it.minutes }
        }
    }
    val totalFocus = focusByDay.values.sum()
    val prevFocus = data.focusSessions.filter {
        it.completed && millisDay(it.startedAt) in (today - range * 2 + 1)..(today - range)
    }.sumOf { it.minutes }
    val focusDelta = if (prevFocus == 0) null else ((totalFocus - prevFocus) * 100 / prevFocus)
    val completedTasks = data.tasks.count { task ->
        task.completed && task.completedAt?.let { millisDay(it) in (today - range + 1)..today } == true
    }
    val createdTasks = data.tasks.count { millisDay(it.createdAt) in (today - range + 1)..today }
    val habits = data.habits.filter { !it.archived }
    val habitDone = data.habitLogs.count { it.epochDay in (today - range + 1)..today && habits.any { h -> h.id == it.habitId } }
    val habitPossible = habits.size * range
    val habitRate = if (habitPossible == 0) 0f else habitDone.toFloat() / habitPossible
    val bestDay = focusByDay.maxByOrNull { it.value }?.takeIf { it.value > 0 }
    val chartValues: List<Int>
    val chartLabels: List<String>
    if (rangeIndex == 0) {
        chartValues = dayList.map { focusByDay[it] ?: 0 }
        chartLabels = dayList.map { PersianDate.weekdayShort[PersianDate.weekdayIndex(it)] }
    } else {
        chartValues = dayList.chunked(5).map { chunk -> chunk.sumOf { focusByDay[it] ?: 0 } }
        chartLabels = dayList.chunked(5).map { chunk ->
            PersianDate.toPersianDigits(PersianDate.fromEpochDay(chunk.first()).day.toString())
        }
    }
    val maxFocus = focusByDay.values.maxOrNull() ?: 0
    val averageFocus = totalFocus / range

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozyaarTopBar(
            title = "آمار",
            subtitle = "الگوها را ببین، نه قضاوت",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            RoozyaarSegmented(
                options = listOf("هفت روز", "سی روز"),
                selectedIndex = rangeIndex,
                onSelected = { rangeIndex = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                palette.heroStart,
                                palette.heroEnd
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("زمان تمرکز", style = MaterialTheme.typography.labelMedium, color = palette.onHeroMuted)
                            Spacer(Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    PersianDate.toPersianDigits(totalFocus.toString()),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = palette.onHero,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("دقیقه", style = MaterialTheme.typography.bodyMedium, color = palette.onHeroMuted, modifier = Modifier.padding(bottom = 7.dp))
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (focusDelta != null) {
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background((if (focusDelta >= 0) palette.mint else palette.coral).copy(alpha = 0.18f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            (if (focusDelta >= 0) "+" else "") + PersianDate.toPersianDigits(focusDelta.toString()) + "٪",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (focusDelta >= 0) palette.mint else palette.coral
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("نسبت به دوره قبل", style = MaterialTheme.typography.labelSmall, color = palette.onHeroMuted)
                                } else {
                                    Text("اولین دوره‌ات را می‌سازی", style = MaterialTheme.typography.labelSmall, color = palette.onHeroMuted)
                                }
                            }
                        }
                        RoozyaarSparkline(
                            values = chartValues.map { it.toFloat() },
                            modifier = Modifier.width(110.dp),
                            height = 62.dp,
                            color = palette.mint
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatPill("میانگین روزانه", PersianDate.toPersianDigits(averageFocus.toString()) + " دقیقه", Modifier.weight(1f))
                        StatPill("بهترین روز", if (bestDay == null) "—" else PersianDate.toPersianDigits(bestDay.value.toString()) + " دقیقه", Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            RoozyaarCard(contentPadding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("نمودار تمرکز", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (rangeIndex == 0) "ثانیه‌های عمیق این هفته" else "در بازه‌های پنج‌روزه",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(palette.mint))
                    Spacer(Modifier.width(5.dp))
                    Text("دقیقه", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                }
                Spacer(Modifier.height(14.dp))
                if (totalFocus == 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "با اولین جلسه تمرکز، این نمودار جان می‌گیرد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                } else {
                    RoozyaarStatisticsChart(
                        values = chartValues.map { it.toFloat() },
                        labels = chartLabels,
                        height = 150.dp,
                        barColor = palette.primary,
                        highlightColor = palette.mint
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.card)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(20.dp))
                        .padding(15.dp)
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(palette.emerald.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ir.roozyaar.app.ui.components.RoozyaarIcons.CheckCircle, null, tint = palette.emerald, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(PersianDate.toPersianDigits(completedTasks.toString()), style = MaterialTheme.typography.headlineSmall, color = palette.ink, fontWeight = FontWeight.Bold)
                    Text("کار انجام‌شده", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "از " + PersianDate.toPersianDigits(createdTasks.toString()) + " کار تازه",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = palette.muted.copy(alpha = 0.7f)
                    )
                }
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.card)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(20.dp))
                        .padding(15.dp)
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(palette.mint.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ir.roozyaar.app.ui.components.RoozyaarIcons.Leaf, null, tint = palette.mint, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(PersianDate.toPersianDigits((habitRate * 100).toInt().toString()) + "٪", style = MaterialTheme.typography.headlineSmall, color = palette.ink, fontWeight = FontWeight.Bold)
                    Text("پایبندی به عادت‌ها", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        PersianDate.toPersianDigits(habitDone.toString()) + " ثبت از " + PersianDate.toPersianDigits(habitPossible.toString()),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = palette.muted.copy(alpha = 0.7f)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            RoozyaarCard(contentPadding = PaddingValues(16.dp)) {
                Text("عادت‌های پرتکرار", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text("در " + (if (rangeIndex == 0) "هفت" else "سی") + " روز اخیر", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                Spacer(Modifier.height(12.dp))
                if (habits.isEmpty()) {
                    Text("عادتی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                } else {
                    habits.take(4).forEachIndexed { index, habit ->
                        val done = data.habitLogs.count {
                            it.habitId == habit.id && it.epochDay in (today - range + 1)..today
                        }
                        val ratio = done.toFloat() / range
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(palette.color(habit.color).copy(alpha = 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(habit.emoji, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Row {
                                    Text(habit.title, style = MaterialTheme.typography.bodySmall, color = palette.ink, modifier = Modifier.weight(1f))
                                    Text(
                                        PersianDate.toPersianDigits(done.toString()) + "/" + PersianDate.toPersianDigits(range.toString()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.muted
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                RoozyaarProgressBar(progress = ratio, color = palette.color(habit.color), height = 5.dp)
                            }
                        }
                        if (index != habits.take(4).lastIndex) Spacer(Modifier.height(11.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (bestDay != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(palette.amber.copy(alpha = if (palette.isDark) 0.12f else 0.09f))
                        .border(1.dp, palette.amber.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(ir.roozyaar.app.ui.components.RoozyaarIcons.Flame, null, tint = palette.amber, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("بهترین روزت", style = MaterialTheme.typography.labelSmall, color = palette.amber)
                        Text(
                            PersianDate.relativeDay(bestDay.key) + " · " + PersianDate.toPersianDigits(bestDay.value.toString()) + " دقیقه تمرکز",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text("این ریتم را نگه دار", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.muted)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "آمار برای دیدن الگوهاست، نه برای مقایسه با دیگران.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted.copy(alpha = 0.8f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = RoozyaarTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.onHero.copy(alpha = 0.07f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.onHeroMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = palette.onHero, fontWeight = FontWeight.SemiBold)
    }
}
