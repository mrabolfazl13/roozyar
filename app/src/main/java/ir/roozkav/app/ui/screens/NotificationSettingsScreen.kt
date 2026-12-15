package ir.roozkav.app.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.notifications.ReminderScheduler
import ir.roozkav.app.notifications.TaskReminderScheduler
import ir.roozkav.app.ui.components.RoozkavButton
import ir.roozkav.app.ui.components.RoozkavButtonVariant
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavSettingRow
import ir.roozkav.app.ui.components.RoozkavSwitch
import ir.roozkav.app.ui.components.RoozkavTimePickerSheet
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.components.RoozkavToggleRow
import ir.roozkav.app.ui.theme.RoozkavTheme

@Composable
fun NotificationSettingsScreen(
    vm: AppViewModel,
    settings: AppSettings,
    onBack: () -> Unit
) {
    val palette = RoozkavTheme.colors
    val context = LocalContext.current
    var showTime by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        vm.updateSettings { it.copy(notificationsEnabled = granted) }
    }
    fun setEnabled(enabled: Boolean) {
        if (enabled && Build.VERSION.SDK_INT >= 33 && !permissionGranted) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.updateSettings { it.copy(notificationsEnabled = enabled) }
        }
    }

    /** Turning exact task reminders on may require the user to grant the alarm permission. */
    fun enableTaskReminders(enabled: Boolean) {
        vm.updateSettings { it.copy(taskReminders = enabled) }
        if (!enabled) return
        val manager = context.getSystemService(android.content.Context.ALARM_SERVICE) as AlarmManager
        if (!TaskReminderScheduler.canScheduleExact(manager) && Build.VERSION.SDK_INT >= 31) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:" + context.packageName)
                    }
                )
            }
        }
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozkavTopBar(
            title = "یادآورها",
            subtitle = "یک تپش آرام در روز",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (settings.notificationsEnabled) palette.heroStart
                        else palette.card
                    )
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (settings.notificationsEnabled) palette.mint.copy(alpha = 0.18f)
                            else palette.primary.copy(alpha = 0.10f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        RoozkavIcons.Bell,
                        null,
                        tint = if (settings.notificationsEnabled) palette.mint else palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (settings.notificationsEnabled) "یادآورها روشن‌اند" else "یادآورها خاموش‌اند",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (settings.notificationsEnabled) palette.onHero else palette.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (settings.notificationsEnabled)
                            "هر روز ساعت " + PersianDate.clock(settings.reminderHour, settings.reminderMinute)
                        else "یک اعلان کوتاه، برای اینکه یادت نرود",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (settings.notificationsEnabled) palette.onHeroMuted else palette.muted
                    )
                }
                RoozkavSwitch(checked = settings.notificationsEnabled, onCheckedChange = { setEnabled(it) })
            }
            if (!permissionGranted && Build.VERSION.SDK_INT >= 33) {
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.amber.copy(alpha = 0.10f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(RoozkavIcons.Info, null, tint = palette.amber, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "اجازه اعلان را هنوز نداده‌ای. با روشن کردن، اندروید از تو اجازه می‌گیرد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("نوع یادآوری", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozkavCard(contentPadding = PaddingValues(0.dp)) {
                RoozkavToggleRow(
                    title = "کارهای امروز",
                    subtitle = "خلاصه کارهای باقی‌مانده",
                    checked = settings.taskReminders,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(taskReminders = it) } },
                    icon = RoozkavIcons.Tasks,
                    iconTint = palette.primary,
                    enabled = settings.notificationsEnabled
                )
                NotificationDivider()
                RoozkavToggleRow(
                    title = "عادت‌ها",
                    subtitle = "یادآوری عادت‌های انجام‌نشده",
                    checked = settings.habitReminders,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(habitReminders = it) } },
                    icon = RoozkavIcons.Leaf,
                    iconTint = palette.mint,
                    enabled = settings.notificationsEnabled
                )
                NotificationDivider()
                RoozkavToggleRow(
                    title = "یادآور دقیق کارها",
                    subtitle = "برای هر کارِ دارای ساعت، یک اعلان در همان ساعت",
                    checked = settings.taskReminders,
                    onCheckedChange = { enableTaskReminders(it) },
                    icon = RoozkavIcons.Clock,
                    iconTint = palette.amber,
                    enabled = settings.notificationsEnabled
                )
                NotificationDivider()
                RoozkavToggleRow(
                    title = "گزارش هفتگی",
                    subtitle = "جمعه‌ها ساعت ۱۹",
                    checked = settings.weeklyReport,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(weeklyReport = it) } },
                    icon = RoozkavIcons.Stats,
                    iconTint = palette.lavender,
                    enabled = settings.notificationsEnabled
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("زمان و سکوت", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozkavCard(contentPadding = PaddingValues(0.dp)) {
                RoozkavSettingRow(
                    title = "ساعت یادآوری",
                    subtitle = "هر روز، همین ساعت",
                    icon = RoozkavIcons.Clock,
                    trailingText = PersianDate.clock(settings.reminderHour, settings.reminderMinute),
                    enabled = settings.notificationsEnabled,
                    onClick = { if (settings.notificationsEnabled) showTime = true }
                )
                NotificationDivider()
                RoozkavSettingRow(
                    title = "ساعت سکوت",
                    subtitle = "بین ۲۲ تا ۷ صبح اعلان نفرست",
                    icon = RoozkavIcons.Moon,
                    showChevron = false,
                    trailing = {
                        RoozkavSwitch(
                            checked = settings.quietHours,
                            onCheckedChange = { vm.updateSettings { s -> s.copy(quietHours = it) } },
                            enabled = settings.notificationsEnabled
                        )
                    }
                )
            }
            Spacer(Modifier.height(18.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surfaceVariant.copy(alpha = 0.45f))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(RoozkavIcons.Heart, null, tint = palette.coral, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("روزکاو زیاد حرف نمی‌زند", style = MaterialTheme.typography.labelMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "در روز فقط یک یادآور اصلی می‌فرستیم؛ اگرکاری انجام شده باشد، اعلان اضافه نمی‌فرستیم. ساعت سکوت برای آرامش شبانه است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )
            }
            Spacer(Modifier.height(18.dp))
            if (!settings.notificationsEnabled) {
                RoozkavButton(
                    "روشن کردن یادآورها",
                    { setEnabled(true) },
                    fullWidth = true,
                    icon = RoozkavIcons.Bell,
                    variant = RoozkavButtonVariant.PRIMARY
                )
            } else {
                if (permissionGranted) {
                    RoozkavButton(
                        "ارسال یک یادآور آزمایشی",
                        { ReminderScheduler.showTest(context) },
                        fullWidth = true,
                        variant = RoozkavButtonVariant.TONAL,
                        icon = RoozkavIcons.Bell
                    )
                    Spacer(Modifier.height(8.dp))
                }
                RoozkavButton(
                    "خاموش کردن یادآورها",
                    { vm.updateSettings { it.copy(notificationsEnabled = false) } },
                    fullWidth = true,
                    variant = RoozkavButtonVariant.OUTLINED,
                    icon = RoozkavIcons.Close
                )
            }
        }
    }

    if (showTime) {
        RoozkavTimePickerSheet(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            onDismiss = { showTime = false },
            onSelect = { hour, minute ->
                vm.updateSettings { it.copy(reminderHour = hour, reminderMinute = minute) }
                showTime = false
            }
        )
    }
}

@Composable
private fun NotificationDivider() {
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(RoozkavTheme.colors.outlineSoft))
}
