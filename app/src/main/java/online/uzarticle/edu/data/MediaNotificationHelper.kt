package online.uzarticle.edu.data

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import androidx.core.content.ContextCompat
import online.uzarticle.edu.MainActivity
import online.uzarticle.edu.R

/**
 * Full native MediaSession + Notification.MediaStyle player for notification shade & lock screen.
 * Supports Play/Pause, Rewind 10s, Forward 10s, Stop, and live Seekbar scrubbing.
 */
object MediaNotificationHelper {
    private const val CHANNEL_ID = "article_media_playback"
    private const val NOTIF_ID = 4201
    const val ACTION_PLAY_PAUSE = "online.uzarticle.edu.MEDIA_PLAY_PAUSE"
    const val ACTION_REWIND = "online.uzarticle.edu.MEDIA_REWIND"
    const val ACTION_FORWARD = "online.uzarticle.edu.MEDIA_FORWARD"
    const val ACTION_STOP = "online.uzarticle.edu.MEDIA_STOP"

    private var mediaSession: MediaSession? = null

    private fun ensureSession(context: Context): MediaSession {
        val existing = mediaSession
        if (existing != null) return existing
        return MediaSession(context.applicationContext, "ArticleEduMedia").apply {
            isActive = true
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    if (!GlobalAudioPlayer.isPlaying) GlobalAudioPlayer.togglePlayPause(context)
                }

                override fun onPause() {
                    if (GlobalAudioPlayer.isPlaying) GlobalAudioPlayer.togglePlayPause(context)
                }

                override fun onStop() {
                    GlobalAudioPlayer.stop(context)
                }

                override fun onSeekTo(pos: Long) {
                    GlobalAudioPlayer.seekTo(pos, context)
                }

                override fun onRewind() {
                    GlobalAudioPlayer.seekBy(-10_000L, context)
                }

                override fun onFastForward() {
                    GlobalAudioPlayer.seekBy(10_000L, context)
                }
            })
            mediaSession = this
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Media Playback",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Interactive media controls for Article Edu"
                    setShowBadge(false)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun show(
        context: Context,
        title: String,
        author: String,
        isPlaying: Boolean,
        positionMs: Long = 0L,
        durationMs: Long = 0L
    ) {
        val appCtx = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appCtx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureChannel(appCtx)
        val session = ensureSession(appCtx)

        val meta = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title.ifBlank { "Article Edu Audio" })
            .putString(MediaMetadata.METADATA_KEY_ARTIST, author.ifBlank { "Article Edu" })
            .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs.coerceAtLeast(0L))
            .build()
        session.setMetadata(meta)

        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_REWIND or
            PlaybackState.ACTION_FAST_FORWARD

        val state = PlaybackState.Builder()
            .setActions(actions)
            .setState(
                if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                positionMs.coerceAtLeast(0L),
                if (isPlaying) 1.0f else 0.0f
            )
            .build()
        session.setPlaybackState(state)
        session.isActive = true

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val openIntent = Intent(appCtx, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(appCtx, 0, openIntent, flags)

        val rewindPi = PendingIntent.getBroadcast(
            appCtx, 1,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_REWIND),
            flags
        )
        val togglePi = PendingIntent.getBroadcast(
            appCtx, 2,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_PLAY_PAUSE),
            flags
        )
        val forwardPi = PendingIntent.getBroadcast(
            appCtx, 3,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_FORWARD),
            flags
        )
        val stopPi = PendingIntent.getBroadcast(
            appCtx, 4,
            Intent(appCtx, MediaActionReceiver::class.java).setAction(ACTION_STOP),
            flags
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(appCtx, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(appCtx)
        }

        val notif = builder
            .setSmallIcon(R.drawable.article_logo)
            .setContentTitle(title.ifBlank { "Article Edu Audio" })
            .setContentText(author.ifBlank { "Playing" })
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(contentPi)
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(session.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_rew, "-10s", rewindPi).build())
            .addAction(
                Notification.Action.Builder(
                    if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                    if (isPlaying) "Pause" else "Play",
                    togglePi
                ).build()
            )
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_ff, "+10s", forwardPi).build())
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPi).build())
            .build()

        val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(NOTIF_ID, notif)
    }

    fun cancel(context: Context) {
        val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIF_ID)
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
    }
}

class MediaActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MediaNotificationHelper.ACTION_REWIND -> GlobalAudioPlayer.seekBy(-10_000L, context)
            MediaNotificationHelper.ACTION_PLAY_PAUSE -> GlobalAudioPlayer.togglePlayPause(context)
            MediaNotificationHelper.ACTION_FORWARD -> GlobalAudioPlayer.seekBy(10_000L, context)
            MediaNotificationHelper.ACTION_STOP -> GlobalAudioPlayer.stop(context)
        }
    }
}
