package online.uzarticle.edu.ui.screens

import androidx.compose.material.icons.rounded.PictureAsPdf

import androidx.compose.material.icons.rounded.Edit

import androidx.compose.material.icons.rounded.Casino

import androidx.compose.material.icons.rounded.EmojiEvents

import androidx.compose.material.icons.rounded.AccountBalanceWallet

import coil.compose.AsyncImage

import androidx.compose.material.icons.rounded.WorkspacePremium

import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified

import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.border
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import online.uzarticle.edu.ui.components.GlassTextToolbarContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import online.uzarticle.edu.BuildConfig
import online.uzarticle.edu.R
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.Slider
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.VideoView
import android.widget.MediaController
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AssistChip
import online.uzarticle.edu.data.StudyReminder
import online.uzarticle.edu.ui.theme.iosGlassSurface
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.LocalFireDepartment
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.DownloadStore
import online.uzarticle.edu.data.GlobalAudioPlayer
import online.uzarticle.edu.data.SubtitleLine
import online.uzarticle.edu.data.MediaSubtitleGenerator
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.ActionAnimIcon
import online.uzarticle.edu.ui.components.RawGifIcon
import online.uzarticle.edu.ui.components.AnimatedStatusBadge
import online.uzarticle.edu.ui.components.AppearanceStore
import online.uzarticle.edu.ui.components.ProfilePatternBackground
import online.uzarticle.edu.ui.components.FirstRunMotionHint
import online.uzarticle.edu.ui.components.StatusPickerPopup
import online.uzarticle.edu.data.CustomEmojiPackStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.ThemeMode

@Composable
private fun StaggeredItem(index: Int, content: @Composable () -> Unit) {
    content()
}

