package online.uzarticle.edu.data

import android.content.Context
import android.net.TrafficStats
import android.os.Handler
import android.os.Looper
import android.os.Process
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

object ArticleApi {
    const val BASE_URL = "https://api.uzarticle.online"
    private const val PREFS = "article_edu_cache"
    private val exec = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())

    fun fetchJson(
        context: Context,
        path: String,
        onResult: (json: String, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cached = prefs.getString(path, null)
        if (cached != null) {
            main.post { onResult(cached, true) }
        }

        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(BASE_URL + path)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code !in 200..299) throw RuntimeException("HTTP $code")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                if (!body.startsWith("{") && !body.startsWith("[")) {
                    throw RuntimeException("Invalid JSON response")
                }
                prefs.edit().putString(path, body).apply()
                main.post { onResult(body, false) }
            } catch (e: Exception) {
                if (cached == null) {
                    main.post { onError(e.message ?: "Network error") }
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun parseArticles(rawJson: String): List<ArticleItem> {
        val arr = extractArray(rawJson, "articles")
        val out = mutableListOf<ArticleItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val content = firstNonEmpty(
                o.optString("content"),
                o.optString("body"),
                o.optString("summary"),
                o.optString("excerpt")
            )
            val excerpt = stripHtml(
                firstNonEmpty(
                    o.optString("excerpt"),
                    o.optString("summary"),
                    content
                )
            )
            out.add(
                ArticleItem(
                    id = o.optString("id", "$i"),
                    slug = firstNonEmpty(o.optString("slug"), o.optString("id")),
                    title = o.optString("title", "Untitled Article"),
                    excerpt = excerpt,
                    body = stripHtml(content),
                    level = firstNonEmpty(o.optString("level"), "IELTS"),
                    createdAt = o.optString("created_at", "")
                )
            )
        }
        return out
    }

    fun parseMedia(rawJson: String): List<MediaItem> {
        val arr = extractArray(rawJson, "media")
        val out = mutableListOf<MediaItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                MediaItem(
                    id = o.optString("id", "$i"),
                    title = o.optString("title", "Media Lesson"),
                    description = stripHtml(o.optString("description", "")),
                    mediaUrl = o.optString("media_url", ""),
                    mediaType = firstNonEmpty(o.optString("media_type"), "audio"),
                    level = firstNonEmpty(o.optString("level"), "ALL"),
                    authorName = firstNonEmpty(o.optString("author_name"), "Article"),
                    viewsCount = o.optInt("views_count", 0)
                )
            )
        }
        return out
    }

    fun parseUpdate(rawJson: String): AppUpdateInfo? {
        return try {
            val obj = JSONObject(rawJson).optJSONObject("update") ?: return null
            AppUpdateInfo(
                latestCode = obj.optInt("latest_version_code", 1),
                latestName = obj.optString("latest_version_name", "0.1.0"),
                notes = obj.optString("notes", "A new version is available."),
                apkUrl = obj.optString("apk_url", "https://uzarticle.online")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun getUidTrafficBytes(): Long {
        val uid = Process.myUid()
        val rx = TrafficStats.getUidRxBytes(uid)
        val tx = TrafficStats.getUidTxBytes(uid)
        return (if (rx > 0) rx else 0L) + (if (tx > 0) tx else 0L)
    }

    fun getCacheSizeBytes(context: Context): Long {
        val prefsSize = File(context.applicationInfo.dataDir, "shared_prefs/$PREFS.xml").let {
            if (it.exists()) it.length() else 0L
        }
        return prefsSize + folderSize(context.cacheDir)
    }

    fun clearCache(context: Context): Long {
        val before = getCacheSizeBytes(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        deleteChildren(context.cacheDir)
        val after = getCacheSizeBytes(context)
        return (before - after).coerceAtLeast(0L)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.2f MB", mb)
        return String.format(Locale.US, "%.2f GB", mb / 1024.0)
    }

    fun stripHtml(html: String): String {
        return html
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)</p>"), "\n\n")
            .replace(Regex("(?i)</h[1-6]>"), "\n\n")
            .replace(Regex("(?i)<li>"), "• ")
            .replace(Regex("(?i)</li>"), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .trim()
    }

    private fun extractArray(rawJson: String, key: String): JSONArray {
        return try {
            val t = rawJson.trim()
            if (t.startsWith("[")) return JSONArray(t)
            val obj = JSONObject(t)
            obj.optJSONArray(key)
                ?: obj.optJSONArray("data")
                ?: obj.optJSONArray("items")
                ?: JSONArray()
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun firstNonEmpty(vararg vals: String): String {
        return vals.firstOrNull { it.isNotBlank() }?.trim() ?: ""
    }

    private fun folderSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach {
            if (it.isDirectory) deleteChildren(it)
            it.delete()
        }
    }
}
