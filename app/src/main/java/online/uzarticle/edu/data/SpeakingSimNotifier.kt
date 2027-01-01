package online.uzarticle.edu.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import online.uzarticle.edu.MainActivity
import online.uzarticle.edu.R

/**
 * Pins a live chronometer countdown notification while the Speaking Part 2
 * Exam Simulator is active. System UI continues ticking the countdown even
 * if the OS temporarily reclaims the app process on low-RAM devices.
 */
object SpeakingSimNotifier {
    private const val CHANNEL_ID = "speaking_sim_timer"
    private const val CHANNEL_NAME = "Speaking Exam Timer"
    private const val NOTIFICATION_ID = 4102

    private fun manager(ctx: Context): NotificationManager =
        ctx.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = manager(ctx)
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows your active Speaking exam countdown."
                    setShowBadge(false)
                    enableVibration(false)
                    setSound(null, null)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun canPost(ctx: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx.applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun openAppIntent(ctx: Context): PendingIntent {
        val intent = Intent(ctx.applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(ctx.applicationContext, NOTIFICATION_ID, intent, flags)
    }

    fun showCountdown(
        ctx: Context,
        phase: Int,
        topic: String,
        endAtMs: Long
    ) {
        if (!canPost(ctx)) return
        ensureChannel(ctx)
        val title = when (phase) {
            1 -> "Speaking Part 2 · Preparation"
            2 -> "Speaking Part 2 · Speaking Now"
            else -> "Speaking Part 2"
        }
        val body = if (topic.isNotBlank()) {
            "$topic · Tap to return to your exam"
        } else {
            "Tap to return to your active exam"
        }
        val builder = NotificationCompat.Builder(ctx.applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.article_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openAppIntent(ctx))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setWhen(endAtMs)
            .setShowWhen(true)
            .setUsesChronometer(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            builder.setChronometerCountDown(true)
        }
        runCatching { manager(ctx).notify(NOTIFICATION_ID, builder.build()) }
    }

    fun showComplete(ctx: Context, topic: String, wordCount: Int) {
        if (!canPost(ctx)) return
        ensureChannel(ctx)
        val body = buildString {
            if (topic.isNotBlank()) append("$topic · ")
            append(if (wordCount > 0) "$wordCount words saved. Tap to review." else "Tap to review your summary.")
        }
        val notif = NotificationCompat.Builder(ctx.applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.article_logo)
            .setContentTitle("Speaking Simulation Complete")
            .setContentText(body)
            .setContentIntent(openAppIntent(ctx))
            .setAutoCancel(true)
            .setOngoing(false)
            .setUsesChronometer(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching { manager(ctx).notify(NOTIFICATION_ID, notif) }
    }

    fun cancel(ctx: Context) {
        runCatching { manager(ctx).cancel(NOTIFICATION_ID) }
    }
}
