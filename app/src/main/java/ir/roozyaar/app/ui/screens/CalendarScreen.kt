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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.data.Task
import ir.roozyaar.app.ui.components.JalaliMonthGrid
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.MonthSwitcher
import ir.roozyaar.app.ui.components.RoozyaarBottomSheet
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarEmptyState
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarTaskItem
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun CalendarScreen(
    vm: AppViewModel,
    data: AppData,
    onNavigate: (String) -> Unit
) {
    val palette = RoozyaarTheme.colors
    val today = PersianDate.todayEpochDay()
    val todayDate = PersianDate.fromEpochDay(today)
    var year by remember { mutableIntStateOf(todayDate.year) }
    var month by remember { mutableIntStateOf(todayDate.month) }
    var selectedDay by remember { mutableLongStateOf(today) }
    var showAdd by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }

    val monthTasks = remember(data.tasks, year, month) {
        data.tasks.filter {
            val d = PersianDate.fromEpochDay(it.dueDate)
            d.year == year && d.month == month
        }
    }
    val marked = remember(monthTasks) { monthTasks.map { it.dueDate }.toSet() }
    val selectedTasks = remember(data.tasks, selectedDay) {
        data.tasks.filter { it.dueDate == selectedDay }
            .sortedWith(compareBy({ it.completed }, { PersianDate.timeToMinutes(it.dueTime) ?: 24 * 60 }))
    }
    val monthDone = monthTasks.count { it.completed }

    fun goToday() {
        selectedDay = today
        year = todayDate.year
        month = todayDate.month
    }

    Column(Modifier.fillMaxSize()) {
        RoozyaarTopBar(
            title = "تقویم",
            subtitle = "نگاه ماهانه به زمانت",
            actions = {
                RoozyaarIconButton(
                    RoozyaarIcons.Calendar,
                    "امروز",
                    { goToday() },
                    tint = palette.primary,
                    container = palette.primary.copy(alpha = 0.10f)
                )
                RoozyaarIconButton(
                    RoozyaarIcons.Plus,
                    "کار تازه",
                    { showAdd = true },
                    tint = palette.onPrimary,
                    container = palette.primary
                )
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 154.dp)
        ) {
            item {
                RoozyaarCard(contentPadding = PaddingValues(16.dp)) {
                    MonthSwitcher(
                        year = year,
                        month = month,
                        onPrevious = {
                            if (month == 1) { month = 12; year-- } else month--
                        },
                        onNext = {
                            if (month == 12) { month = 1; year++ } else month++
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    JalaliMonthGrid(
                        year = year,
                        month = month,
                        selectedEpochDay = selectedDay,
                        onSelect = {
                            selectedDay = it
                            val d = PersianDate.fromEpochDay(it)
                            if (d.year != year || d.month != month) {
                                year = d.year
                                month = d.month
                            }
                        },
                        markedDays = marked
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(5.dp).clip(RoundedCornerShape(3.dp)).background(palette.mint))
                            Spacer(Modifier.width(5.dp))
                            Text("روزهای دارای کار", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(5.dp).clip(RoundedCornerShape(3.dp)).background(palette.coral))
                            Spacer(Modifier.width(5.dp))
                            Text("جمعه", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile(
                        value = PersianDate.toPersianDigits(monthTasks.size.toString()),
                        label = "کار در این ماه",
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = PersianDate.toPersianDigits(monthDone.toString()),
                        label = "انجام‌شده",
                        icon = RoozyaarIcons.CheckCircle,
                        tint = palette.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            PersianDate.relativeDay(selectedDay),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.ink,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            PersianDate.format(selectedDay),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                    RoozyaarChip(
                        label = PersianDate.toPersianDigits(selectedTasks.size.toString()) + " کار",
                        selected = false,
                        onClick = { showAdd = true }
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (selectedTasks.isEmpty()) {
                item {
                    RoozyaarEmptyState(
                        icon = RoozyaarIcons.Calendar,
                        title = "این روز هنوز باز است",
                        message = "برای " + PersianDate.relativeDay(selectedDay) + " یک کار کوچک بگذار؛ نه بیشتر.",
                        actionLabel = "افزودن کار به این روز",
                        onAction = { newTitle = ""; showAdd = true }
                    )
                }
            } else {
                items(selectedTasks, key = { it.id }) { task ->
                    RoozyaarTaskItem(
                        task = task,
                        onToggle = { vm.toggleTask(task) },
                        onClick = { onNavigate(Routes.task(task.id)) },
                        showDate = false,
                        modifier = Modifier.padding(bottom = 9.dp)
                    )
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    RoozyaarButton(
                        "افزودن کار دیگر برای این روز",
                        { newTitle = ""; showAdd = true },
                        variant = RoozyaarButtonVariant.OUTLINED,
                        icon = RoozyaarIcons.Plus,
                        fullWidth = true,
                        compact = true
                    )
                }
            }
        }
    }

    if (showAdd) {
        RoozyaarBottomSheet(onDismiss = { showAdd = false }) {
            Text(
                "کار تازه برای " + PersianDate.relativeDay(selectedDay),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                PersianDate.format(selectedDay),
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted
            )
            Spacer(Modifier.height(16.dp))
            RoozyaarTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                placeholder = "مثلاً: تماس با مادر",
                singleLine = true,
                label = "عنوان کار",
                error = if (newTitle.isBlank()) null else null
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "بعد از ساخت می‌توانی اولویت، دسته و ساعت را هم اضافه کنی.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoozyaarButton(
                    "انصراف",
                    { showAdd = false },
                    modifier = Modifier.weight(1f),
                    variant = RoozyaarButtonVariant.OUTLINED,
                    compact = true
                )
                RoozyaarButton(
                    "افزودن",
                    {
                        if (newTitle.isNotBlank()) {
                            val created = vm.saveTask(Task(title = newTitle.trim(), dueDate = selectedDay))
                            newTitle = ""
                            showAdd = false
                            onNavigate(Routes.task(created.id))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = newTitle.isNotBlank(),
                    compact = true
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
