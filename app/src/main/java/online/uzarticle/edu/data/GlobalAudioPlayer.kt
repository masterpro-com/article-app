package online.uzarticle.edu.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Lightweight singleton audio player powering the persistent Global Mini Player & Pinned Notification.
 */
object GlobalAudioPlayer {
    private var player: MediaPlayer? = null
    private var appContext: Context? = null

    var currentMedia by mutableStateOf<MediaItem?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPreparing by mutableStateOf(false)
        private set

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
        val localFile = DownloadStore.findLocalFile(appCtx, item.id)
        val src = localFile?.absolutePath ?: item.mediaUrl
        if (src.isBlank()) {
            isPreparing = false
            Toast.makeText(appCtx, "No audio source", Toast.LENGTH_SHORT).show()
            return
        }

        MediaNotificationHelper.show(appCtx, item.title, item.authorName, isPlaying = false)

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
                    this@GlobalAudioPlayer.isPlaying = true
                    it.start()
                    MediaNotificationHelper.show(appCtx, item.title, item.authorName, isPlaying = true)
                }
                setOnCompletionListener {
                    this@GlobalAudioPlayer.isPlaying = false
                    MediaNotificationHelper.show(appCtx, item.title, item.authorName, isPlaying = false)
                }
                setOnErrorListener { _, _, _ ->
                    this@GlobalAudioPlayer.isPreparing = false
                    this@GlobalAudioPlayer.isPlaying = false
                    MediaNotificationHelper.cancel(appCtx)
                    Toast.makeText(appCtx, "Audio playback error", Toast.LENGTH_SHORT).show()
                    true
                }
                prepareAsync()
            }
        }.onFailure {
            isPreparing = false
            isPlaying = false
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
        } else {
            p.start()
            isPlaying = true
        }
        val item = currentMedia
        if (ctx != null && item != null) {
            MediaNotificationHelper.show(ctx, item.title, item.authorName, isPlaying = isPlaying)
        }
    }

    fun stop(context: Context? = null) {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentMedia = null
        isPlaying = false
        isPreparing = false
        val ctx = context?.applicationContext ?: appContext
        if (ctx != null) {
            MediaNotificationHelper.cancel(ctx)
        }
    }
}
