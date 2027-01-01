package online.uzarticle.edu.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.IosGlassReveal
import online.uzarticle.edu.ui.theme.floatingGlassPill
import online.uzarticle.edu.ui.theme.iosGlassShimmer
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

private val HL_COLORS = listOf(
    "yellow" to Color(0xFFFACC15),
    "green" to Color(0xFF34D399),
    "blue" to Color(0xFF38BDF8),
    "pink" to Color(0xFFF472B6)
)

private fun hlAccentInt(key: String): Int = when (key) {
    "yellow" -> 0xFFFACC15.toInt()
    "green" -> 0xFF34D399.toInt()
    "blue" -> 0xFF38BDF8.toInt()
    "pink" -> 0xFFF472B6.toInt()
    else -> 0xFF3B82F6.toInt()
}

fun sharePlainQuote(context: Context, text: String, articleTitle: String) {
    val body = if (articleTitle.isNotBlank()) "“${text.trim()}”\n\n— $articleTitle (Article Edu)" else text.trim()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "Share quote"))
}

fun shareQuoteCardImage(
    context: Context,
    text: String,
    articleTitle: String,
    colorKey: String,
    isDark: Boolean
) {
    runCatching {
        val width = 1080
        val pad = 76
        val accent = hlAccentInt(colorKey)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) 0xFFF1F5F9.toInt() else 0xFF0F172A.toInt()
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val maxTextW = width - pad * 2 - 44
        val cleanText = "“${text.trim().take(650)}”"
        val layout = StaticLayout.Builder
            .obtain(cleanText, 0, cleanText.length, quotePaint, maxTextW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(10f, 1.18f)
            .build()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) 0xFF94A3B8.toInt() else 0xFF475569.toInt()
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val height = (layout.height + 340).coerceAtLeast(560)
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Outer soft gradient backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                if (isDark) intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt())
                else intArrayOf(0xFFEFF6FF.toInt(), 0xFFF8FAFC.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Glass card body
        val cardRect = RectF(44f, 44f, (width - 44).toFloat(), (height - 44).toFloat())
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) 0xD91A2234.toInt() else 0xF2FFFFFF.toInt()
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        // Specular border rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = if (isDark) 0x38FFFFFF.toInt() else 0x80CBD5E1.toInt()
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, rimPaint)

        // Highlight accent bar
        val stripeRect = RectF(pad.toFloat(), 110f, (pad + 12).toFloat(), (110 + layout.height).toFloat())
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(stripeRect, 6f, 6f, stripePaint)

        // Quote text
        canvas.save()
        canvas.translate((pad + 36).toFloat(), 110f)
        layout.draw(canvas)
        canvas.restore()

        // Article title & branding footer
        val footerY = (height - 115).toFloat()
        val displayTitle = articleTitle.trim().take(54)
        if (displayTitle.isNotBlank()) {
            canvas.drawText(displayTitle, (pad + 36).toFloat(), footerY - 38f, titlePaint)
        }
        canvas.drawText("ARTICLE EDU", (pad + 36).toFloat(), footerY, footerPaint)

        // Save PNG & share via FileProvider
        val dir = File(context.applicationContext.filesDir, "shares").apply { mkdirs() }
        val file = File(dir, "quote_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share highlight card"))
    }.onFailure {
        Toast.makeText(context, "Could not create quote card.", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Replaces Android's default text-selection floating menu with a frosted-glass popup:
 * Top row: highlight colors + clear.
 * Bottom row: Copy, Select All, Translate, Share (PNG quote card if colored, text otherwise).
 */
@Composable
fun GlassTextToolbarContainer(
    articleTitle: String,
    onHighlight: (text: String, colorKey: String) -> Unit,
    onTranslate: (text: String) -> Unit,
    onOpenQuoteReel: ((quote: String, articleTitle: String) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isDark = LocalIsDarkTheme.current

    var menuVisible by remember { mutableStateOf(false) }
    var anchorRect by remember { mutableStateOf(Rect.Zero) }
    var capturedText by remember { mutableStateOf("") }
    var chosenColor by remember { mutableStateOf<String?>(null) }
    var pendingCopy by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingSelectAll by remember { mutableStateOf<(() -> Unit)?>(null) }
    var containerW by remember { mutableStateOf(0) }
    var containerH by remember { mutableStateOf(0) }

    fun captureSelectedTextSilently(copyFn: (() -> Unit)?): String {
        if (copyFn == null) return ""
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val prev = cm.primaryClip
        var result = ""
        runCatching {
            copyFn.invoke()
            val nowClip = cm.primaryClip
            if (nowClip != null && nowClip.itemCount > 0) {
                result = nowClip.getItemAt(0).coerceToText(context).toString().trim()
            }
            if (prev != null) {
                cm.setPrimaryClip(prev)
            }
        }
        return result
    }

    val customToolbar = remember {
        object : TextToolbar {
            override var status: TextToolbarStatus = TextToolbarStatus.Hidden
                private set

            override fun showMenu(
                rect: Rect,
                onCopyRequested: (() -> Unit)?,
                onPasteRequested: (() -> Unit)?,
                onCutRequested: (() -> Unit)?,
                onSelectAllRequested: (() -> Unit)?
            ) {
                anchorRect = rect
                pendingCopy = onCopyRequested
                pendingSelectAll = onSelectAllRequested
                capturedText = captureSelectedTextSilently(onCopyRequested)
                chosenColor = null
                menuVisible = true
                status = TextToolbarStatus.Shown
            }

            override fun hide() {
                menuVisible = false
                status = TextToolbarStatus.Hidden
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerW = coords.size.width
                containerH = coords.size.height
            }
    ) {
        CompositionLocalProvider(LocalTextToolbar provides customToolbar) {
            content()
        }

        if (menuVisible) {
            val popupWpx = with(density) { 328.dp.roundToPx() }
            val popupHpx = with(density) { 96.dp.roundToPx() }
            val gapPx = with(density) { 12.dp.roundToPx() }
            val sidePadPx = with(density) { 12.dp.roundToPx() }

            val rawX = (anchorRect.center.x - popupWpx / 2f).roundToInt()
            val maxX = (containerW - popupWpx - sidePadPx).coerceAtLeast(sidePadPx)
            val clampedX = rawX.coerceIn(sidePadPx, maxX)

            val aboveY = anchorRect.top.roundToInt() - popupHpx - gapPx
            val belowY = anchorRect.bottom.roundToInt() + gapPx
            val maxY = (containerH - popupHpx - sidePadPx).coerceAtLeast(sidePadPx)
            val clampedY = (if (aboveY >= sidePadPx) aboveY else belowY).coerceIn(sidePadPx, maxY)

            Box(
                modifier = Modifier
                    .offset { IntOffset(clampedX, clampedY) }
            ) {
                IosGlassReveal(visible = menuVisible) {
                    Column(
                        modifier = Modifier
                            .width(328.dp)
                            .floatingGlassPill(
                                shape = RoundedCornerShape(22.dp),
                                dark = isDark,
                                elevation = 14.dp
                            )
                            .iosGlassShimmer(active = true)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top row: highlight color dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HL_COLORS.forEach { (key, col) ->
                                val active = chosenColor == key
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 28.dp else 24.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(
                                            width = if (active) 2.5.dp else 1.dp,
                                            color = if (active) Color.White else Color.Black.copy(alpha = 0.18f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            chosenColor = key
                                            val txt = capturedText.ifBlank { captureSelectedTextSilently(pendingCopy) }
                                            if (txt.isNotBlank()) {
                                                onHighlight(txt, key)
                                                Toast.makeText(context, "Highlighted", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                )
                            }
                            // Clear chosen color
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                    .clickable {
                                        chosenColor = null
                                        menuVisible = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(1.dp))

                        // Bottom row: Copy, Select All, Translate, Share
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassMenuAction("Copy", Icons.Rounded.ContentCopy) {
                                val txt = capturedText.ifBlank { captureSelectedTextSilently(pendingCopy) }
                                if (txt.isNotBlank()) {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Article Edu", txt))
                                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                } else {
                                    pendingCopy?.invoke()
                                }
                                menuVisible = false
                            }
                            GlassMenuAction("All", Icons.Rounded.SelectAll) {
                                pendingSelectAll?.invoke()
                            }
                            GlassMenuAction("Translate", Icons.Rounded.Translate) {
                                val txt = capturedText.ifBlank { captureSelectedTextSilently(pendingCopy) }
                                if (txt.isNotBlank()) onTranslate(txt)
                                menuVisible = false
                            }
                            if (onOpenQuoteReel != null) {
                                GlassMenuAction(
                                    label = "Reel",
                                    icon = Icons.Rounded.AutoAwesome,
                                    tint = Color(0xFF7C3AED)
                                ) {
                                    val txt = capturedText.ifBlank { captureSelectedTextSilently(pendingCopy) }
                                    if (txt.isNotBlank()) {
                                        onOpenQuoteReel(txt.trim(), articleTitle)
                                    }
                                    menuVisible = false
                                }
                            }
                            GlassMenuAction(
                                label = if (chosenColor != null) "Card" else "Share",
                                icon = Icons.Rounded.Share,
                                tint = BrandBlue
                            ) {
                                val txt = capturedText.ifBlank { captureSelectedTextSilently(pendingCopy) }
                                if (txt.isNotBlank()) {
                                    val color = chosenColor
                                    if (color != null) {
                                        shareQuoteCardImage(context, txt, articleTitle, color, isDark)
                                    } else {
                                        sharePlainQuote(context, txt, articleTitle)
                                    }
                                }
                                menuVisible = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassMenuAction(
    label: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1)
    }
}
