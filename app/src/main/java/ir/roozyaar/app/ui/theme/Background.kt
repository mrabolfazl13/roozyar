package ir.roozyaar.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun RoozyaarBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = RoozyaarTheme.colors
    val glowPrimary = palette.primary.copy(alpha = if (palette.isDark) 0.16f else 0.08f)
    val glowMint = palette.mint.copy(alpha = if (palette.isDark) 0.08f else 0.06f)
    val top = palette.background
    val bottom = palette.backgroundAlt

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val canvasW = size.width
                val canvasH = size.height
                val primaryBrush = Brush.radialGradient(
                    colors = listOf(glowPrimary, Color.Transparent),
                    center = Offset(canvasW * 0.88f, canvasH * 0.08f),
                    radius = canvasW * 0.9f
                )
                val mintBrush = Brush.radialGradient(
                    colors = listOf(glowMint, Color.Transparent),
                    center = Offset(canvasW * 0.05f, canvasH * 0.55f),
                    radius = canvasW * 0.75f
                )
                onDrawBehind {
                    drawRect(Brush.verticalGradient(listOf(top, bottom)))
                    drawCircle(primaryBrush, radius = canvasW * 0.9f, center = Offset(canvasW * 0.88f, canvasH * 0.08f))
                    drawCircle(mintBrush, radius = canvasW * 0.75f, center = Offset(canvasW * 0.05f, canvasH * 0.55f))
                }
            },
        content = content
    )
}

@Composable
fun subtleGradient(top: Color, bottom: Color): Brush = remember(top, bottom) {
    Brush.linearGradient(listOf(top, bottom))
}
