package ir.roozyaar.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.notifications.ReminderScheduler
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarSettingRow
import ir.roozyaar.app.ui.components.RoozyaarSwitch
import ir.roozyaar.app.ui.components.RoozyaarTimePickerSheet
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.components.RoozyaarToggleRow
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun NotificationSettingsScreen(
    vm: AppViewModel,
    settings: AppSettings,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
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

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozyaarTopBar(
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
                        RoozyaarIcons.Bell,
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
                RoozyaarSwitch(checked = settings.notificationsEnabled, onCheckedChange = { setEnabled(it) })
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
                    Icon(RoozyaarIcons.Info, null, tint = palette.amber, modifier = Modifier.size(15.dp))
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
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarToggleRow(
                    title = "کارهای امروز",
                    subtitle = "خلاصه کارهای باقی‌مانده",
                    checked = settings.taskReminders,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(taskReminders = it) } },
                    icon = RoozyaarIcons.Tasks,
                    iconTint = palette.primary,
                    enabled = settings.notificationsEnabled
                )
                NotificationDivider()
                RoozyaarToggleRow(
                    title = "عادت‌ها",
                    subtitle = "یادآوری عادت‌های انجام‌نشده",
                    checked = settings.habitReminders,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(habitReminders = it) } },
                    icon = RoozyaarIcons.Leaf,
                    iconTint = palette.mint,
                    enabled = settings.notificationsEnabled
                )
                NotificationDivider()
                RoozyaarToggleRow(
                    title = "گزارش هفتگی",
                    subtitle = "جمعه‌ها ساعت ۱۹",
                    checked = settings.weeklyReport,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(weeklyReport = it) } },
                    icon = RoozyaarIcons.Stats,
                    iconTint = palette.lavender,
                    enabled = settings.notificationsEnabled
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("زمان و سکوت", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "ساعت یادآوری",
                    subtitle = "هر روز، همین ساعت",
                    icon = RoozyaarIcons.Clock,
                    trailingText = PersianDate.clock(settings.reminderHour, settings.reminderMinute),
                    enabled = settings.notificationsEnabled,
                    onClick = { if (settings.notificationsEnabled) showTime = true }
                )
                NotificationDivider()
                RoozyaarSettingRow(
                    title = "ساعت سکوت",
                    subtitle = "بین ۲۲ تا ۷ صبح اعلان نفرست",
                    icon = RoozyaarIcons.Moon,
                    showChevron = false,
                    trailing = {
                        RoozyaarSwitch(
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
                    Icon(RoozyaarIcons.Heart, null, tint = palette.coral, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("روزیار زیاد حرف نمی‌زند", style = MaterialTheme.typography.labelMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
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
                RoozyaarButton(
                    "روشن کردن یادآورها",
                    { setEnabled(true) },
                    fullWidth = true,
                    icon = RoozyaarIcons.Bell,
                    variant = RoozyaarButtonVariant.PRIMARY
                )
            } else {
                if (permissionGranted) {
                    RoozyaarButton(
                        "ارسال یک یادآور آزمایشی",
                        { ReminderScheduler.showTest(context) },
                        fullWidth = true,
                        variant = RoozyaarButtonVariant.TONAL,
                        icon = RoozyaarIcons.Bell
                    )
                    Spacer(Modifier.height(8.dp))
                }
                RoozyaarButton(
                    "خاموش کردن یادآورها",
                    { vm.updateSettings { it.copy(notificationsEnabled = false) } },
                    fullWidth = true,
                    variant = RoozyaarButtonVariant.OUTLINED,
                    icon = RoozyaarIcons.Close
                )
            }
        }
    }

    if (showTime) {
        RoozyaarTimePickerSheet(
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
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(RoozyaarTheme.colors.outlineSoft))
}
