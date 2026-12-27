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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import online.uzarticle.edu.R
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.RawGifIcon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import online.uzarticle.edu.BuildConfig
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.ThemeMode

@Composable
private fun StaggeredItem(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 35).toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(
            animationSpec = tween(260),
            initialOffsetY = { it / 5 }
        )
    ) {
        content()
    }
}

@Composable
fun HomeScreen(
    articles: List<ArticleItem>,
    media: List<MediaItem>,
    trafficText: String,
    isLoading: Boolean,
    error: String?,
    onOpenArticle: (ArticleItem) -> Unit,
    onOpenMedia: (MediaItem) -> Unit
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BrandBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Article Edu",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pure native Android • 24/7 JSON API",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            StaggeredItem(1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(Icons.Rounded.Article, "ARTICLES", "${articles.size}", BrandEmerald, Modifier.weight(1f))
                    KpiCard(Icons.Rounded.PlayCircle, "MEDIA", "${media.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    KpiCard(Icons.Rounded.DataUsage, "DATA", trafficText, Color(0xFFF59E0B), Modifier.weight(1f))
                }
            }
        }

        if (isLoading && articles.isEmpty() && media.isEmpty()) {
            item {
                Text(
                    text = "Loading live data from api.uzarticle.online...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        if (error != null && articles.isEmpty() && media.isEmpty()) {
            item {
                Text(
                    text = "Offline: $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (articles.isNotEmpty()) {
            item { SectionTitle("Latest Articles", Icons.Rounded.Article) }
            itemsIndexed(articles.take(3)) { idx, item ->
                StaggeredItem(idx + 2) {
                    ArticleCard(item) { onOpenArticle(item) }
                }
            }
        }

        if (media.isNotEmpty()) {
            item { SectionTitle("Latest Media", Icons.Rounded.PlayCircle) }
            itemsIndexed(media.take(3)) { idx, item ->
                StaggeredItem(idx + 5) {
                    MediaCard(item) { onOpenMedia(item) }
                }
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
        itemsIndexed(articles) { idx, item ->
            StaggeredItem(idx) {
                ArticleCard(item) { onOpenArticle(item) }
            }
        }
    }
}

@Composable
fun ArticleReaderScreen(
    article: ArticleItem,
    onBack: () -> Unit
) {
    val context = LocalContext.current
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
            Text(
                text = "Reader",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            var liked by remember(article.id) { mutableStateOf(UserStore.isLiked(context, "art_${article.id}")) }
            var saved by remember(article.id) { mutableStateOf(UserStore.isBookmarked(context, "art_${article.id}")) }
            IconButton(onClick = { liked = UserStore.toggleLike(context, "art_${article.id}") }) {
                if (liked) {
                    RawGifIcon(R.raw.anim_like, Icons.Rounded.Favorite, Color(0xFFE11D48), playOnce = true, modifier = Modifier.size(26.dp))
                } else {
                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Like")
                }
            }
            IconButton(onClick = {
                saved = UserStore.toggleBookmark(context, "art_${article.id}")
                Toast.makeText(context, if (saved) "Saved offline" else "Removed from saved", Toast.LENGTH_SHORT).show()
            }) {
                if (saved) {
                    RawGifIcon(R.raw.anim_bookmark, Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary, playOnce = true, modifier = Modifier.size(26.dp))
                } else {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Save")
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
            Text(
                text = article.level.uppercase(),
                color = BrandEmerald,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            SelectionContainer {
                Column {
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    if (article.createdAt.isNotBlank()) {
                        Text(
                            text = article.createdAt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                    Text(
                        text = if (article.body.isNotBlank()) article.body else article.excerpt,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isLoading && media.isEmpty()) {
            item { Text("Loading media lessons...", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (error != null && media.isEmpty()) {
            item { Text("Unable to load media ($error)", color = MaterialTheme.colorScheme.error) }
        } else if (media.isEmpty()) {
            item { Text("No media lessons synced yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        itemsIndexed(media) { idx, item ->
            StaggeredItem(idx) {
                MediaCard(item) { onOpenMedia(item) }
            }
        }
    }
}

@Composable
fun MediaDetailScreen(
    item: MediaItem,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var playing by remember { mutableStateOf(false) }
    var preparing by remember { mutableStateOf(false) }
    val playerRef = remember { mutableStateOf<MediaPlayer?>(null) }

    val lowerUrl = item.mediaUrl.lowercase()
    val isYt = lowerUrl.contains("youtube.com") || lowerUrl.contains("youtu.be")
    val isAudio = !isYt && (
        item.mediaType.lowercase().contains("audio") ||
            Regex(".*\\.(mp3|wav|ogg|m4a)(\\?.*)?$").matches(lowerUrl)
        )

    DisposableEffect(Unit) {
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
            Text(
                text = "Media Lesson",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            var liked by remember(item.id) { mutableStateOf(UserStore.isLiked(context, "med_${item.id}")) }
            var saved by remember(item.id) { mutableStateOf(UserStore.isBookmarked(context, "med_${item.id}")) }
            IconButton(onClick = { liked = UserStore.toggleLike(context, "med_${item.id}") }) {
                if (liked) {
                    RawGifIcon(R.raw.anim_like, Icons.Rounded.Favorite, Color(0xFFE11D48), playOnce = true, modifier = Modifier.size(26.dp))
                } else {
                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Like")
                }
            }
            IconButton(onClick = {
                saved = UserStore.toggleBookmark(context, "med_${item.id}")
                Toast.makeText(context, if (saved) "Saved" else "Removed", Toast.LENGTH_SHORT).show()
            }) {
                if (saved) {
                    RawGifIcon(R.raw.anim_bookmark, Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary, playOnce = true, modifier = Modifier.size(26.dp))
                } else {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Save")
                }
            }
            IconButton(onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                    putExtra(Intent.EXTRA_TEXT, "${item.title}\nhttps://uzarticle.online/media/${item.id}")
                }
                context.startActivity(Intent.createChooser(share, "Share Lesson"))
            }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isAudio) Icons.Rounded.Headphones else Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${item.mediaType.uppercase()}  •  ${item.level}",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SelectionContainer {
                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.authorName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${item.viewsCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.description.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (isAudio) {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(playBtnScale),
                    onClick = {
                        val existing = playerRef.value
                        if (existing != null && !preparing) {
                            if (existing.isPlaying) {
                                existing.pause()
                                playing = false
                            } else {
                                existing.start()
                                playing = true
                            }
                        } else if (!preparing) {
                            preparing = true
                            try {
                                val mp = MediaPlayer().apply {
                                    setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .build()
                                    )
                                    setDataSource(item.mediaUrl)
                                    setOnPreparedListener {
                                        preparing = false
                                        playing = true
                                        it.start()
                                    }
                                    setOnCompletionListener { playing = false }
                                    setOnErrorListener { _, _, _ ->
                                        preparing = false
                                        playing = false
                                        Toast.makeText(context, "Audio playback error", Toast.LENGTH_SHORT).show()
                                        true
                                    }
                                    prepareAsync()
                                }
                                playerRef.value = mp
                            } catch (e: Exception) {
                                preparing = false
                                Toast.makeText(context, "Cannot play: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when {
                            preparing -> "Loading audio..."
                            playing -> "Pause Audio"
                            else -> "Play Audio"
                        }
                    )
                }
            }

            if (item.mediaUrl.isNotBlank()) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.mediaUrl)))
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isYt) "Watch on YouTube" else "Open Source Link")
                }
            }
        }
    }
}

@Composable
fun ChatPlaceholderScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Forum,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Native Chat (Phase 2)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Real-time /suhbat messaging with Bearer-token API and @UzArticleBot deep-link login arrives in Phase 2.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline")))
            }
        }) {
            RawGifIcon(R.raw.anim_send, Icons.AutoMirrored.Rounded.Send, Color.White, playOnce = false, modifier = Modifier.size(22.dp))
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
    onCacheCleared: () -> Unit
) {
    val context = LocalContext.current
    var cacheBytes by remember { mutableStateOf(ArticleApi.getCacheSizeBytes(context)) }
    val trafficBytes = ArticleApi.getUidTrafficBytes()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Account & Phone", Icons.Rounded.Person) }
        item {
            var phoneInput by remember { mutableStateOf(UserStore.getPhone(context)) }
            var phoneSavedAnim by remember { mutableStateOf(false) }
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
                            Toast.makeText(context, "Phone saved for Phase 2 login", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Number")
                        }
                        if (phoneSavedAnim) {
                            RawGifIcon(
                                R.raw.anim_success,
                                Icons.Rounded.CheckCircle,
                                BrandEmerald,
                                playOnce = true,
                                modifier = Modifier.size(28.dp)
                            )
                        }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(ThemeMode.SYSTEM to "System", ThemeMode.DARK to "Dark", ThemeMode.LIGHT to "Light")
                        .forEach { (mode, label) ->
                            val selected = themeMode == mode
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                label = "themeBg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                label = "themeFg"
                            )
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

        item { SectionTitle("Data & Storage", Icons.Rounded.Storage) }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Session Traffic: ${ArticleApi.formatBytes(trafficBytes)}",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Local Cache: ${ArticleApi.formatBytes(cacheBytes)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = {
                        val freed = ArticleApi.clearCache(context)
                        cacheBytes = ArticleApi.getCacheSizeBytes(context)
                        Toast.makeText(context, "Cleared ${ArticleApi.formatBytes(freed)}", Toast.LENGTH_SHORT).show()
                        onCacheCleared()
                    }) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Cache")
                    }
                }
            }
        }

        item { SectionTitle("App", Icons.Rounded.SystemUpdate) }
        item {
            SettingsItem(
                icon = Icons.Rounded.SystemUpdate,
                iconTint = BrandEmerald,
                title = "Check for Updates",
                subtitle = "Current: v${BuildConfig.VERSION_NAME} (${BuildConfig.APPLICATION_ID})",
                onClick = onCheckUpdates
            )
        }
        item {
            SettingsItem(
                icon = Icons.AutoMirrored.Rounded.Send,
                iconTint = BrandBlue,
                title = "Official Telegram",
                subtitle = "t.me/UzArticleOnline",
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline")))
                    }
                }
            )
        }
        item {
            SettingsItem(
                icon = Icons.Rounded.Email,
                iconTint = Color(0xFF8B5CF6),
                title = "Support Email",
                subtitle = "help@uzarticle.online",
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("mailto:help@uzarticle.online")))
                    }
                }
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun KpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ArticleCard(item: ArticleItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandEmerald.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Article, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.level.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandEmerald
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.excerpt.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.excerpt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MediaCard(item: MediaItem, onClick: () -> Unit) {
    val isAudio = item.mediaType.lowercase().contains("audio")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isAudio) Icons.Rounded.Headphones else Icons.Rounded.VideoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.mediaType.uppercase()}  •  ${item.level}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.authorName}  •  ${item.viewsCount} views",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
