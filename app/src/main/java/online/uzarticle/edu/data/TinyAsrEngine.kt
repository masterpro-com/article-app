package online.uzarticle.edu.data

import android.content.Context
import org.json.JSONArray
import java.io.File

/**
 * Offline on-device TinyASR engine (uz + en-ru-uk + Silero VAD + TinyLID auto-detect).
 * Zero network requests, zero popup dialogs.
 */
object TinyAsrEngine {
    const val SAMPLE_RATE = 16_000
    private const val ASSET_DIR = "models"
    private const val ASR_EN_RU_FILE = "en-ru-uk.tzf"
    private const val ASR_UZ_FILE = "uz.tzf"
    private const val VAD_FILE = "silero_vad.onnx"
    private const val LID_FILE = "tinylid.bin"

    private val libraryLoaded: Boolean by lazy {
        runCatching {
            System.loadLibrary("tinyasr_jni")
            true
        }.getOrDefault(false)
    }

    @Volatile
    private var enRuHandle: Long = 0L

    @Volatile
    private var uzHandle: Long = 0L

    @Volatile
    private var lidHandle: Long = 0L

    @Volatile
    private var cachedOutDir: File? = null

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
    private external fun nativeLidLoad(lidPath: String, vadPath: String): Long
    private external fun nativeLidDetect(lidHandle: Long, pcm: FloatArray, candidates: String): String
    private external fun nativeLidFree(lidHandle: Long)

    fun isNativeAvailable(): Boolean = libraryLoaded

    private fun normalizeLang(lang: String): String {
        val low = lang.trim().lowercase()
        return when {
            low.startsWith("uz") -> "uz"
            low.startsWith("ru") -> "ru"
            low.startsWith("uk") -> "uk"
            else -> "en"
        }
    }

    private fun apiLangCode(norm: String): String = if (norm == "uz") "uz-Latn" else norm

    private fun hasAsset(context: Context, path: String): Boolean {
        return runCatching {
            context.assets.open(path).use { true }
        }.getOrDefault(false)
    }

    private fun copyAssetIfNeeded(context: Context, assetPath: String, dest: File): File {
        if (dest.exists() && dest.length() > 1024L) return dest
        context.assets.open(assetPath).use { input ->
            dest.outputStream().use { output -> input.copyTo(output, 65_536) }
        }
        return dest
    }

    @Synchronized
    fun ensureLoaded(context: Context, lang: String = "en"): Result<Unit> {
        if (!libraryLoaded) {
            return Result.failure(IllegalStateException("Voice recognition is unavailable on this device."))
        }
        val appCtx = context.applicationContext
        val norm = normalizeLang(lang)
        val outDir = (cachedOutDir ?: File(appCtx.filesDir, "tinyasr").apply { mkdirs() }).also {
            cachedOutDir = it
        }
        return runCatching {
            val vadOut = copyAssetIfNeeded(appCtx, "$ASSET_DIR/$VAD_FILE", File(outDir, VAD_FILE))

            // Load TinyLID (~4 MiB) once if bundled
            if (lidHandle == 0L && hasAsset(appCtx, "$ASSET_DIR/$LID_FILE")) {
                val lidOut = copyAssetIfNeeded(appCtx, "$ASSET_DIR/$LID_FILE", File(outDir, LID_FILE))
                val lh = nativeLidLoad(lidOut.absolutePath, vadOut.absolutePath)
                if (lh != 0L) lidHandle = lh
            }

            if (norm == "uz") {
                if (uzHandle != 0L) return@runCatching
                if (!hasAsset(appCtx, "$ASSET_DIR/$ASR_UZ_FILE")) {
                    throw IllegalStateException("Uzbek speech model is not bundled in this build.")
                }
                val uzOut = copyAssetIfNeeded(appCtx, "$ASSET_DIR/$ASR_UZ_FILE", File(outDir, ASR_UZ_FILE))
                val h = nativeLoad(uzOut.absolutePath, vadOut.absolutePath)
                if (h == 0L) throw IllegalStateException(nativeGetLastError().ifBlank { "Could not load Uzbek model." })
                uzHandle = h
            } else {
                if (enRuHandle != 0L) return@runCatching
                val asrOut = copyAssetIfNeeded(appCtx, "$ASSET_DIR/$ASR_EN_RU_FILE", File(outDir, ASR_EN_RU_FILE))
                val h = nativeLoad(asrOut.absolutePath, vadOut.absolutePath)
                if (h == 0L) throw IllegalStateException(nativeGetLastError().ifBlank { "Could not initialize voice recognition." })
                enRuHandle = h
            }
        }
    }

    fun hasUzbekPack(context: Context): Boolean = hasAsset(context.applicationContext, "$ASSET_DIR/$ASR_UZ_FILE")
    fun isAutoDetectReady(): Boolean = lidHandle != 0L

    /**
     * Detects spoken language among comma-separated candidates (default: "en,ru,uz-Latn").
     * Returns Pair(normalizedCode, confidence) e.g. ("uz", 0.91f), or null if no speech detected.
     */
    fun detectLanguage(pcm: FloatArray, candidates: String = "en,ru,uz-Latn"): Pair<String, Float>? {
        if (lidHandle == 0L || pcm.isEmpty()) return null
        val raw = runCatching { nativeLidDetect(lidHandle, pcm, candidates) }.getOrNull().orEmpty()
        if (raw.isBlank() || !raw.contains('|')) return null
        val parts = raw.split('|', limit = 2)
        val norm = normalizeLang(parts[0])
        val prob = parts.getOrNull(1)?.toFloatOrNull() ?: 0f
        return norm to prob
    }

    private fun handleFor(norm: String): Long = if (norm == "uz") uzHandle else enRuHandle

    fun startSession(lang: String = "en"): Long {
        val norm = normalizeLang(lang)
        val h = handleFor(norm)
        if (h == 0L) return 0L
        return nativeSessionNew(h, apiLangCode(norm))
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

    fun fileNew(lang: String = "en"): Long {
        val norm = normalizeLang(lang)
        val h = handleFor(norm)
        return if (h == 0L) 0L else nativeFileNew(h, apiLangCode(norm))
    }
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
