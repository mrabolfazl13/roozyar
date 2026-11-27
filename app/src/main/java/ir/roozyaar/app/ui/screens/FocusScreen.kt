package ir.roozyaar.app.ui.screens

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.MetricTile
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarChip
import ir.roozyaar.app.ui.components.RoozyaarDialog
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarProgressRing
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.theme.LocalHaptics
import ir.roozyaar.app.ui.theme.RoozyaarTheme
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import kotlin.math.ceil

private val focusLabels = listOf("کار عمیق", "مطالعه", "نوشتن", "مرور")
private val presets = listOf(15, 25, 50)

private fun focusDay(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

@Composable
fun FocusScreen(
    vm: AppViewModel,
    data: AppData,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    val view = LocalView.current
    val hapticsOn = LocalHaptics.current
    fun haptic(kind: Int = HapticFeedbackConstants.KEYBOARD_TAP) {
        if (hapticsOn) view.performHapticFeedback(kind)
    }
    val today = PersianDate.todayEpochDay()
    var durationMin by remember { mutableIntStateOf(25) }
    var remaining by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var endAt by remember { mutableLongStateOf(0L) }
    var label by remember { mutableStateOf(focusLabels.first()) }
    var showComplete by remember { mutableStateOf(false) }
    var justCompleted by remember { mutableStateOf(false) }
    val totalSeconds = durationMin * 60
    val progress = if (totalSeconds == 0) 0f else 1f - (remaining.toFloat() / totalSeconds)
    val todaySessions = data.focusSessions.filter { focusDay(it.startedAt) == today && it.completed }
    val todayMinutes = todaySessions.sumOf { it.minutes }
    val weekMinutes = data.focusSessions.filter {
        it.completed && focusDay(it.startedAt) >= today - 6
    }.sumOf { it.minutes }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(250)
            remaining = ceil((endAt - System.currentTimeMillis()) / 1000.0).toInt().coerceAtLeast(0)
        }
        if (running && remaining <= 0) {
            running = false
            vm.recordFocus(durationMin, label, completed = true)
            justCompleted = true
            showComplete = true
            haptic(HapticFeedbackConstants.LONG_PRESS)
            remaining = durationMin * 60
        }
    }

    fun startPause() {
        if (running) {
            running = false
            remaining = ceil((endAt - System.currentTimeMillis()) / 1000.0).toInt().coerceAtLeast(0)
            haptic(HapticFeedbackConstants.CLOCK_TICK)
        } else {
            if (remaining <= 0) remaining = totalSeconds
            endAt = System.currentTimeMillis() + remaining * 1000L
            running = true
            haptic()
        }
    }

    fun reset(minutes: Int) {
        running = false
        durationMin = minutes
        remaining = minutes * 60
        justCompleted = false
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozyaarTopBar(
            title = "تمرکز",
            subtitle = "زمانی فقط برای یک کار",
            onBack = onBack,
            actions = {
                Text(
                    PersianDate.toPersianDigits(todayMinutes.toString()) + " دقیقه امروز",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                presets.forEach { minutes ->
                    RoozyaarChip(
                        PersianDate.toPersianDigits(minutes.toString()) + " دقیقه",
                        durationMin == minutes,
                        onClick = { if (!running) reset(minutes) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroEnd)))
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Color.White.copy(alpha = 0.05f), size.width * 0.5f, Offset(size.width * 0.5f, size.height * 0.34f))
                    drawCircle(
                        palette.mint.copy(alpha = 0.18f),
                        size.width * 0.38f,
                        Offset(size.width * 0.5f, size.height * 0.34f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(palette.mint.copy(alpha = 0.7f), 3.dp.toPx(), Offset(size.width * 0.18f, size.height * 0.18f))
                    drawCircle(Color.White.copy(alpha = 0.35f), 2.dp.toPx(), Offset(size.width * 0.84f, size.height * 0.72f))
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = palette.onHeroMuted)
                    Spacer(Modifier.height(16.dp))
                    RoozyaarProgressRing(
                        progress = progress,
                        size = 224.dp,
                        strokeWidth = 10.dp,
                        color = palette.mint,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                PersianDate.twoDigits(remaining / 60) + ":" +
                                    PersianDate.twoDigits(remaining % 60),
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 46.sp),
                                color = palette.onHero,
                                fontWeight = FontWeight.Light
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (running) "در حال تمرکز" else if (progress > 0f) "متوقف‌شده" else "آماده شروع",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onHeroMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { reset(durationMin) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(RoozyaarIcons.Refresh, "شروع دوباره", tint = palette.onHero, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(28.dp))
                                .background(palette.mint)
                                .clickable { startPause() }
                                .padding(horizontal = 30.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (running) RoozyaarIcons.Pause else RoozyaarIcons.Play,
                                null,
                                tint = palette.onMint,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (running) "توقف" else if (progress > 0f) "ادامه" else "شروع",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onMint,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { if (durationMin > 5) reset(durationMin - 5) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-۵", style = MaterialTheme.typography.labelLarge, color = palette.onHero)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("با شروع، زمان همین‌جا ثبت می‌شود", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.onHeroMuted.copy(alpha = 0.7f))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("قصد این جلسه", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                focusLabels.forEach { item ->
                    RoozyaarChip(item, label == item, onClick = { if (!running) label = item })
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(
                    value = PersianDate.toPersianDigits(todaySessions.size.toString()),
                    label = "جلسه امروز",
                    tint = palette.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    value = PersianDate.toPersianDigits(todayMinutes.toString()),
                    label = "دقیقه امروز",
                    tint = palette.mint,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    value = PersianDate.toPersianDigits(weekMinutes.toString()),
                    label = "دقیقه این هفته",
                    tint = palette.amber,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("جلسه‌های امروز", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(
                    if (todaySessions.isEmpty()) "هنوز جلسه‌ای نیست" else PersianDate.toPersianDigits(todayMinutes.toString()) + " دقیقه",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }
            Spacer(Modifier.height(9.dp))
            if (todaySessions.isEmpty()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.card)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.mint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(RoozyaarIcons.Focus, null, tint = palette.mint, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("یک نشست کوتاه هم کافی است", style = MaterialTheme.typography.bodyMedium, color = palette.ink, fontWeight = FontWeight.Medium)
                            Text("۱۵ دقیقه را انتخاب کن و فقط شروع کن.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                        }
                    }
                }
            } else {
                todaySessions.sortedByDescending { it.startedAt }.take(5).forEach { session ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.card)
                            .border(1.dp, palette.outlineSoft, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(palette.mint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(RoozyaarIcons.Check, null, tint = palette.mint, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(session.label.ifBlank { "تمرکز" }, style = MaterialTheme.typography.bodyMedium, color = palette.ink, fontWeight = FontWeight.Medium)
                            Text(
                                PersianDate.toPersianDigits(session.minutes.toString()) + " دقیقه · " + PersianDate.toPersianDigits(
                                    Instant.ofEpochMilli(session.startedAt).atZone(ZoneId.systemDefault()).toLocalTime().let {
                                        PersianDate.clock(it.hour, it.minute)
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                        }
                        Text("کامل", style = MaterialTheme.typography.labelSmall, color = palette.emerald)
                    }
                }
            }
        }
    }

    if (showComplete) {
        RoozyaarDialog(
            title = if (justCompleted) "یک جلسه کامل شد" else "جلسه تمرکز",
            message = PersianDate.toPersianDigits(durationMin.toString()) + " دقیقه تمرکز ثبت شد. حالا چند نفس عمیق بکش و بدنت را کش بده.",
            confirmLabel = "باشه",
            icon = RoozyaarIcons.CheckCircle,
            onConfirm = { showComplete = false },
            onDismiss = { showComplete = false }
        )
    }
}
