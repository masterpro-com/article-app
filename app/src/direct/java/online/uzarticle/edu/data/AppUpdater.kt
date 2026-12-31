package online.uzarticle.edu.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Self-contained sideload updater: follows redirects, downloads APK into cache/updates,
 * verifies completeness, SHA-256 hash, and PackageArchiveInfo before launching installer.
 */
object AppUpdater {
    private val exec = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private fun openWithRedirects(startUrl: String, maxHops: Int = 8): HttpURLConnection {
        var current = startUrl
        repeat(maxHops) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 45_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "ArticleEdu-Updater/1.0")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw RuntimeException("Empty redirect from server.")
                current = URL(URL(current), loc).toString()
            } else {
                return conn
            }
        }
        throw RuntimeException("Too many redirects while downloading update.")
    }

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
                val dir = File(appCtx.filesDir, "updates").apply { if (!exists()) mkdirs() }
                val tmpFile = File(dir, "article-edu-downloading.apk")
                val outFile = File(dir, "article-edu-latest.apk")
                if (tmpFile.exists()) tmpFile.delete()

                conn = openWithRedirects(apkUrl)
                val code = conn.responseCode
                if (code !in 200..299) throw RuntimeException("Download failed (HTTP $code)")
                val total = conn.contentLengthLong
                var readTotal = 0L
                val digest = MessageDigest.getInstance("SHA-256")
                val buf = ByteArray(16_384)
                conn.inputStream.use { input ->
                    tmpFile.parentFile?.let { if (!it.exists()) it.mkdirs() }
                tmpFile.outputStream().use { output ->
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

                if (readTotal < 100_000L || (total > 0L && readTotal != total)) {
                    tmpFile.delete()
                    throw RuntimeException("Download was incomplete. Please try again.")
                }

                // Verify ZIP/APK header ("PK")
                val magic = ByteArray(2)
                FileInputStream(tmpFile).use { it.read(magic) }
                if (magic[0] != 0x50.toByte() || magic[1] != 0x4B.toByte()) {
                    tmpFile.delete()
                    throw RuntimeException("Downloaded file is not a valid APK package.")
                }

                val expected = expectedSha256.trim().lowercase()
                if (expected.isNotEmpty()) {
                    val actual = digest.digest().joinToString("") { "%02x".format(it) }
                    if (actual != expected) {
                        tmpFile.delete()
                        throw RuntimeException("Update verification failed. Please retry.")
                    }
                }

                // Validate APK manifest before opening Android installer
                val archiveInfo = appCtx.packageManager.getPackageArchiveInfo(tmpFile.absolutePath, 0)
                if (archiveInfo == null || archiveInfo.packageName != appCtx.packageName) {
                    tmpFile.delete()
                    throw RuntimeException("Package could not be parsed. Please retry.")
                }

                if (outFile.exists()) outFile.delete()
                tmpFile.renameTo(outFile)

                main.post {
                    onReady()
                    launchInstaller(appCtx, outFile)
                }
            } catch (e: Exception) {
                main.post { onError(ArticleApi.friendlyError(e, "Could not download update. Please check your internet.")) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun launchInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri("update", uri)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }
    }
}
