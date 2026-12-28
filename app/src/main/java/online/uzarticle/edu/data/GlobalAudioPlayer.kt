package online.uzarticle.edu.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Persistent singleton audio player powering both the in-app player & native MediaSession notification.
 */
object GlobalAudioPlayer {
    private var player: MediaPlayer? = null
    private var appContext: Context? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    var currentMedia by mutableStateOf<MediaItem?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPreparing by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set

    private val tickRunnable = object : Runnable {
        override fun run() {
            val p = player
            if (p != null && isPlaying) {
                runCatching {
                    positionMs = p.currentPosition.toLong()
                    if (durationMs <= 0L) durationMs = p.duration.toLong().coerceAtLeast(0L)
                }
                mainHandler.postDelayed(this, 500L)
            }
        }
    }

    private fun startTicker() {
        mainHandler.removeCallbacks(tickRunnable)
        mainHandler.post(tickRunnable)
    }

    private fun stopTicker() {
        mainHandler.removeCallbacks(tickRunnable)
    }

    private fun pushNotification(context: Context? = null) {
        val ctx = context?.applicationContext ?: appContext ?: return
        val item = currentMedia ?: return
        MediaNotificationHelper.show(
            context = ctx,
            title = item.title,
            author = item.authorName,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs
        )
    }

    fun toggleOrPlay(context: Context, item: MediaItem) {
        val appCtx = context.applicationContext
        appContext = appCtx
        val same = currentMedia?.id == item.id
        if (same && player != null && !isPreparing) {
            togglePlayPause(appCtx)
            return
        }

        stop(appCtx)
        currentMedia = item
        isPreparing = true
        positionMs = 0L
        durationMs = 0L
        val localFile = DownloadStore.findLocalFile(appCtx, item.id)
        val src = localFile?.absolutePath ?: item.mediaUrl
        if (src.isBlank()) {
            isPreparing = false
            Toast.makeText(appCtx, "No audio source", Toast.LENGTH_SHORT).show()
            return
        }

        pushNotification(appCtx)

        runCatching {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(src)
                setOnPreparedListener {
                    this@GlobalAudioPlayer.isPreparing = false
                    this@GlobalAudioPlayer.durationMs = it.duration.toLong().coerceAtLeast(0L)
                    this@GlobalAudioPlayer.positionMs = 0L
                    this@GlobalAudioPlayer.isPlaying = true
                    it.start()
                    startTicker()
                    pushNotification(appCtx)
                }
                setOnCompletionListener {
                    this@GlobalAudioPlayer.isPlaying = false
                    this@GlobalAudioPlayer.positionMs = this@GlobalAudioPlayer.durationMs
                    stopTicker()
                    pushNotification(appCtx)
                }
                setOnErrorListener { _, _, _ ->
                    this@GlobalAudioPlayer.isPreparing = false
                    this@GlobalAudioPlayer.isPlaying = false
                    stopTicker()
                    MediaNotificationHelper.cancel(appCtx)
                    Toast.makeText(appCtx, "Audio playback error", Toast.LENGTH_SHORT).show()
                    true
                }
                prepareAsync()
            }
        }.onFailure {
            isPreparing = false
            isPlaying = false
            stopTicker()
            MediaNotificationHelper.cancel(appCtx)
            Toast.makeText(appCtx, "Cannot play audio", Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePlayPause(context: Context? = null) {
        val p = player ?: return
        if (isPreparing) return
        val ctx = context?.applicationContext ?: appContext
        if (p.isPlaying) {
            p.pause()
            isPlaying = false
            positionMs = p.currentPosition.toLong()
            stopTicker()
        } else {
            p.start()
            isPlaying = true
            startTicker()
        }
        pushNotification(ctx)
    }

    fun seekTo(targetMs: Long, context: Context? = null) {
        val p = player ?: return
        if (isPreparing) return
        val clamped = if (durationMs > 0L) targetMs.coerceIn(0L, durationMs) else targetMs.coerceAtLeast(0L)
        runCatching { p.seekTo(clamped.toInt()) }
        positionMs = clamped
        pushNotification(context)
    }

    fun seekBy(deltaMs: Long, context: Context? = null) {
        val p = player ?: return
        if (isPreparing) return
        val cur = runCatching { p.currentPosition.toLong() }.getOrDefault(positionMs)
        seekTo(cur + deltaMs, context)
    }

    fun stop(context: Context? = null) {
        stopTicker()
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentMedia = null
        isPlaying = false
        isPreparing = false
        positionMs = 0L
        durationMs = 0L
        val ctx = context?.applicationContext ?: appContext
        if (ctx != null) {
            MediaNotificationHelper.cancel(ctx)
        }
    }
}
