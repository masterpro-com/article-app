package online.uzarticle.edu.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object OAuthHelper {
    const val REDIRECT_URI = "articleedu://auth"
    const val GOOGLE_CLIENT_ID = "373894890673-saej1h08bcrc5vtdg5aqr0bup9na0apd.apps.googleusercontent.com"

    private const val GOOGLE_URL = "https://uzarticle.online/auth?provider=google&app_redirect=articleedu://auth"
    private const val TELEGRAM_URL = "https://uzarticle.online/api/auth/telegram/start?next=%2Fauth%3Fapp_redirect%3Darticleedu%3A%2F%2Fauth"

    /**
     * Native Android one-tap Google Sign-In via Credential Manager.
     * Falls back to Chrome Custom Tab if Play Services / Credential Manager is unavailable.
     */
    fun signInWithGoogleNative(
        context: Context,
        scope: CoroutineScope,
        onSuccess: (displayName: String) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch(Dispatchers.Main) {
            try {
                val cm = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(GOOGLE_CLIENT_ID)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = cm.getCredential(context = context, request = request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    val displayName = googleCred.displayName?.takeIf { it.isNotBlank() } ?: googleCred.id
                    UserStore.setDisplayName(context, displayName)
                    UserStore.setToken(context, googleCred.idToken)
                    onSuccess(displayName)
                } else {
                    onError("Unexpected credential type")
                }
            } catch (_: GetCredentialCancellationException) {
                // User dismissed the sheet — no error toast needed
            } catch (_: Exception) {
                // Graceful fallback to Chrome Custom Tab OAuth
                openGoogleSignIn(context)
            }
        }
    }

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
