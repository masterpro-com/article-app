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

/**
 * In-memory cached SharedPreferences store so UI recompositions and scrolling never block on disk I/O.
 */
object UserStore {
    private const val PREFS = "article_edu_user"
    private const val KEY_LIKED = "liked_ids"
    private const val KEY_BOOKMARKED = "bookmarked_ids"
    private const val KEY_PHONE = "phone_number"
    private const val KEY_NAME = "display_name"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_USERNAME = "user_username"
    private const val KEY_BIO_TEXT = "user_bio_text"
    private const val KEY_AVATAR = "user_avatar_url"
    private const val KEY_BAND = "user_target_band"
    private const val KEY_PREM_THEME = "user_premium_theme"
    private const val KEY_STATUS = "user_custom_status"
    private const val KEY_TOKEN = "bearer_token"
    private const val KEY_BIO = "biometric_enabled"
    private const val KEY_HIGHLIGHTS = "highlights_json"
    private const val KEY_OFFLINE_STT = "offline_stt_beta"
    private const val KEY_VERIFIED = "user_verified"
    private const val KEY_IS_PREMIUM = "user_is_premium"
    private const val KEY_ROLE = "user_role"

    @Volatile private var loaded = false
    private var likedCache: MutableSet<String> = mutableSetOf()
    private var bookmarkedCache: MutableSet<String> = mutableSetOf()
    private var phoneCache: String = ""
    private var nameCache: String = ""
    private var emailCache: String = ""
    private var usernameCache: String = ""
    private var bioTextCache: String = ""
    private var avatarCache: String = ""
    private var bandCache: String = "7.5"
    private var premThemeCache: String = "default"
    private var statusCache: String = ""
    private var tokenCache: String = ""
    private var bioCache: Boolean = false
    private var offlineSttCache: Boolean = false
    private var verifiedCache: Boolean = false
    private var isPremiumCache: Boolean = false
    private var roleCache: String = "user"
    private var highlightsCache: MutableList<HighlightItem> = mutableListOf()

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    private fun ensureLoaded(ctx: Context) {
        if (loaded) return
        val p = prefs(ctx)
        likedCache = (p.getStringSet(KEY_LIKED, emptySet()) ?: emptySet()).toMutableSet()
        bookmarkedCache = (p.getStringSet(KEY_BOOKMARKED, emptySet()) ?: emptySet()).toMutableSet()
        phoneCache = p.getString(KEY_PHONE, "") ?: ""
        nameCache = p.getString(KEY_NAME, "") ?: ""
        emailCache = p.getString(KEY_EMAIL, "") ?: ""
        usernameCache = p.getString(KEY_USERNAME, "") ?: ""
        bioTextCache = p.getString(KEY_BIO_TEXT, "") ?: ""
        avatarCache = p.getString(KEY_AVATAR, "") ?: ""
        bandCache = p.getString(KEY_BAND, "7.5") ?: "7.5"
        premThemeCache = p.getString(KEY_PREM_THEME, "default") ?: "default"
        statusCache = p.getString(KEY_STATUS, "") ?: ""
        tokenCache = p.getString(KEY_TOKEN, "") ?: ""
        bioCache = p.getBoolean(KEY_BIO, false)
        offlineSttCache = p.getBoolean(KEY_OFFLINE_STT, false)
        verifiedCache = p.getBoolean(KEY_VERIFIED, false)
        isPremiumCache = p.getBoolean(KEY_IS_PREMIUM, false)
        roleCache = p.getString(KEY_ROLE, "user") ?: "user"
        val raw = p.getString(KEY_HIGHLIGHTS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val parsed = mutableListOf<HighlightItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            parsed.add(
                HighlightItem(
                    id = o.optString("id"),
                    articleId = o.optString("article_id"),
                    text = o.optString("text"),
                    colorKey = o.optString("color", "yellow")
                )
            )
        }
        highlightsCache = parsed
        loaded = true
    }

