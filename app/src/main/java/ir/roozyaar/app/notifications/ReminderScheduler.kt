package ir.roozyaar.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.roozyaar.app.MainActivity
import ir.roozyaar.app.R
import ir.roozyaar.app.data.AppSettings
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "roozyar_daily_reminders"
    const val ACTION_DAILY = "ir.roozyaar.app.action.DAILY_REMINDER"
    const val ACTION_WEEKLY = "ir.roozyaar.app.action.WEEKLY_REPORT"
    const val EXTRA_TYPE = "reminder_type"
    private const val DAILY_REQUEST = 4102
    private const val WEEKLY_REQUEST = 4104

    fun sync(context: Context, settings: AppSettings) {
        ensureChannel(context)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY
            putExtra(EXTRA_TYPE, "daily")
        }
        val pending = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val weeklyIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_WEEKLY
        }
        val weeklyPending = PendingIntent.getBroadcast(
            context,
            WEEKLY_REQUEST,
            weeklyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.cancel(pending)
        manager.cancel(weeklyPending)
        if (!settings.notificationsEnabled) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        if (settings.weeklyReport) {
            val weekly = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY)
                set(Calendar.HOUR_OF_DAY, 19)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 7)
            }
            manager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                weekly.timeInMillis,
                AlarmManager.INTERVAL_DAY * 7,
                weeklyPending
            )
        }

        val now = Calendar.getInstance()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, effectiveHour(settings))
            set(Calendar.MINUTE, settings.reminderMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= now.timeInMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        manager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    private fun effectiveHour(settings: AppSettings): Int {
        if (!settings.quietHours) return settings.reminderHour.coerceIn(0, 23)
        val hour = settings.reminderHour.coerceIn(0, 23)
        return if (hour >= 22 || hour < 7) 7 else hour
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "یادآورهای روزیار",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "یک یادآور کوتاه برای کارها و عادت‌های امروز"
            enableLights(false)
            enableVibration(true)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun show(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 4102
    ) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun showDaily(context: Context, settings: AppSettings) {
        val body = when {
            settings.taskReminders && settings.habitReminders ->
                "کارهای امروز و عادت‌هایت منتظر یک قدم کوچک‌اند. روزیار کنار توست."
            settings.taskReminders ->
                "یک کار کوچک از فهرست امروز، یک حس سبکی برای شب."
            settings.habitReminders ->
                "یک عادت کوچک امروز، یک زنجیره آرام برای فردا."
            else ->
                "امروز یک قدم کوچک برای خودت بردار."
        }
        show(context, "روزیار · امروز", body)
    }

    fun showWeekly(context: Context) {
        show(
            context,
            "روزیار · جمع‌بندی هفته",
            "هفته‌ات را یک نفس مرور کن؛ چه چیزی خوب پیش رفت و چه چیز کوچکی می‌تواند بهتر شود؟",
            notificationId = 4105
        )
    }

    fun showTest(context: Context) {
        show(
            context,
            "روزیار · یادآور آزمایشی",
            "همه چیز درست کار می‌کند. این یک یادآور نمونه است.",
            notificationId = 4103
        )
    }
}
