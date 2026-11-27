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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarEmptyState
import ir.roozyaar.app.ui.components.RoozyaarGoalCard
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarProgressRing
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.components.SoftIcon
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun GoalsScreen(
    vm: AppViewModel,
    data: AppData,
    onNavigate: (String) -> Unit
) {
    val palette = RoozyaarTheme.colors
    var showArchived by remember { mutableStateOf(false) }
    val allGoals = data.goals.sortedBy { it.targetDate }
    val goals = allGoals.filter { it.archived == showArchived }
    val active = allGoals.filter { !it.archived }
    val average = if (active.isEmpty()) 0f else active.fold(0f) { acc, goal -> acc + data.goalProgress(goal.id) } / active.size
    val completed = active.count { data.goalProgress(it.id) >= 1f }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = "اهداف",
            subtitle = "مقصد، فقط یک جهت است",
            actions = {
                androidx.compose.material3.IconButton(
                    onClick = { onNavigate(Routes.goal(0)) },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.primary)
                ) {
                    Icon(RoozyaarIcons.Plus, "هدف تازه", tint = palette.onPrimary, modifier = Modifier.size(20.dp))
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 154.dp)
        ) {
            item {
                RoozyaarCard(
                    color = palette.heroStart,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("نگاه کلی", style = MaterialTheme.typography.labelMedium, color = palette.onHeroMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "مسیرت را\nروشن نگه دار",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.onHero,
                                fontWeight = FontWeight.Bold,
                                lineHeight = MaterialTheme.typography.headlineSmall.lineHeight
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    PersianDate.toPersianDigits(active.size.toString()) + " هدف فعال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onHero
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(Modifier.size(3.dp).clip(CircleShape).background(palette.onHeroMuted))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    PersianDate.toPersianDigits(completed.toString()) + " کامل‌شده",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onHeroMuted
                                )
                            }
                        }
                        RoozyaarProgressRing(
                            progress = average.toFloat(),
                            size = 88.dp,
                            strokeWidth = 8.dp,
                            color = palette.mint,
                            trackColor = palette.onHero.copy(alpha = 0.15f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    PersianDate.toPersianDigits((average.toInt()).toString()) + "٪",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onHero,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("میانگین", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.onHeroMuted)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (active.isNotEmpty()) {
                    Text("افق پیشِ رو", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(9.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(active.take(4), key = { it.id }) { goal ->
                            val daysLeft = goal.targetDate - PersianDate.todayEpochDay()
                            Column(
                                Modifier
                                    .width(132.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.color(goal.color).copy(alpha = if (palette.isDark) 0.14f else 0.08f))
                                    .border(1.dp, palette.color(goal.color).copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                                    .clickable { onNavigate(Routes.goal(goal.id)) }
                                    .padding(12.dp)
                            ) {
                                SoftIcon(RoozyaarIcons.Goals, palette.color(goal.color), size = 30)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    goal.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.ink,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    minLines = 2
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    if (daysLeft < 0) "گذشته" else if (daysLeft == 0L) "امروز" else PersianDate.toPersianDigits(daysLeft.toString()) + " روز مانده",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = palette.color(goal.color)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (showArchived) "آرشیو" else "هدف‌های فعال",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    RoozyaarChip(
                        label = if (showArchived) "فعال" else "آرشیو",
                        selected = showArchived,
                        onClick = { showArchived = !showArchived },
                        leadingIcon = RoozyaarIcons.Archive
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            if (goals.isEmpty()) {
                item {
                    RoozyaarEmptyState(
                        icon = RoozyaarIcons.Goals,
                        title = if (showArchived) "آرشیو خالی است" else "هنوز هدفی نساخته‌ای",
                        message = if (showArchived) "هدف‌های تمام‌شده یا کنارگذاشته‌شده اینجا نگه داشته می‌شوند."
                        else "یک مقصد انتخاب کن و آن را به سه گام کوچک بشکن.",
                        actionLabel = if (showArchived) null else "ساخت هدف",
                        onAction = if (showArchived) null else ({ onNavigate(Routes.goal(0)) }),
                        accent = palette.lavender
                    )
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    RoozyaarGoalCard(
                        goal = goal,
                        progress = data.goalProgress(goal.id),
                        milestonesDone = data.milestonesOf(goal.id).count { it.done },
                        milestonesTotal = data.milestonesOf(goal.id).size,
                        onClick = { onNavigate(Routes.goal(goal.id)) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}
