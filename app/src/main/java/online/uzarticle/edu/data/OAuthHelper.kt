package online.uzarticle.edu.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object OAuthHelper {
    const val REDIRECT_URI = "articleedu://auth"

    fun openExternalUrl(context: Context, url: String) = openCustomTab(context, url)

    fun handleAuthIntent(context: Context, intent: Intent?): Boolean {
        val data = intent?.data ?: return false
        if (data.scheme != "articleedu" || data.host != "auth") return false
        val token = data.getQueryParameter("token")?.trim().orEmpty()
        val name = data.getQueryParameter("name")?.trim().orEmpty()
        val email = data.getQueryParameter("email")?.trim().orEmpty()
        if (token.isBlank()) return false
        UserStore.setToken(context, token)
        if (name.isNotBlank()) UserStore.setDisplayName(context, name)
        if (email.isNotBlank()) UserStore.setEmail(context, email)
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
