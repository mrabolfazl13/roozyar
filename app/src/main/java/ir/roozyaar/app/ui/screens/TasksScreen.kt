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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.data.Task
import ir.roozyaar.app.data.TaskPriority
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarEmptyState
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarSearchField
import ir.roozyaar.app.ui.components.RoozyaarTaskItem
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

private val taskFilters = listOf("همه", "امروز", "مهم", "گذشته", "انجام‌شده")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    vm: AppViewModel,
    data: AppData,
    onNavigate: (String) -> Unit
) {
    val palette = RoozyaarTheme.colors
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("همه") }
    val today = PersianDate.todayEpochDay()

    val allActive = data.tasks.filter { !it.completed }
    val todayCount = allActive.count { it.dueDate == today }
    val overdueCount = allActive.count { it.dueDate < today }
    val doneCount = data.tasks.count { it.completed }

    val filtered = remember(data.tasks, query, filter, today) {
        data.tasks.filter { task ->
            val matchesQuery = query.isBlank() ||
                task.title.contains(query, ignoreCase = true) ||
                task.notes.contains(query, ignoreCase = true) ||
                task.category.label.contains(query)
            val matchesFilter = when (filter) {
                "امروز" -> task.dueDate == today && !task.completed
                "مهم" -> task.priority == TaskPriority.HIGH && !task.completed
                "گذشته" -> task.dueDate < today && !task.completed
                "انجام‌شده" -> task.completed
                else -> true
            }
            matchesQuery && matchesFilter
        }.sortedWith(
            compareBy<Task>(
                { it.completed },
                { when {
                    it.dueDate < today -> 0
                    it.dueDate == today -> 1
                    it.dueDate == today + 1 -> 2
                    else -> 3
                } },
                { it.dueDate },
                { PersianDate.timeToMinutes(it.dueTime) ?: 24 * 60 }
            )
        )
    }

    val groups: List<Pair<String, List<Task>>> = remember(filtered, filter, today) {
        if (filter == "انجام‌شده") {
            listOf("انجام‌شده" to filtered)
        } else {
            val active = filtered.filter { !it.completed }
            val completed = filtered.filter { it.completed }
            buildList {
                val overdue = active.filter { it.dueDate < today }
                val todayList = active.filter { it.dueDate == today }
                val tomorrow = active.filter { it.dueDate == today + 1 }
                val later = active.filter { it.dueDate > today + 1 }
                if (overdue.isNotEmpty()) add("از دست رفته" to overdue)
                if (todayList.isNotEmpty()) add("امروز" to todayList)
                if (tomorrow.isNotEmpty()) add("فردا" to tomorrow)
                if (later.isNotEmpty()) add("پیشِ رو" to later)
                if (completed.isNotEmpty()) add("انجام‌شده" to completed)
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = "کارها",
            subtitle = PersianDate.format(today),
            actions = {
                RoozyaarIconButton(
                    RoozyaarIcons.Plus,
                    "کار تازه",
                    { onNavigate(Routes.task(0)) },
                    container = palette.primary,
                    tint = palette.onPrimary
                )
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 154.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        value = PersianDate.toPersianDigits(allActive.size.toString()),
                        label = "کار باز",
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(todayCount.toString()),
                        label = "برای امروز",
                        tint = palette.mint,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(doneCount.toString()),
                        label = "انجام‌شده",
                        tint = palette.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
                RoozyaarSearchField(query, { query = it })
                Spacer(Modifier.height(12.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(taskFilters) { label ->
                        RoozyaarChip(
                            label = label,
                            selected = filter == label,
                            onClick = { filter = label },
                            showDot = label == "امروز" && todayCount > 0,
                            dotColor = palette.mint
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            if (filtered.isEmpty()) {
                item {
                    RoozyaarEmptyState(
                        icon = if (query.isNotBlank()) RoozyaarIcons.Search else RoozyaarIcons.Tasks,
                        title = if (query.isNotBlank()) "چیزی پیدا نشد" else if (filter == "انجام‌شده") "هنوز کاری کامل نشده" else "همه‌چیز مرتب است",
                        message = if (query.isNotBlank()) "عبارت دیگری را امتحان کن یا جست‌وجو را پاک کن."
                        else if (filter != "همه") "با این فیلتر کاری نیست. فیلتر را عوض کن."
                        else "اولین کار امروز را اضافه کن؛ کوچک بودنش مهم نیست.",
                        actionLabel = if (query.isBlank()) "افزودن کار" else null,
                        onAction = if (query.isBlank()) ({ onNavigate(Routes.task(0)) }) else null
                    )
                }
            } else {
                groups.forEach { (title, tasks) ->
                    item(key = "header-" + title) {
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 8.dp, top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (title == "از دست رفته") palette.coral else palette.ink,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(palette.surfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    PersianDate.toPersianDigits(tasks.size.toString()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            if (title == "امروز") {
                                Text(
                                    PersianDate.toPersianDigits(tasks.count { !it.completed }.toString()) + " باقی‌مانده",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                        }
                    }
                    items(tasks, key = { t -> "task-" + t.id }) { task ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value != SwipeToDismissBoxValue.Settled) {
                                    vm.deleteTaskWithUndo(task)
                                    true
                                } else false
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(palette.coral.copy(alpha = 0.14f))
                                        .padding(horizontal = 22.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("حذف", style = MaterialTheme.typography.labelMedium, color = palette.coral)
                                        Spacer(Modifier.width(5.dp))
                                        Icon(RoozyaarIcons.Trash, "حذف", tint = palette.coral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            enableDismissFromStartToEnd = true,
                            enableDismissFromEndToStart = true
                        ) {
                            Box(Modifier.padding(bottom = 9.dp)) {
                                RoozyaarTaskItem(
                                    task = task,
                                    onToggle = { vm.toggleTask(task) },
                                    onClick = { onNavigate(Routes.task(task.id)) },
                                    onDelete = { vm.deleteTaskWithUndo(task) },
                                    showDate = title != "امروز"
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
