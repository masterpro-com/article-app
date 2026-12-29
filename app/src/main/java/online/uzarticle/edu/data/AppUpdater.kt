package online.uzarticle.edu.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Self-contained sideload updater: downloads APK into cache/updates,
 * verifies optional SHA-256 hash, and launches Android's Update dialog.
 */
object AppUpdater {
    private val exec = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun downloadAndInstall(
        context: Context,
        apkUrl: String,
        expectedSha256: String = "",
        onProgress: (Int) -> Unit,
        onError: (String) -> Unit,
        onReady: () -> Unit
    ) {
        val appCtx = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !appCtx.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appCtx.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { appCtx.startActivity(permIntent) }
            onError("Allow 'Install unknown apps' for Article Edu, then tap Update again.")
            return
        }

        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val dir = File(appCtx.cacheDir, "updates").apply { mkdirs() }
                val outFile = File(dir, "article-edu-latest.apk")
                if (outFile.exists()) outFile.delete()

                conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                if (code !in 200..299) throw RuntimeException("Download failed (HTTP $code)")
                val total = conn.contentLength.toLong()
                var readTotal = 0L
                val digest = MessageDigest.getInstance("SHA-256")
                val buf = ByteArray(8192)
                conn.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        while (true) {
                            val n = input.read(buf)
                            if (n <= 0) break
                            digest.update(buf, 0, n)
                            output.write(buf, 0, n)
                            readTotal += n
                            if (total > 0L) {
                                val pct = ((readTotal * 100L) / total).toInt().coerceIn(0, 100)
                                main.post { onProgress(pct) }
                            }
                        }
                    }
                }

                val expected = expectedSha256.trim().lowercase()
                if (expected.isNotEmpty()) {
                    val actual = digest.digest().joinToString("") { "%02x".format(it) }
                    if (actual != expected) {
                        outFile.delete()
                        throw RuntimeException("APK integrity check failed (SHA-256 mismatch). Update blocked.")
                    }
                }

                main.post {
                    onReady()
                    launchInstaller(appCtx, outFile)
                }
            } catch (e: Exception) {
                main.post { onError(e.message ?: "Update download error") }
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun launchInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }
    }
}
