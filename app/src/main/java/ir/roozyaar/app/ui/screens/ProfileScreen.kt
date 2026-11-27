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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarAvatar
import ir.roozyaar.app.ui.components.RoozyaarBottomSheet
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarIconButton
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarSettingRow
import ir.roozyaar.app.ui.components.RoozyaarTextField
import ir.roozyaar.app.ui.components.SoftIcon
import ir.roozyaar.app.ui.navigation.Routes
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun ProfileScreen(
    vm: AppViewModel,
    data: AppData,
    settings: AppSettings,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    var showNameSheet by remember { mutableStateOf(false) }
    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
    val name = settings.userName.ifBlank { "دوست من" }
    val totalFocus = data.focusSessions.filter { it.completed }.sumOf { it.minutes }
    val doneTasks = data.tasks.count { it.completed }
    val bestStreak = data.habits.maxOfOrNull { data.habitStreak(it.id) } ?: 0
    val longestFocus = data.focusSessions.filter { it.completed }.maxOfOrNull { it.minutes } ?: 0

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoozyaarIconButton(
                RoozyaarIcons.ArrowBack,
                "بازگشت",
                onBack,
                container = palette.card,
                tint = palette.ink
            )
            Spacer(Modifier.weight(1f))
            Text("پروفایل", style = MaterialTheme.typography.labelMedium, color = palette.muted)
            Spacer(Modifier.weight(1f))
            RoozyaarIconButton(
                RoozyaarIcons.Settings,
                "تنظیمات",
                { onNavigate(Routes.SETTINGS) },
                container = palette.card,
                tint = palette.ink
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.lavender, palette.primary)
                                )
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(palette.background)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(palette.softColor(ir.roozyaar.app.data.ColorKey.LAVENDER))
                    ) {
                        RoozyaarAvatar(name = name, size = 88.dp, modifier = Modifier.align(Alignment.Center))
                    }
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.card)
                            .border(2.dp, palette.background, CircleShape)
                            .clickable { nameDraft = settings.userName; showNameSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(RoozyaarIcons.Edit, "ویرایش نام", tint = palette.primary, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(name, style = MaterialTheme.typography.headlineSmall, color = palette.ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(
                    "در حال ساختن نسخه‌ی آرام‌تری از خودم",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.mint.copy(alpha = if (palette.isDark) 0.14f else 0.10f))
                        .clickable { nameDraft = settings.userName; showNameSheet = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(RoozyaarIcons.Edit, null, tint = palette.emerald, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ویرایش نام نمایشی", style = MaterialTheme.typography.labelSmall, color = palette.emerald)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.heroStart)
                    .padding(vertical = 16.dp)
            ) {
                ProfileStat(PersianDate.toPersianDigits(doneTasks.toString()), "کار انجام‌شده", Modifier.weight(1f))
                ProfileDivider()
                ProfileStat(PersianDate.toPersianDigits(totalFocus.toString()), "دقیقه تمرکز", Modifier.weight(1f))
                ProfileDivider()
                ProfileStat(PersianDate.toPersianDigits(bestStreak.toString()), "بهترین زنجیره", Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            Text("نشان‌های مسیر", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text("هر نشان، یک عادت کوچک است.", style = MaterialTheme.typography.labelSmall, color = palette.muted)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeCard(
                    icon = RoozyaarIcons.Leaf,
                    title = "شروع‌کننده",
                    caption = if (data.tasks.isNotEmpty() || data.habits.isNotEmpty()) "فعال" else "قفل",
                    unlocked = data.tasks.isNotEmpty() || data.habits.isNotEmpty(),
                    tint = palette.mint,
                    modifier = Modifier.weight(1f)
                )
                BadgeCard(
                    icon = RoozyaarIcons.Flame,
                    title = "زنجیره‌ساز",
                    caption = if (bestStreak >= 7) "هفت روز" else PersianDate.toPersianDigits(bestStreak.toString()) + "/۷",
                    unlocked = bestStreak >= 7,
                    tint = palette.amber,
                    modifier = Modifier.weight(1f)
                )
                BadgeCard(
                    icon = RoozyaarIcons.Focus,
                    title = "تمرکزگر",
                    caption = if (longestFocus >= 25) "۲۵ دقیقه" else PersianDate.toPersianDigits(longestFocus.toString()) + "/۲۵",
                    unlocked = longestFocus >= 25,
                    tint = palette.lavender,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(22.dp))
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarSettingRow(
                    title = "تنظیمات",
                    subtitle = "عمومی، داده‌ها و حریم خصوصی",
                    icon = RoozyaarIcons.Settings,
                    onClick = { onNavigate(Routes.SETTINGS) }
                )
                RowDivider()
                RoozyaarSettingRow(
                    title = "یادآورها",
                    subtitle = if (settings.notificationsEnabled) "روشن، ساعت " + PersianDate.clock(settings.reminderHour, settings.reminderMinute) else "خاموش",
                    icon = RoozyaarIcons.Bell,
                    trailingText = if (settings.notificationsEnabled) "فعال" else "خاموش",
                    onClick = { onNavigate(Routes.NOTIFICATIONS) }
                )
                RowDivider()
                RoozyaarSettingRow(
                    title = "ظاهر و دسترس‌پذیری",
                    subtitle = "تم، اندازه نوشته و حرکت",
                    icon = RoozyaarIcons.Appearance,
                    trailingText = settings.themeMode.label,
                    onClick = { onNavigate(Routes.APPEARANCE) }
                )
                RowDivider()
                RoozyaarSettingRow(
                    title = "پشتیبان‌گیری",
                    subtitle = if (settings.lastBackupAt == 0L) "هنوز نسخه‌ای نگرفته‌ای" else "آخرین نسخه: " + PersianDate.relativeDay(
                        java.time.Instant.ofEpochMilli(settings.lastBackupAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()
                    ),
                    icon = RoozyaarIcons.Backup,
                    onClick = { onNavigate(Routes.BACKUP) }
                )
                RowDivider()
                RoozyaarSettingRow(
                    title = "درباره روزیار",
                    subtitle = "نسخه ۱.۰.۰ · ساخته‌شده با آرامش",
                    icon = RoozyaarIcons.Info,
                    onClick = { onNavigate(Routes.ABOUT) }
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "روزیار جای جایگزینی برای زندگی توست؛ فقط کمی نظم و آرامش.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showNameSheet) {
        RoozyaarBottomSheet(onDismiss = { showNameSheet = false }) {
            Text("نام نمایشی", style = MaterialTheme.typography.titleLarge, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("روزیار با این نام به تو سلام می‌کند.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            Spacer(Modifier.height(16.dp))
            RoozyaarTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it },
                label = "نام",
                placeholder = "مثلاً: ابوالفضل",
                singleLine = true
            )
            Spacer(Modifier.height(18.dp))
            RoozyaarButton(
                "ذخیره نام",
                {
                    vm.updateSettings { it.copy(userName = nameDraft.trim()) }
                    vm.notify(if (nameDraft.isBlank()) "نام نمایشی پاک شد" else "نام نمایشی ذخیره شد")
                    showNameSheet = false
                },
                fullWidth = true,
                enabled = nameDraft != settings.userName
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    val palette = RoozyaarTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = palette.onHero, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.onHeroMuted)
    }
}

@Composable
private fun ProfileDivider() {
    val palette = RoozyaarTheme.colors
    Box(Modifier.width(1.dp).height(34.dp).background(Color.White.copy(alpha = 0.14f)))
}

@Composable
private fun RowDivider() {
    val palette = RoozyaarTheme.colors
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(palette.outlineSoft))
}

@Composable
private fun BadgeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    caption: String,
    unlocked: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val palette = RoozyaarTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, if (unlocked) tint.copy(alpha = 0.25f) else palette.outlineSoft, RoundedCornerShape(18.dp))
            .padding(vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SoftIcon(icon, if (unlocked) tint else palette.muted, size = 38)
        Spacer(Modifier.height(7.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, color = palette.ink, fontWeight = FontWeight.SemiBold)
        Text(
            caption,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = if (unlocked) tint else palette.muted
        )
    }
}
