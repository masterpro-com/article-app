package online.uzarticle.edu.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import online.uzarticle.edu.MainActivity
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Foreground service that runs offline media subtitle generation safely even when
 * the user switches apps or locks the screen during long podcasts/lectures.
 */
object SubtitleStudioState {
    var running by mutableStateOf(false)
    var progressPct by mutableIntStateOf(0)
    var statusText by mutableStateOf("")
    var errorMsg by mutableStateOf<String?>(null)
    var mediaName by mutableStateOf("")
    var lines by mutableStateOf<List<SubtitleLine>>(emptyList())
    val cancelFlag = AtomicBoolean(false)

    fun reset() {
        progressPct = 0
        statusText = ""
        errorMsg = null
        lines = emptyList()
    }
}

class SubtitleStudioService : Service() {
    companion object {
        const val CHANNEL_ID = "subtitle_studio_channel"
        const val NOTIF_ID = 4207
        const val ACTION_START = "online.uzarticle.edu.SUBTITLE_START"
        const val ACTION_STOP = "online.uzarticle.edu.SUBTITLE_STOP"
        const val EXTRA_URI = "extra_uri"
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_LANG = "extra_lang"

        fun start(context: Context, uri: Uri, displayName: String, lang: String) {
            val intent = Intent(context, SubtitleStudioService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_URI, uri.toString())
                putExtra(EXTRA_NAME, displayName)
                putExtra(EXTRA_LANG, lang)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            SubtitleStudioState.cancelFlag.set(true)
            val intent = Intent(context, SubtitleStudioService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }

    private val main = Handler(Looper.getMainLooper())
    private val workerRunning = AtomicBoolean(false)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        if (intent?.action == ACTION_STOP) {
            SubtitleStudioState.cancelFlag.set(true)
            return START_NOT_STICKY
        }

        val uriStr = intent?.getStringExtra(EXTRA_URI)
        val display = intent?.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "media" }
        val lang = intent?.getStringExtra(EXTRA_LANG).orEmpty().ifBlank { "en" }

        if (uriStr.isNullOrBlank() || workerRunning.getAndSet(true)) {
            return START_NOT_STICKY
        }

        val notif = buildNotification("Preparing subtitles for $display...", 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        SubtitleStudioState.cancelFlag.set(false)
        main.post {
            SubtitleStudioState.running = true
            SubtitleStudioState.mediaName = display
            SubtitleStudioState.progressPct = 0
            SubtitleStudioState.errorMsg = null
            SubtitleStudioState.lines = emptyList()
            SubtitleStudioState.statusText = "Preparing media on device..."
        }

        val uri = Uri.parse(uriStr)
        Thread {
            val studioDir = File(applicationContext.filesDir, "subtitle_studio").apply { mkdirs() }
            val tempFile = File(studioDir, "input_${System.currentTimeMillis()}.media")
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output -> input.copyTo(output, bufferSize = 64 * 1024) }
                } ?: throw IllegalStateException("Could not open the selected file.")

                if (SubtitleStudioState.cancelFlag.get()) {
                    finishJob("Cancelled.", null)
                    return@Thread
                }

                main.post { SubtitleStudioState.statusText = "Generating subtitles offline..." }
                val res = MediaSubtitleGenerator.generate(
                    context = applicationContext,
                    mediaId = "studio_${display.hashCode()}",
                    mediaFile = tempFile,
                    lang = lang,
                    onProgress = { pct ->
                        main.post {
                            SubtitleStudioState.progressPct = pct
                            updateNotification("Generating subtitles ($pct%)", pct)
                        }
                    },
                    onLinesUpdated = { updated ->
                        main.post { SubtitleStudioState.lines = updated }
                    },
                    shouldStop = { SubtitleStudioState.cancelFlag.get() }
                )

                res.onSuccess { finalLines ->
                    val status = when {
                        SubtitleStudioState.cancelFlag.get() -> "Stopped (${finalLines.size} lines captured)."
                        finalLines.isEmpty() -> "No clear speech detected in this file."
                        else -> "Done — ${finalLines.size} subtitle lines ready."
                    }
                    main.post {
                        SubtitleStudioState.lines = finalLines
                        if (!SubtitleStudioState.cancelFlag.get()) {
                            SubtitleStudioState.progressPct = 100
                        }
                    }
                    finishJob(status, null)
                }.onFailure { err ->
                    finishJob("", err.message ?: "Could not generate subtitles.")
                }
            } catch (e: Exception) {
                finishJob("", e.message ?: "Could not read this media file.")
            } finally {
                runCatching { if (tempFile.exists()) tempFile.delete() }
            }
        }.start()

        return START_NOT_STICKY
    }

    private fun finishJob(status: String, error: String?) {
        workerRunning.set(false)
        main.post {
            SubtitleStudioState.running = false
            SubtitleStudioState.statusText = status
            SubtitleStudioState.errorMsg = error
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Subtitle Studio",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows offline subtitle generation progress."
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun updateNotification(text: String, progress: Int) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(text, progress))
    }

    private fun buildNotification(text: String, progress: Int): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SubtitleStudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("Subtitle Studio")
            .setContentText(text)
            .setProgress(100, progress.coerceIn(0, 100), progress <= 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopIntent)
            .build()
    }
}
