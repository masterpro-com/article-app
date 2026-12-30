package online.uzarticle.edu.data

import android.content.Context
import org.json.JSONArray
import java.io.File

/**
 * Offline on-device TinyASR engine (en-ru-uk + Silero VAD bundled inside APK assets).
 * Zero network requests, zero popup dialogs.
 */
object TinyAsrEngine {
    const val SAMPLE_RATE = 16_000
    private const val ASSET_DIR = "models"
    private const val ASR_FILE = "en-ru-uk.tzf"
    private const val VAD_FILE = "silero_vad.onnx"

    private val libraryLoaded: Boolean by lazy {
        runCatching {
            System.loadLibrary("tinyasr_jni")
            true
        }.getOrDefault(false)
    }

    @Volatile
    private var modelHandle: Long = 0L

    private external fun nativeGetLastError(): String
    private external fun nativeLoad(asrPath: String, vadPath: String): Long
    private external fun nativeFree(handle: Long)
    private external fun nativeSessionNew(modelHandle: Long, lang: String): Long
    private external fun nativeSessionPush(sessionHandle: Long, pcm: FloatArray): String
    private external fun nativeSessionFinish(sessionHandle: Long): String
    private external fun nativeSessionFree(sessionHandle: Long)
    private external fun nativeFileNew(modelHandle: Long, lang: String): Long
    private external fun nativeFilePush(fileHandle: Long, pcm: FloatArray)
    private external fun nativeFileFinish(fileHandle: Long)
    private external fun nativeFileNext(fileHandle: Long): String?
    private external fun nativeFileFree(fileHandle: Long)

    fun isNativeAvailable(): Boolean = libraryLoaded

    @Synchronized
    fun ensureLoaded(context: Context): Result<Unit> {
        if (!libraryLoaded) {
            return Result.failure(IllegalStateException("Offline TinyASR native engine is unavailable on this device ABI."))
        }
        if (modelHandle != 0L) return Result.success(Unit)
        return runCatching {
            val outDir = File(context.applicationContext.filesDir, "tinyasr").apply { mkdirs() }
            val asrOut = copyAssetIfNeeded(context, "$ASSET_DIR/$ASR_FILE", File(outDir, ASR_FILE))
            val vadOut = copyAssetIfNeeded(context, "$ASSET_DIR/$VAD_FILE", File(outDir, VAD_FILE))
            val h = nativeLoad(asrOut.absolutePath, vadOut.absolutePath)
            if (h == 0L) {
                throw IllegalStateException(nativeGetLastError().ifBlank { "Failed to load TinyASR model." })
            }
            modelHandle = h
        }
    }

    private fun copyAssetIfNeeded(context: Context, assetPath: String, dest: File): File {
        if (dest.exists() && dest.length() > 1024L) return dest
        context.assets.open(assetPath).use { input ->
            dest.outputStream().use { output -> input.copyTo(output, 65_536) }
        }
        return dest
    }

    fun startSession(lang: String = "en"): Long {
        if (modelHandle == 0L) return 0L
        return nativeSessionNew(modelHandle, lang)
    }

    fun pushAudio(sessionHandle: Long, pcm: FloatArray): String {
        if (sessionHandle == 0L) return "[]"
        return nativeSessionPush(sessionHandle, pcm)
    }

    fun finishSession(sessionHandle: Long): String {
        if (sessionHandle == 0L) return "[]"
        return nativeSessionFinish(sessionHandle)
    }

    fun closeSession(sessionHandle: Long) {
        if (sessionHandle != 0L) nativeSessionFree(sessionHandle)
    }

    fun fileNew(lang: String = "en"): Long = if (modelHandle == 0L) 0L else nativeFileNew(modelHandle, lang)
    fun filePush(fileHandle: Long, pcm: FloatArray) { if (fileHandle != 0L) nativeFilePush(fileHandle, pcm) }
    fun fileFinish(fileHandle: Long) { if (fileHandle != 0L) nativeFileFinish(fileHandle) }
    fun fileNext(fileHandle: Long): String? = if (fileHandle == 0L) null else nativeFileNext(fileHandle)
    fun fileFree(fileHandle: Long) { if (fileHandle != 0L) nativeFileFree(fileHandle) }

    fun lastError(): String = if (libraryLoaded) nativeGetLastError() else ""

    data class Events(
        val committedAppend: String = "",
        val replaceAll: String? = null,
        val partial: String? = null
    )

    fun parseEvents(jsonText: String): Events {
        if (jsonText.isBlank() || jsonText == "[]") return Events()
        val committedBuf = StringBuilder()
        var replaceText: String? = null
        var partialText: String? = null
        runCatching {
            val arr = JSONArray(jsonText)
            for (i in 0 until arr.length()) {
                val ev = arr.optJSONObject(i) ?: continue
                when (ev.optString("type")) {
                    "commit" -> {
                        val words = ev.optJSONArray("words") ?: continue
                        for (j in 0 until words.length()) {
                            val w = words.optJSONObject(j)?.optString("text").orEmpty()
                            if (w.isNotBlank()) {
                                if (committedBuf.isNotEmpty() && !w.startsWith("\n")) committedBuf.append(' ')
                                committedBuf.append(w)
                            }
                        }
                    }
                    "replace" -> {
                        val words = ev.optJSONArray("words") ?: continue
                        val sb = StringBuilder()
                        for (j in 0 until words.length()) {
                            val w = words.optJSONObject(j)?.optString("text").orEmpty()
                            if (w.isNotBlank()) {
                                if (sb.isNotEmpty() && !w.startsWith("\n")) sb.append(' ')
                                sb.append(w)
                            }
                        }
                        replaceText = sb.toString()
                    }
                    "partial" -> {
                        val open = ev.optJSONArray("open")
                        val tail = ev.optJSONArray("tail")
                        val sb = StringBuilder()
                        if (open != null) {
                            for (j in 0 until open.length()) {
                                val w = open.optJSONObject(j)?.optString("text").orEmpty()
                                if (w.isNotBlank()) {
                                    if (sb.isNotEmpty()) sb.append(' ')
                                    sb.append(w)
                                }
                            }
                        }
                        if (tail != null) {
                            for (j in 0 until tail.length()) {
                                val w = tail.optJSONObject(j)?.optString("text").orEmpty()
                                if (w.isNotBlank()) {
                                    if (sb.isNotEmpty()) sb.append(' ')
                                    sb.append(w)
                                }
                            }
                        }
                        partialText = sb.toString()
                    }
                }
            }
        }
        return Events(
            committedAppend = committedBuf.toString().trim(),
            replaceAll = replaceText?.trim(),
            partial = partialText?.trim()
        )
    }
}
