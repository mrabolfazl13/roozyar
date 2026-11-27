package ir.roozyaar.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.data.JalaliDate
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun JalaliMonthGrid(
    year: Int,
    month: Int,
    selectedEpochDay: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    todayEpochDay: Long = PersianDate.todayEpochDay(),
    markedDays: Set<Long> = emptySet(),
    compact: Boolean = false
) {
    val palette = RoozyaarTheme.colors
    val firstEpoch = PersianDate.epochDayOf(year, month, 1)
    val firstWeekday = PersianDate.weekdayIndex(firstEpoch)
    val days = PersianDate.daysInMonth(year, month)
    val totalCells = ((firstWeekday + days + 6) / 7) * 7
    val rows = totalCells / 7
    val cellHeight = if (compact) 40.dp else 46.dp

    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
            PersianDate.weekdayShort.forEachIndexed { index, label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == 6) palette.coral.copy(alpha = 0.8f) else palette.muted
                )
            }
        }
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val cellIndex = row * 7 + col
                    val day = cellIndex - firstWeekday + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(cellHeight)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day in 1..days) {
                            val epoch = PersianDate.toEpochDay(JalaliDate(year, month, day))
                            val selected = epoch == selectedEpochDay
                            val today = epoch == todayEpochDay
                            val friday = col == 6
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 34.dp else 38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            selected -> palette.primary
                                            today -> palette.primary.copy(alpha = 0.10f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (today && !selected) Modifier.border(1.dp, palette.primary.copy(alpha = 0.35f), CircleShape)
                                        else Modifier
                                    )
                                    .clickable { onSelect(epoch) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        PersianDate.toPersianDigits(day.toString()),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            selected -> palette.onPrimary
                                            friday -> palette.coral
                                            today -> palette.primary
                                            else -> palette.ink
                                        },
                                        fontWeight = if (selected || today) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    if (markedDays.contains(epoch) && !selected) {
                                        Box(
                                            Modifier
                                                .padding(top = 1.dp)
                                                .size(3.dp)
                                                .clip(CircleShape)
                                                .background(palette.mint)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoozyaarDatePicker(
    initialEpochDay: Long,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
    title: String = "انتخاب تاریخ"
) {
    RoozyaarDatePickerSheet(
        initialEpochDay = initialEpochDay,
        onDismiss = onDismiss,
        onSelect = onSelect,
        title = title
    )
}

@Composable
fun RoozyaarDatePickerSheet(
    initialEpochDay: Long,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
    title: String = "انتخاب تاریخ"
) {
    val initial = PersianDate.fromEpochDay(initialEpochDay)
    var year by remember { mutableIntStateOf(initial.year) }
    var month by remember { mutableIntStateOf(initial.month) }
    var selected by remember { mutableStateOf(initialEpochDay) }
    val palette = RoozyaarTheme.colors
    val today = PersianDate.todayEpochDay()

    RoozyaarBottomSheet(onDismiss = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.ink)
                Text(
                    PersianDate.format(selected),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            RoozyaarIconButton(
                icon = RoozyaarIcons.Close,
                contentDescription = "بستن",
                onClick = onDismiss,
                container = palette.surfaceVariant
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoozyaarIconButton(
                icon = RoozyaarIcons.ChevronLeft,
                contentDescription = "ماه بعد",
                onClick = {
                    if (month == 12) { month = 1; year++ } else month++
                },
                container = palette.surfaceVariant.copy(alpha = 0.6f)
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    PersianDate.toPersianDigits(year.toString()),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold
                )
                Text(PersianDate.monthNames[month - 1], style = MaterialTheme.typography.bodyMedium, color = palette.primary)
            }
            RoozyaarIconButton(
                icon = RoozyaarIcons.ChevronLeft,
                contentDescription = "ماه قبل",
                onClick = {
                    if (month == 1) { month = 12; year-- } else month--
                },
                container = palette.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.rotate(180f)
            )
        }
        Spacer(Modifier.height(10.dp))
        JalaliMonthGrid(
            year = year,
            month = month,
            selectedEpochDay = selected,
            onSelect = { selected = it },
            compact = true
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoozyaarChip("امروز", selected == today, onClick = {
                selected = today
                year = PersianDate.today().year
                month = PersianDate.today().month
            }, showDot = true)
            RoozyaarChip("فردا", selected == today + 1, onClick = {
                selected = today + 1
                val d = PersianDate.fromEpochDay(today + 1)
                year = d.year
                month = d.month
            })
            RoozyaarChip("+ یک هفته", false, onClick = {
                selected = today + 7
                val d = PersianDate.fromEpochDay(today + 7)
                year = d.year
                month = d.month
            })
        }
        Spacer(Modifier.height(18.dp))
        RoozyaarButton(
            "تأیید تاریخ",
            { onSelect(selected) },
            modifier = Modifier.fillMaxWidth(),
            icon = RoozyaarIcons.Calendar
        )
    }
}

@Composable
fun RoozyaarTimePickerSheet(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    val palette = RoozyaarTheme.colors
    RoozyaarBottomSheet(onDismiss = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("انتخاب ساعت", style = MaterialTheme.typography.headlineSmall, color = palette.ink)
                Text("ساعت و دقیقه را تنظیم کن", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            }
            RoozyaarIconButton(RoozyaarIcons.Close, "بستن", onDismiss, container = palette.surfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                .background(palette.surfaceVariant.copy(alpha = 0.45f))
                .padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RoozyaarNumberStepper(hour, { hour = it }, 0..23, modifier = Modifier.width(96.dp))
            Text(
                ":",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.muted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            RoozyaarNumberStepper(minute, { minute = it }, 0..59, modifier = Modifier.width(96.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("پیشنهاد سریع", style = MaterialTheme.typography.labelMedium, color = palette.muted)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 9, 12, 18, 20).forEach { h ->
                RoozyaarChip(
                    PersianDate.clock(h, 0),
                    selected = hour == h && minute == 0,
                    onClick = { hour = h; minute = 0 }
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        RoozyaarButton(
            "تأیید ساعت",
            { onSelect(hour, minute) },
            modifier = Modifier.fillMaxWidth(),
            icon = RoozyaarIcons.Clock
        )
    }
}
