package ir.roozyaar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.ui.theme.RoozyaarTheme

@Composable
fun RoozyaarStatisticsChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp,
    barColor: Color = RoozyaarTheme.colors.primary,
    highlightColor: Color = RoozyaarTheme.colors.mint,
    highlightLast: Boolean = true,
    valueFormatter: (Float) -> String = { PersianDate.toPersianDigits(it.toInt().toString()) }
) {
    val palette = RoozyaarTheme.colors
    val maxValue = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(height)) {
            Canvas(Modifier.matchParentSize()) {
                val gridCount = 4
                repeat(gridCount + 1) { i ->
                    val y = size.height * i / gridCount
                    drawLine(
                        color = palette.outlineSoft.copy(alpha = 0.6f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
                if (values.isEmpty()) return@Canvas
                val gap = size.width * 0.018f
                val barWidth = (size.width - gap * (values.size - 1)) / values.size
                values.forEachIndexed { index, value ->
                    val ratio = (value / maxValue).coerceIn(0.06f, 1f)
                    val barHeight = (size.height - 16.dp.toPx()) * ratio
                    val left = index * (barWidth + gap)
                    val top = size.height - barHeight
                    val isLast = highlightLast && index == values.lastIndex
                    val color = if (isLast) highlightColor else barColor.copy(alpha = 0.35f + 0.5f * ratio)
                    drawRoundRect(
                        brush = if (isLast) Brush.verticalGradient(listOf(highlightColor, highlightColor.copy(alpha = 0.65f)))
                        else Brush.verticalGradient(listOf(color, color.copy(alpha = 0.45f))),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                    if (isLast) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.8f),
                            radius = 2.dp.toPx(),
                            center = Offset(left + barWidth / 2f, top + 8.dp.toPx())
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEachIndexed { index, label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightLast && index == labels.lastIndex) palette.ink else palette.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun RoozyaarSparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    color: Color = RoozyaarTheme.colors.mint,
    fill: Boolean = true
) {
    val palette = RoozyaarTheme.colors
    Canvas(modifier.fillMaxWidth().height(height)) {
        if (values.size < 2) return@Canvas
        val max = values.maxOrNull() ?: 1f
        val min = values.minOrNull() ?: 0f
        val range = (max - min).coerceAtLeast(1f)
        val stepX = size.width / (values.size - 1)
        val points = values.mapIndexed { i, v ->
            Offset(i * stepX, size.height - ((v - min) / range) * (size.height * 0.82f) - size.height * 0.09f)
        }
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        if (fill) {
            val fillPath = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                fillPath,
                brush = Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.28f), Color.Transparent)
                )
            )
        }
        drawPath(path, color = color, style = Stroke(width = 2.2.dp.toPx()))
        drawCircle(color = color, radius = 3.dp.toPx(), center = points.last())
        drawCircle(color = palette.card, radius = 1.6.dp.toPx(), center = points.last())
    }
}

@Composable
fun RoozyaarWeekBars(
    values: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    color: Color = RoozyaarTheme.colors.mint
) {
    val palette = RoozyaarTheme.colors
    val max = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    PersianDate.toPersianDigits(value.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (value == max) palette.ink else palette.muted
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((10 + (value.toFloat() / max) * 54).dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (value == max) color
                            else color.copy(alpha = 0.24f)
                        )
                )
                Spacer(Modifier.height(5.dp))
                Text(labels.getOrElse(index) { "" }, style = MaterialTheme.typography.labelSmall, color = palette.muted)
            }
        }
    }
}

@Composable
fun ChartLegendDot(color: Color, label: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = RoozyaarTheme.colors.muted)
    }
}
