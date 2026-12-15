package ir.roozkav.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Recurrence
import ir.roozkav.app.data.Task
import ir.roozkav.app.data.TaskCategory
import ir.roozkav.app.data.TaskPriority
import ir.roozkav.app.ui.components.RoozkavButton
import ir.roozkav.app.ui.components.RoozkavButtonVariant
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavChip
import ir.roozkav.app.ui.components.RoozkavDatePickerSheet
import ir.roozkav.app.ui.components.RoozkavDialog
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavIconButton
import ir.roozkav.app.ui.components.RoozkavSettingRow
import ir.roozkav.app.ui.components.RoozkavSwitch
import ir.roozkav.app.ui.components.RoozkavTextField
import ir.roozkav.app.ui.components.RoozkavTimePickerSheet
import ir.roozkav.app.ui.components.RoozkavToggleRow
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.theme.RoozkavTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskDetailScreen(
    vm: AppViewModel,
    data: AppData,
    taskId: Long,
    onBack: () -> Unit
) {
    val palette = RoozkavTheme.colors
    val existing = data.task(taskId)
    var title by remember(taskId) { mutableStateOf(existing?.title ?: "") }
    var notes by remember(taskId) { mutableStateOf(existing?.notes ?: "") }
    var dueDate by remember(taskId) { mutableStateOf(existing?.dueDate ?: PersianDate.todayEpochDay()) }
    var dueTime by remember(taskId) { mutableStateOf(existing?.dueTime) }
    var priority by remember(taskId) { mutableStateOf(existing?.priority ?: TaskPriority.MEDIUM) }
    var category by remember(taskId) { mutableStateOf(existing?.category ?: TaskCategory.PERSONAL) }
    var goalId by remember(taskId) { mutableStateOf(existing?.goalId) }
    var completed by remember(taskId) { mutableStateOf(existing?.completed ?: false) }
    var reminderEnabled by remember(taskId) { mutableStateOf(existing?.reminderEnabled ?: false) }
    var recurrence by remember(taskId) { mutableStateOf(existing?.recurrence ?: Recurrence.NONE) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val notificationsOn = settings.notificationsEnabled
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }

    fun save() {
        if (title.isBlank()) {
            titleError = "برای کارت یک عنوان بنویس"
            return
        }
        val task = existing?.copy(
            title = title.trim(),
            notes = notes.trim(),
            dueDate = dueDate,
            dueTime = dueTime,
            priority = priority,
            category = category,
            completed = completed,
            goalId = goalId,
            completedAt = if (completed) (existing.completedAt ?: System.currentTimeMillis()) else null,
            reminderEnabled = reminderEnabled && dueTime != null && !completed,
            recurrence = recurrence
        ) ?: Task(
            title = title.trim(),
            notes = notes.trim(),
            dueDate = dueDate,
            dueTime = dueTime,
            priority = priority,
            category = category,
            goalId = goalId,
            completed = completed,
            reminderEnabled = reminderEnabled && dueTime != null && !completed,
            recurrence = recurrence
        )
        vm.saveTask(task)
        onBack()
    }

    Column(Modifier.fillMaxSize()) {
        RoozkavTopBar(
            title = if (existing == null) "کار تازه" else "جزئیات کار",
            subtitle = if (existing == null) "یک قدم کوچک، شروع روشن" else PersianDate.formatShort(existing.dueDate),
            onBack = onBack,
            actions = {
                if (existing != null) {
                    RoozkavIconButton(
                        RoozkavIcons.Trash,
                        "حذف کار",
                        { showDelete = true },
                        tint = palette.coral,
                        container = palette.coral.copy(alpha = 0.10f)
                    )
                }
                RoozkavIconButton(
                    RoozkavIcons.Check,
                    "ذخیره",
                    { save() },
                    tint = palette.onPrimary,
                    container = palette.primary
                )
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Text(
                "عنوان کار",
                style = MaterialTheme.typography.labelMedium,
                color = palette.muted,
                modifier = Modifier.padding(start = 4.dp, bottom = 7.dp)
            )
            RoozkavTextField(
                value = title,
                onValueChange = { title = it; if (titleError != null) titleError = null },
                placeholder = "مثلاً: نوشتن پیش‌نویس ارائه",
                singleLine = false,
                minHeight = 86.dp,
                error = titleError,
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            if (existing != null) {
                RoozkavCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    RoozkavToggleRow(
                        title = "انجام شده",
                        subtitle = if (completed) "این کار در فهرست کامل‌هاست" else "وقتی تمام شد، علامت بزن",
                        checked = completed,
                        onCheckedChange = { completed = it },
                        icon = RoozkavIcons.CheckCircle,
                        iconTint = if (completed) palette.emerald else palette.muted
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            Text("زمان‌بندی", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(9.dp))
            RoozkavCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                RoozkavSettingRow(
                    title = "تاریخ انجام",
                    subtitle = PersianDate.fromEpochDay(dueDate).weekdayName,
                    icon = RoozkavIcons.Calendar,
                    trailingText = PersianDate.relativeDay(dueDate),
                    onClick = { showDate = true }
                )
                Box(Modifier.padding(horizontal = 16.dp).height(1.dp).fillMaxWidth().background(palette.outlineSoft))
                RoozkavSettingRow(
                    title = "ساعت",
                    subtitle = if (dueTime == null) "اختیاری؛ بدون ساعت" else "یادآور ذهنی برای خودت",
                    icon = RoozkavIcons.Clock,
                    trailingText = dueTime?.let { PersianDate.formatTime(it) } ?: "تعیین کن",
                    showChevron = false,
                    onClick = { showTime = true }
                )
                if (dueTime != null) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { dueTime = null; reminderEnabled = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(RoozkavIcons.Close, null, tint = palette.muted, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("پاک کردن ساعت", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }
                }
            }

            if (dueTime != null) {
                Spacer(Modifier.height(12.dp))
                RoozkavCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    RoozkavToggleRow(
                        title = "یادآور دقیق",
                        subtitle = if (!notificationsOn) {
                            "برای فعال‌کردن، یادآورها را در تنظیمات روشن کن"
                        } else if (reminderEnabled) {
                            "ساعت " + PersianDate.formatTime(dueTime) + " اعلان می‌گیری"
                        } else {
                            "در ساعت تعیین‌شده یک اعلان بگیر"
                        },
                        checked = reminderEnabled && notificationsOn,
                        onCheckedChange = { reminderEnabled = it },
                        icon = RoozkavIcons.Bell,
                        iconTint = if (reminderEnabled) palette.amber else palette.muted,
                        enabled = notificationsOn
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("اهمیت", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                TaskPriority.entries.forEach { item ->
                    val color = when (item) {
                        TaskPriority.HIGH -> palette.coral
                        TaskPriority.MEDIUM -> palette.amber
                        TaskPriority.LOW -> palette.mint
                    }
                    RoozkavChip(
                        label = item.label,
                        selected = priority == item,
                        onClick = { priority = item },
                        showDot = true,
                        dotColor = color
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text("دسته", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(9.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                TaskCategory.entries.forEach { item ->
                    RoozkavChip(
                        label = item.label,
                        selected = category == item,
                        onClick = { category = item },
                        leadingIcon = RoozkavIcons.Drag
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("تکرار", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                if (recurrence != Recurrence.NONE) {
                    Text(
                        "نسخه بعدی خودکار ساخته می‌شود",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Recurrence.entries.forEach { item ->
                    RoozkavChip(
                        label = item.label,
                        selected = recurrence == item,
                        onClick = { recurrence = item },
                        leadingIcon = if (item == Recurrence.NONE) null else RoozkavIcons.Refresh
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("یادداشت", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("اختیاری", style = MaterialTheme.typography.labelSmall, color = palette.muted)
            }
            Spacer(Modifier.height(9.dp))
            RoozkavTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = "جزئیات، لینک یا یک جمله برای یادآوری…",
                singleLine = false,
                minHeight = 120.dp,
                modifier = Modifier.fillMaxWidth()
            )

            if (data.goals.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                Text("هدف مرتبط", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(9.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    RoozkavChip("بدون هدف", goalId == null, onClick = { goalId = null })
                    data.goals.filter { !it.archived }.forEach { goal ->
                        RoozkavChip(
                            goal.title,
                            goalId == goal.id,
                            onClick = { goalId = if (goalId == goal.id) null else goal.id },
                            showDot = true,
                            dotColor = palette.color(goal.color)
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            RoozkavButton(
                text = if (existing == null) "ساختن کار" else "ذخیره تغییرها",
                onClick = { save() },
                fullWidth = true,
                icon = RoozkavIcons.Check,
                variant = RoozkavButtonVariant.PRIMARY
            )
            Spacer(Modifier.height(10.dp))
            Text(
                if (existing == null) "می‌توانی بعداً جزئیات را کامل کنی." else "آخرین ویرایش: " + PersianDate.toPersianDigits(
                    java.time.Instant.ofEpochMilli(existing.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
                ),
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDate) {
        RoozkavDatePickerSheet(
            initialEpochDay = dueDate,
            onDismiss = { showDate = false },
            onSelect = { dueDate = it; showDate = false }
        )
    }
    if (showTime) {
        RoozkavTimePickerSheet(
            initialHour = dueTime?.let { PersianDate.timeToMinutes(it) }?.div(60) ?: 9,
            initialMinute = dueTime?.let { PersianDate.timeToMinutes(it) }?.rem(60) ?: 0,
            onDismiss = { showTime = false },
            onSelect = { h, m ->
                dueTime = PersianDate.clockEnglish(h, m)
                showTime = false
            }
        )
    }
    if (showDelete && existing != null) {
        RoozkavDialog(
            title = "این کار حذف شود؟",
            message = "«" + existing.title + "» از فهرست پاک می‌شود. تا چند لحظه می‌توانی بازگردانی کنی.",
            confirmLabel = "حذف کار",
            destructive = true,
            icon = RoozkavIcons.Trash,
            onConfirm = {
                showDelete = false
                vm.deleteTaskWithUndo(existing)
                onBack()
            },
            onDismiss = { showDelete = false }
        )
    }
}
