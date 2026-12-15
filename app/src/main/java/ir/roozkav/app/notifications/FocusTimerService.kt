package ir.roozkav.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import ir.roozkav.app.MainActivity
import ir.roozkav.app.R

/**
 * Keeps a focus session alive while the app is in the background.
 *
 * The service only owns the countdown notification; all state is persisted in
 * [FocusTimerStore] so the UI can re-attach after process death.
 */
class FocusTimerService : Service() {

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfSafely()
            return START_NOT_STICKY
        }
        val state = FocusTimerStore.load(this)
        if (!state.active) {
            stopSelfSafely()
            return START_NOT_STICKY
        }
        startForegroundCompat(state)
        return START_STICKY
    }

    private fun startForegroundCompat(state: FocusTimerState) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(state.label)
            .setContentText(PersianRemaining.format(state.remainingSeconds))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentIntent(openAppIntent())
            .setWhen(state.endAt.takeIf { state.running && it > 0 } ?: 0L)
            .setUsesChronometer(state.running && state.endAt > 0L)
            .setShowWhen(state.running && state.endAt > 0L)
            .addAction(0, "پایان", stopIntent())
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, 0)
        }
    }

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun stopIntent(): PendingIntent = PendingIntent.getService(
        this,
        1,
        Intent(this, FocusTimerService::class.java).apply { action = ACTION_STOP },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun stopSelfSafely() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // A focus session must outlive the task swipe; the service stops itself when the timer ends.
        super.onTaskRemoved(rootIntent)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "تمرکز در جریان",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "کرنومتر جلسه تمرکز"
            setShowBadge(false)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "roozkav_focus_timer"
        const val NOTIFICATION_ID = 4106
        const val ACTION_START = "ir.roozkav.app.action.FOCUS_START"
        const val ACTION_STOP = "ir.roozkav.app.action.FOCUS_STOP"

        fun start(context: Context) {
            val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_START }
            try {
                if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent)
            } catch (_: IllegalStateException) {
                // Background start restriction: the in-app countdown still runs, only the
                // system notification is skipped.
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_STOP }
            runCatching { context.startService(intent) }
        }
    }
}

private object PersianRemaining {
    fun format(seconds: Int): String {
        val m = (seconds / 60).toString().padStart(2, '0')
        val s = (seconds % 60).toString().padStart(2, '0')
        val persian = "۰۱۲۳۴۵۶۷۸۹"
        return "$m:$s".map { ch -> if (ch in '0'..'9') persian[ch - '0'] else ch }.joinToString("")
    }
}
