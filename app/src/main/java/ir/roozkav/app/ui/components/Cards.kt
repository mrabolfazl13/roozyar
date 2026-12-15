package ir.roozkav.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.ColorKey
import ir.roozkav.app.data.Goal
import ir.roozkav.app.data.Habit
import ir.roozkav.app.data.Note
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Recurrence
import ir.roozkav.app.data.Task
import ir.roozkav.app.data.TaskPriority
import ir.roozkav.app.ui.theme.RoozkavTheme

@Composable
fun TaskCheckBox(
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = RoozkavTheme.colors.primary
) {
    val palette = RoozkavTheme.colors
    val bg by animateColorAsState(if (checked) tint else Color.Transparent, tween(180), label = "checkBg")
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.6.dp, if (checked) tint else palette.outline, CircleShape)
            .toggleable(value = checked, onValueChange = { onClick() }, role = Role.Checkbox)
            .semantics { contentDescription = if (checked) "انجام شده" else "انجام نشده" },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                RoozkavIcons.Check,
                contentDescription = null,
                tint = palette.onPrimary,
                modifier = Modifier.size(size * 0.58f)
            )
        }
    }
}

@Composable
fun RoozkavTaskItem(
    task: Task,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
    showDate: Boolean = false,
    compact: Boolean = false
) {
    val palette = RoozkavTheme.colors
    val titleColor by animateColorAsState(
        if (task.completed) palette.muted else palette.ink,
        tween(200), label = "taskTitle"
    )
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> palette.coral
        TaskPriority.MEDIUM -> palette.amber
        TaskPriority.LOW -> palette.mint
    }
    RoozkavCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 14.dp,
            vertical = if (compact) 10.dp else 13.dp
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TaskCheckBox(checked = task.completed, onClick = onToggle)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = titleColor,
                    fontWeight = if (task.completed) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(priorityColor)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        task.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                    if (showDate) {
                        Text("  ·  ", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text(
                            PersianDate.relativeDay(task.dueDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (task.isOverdue) palette.coral else palette.muted
                        )
                    }
                    if (task.dueTime != null) {
                        Text("  ·  ", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Icon(RoozkavIcons.Clock, null, tint = palette.muted, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            PersianDate.formatTime(task.dueTime),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                    if (task.recurrence != Recurrence.NONE) {
                        Text("  ·  ", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Icon(RoozkavIcons.Refresh, null, tint = palette.muted, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            task.recurrence.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                }
            }
            if (task.priority == TaskPriority.HIGH && !task.completed) {
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(palette.coral.copy(alpha = 0.12f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text("فوری", style = MaterialTheme.typography.labelSmall, color = palette.coral)
                }
            }
        }
    }
}

@Composable
fun RoozkavHabitCard(
    habit: Habit,
    doneToday: Boolean,
    streak: Int,
    week: List<Pair<Long, Boolean>>,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = RoozkavTheme.colors
    val habitColor = palette.color(habit.color)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, tween(140), label = "habitScale")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (doneToday) habitColor.copy(alpha = if (palette.isDark) 0.12f else 0.07f)
                else palette.card
            )
            .border(
                1.dp,
                if (doneToday) habitColor.copy(alpha = 0.32f) else palette.outlineSoft,
                RoundedCornerShape(22.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(if (compact) 14.dp else 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(if (compact) 42.dp else 46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(habitColor.copy(alpha = if (palette.isDark) 0.22f else 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Text(habit.emoji, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    habit.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(RoozkavIcons.Flame, null, tint = palette.amber, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        PersianDate.toPersianDigits(streak.toString()) + " روز پیوسته",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                    Text(
                        "  ·  " + PersianDate.toPersianDigits(habit.targetPerWeek.toString()) + " بار در هفته",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (doneToday) habitColor else Color.Transparent)
                    .border(1.6.dp, if (doneToday) habitColor else palette.outline, CircleShape)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (doneToday) RoozkavIcons.Check else RoozkavIcons.Plus,
                    contentDescription = if (doneToday) "لغو انجام" else "ثبت انجام",
                    tint = if (doneToday) Color.White else habitColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        if (!compact) {
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                week.forEach { (epoch, done) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            PersianDate.weekdayShort[PersianDate.weekdayIndex(epoch)],
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done -> habitColor.copy(alpha = 0.9f)
                                        epoch == PersianDate.todayEpochDay() -> palette.surfaceVariant
                                        else -> palette.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(RoozkavIcons.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
                            } else {
                                Text(
                                    PersianDate.toPersianDigits(PersianDate.fromEpochDay(epoch).day.toString()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoozkavGoalCard(
    goal: Goal,
    progress: Float,
    milestonesDone: Int,
    milestonesTotal: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoozkavTheme.colors
    val goalColor = palette.color(goal.color)
    val daysLeft = goal.targetDate - PersianDate.todayEpochDay()
    RoozkavCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(goalColor))
                    Spacer(Modifier.width(6.dp))
                    Text(goal.category.label, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        PersianDate.toPersianDigits(milestonesDone.toString()) + " از " +
                            PersianDate.toPersianDigits(milestonesTotal.toString()) + " گام",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                    Text("  ·  ", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Text(
                        if (daysLeft >= 0) PersianDate.toPersianDigits(daysLeft.toString()) + " روز مانده"
                        else "مهلت گذشته",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (daysLeft < 0) palette.coral else palette.muted
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            RoozkavProgressRing(
                progress = progress,
                size = 62.dp,
                strokeWidth = 6.dp,
                color = goalColor,
                trackColor = palette.outlineSoft
            ) {
                Text(
                    formatPercent(progress),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (milestonesTotal > 0) {
            Spacer(Modifier.height(12.dp))
            RoozkavProgressBar(progress = progress, color = goalColor, height = 5.dp)
        }
    }
}

@Composable
fun RoozkavNoteCard(
    note: Note,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoozkavTheme.colors
    val noteColor = palette.color(note.color)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.card)
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(noteColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(RoozkavIcons.Notes, null, tint = noteColor, modifier = Modifier.size(15.dp))
            }
            Spacer(Modifier.width(8.dp))
            if (note.tag.isNotBlank()) {
                Text(
                    note.tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = noteColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(noteColor.copy(alpha = 0.10f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePin),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    RoozkavIcons.Pin,
                    contentDescription = if (note.pinned) "برداشتن سنجاق" else "سنجاق",
                    tint = if (note.pinned) palette.amber else palette.muted.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            note.title.ifBlank { "بدون عنوان" },
            style = MaterialTheme.typography.titleMedium,
            color = palette.ink,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (note.content.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                note.content,
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 21.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            PersianDate.format(note.updatedAt.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay() }, withWeekday = false),
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted.copy(alpha = 0.8f)
        )
    }
}
@Composable
fun RoozkavSuggestionCard(
    kicker: String,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoozkavTheme.colors
    RoozkavCard(
        modifier = modifier.fillMaxWidth(),
        color = palette.primaryContainer,
        borderColor = palette.outlineSoft,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    RoozkavIcons.Sparkle,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    lineHeight = 20.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        RoozkavButton(
            text = actionLabel,
            onClick = onAction,
            modifier = Modifier.fillMaxWidth(),
            fullWidth = true,
            compact = true
        )
    }
}