    fun isLiked(ctx: Context, key: String): Boolean {
        ensureLoaded(ctx)
        return likedCache.contains(key)
    }

    fun toggleLike(ctx: Context, key: String): Boolean {
        ensureLoaded(ctx)
        val nowLiked = if (likedCache.contains(key)) { likedCache.remove(key); false } else { likedCache.add(key); true }
        prefs(ctx).edit().putStringSet(KEY_LIKED, HashSet(likedCache)).apply()
        return nowLiked
    }

    fun isBookmarked(ctx: Context, key: String): Boolean {
        ensureLoaded(ctx)
        return bookmarkedCache.contains(key)
    }

    fun toggleBookmark(ctx: Context, key: String): Boolean {
        ensureLoaded(ctx)
        val nowSaved = if (bookmarkedCache.contains(key)) { bookmarkedCache.remove(key); false } else { bookmarkedCache.add(key); true }
        prefs(ctx).edit().putStringSet(KEY_BOOKMARKED, HashSet(bookmarkedCache)).apply()
        return nowSaved
    }

    fun getPhone(ctx: Context): String { ensureLoaded(ctx); return phoneCache }
    fun setPhone(ctx: Context, phone: String) {
        ensureLoaded(ctx)
        phoneCache = phone.trim()
        prefs(ctx).edit().putString(KEY_PHONE, phoneCache).apply()
    }

    fun getDisplayName(ctx: Context): String { ensureLoaded(ctx); return nameCache }
    fun setDisplayName(ctx: Context, name: String) {
        ensureLoaded(ctx)
        nameCache = name.trim()
        prefs(ctx).edit().putString(KEY_NAME, nameCache).apply()
    }

    fun getEmail(ctx: Context): String { ensureLoaded(ctx); return emailCache }
    fun setEmail(ctx: Context, email: String) {
        ensureLoaded(ctx)
        emailCache = email.trim()
        prefs(ctx).edit().putString(KEY_EMAIL, emailCache).apply()
    }

    fun getUsername(ctx: Context): String { ensureLoaded(ctx); return usernameCache }
    fun setUsername(ctx: Context, username: String) {
        ensureLoaded(ctx)
        usernameCache = username.trim().lowercase().removePrefix("@")
        prefs(ctx).edit().putString(KEY_USERNAME, usernameCache).apply()
    }

    fun getBio(ctx: Context): String { ensureLoaded(ctx); return bioTextCache }
    fun setBio(ctx: Context, bio: String) {
        ensureLoaded(ctx)
        bioTextCache = bio.trim()
        prefs(ctx).edit().putString(KEY_BIO_TEXT, bioTextCache).apply()
    }

    fun getAvatarUrl(ctx: Context): String { ensureLoaded(ctx); return avatarCache }
    fun setAvatarUrl(ctx: Context, url: String) {
        ensureLoaded(ctx)
        avatarCache = url.trim()
        prefs(ctx).edit().putString(KEY_AVATAR, avatarCache).apply()
    }

    fun getTargetBand(ctx: Context): String { ensureLoaded(ctx); return bandCache }
    fun setTargetBand(ctx: Context, band: String) {
        ensureLoaded(ctx)
        bandCache = band.trim().ifBlank { "7.5" }
        prefs(ctx).edit().putString(KEY_BAND, bandCache).apply()
    }

    fun getPremiumTheme(ctx: Context): String { ensureLoaded(ctx); return premThemeCache }
    fun setPremiumTheme(ctx: Context, themeKey: String) {
        ensureLoaded(ctx)
        premThemeCache = themeKey.trim().ifBlank { "default" }
        prefs(ctx).edit().putString(KEY_PREM_THEME, premThemeCache).apply()
    }

    fun getCustomStatus(ctx: Context): String { ensureLoaded(ctx); return statusCache }
    fun setCustomStatus(ctx: Context, status: String) {
        ensureLoaded(ctx)
        statusCache = status.trim().take(32)
        prefs(ctx).edit().putString(KEY_STATUS, statusCache).apply()
    }

