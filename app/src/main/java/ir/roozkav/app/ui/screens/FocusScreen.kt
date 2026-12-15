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
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.notifications.FocusTimerService
import ir.roozkav.app.notifications.FocusTimerState
import ir.roozkav.app.notifications.FocusTimerStore
import ir.roozkav.app.ui.components.MetricTile
import ir.roozkav.app.ui.components.RoozkavButton
import ir.roozkav.app.ui.components.RoozkavButtonVariant
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavChip
import ir.roozkav.app.ui.components.RoozkavDialog
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavProgressRing
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.theme.LocalHaptics
import ir.roozkav.app.ui.theme.RoozkavTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId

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
    val palette = RoozkavTheme.colors
    val view = LocalView.current
    val hapticsOn = LocalHaptics.current
    fun haptic(kind: Int = HapticFeedbackConstants.KEYBOARD_TAP) {
        if (hapticsOn) view.performHapticFeedback(kind)
    }
    val today = PersianDate.todayEpochDay()
    val context = LocalContext.current
    var timer by remember { mutableStateOf(FocusTimerStore.load(context)) }
    var durationMin by remember { mutableIntStateOf(timer.durationMin) }
    var label by remember { mutableStateOf(timer.label) }
    var showComplete by remember { mutableStateOf(false) }
    var justCompleted by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(timer.remainingSeconds) }
    val running = timer.running
    val totalSeconds = durationMin * 60
    val progress = if (totalSeconds == 0) 0f else 1f - (remaining.toFloat() / totalSeconds)
    val todaySessions = data.focusSessions.filter { focusDay(it.startedAt) == today && it.completed }
    val todayMinutes = todaySessions.sumOf { it.minutes }
    val weekMinutes = data.focusSessions.filter {
        it.completed && focusDay(it.startedAt) >= today - 6
    }.sumOf { it.minutes }

    // Re-attaching, timing out, and reporting all funnel through here so a session is
    // recorded exactly once even if the screen was gone while the timer finished.
    fun completeSession(state: FocusTimerState) {
        vm.recordFocus(
            minutes = state.durationMin,
            label = state.label,
            completed = true,
            startedAt = state.sessionStartAt.takeIf { it > 0L }
        )
        FocusTimerStore.clear(context)
        FocusTimerService.stop(context)
        timer = FocusTimerStore.state.value
        remaining = state.durationMin * 60
        durationMin = state.durationMin
        justCompleted = true
        showComplete = true
        haptic(HapticFeedbackConstants.LONG_PRESS)
    }

    LaunchedEffect(timer.running, timer.endAt) {
        if (!timer.running) return@LaunchedEffect
        while (true) {
            val state = FocusTimerStore.state.value
            if (!state.running) break
            remaining = state.remainingSeconds
            if (remaining <= 0) {
                completeSession(state)
                break
            }
            delay(500)
        }
    }

    fun startPause() {
        if (timer.running) {
            val paused = timer.copy(
                running = false,
                remainingMs = timer.endAt - System.currentTimeMillis()
            ).let { if (it.remainingMs < 0) it.copy(remainingMs = 0L) else it }
            FocusTimerStore.save(context, paused)
            FocusTimerService.stop(context)
            timer = paused
            remaining = paused.remainingSeconds
            haptic(HapticFeedbackConstants.CLOCK_TICK)
        } else {
            if (remaining <= 0) remaining = totalSeconds
            val now = System.currentTimeMillis()
            val started = timer.copy(
                active = true,
                running = true,
                durationMin = durationMin,
                label = label,
                endAt = now + remaining * 1000L,
                remainingMs = remaining * 1000L,
                sessionStartAt = timer.sessionStartAt.takeIf { it > 0L && timer.active }
                    ?: (now - (totalSeconds - remaining) * 1000L)
            )
            FocusTimerStore.save(context, started)
            FocusTimerService.start(context)
            timer = started
            haptic()
        }
    }

    fun reset(minutes: Int) {
        val cleared = FocusTimerState(durationMin = minutes, label = label, remainingMs = minutes * 60_000L)
        FocusTimerStore.save(context, cleared)
        FocusTimerService.stop(context)
        timer = cleared
        durationMin = minutes
        remaining = minutes * 60
        justCompleted = false
    }

    // Re-attach to a timer that kept running while the screen was gone.
    LaunchedEffect(Unit) {
        val restored = FocusTimerStore.refresh(context)
        timer = restored
        durationMin = restored.durationMin
        label = restored.label
        remaining = restored.remainingSeconds
        // The timer may have finished while the process was dead: record it instead of losing it.
        if (restored.active && restored.endAt > 0L && restored.remainingSeconds <= 0) {
            completeSession(restored)
        }
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozkavTopBar(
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
                    RoozkavChip(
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
                    RoozkavProgressRing(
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
                            Icon(RoozkavIcons.Refresh, "شروع دوباره", tint = palette.onHero, modifier = Modifier.size(19.dp))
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
                                if (running) RoozkavIcons.Pause else RoozkavIcons.Play,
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
                    RoozkavChip(item, label == item, onClick = { if (!running) label = item })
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
                            Icon(RoozkavIcons.Focus, null, tint = palette.mint, modifier = Modifier.size(18.dp))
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
                            Icon(RoozkavIcons.Check, null, tint = palette.mint, modifier = Modifier.size(16.dp))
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
        RoozkavDialog(
            title = if (justCompleted) "یک جلسه کامل شد" else "جلسه تمرکز",
            message = PersianDate.toPersianDigits(durationMin.toString()) + " دقیقه تمرکز ثبت شد. حالا چند نفس عمیق بکش و بدنت را کش بده.",
            confirmLabel = "باشه",
            icon = RoozkavIcons.CheckCircle,
            onConfirm = { showComplete = false },
            onDismiss = { showComplete = false }
        )
    }
}
