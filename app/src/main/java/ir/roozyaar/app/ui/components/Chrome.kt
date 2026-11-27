package ir.roozyaar.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun EditorialHeader(
    kicker: String,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = RoozyaarTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp, 2.dp).clip(CircleShape).background(palette.mint))
            Spacer(Modifier.width(7.dp))
            Text(
                kicker,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = palette.muted
            )
            Spacer(Modifier.weight(1f))
            if (trailing != null) trailing()
        }
        Spacer(Modifier.height(9.dp))
        Text(
            title,
            style = MaterialTheme.typography.displaySmall,
            color = palette.ink,
            fontWeight = FontWeight.Bold,
            lineHeight = 40.sp
        )
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = RoozyaarTheme.colors.mint,
    caption: String? = null
) {
    val palette = RoozyaarTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.outlineSoft, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(value, style = MaterialTheme.typography.titleLarge, color = palette.ink, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.muted)
        if (caption != null) {
            Text(caption, style = MaterialTheme.typography.labelSmall, color = tint, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun SoftIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Int = 40,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 2.8f).dp))
            .background(tint.copy(alpha = if (RoozyaarTheme.colors.isDark) 0.18f else 0.11f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size((size * 0.45f).dp))
    }
}

@Composable
fun MonthSwitcher(
    year: Int,
    month: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoozyaarTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RoozyaarIconButton(
            RoozyaarIcons.ChevronLeft,
            "ماه قبل",
            onPrevious,
            container = palette.surfaceVariant.copy(alpha = 0.6f),
            size = 38.dp,
            iconSize = 17.dp
        )
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                PersianDate.monthNames[month - 1],
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                PersianDate.toPersianDigits(year.toString()),
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted
            )
        }
        RoozyaarIconButton(
            RoozyaarIcons.ChevronLeft,
            "ماه بعد",
            onNext,
            modifier = Modifier.rotate(180f),
            container = palette.surfaceVariant.copy(alpha = 0.6f),
            size = 38.dp,
            iconSize = 17.dp
        )
    }
}

@Composable
fun ActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = RoozyaarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SoftIcon(icon, tint, size = 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.ink, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
        }
        if (trailing != null) trailing() else Icon(
            RoozyaarIcons.ChevronLeft,
            null,
            tint = palette.muted.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun PageHint(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(RoozyaarTheme.colors.mint.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(RoozyaarIcons.Sparkle, null, tint = RoozyaarTheme.colors.emerald, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(7.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = RoozyaarTheme.colors.inkSecondary)
    }
}

@Composable
fun LabelValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = RoozyaarTheme.colors.muted)
        Spacer(Modifier.height(3.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = RoozyaarTheme.colors.ink, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun FilterChipRow(
    items: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)
    ) {
        items(items.size) { index ->
            RoozyaarChip(items[index], selected == items[index], onClick = { onSelect(items[index]) })
        }
    }
}