    fun isVerified(ctx: Context): Boolean { ensureLoaded(ctx); return verifiedCache }
    fun setVerified(ctx: Context, v: Boolean) {
        ensureLoaded(ctx)
        verifiedCache = v
        prefs(ctx).edit().putBoolean(KEY_VERIFIED, v).apply()
    }

    fun isPremium(ctx: Context): Boolean { ensureLoaded(ctx); return isPremiumCache }
    fun setPremium(ctx: Context, v: Boolean) {
        ensureLoaded(ctx)
        isPremiumCache = v
        prefs(ctx).edit().putBoolean(KEY_IS_PREMIUM, v).apply()
    }

    fun getRole(ctx: Context): String { ensureLoaded(ctx); return roleCache }
    fun setRole(ctx: Context, r: String) {
        ensureLoaded(ctx)
        roleCache = r.trim().ifBlank { "user" }
        prefs(ctx).edit().putString(KEY_ROLE, roleCache).apply()
    }

    fun getToken(ctx: Context): String { ensureLoaded(ctx); return tokenCache }
    fun setToken(ctx: Context, token: String) {
        ensureLoaded(ctx)
        tokenCache = token.trim()
        prefs(ctx).edit().putString(KEY_TOKEN, tokenCache).apply()
    }

    fun signOut(ctx: Context) {
        ensureLoaded(ctx)
        tokenCache = ""
        nameCache = ""
        emailCache = ""
        usernameCache = ""
        bioTextCache = ""
        avatarCache = ""
        bandCache = "7.5"
        verifiedCache = false
        isPremiumCache = false
        roleCache = "user"
        premThemeCache = "default"
        prefs(ctx).edit()
            .remove(KEY_TOKEN)
            .remove(KEY_NAME)
            .remove(KEY_EMAIL)
            .remove(KEY_USERNAME)
            .remove(KEY_BIO_TEXT)
            .remove(KEY_AVATAR)
            .remove(KEY_BAND)
            .remove(KEY_VERIFIED)
            .remove(KEY_IS_PREMIUM)
            .remove(KEY_ROLE)
            .remove(KEY_PREM_THEME)
            .apply()
    }

    fun isBiometricEnabled(ctx: Context): Boolean { ensureLoaded(ctx); return bioCache }
    fun setBiometricEnabled(ctx: Context, enabled: Boolean) {
        ensureLoaded(ctx)
        bioCache = enabled
        prefs(ctx).edit().putBoolean(KEY_BIO, enabled).apply()
    }

    fun isOfflineSpeechBeta(ctx: Context): Boolean { ensureLoaded(ctx); return offlineSttCache }
    fun setOfflineSpeechBeta(ctx: Context, enabled: Boolean) {
        ensureLoaded(ctx)
        offlineSttCache = enabled
        prefs(ctx).edit().putBoolean(KEY_OFFLINE_STT, enabled).apply()
    }

    fun getHighlights(ctx: Context, articleId: String): List<HighlightItem> {
        ensureLoaded(ctx)
        return highlightsCache.filter { it.articleId == articleId }
    }

    fun addHighlight(ctx: Context, articleId: String, text: String, colorKey: String) {
        ensureLoaded(ctx)
        val clean = text.trim()
        if (clean.isEmpty()) return
        val item = HighlightItem(
            id = "${System.currentTimeMillis()}",
            articleId = articleId,
            text = clean,
            colorKey = colorKey
        )
        highlightsCache.add(0, item)
        persistHighlights(ctx)
    }

    fun deleteHighlight(ctx: Context, id: String) {
        ensureLoaded(ctx)
        highlightsCache.removeAll { it.id == id }
        persistHighlights(ctx)
    }

