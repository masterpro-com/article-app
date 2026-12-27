package online.uzarticle.edu.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object OAuthHelper {
    const val REDIRECT_URI = "articleedu://auth"
    private const val GOOGLE_URL = "https://uzarticle.online/auth?provider=google&app_redirect=articleedu://auth"
    private const val TELEGRAM_URL = "https://uzarticle.online/api/auth/telegram/start?next=%2Fauth%3Fapp_redirect%3Darticleedu%3A%2F%2Fauth"

    fun openGoogleSignIn(context: Context) = openCustomTab(context, GOOGLE_URL)
    fun openTelegramSignIn(context: Context) = openCustomTab(context, TELEGRAM_URL)

    fun handleAuthIntent(context: Context, intent: Intent?): Boolean {
        val data = intent?.data ?: return false
        if (data.scheme != "articleedu" || data.host != "auth") return false
        val token = data.getQueryParameter("token")?.trim().orEmpty()
        val name = data.getQueryParameter("name")?.trim().orEmpty()
        if (token.isBlank()) return false
        UserStore.setToken(context, token)
        if (name.isNotBlank()) UserStore.setDisplayName(context, name)
        return true
    }

    private fun openCustomTab(context: Context, url: String) {
        val uri = Uri.parse(url)
        runCatching {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(context, uri)
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }
    }
}
