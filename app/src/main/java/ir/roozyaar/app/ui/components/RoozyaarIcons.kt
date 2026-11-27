package ir.roozyaar.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

private fun lineIcon(
    name: String,
    autoMirror: Boolean = false,
    block: PathBuilder.() -> Unit
): ImageVector {
    val path = PathBuilder().apply(block).nodes
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).addPath(
        pathData = path,
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.65f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        strokeLineMiter = 4f
    ).build()
}

private fun filledIcon(name: String, block: PathBuilder.() -> Unit): ImageVector {
    val path = PathBuilder().apply(block).nodes
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = path,
        fill = SolidColor(Color.Black)
    ).build()
}

private fun PathBuilder.roundRect(left: Float, top: Float, right: Float, bottom: Float, radius: Float) {
    moveTo(left + radius, top)
    lineTo(right - radius, top)
    quadTo(right, top, right, top + radius)
    lineTo(right, bottom - radius)
    quadTo(right, bottom, right - radius, bottom)
    lineTo(left + radius, bottom)
    quadTo(left, bottom, left, bottom - radius)
    lineTo(left, top + radius)
    quadTo(left, top, left + radius, top)
    close()
}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    curveTo(cx - r, cy - r * 0.5523f, cx - r * 0.5523f, cy - r, cx, cy - r)
    curveTo(cx + r * 0.5523f, cy - r, cx + r, cy - r * 0.5523f, cx + r, cy)
    curveTo(cx + r, cy + r * 0.5523f, cx + r * 0.5523f, cy + r, cx, cy + r)
    curveTo(cx - r * 0.5523f, cy + r, cx - r, cy + r * 0.5523f, cx - r, cy)
    close()
}

