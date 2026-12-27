package online.uzarticle.edu.ui.screens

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
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import online.uzarticle.edu.BuildConfig
import online.uzarticle.edu.R
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.DownloadStore
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.RawGifIcon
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
    onOpenDataStorage: () -> Unit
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
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BrandBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Article Edu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Pure native Android • 24/7 API", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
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
                    Text("Speaking")
                }
                OutlinedButton(onClick = onOpenDataStorage, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Storage")
                }
            }
        }

        if (isLoading && articles.isEmpty() && media.isEmpty()) {
            item { Text("Loading live data from api.uzarticle.online...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
                StaggeredItem(idx + 5) { YouTubeMediaCard(item) { onOpenMedia(item) } }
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

@Composable
fun ArticleReaderScreen(
    article: ArticleItem,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    // FIX: separate playLikeAnim / playSaveAnim so GIF NEVER replays when re-entering an already liked/saved article!
    var liked by remember(article.id) { mutableStateOf(UserStore.isLiked(context, "art_${article.id}")) }
    var saved by remember(article.id) { mutableStateOf(UserStore.isBookmarked(context, "art_${article.id}")) }
    var playLikeTrigger by remember(article.id) { mutableStateOf(0) }
    var playSaveTrigger by remember(article.id) { mutableStateOf(0) }

    var highlights by remember(article.id) { mutableStateOf(UserStore.getHighlights(context, article.id)) }
    var hlInput by remember { mutableStateOf("") }
    var hlColor by remember { mutableStateOf("yellow") }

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
                if (liked && playLikeTrigger > 0) {
                    RawGifIcon(R.raw.anim_like, Icons.Rounded.Favorite, Color(0xFFE11D48), playTrigger = playLikeTrigger, modifier = Modifier.size(26.dp))
                } else {
                    Icon(
                        imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (liked) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            IconButton(onClick = {
                val nowSaved = UserStore.toggleBookmark(context, "art_${article.id}")
                saved = nowSaved
                playSaveTrigger = if (nowSaved) playSaveTrigger + 1 else 0
                Toast.makeText(context, if (nowSaved) "Saved offline" else "Removed from saved", Toast.LENGTH_SHORT).show()
            }) {
                if (saved && playSaveTrigger > 0) {
                    RawGifIcon(R.raw.anim_bookmark, Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary, playTrigger = playSaveTrigger, modifier = Modifier.size(26.dp))
                } else {
                    Icon(
                        imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            IconButton(onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, article.title)
                    putExtra(Intent.EXTRA_TEXT, "${article.title}\nhttps://uzarticle.online/articles/${article.slug}")
                }
                context.startActivity(Intent.createChooser(share, "Share Article"))
            }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Text(article.level.uppercase(), color = BrandEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            SelectionContainer {
                Column {
                    Text(article.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    if (article.createdAt.isNotBlank()) {
                        Text(article.createdAt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(14.dp))
                    }
                    Text(
                        text = if (article.body.isNotBlank()) article.body else article.excerpt,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp
                    )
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
}

@Composable
fun MediaScreen(
    media: List<MediaItem>,
    isLoading: Boolean,
    error: String?,
    onOpenMedia: (MediaItem) -> Unit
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
            StaggeredItem(idx) { YouTubeMediaCard(item) { onOpenMedia(item) } }
        }
    }
}

@Composable
fun YouTubeMediaCard(item: MediaItem, onClick: () -> Unit) {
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

            // Channel avatar + title + meta row
            Row(
                modifier = Modifier.padding(12.dp),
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
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var liked by remember(item.id) { mutableStateOf(UserStore.isLiked(context, "med_${item.id}")) }
    var saved by remember(item.id) { mutableStateOf(UserStore.isBookmarked(context, "med_${item.id}")) }
    var playLikeTrigger by remember(item.id) { mutableStateOf(0) }
    var playSaveTrigger by remember(item.id) { mutableStateOf(0) }

    var playing by remember(item.id) { mutableStateOf(false) }
    var preparing by remember(item.id) { mutableStateOf(false) }
    val playerRef = remember(item.id) { mutableStateOf<MediaPlayer?>(null) }
    var localFile by remember(item.id) { mutableStateOf(DownloadStore.findLocalFile(context, item.id)) }
    var downloading by remember(item.id) { mutableStateOf(false) }

    val lowerUrl = item.mediaUrl.lowercase()
    val isYt = lowerUrl.contains("youtube.com") || lowerUrl.contains("youtu.be")
    val isAudio = !isYt && (
        item.mediaType.lowercase().contains("audio") ||
            Regex(".*\\.(mp3|wav|ogg|m4a)(\\?.*)?$").matches(lowerUrl)
        )

    DisposableEffect(item.id) {
        onDispose {
            playerRef.value?.release()
            playerRef.value = null
        }
    }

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
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f))
                    .clickable {
                        if (isAudio || localFile != null) {
                            val existing = playerRef.value
                            if (existing != null && !preparing) {
                                if (existing.isPlaying) { existing.pause(); playing = false }
                                else { existing.start(); playing = true }
                            } else if (!preparing) {
                                preparing = true
                                val src = localFile?.absolutePath ?: item.mediaUrl
                                runCatching {
                                    val mp = MediaPlayer().apply {
                                        setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .build()
                                        )
                                        setDataSource(src)
                                        setOnPreparedListener { preparing = false; playing = true; it.start() }
                                        setOnCompletionListener { playing = false }
                                        setOnErrorListener { _, _, _ ->
                                            preparing = false; playing = false
                                            Toast.makeText(context, "Audio playback error", Toast.LENGTH_SHORT).show()
                                            true
                                        }
                                        prepareAsync()
                                    }
                                    playerRef.value = mp
                                }.onFailure {
                                    preparing = false
                                    Toast.makeText(context, "Cannot play audio", Toast.LENGTH_SHORT).show()
                                }
                            }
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.authorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${item.viewsCount} views  •  ${item.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        if (liked && playLikeTrigger > 0) {
                            RawGifIcon(R.raw.anim_like, Icons.Rounded.Favorite, Color(0xFFE11D48), playTrigger = playLikeTrigger, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (liked) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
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
                        if (saved && playSaveTrigger > 0) {
                            RawGifIcon(R.raw.anim_bookmark, Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary, playTrigger = playSaveTrigger, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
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
                                putExtra(Intent.EXTRA_TEXT, "${item.title}\nhttps://uzarticle.online/media/${item.id}")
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

            if (item.mediaUrl.isNotBlank()) {
                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.mediaUrl))) }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isYt) "Watch on YouTube" else "Open Source Link")
                    }
                }
            }

            if (upNext.isNotEmpty()) {
                item { SectionTitle("Up Next", Icons.Rounded.PlayCircle) }
                items(upNext, key = { "next_${it.id}" }) { nextItem ->
                    YouTubeMediaCard(nextItem) { onSelectMedia(nextItem) }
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
            "Real-time /suhbat messaging with Bearer-token 24/7 API connects directly here.",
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

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenDataStorage: () -> Unit,
    onOpenSpeaking: () -> Unit,
    biometricAvailable: Boolean
) {
    val context = LocalContext.current
    var phoneInput by remember { mutableStateOf(UserStore.getPhone(context)) }
    var tokenInput by remember { mutableStateOf(UserStore.getToken(context)) }
    var authStatus by remember { mutableStateOf(UserStore.getDisplayName(context).let { if (it.isNotBlank()) "Connected: $it" else "Not connected" }) }
    var phoneSavedAnim by remember { mutableStateOf(false) }
    var bioEnabled by remember { mutableStateOf(UserStore.isBiometricEnabled(context)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Account & Phone", Icons.Rounded.Person) }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleBot?start=edu_login")))
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Connect @UzArticleBot")
                    }
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it; phoneSavedAnim = false },
                        label = { Text("Phone number (+998...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            UserStore.setPhone(context, phoneInput)
                            phoneSavedAnim = true
                            Toast.makeText(context, "Phone saved", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Number")
                        }
                        if (phoneSavedAnim) {
                            RawGifIcon(R.raw.anim_success, Icons.Rounded.CheckCircle, BrandEmerald, playTrigger = 1, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("24/7 API Bearer Token") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val clean = tokenInput.trim()
                            UserStore.setToken(context, clean)
                            if (clean.isBlank()) {
                                UserStore.setDisplayName(context, "")
                                authStatus = "Disconnected"
                                Toast.makeText(context, "Token cleared", Toast.LENGTH_SHORT).show()
                            } else {
                                authStatus = "Verifying..."
                                ArticleApi.verifyToken(
                                    context = context,
                                    onResult = { u ->
                                        authStatus = "Connected: ${u.name} (${u.role})"
                                        Toast.makeText(context, "Verified as ${u.name}", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { err ->
                                        authStatus = "Error: $err"
                                        Toast.makeText(context, "Verify failed: $err", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }) { Text("Save & Verify") }
                        Text(authStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item { SectionTitle("Tools & Security", Icons.Rounded.Storage) }
        item {
            SettingsItem(Icons.Rounded.Storage, BrandBlue, "Data & Storage", "7-day chart, cache & offline downloads", onOpenDataStorage)
        }
        item {
            SettingsItem(Icons.Rounded.Mic, BrandEmerald, "Speaking Practice (Beta)", "IELTS prompts + offline voice model", onOpenSpeaking)
        }
        if (biometricAvailable) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF7C3AED).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biometric App Lock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Require fingerprint or PIN on open", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = bioEnabled,
                            onCheckedChange = {
                                bioEnabled = it
                                UserStore.setBiometricEnabled(context, it)
                            }
                        )
                    }
                }
            }
        }

        item { SectionTitle("Appearance", Icons.Rounded.Palette) }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ThemeMode.SYSTEM to "System", ThemeMode.DARK to "Dark", ThemeMode.LIGHT to "Light")
                        .forEach { (mode, label) ->
                            val selected = themeMode == mode
                            val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, label = "themeBg")
                            val fg by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, label = "themeFg")
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .clickable { onThemeChange(mode) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                }
            }
        }

        item { SectionTitle("App", Icons.Rounded.SystemUpdate) }
        item {
            SettingsItem(Icons.Rounded.SystemUpdate, BrandEmerald, "Check for Updates", "Current: v${BuildConfig.VERSION_NAME} (${BuildConfig.APPLICATION_ID})", onCheckUpdates)
        }
        item {
            SettingsItem(Icons.AutoMirrored.Rounded.Send, BrandBlue, "Official Telegram", "t.me/UzArticleOnline") {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline"))) }
            }
        }
        item {
            SettingsItem(Icons.Rounded.Email, Color(0xFF8B5CF6), "Support Email", "help@uzarticle.online") {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("mailto:help@uzarticle.online"))) }
            }
        }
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
