package ir.roozyaar.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.theme.LocalHaptics
import ir.roozyaar.app.ui.theme.LocalReduceMotion
import ir.roozyaar.app.ui.theme.RoozyaarTheme
import kotlin.math.roundToInt

object RoozyaarMetrics {
    val screenPadding = 20.dp
    val cardRadius = 24.dp
    val sectionGap = 26.dp
    val bottomContent = 132.dp
}

@Composable
fun RoozyaarCard(
    modifier: Modifier = Modifier,
    color: Color = RoozyaarTheme.colors.card,
    shape: RoundedCornerShape = RoundedCornerShape(RoozyaarMetrics.cardRadius),
    borderColor: Color = RoozyaarTheme.colors.outlineSoft,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(140),
        label = "cardScale"
    )
    Column(
        modifier = modifier
            .scale(scale)
            .background(color, shape)
            .border(1.dp, borderColor, shape)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                ) else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun RoozyaarSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = RoozyaarTheme.colors.ink,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoozyaarTheme.colors.muted
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = RoozyaarTheme.colors.primary
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = RoozyaarIcons.ArrowForward,
                    contentDescription = null,
                    tint = RoozyaarTheme.colors.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

enum class RoozyaarButtonVariant { PRIMARY, TONAL, GHOST, DANGER, OUTLINED }

@Composable
fun RoozyaarButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RoozyaarButtonVariant = RoozyaarButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fullWidth: Boolean = false,
    compact: Boolean = false
) {
    val palette = RoozyaarTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f, tween(120), label = "btnScale")
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHaptics.current
    val background = when (variant) {
        RoozyaarButtonVariant.PRIMARY -> palette.primary
        RoozyaarButtonVariant.TONAL -> palette.primaryContainer
        RoozyaarButtonVariant.GHOST -> Color.Transparent
        RoozyaarButtonVariant.DANGER -> palette.coral.copy(alpha = 0.14f)
        RoozyaarButtonVariant.OUTLINED -> palette.card
    }
    val contentColor = when (variant) {
        RoozyaarButtonVariant.PRIMARY -> palette.onPrimary
        RoozyaarButtonVariant.TONAL -> palette.onPrimaryContainer
        RoozyaarButtonVariant.GHOST -> palette.primary
        RoozyaarButtonVariant.DANGER -> palette.coral
        RoozyaarButtonVariant.OUTLINED -> palette.ink
    }
    val border = when (variant) {
        RoozyaarButtonVariant.OUTLINED -> palette.outline
        RoozyaarButtonVariant.GHOST -> Color.Transparent
        RoozyaarButtonVariant.DANGER -> palette.coral.copy(alpha = 0.25f)
        else -> Color.Transparent
    }
    val shape = RoundedCornerShape(if (compact) 14.dp else 18.dp)
    Row(
        modifier = modifier
            .scale(scale)
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(if (compact) 42.dp else 52.dp)
            .clip(shape)
            .background(if (enabled) background else background.copy(alpha = 0.45f))
            .border(1.dp, border, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = if (compact) 16.dp else 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun RoozyaarIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = RoozyaarTheme.colors.ink,
    container: Color = RoozyaarTheme.colors.surfaceVariant.copy(alpha = 0.7f),
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, tween(120), label = "iconScale")
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(container)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun RoozyaarChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    showDot: Boolean = false,
    dotColor: Color = RoozyaarTheme.colors.mint
) {
    val palette = RoozyaarTheme.colors
    val background by animateColorAsState(
        if (selected) palette.primary else palette.surfaceVariant.copy(alpha = 0.7f),
        tween(220), label = "chipBg"
    )
    val content by animateColorAsState(
        if (selected) palette.onPrimary else palette.inkSecondary,
        tween(220), label = "chipContent"
    )
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(
                1.dp,
                if (selected) palette.primary else palette.outline,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, null, tint = content, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
        }
        if (showDot) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = content, maxLines = 1)
    }
}

@Composable
fun RoozyaarProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    strokeWidth: Dp = 10.dp,
    color: Color = RoozyaarTheme.colors.mint,
    trackColor: Color = RoozyaarTheme.colors.onHero.copy(alpha = 0.14f),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val reduce = LocalReduceMotion.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reduce) tween(0) else tween(1000, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animated > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - stroke, this.size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val angle = Math.toRadians((-90f + 360f * animated).toDouble())
                val radius = (this.size.width - stroke) / 2f
                val cx = this.size.width / 2f + (radius * Math.cos(angle)).toFloat()
                val cy = this.size.height / 2f + (radius * Math.sin(angle)).toFloat()
                drawCircle(Color.White.copy(alpha = 0.92f), radius = stroke * 0.2f, center = Offset(cx, cy))
            }
        }
        content()
    }
}

