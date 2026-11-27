package ir.roozyaar.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import ir.roozyaar.app.R

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private fun style(
    size: Float,
    line: Float,
    weight: FontWeight,
    scale: Float,
    tracking: Float = 0f
) = TextStyle(
    fontFamily = Vazirmatn,
    fontWeight = weight,
    fontSize = (size * scale).sp,
    lineHeight = (line * scale).sp,
    letterSpacing = tracking.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)

fun roozyaarTypography(fontScale: Float = 1f): Typography {
    val s = fontScale.coerceIn(0.85f, 1.3f)
    return Typography(
        displayLarge = style(44f, 58f, FontWeight.Bold, s, -1f),
        displayMedium = style(38f, 50f, FontWeight.Bold, s, -0.8f),
        displaySmall = style(32f, 44f, FontWeight.SemiBold, s, -0.5f),
        headlineLarge = style(28f, 40f, FontWeight.Bold, s, -0.4f),
        headlineMedium = style(24f, 34f, FontWeight.SemiBold, s, -0.2f),
        headlineSmall = style(21f, 30f, FontWeight.SemiBold, s),
        titleLarge = style(19f, 28f, FontWeight.SemiBold, s),
        titleMedium = style(16f, 24f, FontWeight.Medium, s),
        titleSmall = style(14f, 21f, FontWeight.Medium, s),
        bodyLarge = style(15f, 25f, FontWeight.Normal, s),
        bodyMedium = style(13.5f, 22f, FontWeight.Normal, s),
        bodySmall = style(12f, 19f, FontWeight.Normal, s),
        labelLarge = style(14f, 20f, FontWeight.Medium, s),
        labelMedium = style(12f, 18f, FontWeight.Medium, s),
        labelSmall = style(10.5f, 16f, FontWeight.Medium, s, 0.2f)
    )
}
