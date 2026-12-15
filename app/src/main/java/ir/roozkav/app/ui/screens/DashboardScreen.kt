package ir.roozkav.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Task
import ir.roozkav.app.domain.DailyIntelligence
import ir.roozkav.app.domain.SuggestionTargetType
import ir.roozkav.app.ui.components.EditorialHeader
import ir.roozkav.app.ui.components.RoozkavAvatar
import ir.roozkav.app.ui.components.RoozkavButton
import ir.roozkav.app.ui.components.RoozkavButtonVariant
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavGoalCard
import ir.roozkav.app.ui.components.RoozkavHabitCard
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavLogoMark
import ir.roozkav.app.ui.components.RoozkavProgressRing
import ir.roozkav.app.ui.components.RoozkavSectionHeader
import ir.roozkav.app.ui.components.RoozkavSparkline
import ir.roozkav.app.ui.components.RoozkavSuggestionCard
import ir.roozkav.app.ui.components.RoozkavTimeline
import ir.roozkav.app.ui.components.SoftIcon
import ir.roozkav.app.ui.components.TimelineEntry
import ir.roozkav.app.ui.navigation.Routes
import ir.roozkav.app.ui.theme.RoozkavTheme
import java.time.Instant
import java.time.ZoneId

private fun millisToEpochDay(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

private fun lastSevenDaysFocus(data: AppData): List<Int> {
    val today = PersianDate.todayEpochDay()
    return (6 downTo 0).map { offset ->
        val day = today - offset
        data.focusSessions.filter {
            it.completed && millisToEpochDay(it.startedAt) == day
        }.sumOf { it.minutes }
    }
}

@Composable
fun DashboardScreen(
    vm: AppViewModel,
    data: AppData,
    settings: AppSettings,
    onNavigate: (String) -> Unit
) {
    val palette = RoozkavTheme.colors
    val today = PersianDate.todayEpochDay()
    val now = PersianDate.nowMinutes()
    val currentHour = now / 60
    val name = settings.userName.ifBlank { "دوست من" }
    val todayTasks = remember(data.tasks, today) {
        data.tasks.filter { it.dueDate == today }
            .sortedWith(
                compareBy<Task>(
                    { PersianDate.timeToMinutes(it.dueTime) ?: 24 * 60 },
                    { it.completed }
                )
            )
    }
    val doneCount = todayTasks.count { it.completed }
    val progress = if (todayTasks.isEmpty()) 0f else doneCount.toFloat() / todayTasks.size
    val habits = data.habits.filter { !it.archived }
    val doneHabits = habits.count { data.isHabitDone(it.id, today) }
    val activeGoal = data.goals.filter { !it.archived }.minByOrNull { it.targetDate }
    val suggestion = remember(data, today) { DailyIntelligence.suggestion(data, today) }
    val featuredNote = data.notes.firstOrNull { it.pinned } ?: data.notes.maxByOrNull { it.updatedAt }
    val weekFocus = lastSevenDaysFocus(data)
    val weekTotal = weekFocus.sum()
    val weekLabels = (6 downTo 0).map { offset ->
        PersianDate.weekdayShort[PersianDate.weekdayIndex(today - offset)]
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 152.dp)
    ) {
        item {
            Column(Modifier.statusBarsPadding()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoozkavLogoMark(size = 30.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "روزکاو",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "نظمِ آرام، هر روز",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = palette.muted
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.card)
                            .border(1.dp, palette.outlineSoft, CircleShape)
                            .clickable { onNavigate(Routes.SEARCH) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(RoozkavIcons.Search, "جست‌وجو", tint = palette.inkSecondary, modifier = Modifier.size(19.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.card)
                            .border(1.dp, palette.outlineSoft, CircleShape)
                            .clickable { onNavigate(Routes.NOTIFICATIONS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(RoozkavIcons.Bell, "یادآورها", tint = palette.inkSecondary, modifier = Modifier.size(19.dp))
                        if (settings.notificationsEnabled) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 9.dp, end = 9.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.mint)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clickable { onNavigate(Routes.PROFILE) }) {
                        RoozkavAvatar(name = name, size = 40.dp)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    PersianDate.greeting(currentHour) + "، " + name,
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 40.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    PersianDate.format(today),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted
                )
                Spacer(Modifier.height(16.dp))
                HeroCard(
                    progress = progress,
                    done = doneCount,
                    total = todayTasks.size,
                    remaining = todayTasks.size - doneCount,
                    completedHabits = doneHabits,
                    habitsTotal = habits.size,
                    onFocus = { onNavigate(Routes.FOCUS) },
                    onAllTasks = { onNavigate(Routes.TASKS) }
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    QuickTile(
                        icon = RoozkavIcons.Plus,
                        label = "کار تازه",
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate(Routes.task(0)) }
                    QuickTile(
                        icon = RoozkavIcons.Notes,
                        label = "یادداشت",
                        tint = palette.lavender,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate(Routes.NOTES) }
                    QuickTile(
                        icon = RoozkavIcons.Focus,
                        label = "تمرکز",
                        tint = palette.mint,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate(Routes.FOCUS) }
                    QuickTile(
                        icon = RoozkavIcons.Stats,
                        label = "آمار",
                        tint = palette.amber,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate(Routes.STATS) }
                }
                if (suggestion != null) {
                    Spacer(Modifier.height(14.dp))
                    val target = suggestion.target
                    RoozkavSuggestionCard(
                        kicker = suggestion.kicker,
                        title = suggestion.title,
                        message = suggestion.message,
                        actionLabel = suggestion.actionLabel,
                        onAction = {
                            onNavigate(
                                when (target.type) {
                                    SuggestionTargetType.NEW_TASK -> Routes.task(0)
                                    SuggestionTargetType.TASK -> Routes.task(target.id ?: 0)
                                    SuggestionTargetType.HABIT -> Routes.habit(target.id ?: 0)
                                    SuggestionTargetType.GOAL -> Routes.goal(target.id ?: 0)
                                    SuggestionTargetType.FOCUS -> Routes.FOCUS
                                    SuggestionTargetType.TASKS -> Routes.TASKS
                                }
                            )
                        }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(28.dp))
            RoozkavSectionHeader(
                title = "عادت‌های امروز",
                subtitle = if (habits.isEmpty()) "هنوز عادتی نساخته‌ای" else PersianDate.toPersianDigits(doneHabits.toString()) + " از " + PersianDate.toPersianDigits(habits.size.toString()) + " انجام شده",
                actionLabel = "همه",
                onAction = { onNavigate(Routes.HABITS) }
            )
        }
        item {
            Spacer(Modifier.height(12.dp))
            if (habits.isEmpty()) {
                MiniEmpty(
                    icon = RoozkavIcons.Habits,
                    title = "یک عادت کوچک بساز",
                    message = "روزهای پیوسته از یک قدم کوچک شروع می‌شوند.",
                    action = "ساخت عادت"
                ) { onNavigate(Routes.habit(0)) }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(habits, key = { it.id }) { habit ->
                        val week = (6 downTo 0).map { offset ->
                            val day = today - offset
                            day to data.isHabitDone(habit.id, day)
                        }
                        RoozkavHabitCard(
                            habit = habit,
                            doneToday = data.isHabitDone(habit.id, today),
                            streak = data.habitStreak(habit.id),
                            week = week,
                            onToggle = { vm.toggleHabit(habit, today) },
                            onClick = { onNavigate(Routes.habit(habit.id)) },
                            modifier = Modifier.width(248.dp),
                            compact = true
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(28.dp))
            RoozkavSectionHeader(
                title = "خط زمان امروز",
                subtitle = "با ریتم خودت پیش برو",
                actionLabel = "همه وظایف",
                onAction = { onNavigate(Routes.TASKS) }
            )
            Spacer(Modifier.height(12.dp))
        }
        item {
            if (todayTasks.isEmpty()) {
                MiniEmpty(
                    icon = RoozkavIcons.Tasks,
                    title = "امروز خالی و آرام است",
                    message = "یک کار کوچک اضافه کن تا روز شکل بگیرد.",
                    action = "افزودن کار"
                ) { onNavigate(Routes.task(0)) }
            } else {
                NowMarker(now)
                Spacer(Modifier.height(6.dp))
                RoozkavTimeline(
                    entries = todayTasks.take(5).map { task ->
                        TimelineEntry(
                            id = task.id,
                            time = task.dueTime?.let { PersianDate.formatTime(it) } ?: "بدون ساعت",
                            title = task.title,
                            subtitle = task.category.label + if (task.completed) " · انجام شد" else "",
                            done = task.completed,
                            color = when (task.priority) {
                                ir.roozkav.app.data.TaskPriority.HIGH -> palette.coral
                                ir.roozkav.app.data.TaskPriority.MEDIUM -> palette.primary
                                else -> palette.mint
                            }
                        )
                    },
                    onEntryClick = { id -> onNavigate(Routes.task(id)) },
                    onToggle = { id ->
                        data.tasks.firstOrNull { it.id == id }?.let(vm::toggleTask)
                    }
                )
                if (todayTasks.size > 5) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigate(Routes.TASKS) }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            PersianDate.toPersianDigits((todayTasks.size - 5).toString()) + " کار دیگر",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(RoozkavIcons.ArrowForward, null, tint = palette.primary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(26.dp))
            RoozkavSectionHeader(
                title = "هدف نزدیک",
                actionLabel = if (activeGoal == null) null else "همه هدف‌ها",
                onAction = if (activeGoal == null) null else ({ onNavigate(Routes.GOALS) })
            )
            Spacer(Modifier.height(12.dp))
            if (activeGoal == null) {
                MiniEmpty(
                    icon = RoozkavIcons.Goals,
                    title = "هدف بعدی‌ات چیست؟",
                    message = "هدف را به گام‌های کوچک بشکن تا ادامه‌دادن آسان شود.",
                    action = "ساخت هدف"
                ) { onNavigate(Routes.goal(0)) }
            } else {
                RoozkavGoalCard(
                    goal = activeGoal,
                    progress = data.goalProgress(activeGoal.id),
                    milestonesDone = data.milestonesOf(activeGoal.id).count { it.done },
                    milestonesTotal = data.milestonesOf(activeGoal.id).size,
                    onClick = { onNavigate(Routes.goal(activeGoal.id)) }
                )
            }
        }

        item {
            Spacer(Modifier.height(26.dp))
            RoozkavSectionHeader(
                title = "از دفترت",
                actionLabel = "همه یادداشت‌ها",
                onAction = { onNavigate(Routes.NOTES) }
            )
            Spacer(Modifier.height(12.dp))
            if (featuredNote == null) {
                MiniEmpty(
                    icon = RoozkavIcons.Notes,
                    title = "یک صفحه برای خودت",
                    message = "فکرها را بیرون بریز؛ ذهن سبک‌تر تصمیم می‌گیرد.",
                    action = "نوشتن یادداشت"
                ) { onNavigate(Routes.note(0)) }
            } else {
                QuoteCard(
                    title = featuredNote.title.ifBlank { "بدون عنوان" },
                    content = featuredNote.content,
                    tag = featuredNote.tag,
                    onClick = { onNavigate(Routes.NOTES) }
                )
            }
        }

        item {
            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.card)
                    .border(1.dp, palette.outlineSoft, RoundedCornerShape(22.dp))
                    .clickable { onNavigate(Routes.STATS) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("تمرکز این هفته", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        PersianDate.toPersianDigits(weekTotal.toString()) + " دقیقه",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "میانگین روزانه " + PersianDate.toPersianDigits((weekTotal / 7).toString()) + " دقیقه",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    RoozkavSparkline(
                        values = weekFocus.map { it.toFloat() },
                        modifier = Modifier.width(112.dp),
                        height = 46.dp,
                        color = palette.mint
                    )
                    Text(weekLabels.joinToString(" "), style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = palette.muted)
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    progress: Float,
    done: Int,
    total: Int,
    remaining: Int,
    completedHabits: Int,
    habitsTotal: Int,
    onFocus: () -> Unit,
    onAllTasks: () -> Unit
) {
    val palette = RoozkavTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroEnd)))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.06f), radius = size.width * 0.42f, center = Offset(size.width * 0.04f, size.height * 0.95f))
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * 0.26f, center = Offset(size.width * 0.9f, -size.height * 0.1f))
            drawCircle(
                color = palette.mint.copy(alpha = 0.28f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.93f, size.height * 0.18f),
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(palette.mint.copy(alpha = 0.8f), radius = 3.dp.toPx(), center = Offset(size.width * 0.11f, size.height * 0.18f))
        }
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "امروز",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onHeroMuted
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (remaining > 0) PersianDate.toPersianDigits(remaining.toString()) + " کار تا آرامش"
                        else "همه کارهای امروز انجام شد",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.onHero,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                RoozkavProgressRing(
                    progress = progress,
                    size = 82.dp,
                    strokeWidth = 7.dp,
                    color = palette.mint,
                    trackColor = Color.White.copy(alpha = 0.14f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            PersianDate.toPersianDigits(done.toString()) + "/" + PersianDate.toPersianDigits(total.toString()),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onHero,
                            fontWeight = FontWeight.Bold
                        )
                        Text("امروز", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = palette.onHeroMuted)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.09f))
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(RoozkavIcons.Leaf, null, tint = palette.mint, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        PersianDate.toPersianDigits(completedHabits.toString()) + " از " + PersianDate.toPersianDigits(habitsTotal.toString()) + " عادت",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onHero
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .clickable(onClick = onFocus)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(RoozkavIcons.Play, null, tint = palette.onHero, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("شروع تمرکز", style = MaterialTheme.typography.labelMedium, color = palette.onHero, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .clickable(onClick = onAllTasks)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(RoozkavIcons.ArrowForward, "همه وظایف", tint = palette.onHeroMuted, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = RoozkavTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = if (palette.isDark) 0.18f else 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = palette.inkSecondary)
    }
}

@Composable
private fun NowMarker(nowMinutes: Int) {
    val palette = RoozkavTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(5.dp).clip(CircleShape).background(palette.coral))
        Spacer(Modifier.width(5.dp))
        Text(
            "اکنون · " + PersianDate.clock(nowMinutes / 60, nowMinutes % 60),
            style = MaterialTheme.typography.labelSmall,
            color = palette.coral
        )
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f).height(1.dp).background(palette.coral.copy(alpha = 0.25f)))
    }
}

