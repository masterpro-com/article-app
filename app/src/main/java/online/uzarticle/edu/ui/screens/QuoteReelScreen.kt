package online.uzarticle.edu.ui.screens

import android.content.Context
import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.DisposableEffect
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.delay
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.AppearanceStore
import online.uzarticle.edu.ui.theme.BrandBlue
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ReelTheme(
    val id: String,
    val label: String,
    val isPlusOnly: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val textColor: Color,
    val noteColor: Color,
    val accent: Color,
    val topHex: Int,
    val bottomHex: Int,
    val textHex: Int,
    val noteHex: Int,
    val accentHex: Int
)

private val REEL_THEMES = listOf(
    ReelTheme(
        id = "editorial",
        label = "Paper",
        isPlusOnly = false,
        bgTop = Color(0xFFF8F5F0),
        bgBottom = Color(0xFFEDE6DA),
        textColor = Color(0xFF1C1917),
        noteColor = Color(0xFF57534E),
        accent = Color(0xFFB45309),
        topHex = AndroidColor.parseColor("#F8F5F0"),
        bottomHex = AndroidColor.parseColor("#EDE6DA"),
        textHex = AndroidColor.parseColor("#1C1917"),
        noteHex = AndroidColor.parseColor("#57534E"),
        accentHex = AndroidColor.parseColor("#B45309")
    ),
    ReelTheme(
        id = "obsidian",
        label = "Obsidian",
        isPlusOnly = true,
        bgTop = Color(0xFF090D16),
        bgBottom = Color(0xFF1E293B),
        textColor = Color(0xFFF8FAFC),
        noteColor = Color(0xFF94A3B8),
        accent = Color(0xFF38BDF8),
        topHex = AndroidColor.parseColor("#090D16"),
        bottomHex = AndroidColor.parseColor("#1E293B"),
        textHex = AndroidColor.parseColor("#F8FAFC"),
        noteHex = AndroidColor.parseColor("#94A3B8"),
        accentHex = AndroidColor.parseColor("#38BDF8")
    ),
    ReelTheme(
        id = "royal",
        label = "Royal",
        isPlusOnly = true,
        bgTop = Color(0xFF1E1B4B),
        bgBottom = Color(0xFF4C1D95),
        textColor = Color(0xFFFFFFFF),
        noteColor = Color(0xFFDDD6FE),
        accent = Color(0xFFF472B6),
        topHex = AndroidColor.parseColor("#1E1B4B"),
        bottomHex = AndroidColor.parseColor("#4C1D95"),
        textHex = AndroidColor.parseColor("#FFFFFF"),
        noteHex = AndroidColor.parseColor("#DDD6FE"),
        accentHex = AndroidColor.parseColor("#F472B6")
    ),
    ReelTheme(
        id = "sage",
        label = "Sage",
        isPlusOnly = true,
        bgTop = Color(0xFF064E3B),
        bgBottom = Color(0xFF115E59),
        textColor = Color(0xFFECFDF5),
        noteColor = Color(0xFF99F6E4),
        accent = Color(0xFF34D399),
        topHex = AndroidColor.parseColor("#064E3B"),
        bottomHex = AndroidColor.parseColor("#115E59"),
        textHex = AndroidColor.parseColor("#ECFDF5"),
        noteHex = AndroidColor.parseColor("#99F6E4"),
        accentHex = AndroidColor.parseColor("#34D399")
    )
)

private object QuoteReelLimitStore {
    private const val PREF = "article_edu_quote_reel"
    const val FREE_DAILY_LIMIT = 2

