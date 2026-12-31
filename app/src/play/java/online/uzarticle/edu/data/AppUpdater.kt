package online.uzarticle.edu.data

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Google Play flavor stub: in-app sideloading is disabled.
 * Updates are handled through Google Play Store.
 */
object AppUpdater {
    fun downloadAndInstall(
        context: Context,
        apkUrl: String,
        expectedSha256: String = "",
        onProgress: (Int) -> Unit,
        onError: (String) -> Unit,
        onReady: () -> Unit
    ) {
        runCatching {
            val pkg = context.packageName
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            onReady()
        }.onFailure {
            onError("Please update this app from Google Play Store.")
        }
    }
}