    private fun persistHighlights(ctx: Context) {
        val arr = JSONArray()
        for (h in highlightsCache) {
            arr.put(
                JSONObject().apply {
                    put("id", h.id)
                    put("article_id", h.articleId)
                    put("text", h.text)
                    put("color", h.colorKey)
                }
            )
        }
        prefs(ctx).edit().putString(KEY_HIGHLIGHTS, arr.toString()).apply()
    }

    private const val KEY_READER_FONT_SP = "reader_font_sp"

    fun getReaderFontSize(ctx: Context): Int =
        prefs(ctx).getInt(KEY_READER_FONT_SP, 16).coerceIn(13, 24)

    fun setReaderFontSize(ctx: Context, sizeSp: Int) {
        prefs(ctx).edit().putInt(KEY_READER_FONT_SP, sizeSp.coerceIn(13, 24)).apply()
    }

    private const val KEY_ONBOARDING_SEEN = "onboarding_seen"

    fun hasSeenOnboarding(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_ONBOARDING_SEEN, false)

    fun setSeenOnboarding(ctx: Context) {
        prefs(ctx).edit().putBoolean(KEY_ONBOARDING_SEEN, true).apply()
    }

    private const val KEY_READ_TODAY_DATE = "read_today_date"
    private const val KEY_READ_TODAY_COUNT = "read_today_count"
    private const val KEY_STREAK_COUNT = "streak_count"
    private const val KEY_SAVED_VOCAB = "saved_vocab_list"

    fun todayIso(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())

    fun getReadTodayCount(ctx: Context): Int {
        val d = prefs(ctx).getString(KEY_READ_TODAY_DATE, "") ?: ""
        return if (d == todayIso()) prefs(ctx).getInt(KEY_READ_TODAY_COUNT, 0) else 0
    }

    fun getStreakCount(ctx: Context): Int = prefs(ctx).getInt(KEY_STREAK_COUNT, 0)

    fun markArticleReadToday(ctx: Context) {
        val p = prefs(ctx)
        val today = todayIso()
        val last = p.getString(KEY_READ_TODAY_DATE, "") ?: ""
        val count = if (last == today) p.getInt(KEY_READ_TODAY_COUNT, 0) + 1 else 1
        var streak = p.getInt(KEY_STREAK_COUNT, 0)
        if (last != today) {
            streak = if (last.isNotBlank()) streak + 1 else 1
        }
        p.edit()
            .putString(KEY_READ_TODAY_DATE, today)
            .putInt(KEY_READ_TODAY_COUNT, count)
            .putInt(KEY_STREAK_COUNT, streak)
            .apply()
    }

    fun saveVocabWord(ctx: Context, word: String, note: String = "") {
        val clean = word.trim()
        if (clean.isEmpty()) return
        val p = prefs(ctx)
        val arr = runCatching { JSONArray(p.getString(KEY_SAVED_VOCAB, "[]") ?: "[]") }.getOrDefault(JSONArray())
        val obj = JSONObject().apply {
            put("word", clean.take(120))
            put("note", note.trim().take(240))
            put("at", todayIso())
        }
        val next = JSONArray()
        next.put(obj)
        for (i in 0 until arr.length()) {
            val prev = arr.optJSONObject(i) ?: continue
            if (!prev.optString("word").equals(clean, ignoreCase = true)) next.put(prev)
            if (next.length() >= 100) break
        }
        p.edit().putString(KEY_SAVED_VOCAB, next.toString()).apply()
    }

    fun getSavedVocabCount(ctx: Context): Int =
        runCatching { JSONArray(prefs(ctx).getString(KEY_SAVED_VOCAB, "[]") ?: "[]").length() }.getOrDefault(0)

    private const val KEY_THEME_MODE = "theme_mode"

    fun getThemeMode(ctx: Context): String =
        prefs(ctx).getString(KEY_THEME_MODE, "SYSTEM") ?: "SYSTEM"

    fun setThemeMode(ctx: Context, modeName: String) {
        prefs(ctx).edit().putString(KEY_THEME_MODE, modeName).apply()
    }
}
