package online.uzarticle.edu.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class UserCustomEmoji(
    val id: String,
    val label: String,
    val packName: String,
    val mediaType: String, // "image" | "gif" | "video"
    val previewPath: String, // local 256x256 PNG thumbnail path
    val mediaPath: String,   // original gif/video or 256x256 png path
    val durationMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

object CustomEmojiPackStore {
    private const val PREF = "article_edu_emoji_packs"
    private const val KEY_LIST = "user_custom_emojis_json"
    private const val KEY_EXPIRES = "status_badge_expires_ms"
    private const val MAX_VIDEO_MS = 10_000L
    private const val MAX_FILE_BYTES = 4L * 1024L * 1024L // 4 MB safety cap per emoji

    private fun dir(ctx: Context): File {
        val d = File(ctx.applicationContext.filesDir, "custom_emojis")
        if (!d.exists()) d.mkdirs()
        return d
    }

    fun getAll(ctx: Context): List<UserCustomEmoji> = runCatching {
        val raw = ctx.applicationContext
            .getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_LIST, "[]") ?: "[]"
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            UserCustomEmoji(
                id = o.optString("id"),
                label = o.optString("label"),
                packName = o.optString("packName", "My Pack"),
                mediaType = o.optString("mediaType", "image"),
                previewPath = o.optString("previewPath"),
                mediaPath = o.optString("mediaPath"),
                durationMs = o.optLong("durationMs", 0L),
                createdAt = o.optLong("createdAt", 0L)
            )
        }.filter { it.id.isNotBlank() && File(it.previewPath).exists() }
    }.getOrDefault(emptyList())

    fun findById(ctx: Context, id: String): UserCustomEmoji? =
        getAll(ctx).firstOrNull { it.id == id }

    private fun saveList(ctx: Context, list: List<UserCustomEmoji>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("label", e.label)
                    .put("packName", e.packName)
                    .put("mediaType", e.mediaType)
                    .put("previewPath", e.previewPath)
                    .put("mediaPath", e.mediaPath)
                    .put("durationMs", e.durationMs)
                    .put("createdAt", e.createdAt)
            )
        }
        ctx.applicationContext
            .getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LIST, arr.toString())
            .apply()
    }

    fun setBadgeExpiry(ctx: Context, expiresAtMs: Long) {
        ctx.applicationContext
            .getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_EXPIRES, expiresAtMs)
            .apply()
    }

    fun getBadgeExpiry(ctx: Context): Long =
        ctx.applicationContext
            .getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getLong(KEY_EXPIRES, 0L)

    fun isBadgeExpired(ctx: Context): Boolean {
        val exp = getBadgeExpiry(ctx)
        return exp > 0L && System.currentTimeMillis() > exp
    }

    fun deleteEmoji(ctx: Context, id: String) {
        val current = getAll(ctx)
        val target = current.firstOrNull { it.id == id }
        if (target != null) {
            runCatching { File(target.previewPath).delete() }
            if (target.mediaPath != target.previewPath) {
                runCatching { File(target.mediaPath).delete() }
            }
        }
        saveList(ctx, current.filterNot { it.id == id })
    }

    private fun centerCropSquare(src: Bitmap, size: Int = 256): Bitmap {
        val dim = minOf(src.width, src.height)
        val x = (src.width - dim) / 2
        val y = (src.height - dim) / 2
        val cropped = Bitmap.createBitmap(src, x, y, dim, dim)
        return if (dim != size) Bitmap.createScaledBitmap(cropped, size, size, true) else cropped
    }

    /**
     * Imports a user-selected image, GIF, or video (strictly <= 10s, <= 4 MB),
     * generates a crisp 256x256 square PNG preview, and saves it into the user's pack.
     */
    fun createFromUri(
        ctx: Context,
        uri: Uri,
        labelRaw: String,
        packRaw: String
    ): Result<UserCustomEmoji> = runCatching {
        val resolver = ctx.applicationContext.contentResolver
        val mime = resolver.getType(uri)?.lowercase().orEmpty()
        val label = labelRaw.trim().ifBlank { "Emoji" }.take(24)
        val pack = packRaw.trim().ifBlank { "My Pack" }.take(24)
        val id = "user_${System.currentTimeMillis()}"

        val folder = dir(ctx)
        val previewFile = File(folder, "${id}_thumb.png")

        val isVideo = mime.startsWith("video/")
        val isGif = mime == "image/gif" || uri.toString().lowercase().endsWith(".gif")

        // Enforce file size cap when descriptor is available
        resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
            if (afd.length > MAX_FILE_BYTES) {
                throw IllegalArgumentException("File must be under 4 MB.")
            }
        }

        if (isVideo) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(ctx.applicationContext, uri)
                val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                if (durMs > MAX_VIDEO_MS) {
                    throw IllegalArgumentException("Video must be 10 seconds or shorter.")
                }
                val frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: throw IllegalArgumentException("Could not read video frame.")
                val square = centerCropSquare(frame, 256)
                FileOutputStream(previewFile).use { out ->
                    square.compress(Bitmap.CompressFormat.PNG, 92, out)
                }
                val outVideo = File(folder, "$id.mp4")
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outVideo).use { output -> input.copyTo(output) }
                } ?: throw IllegalArgumentException("Could not copy video.")
                if (outVideo.length() > MAX_FILE_BYTES) {
                    outVideo.delete()
                    previewFile.delete()
                    throw IllegalArgumentException("Video must be under 4 MB.")
                }
                val entry = UserCustomEmoji(
                    id = id,
                    label = label,
                    packName = pack,
                    mediaType = "video",
                    previewPath = previewFile.absolutePath,
                    mediaPath = outVideo.absolutePath,
                    durationMs = durMs
                )
                saveList(ctx, listOf(entry) + getAll(ctx))
                return@runCatching entry
            } finally {
                runCatching { retriever.release() }
            }
        }

        if (isGif) {
            val outGif = File(folder, "$id.gif")
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outGif).use { output -> input.copyTo(output) }
            } ?: throw IllegalArgumentException("Could not read GIF.")
            if (outGif.length() > MAX_FILE_BYTES) {
                outGif.delete()
                throw IllegalArgumentException("GIF must be under 4 MB.")
            }
            val bmp = BitmapFactory.decodeFile(outGif.absolutePath)
                ?: throw IllegalArgumentException("Could not decode GIF preview.")
            val square = centerCropSquare(bmp, 256)
            FileOutputStream(previewFile).use { out ->
                square.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            val entry = UserCustomEmoji(
                id = id,
                label = label,
                packName = pack,
                mediaType = "gif",
                previewPath = previewFile.absolutePath,
                mediaPath = outGif.absolutePath
            )
            saveList(ctx, listOf(entry) + getAll(ctx))
            return@runCatching entry
        }

        // Static image -> 256x256 square PNG
        val bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: throw IllegalArgumentException("Could not decode image.")
        val square = centerCropSquare(bmp, 256)
        FileOutputStream(previewFile).use { out ->
            square.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        val entry = UserCustomEmoji(
            id = id,
            label = label,
            packName = pack,
            mediaType = "image",
            previewPath = previewFile.absolutePath,
            mediaPath = previewFile.absolutePath
        )
        saveList(ctx, listOf(entry) + getAll(ctx))
        entry
    }
}
