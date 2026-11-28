package ir.roozyaar.app.ui.screens.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.BuildConfig
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.components.RoozyaarButton
import ir.roozyaar.app.ui.components.RoozyaarCard
import ir.roozyaar.app.ui.components.RoozyaarIcons
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun UpdateOverlay(
    state: UpdateUiState,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onOpenBazaar: () -> Unit,
    onCloseMessage: () -> Unit
) {
    when (state.phase) {
        UpdatePhase.FORCED -> ForcedUpdateScreen(state, onRetry, onOpenBazaar)
        UpdatePhase.AVAILABLE -> OptionalUpdateDialog(state, onDismiss, onOpenBazaar, onCloseMessage)
        UpdatePhase.CHECKING -> if (state.manual) CheckingDialog()
        UpdatePhase.UP_TO_DATE -> if (state.manual) InfoDialog(
            title = "روزیار به‌روز است",
            message = "نسخه ${PersianDate.toPersianDigits(state.currentVersion)} آخرین نسخه منتشرشده در کانال ${channelLabel()} است.",
            onDismiss = onCloseMessage
        )
        UpdatePhase.ERROR -> if (state.manual) InfoDialog(
            title = "بررسی به‌روزرسانی ممکن نشد",
            message = state.message ?: "اتصال اینترنت را بررسی کنید و دوباره تلاش کنید.",
            confirmLabel = "تلاش دوباره",
            onConfirm = onRetry,
            onDismiss = onCloseMessage
        )
        UpdatePhase.IDLE -> Unit
    }
}

@Composable
private fun ForcedUpdateScreen(
    state: UpdateUiState,
    onRetry: () -> Unit,
    onOpenBazaar: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    val manifest = state.manifest
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(palette.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                RoozyaarIcons.Download,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            "به‌روزرسانی الزامی",
            style = MaterialTheme.typography.displaySmall,
            color = palette.ink,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "برای ادامه استفاده از روزیار، نسخه تازه را از بازار نصب کنید.",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.muted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        RoozyaarCard {
            Text(
                "نسخه فعلی: ${PersianDate.toPersianDigits(state.currentVersion)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "نسخه لازم: ${PersianDate.toPersianDigits(manifest?.latestVersion ?: "—")}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink
            )
            if (manifest != null && manifest.releaseNotes.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "تغییرات این نسخه",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    manifest.releaseNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted
                )
            }
        }
        if (state.message != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                state.message,
                style = MaterialTheme.typography.bodySmall,
                color = palette.coral,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(22.dp))
        RoozyaarButton(
            text = "رفتن به بازار",
            onClick = onOpenBazaar,
            icon = RoozyaarIcons.Download,
            fullWidth = true
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "دانلود و نصب فقط در برنامه بازار انجام می‌شود. پس از نصب، روزیار را دوباره باز کنید.",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
            textAlign = TextAlign.Center
        )
        if (state.message != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRetry) {
                Text("بررسی دوباره", color = palette.primary)
            }
        }
    }
}

@Composable
private fun OptionalUpdateDialog(
    state: UpdateUiState,
    onDismiss: () -> Unit,
    onOpenBazaar: () -> Unit,
    onCloseMessage: () -> Unit
) {
    val manifest = state.manifest ?: return
    val palette = RoozyaarTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        icon = { Icon(RoozyaarIcons.Download, null, tint = palette.primary) },
        title = {
            Text(
                "نسخه تازه روزیار آماده است",
                color = palette.ink,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "نسخه ${PersianDate.toPersianDigits(manifest.latestVersion)} در بازار منتشر شده است. به‌روزرسانی اختیاری است و می‌توانید بعداً انجام دهید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
                if (manifest.releaseNotes.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "تغییرات این نسخه",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        manifest.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted
                    )
                }
                if (state.message != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.coral
                    )
                    TextButton(onClick = onCloseMessage) {
                        Text("بستن پیام", color = palette.primary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "دانلود و نصب فقط از برنامه بازار انجام می‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenBazaar) {
                Text("رفتن به بازار", color = palette.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بعداً", color = palette.muted)
            }
        }
    )
}

@Composable
private fun CheckingDialog() {
    val palette = RoozyaarTheme.colors
    AlertDialog(
        onDismissRequest = {},
        containerColor = palette.card,
        title = { Text("بررسی به‌روزرسانی", color = palette.ink) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = palette.primary
                )
                Spacer(Modifier.width(12.dp))
                Text("در حال بررسی نسخه در GitHub…", color = palette.inkSecondary)
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun InfoDialog(
    title: String,
    message: String,
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = RoozyaarTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = { Text(title, color = palette.ink) },
        text = { Text(message, color = palette.inkSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm ?: onDismiss) {
                Text(confirmLabel ?: "باشه", color = palette.primary)
            }
        },
        dismissButton = if (confirmLabel != null) {
            {
                TextButton(onClick = onDismiss) {
                    Text("بستن", color = palette.muted)
                }
            }
        } else null
    )
}

private fun channelLabel(): String = when (BuildConfig.UPDATE_CHANNEL) {
    "beta" -> "بتا"
    "dev" -> "توسعه"
    else -> "پایدار"
}