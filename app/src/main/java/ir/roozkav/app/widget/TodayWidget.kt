package ir.roozkav.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ir.roozkav.app.MainActivity
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.RoozkavRepository

private val Paper = ColorProvider(Color(0xFFFFFDF9))
private val Ink = ColorProvider(Color(0xFF1B1C28))
private val InkSecondary = ColorProvider(Color(0xFF444351))
private val Muted = ColorProvider(Color(0xFF77717F))
private val Track = ColorProvider(Color(0xFFF0EBE0))
private val Hero = ColorProvider(Color(0xFF2C2C58))
private val OnHero = ColorProvider(Color(0xFFF8F5FF))
private val Mint = ColorProvider(Color(0xFF4FCFAD))
private val Coral = ColorProvider(Color(0xFFD96359))

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                TodayContent(snapshot)
            }
        }
    }

    private fun loadSnapshot(context: Context): TodaySnapshot = runCatching {
        // readSnapshot() deliberately avoids refresh(), so painting the widget never
        // bounces back into WidgetRefresh and loops.
        TodaySnapshot.from(RoozkavRepository(context).readSnapshot())
    }.getOrElse {
        TodaySnapshot(jalaliTitle = "امروز", weekday = "یک قدم کوچک کافی است")
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            TodayWidget().updateAll(context)
        }
    }
}

@Composable
private fun TodayContent(snapshot: TodaySnapshot) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Paper)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Header(snapshot)
        Spacer(GlanceModifier.height(10.dp))
        if (snapshot.hasNothingToday) {
            EmptyLine()
        } else {
            snapshot.tasks.forEach { task -> TaskRow(task) }
            val hidden = snapshot.total - snapshot.tasks.size
            if (hidden > 0) {
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = "و " + PersianDate.toPersianDigits(hidden.toString()) + " کار دیگر",
                    style = TextStyle(fontSize = 10.sp, color = Muted)
                )
            }
        }
        Spacer(GlanceModifier.height(8.dp))
        Footer(snapshot)
    }
}

@Composable
private fun Header(snapshot: TodaySnapshot) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = "روزکاو",
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
            )
            Text(
                text = snapshot.weekday + " · " + snapshot.jalaliTitle,
                style = TextStyle(fontSize = 10.sp, color = Muted)
            )
        }
        Box(
            modifier = GlanceModifier
                .size(40.dp)
                .background(Hero)
                .cornerRadius(13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = PersianDate.toPersianDigits(snapshot.done.toString()) + "/" +
                    PersianDate.toPersianDigits(snapshot.total.toString()),
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnHero)
            )
        }
    }
}

@Composable
private fun TaskRow(task: WidgetTask) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .background(Track)
            .cornerRadius(11.dp)
            .padding(horizontal = 9.dp, vertical = 7.dp)
            .clickable(
                actionRunCallback<ToggleTaskAction>(
                    actionParametersOf(ToggleTaskAction.TASK_ID to task.id)
                )
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(8.dp)
                .background(if (task.isHigh) Coral else Mint)
                .cornerRadius(4.dp)
        ) {}
        Spacer(GlanceModifier.width(7.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = task.title,
                maxLines = 1,
                style = TextStyle(fontSize = 12.sp, color = Ink)
            )
            if (task.time != null) {
                Text(
                    text = PersianDate.formatTime(task.time),
                    style = TextStyle(fontSize = 9.sp, color = Muted)
                )
            }
        }
        Text(text = "✓", style = TextStyle(fontSize = 14.sp, color = InkSecondary))
    }
}

@Composable
private fun EmptyLine() {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(Track)
            .cornerRadius(11.dp)
            .padding(12.dp)
    ) {
        Text(
            text = "امروز کار بازی نداری",
            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Ink)
        )
        Text(
            text = "یک نفس عمیق، یا یک کار کوچک تازه",
            style = TextStyle(fontSize = 10.sp, color = Muted)
        )
    }
}

@Composable
private fun Footer(snapshot: TodaySnapshot) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "تمرکز " + PersianDate.toPersianDigits(snapshot.focusMinutes.toString()) + " دقیقه",
            style = TextStyle(fontSize = 10.sp, color = InkSecondary)
        )
        Spacer(GlanceModifier.defaultWeight())
        if (snapshot.habitStreak > 0) {
            Text(
                text = "زنجیره " + PersianDate.toPersianDigits(snapshot.habitStreak.toString()) + " روز",
                style = TextStyle(fontSize = 10.sp, color = Muted)
            )
        }
    }
}
