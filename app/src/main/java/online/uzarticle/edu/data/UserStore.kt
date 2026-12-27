package online.uzarticle.edu.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HighlightItem(
    val id: String,
    val articleId: String,
    val text: String,
    val colorKey: String
)

object UserStore {
    private const val PREFS = "article_edu_user"
    private const val KEY_LIKED = "liked_ids"
    private const val KEY_BOOKMARKED = "bookmarked_ids"
    private const val KEY_PHONE = "phone_number"
    private const val KEY_NAME = "display_name"
    private const val KEY_TOKEN = "bearer_token"
    private const val KEY_BIO = "biometric_enabled"
    private const val KEY_HIGHLIGHTS = "highlights_json"
    private const val KEY_OFFLINE_STT = "offline_stt_beta"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isLiked(ctx: Context, key: String): Boolean =
        prefs(ctx).getStringSet(KEY_LIKED, emptySet())?.contains(key) == true

    fun toggleLike(ctx: Context, key: String): Boolean {
        val set = (prefs(ctx).getStringSet(KEY_LIKED, emptySet()) ?: emptySet()).toMutableSet()
        val nowLiked = if (set.contains(key)) { set.remove(key); false } else { set.add(key); true }
        prefs(ctx).edit().putStringSet(KEY_LIKED, set).apply()
        return nowLiked
    }

    fun isBookmarked(ctx: Context, key: String): Boolean =
        prefs(ctx).getStringSet(KEY_BOOKMARKED, emptySet())?.contains(key) == true

    fun toggleBookmark(ctx: Context, key: String): Boolean {
        val set = (prefs(ctx).getStringSet(KEY_BOOKMARKED, emptySet()) ?: emptySet()).toMutableSet()
        val nowSaved = if (set.contains(key)) { set.remove(key); false } else { set.add(key); true }
        prefs(ctx).edit().putStringSet(KEY_BOOKMARKED, set).apply()
        return nowSaved
    }

    fun getPhone(ctx: Context): String = prefs(ctx).getString(KEY_PHONE, "") ?: ""
    fun setPhone(ctx: Context, phone: String) {
        prefs(ctx).edit().putString(KEY_PHONE, phone.trim()).apply()
    }

    fun getDisplayName(ctx: Context): String = prefs(ctx).getString(KEY_NAME, "") ?: ""
    fun setDisplayName(ctx: Context, name: String) {
        prefs(ctx).edit().putString(KEY_NAME, name.trim()).apply()
    }

    fun getToken(ctx: Context): String = prefs(ctx).getString(KEY_TOKEN, "") ?: ""
    fun setToken(ctx: Context, token: String) {
        prefs(ctx).edit().putString(KEY_TOKEN, token.trim()).apply()
    }

    fun isBiometricEnabled(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_BIO, false)
    fun setBiometricEnabled(ctx: Context, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_BIO, enabled).apply()
    }

    fun isOfflineSpeechBeta(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_OFFLINE_STT, false)
    fun setOfflineSpeechBeta(ctx: Context, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_OFFLINE_STT, enabled).apply()
    }

    fun getHighlights(ctx: Context, articleId: String): List<HighlightItem> {
        val raw = prefs(ctx).getString(KEY_HIGHLIGHTS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val out = mutableListOf<HighlightItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("article_id") == articleId) {
                out.add(
                    HighlightItem(
                        id = o.optString("id"),
                        articleId = o.optString("article_id"),
                        text = o.optString("text"),
                        colorKey = o.optString("color", "yellow")
                    )
                )
            }
        }
        return out
    }

    fun addHighlight(ctx: Context, articleId: String, text: String, colorKey: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val raw = prefs(ctx).getString(KEY_HIGHLIGHTS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val next = JSONArray()
        next.put(
            JSONObject().apply {
                put("id", "${System.currentTimeMillis()}")
                put("article_id", articleId)
                put("text", clean)
                put("color", colorKey)
            }
        )
        for (i in 0 until arr.length()) {
            next.put(arr.getJSONObject(i))
        }
        prefs(ctx).edit().putString(KEY_HIGHLIGHTS, next.toString()).apply()
    }

    fun deleteHighlight(ctx: Context, id: String) {
        val raw = prefs(ctx).getString(KEY_HIGHLIGHTS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") != id) next.put(o)
        }
        prefs(ctx).edit().putString(KEY_HIGHLIGHTS, next.toString()).apply()
    }
}
