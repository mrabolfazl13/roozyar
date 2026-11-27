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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.AppViewModel
import ir.roozyaar.app.data.AccentChoice
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.data.ThemeMode
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarButtonVariant
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.components.RoozyaarSegmented
import ir.roozyaar.app.ui.components.RoozyaarSettingRow
import ir.roozyaar.app.ui.components.RoozyaarSwitch
import ir.roozyaar.app.ui.components.RoozyaarToggleRow
import ir.roozyaar.app.ui.components.RoozyaarTopBar
import ir.roozyaar.app.ui.theme.RoozyaarTheme

private fun AccentChoice.previewColor(): Color = when (this) {
    AccentChoice.INDIGO -> Color(0xFF38386C)
    AccentChoice.LAVENDER -> Color(0xFFA495D9)
    AccentChoice.MINT -> Color(0xFF2E9B76)
    AccentChoice.AMBER -> Color(0xFFB07A29)
}

private val fontOptions = listOf(0.9f to "کوچک", 1f to "عادی", 1.1f to "بزرگ", 1.2f to "بزرگ‌تر")
private val themeOptions = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)

@Composable
fun AppearanceSettingsScreen(
    vm: AppViewModel,
    settings: AppSettings,
    onBack: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    var previewAccent by remember(settings.accent) { mutableStateOf(settings.accent) }
    val selectedFont = fontOptions.indexOfFirst { it.first == settings.fontScale }.coerceAtLeast(0)
    val themeIndex = themeOptions.indexOf(settings.themeMode).coerceAtLeast(0)

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozyaarTopBar(
            title = "ظاهر",
            subtitle = "فضای خودت را بساز",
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
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.card)
                    .border(1.dp, palette.outlineSoft, RoundedCornerShape(26.dp))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(previewAccent.previewColor())
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("پیش‌نمایش", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    Spacer(Modifier.weight(1f))
                    Text(PersianDate.format(PersianDate.todayEpochDay()), style = MaterialTheme.typography.labelSmall, color = palette.muted)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    PersianDate.greeting(PersianDate.nowMinutes() / 60) + "، دوست من",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "امروز یک قدم کوچک برای خودت بردار.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.primary)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("شروع روز", style = MaterialTheme.typography.labelMedium, color = palette.onPrimary)
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.mint.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("+ یک عادت", style = MaterialTheme.typography.labelMedium, color = palette.emerald)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("حالت نمایش", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozyaarSegmented(
                options = listOf("سیستم", "روشن", "تاریک"),
                selectedIndex = themeIndex,
                onSelected = { index ->
                    vm.updateSettings { it.copy(themeMode = themeOptions[index]) }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
            Text("رنگ لهجه", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentChoice.entries.forEach { accent ->
                    val selected = settings.accent == accent
                    val c = when (accent) {
                        AccentChoice.INDIGO -> Color(0xFF38386C)
                        AccentChoice.LAVENDER -> Color(0xFFA495D9)
                        AccentChoice.MINT -> Color(0xFF2E9B76)
                        AccentChoice.AMBER -> Color(0xFFB07A29)
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) c.copy(alpha = 0.10f) else palette.card)
                            .border(
                                1.dp,
                                if (selected) c.copy(alpha = 0.55f) else palette.outlineSoft,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                previewAccent = accent
                                vm.updateSettings { it.copy(accent = accent) }
                            }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) Icon(RoozyaarIcons.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            accent.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (selected) c else palette.muted
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("اندازه نوشته", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozyaarSegmented(
                options = fontOptions.map { it.second },
                selectedIndex = selectedFont,
                onSelected = { index ->
                    vm.updateSettings { it.copy(fontScale = fontOptions[index].first) }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "با تغییر اندازه، همه متن‌ها بلافاصله هماهنگ می‌شوند.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
            Spacer(Modifier.height(22.dp))
            Text("حرکت و لمس", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozyaarCard(contentPadding = PaddingValues(0.dp)) {
                RoozyaarToggleRow(
                    title = "کاهش حرکت",
                    subtitle = "انیمیشن‌های اضافه را خاموش می‌کند",
                    checked = settings.reduceMotion,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(reduceMotion = it) } },
                    icon = RoozyaarIcons.Focus,
                    iconTint = palette.lavender
                )
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(palette.outlineSoft))
                RoozyaarToggleRow(
                    title = "بازخورد لمسی",
                    subtitle = "یک تپش کوتاه هنگام تعامل",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { vm.updateSettings { s -> s.copy(hapticsEnabled = it) } },
                    icon = RoozyaarIcons.Heart,
                    iconTint = palette.coral
                )
            }
            Spacer(Modifier.height(20.dp))
            RoozyaarButton(
                "بازگشت به ظاهر پیش‌فرض",
                {
                    vm.updateSettings {
                        it.copy(accent = AccentChoice.INDIGO, themeMode = ThemeMode.SYSTEM, fontScale = 1f, reduceMotion = false, hapticsEnabled = true)
                    }
                    vm.notify("ظاهر به حالت پیش‌فرض برگشت")
                },
                fullWidth = true,
                variant = RoozyaarButtonVariant.OUTLINED,
                icon = RoozyaarIcons.Refresh
            )
        }
    }
}
