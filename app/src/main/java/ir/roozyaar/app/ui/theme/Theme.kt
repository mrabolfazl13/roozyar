package ir.roozyaar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.ThemeMode

val RoozyaarShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(36.dp)
)

@Composable
fun RoozyaarTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = remember(dark, settings.accent) { paletteFor(dark, settings.accent) }
    val typography = remember(settings.fontScale) { roozyaarTypography(settings.fontScale) }

    val colorScheme = if (dark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.lavender,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryContainer,
            onSecondaryContainer = palette.onPrimaryContainer,
            tertiary = palette.mint,
            onTertiary = Color(0xFF06251D),
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.outline,
            outlineVariant = palette.outlineSoft,
            error = palette.coral,
            onError = Color(0xFF2A0907),
            errorContainer = palette.coral.copy(alpha = 0.18f),
            onErrorContainer = palette.coral,
            surfaceContainer = palette.card,
            surfaceContainerHigh = palette.cardElevated,
            surfaceContainerLow = palette.surface,
            surfaceContainerLowest = palette.background,
            scrim = palette.scrim
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.lavender,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryContainer,
            onSecondaryContainer = palette.onPrimaryContainer,
            tertiary = palette.emerald,
            onTertiary = Color.White,
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.outline,
            outlineVariant = palette.outlineSoft,
            error = palette.coral,
            onError = Color.White,
            errorContainer = palette.coral.copy(alpha = 0.12f),
            onErrorContainer = palette.coral,
            surfaceContainer = palette.card,
            surfaceContainerHigh = palette.cardElevated,
            surfaceContainerLow = palette.surface,
            surfaceContainerLowest = palette.background,
            scrim = palette.scrim
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalRoozyaarPalette provides palette,
        LocalReduceMotion provides settings.reduceMotion,
        LocalHaptics provides settings.hapticsEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = RoozyaarShapes,
            content = content
        )
    }
}

object RoozyaarTheme {
    val colors: RoozyaarPalette
        @Composable get() = LocalRoozyaarPalette.current
}
