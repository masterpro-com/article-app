package online.uzarticle.edu.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import online.uzarticle.edu.MainActivity
import online.uzarticle.edu.R

object MediaNotificationHelper {
    private const val CHANNEL_ID = "article_media_playback"
    private const val NOTIF_ID = 4201
    const val ACTION_PLAY_PAUSE = "online.uzarticle.edu.MEDIA_PLAY_PAUSE"
    const val ACTION_STOP = "online.uzarticle.edu.MEDIA_STOP"

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Media Playback",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Pinned controls for playing Article Edu media"
                    setShowBadge(false)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun show(context: Context, title: String, author: String, isPlaying: Boolean) {
        val appCtx = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appCtx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannel(appCtx)

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val openIntent = Intent(appCtx, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(appCtx, 0, openIntent, flags)

        val togglePi = PendingIntent.getBroadcast(
            appCtx, 1,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_PLAY_PAUSE),
            flags
        )
        val stopPi = PendingIntent.getBroadcast(
            appCtx, 2,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_STOP),
            flags
        )

        val notif = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.article_logo)
            .setContentTitle(title.ifBlank { "Article Edu Media" })
            .setContentText(author.ifBlank { "Playing" })
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPi)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                togglePi
            )
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPi)
            .build()

        val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(NOTIF_ID, notif)
    }

    fun cancel(context: Context) {
        val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIF_ID)
    }
}

class MediaActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MediaNotificationHelper.ACTION_PLAY_PAUSE -> {
                GlobalAudioPlayer.togglePlayPause(context)
            }
            MediaNotificationHelper.ACTION_STOP -> {
                GlobalAudioPlayer.stop(context)
            }
        }
    }
}
