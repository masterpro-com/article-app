package online.uzarticle.edu.data

import android.content.Context

object UserStore {
    private const val PREFS = "article_edu_user"
    private const val KEY_LIKED = "liked_ids"
    private const val KEY_BOOKMARKED = "bookmarked_ids"
    private const val KEY_PHONE = "phone_number"
    private const val KEY_NAME = "display_name"
    private const val KEY_TOKEN = "bearer_token"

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
}
