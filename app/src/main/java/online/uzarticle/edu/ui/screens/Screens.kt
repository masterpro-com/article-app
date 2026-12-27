package online.uzarticle.edu.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.BuildConfig
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.ThemeMode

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
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Article Edu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pure native Android app • Zero WebView • 24/7 API",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard("ARTICLES", "${articles.size}", Modifier.weight(1f))
                KpiCard("MEDIA", "${media.size}", Modifier.weight(1f))
                KpiCard("DATA", trafficText, Modifier.weight(1f))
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
            item { SectionTitle("Latest Articles") }
            items(articles.take(3)) { item ->
                ArticleCard(item) { onOpenArticle(item) }
            }
        }

        if (media.isNotEmpty()) {
            item { SectionTitle("Latest Media") }
            items(media.take(3)) { item ->
                MediaCard(item) { onOpenMedia(item) }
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
        items(articles) { item ->
            ArticleCard(item) { onOpenArticle(item) }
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("Back")
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, article.title)
                        putExtra(Intent.EXTRA_TEXT, "${article.title}\nhttps://uzarticle.online/articles/${article.slug}")
                    }
                    context.startActivity(Intent.createChooser(share, "Share Article"))
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Share")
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
        items(media) { item ->
            MediaCard(item) { onOpenMedia(item) }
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

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("Back")
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Media Lesson",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${item.mediaType.uppercase()}  •  ${item.level}",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    SelectionContainer {
                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${item.authorName}  •  ${item.viewsCount} views",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.description.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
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
                    modifier = Modifier.fillMaxWidth(),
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
                    Text(if (isYt) "Watch on YouTube" else "Open Source Link")
                }
            }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, item.title)
                        putExtra(Intent.EXTRA_TEXT, "${item.title}\nhttps://uzarticle.online/media/${item.id}")
                    }
                    context.startActivity(Intent.createChooser(share, "Share Lesson"))
                }
            ) {
                Text("Share Lesson")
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
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Text("A", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(14.dp))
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
        item { SectionTitle("Appearance") }
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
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
                            if (selected) {
                                Button(
                                    onClick = { onThemeChange(mode) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) { Text(label) }
                            } else {
                                OutlinedButton(
                                    onClick = { onThemeChange(mode) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) { Text(label) }
                            }
                        }
                }
            }
        }

        item { SectionTitle("Data & Storage") }
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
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
                        Text("Clear Cache")
                    }
                }
            }
        }

        item { SectionTitle("App") }
        item {
            SettingsItem(
                title = "Check for Updates",
                subtitle = "Current: v${BuildConfig.VERSION_NAME} (${BuildConfig.APPLICATION_ID})",
                onClick = onCheckUpdates
            )
        }
        item {
            SettingsItem(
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
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = item.level.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = BrandEmerald
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.excerpt.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.excerpt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MediaCard(item: MediaItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "${item.mediaType.uppercase()}  •  ${item.level}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${item.authorName}  •  ${item.viewsCount} views",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsItem(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