@Composable
fun HomeScreen(
    articles: List<ArticleItem>,
    media: List<MediaItem>,
    trafficText: String,
    isLoading: Boolean,
    error: String?,
    onOpenArticle: (ArticleItem) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenSpeaking: () -> Unit,
    onOpenDataStorage: () -> Unit,
    onOpenSaved: () -> Unit = {},
    onOpenGrammar: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenCards: () -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    onOpenLearnHub: () -> Unit = {},
    announcementTitle: String = "",
    announcementBody: String = "",
    announcementEnabled: Boolean = false
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StaggeredItem(0) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.article_logo),
                            contentDescription = "Article Edu",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Article Edu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Learn English every day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (announcementEnabled && (announcementTitle.isNotBlank() || announcementBody.isNotBlank())) {
            item(key = "remote_announcement") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (announcementTitle.isNotBlank()) {
                            Text(announcementTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        if (announcementBody.isNotBlank()) {
                            Text(announcementBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        item(key = "home_learn_hub") {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenLearnHub() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Learn Hub", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Grammar, Listening, PDF, Vocabulary & Rewards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            StaggeredItem(1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(Icons.Rounded.Article, "ARTICLES", "${articles.size}", BrandEmerald, Modifier.weight(1f))
                    KpiCard(Icons.Rounded.PlayCircle, "MEDIA", "${media.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    KpiCard(Icons.Rounded.DataUsage, "DATA", trafficText, Color(0xFFF59E0B), Modifier.weight(1f))
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenSpeaking, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Speaking", maxLines = 1, fontSize = 12.sp)
                }
                OutlinedButton(onClick = onOpenSaved, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Saved")
                }
                OutlinedButton(onClick = onOpenDataStorage, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Storage", maxLines = 1, fontSize = 12.sp)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenGrammar, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandEmerald)
                    Spacer(Modifier.width(4.dp))
                    Text("Grammar", maxLines = 1, fontSize = 12.sp)
                }
                OutlinedButton(onClick = onOpenListening, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrandBlue)
                    Spacer(Modifier.width(4.dp))
                    Text("Listening", maxLines = 1, fontSize = 12.sp)
                }
                OutlinedButton(onClick = onOpenCards, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) {
                    Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF8B5CF6))
                    Spacer(Modifier.width(4.dp))
                    Text("Cards", maxLines = 1, fontSize = 12.sp)
                }
            }
        }

        if (isLoading && articles.isEmpty() && media.isEmpty()) {
            item { Text("Loading content...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (error != null && articles.isEmpty() && media.isEmpty()) {
            item { Text("Offline: $error", color = MaterialTheme.colorScheme.error) }
        }

        if (articles.isNotEmpty()) {
            item { SectionTitle("Latest Articles", Icons.Rounded.Article) }
            itemsIndexed(articles.take(3), key = { _, it -> "h_art_${it.id}" }) { idx, item ->
                StaggeredItem(idx + 2) { ArticleCard(item) { onOpenArticle(item) } }
            }
        }

        if (media.isNotEmpty()) {
            item { SectionTitle("Featured Media", Icons.Rounded.PlayCircle) }
            itemsIndexed(media.take(2), key = { _, it -> "h_med_${it.id}" }) { idx, item ->
                StaggeredItem(idx + 5) { YouTubeMediaCard(item, onOpenProfile = onOpenProfile) { onOpenMedia(item) } }
            }
        }
    }
}

@Composable
fun ArticlesScreen(
    articles: List<ArticleItem>,
    isLoading: Boolean,
    error: String?,
    onOpenArticle: (ArticleItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isLoading && articles.isEmpty()) {
            item { Text("Loading articles...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (error != null && articles.isEmpty()) {
            item { Text("Unable to load articles ($error)", color = MaterialTheme.colorScheme.error) }
        } else if (articles.isEmpty()) {
            item { Text("No articles synced yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        itemsIndexed(articles, key = { _, it -> it.id }) { idx, item ->
            StaggeredItem(idx) { ArticleCard(item) { onOpenArticle(item) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: ArticleItem,
    onOpenQuoteReel: ((quote: String, source: String) -> Unit) = { _, _ -> },
    onBack: () -> Unit
) {
    val context = LocalContext.current
    // FIX: separate playLikeAnim / playSaveAnim so GIF NEVER replays when re-entering an already liked/saved article!
    var liked by remember(article.id) { mutableStateOf(UserStore.isLiked(context, "art_${article.id}")) }
    var saved by remember(article.id) { mutableStateOf(UserStore.isBookmarked(context, "art_${article.id}")) }
    var playLikeTrigger by remember(article.id) { mutableStateOf(0) }
    var playSaveTrigger by remember(article.id) { mutableStateOf(0) }

    var highlights by remember(article.id) { mutableStateOf(UserStore.getHighlights(context, article.id)) }
    LaunchedEffect(article.id) { UserStore.markArticleReadToday(context) }
    var hlInput by remember { mutableStateOf("") }
    var hlColor by remember { mutableStateOf("yellow") }
    var readerFontSp by remember { mutableStateOf(UserStore.getReaderFontSize(context)) }
    val fullText = if (article.body.isNotBlank()) article.body else article.excerpt
    val wordCount = remember(fullText) {
        fullText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val readMinutes = remember(wordCount) { maxOf(1, (wordCount + 199) / 200) }
    val paragraphs = remember(fullText) {
        val raw = fullText.split(Regex("\\n+")).map { it.trim() }.filter { it.isNotBlank() }
        if (raw.isEmpty()) listOf(fullText) else raw
    }
    val scrollState = rememberScrollState()
    val readProgress by animateFloatAsState(
        targetValue = if (scrollState.maxValue > 0) (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(120),
        label = "readProgress"
    )
    var selectedParaIdx by remember(article.id) { mutableStateOf<Int?>(null) }
    var showQuickSheet by remember(article.id) { mutableStateOf(false) }
    var showExplainSheet by remember(article.id) { mutableStateOf(false) }
    var explainText by remember(article.id) { mutableStateOf("") }
    var phraseInput by remember(article.id) { mutableStateOf("") }
    var sheetMode by remember(article.id) { mutableStateOf("menu") }
    var summaryText by remember(article.id) { mutableStateOf<String?>(null) }
    var summaryLoading by remember(article.id) { mutableStateOf(false) }
    var summaryError by remember(article.id) { mutableStateOf<String?>(null) }
    var pulseTrigger by remember { mutableStateOf(0) }
    val contentScale by animateFloatAsState(
        targetValue = if (pulseTrigger > 0) 0.992f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "doubleTapPulse"
    )
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            delay(130)
            pulseTrigger = 0
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Reader", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = {
                val nowLiked = UserStore.toggleLike(context, "art_${article.id}")
                liked = nowLiked
                playLikeTrigger = if (nowLiked) playLikeTrigger + 1 else 0
            }) {
                ActionAnimIcon(
                    name = "like",
                    settled = liked,
                    playTrigger = if (liked) playLikeTrigger else 0,
                    fallbackIcon = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = {
                val nowSaved = UserStore.toggleBookmark(context, "art_${article.id}")
                saved = nowSaved
                playSaveTrigger = if (nowSaved) playSaveTrigger + 1 else 0
                Toast.makeText(context, if (nowSaved) "Saved offline" else "Removed from saved", Toast.LENGTH_SHORT).show()
            }) {
                ActionAnimIcon(
                    name = "bookmark",
                    settled = saved,
                    playTrigger = if (saved) playSaveTrigger else 0,
                    fallbackIcon = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, article.title)
                    putExtra(Intent.EXTRA_TEXT, "${article.title}\n— Article Edu")
                }
                context.startActivity(Intent.createChooser(share, "Share Article"))
            }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
            }
        }

        LinearProgressIndicator(
            progress = { readProgress },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .scale(contentScale)
                .verticalScroll(scrollState)
                .pointerInput(article.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            pulseTrigger++
                            sheetMode = "menu"
                            showQuickSheet = true
                        }
                    )
                }
                .padding(18.dp)
        ) {
            Text(article.level.uppercase(), color = BrandEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            GlassTextToolbarContainer(
                articleTitle = article.title,
                onHighlight = { text, colorKey ->
                    UserStore.addHighlight(context, article.id, text, colorKey)
                    highlights = UserStore.getHighlights(context, article.id)
                },
                onTranslate = { text ->
                    explainText = text
                    showExplainSheet = true
                },
                    onOpenQuoteReel = onOpenQuoteReel
                ) {
            SelectionContainer {
                Column {
                    Text(article.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$readMinutes min read • $wordCount words",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            if (article.createdAt.isNotBlank()) {
                                Text(
                                    text = article.createdAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "A-",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (readerFontSp > 13) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = readerFontSp > 13) {
                                        val next = (readerFontSp - 1).coerceIn(13, 24)
                                        readerFontSp = next
                                        UserStore.setReaderFontSize(context, next)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "${readerFontSp}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "A+",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (readerFontSp < 24) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = readerFontSp < 24) {
                                        val next = (readerFontSp + 1).coerceIn(13, 24)
                                        readerFontSp = next
                                        UserStore.setReaderFontSize(context, next)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "Tap a paragraph to select exact words • Double-tap for AI Summary",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    paragraphs.forEachIndexed { idx, para ->
                        val matchedHl = highlights.firstOrNull { it.text.trim() == para.trim() }
                        val targetBg = when (matchedHl?.colorKey) {
                            "yellow" -> Color(0xFFF59E0B).copy(alpha = 0.18f)
                            "blue" -> BrandBlue.copy(alpha = 0.16f)
                            "green" -> BrandEmerald.copy(alpha = 0.16f)
                            else -> if (selectedParaIdx == idx) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent
                        }
                        val accentBar = when (matchedHl?.colorKey) {
                            "yellow" -> Color(0xFFF59E0B)
                            "blue" -> BrandBlue
                            "green" -> BrandEmerald
                            else -> Color.Transparent
                        }
                        val animBg by animateColorAsState(targetBg, animationSpec = tween(220), label = "hlBg_$idx")
                        val animBar by animateColorAsState(accentBar, animationSpec = tween(220), label = "hlBar_$idx")

                        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(animBg)
                                    .clickable {
                                        selectedParaIdx = if (selectedParaIdx == idx) null else idx
                                    }
                                    .padding(
                                        vertical = if (matchedHl != null || selectedParaIdx == idx) 8.dp else 2.dp,
                                        horizontal = if (matchedHl != null || selectedParaIdx == idx) 8.dp else 0.dp
                                    ),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (matchedHl != null) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.5.dp)
                                            .height(24.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(animBar)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                val annotatedPara = remember(para, idx, highlights, paragraphs) {
                                    buildAnnotatedString {
                                        append(para)
                                        highlights.forEach { hl ->
                                            val needle = hl.text.trim()
                                            if (needle.isNotEmpty()) {
                                                val ownerParaIdx = paragraphs.indexOfFirst { it.contains(needle, ignoreCase = false) }
                                                if (ownerParaIdx == idx) {
                                                    val bgCol = when (hl.colorKey) {
                                                        "yellow" -> Color(0xFFF59E0B).copy(alpha = 0.34f)
                                                        "blue" -> BrandBlue.copy(alpha = 0.28f)
                                                        "pink" -> Color(0xFFF472B6).copy(alpha = 0.30f)
                                                        else -> BrandEmerald.copy(alpha = 0.28f)
                                                    }
                                                    val idxFound = para.indexOf(needle, startIndex = 0, ignoreCase = false)
                                                    if (idxFound >= 0) {
                                                        addStyle(
                                                            SpanStyle(background = bgCol, fontWeight = FontWeight.Medium),
                                                            start = idxFound,
                                                            end = (idxFound + needle.length).coerceAtMost(para.length)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = annotatedPara,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = readerFontSp.sp),
                                    lineHeight = (readerFontSp * 1.6f).sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            AnimatedVisibility(
                                visible = selectedParaIdx == idx,
                                enter = fadeIn(tween(160)) + expandVertically(tween(160)),
                                exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                OutlinedTextField(
                                    value = phraseInput,
                                    onValueChange = { phraseInput = it },
                                    label = { Text("Exact word or phrase (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(
                                        "yellow" to Color(0xFFF59E0B),
                                        "blue" to BrandBlue,
                                        "green" to BrandEmerald
                                    ).forEach { (key, col) ->
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(
                                                    width = if (matchedHl?.colorKey == key) 2.dp else 0.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    val targetText = phraseInput.trim().ifBlank { para }
                                                    if (matchedHl != null && targetText == para) UserStore.deleteHighlight(context, matchedHl.id)
                                                    UserStore.addHighlight(context, article.id, targetText, key)
                                                    highlights = UserStore.getHighlights(context, article.id)
                                                    phraseInput = ""
                                                    selectedParaIdx = null
                                                }
                                        )
                                    }
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "Ask AI",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp).clickable {
                                            explainText = phraseInput.trim().ifBlank { para }
                                            showExplainSheet = true
                                            selectedParaIdx = null
                                        }
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy",
                                        modifier = Modifier.size(18.dp).clickable {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Paragraph", para))
                                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                            selectedParaIdx = null
                                        }
                                    )
                                    if (matchedHl != null) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = "Remove highlight",
                                            tint = Color(0xFFDC2626),
                                            modifier = Modifier.size(18.dp).clickable {
                                                UserStore.deleteHighlight(context, matchedHl.id)
                                                highlights = UserStore.getHighlights(context, article.id)
                                                selectedParaIdx = null
                                            }
                                        )
                                    }
                                }
                                }
                            }
                        }
                    }
                }
            }
            }

            Spacer(Modifier.height(22.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Highlight, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Highlights (${highlights.size})", fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = hlInput,
                        onValueChange = { hlInput = it },
                        label = { Text("Paste or type phrase to highlight") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("yellow" to Color(0xFFF59E0B), "blue" to BrandBlue, "green" to BrandEmerald).forEach { (key, col) ->
                            Box(
                                modifier = Modifier
                                    .size(if (hlColor == key) 28.dp else 22.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .clickable { hlColor = key }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            enabled = hlInput.isNotBlank(),
                            onClick = {
                                UserStore.addHighlight(context, article.id, hlInput, hlColor)
                                highlights = UserStore.getHighlights(context, article.id)
                                hlInput = ""
                            }
                        ) { Text("Save Highlight") }
                    }
                    highlights.forEach { hl ->
                        val tint = when (hl.colorKey) {
                            "blue" -> BrandBlue
                            "green" -> BrandEmerald
                            "pink" -> Color(0xFFF472B6)
                            else -> Color(0xFFF59E0B)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(hl.text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            IconButton(
                                onClick = {
                                    UserStore.deleteHighlight(context, hl.id)
                                    highlights = UserStore.getHighlights(context, article.id)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

        if (showExplainSheet) {
            UniversalExplainSheet(
                blockType = "article",
                title = article.title,
                selectedText = explainText,
                contentContext = fullText,
                onHighlightColor = { colorKey ->
                    val target = explainText.trim()
                    if (target.isNotBlank()) {
                        UserStore.addHighlight(context, article.id, target, colorKey)
                        highlights = UserStore.getHighlights(context, article.id)
                    }
                },
                onDismiss = { showExplainSheet = false }
            )
        }

        if (showQuickSheet) {
            ModalBottomSheet(
                onDismissRequest = { showQuickSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (sheetMode == "summary") {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("AI Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        when {
                            summaryLoading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Text("Summarizing article...", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            summaryText != null -> {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = summaryText ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                            summaryError != null -> {
                                Text(
                                    text = summaryError ?: "",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { sheetMode = "menu" }) { Text("Back") }
                            if (!summaryText.isNullOrBlank()) {
                                TextButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("AI Summary", summaryText))
                                    Toast.makeText(context, "Summary copied", Toast.LENGTH_SHORT).show()
                                }) { Text("Copy") }
                            }
                        }
                    } else {
                        Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                sheetMode = "summary"
                                if (summaryText == null && !summaryLoading) {
                                    summaryLoading = true
                                    summaryError = null
                                    ArticleApi.summarizeArticle(
                                        context = context,
                                        title = article.title,
                                        body = fullText,
                                        onSuccess = { res ->
                                            summaryLoading = false
                                            summaryText = res
                                        },
                                        onError = { err ->
                                            summaryLoading = false
                                            summaryError = err
                                        }
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AI Summary", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("Key points from this article", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val targetIdx = selectedParaIdx ?: 0
                                    val targetPara = paragraphs.getOrNull(targetIdx) ?: ""
                                    if (targetPara.isNotBlank()) {
                                        UserStore.addHighlight(context, article.id, targetPara, hlColor)
                                        highlights = UserStore.getHighlights(context, article.id)
                                        Toast.makeText(context, "Highlighted", Toast.LENGTH_SHORT).show()
                                    }
                                    showQuickSheet = false
                                }
                            ) {
                                Icon(Icons.Rounded.Highlight, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Highlight")
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(article.title, fullText))
                                    Toast.makeText(context, "Article copied", Toast.LENGTH_SHORT).show()
                                    showQuickSheet = false
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val nowSaved = UserStore.toggleBookmark(context, "art_${article.id}")
                                    saved = nowSaved
                                    Toast.makeText(context, if (nowSaved) "Saved offline" else "Removed", Toast.LENGTH_SHORT).show()
                                    showQuickSheet = false
                                }
                            ) {
                                Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (saved) "Saved" else "Save")
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, article.title)
                                        putExtra(Intent.EXTRA_TEXT, article.title)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Article"))
                                    showQuickSheet = false
                                }
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }
}

@Composable
fun MediaScreen(
    media: List<MediaItem>,
    isLoading: Boolean,
    error: String?,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenProfile: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isLoading && media.isEmpty()) {
            item { Text("Loading media lessons...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (error != null && media.isEmpty()) {
            item { Text("Unable to load media ($error)", color = MaterialTheme.colorScheme.error) }
        } else if (media.isEmpty()) {
            item { Text("No media lessons synced yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        itemsIndexed(media, key = { _, it -> it.id }) { idx, item ->
            StaggeredItem(idx) { YouTubeMediaCard(item, onOpenProfile = onOpenProfile) { onOpenMedia(item) } }
        }
    }
}

@Composable
fun YouTubeMediaCard(item: MediaItem, onOpenProfile: (String) -> Unit = {}, onClick: () -> Unit) {
    val isAudio = item.mediaType.lowercase().contains("audio")
    val gradColors = if (isAudio) {
        listOf(Color(0xFF1E3A8A), Color(0xFF0F766E))
    } else {
        listOf(Color(0xFF0F172A), Color(0xFF1D4ED8))
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // 16:9 YouTube-style preview header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Brush.linearGradient(gradColors))
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAudio) Icons.Rounded.Headphones else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.mediaType.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(BrandEmerald.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(item.level.uppercase(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Channel avatar + title + meta row (tap to view creator profile)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProfile(item.authorName) }
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BrandBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.authorName.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${item.authorName}  •  ${item.viewsCount} views",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MediaDetailScreen(
    item: MediaItem,
    allMedia: List<MediaItem>,
    onSelectMedia: (MediaItem) -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var liked by remember(item.id) { mutableStateOf(UserStore.isLiked(context, "med_${item.id}")) }
    var saved by remember(item.id) { mutableStateOf(UserStore.isBookmarked(context, "med_${item.id}")) }
    var playLikeTrigger by remember(item.id) { mutableStateOf(0) }
    var playSaveTrigger by remember(item.id) { mutableStateOf(0) }

    val isCurrentGlobal = GlobalAudioPlayer.currentMedia?.id == item.id
    val playing = isCurrentGlobal && GlobalAudioPlayer.isPlaying
    var localFile by remember(item.id) { mutableStateOf(DownloadStore.findLocalFile(context, item.id)) }
    var downloading by remember(item.id) { mutableStateOf(false) }
    var playInlineVideo by remember(item.id) { mutableStateOf(false) }
    var subLang by remember(item.id) { mutableStateOf("en") }
    var subLines by remember(item.id, subLang) { mutableStateOf(MediaSubtitleGenerator.loadCached(context, item.id, subLang)) }
    var inlineVideoRef by remember { mutableStateOf<VideoView?>(null) }
    var inlineVideoPosMs by remember { mutableStateOf(0L) }
    LaunchedEffect(playInlineVideo, inlineVideoRef) {
        while (playInlineVideo && inlineVideoRef != null) {
            val v = inlineVideoRef
            if (v != null && v.isPlaying) {
                inlineVideoPosMs = v.currentPosition.toLong()
            }
            delay(250)
        }
    }
    var subGenerating by remember(item.id) { mutableStateOf(false) }
    var subProgress by remember(item.id) { mutableStateOf(0) }
    var subError by remember(item.id) { mutableStateOf<String?>(null) }

    val lowerUrl = item.mediaUrl.lowercase()
    val isYt = lowerUrl.contains("youtube.com") || lowerUrl.contains("youtu.be")
    val isPdf = item.mediaType.lowercase() == "pdf" || Regex(".*\\.pdf(\\?.*)?$").matches(lowerUrl)
    if (isPdf && (localFile != null || item.mediaUrl.isNotBlank())) {
        PdfViewerScreen(title = item.title, pdfUrl = item.mediaUrl, localFile = localFile, onBack = onBack)
        return
    }
    val isAudio = !isYt && (
        item.mediaType.lowercase().contains("audio") ||
            Regex(".*\\.(mp3|wav|ogg|m4a)(\\?.*)?$").matches(lowerUrl)
        )

    // Playback persists via GlobalAudioPlayer singleton across tabs

    val playBtnScale by animateFloatAsState(
        targetValue = if (playing) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "playScale"
    )

    val upNext = remember(item.id, allMedia) { allMedia.filter { it.id != item.id }.take(5) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 16:9 YouTube-style player header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(
                    Brush.linearGradient(
                        if (isAudio) listOf(Color(0xFF1E3A8A), Color(0xFF0F766E))
                        else listOf(Color(0xFF0F172A), Color(0xFF1D4ED8))
                    )
                )
        ) {
            if (playInlineVideo && !isAudio && !isYt) {
                val playUri = remember(localFile, item.mediaUrl) {
                    if (localFile != null) Uri.fromFile(localFile) else Uri.parse(item.mediaUrl)
                }
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            inlineVideoRef = this
                            val mc = MediaController(ctx)
                            mc.setAnchorView(this)
                            setMediaController(mc)
                            setVideoURI(playUri)
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                start()
                            }
                        }
                    }
                )
                val liveCc = subLines.lastOrNull { (it.startSec * 1000f).toLong() <= inlineVideoPosMs }?.text?.trim().orEmpty()
                if (liveCc.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = liveCc,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2
                        )
                    }
                }
            } else {
                if (item.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.52f))
                        .clickable {
                            if (isAudio) {
                                GlobalAudioPlayer.toggleOrPlay(context, item)
                            } else if (!isYt && (localFile != null || item.mediaUrl.isNotBlank())) {
                                playInlineVideo = true
                            } else if (item.mediaUrl.isNotBlank()) {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.mediaUrl))) }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp).scale(playBtnScale)
                    )
                }
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            if (localFile != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(BrandEmerald)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("OFFLINE READY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SelectionContainer {
                    Column {
                        Text(item.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onOpenProfile(item.authorName) }
                        ) {
                            Text(item.authorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${item.viewsCount} views  •  ${item.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (isAudio) {
                item {
                    val dur = if (isCurrentGlobal) GlobalAudioPlayer.durationMs else 0L
                    val pos = if (isCurrentGlobal) GlobalAudioPlayer.positionMs else 0L
                    val fmt = { ms: Long ->
                        val s = (ms / 1000L).coerceAtLeast(0L)
                        "%d:%02d".format(s / 60L, s % 60L)
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Slider(
                                value = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f,
                                onValueChange = { frac ->
                                    if (isCurrentGlobal && dur > 0L) {
                                        GlobalAudioPlayer.seekTo((frac * dur).toLong(), context)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(fmt(pos), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(fmt(dur), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { if (isCurrentGlobal) GlobalAudioPlayer.seekBy(-10_000L, context) }) {
                                    Icon(Icons.Rounded.Replay10, contentDescription = "Back 10s")
                                }
                                Spacer(Modifier.width(12.dp))
                                IconButton(
                                    onClick = { GlobalAudioPlayer.toggleOrPlay(context, item) },
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playing) "Pause" else "Play",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                IconButton(onClick = { if (isCurrentGlobal) GlobalAudioPlayer.seekBy(10_000L, context) }) {
                                    Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10s")
                                }
                            }
                        }
                    }
                }
            }

            // Action pills row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val nowLiked = UserStore.toggleLike(context, "med_${item.id}")
                            liked = nowLiked
                            playLikeTrigger = if (nowLiked) playLikeTrigger + 1 else 0
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (liked) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Like", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            val nowSaved = UserStore.toggleBookmark(context, "med_${item.id}")
                            saved = nowSaved
                            playSaveTrigger = if (nowSaved) playSaveTrigger + 1 else 0
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        ActionAnimIcon(
                            name = "bookmark",
                            settled = saved,
                            playTrigger = if (saved) playSaveTrigger else 0,
                            fallbackIcon = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Save", fontSize = 12.sp)
                    }
                    if (!isYt && item.mediaUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (!downloading && localFile == null) {
                                    downloading = true
                                    DownloadStore.download(context, item.id, item.title, item.mediaUrl, item.mediaType) { ok ->
                                        downloading = false
                                        if (ok) localFile = DownloadStore.findLocalFile(context, item.id)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (localFile != null) BrandEmerald else MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(4.dp))
                            Text(if (localFile != null) "Saved" else if (downloading) "..." else "Get", fontSize = 12.sp)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, item.title)
                                putExtra(Intent.EXTRA_TEXT, "${item.title}\n— Article Edu")
                            }
                            context.startActivity(Intent.createChooser(share, "Share Lesson"))
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", fontSize = 12.sp)
                    }
                }
            }

            if (!isYt && item.mediaUrl.isNotBlank()) {
                item(key = "offline_subtitles") {
                    val activeSec = if (isCurrentGlobal) GlobalAudioPlayer.positionMs / 1000f else -1f
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Offline Subtitles", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Tap any line to jump to that moment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("en" to "EN", "ru" to "RU", "uk" to "UK").forEach { (code, label) ->
                                    FilterChip(
                                        selected = subLang == code,
                                        onClick = { if (!subGenerating) subLang = code },
                                        label = { Text(label, fontSize = 12.sp) }
                                    )
                                }
                            }
                            if (subGenerating) {
                                LinearProgressIndicator(
                                    progress = { subProgress / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "Transcribing offline... ${subProgress}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Button(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        subError = null
                                        subGenerating = true
                                        subProgress = 0
                                        fun runGen(fileToDecode: java.io.File) {
                                            Thread {
                                                val mainH = android.os.Handler(android.os.Looper.getMainLooper())
                                                val res = MediaSubtitleGenerator.generate(
                                                    context = context,
                                                    mediaId = item.id,
                                                    mediaFile = fileToDecode,
                                                    lang = subLang,
                                                    onProgress = { pct -> mainH.post { subProgress = pct } },
                                                    onLinesUpdated = { lines -> mainH.post { subLines = lines } }
                                                )
                                                mainH.post {
                                                    subGenerating = false
                                                    res.onSuccess { subLines = it }
                                                        .onFailure { subError = it.message ?: "Subtitle generation failed." }
                                                }
                                            }.start()
                                        }
                                        val existing = localFile ?: DownloadStore.findLocalFile(context, item.id)
                                        if (existing != null) {
                                            localFile = existing
                                            runGen(existing)
                                        } else {
                                            DownloadStore.download(context, item.id, item.title, item.mediaUrl, item.mediaType) { ok ->
                                                val dl = DownloadStore.findLocalFile(context, item.id)
                                                if (ok && dl != null) {
                                                    localFile = dl
                                                    runGen(dl)
                                                } else {
                                                    subGenerating = false
                                                    subError = "Could not download media file for transcription."
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(if (subLines.isEmpty()) "Generate Offline Subtitles" else "Regenerate Subtitles")
                                }
                            }
                            if (subError != null) {
                                Text(subError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            if (subLines.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    subLines.forEach { line ->
                                        val isNow = activeSec >= line.startSec && activeSec <= line.endSec
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isNow) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                    else Color.Transparent
                                                )
                                                .clickable {
                                                    if (isAudio) {
                                                        if (!isCurrentGlobal) GlobalAudioPlayer.toggleOrPlay(context, item)
                                                        GlobalAudioPlayer.seekTo((line.startSec * 1000f).toLong(), context)
                                                    }
                                                }
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = MediaSubtitleGenerator.formatTimestamp(line.startSec),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = line.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isNow) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (item.description.isNotBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        SelectionContainer {
                            Text(item.description, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (isYt && item.mediaUrl.isNotBlank()) {
                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.mediaUrl))) }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Watch on YouTube")
                    }
                }
            }

            if (upNext.isNotEmpty()) {
                item { SectionTitle("Up Next", Icons.Rounded.PlayCircle) }
                items(upNext, key = { "next_${it.id}" }) { nextItem ->
                    YouTubeMediaCard(nextItem, onOpenProfile = onOpenProfile) { onSelectMedia(nextItem) }
                }
            }
        }
    }
}

@Composable
fun ChatPlaceholderScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Native Chat (Next Phase)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Messages appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline"))) }
        }) {
            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open @UzArticleOnline")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenDataStorage: () -> Unit,
    onOpenSpeaking: () -> Unit,
    biometricAvailable: Boolean,
    onSignedOut: () -> Unit = {},
    onOpenSaved: () -> Unit = {},
    onOpenGrammar: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenCards: () -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenWheel: () -> Unit = {},
    onOpenWriting: () -> Unit = {},
    onOpenVocabulary: () -> Unit = {},
    onOpenPdfLibrary: () -> Unit = {},
    onOpenLearnHub: () -> Unit = {},
    onOpenSecurityDevices: () -> Unit = {},
    onOpenEmojiCreator: () -> Unit = {}
) {
    val context = LocalContext.current
    var displayName by remember { mutableStateOf(UserStore.getDisplayName(context).ifBlank { "Article Student" }) }
    var username by remember { mutableStateOf(UserStore.getUsername(context)) }
    val email = remember { UserStore.getEmail(context) }
    var bio by remember { mutableStateOf(UserStore.getBio(context)) }
    var avatarUrl by remember { mutableStateOf(UserStore.getAvatarUrl(context)) }
    var targetBand by remember { mutableStateOf(UserStore.getTargetBand(context)) }
    var biometricEnabled by remember { mutableStateOf(UserStore.isBiometricEnabled(context)) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showDocsSummary by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showCreatorSheet by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    val isVerified = remember { UserStore.isVerified(context) }
    var appearanceTick by remember { mutableStateOf(0) }
    val profileThemeId = remember(appearanceTick) { AppearanceStore.getTheme(context) }
    val profilePatternId = remember(appearanceTick) { AppearanceStore.getPattern(context) }
    val profileBadgeId = remember(appearanceTick) { AppearanceStore.getBadge(context) }
    val isPremiumUser = remember { UserStore.isPremium(context) }
    var premiumTheme by remember { mutableStateOf(if (UserStore.isPremium(context)) UserStore.getPremiumTheme(context) else "default") }
    var customStatus by remember { mutableStateOf(UserStore.getCustomStatus(context)) }
    var savingProfile by remember { mutableStateOf(false) }

    val premiumThemes = listOf(
        Triple("default", "Standard", listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)),
        Triple("amber", "Amber Sunset", listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B))),
        Triple("ocean", "Ocean Blue", listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF38BDF8))),
        Triple("emerald", "Emerald", listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))),
        Triple("violet", "Royal Violet", listOf(Color(0xFF5B21B6), Color(0xFF7C3AED), Color(0xFFA78BFA))),
        Triple("midnight", "Midnight", listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155)))
    )
    val isPremiumHero = premiumTheme != "default"
    val activeColors = premiumThemes.firstOrNull { it.first == premiumTheme }?.third
        ?: listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
    val activeThemeName = premiumThemes.firstOrNull { it.first == premiumTheme }?.second ?: "Standard"
    val heroFg = if (isPremiumHero) Color.White else MaterialTheme.colorScheme.onSurface
    val heroSub = if (isPremiumHero) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
    val heroPillBg = if (isPremiumHero) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant
    val heroBtnBg = if (isPremiumHero) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant
    val heroBtnBorder = if (isPremiumHero) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant

    val handleText = if (username.isNotBlank()) "@$username" else email.substringBefore("@").let { if (it.isNotBlank()) "@$it" else "@learner" }
    val initialChar = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "tip_profile_status") {
            FirstRunMotionHint(
                tipKey = "tip_profile_status_v1",
                title = "Live Profile Status",
                message = "Tap the icon beside your name to switch emoji status, set a timer, or create square packs.",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
            )
        }
        // ── Hero Gradient Profile Card ────────────────────────────────────
        item(key = "hero_profile") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                if (isPremiumHero) {
                    ProfilePatternBackground(
                        themeId = profileThemeId,
                        patternId = profilePatternId,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(colors = activeColors))
                    )
                }
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp)) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.size(86.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1E293B))
                                    .border(3.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                } else {
                                    Text(
                                        text = initialChar,
                                        color = Color.White,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0F172A))
                                    .border(2.dp, Color.White, CircleShape)
                                    .clickable { onOpenEditProfile() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Edit avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName,
                            color = heroFg,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isVerified) {
                            Spacer(Modifier.width(6.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_telegram_verified),
                                contentDescription = "Verified",
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        var statusPopupOpen by remember { mutableStateOf(false) }
                        val badgeExpired = remember(appearanceTick) { CustomEmojiPackStore.isBadgeExpired(context) }
                        val effectiveBadgeId = if (badgeExpired) "none" else profileBadgeId
                        if (isPremiumHero) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { statusPopupOpen = true }
                            ) {
                                if (effectiveBadgeId != "none") {
                                    AnimatedStatusBadge(
                                        badgeId = effectiveBadgeId,
                                        size = 18.dp,
                                        withHalo = true
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.AddCircleOutline,
                                        contentDescription = "Set status",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                StatusPickerPopup(
                                    expanded = statusPopupOpen,
                                    selectedBadgeId = effectiveBadgeId,
                                    onDismiss = { statusPopupOpen = false },
                                    onSelectBadge = { newBadgeId, expiresAtMs ->
                                        AppearanceStore.save(context, profileThemeId, profilePatternId, newBadgeId)
                                        CustomEmojiPackStore.setBadgeExpiry(context, expiresAtMs)
                                        appearanceTick++
                                        if (!newBadgeId.startsWith("user_")) {
                                            ArticleApi.updateAppearance(
                                                context = context,
                                                theme = profileThemeId,
                                                pattern = profilePatternId,
                                                badge = newBadgeId,
                                                onSuccess = {},
                                                onError = {}
                                            )
                                        }
                                    },
                                    onOpenCreator = onOpenEmojiCreator
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = if (customStatus.isNotBlank()) "$handleText · $customStatus · Band $targetBand" else "$handleText · Band $targetBand",
                        color = heroSub,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    if (bio.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = bio,
                            color = heroSub,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Stat pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroStatPill("Level 1", heroPillBg, heroFg)
                        Spacer(Modifier.width(8.dp))
                        HeroStatPill("0 XP", heroPillBg, heroFg)
                        Spacer(Modifier.width(8.dp))
                        HeroStatPill("Target $targetBand", heroPillBg, heroFg)
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action pills: Edit Profile & View Profile (no Admin Panel in APK)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(heroBtnBg)
                                .border(1.dp, heroBtnBorder, RoundedCornerShape(12.dp))
                                .clickable { onOpenEditProfile() }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Text("Edit Profile", color = heroFg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F172A))
                                .clickable { onOpenProfile(displayName) }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("View Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // ── ACCOUNT ───────────────────────────────────────────────────────
        item(key = "sec_account") {
            SettingsGroup(label = "ACCOUNT") {
                SettingsGroupRow(
                    icon = Icons.Rounded.Person,
                    badgeColor = Color(0xFF2563EB),
                    title = "Edit Profile",
                    subtitle = "Name, @username, bio, target IELTS band",
                    onClick = onOpenEditProfile
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Lock,
                    badgeColor = Color(0xFF16A34A),
                    title = "Security & Devices",
                    subtitle = if (biometricEnabled) "App lock ON · Delete account" else "App lock OFF · Delete account",
                    onClick = { showSecurityDialog = true }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Description,
                    badgeColor = Color(0xFF0284C7),
                    title = "Guide & Privacy",
                    subtitle = "Short summary & full policy",
                    onClick = { showDocsSummary = true }
                )
            }
        }

        // ── PREFERENCES ───────────────────────────────────────────────────
        item(key = "sec_daily_reminder") {
            var reminderOn by remember { mutableStateOf(StudyReminder.isEnabled(context)) }
            SettingsGroup(label = "STUDY") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Reminder", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(
                            if (reminderOn) "Every day at 20:00 · ${UserStore.getStreakCount(context)} day streak" else "Off · Stay consistent daily",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = reminderOn,
                        onCheckedChange = { checked ->
                            reminderOn = checked
                            StudyReminder.setEnabled(context, checked)
                        }
                    )
                }
            }
        }

        item(key = "sec_prefs") {
            SettingsGroup(label = "PREFERENCES") {
                SettingsGroupRow(
                    icon = Icons.Rounded.Language,
                    badgeColor = Color(0xFF0891B2),
                    title = "Language & Timezone",
                    subtitle = "English · Asia/Tashkent",
                    onClick = { Toast.makeText(context, "English · Asia/Tashkent", Toast.LENGTH_SHORT).show() }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Tune,
                    badgeColor = Color(0xFF4F46E5),
                    title = "Navigation Bar",
                    subtitle = "4 / 4 items active",
                    onClick = { Toast.makeText(context, "Home · Media · Chats · Settings", Toast.LENGTH_SHORT).show() }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFFD97706)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Appearance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Choose light, dark, or system theme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ThemeMode.SYSTEM to "System", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark")
                            .forEach { (mode, label) ->
                                val selected = mode == themeMode
                                val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .clickable { onThemeChange(mode) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    badgeColor = Color(0xFFD97706),
                    title = "Premium Profile & Design",
                    subtitle = if (isPremiumUser) "$activeThemeName · Customize theme & status" else "Standard · Upgrade for themes",
                    onClick = { showPremiumDialog = true }
                )
            }
        }

        // ── WALLET & LEARNING ─────────────────────────────────────────────
        item(key = "sec_learning") {
            SettingsGroup(label = "WALLET & LEARNING") {
                SettingsGroupRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    badgeColor = Color(0xFF16A34A),
                    title = "Wallet & Premium",
                    subtitle = "Coins, Gems, gifts & subscription",
                    onClick = onOpenWallet
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                SettingsGroupRow(
                    icon = Icons.Rounded.MenuBook,
                    badgeColor = Color(0xFF059669),
                    title = "Learn Hub",
                    subtitle = "Grammar, Listening, PDF, Vocabulary & Rewards",
                    onClick = onOpenLearnHub
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Security,
                    badgeColor = Color(0xFF0284C7),
                    title = "Security & Devices",
                    subtitle = "Active sessions, terminate & delete account",
                    onClick = onOpenSecurityDevices
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Storage,
                    badgeColor = Color(0xFF6366F1),
                    title = "Data & Storage",
                    subtitle = "Cache, offline data & usage chart",
                    onClick = onOpenDataStorage
                )
            }
        }

        // ── APP & COMMUNITY ───────────────────────────────────────────────
        item(key = "sec_app") {
            SettingsGroup(label = "APP & COMMUNITY") {
                SettingsGroupRow(
                    icon = Icons.Rounded.SystemUpdate,
                    badgeColor = BrandEmerald,
                    title = "Check for Updates",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                    onClick = onCheckUpdates
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    badgeColor = BrandBlue,
                    title = "Official Telegram",
                    subtitle = "t.me/UzArticleOnline",
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline"))) }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.Rounded.Email,
                    badgeColor = Color(0xFF8B5CF6),
                    title = "Support Email",
                    subtitle = "help@uzarticle.online",
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("mailto:help@uzarticle.online"))) }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                SettingsGroupRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    badgeColor = Color(0xFFDC2626),
                    title = "Sign Out",
                    subtitle = email.ifBlank { "Sign out of this device" },
                    onClick = { showSignOutConfirm = true }
                )
            }
        }

        item(key = "settings_powered_by_footer") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showCreatorSheet = true }
                    .padding(top = 20.dp, bottom = 10.dp)
                    .alpha(0.78f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Powered by",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.4.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.muhammadali_badge),
                        contentDescription = "Muhammadali",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Muhammadali",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var nameField by remember { mutableStateOf(displayName) }
        var userField by remember { mutableStateOf(username) }
        var bioField by remember { mutableStateOf(bio) }
        var avatarField by remember { mutableStateOf(avatarUrl) }
        var bandField by remember { mutableStateOf(targetBand) }

        AlertDialog(
            onDismissRequest = { if (!savingProfile) showEditDialog = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameField,
                        onValueChange = { nameField = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userField,
                        onValueChange = { userField = it.replace(" ", "").removePrefix("@") },
                        label = { Text("Username") },
                        prefix = { Text("@") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioField,
                        onValueChange = { bioField = it },
                        label = { Text("Bio") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bandField,
                        onValueChange = { bandField = it.take(4) },
                        label = { Text("Target IELTS Band") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = avatarField,
                        onValueChange = { avatarField = it },
                        label = { Text("Avatar Image URL (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !savingProfile && nameField.trim().isNotEmpty(),
                    onClick = {
                        savingProfile = true
                        UserStore.setTargetBand(context, bandField)
                        targetBand = bandField.trim().ifBlank { "7.5" }
                        ArticleApi.updateProfile(
                            context = context,
                            name = nameField,
                            username = userField,
                            bio = bioField,
                            avatarUrl = avatarField,
                            onSuccess = { savedName ->
                                savingProfile = false
                                displayName = savedName
                                username = UserStore.getUsername(context)
                                bio = UserStore.getBio(context)
                                avatarUrl = UserStore.getAvatarUrl(context)
                                showEditDialog = false
                                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                            },
                            onError = { err ->
                                savingProfile = false
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                ) {
                    Text(if (savingProfile) "Saving..." else "Save")
                }
            },
            dismissButton = {
                TextButton(enabled = !savingProfile, onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPremiumDialog) {
        var statusDraft by remember { mutableStateOf(customStatus) }
        AlertDialog(
            onDismissRequest = { showPremiumDialog = false },
            title = { Text("Premium Profile & Design", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Choose your profile card theme and optional status badge.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    premiumThemes.forEach { (key, label, colors) ->
                        val selected = key == premiumTheme
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    premiumTheme = key
                                    UserStore.setPremiumTheme(context, key)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(colors = colors))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            if (selected) {
                                Text("Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = statusDraft,
                        onValueChange = { statusDraft = it.take(32) },
                        label = { Text("Status Badge (e.g. Developer)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    customStatus = statusDraft.trim()
                    UserStore.setCustomStatus(context, customStatus)
                    showPremiumDialog = false
                    Toast.makeText(context, "Design updated", Toast.LENGTH_SHORT).show()
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showPremiumDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDocsSummary) {
        AlertDialog(
            onDismissRequest = { showDocsSummary = false },
            title = { Text("Guide & Privacy", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Summary",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "• Your account, saved articles, and highlights stay synced securely.\n" +
                            "• You can permanently delete your account inside Security & Devices at any time.\n" +
                            "• We do not sell your personal information.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 19.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDocsSummary = false
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://docs.uzarticle.online/privacy")))
                    }
                }) { Text("Batafsil") }
            },
            dismissButton = {
                TextButton(onClick = { showDocsSummary = false }) { Text("Close") }
            }
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            title = { Text("Security & Devices", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Sign-in method: Email & Password",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biometric App Lock", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                if (biometricAvailable) "Require fingerprint or face unlock" else "Not available on this device",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = biometricEnabled,
                            enabled = biometricAvailable,
                            onCheckedChange = {
                                biometricEnabled = it
                                UserStore.setBiometricEnabled(context, it)
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) { Text("Done") }
            }
        )
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("Sign Out?", fontWeight = FontWeight.Bold) },
            text = { Text("You will need your email and password to sign back in.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = {
                        showSignOutConfirm = false
                        ArticleApi.logout(context) { onSignedOut() }
                    }
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showCreatorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreatorSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(BrandBlue, Color(0xFF8B5CF6))
                            )
                        )
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.muhammadali_badge),
                        contentDescription = "Muhammadali",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Muhammadali",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified",
                        tint = BrandBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = "Founder & Creator of Article Edu",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandBlue
                )
                Text(
                    text = "Building Article Edu to make focused reading, practical English learning, and calm digital habits accessible for everyone.",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/idiscoverycreator")))
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("@idiscoverycreator", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsGroup(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (!trailingText.isNullOrBlank()) {
            Text(trailingText, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
    }
}

@Composable
private fun SectionTitle(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun KpiCard(icon: ImageVector, label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ArticleCard(item: ArticleItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(BrandEmerald.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Article, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.level.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandEmerald)
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (item.excerpt.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(item.excerpt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsItem(icon: ImageVector, iconTint: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