@Composable
private fun MiniEmpty(
    icon: ImageVector,
    title: String,
    message: String,
    action: String,
    onClick: () -> Unit
) {
    val palette = RoozkavTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card)
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SoftIcon(icon, palette.primary, size = 40)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.ink, fontWeight = FontWeight.Medium)
                Text(message, style = MaterialTheme.typography.bodySmall, color = palette.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(10.dp))
        RoozkavButton(action, onClick, compact = true, variant = RoozkavButtonVariant.TONAL)
    }
}

@Composable
private fun QuoteCard(title: String, content: String, tag: String, onClick: () -> Unit) {
    val palette = RoozkavTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.card)
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(RoozkavIcons.Quote, null, tint = palette.amber, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            if (tag.isNotBlank()) {
                Text(tag, style = MaterialTheme.typography.labelSmall, color = palette.amber)
            }
            Spacer(Modifier.weight(1f))
            Text(PersianDate.toPersianDigits("یادداشت"), style = MaterialTheme.typography.labelSmall, color = palette.muted.copy(alpha = 0.6f))
        }
        Spacer(Modifier.height(9.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
        if (content.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                content,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 23.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.height(1.dp).weight(1f).background(palette.outlineSoft))
            Spacer(Modifier.width(10.dp))
            Text("ادامه", style = MaterialTheme.typography.labelSmall, color = palette.primary)
            Spacer(Modifier.width(3.dp))
            Icon(RoozkavIcons.ArrowForward, null, tint = palette.primary, modifier = Modifier.size(13.dp))
        }
    }
}