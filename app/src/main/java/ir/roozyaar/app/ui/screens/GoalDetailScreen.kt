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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.ColorKey
import ir.roozyaar.app.data.Goal
import ir.roozyaar.app.data.Milestone
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.data.TaskCategory
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarDatePickerSheet
import ir.roozyaar.app.ui.components.RoozyaarDialog
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarProgressRing
import ir.roozyaar.app.ui.components.RoozyaarSettingRow
import ir.roozyaar.app.ui.components.RoozyaarSwitch
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun GoalDetailScreen(
    vm: AppViewModel,
    data: AppData,
    goalId: Long,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    val existing = data.goal(goalId)
    var title by remember(goalId) { mutableStateOf(existing?.title ?: "") }
    var description by remember(goalId) { mutableStateOf(existing?.description ?: "") }
    var targetDate by remember(goalId) { mutableStateOf(existing?.targetDate ?: (PersianDate.todayEpochDay() + 30)) }
    var color by remember(goalId) { mutableStateOf(existing?.color ?: ColorKey.LAVENDER) }
    var category by remember(goalId) { mutableStateOf(existing?.category ?: TaskCategory.PERSONAL) }
    var archived by remember(goalId) { mutableStateOf(existing?.archived ?: false) }
    var steps by remember(goalId) {
        mutableStateOf(
            data.milestonesOf(goalId).map { it }
        )
    }
    var newStep by remember { mutableStateOf("") }
    var showDate by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }
    val goalColor = palette.color(color)
    val progress = if (steps.isEmpty()) 0f else steps.count { it.done }.toFloat() / steps.size
    val daysLeft = targetDate - PersianDate.todayEpochDay()
    val linkedTasks = data.tasks.count { it.goalId == goalId && !it.completed }

    fun save() {
        if (title.isBlank()) {
            titleError = "هدف را یک جمله روشن کن"
            return
        }
        val goal = existing?.copy(
            title = title.trim(),
            description = description.trim(),
            targetDate = targetDate,
            color = color,
            category = category,
            archived = archived
        ) ?: Goal(
            title = title.trim(),
            description = description.trim(),
            targetDate = targetDate,
            color = color,
            category = category
        )
        val saved = vm.saveGoal(goal)
        vm.replaceMilestones(saved.id, steps)
        onBack()
    }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = if (existing == null) "هدف تازه" else "هدف من",
            subtitle = if (existing == null) "مقصد را به گام بشکن" else if (daysLeft < 0) "از موعد گذشته" else PersianDate.toPersianDigits(daysLeft.toString()) + " روز تا موعد",
            onBack = onBack,
            actions = {
                if (existing != null) {
                    RoozyaarIconButton(
                        RoozyaarIcons.Trash,
                        "حذف هدف",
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
            RoozyaarCard(
                color = goalColor.copy(alpha = if (palette.isDark) 0.16f else 0.09f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("پیشرفت هدف", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            PersianDate.toPersianDigits((progress * 100).toInt().toString()) + "٪",
                            style = MaterialTheme.typography.displaySmall,
                            color = palette.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (steps.isEmpty()) "هنوز گامی تعریف نشده" else PersianDate.toPersianDigits(steps.count { it.done }.toString()) + " از " + PersianDate.toPersianDigits(steps.size.toString()) + " گام",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(RoozyaarIcons.Tasks, null, tint = palette.muted, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                PersianDate.toPersianDigits(linkedTasks.toString()) + " کار مرتبط باقی‌مانده",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                        }
                    }
                    RoozyaarProgressRing(
                        progress = progress,
                        size = 90.dp,
                        strokeWidth = 8.dp,
                        color = goalColor,
                        trackColor = goalColor.copy(alpha = 0.18f)
                    ) {
                        Icon(RoozyaarIcons.Goals, null, tint = goalColor, modifier = Modifier.size(30.dp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            RoozyaarTextField(
                value = title,
                onValueChange = { title = it; if (titleError != null) titleError = null },
                label = "عنوان هدف",
                placeholder = "مثلاً: راه‌اندازی کسب‌وکار کوچکم",
                singleLine = false,
                minHeight = 78.dp,
                textStyle = MaterialTheme.typography.headlineSmall,
                error = titleError
            )
            Spacer(Modifier.height(14.dp))
            RoozyaarTextField(
                value = description,
                onValueChange = { description = it },
                label = "چرا این هدف؟",
                placeholder = "تصویرت از رسیدن به این هدف…",
                singleLine = false,
                minHeight = 92.dp
            )
            Spacer(Modifier.height(18.dp))
            Text("زمان و دسته", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(9.dp))
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "تاریخ هدف",
                    subtitle = PersianDate.fromEpochDay(targetDate).weekdayName,
                    icon = RoozyaarIcons.Calendar,
                    trailingText = PersianDate.relativeDay(targetDate),
                    onClick = { showDate = true }
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("دسته", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                TaskCategory.entries.take(4).forEach { item ->
                    RoozyaarChip(item.label, category == item, onClick = { category = item })
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("رنگ", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ColorKey.entries.forEach { key ->
                    val c = palette.color(key)
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(if (color == key) Modifier.border(2.dp, palette.ink, CircleShape) else Modifier)
                            .clickable { color = key },
                        contentAlignment = Alignment.Center
                    ) {
                        if (color == key) Icon(RoozyaarIcons.Check, key.label, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("گام‌های کوچک", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(
                    PersianDate.toPersianDigits(steps.size.toString()) + " گام",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }
            Spacer(Modifier.height(9.dp))
            if (steps.isEmpty()) {
                Text(
                    "هدف بزرگ را به کارهای کوچک و قابل انجام بشکن. هر گام باید در یک نشست قابل انجام باشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(6.dp))
            }
            steps.forEachIndexed { index, step ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.card)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (step.done) goalColor else Color.Transparent)
                            .border(1.5.dp, if (step.done) goalColor else palette.outline, CircleShape)
                            .clickable {
                                steps = steps.toMutableList().also {
                                    it[index] = step.copy(done = !step.done)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (step.done) Icon(RoozyaarIcons.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        step.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (step.done) palette.muted else palette.ink,
                        textDecoration = if (step.done) TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable {
                                steps = steps.toMutableList().also { it.removeAt(index) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(RoozyaarIcons.Close, "حذف گام", tint = palette.muted, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    RoozyaarTextField(
                        value = newStep,
                        onValueChange = { newStep = it },
                        placeholder = "یک گام تازه…",
                        singleLine = true
                    )
                }
                Spacer(Modifier.width(8.dp))
                RoozyaarIconButton(
                    RoozyaarIcons.Plus,
                    "افزودن گام",
                    {
                        if (newStep.isNotBlank()) {
                            val goalKey = if (existing != null) existing.id else 0L
                            steps = steps + Milestone(0, goalKey, newStep.trim(), false, steps.size)
                            newStep = ""
                        }
                    },
                    tint = palette.onPrimary,
                    container = palette.primary
                )
            }

            if (existing != null) {
                Spacer(Modifier.height(18.dp))
                RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                    RoozyaarSettingRow(
                        title = "آرشیو هدف",
                        subtitle = if (archived) "از فهرست فعال پنهان است" else "وقتی تمام شد، کنارش بگذار",
                        icon = RoozyaarIcons.Archive,
                        showChevron = false,
                        trailing = {
                            RoozyaarSwitch(checked = archived, onCheckedChange = { archived = it })
                        }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        value = PersianDate.toPersianDigits(steps.count { it.done }.toString()),
                        label = "گام انجام‌شده",
                        tint = palette.emerald,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits((daysLeft.coerceAtLeast(0)).toString()),
                        label = "روز باقی‌مانده",
                        tint = palette.amber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            RoozyaarButton(
                if (existing == null) "ساختن هدف" else "ذخیره تغییرها",
                { save() },
                fullWidth = true,
                icon = RoozyaarIcons.Check
            )
            if (existing != null) {
                Spacer(Modifier.height(10.dp))
                RoozyaarButton(
                    "حذف هدف",
                    { showDelete = true },
                    fullWidth = true,
                    variant = RoozyaarButtonVariant.GHOST,
                    icon = RoozyaarIcons.Trash
                )
            }
        }
    }

    if (showDate) {
        RoozyaarDatePickerSheet(
            initialEpochDay = targetDate,
            onDismiss = { showDate = false },
            onSelect = { targetDate = it; showDate = false }
        )
    }
    if (showDelete && existing != null) {
        RoozyaarDialog(
            title = "هدف حذف شود؟",
            message = "«" + existing.title + "» و همه گام‌هایش حذف می‌شوند. کارهای مرتبط باقی می‌مانند.",
            confirmLabel = "حذف هدف",
            destructive = true,
            icon = RoozyaarIcons.Trash,
            onConfirm = {
                showDelete = false
                vm.deleteGoal(existing)
                onBack()
            },
            onDismiss = { showDelete = false }
        )
    }
}
