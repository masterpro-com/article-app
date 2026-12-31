package online.uzarticle.edu.data

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

data class DownloadedMedia(
    val id: String,
    val title: String,
    val type: String,
    val fileName: String,
    val bytes: Long,
    val timeMs: Long
)

object DownloadStore {
    private const val PREFS = "article_edu_downloads"
    private const val KEY_ITEMS = "items_json"
    private val exec = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun getDir(ctx: Context): File {
        val dir = File(ctx.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun download(
        ctx: Context,
        id: String,
        title: String,
        urlStr: String,
        type: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val appCtx = ctx.applicationContext
        val safeId = id.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "${System.currentTimeMillis()}" }
        val ext = guessExt(urlStr, type)
        val fileName = "media_${safeId}$ext"
        main.post { Toast.makeText(appCtx, "Downloading: $title", Toast.LENGTH_SHORT).show() }

        exec.execute {
            var conn: HttpURLConnection? = null
            val outFile = File(getDir(appCtx), fileName)
            try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                }
                if (conn.responseCode !in 200..299) throw RuntimeException("HTTP ${conn.responseCode}")
                var written = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { out ->
                        val buf = ByteArray(8192)
                        while (true) {
                            val n = input.read(buf)
                            if (n == -1) break
                            out.write(buf, 0, n)
                            written += n
                        }
                    }
                }
                saveMeta(appCtx, safeId, title, type, fileName, written)
                main.post {
                    Toast.makeText(appCtx, "Saved offline (${ArticleApi.formatBytes(written)})", Toast.LENGTH_SHORT).show()
                    onComplete(true)
                }
            } catch (e: Exception) {
                if (outFile.exists()) outFile.delete()
                main.post {
                    Toast.makeText(appCtx, ArticleApi.friendlyError(e, "Download failed. Please try again."), Toast.LENGTH_SHORT).show()
                    onComplete(false)
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun list(ctx: Context): List<DownloadedMedia> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ITEMS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val out = mutableListOf<DownloadedMedia>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                DownloadedMedia(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    type = o.optString("type"),
                    fileName = o.optString("file"),
                    bytes = o.optLong("bytes"),
                    timeMs = o.optLong("time")
                )
            )
        }
        return out
    }

    fun findLocalFile(ctx: Context, id: String): File? {
        val safeId = id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val item = list(ctx).firstOrNull { it.id == safeId || it.id == id } ?: return null
        val f = File(getDir(ctx), item.fileName)
        return if (f.exists() && f.length() > 0) f else null
    }

    fun delete(ctx: Context, id: String) {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ITEMS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") == id) {
                File(getDir(ctx), o.optString("file")).delete()
            } else {
                next.put(o)
            }
        }
        prefs.edit().putString(KEY_ITEMS, next.toString()).apply()
    }

    fun getTotalBytes(ctx: Context): Long =
        getDir(ctx).listFiles()?.sumOf { it.length() } ?: 0L

    fun formatDate(ms: Long): String =
        SimpleDateFormat("dd MMM, HH:mm", Locale.US).format(Date(ms))

    private fun saveMeta(ctx: Context, id: String, title: String, type: String, file: String, bytes: Long) {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = runCatching { JSONArray(prefs.getString(KEY_ITEMS, "[]")) }.getOrDefault(JSONArray())
        val next = JSONArray()
        next.put(
            JSONObject().apply {
                put("id", id)
                put("title", title)
                put("type", type)
                put("file", file)
                put("bytes", bytes)
                put("time", System.currentTimeMillis())
            }
        )
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("id") != id) next.put(o)
        }
        prefs.edit().putString(KEY_ITEMS, next.toString()).apply()
    }

    private fun guessExt(urlStr: String, type: String): String {
        val path = runCatching { Uri.parse(urlStr).path }.getOrNull()
        if (path != null && path.contains('.')) {
            val ext = path.substring(path.lastIndexOf('.')).lowercase(Locale.US)
            if (ext.length <= 6 && ext.matches(Regex("\\.[a-z0-9]+"))) return ext
        }
        return when {
            type.lowercase(Locale.US).contains("video") -> ".mp4"
            type.lowercase(Locale.US).contains("pdf") -> ".pdf"
            else -> ".mp3"
        }
    }
}
