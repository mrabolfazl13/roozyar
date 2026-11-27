package ir.roozyaar.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import ir.roozyaar.app.data.AccentChoice
import ir.roozyaar.app.data.ColorKey
import ir.roozyaar.app.data.TaskCategory

data class RoozyaarPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val card: Color,
    val cardElevated: Color,
    val ink: Color,
    val inkSecondary: Color,
    val muted: Color,
    val outline: Color,
    val outlineSoft: Color,
    val primary: Color,
    val primaryDeep: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val lavender: Color,
    val mint: Color,
    val emerald: Color,
    val amber: Color,
    val coral: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val scrim: Color,
    val onMint: Color = Color(0xFF06251D)
) {
    fun color(key: ColorKey): Color = when (key) {
        ColorKey.INDIGO -> primary
        ColorKey.LAVENDER -> lavender
        ColorKey.MINT -> mint
        ColorKey.AMBER -> amber
        ColorKey.CORAL -> coral
        ColorKey.EMERALD -> emerald
    }

    fun softColor(key: ColorKey): Color = color(key).copy(alpha = if (isDark) 0.18f else 0.12f)

    fun categoryColor(category: TaskCategory): Color = when (category) {
        TaskCategory.WORK -> primary
        TaskCategory.PERSONAL -> lavender
        TaskCategory.HEALTH -> emerald
        TaskCategory.LEARNING -> amber
        TaskCategory.FINANCE -> mint
        TaskCategory.HOME -> coral
    }
}

private val LightBase = RoozyaarPalette(
    isDark = false,
    background = Color(0xFFF5F2EB),
    backgroundAlt = Color(0xFFEDE8DD),
    surface = Color(0xFFFBF9F4),
    surfaceVariant = Color(0xFFEFEBE2),
    card = Color(0xFFFFFDF9),
    cardElevated = Color(0xFFFFFFFF),
    ink = Color(0xFF1B1C28),
    inkSecondary = Color(0xFF444351),
    muted = Color(0xFF77717F),
    outline = Color(0xFFE3DDD0),
    outlineSoft = Color(0xFFEDE8DD),
    primary = Color(0xFF38386C),
    primaryDeep = Color(0xFF26264F),
    onPrimary = Color(0xFFFFFDF8),
    primaryContainer = Color(0xFFE5E2F6),
    onPrimaryContainer = Color(0xFF2C2C58),
    lavender = Color(0xFFA495D9),
    mint = Color(0xFF4FCFAD),
    emerald = Color(0xFF2E9B76),
    amber = Color(0xFFD49A43),
    coral = Color(0xFFD96359),
    heroStart = Color(0xFF25254D),
    heroEnd = Color(0xFF403D7B),
    onHero = Color(0xFFF8F5FF),
    onHeroMuted = Color(0xFFC9C4E8),
    scrim = Color(0x99101018)
)

private val DarkBase = RoozyaarPalette(
    isDark = true,
    background = Color(0xFF0F1015),
    backgroundAlt = Color(0xFF15161D),
    surface = Color(0xFF171920),
    surfaceVariant = Color(0xFF20222B),
    card = Color(0xFF1B1D25),
    cardElevated = Color(0xFF23252F),
    ink = Color(0xFFF3F0E8),
    inkSecondary = Color(0xFFD2CEC4),
    muted = Color(0xFF938E9F),
    outline = Color(0xFF30323D),
    outlineSoft = Color(0xFF252731),
    primary = Color(0xFFBDB9F2),
    primaryDeep = Color(0xFF8A85D0),
    onPrimary = Color(0xFF1B1B33),
    primaryContainer = Color(0xFF2A2A4D),
    onPrimaryContainer = Color(0xFFE5E2FF),
    lavender = Color(0xFFBAAFEC),
    mint = Color(0xFF65DFBE),
    emerald = Color(0xFF63D2AC),
    amber = Color(0xFFEFB867),
    coral = Color(0xFFF08C82),
    heroStart = Color(0xFF1A1A33),
    heroEnd = Color(0xFF302D5E),
    onHero = Color(0xFFF6F2FF),
    onHeroMuted = Color(0xFFB9B3D9),
    scrim = Color(0xCC07080B)
)

fun paletteFor(dark: Boolean, accent: AccentChoice): RoozyaarPalette {
    val base = if (dark) DarkBase else LightBase
    return when (accent) {
        AccentChoice.INDIGO -> base
        AccentChoice.LAVENDER -> base.copy(
            primary = if (dark) Color(0xFFD3C7F6) else Color(0xFF65549E),
            primaryDeep = if (dark) Color(0xFFA393DB) else Color(0xFF4D3F7E),
            onPrimary = if (dark) Color(0xFF221A3B) else Color(0xFFFFFDF8),
            primaryContainer = if (dark) Color(0xFF332B4C) else Color(0xFFEDE7FB),
            onPrimaryContainer = if (dark) Color(0xFFF0E9FF) else Color(0xFF322752),
            heroEnd = if (dark) Color(0xFF2E2857) else Color(0xFF4A3E7B)
        )
        AccentChoice.MINT -> base.copy(
            primary = if (dark) Color(0xFF8BE8CE) else Color(0xFF1E7764),
            primaryDeep = if (dark) Color(0xFF56BFA2) else Color(0xFF155C4D),
            onPrimary = if (dark) Color(0xFF05251D) else Color(0xFFFFFDF8),
            primaryContainer = if (dark) Color(0xFF1A3D34) else Color(0xFFDDF4ED),
            onPrimaryContainer = if (dark) Color(0xFFD9F8EE) else Color(0xFF0E4237),
            heroEnd = if (dark) Color(0xFF16453C) else Color(0xFF21655A)
        )
        AccentChoice.AMBER -> base.copy(
            primary = if (dark) Color(0xFFF0C584) else Color(0xFF8A5A18),
            primaryDeep = if (dark) Color(0xFFC99853) else Color(0xFF654110),
            onPrimary = if (dark) Color(0xFF2E2006) else Color(0xFFFFFDF8),
            primaryContainer = if (dark) Color(0xFF43311A) else Color(0xFFF8E9CD),
            onPrimaryContainer = if (dark) Color(0xFFFFEBC8) else Color(0xFF4C320B),
            heroEnd = if (dark) Color(0xFF4D3820) else Color(0xFF6E4D20)
        )
    }
}

val LocalRoozyaarPalette = staticCompositionLocalOf { LightBase }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalHaptics = staticCompositionLocalOf { true }