object RoozyaarIcons {
    val Home = lineIcon("home") {
        moveTo(3.8f, 10.2f); lineTo(12f, 3.6f); lineTo(20.2f, 10.2f)
        lineTo(20.2f, 19.2f); quadTo(20.2f, 20.4f, 19f, 20.4f)
        lineTo(14.6f, 20.4f); lineTo(14.6f, 14.2f); lineTo(9.4f, 14.2f)
        lineTo(9.4f, 20.4f); lineTo(5f, 20.4f); quadTo(3.8f, 20.4f, 3.8f, 19.2f)
        close()
    }
    val Tasks = lineIcon("tasks") {
        roundRect(3.5f, 3.5f, 20.5f, 20.5f, 5f)
        moveTo(8f, 12.2f); lineTo(10.7f, 14.8f); lineTo(16.4f, 8.8f)
    }
    val Calendar = lineIcon("calendar") {
        roundRect(3.5f, 5f, 20.5f, 21f, 4.4f)
        moveTo(3.5f, 9.8f); lineTo(20.5f, 9.8f)
        moveTo(8f, 3f); lineTo(8f, 6.6f); moveTo(16f, 3f); lineTo(16f, 6.6f)
        moveTo(8f, 14.5f); lineTo(8.2f, 14.5f)
        moveTo(12f, 14.5f); lineTo(12.2f, 14.5f)
        moveTo(16f, 14.5f); lineTo(16.2f, 14.5f)
        moveTo(8f, 17.8f); lineTo(8.2f, 17.8f)
        moveTo(12f, 17.8f); lineTo(12.2f, 17.8f)
    }
    val Habits = lineIcon("habits") {
        moveTo(12f, 20.5f)
        curveTo(12f, 15.8f, 12f, 12.5f, 12f, 8.4f)
        moveTo(12f, 12.2f)
        curveTo(8.4f, 12f, 5.2f, 9.3f, 4.6f, 5.2f)
        curveTo(8.5f, 5.2f, 11.4f, 7.6f, 12f, 12.2f)
        close()
        moveTo(12f, 9f)
        curveTo(15.2f, 8.6f, 18.2f, 6.2f, 19.3f, 2.9f)
        curveTo(15.3f, 2.9f, 12.4f, 5.2f, 12f, 9f)
        close()
        moveTo(8.2f, 20.5f); lineTo(15.8f, 20.5f)
    }
    val Goals = lineIcon("goals") {
        circle(12f, 12f, 8.6f)
        circle(12f, 12f, 5.2f)
        circle(12f, 12f, 1.35f)
    }
    val Notes = lineIcon("notes") {
        moveTo(5.8f, 3.5f); lineTo(16.3f, 3.5f); lineTo(20.5f, 8f)
        lineTo(20.5f, 20.5f); lineTo(5.8f, 20.5f); close()
        moveTo(15.7f, 3.7f); lineTo(15.7f, 8.2f); lineTo(20.2f, 8.2f)
        moveTo(9f, 12.4f); lineTo(17f, 12.4f)
        moveTo(9f, 16.2f); lineTo(14.2f, 16.2f)
    }
    val Focus = lineIcon("focus") {
        circle(12f, 13.4f, 7.4f)
        moveTo(12f, 13.4f); lineTo(12f, 9.6f)
        moveTo(12f, 13.4f); lineTo(14.8f, 15.2f)
        moveTo(9.4f, 3f); lineTo(14.6f, 3f)
        moveTo(12f, 3f); lineTo(12f, 6f)
        moveTo(18.4f, 6.7f); lineTo(19.7f, 5.4f)
    }
    val Stats = lineIcon("stats") {
        moveTo(3.5f, 20.5f); lineTo(20.5f, 20.5f)
        moveTo(6.4f, 20.2f); lineTo(6.4f, 12.8f)
        moveTo(12f, 20.2f); lineTo(12f, 7.3f)
        moveTo(17.6f, 20.2f); lineTo(17.6f, 10.1f)
        moveTo(6.4f, 12.8f); lineTo(6.4f, 12.8f)
    }
    val Profile = lineIcon("profile") {
        circle(12f, 8f, 3.7f)
        moveTo(4.8f, 20.6f)
        curveTo(5.3f, 16.5f, 8.2f, 14.2f, 12f, 14.2f)
        curveTo(15.8f, 14.2f, 18.7f, 16.5f, 19.2f, 20.6f)
    }
    val Settings = lineIcon("settings") {
        moveTo(4f, 7.2f); lineTo(20f, 7.2f)
        moveTo(4f, 12f); lineTo(20f, 12f)
        moveTo(4f, 16.8f); lineTo(20f, 16.8f)
        circle(9f, 7.2f, 2.15f)
        circle(15.5f, 12f, 2.15f)
        circle(8f, 16.8f, 2.15f)
    }
    val Bell = lineIcon("bell") {
        moveTo(6.2f, 16.8f)
        lineTo(6.2f, 10.8f)
        curveTo(6.2f, 7.5f, 8.7f, 4.9f, 12f, 4.9f)
        curveTo(15.3f, 4.9f, 17.8f, 7.5f, 17.8f, 10.8f)
        lineTo(17.8f, 16.8f)
        lineTo(19.4f, 18.5f); lineTo(4.6f, 18.5f); close()
        moveTo(9.9f, 21f)
        curveTo(10.4f, 21.8f, 13.6f, 21.8f, 14.1f, 21f)
    }
    val Plus = lineIcon("plus") {
        moveTo(12f, 4.5f); lineTo(12f, 19.5f)
        moveTo(4.5f, 12f); lineTo(19.5f, 12f)
    }
    val Minus = lineIcon("minus") { moveTo(5f, 12f); lineTo(19f, 12f) }
    val Search = lineIcon("search") {
        circle(10.7f, 10.7f, 6.2f)
        moveTo(15.3f, 15.3f); lineTo(20.3f, 20.3f)
    }
    val Close = lineIcon("close") {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
    }
    val ArrowBack = lineIcon("arrow_back", autoMirror = true) {
        moveTo(19f, 12f); lineTo(5f, 12f)
        moveTo(11f, 5.5f); lineTo(4.5f, 12f); lineTo(11f, 18.5f)
    }
    val ArrowForward = lineIcon("arrow_forward", autoMirror = true) {
        moveTo(5f, 12f); lineTo(19f, 12f)
        moveTo(13f, 5.5f); lineTo(19.5f, 12f); lineTo(13f, 18.5f)
    }
    val ChevronDown = lineIcon("chevron_down") {
        moveTo(5.5f, 9f); lineTo(12f, 15.5f); lineTo(18.5f, 9f)
    }
    val ChevronLeft = lineIcon("chevron_left", autoMirror = true) {
        moveTo(15f, 5.5f); lineTo(8.5f, 12f); lineTo(15f, 18.5f)
    }
    val More = lineIcon("more") {
        circle(5.5f, 12f, 1.15f); circle(12f, 12f, 1.15f); circle(18.5f, 12f, 1.15f)
    }
    val Trash = lineIcon("trash") {
        moveTo(4.5f, 6.8f); lineTo(19.5f, 6.8f)
        moveTo(9f, 6.5f); lineTo(9f, 4.4f); lineTo(15f, 4.4f); lineTo(15f, 6.5f)
        moveTo(6.4f, 6.9f); lineTo(7.2f, 20.3f); lineTo(16.8f, 20.3f); lineTo(17.6f, 6.9f)
        moveTo(10f, 10.5f); lineTo(10f, 16.8f)
        moveTo(14f, 10.5f); lineTo(14f, 16.8f)
    }
    val Edit = lineIcon("edit") {
        moveTo(4.5f, 19.5f); lineTo(5.2f, 15.2f); lineTo(16.4f, 4f)
        lineTo(20f, 7.6f); lineTo(8.8f, 18.8f); close()
        moveTo(14.6f, 5.8f); lineTo(18.2f, 9.4f)
    }
    val Pin = lineIcon("pin") {
        moveTo(8f, 3.5f); lineTo(16f, 3.5f); lineTo(14.8f, 9.3f); lineTo(18f, 12.7f)
        lineTo(6f, 12.7f); lineTo(9.2f, 9.3f); close()
        moveTo(12f, 12.7f); lineTo(12f, 20.5f)
    }
    val Flame = lineIcon("flame") {
        moveTo(12f, 21f)
        curveTo(7.8f, 21f, 5.2f, 17.9f, 5.7f, 14.2f)
        curveTo(6.2f, 10.4f, 9.4f, 8.5f, 11.2f, 3.8f)
        curveTo(12.2f, 6.3f, 12.4f, 8.5f, 12.1f, 10.5f)
        curveTo(13.5f, 9.4f, 14.6f, 7.9f, 15.1f, 5.9f)
        curveTo(17.9f, 8f, 18.8f, 10.6f, 18.3f, 14.2f)
        curveTo(17.9f, 18f, 15.4f, 21f, 12f, 21f)
        close()
    }
    val Moon = lineIcon("moon") {
        moveTo(20f, 15.2f)
        curveTo(18.8f, 15.7f, 17.5f, 16f, 16.1f, 16f)
        curveTo(10.9f, 16f, 6.7f, 11.8f, 6.7f, 6.6f)
        curveTo(6.7f, 5.2f, 7f, 3.9f, 7.5f, 2.8f)
        curveTo(4.2f, 4.2f, 2f, 7.4f, 2f, 11.1f)
        curveTo(2f, 16.3f, 6.2f, 20.5f, 11.4f, 20.5f)
        curveTo(15.2f, 20.5f, 18.5f, 18.4f, 20f, 15.2f)
        close()
    }
    val Sun = lineIcon("sun") {
        circle(12f, 12f, 4.2f)
        moveTo(12f, 2.2f); lineTo(12f, 4.3f); moveTo(12f, 19.7f); lineTo(12f, 21.8f)
        moveTo(2.2f, 12f); lineTo(4.3f, 12f); moveTo(19.7f, 12f); lineTo(21.8f, 12f)
        moveTo(5.1f, 5.1f); lineTo(6.6f, 6.6f); moveTo(17.4f, 17.4f); lineTo(18.9f, 18.9f)
        moveTo(18.9f, 5.1f); lineTo(17.4f, 6.6f); moveTo(6.6f, 17.4f); lineTo(5.1f, 18.9f)
    }
    val Download = lineIcon("download") {
        moveTo(12f, 3.5f); lineTo(12f, 15f)
        moveTo(7f, 10.2f); lineTo(12f, 15.2f); lineTo(17f, 10.2f)
        moveTo(4.5f, 20.2f); lineTo(19.5f, 20.2f)
    }
    val Upload = lineIcon("upload") {
        moveTo(12f, 20.5f); lineTo(12f, 9f)
        moveTo(7f, 13.8f); lineTo(12f, 8.8f); lineTo(17f, 13.8f)
        moveTo(4.5f, 3.8f); lineTo(19.5f, 3.8f)
    }
    val Info = lineIcon("info") {
        circle(12f, 12f, 8.8f)
        moveTo(12f, 10.5f); lineTo(12f, 16.5f)
        moveTo(12f, 7.4f); lineTo(12.15f, 7.4f)
    }
    val Palette = lineIcon("palette") {
        moveTo(12f, 3.2f)
        curveTo(6.7f, 3.2f, 2.8f, 7.1f, 2.8f, 12f)
        curveTo(2.8f, 16.9f, 6.7f, 20.8f, 12f, 20.8f)
        curveTo(13.5f, 20.8f, 14.2f, 19.8f, 14.2f, 18.6f)
        curveTo(14.2f, 17.9f, 13.9f, 17.4f, 13.9f, 16.7f)
        curveTo(13.9f, 15.6f, 14.8f, 14.8f, 16f, 14.8f)
        lineTo(18f, 14.8f)
        curveTo(20.4f, 14.8f, 21.2f, 13.2f, 21.2f, 11.4f)
        curveTo(21.2f, 6.8f, 17.2f, 3.2f, 12f, 3.2f)
        close()
        circle(7.4f, 9.4f, 1.15f); circle(12f, 7.6f, 1.15f)
        circle(16.5f, 9.4f, 1.15f); circle(7.4f, 14.2f, 1.15f)
    }
    val Play = filledIcon("play") {
        moveTo(7f, 4.2f); lineTo(19.5f, 12f); lineTo(7f, 19.8f); close()
    }
    val Pause = lineIcon("pause") {
        moveTo(8f, 4.5f); lineTo(8f, 19.5f)
        moveTo(16f, 4.5f); lineTo(16f, 19.5f)
    }
    val Check = lineIcon("check") {
        moveTo(4.5f, 12.5f); lineTo(9.4f, 17.4f); lineTo(19.5f, 6.6f)
    }
    val CheckCircle = lineIcon("check_circle") {
        circle(12f, 12f, 8.8f)
        moveTo(7.7f, 12.1f); lineTo(10.7f, 15f); lineTo(16.5f, 8.8f)
    }
    val Sparkle = lineIcon("sparkle") {
        moveTo(12f, 2.8f)
        curveTo(12.7f, 8f, 15.2f, 10.6f, 21f, 12f)
        curveTo(15.2f, 13.4f, 12.7f, 16f, 12f, 21.2f)
        curveTo(11.3f, 16f, 8.8f, 13.4f, 3f, 12f)
        curveTo(8.8f, 10.6f, 11.3f, 8f, 12f, 2.8f)
        close()
    }
    val Quote = lineIcon("quote") {
        moveTo(4f, 6f); lineTo(11f, 6f); lineTo(11f, 13.5f)
        curveTo(11f, 17f, 8.8f, 19f, 5f, 19.5f)
        moveTo(13f, 6f); lineTo(20f, 6f); lineTo(20f, 13.5f)
        curveTo(20f, 17f, 17.8f, 19f, 14f, 19.5f)
    }
    val Filter = lineIcon("filter") {
        moveTo(3.8f, 5.5f); lineTo(20.2f, 5.5f); lineTo(14f, 12.7f)
        lineTo(14f, 20f); lineTo(10f, 18f); lineTo(10f, 12.7f); close()
    }
    val Drag = lineIcon("drag") {
        circle(9f, 6.5f, 1.1f); circle(15f, 6.5f, 1.1f)
        circle(9f, 12f, 1.1f); circle(15f, 12f, 1.1f)
        circle(9f, 17.5f, 1.1f); circle(15f, 17.5f, 1.1f)
    }
    val Clock = lineIcon("clock") {
        circle(12f, 12f, 8.8f)
        moveTo(12f, 7.2f); lineTo(12f, 12.4f); lineTo(15.6f, 14.7f)
    }
    val Target = lineIcon("target") {
        circle(12f, 12f, 8.6f); circle(12f, 12f, 3.7f)
        moveTo(12f, 12f); lineTo(12f, 12f)
        moveTo(18.4f, 5.6f); lineTo(21f, 3f)
    }
    val Leaf = lineIcon("leaf") {
        moveTo(20.5f, 3.5f)
        curveTo(12f, 3.5f, 4.2f, 7.6f, 4.2f, 15.3f)
        curveTo(4.2f, 18.3f, 6.3f, 20.5f, 9.3f, 20.5f)
        curveTo(16.8f, 20.5f, 20.5f, 12.2f, 20.5f, 3.5f)
        close()
        moveTo(4.2f, 20.5f); lineTo(12.8f, 11.9f)
    }
    val Grid = lineIcon("grid") {
        roundRect(3.5f, 3.5f, 10.2f, 10.2f, 2.5f)
        roundRect(13.8f, 3.5f, 20.5f, 10.2f, 2.5f)
        roundRect(3.5f, 13.8f, 10.2f, 20.5f, 2.5f)
        roundRect(13.8f, 13.8f, 20.5f, 20.5f, 2.5f)
    }
    val List = lineIcon("list") {
        moveTo(9f, 6f); lineTo(20f, 6f)
        moveTo(9f, 12f); lineTo(20f, 12f)
        moveTo(9f, 18f); lineTo(20f, 18f)
        circle(4.7f, 6f, 1.1f); circle(4.7f, 12f, 1.1f); circle(4.7f, 18f, 1.1f)
    }
    val Lock = lineIcon("lock") {
        roundRect(4.8f, 10.3f, 19.2f, 20.5f, 3f)
        moveTo(8f, 10.2f); lineTo(8f, 7.8f)
        curveTo(8f, 5.3f, 9.8f, 3.4f, 12f, 3.4f)
        curveTo(14.2f, 3.4f, 16f, 5.3f, 16f, 7.8f)
        lineTo(16f, 10.2f)
        moveTo(12f, 14.3f); lineTo(12f, 16.5f)
    }
    val Shield = lineIcon("shield") {
        moveTo(12f, 2.8f); lineTo(20f, 6f); lineTo(20f, 12.2f)
        curveTo(20f, 17f, 16.6f, 20f, 12f, 21.4f)
        curveTo(7.4f, 20f, 4f, 17f, 4f, 12.2f)
        lineTo(4f, 6f); close()
        moveTo(8.5f, 12.1f); lineTo(11f, 14.6f); lineTo(15.7f, 9.4f)
    }
    val Refresh = lineIcon("refresh") {
        moveTo(20f, 5.2f); lineTo(20f, 10f); lineTo(15.2f, 10f)
        moveTo(4f, 18.8f); lineTo(4f, 14f); lineTo(8.8f, 14f)
        moveTo(5.2f, 9.2f)
        curveTo(6.4f, 5.8f, 9.2f, 3.8f, 12.7f, 3.8f)
        curveTo(15.3f, 3.8f, 17.5f, 5f, 19f, 7f)
        moveTo(18.8f, 14.8f)
        curveTo(17.6f, 18.2f, 14.8f, 20.2f, 11.3f, 20.2f)
        curveTo(8.7f, 20.2f, 6.5f, 19f, 5f, 17f)
    }
    val Share = lineIcon("share") {
        circle(18f, 5.5f, 2.6f); circle(6f, 12f, 2.6f); circle(18f, 18.5f, 2.6f)
        moveTo(8.3f, 10.7f); lineTo(15.7f, 6.8f)
        moveTo(8.3f, 13.3f); lineTo(15.7f, 17.2f)
    }
    val Star = lineIcon("star") {
        moveTo(12f, 3.2f); lineTo(14.7f, 8.8f); lineTo(20.8f, 9.7f)
        lineTo(16.4f, 14f); lineTo(17.5f, 20.1f); lineTo(12f, 17.2f)
        lineTo(6.5f, 20.1f); lineTo(7.6f, 14f); lineTo(3.2f, 9.7f)
        lineTo(9.3f, 8.8f); close()
    }
    val Coffee = lineIcon("coffee") {
        moveTo(4f, 7.5f); lineTo(16.5f, 7.5f); lineTo(16.5f, 14f)
        curveTo(16.5f, 17f, 14f, 19f, 10.2f, 19f)
        curveTo(6.5f, 19f, 4f, 17f, 4f, 14f); close()
        moveTo(16.5f, 9.2f); lineTo(18.4f, 9.2f)
        curveTo(21f, 9.2f, 21f, 14.2f, 18.4f, 14.2f)
        lineTo(16.5f, 14.2f)
        moveTo(6.5f, 21f); lineTo(14f, 21f)
    }
    val Cloud = lineIcon("cloud") {
        moveTo(7f, 18.5f)
        curveTo(3.8f, 18.5f, 2f, 16.4f, 2f, 13.8f)
        curveTo(2f, 11f, 4.4f, 9.2f, 6.8f, 9.2f)
        curveTo(7.3f, 5.7f, 9.9f, 3.6f, 13f, 3.6f)
        curveTo(16.6f, 3.6f, 19.4f, 6.2f, 19.4f, 9.7f)
        curveTo(21.5f, 9.8f, 22.5f, 11.6f, 22.5f, 13.6f)
        curveTo(22.5f, 16.3f, 20.5f, 18.5f, 17.5f, 18.5f)
        close()
        moveTo(12f, 11f); lineTo(12f, 16.5f)
        moveTo(9.6f, 13.5f); lineTo(12f, 11f); lineTo(14.4f, 13.5f)
    }
    val Heart = lineIcon("heart") {
        moveTo(12f, 20.5f)
        curveTo(3f, 14.8f, 2.2f, 10.1f, 4.2f, 6.9f)
        curveTo(6.3f, 3.4f, 10.6f, 4.3f, 12f, 7.2f)
        curveTo(13.4f, 4.3f, 17.7f, 3.4f, 19.8f, 6.9f)
        curveTo(21.8f, 10.1f, 21f, 14.8f, 12f, 20.5f)
        close()
    }
    val Wifi = lineIcon("wifi") {
        moveTo(3.5f, 9.4f)
        curveTo(8.2f, 4.7f, 15.8f, 4.7f, 20.5f, 9.4f)
        moveTo(6.5f, 12.6f)
        curveTo(9.6f, 9.5f, 14.4f, 9.5f, 17.5f, 12.6f)
        moveTo(9.5f, 15.7f)
        curveTo(10.9f, 14.3f, 13.1f, 14.3f, 14.5f, 15.7f)
        circle(12f, 18.7f, 1.05f)
    }
    val Archive = lineIcon("archive") {
        moveTo(3.5f, 4.5f); lineTo(20.5f, 4.5f); lineTo(20.5f, 8f); lineTo(3.5f, 8f); close()
        moveTo(5f, 8f); lineTo(5f, 19.5f); lineTo(19f, 19.5f); lineTo(19f, 8f)
        moveTo(9.5f, 12f); lineTo(14.5f, 12f)
    }
    val Appearance = Palette
    val Backup = Cloud
    val Google = lineIcon("google") {
        circle(12f, 12f, 8.8f)
        moveTo(20.8f, 12f); lineTo(12f, 12f)
        moveTo(12f, 12f); lineTo(12f, 7.5f)
        moveTo(12f, 7.5f); lineTo(16.5f, 7.5f)
        moveTo(6f, 8.5f); lineTo(6f, 15.5f)
        moveTo(6f, 15.5f); lineTo(12f, 15.5f)
    }
}
