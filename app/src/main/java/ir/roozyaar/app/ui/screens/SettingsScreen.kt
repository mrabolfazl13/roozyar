package ir.roozyaar.app.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarAvatar
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarDialog
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarSettingRow
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun SettingsScreen(
    vm: AppViewModel,
    data: AppData,
    settings: AppSettings,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onCheckUpdate: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    var showDemoConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozyaarTopBar(
            title = "تنظیمات",
            subtitle = "آن‌طور که راحت‌تری",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.card)
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoozyaarAvatar(settings.userName.ifBlank { "دوست من" }, size = 48.dp)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        settings.userName.ifBlank { "دوست من" },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        PersianDate.toPersianDigits(data.tasks.size.toString()) + " کار · " + PersianDate.toPersianDigits(data.notes.size.toString()) + " یادداشت",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }
                RoozyaarButton("پروفایل", { onNavigate(Routes.PROFILE) }, compact = true, variant = RoozyaarButtonVariant.TONAL)
            }
            Spacer(Modifier.height(20.dp))
            SectionLabel("عمومی")
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "یادآورها و اعلان‌ها",
                    subtitle = if (settings.notificationsEnabled) "فعال" else "خاموش",
                    icon = RoozyaarIcons.Bell,
                    onClick = { onNavigate(Routes.NOTIFICATIONS) }
                )
                Divider()
                RoozyaarSettingRow(
                    title = "ظاهر و دسترس‌پذیری",
                    subtitle = "تم، رنگ، اندازه نوشته و حرکت",
                    icon = RoozyaarIcons.Appearance,
                    trailingText = settings.accent.label,
                    onClick = { onNavigate(Routes.APPEARANCE) }
                )
            }
            Spacer(Modifier.height(20.dp))
            SectionLabel("داده‌ها")
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "پشتیبان‌گیری و بازیابی",
                    subtitle = "فایل JSON قابل انتقال",
                    icon = RoozyaarIcons.Backup,
                    trailingText = if (settings.lastBackupAt == 0L) "بدون نسخه" else "آخرین نسخه",
                    onClick = { onNavigate(Routes.BACKUP) }
                )
                Divider()
                RoozyaarSettingRow(
                    title = "بارگذاری داده‌های نمونه",
                    subtitle = "داده‌های فعلی جایگزین می‌شوند",
                    icon = RoozyaarIcons.Refresh,
                    showChevron = false,
                    onClick = { showDemoConfirm = true }
                )
                Divider()
                RoozyaarSettingRow(
                    title = "پاک کردن همه داده‌ها",
                    subtitle = "بازگشت به روز اول",
                    icon = RoozyaarIcons.Trash,
                    danger = true,
                    showChevron = false,
                    onClick = { showClearConfirm = true }
                )
            }
            Spacer(Modifier.height(20.dp))
            SectionLabel("درباره")
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "درباره روزیار",
                    subtitle = "نسخه ۱.۰.۰",
                    icon = RoozyaarIcons.Info,
                    onClick = { onNavigate(Routes.ABOUT) }
                )
                Divider()
                RoozyaarSettingRow(
                    title = "به‌روزرسانی روزیار",
                    subtitle = "بررسی نسخه تازه در بازار",
                    icon = RoozyaarIcons.Download,
                    trailingText = "بررسی",
                    onClick = onCheckUpdate
                )
                Divider()
                RoozyaarSettingRow(
                    title = "حریم خصوصی",
                    subtitle = "همه داده‌ها فقط روی همین دستگاه",
                    icon = RoozyaarIcons.Shield,
                    onClick = { onNavigate(Routes.ABOUT) }
                )
            }
            Spacer(Modifier.height(24.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.mint.copy(alpha = if (palette.isDark) 0.10f else 0.07f))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(RoozyaarIcons.Lock, null, tint = palette.emerald, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بدون حساب، بدون سرور", style = MaterialTheme.typography.labelMedium, color = palette.emerald, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "روزیار هیچ داده‌ای را به اینترنت نمی‌فرستد. همه چیز در حافظه همین گوشی می‌ماند و با فایل پشتیبان قابل انتقال است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                )
            }
        }
    }

    if (showDemoConfirm) {
        RoozyaarDialog(
            title = "داده‌های نمونه بارگذاری شود؟",
            message = "همه کارها، عادت‌ها، هدف‌ها، یادداشت‌ها و جلسه‌های فعلی پاک می‌شوند و نمونه‌های آماده جای آن‌ها را می‌گیرند.",
            confirmLabel = "بارگذاری نمونه",
            destructive = true,
            icon = RoozyaarIcons.Refresh,
            onConfirm = {
                showDemoConfirm = false
                vm.seedDemo()
            },
            onDismiss = { showDemoConfirm = false }
        )
    }
    if (showClearConfirm) {
        RoozyaarDialog(
            title = "همه داده‌ها پاک شود؟",
            message = "این کار قابل بازگشت نیست. اگر نسخه پشتیبان نداری، پیش از ادامه از داده‌ها نسخه بگیر.",
            confirmLabel = "پاک کردن همه",
            destructive = true,
            icon = RoozyaarIcons.Trash,
            onConfirm = {
                showClearConfirm = false
                vm.clearAll()
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = RoozyaarTheme.colors
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = palette.muted,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun Divider() {
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(RoozyaarTheme.colors.outlineSoft))
}