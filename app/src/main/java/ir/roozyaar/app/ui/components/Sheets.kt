package ir.roozyaar.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.roozyaar.app.ui.theme.LocalReduceMotion
import ir.roozyaar.app.ui.theme.RoozyaarTheme
import kotlinx.coroutines.delay

@Composable
fun RoozyaarBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = RoozyaarTheme.colors
    val reduceMotion = LocalReduceMotion.current
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(closing) {
        if (closing) {
            delay(210)
            onDismiss()
        }
    }
    val requestClose = {
        if (!closing) {
            closing = true
            visible = false
        }
    }
    Dialog(
        onDismissRequest = requestClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                val interaction = remember { MutableInteractionSource() }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(palette.scrim)
                        .clickable(interactionSource = interaction, indication = null) { requestClose() }
                )
            }
            AnimatedVisibility(
                visible = visible,
                enter = if (reduceMotion) {
                    fadeIn(tween(90))
                } else {
                    slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(dampingRatio = 0.92f, stiffness = 380f)
                    ) + fadeIn(tween(160))
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(90))
                } else {
                    slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(160))
                }
            ) {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .background(palette.surface)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size(38.dp, 4.dp)
                                .clip(CircleShape)
                                .background(palette.outline)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun RoozyaarDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "انصراف",
    destructive: Boolean = false,
    icon: ImageVector? = null
) {
    val palette = RoozyaarTheme.colors
    val reduceMotion = LocalReduceMotion.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = if (reduceMotion) {
                fadeIn(tween(90))
            } else {
                fadeIn(tween(160)) + scaleIn(initialScale = 0.95f, animationSpec = tween(180))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(90))
            } else {
                fadeOut(tween(140)) + scaleOut(targetScale = 0.97f, animationSpec = tween(140))
            }
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(palette.card)
                        .border(1.dp, palette.outlineSoft, RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (icon != null) {
                        Box(
                            Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (destructive) palette.coral.copy(alpha = 0.13f) else palette.primary.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = if (destructive) palette.coral else palette.primary, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoozyaarButton(
                            dismissLabel,
                            onDismiss,
                            modifier = Modifier.weight(1f),
                            variant = RoozyaarButtonVariant.OUTLINED,
                            compact = true
                        )
                        RoozyaarButton(
                            confirmLabel,
                            onConfirm,
                            modifier = Modifier.weight(1f),
                            variant = if (destructive) RoozyaarButtonVariant.DANGER else RoozyaarButtonVariant.PRIMARY,
                            compact = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoozyaarSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit = {}
) {
    val palette = RoozyaarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (palette.isDark) palette.cardElevated else Color(0xFF24253A))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(RoozyaarIcons.CheckCircle, null, tint = palette.mint, modifier = Modifier.size(19.dp))
        Spacer(Modifier.size(10.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFF5F2EA),
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.mint,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        } else {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(RoozyaarIcons.Close, "بستن", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
            }
        }
    }
}