@Composable
fun RoozyaarProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = RoozyaarTheme.colors.primary,
    track: Color = RoozyaarTheme.colors.outlineSoft,
    height: Dp = 8.dp
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(850), label = "bar")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(color, color.copy(alpha = 0.7f))
                    )
                )
        )
    }
}

@Composable
fun RoozyaarSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = RoozyaarTheme.colors
    val offset by animateFloatAsState(if (checked) 22f else 2f, tween(220), label = "switch")
    val bg by animateColorAsState(if (checked) palette.primary else palette.outline, tween(220), label = "switchBg")
    Box(
        modifier = modifier
            .size(50.dp, 30.dp)
            .clip(CircleShape)
            .background(if (enabled) bg else bg.copy(alpha = 0.5f))
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Switch
            )
    ) {
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(24.dp)
                .offset { IntOffset(offset.dp.roundToPx(), 0) }
                .clip(CircleShape)
                .background(if (checked) palette.onPrimary else palette.card)
        )
    }
}

@Composable
fun RoozyaarAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val palette = RoozyaarTheme.colors
    val initial = name.trim().firstOrNull()?.toString() ?: "ر"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(palette.primary, palette.lavender, palette.mint.copy(alpha = 0.9f))
                )
            )
            .border(2.dp, palette.card.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontSize = (size.value * 0.38f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RoozyaarTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 64.dp)
            .padding(horizontal = RoozyaarMetrics.screenPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            RoozyaarIconButton(
                icon = RoozyaarIcons.ArrowBack,
                contentDescription = "بازگشت",
                onClick = onBack,
                container = RoozyaarTheme.colors.surfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = RoozyaarTheme.colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoozyaarTheme.colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            actions()
        }
    }
}

@Composable
fun RoozyaarEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    accent: Color = RoozyaarTheme.colors.lavender
) {
    val palette = RoozyaarTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(132.dp)) {
            Box(
                Modifier
                    .size(128.dp)
                    .rotate(-8f)
                    .clip(RoundedCornerShape(44.dp))
                    .background(accent.copy(alpha = if (palette.isDark) 0.12f else 0.10f))
            )
            Box(
                Modifier
                    .size(88.dp)
                    .rotate(10f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.card)
                    .border(1.dp, palette.outline, RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = palette.primary, modifier = Modifier.size(34.dp))
            }
            Box(Modifier.size(10.dp).offset(x = (-52).dp, y = (-38).dp).clip(CircleShape).background(palette.mint))
            Box(Modifier.size(6.dp).offset(x = 52.dp, y = 42.dp).clip(CircleShape).background(palette.amber))
            Box(Modifier.size(4.dp).offset(x = 36.dp, y = (-50).dp).clip(CircleShape).background(palette.lavender))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = palette.ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            RoozyaarButton(actionLabel, onAction, icon = RoozyaarIcons.Plus, compact = true)
        }
    }
}

@Composable
fun RoozyaarLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    light: Boolean = false
) {
    val palette = RoozyaarTheme.colors
    val ink = if (light) Color.White else palette.primary
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val stroke = w * 0.075f
        drawArc(
            color = ink.copy(alpha = 0.9f),
            startAngle = 40f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(w - stroke, w - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawCircle(
            color = palette.mint,
            radius = w * 0.12f,
            center = Offset(w * 0.72f, w * 0.72f)
        )
        drawArc(
            color = palette.mint.copy(alpha = 0.75f),
            startAngle = 120f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, w * 0.22f),
            size = Size(w * 0.56f, w * 0.56f),
            style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun RoozyaarBadge(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = RoozyaarTheme.colors.mint.copy(alpha = 0.16f),
    contentColor: Color = RoozyaarTheme.colors.emerald
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(container)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = contentColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun RoozyaarDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(RoozyaarTheme.colors.outlineSoft)
    )
}

fun formatPercent(value: Float): String =
    PersianDate.toPersianDigits(((value * 100).roundToInt()).toString() + "٪")