    private fun todayKey(): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return "exports_${fmt.format(Date())}"
    }

    fun getTodayCount(ctx: Context): Int =
        ctx.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getInt(todayKey(), 0)

    fun recordExport(ctx: Context) {
        val prefs = ctx.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val key = todayKey()
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuoteReelScreen(
    initialQuote: String = "Consistency beats intensity every single day. Small reading habits compound into mastery.",
    initialNote: String = "Muntazamlik har qanday shiddatdan ustun.",
    initialSource: String = "Article Edu · Daily Reading",
    onBack: () -> Unit,
    onOpenPlus: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPremium = remember { UserStore.isPremium(context) }
    val username = remember { UserStore.getUsername(context).ifBlank { "learner" } }
    val handleText = "@$username"

    var quoteText by remember { mutableStateOf(initialQuote) }
    var noteText by remember { mutableStateOf(initialNote) }
    var sourceText by remember { mutableStateOf(initialSource) }
    var selectedThemeId by remember {
        mutableStateOf(
            AppearanceStore.getQuoteTheme(context).takeIf { id ->
                REEL_THEMES.any { it.id == id }
            } ?: "editorial"
        )
    }
    var paceMs by remember { mutableIntStateOf(165) } // 260 Slow, 165 Normal, 95 Fast
    var playEpoch by remember { mutableIntStateOf(1) }
    var visibleWords by remember { mutableIntStateOf(0) }
    var exportedToday by remember { mutableIntStateOf(QuoteReelLimitStore.getTodayCount(context)) }
    val progressAnim = remember { Animatable(0f) }

    val theme = REEL_THEMES.firstOrNull { it.id == selectedThemeId } ?: REEL_THEMES.first()
    val words = remember(quoteText) {
        quoteText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(34)
    }
    val remainingFree = (QuoteReelLimitStore.FREE_DAILY_LIMIT - exportedToday).coerceAtLeast(0)
    val protectPreview = !isPremium && (theme.isPlusOnly || remainingFree <= 0)

    // Block screenshots & screen recording only when previewing a locked Plus theme or after hitting daily free limit
    DisposableEffect(protectPreview) {
        val window = (context as? Activity)?.window
        if (protectPreview) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    LaunchedEffect(playEpoch, words, paceMs) {
        visibleWords = 0
        progressAnim.snapTo(0f)
        if (words.isEmpty()) return@LaunchedEffect
        val total = words.size
        for (i in 1..total) {
            visibleWords = i
            progressAnim.animateTo(
                targetValue = i.toFloat() / total.toFloat(),
                animationSpec = tween(durationMillis = paceMs, easing = FastOutSlowInEasing)
            )
            delay(18)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Style,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Quote-Reel Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { playEpoch++ }) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Replay animation")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live 9:16 vertical preview card
            item(key = "preview") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
                            .clickable { playEpoch++ }
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        // Subtle kinetic progress bar at top
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(theme.textColor.copy(alpha = 0.14f))
                                .align(Alignment.TopCenter)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressAnim.value.coerceIn(0f, 1f))
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(theme.accent)
                            )
                        }

                        // Source tag
                        Text(
                            text = sourceText.ifBlank { "Article Edu" }.uppercase(Locale.US),
                            color = theme.accent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 18.dp)
                        )

                        // Center kinetic word-by-word typography
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "\u201C",
                                color = theme.accent.copy(alpha = 0.72f),
                                fontSize = 46.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 36.sp
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                words.forEachIndexed { idx, w ->
                                    val shown = idx < visibleWords
                                    val wordAlpha = if (shown) 1f else 0.08f
                                    val offsetY = if (shown) 0f else 10f
                                    Text(
                                        text = w,
                                        color = theme.textColor,
                                        fontSize = if (words.size <= 14) 19.sp else if (words.size <= 24) 16.sp else 14.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = if (words.size <= 14) 24.sp else 20.sp,
                                        modifier = Modifier
                                            .alpha(wordAlpha)
                                            .graphicsLayer { translationY = offsetY }
                                    )
                                }
                            }
                            if (noteText.isNotBlank()) {
                                val noteShown = visibleWords >= words.size
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .height(2.dp)
                                        .alpha(if (noteShown) 0.75f else 0f)
                                        .background(theme.accent, CircleShape)
                                )
                                Text(
                                    text = noteText,
                                    color = theme.noteColor,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.alpha(if (noteShown) 1f else 0f)
                                )
                            }
                        }

                        // Story Footer
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Article Edu",
                                color = theme.textColor.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = handleText,
                                color = theme.noteColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Style picker
            item(key = "styles") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Style", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = if (isPremium) "Plus · Unlimited" else "Free · $remainingFree/${QuoteReelLimitStore.FREE_DAILY_LIMIT} left today",
                            fontSize = 11.5.sp,
                            color = if (isPremium) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        REEL_THEMES.forEach { t ->
                            val selected = selectedThemeId == t.id
                            val locked = t.isPlusOnly && !isPremium
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) t.accent.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.clickable {
                                    selectedThemeId = t.id
                                    if (!locked) AppearanceStore.saveQuoteTheme(context, t.id)
                                    playEpoch++
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(t.bgTop, t.accent)))
                                    )
                                    Text(
                                        text = t.label,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) t.accent else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (locked) {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Motion pace picker
            item(key = "pace") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Speed", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    listOf(250 to "Slow", 165 to "Normal", 95 to "Fast").forEach { (ms, label) ->
                        val active = paceMs == ms
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) BrandBlue.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.clickable {
                                paceMs = ms
                                playEpoch++
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) BrandBlue else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.clickable { playEpoch++ }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text("Play", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Editable inputs
            item(key = "inputs") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quoteText,
                        onValueChange = { if (it.length <= 240) quoteText = it },
                        label = { Text("English Quote / Sentence") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { if (it.length <= 120) noteText = it },
                        label = { Text("Translation or Key Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sourceText,
                        onValueChange = { if (it.length <= 50) sourceText = it },
                        label = { Text("Source Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Export / Share button
            item(key = "export") {
                val themeLocked = theme.isPlusOnly && !isPremium
                val overFreeLimit = !isPremium && remainingFree <= 0
                Button(
                    onClick = {
                        if (quoteText.isBlank()) {
                            Toast.makeText(context, "Enter a quote first.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (themeLocked) {
                            Toast.makeText(context, "${theme.label} style is part of Article Edu Plus.", Toast.LENGTH_SHORT).show()
                            onOpenPlus()
                            return@Button
                        }
                        if (overFreeLimit) {
                            Toast.makeText(context, "Daily free limit reached (2/day). Plus unlocks unlimited exports.", Toast.LENGTH_SHORT).show()
                            onOpenPlus()
                            return@Button
                        }
                        val ok = shareQuoteReelPng(
                            context = context,
                            quote = quoteText.trim(),
                            note = noteText.trim(),
                            source = sourceText.trim().ifBlank { "Article Edu" },
                            handle = handleText,
                            theme = theme
                        )
                        if (ok) {
                            if (!isPremium) {
                                QuoteReelLimitStore.recordExport(context)
                                exportedToday = QuoteReelLimitStore.getTodayCount(context)
                            }
                        } else {
                            Toast.makeText(context, "Could not render Story card.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (themeLocked || overFreeLimit) Color(0xFF6366F1) else BrandBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = if (themeLocked || overFreeLimit) Icons.Rounded.Lock else Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            themeLocked -> "Unlock ${theme.label} with Plus"
                            overFreeLimit -> "Unlock Unlimited with Plus"
                            else -> "Share 9:16 Story Card"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Tip: Screen-record the live kinetic preview for Reels/TikTok or tap Share for a crisp 1080×1920 PNG.",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun shareQuoteReelPng(
    context: Context,
    quote: String,
    note: String,
    source: String,
    handle: String,
    theme: ReelTheme
): Boolean = runCatching {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)

    // Vertical gradient background
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, 0f, h.toFloat(), theme.topHex, theme.bottomHex, Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // Subtle accent bar at top
    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.accentHex }
    canvas.drawRoundRect(RectF(96f, 118f, w - 96f, 128f), 8f, 8f, accentPaint)

    // Source label
    val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.accentHex
        textSize = 36f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        letterSpacing = 0.08f
    }
    canvas.drawText(source.uppercase(Locale.US), 96f, 206f, srcPaint)

    // Opening quote mark
    val qMarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.accentHex
        alpha = 180
        textSize = 190f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    canvas.drawText("\u201C", 88f, 650f, qMarkPaint)

    // Wrapped main quote
    val contentWidth = w - 192
    val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.textHex
        textSize = if (quote.length < 95) 74f else if (quote.length < 165) 60f else 50f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    val qLayout = StaticLayout.Builder.obtain(quote, 0, quote.length, quotePaint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(12f, 1.18f)
        .build()

    canvas.save()
    val startY = 690f
    canvas.translate(96f, startY)
    qLayout.draw(canvas)
    canvas.restore()

    // Optional note below quote
    if (note.isNotBlank()) {
        val barY = startY + qLayout.height + 56f
        canvas.drawRoundRect(RectF(96f, barY, 224f, barY + 8f), 6f, 6f, accentPaint)

        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.noteHex
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val nLayout = StaticLayout.Builder.obtain(note, 0, note.length, notePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(8f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(96f, barY + 42f)
        nLayout.draw(canvas)
        canvas.restore()
    }

    // Bottom footer branding
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.textHex
        alpha = 205
        textSize = 40f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    canvas.drawText("Article Edu", 96f, h - 120f, footerPaint)

    val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.noteHex
        textSize = 38f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    canvas.drawText(handle, w - 96f, h - 120f, handlePaint)

    val outDir = File(context.cacheDir, "quote_reels").apply { mkdirs() }
    val outFile = File(outDir, "quote_reel_${System.currentTimeMillis()}.png")
    FileOutputStream(outFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 100, fos) }
    bmp.recycle()

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Story Card"))
    true
}.getOrDefault(false)
