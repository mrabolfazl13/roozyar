package ir.roozkav.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.ui.components.RoozkavBottomSheet
import ir.roozkav.app.ui.components.RoozkavButton
import ir.roozkav.app.ui.components.RoozkavButtonVariant
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavDialog
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavSettingRow
import ir.roozkav.app.ui.components.RoozkavTextField
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.theme.RoozkavTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreen(
    vm: AppViewModel,
    data: AppData,
    settings: AppSettings,
    onBack: () -> Unit
) {
    val palette = RoozkavTheme.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pendingJson by remember { mutableStateOf("") }
    var pendingImport by remember { mutableStateOf<String?>(null) }
    var showPaste by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var resultMessage by remember { mutableStateOf<String?>(null) }

    val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingJson.toByteArray(Charsets.UTF_8))
                }
                vm.updateSettings { it.copy(lastBackupAt = System.currentTimeMillis()) }
                vm.notify("نسخه پشتیبان ساخته شد")
            }.onFailure {
                vm.notify("ذخیره فایل انجام نشد")
            }
        }
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { text ->
                if (text.isNullOrBlank()) vm.notify("فایل خالی بود") else pendingImport = text
            }.onFailure {
                vm.notify("خواندن فایل ممکن نشد")
            }
        }
    }

    fun buildBackup() {
        pendingJson = vm.exportJson()
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        createFile.launch("roozyar-backup-" + stamp + ".json")
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozkavTopBar(
            title = "پشتیبان‌گیری",
            subtitle = "آرامشِ داشتن نسخه دوم",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .padding(bottom = 36.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.heroStart)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.mint.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(RoozkavIcons.Cloud, null, tint = palette.mint, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("نسخه پشتیبان کامل", style = MaterialTheme.typography.titleMedium, color = palette.onHero, fontWeight = FontWeight.SemiBold)
                        Text("کارها، عادت‌ها، هدف‌ها، یادداشت‌ها و تمرکز", style = MaterialTheme.typography.bodySmall, color = palette.onHeroMuted)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackupCount(PersianDate.toPersianDigits(data.tasks.size.toString()), "کار", Modifier.weight(1f))
                    BackupCount(PersianDate.toPersianDigits(data.habits.size.toString()), "عادت", Modifier.weight(1f))
                    BackupCount(PersianDate.toPersianDigits(data.notes.size.toString()), "یادداشت", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (settings.lastBackupAt == 0L) "هنوز نسخه‌ای نگرفته‌ای."
                    else "آخرین نسخه: " + PersianDate.relativeDay(
                        java.time.Instant.ofEpochMilli(settings.lastBackupAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()
                    ) + " · " + PersianDate.toPersianDigits(
                        java.time.Instant.ofEpochMilli(settings.lastBackupAt).atZone(java.time.ZoneId.systemDefault()).toLocalTime().let {
                            PersianDate.clock(it.hour, it.minute)
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onHeroMuted
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("خروجی", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozkavCard(contentPadding = PaddingValues(0.dp)) {
                RoozkavSettingRow(
                    title = "ساخت فایل پشتیبان",
                    subtitle = "ذخیره فایل JSON در حافظه گوشی",
                    icon = RoozkavIcons.Download,
                    onClick = { buildBackup() }
                )
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(palette.outlineSoft))
                RoozkavSettingRow(
                    title = "کپی متن پشتیبان",
                    subtitle = "برای انتقال سریع به جای دیگر",
                    icon = RoozkavIcons.Share,
                    onClick = {
                        clipboard.setText(AnnotatedString(vm.exportJson()))
                        vm.notify("متن پشتیبان کپی شد")
                    }
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("بازیابی", style = MaterialTheme.typography.labelMedium, color = palette.muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            RoozkavCard(contentPadding = PaddingValues(0.dp)) {
                RoozkavSettingRow(
                    title = "بازیابی از فایل",
                    subtitle = "فایل JSON ساخته‌شده با روزکاو",
                    icon = RoozkavIcons.Upload,
                    onClick = { openFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                )
                Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(palette.outlineSoft))
                RoozkavSettingRow(
                    title = "چسباندن متن پشتیبان",
                    subtitle = "وقتی فایل در دسترس نیست",
                    icon = RoozkavIcons.Edit,
                    onClick = { pasteText = ""; showPaste = true }
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.amber.copy(alpha = if (palette.isDark) 0.10f else 0.08f))
                    .padding(14.dp)
            ) {
                Icon(RoozkavIcons.Info, null, tint = palette.amber, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "بازیابی، همه داده‌های فعلی را با محتوای فایل جایگزین می‌کند. قبل از بازیابی، یک نسخه تازه بگیر.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "فایل‌ها روی همین دستگاه ساخته می‌شوند و روزکاو به اینترنت وصل نمی‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted.copy(alpha = 0.75f)
            )
        }
    }

    if (showPaste) {
        RoozkavBottomSheet(onDismiss = { showPaste = false }) {
            Text("چسباندن متن پشتیبان", style = MaterialTheme.typography.titleLarge, color = palette.ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("متن کامل JSON را اینجا بگذار.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            Spacer(Modifier.height(12.dp))
            RoozkavTextField(
                value = pasteText,
                onValueChange = { pasteText = it },
                placeholder = "{\"app\":\"Roozkav\", …}",
                singleLine = false,
                minHeight = 150.dp
            )
            Spacer(Modifier.height(14.dp))
            RoozkavButton(
                "بررسی و بازیابی",
                {
                    if (pasteText.isBlank()) {
                        vm.notify("متنی وارد نشده")
                    } else {
                        pendingImport = pasteText
                        showPaste = false
                    }
                },
                fullWidth = true,
                enabled = pasteText.isNotBlank()
            )
        }
    }

    if (pendingImport != null) {
        RoozkavDialog(
            title = "بازیابی انجام شود؟",
            message = "همه داده‌های فعلی با محتوای این پشتیبان جایگزین می‌شوند. این کار قابل بازگشت نیست.",
            confirmLabel = "بازیابی",
            destructive = true,
            icon = RoozkavIcons.Upload,
            onConfirm = {
                val text = pendingImport
                pendingImport = null
                if (text != null) {
                    val result = vm.importJson(text)
                    resultMessage = result.fold(
                        onSuccess = { count -> "بازیابی انجام شد؛ " + PersianDate.toPersianDigits(count.toString()) + " مورد بازگردانده شد." },
                        onFailure = { error -> error.message ?: "فایل معتبر نیست." }
                    )
                }
            },
            onDismiss = { pendingImport = null }
        )
    }

    if (resultMessage != null) {
        RoozkavDialog(
            title = "نتیجه بازیابی",
            message = resultMessage ?: "",
            confirmLabel = "متوجه شدم",
            icon = RoozkavIcons.Info,
            onConfirm = { resultMessage = null },
            onDismiss = { resultMessage = null }
        )
    }
}

@Composable
private fun BackupCount(value: String, label: String, modifier: Modifier = Modifier) {
    val palette = RoozkavTheme.colors
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.onHero.copy(alpha = 0.07f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = palette.onHero, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onHeroMuted)
    }
}
