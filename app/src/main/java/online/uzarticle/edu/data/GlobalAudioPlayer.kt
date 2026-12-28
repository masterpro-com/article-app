package online.uzarticle.edu.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Lightweight singleton audio player powering the persistent Global Mini Player across all tabs.
 */
object GlobalAudioPlayer {
    private var player: MediaPlayer? = null

    var currentMedia by mutableStateOf<MediaItem?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPreparing by mutableStateOf(false)
        private set

    fun toggleOrPlay(context: Context, item: MediaItem) {
        val same = currentMedia?.id == item.id
        if (same && player != null && !isPreparing) {
            if (player?.isPlaying == true) {
                player?.pause()
                isPlaying = false
            } else {
                player?.start()
                isPlaying = true
            }
            return
        }

        stop()
        currentMedia = item
        isPreparing = true
        val localFile = DownloadStore.findLocalFile(context, item.id)
        val src = localFile?.absolutePath ?: item.mediaUrl
        if (src.isBlank()) {
            isPreparing = false
            Toast.makeText(context, "No audio source", Toast.LENGTH_SHORT).show()
            return
        }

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
                }
                setOnCompletionListener {
                    this@GlobalAudioPlayer.isPlaying = false
                }
                setOnErrorListener { _, _, _ ->
                    this@GlobalAudioPlayer.isPreparing = false
                    this@GlobalAudioPlayer.isPlaying = false
                    Toast.makeText(context, "Audio playback error", Toast.LENGTH_SHORT).show()
                    true
                }
                prepareAsync()
            }
        }.onFailure {
            isPreparing = false
            isPlaying = false
            Toast.makeText(context, "Cannot play audio", Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePlayPause() {
        val p = player ?: return
        if (isPreparing) return
        if (p.isPlaying) {
            p.pause()
            isPlaying = false
        } else {
            p.start()
            isPlaying = true
        }
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentMedia = null
        isPlaying = false
        isPreparing = false
    }
}
