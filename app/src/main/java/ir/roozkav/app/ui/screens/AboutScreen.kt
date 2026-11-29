package ir.roozkav.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavLogoMark
import ir.roozkav.app.ui.components.RoozkavSettingRow
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.components.SoftIcon
import ir.roozkav.app.ui.theme.RoozkavTheme

@Composable
fun AboutScreen(onBack: () -> Unit, onCheckUpdate: () -> Unit) {
    val palette = RoozkavTheme.colors
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozkavTopBar(
            title = "درباره",
            subtitle = "روزکاو، نسخه ۱.۰.۰",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(palette.heroStart, palette.heroEnd)))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(palette.lavender, palette.mint))),
                    contentAlignment = Alignment.Center
                ) {
                    RoozkavLogoMark(size = 42.dp, light = true)
                }
                Spacer(Modifier.height(14.dp))
                Text("روزکاو", style = MaterialTheme.typography.headlineMedium, color = palette.onHero, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "نظمِ آرام، هر روز",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onHeroMuted
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.onHero.copy(alpha = 0.10f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("نسخه ۱.۰.۰", style = MaterialTheme.typography.labelSmall, color = palette.onHero)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "روزکاو یک فضای شخصی برای زندگی روزمره است؛ جایی برای کارها، عادت‌ها، هدف‌ها، یادداشت‌ها و تمرکز. طراحی آن ساده و آرام است تا خودِ زندگی، نه اپلیکیشن، در مرکز توجه باشد.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary,
                lineHeight = 26.sp
            )
            Spacer(Modifier.height(22.dp))
            Text("چه چیزی داخل است", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            RoozkavCard(contentPadding = PaddingValues(16.dp)) {
                FeatureRow(RoozkavIcons.Tasks, "برنامه‌ریزی روزانه", "کارها با اولویت، دسته و زمان", palette.primary)
                FeatureDivider()
                FeatureRow(RoozkavIcons.Habits, "عادت‌های پیوسته", "ثبت روزانه و دیدن زنجیره", palette.mint)
                FeatureRow(RoozkavIcons.Goals, "اهداف با گام‌های کوچک", "پیشرفت واقعی، نه ادعایی", palette.lavender)
                FeatureDivider()
                FeatureRow(RoozkavIcons.Notes, "دفتر یادداشت", "فکرها، ایده‌ها و جمله‌های خودت", palette.amber)
                FeatureDivider()
                FeatureRow(RoozkavIcons.Focus, "زمان تمرکز", "تایمر ساده با ثبت جلسه", palette.emerald)
            }
            Spacer(Modifier.height(22.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.mint.copy(alpha = if (palette.isDark) 0.10f else 0.07f))
                    .border(1.dp, palette.mint.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Icon(RoozkavIcons.Lock, null, tint = palette.emerald, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Column {
                    Text("حریم خصوصی واقعی", style = MaterialTheme.typography.titleSmall, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "بدون حساب و بدون Analytics. همه داده‌ها در SQLite روی همین دستگاه ذخیره می‌شوند. تنها درخواست شبکه، مانیفست عمومی و امضاشده به‌روزرسانی است؛ هیچ داده‌ای همراه آن نمی‌رود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("سپاس‌گزاری", style = MaterialTheme.typography.titleMedium, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            RoozkavCard(contentPadding = PaddingValues(0.dp)) {
                RoozkavSettingRow(
                    title = "قلم وزیرمتن",
                    subtitle = "طراحی و توسعه: صابر راستی کردار · مجوز OFL",
                    icon = RoozkavIcons.Edit,
                    showChevron = false,
                    trailingText = "OFL"
                )
                FeatureDivider()
                RoozkavSettingRow(
                    title = "مخزن پروژه",
                    subtitle = "github.com/mrabolfazl13/roozyar",
                    icon = RoozkavIcons.Share,
                    onClick = {
                        runCatching { uriHandler.openUri("https://github.com/mrabolfazl13/roozyar") }
                    }
                )
                FeatureDivider()
                RoozkavSettingRow(
                    title = "بررسی به‌روزرسانی",
                    subtitle = "دریافت امن نسخه تازه از بازار",
                    icon = RoozkavIcons.Download,
                    trailingText = "بررسی",
                    onClick = onCheckUpdate
                )
            }
            Spacer(Modifier.height(26.dp))
            Text(
                "ساخته‌شده با آرامش، برای روزهای تو.",
                style = MaterialTheme.typography.labelMedium,
                color = palette.muted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "روزکاو ۱.۰.۰ · ۱۴۰۴",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color
) {
    val palette = RoozkavTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SoftIcon(icon, tint, size = 38)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.ink, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.muted)
        }
    }
}

@Composable
private fun FeatureDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(RoozkavTheme.colors.outlineSoft))
}