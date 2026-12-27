package online.uzarticle.edu

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.data.AppUpdateInfo
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.ui.screens.ArticleReaderScreen
import online.uzarticle.edu.ui.screens.ArticlesScreen
import online.uzarticle.edu.ui.screens.ChatPlaceholderScreen
import online.uzarticle.edu.ui.screens.HomeScreen
import online.uzarticle.edu.ui.screens.MediaDetailScreen
import online.uzarticle.edu.ui.screens.MediaScreen
import online.uzarticle.edu.ui.screens.SettingsScreen
import online.uzarticle.edu.ui.theme.ArticleEduTheme
import online.uzarticle.edu.ui.theme.ThemeMode

private enum class Tab(val label: String) {
    HOME("Home"),
    ARTICLES("Articles"),
    MEDIA("Media"),
    CHAT("Chat"),
    SETTINGS("Settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArticleEduApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleEduApp() {
    val context = LocalContext.current
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var currentTab by remember { mutableStateOf(Tab.HOME) }

    var articles by remember { mutableStateOf<List<ArticleItem>>(emptyList()) }
    var media by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var openedArticle by remember { mutableStateOf<ArticleItem?>(null) }
    var openedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var updateDialog by remember { mutableStateOf<AppUpdateInfo?>(null) }

    fun loadAll() {
        loading = true
        errorMsg = null
        ArticleApi.fetchJson(
            context = context,
            path = "/v1/articles",
            onResult = { json, _ ->
                articles = ArticleApi.parseArticles(json)
                loading = false
            },
            onError = { msg ->
                errorMsg = msg
                loading = false
            }
        )
        ArticleApi.fetchJson(
            context = context,
            path = "/v1/media",
            onResult = { json, _ ->
                media = ArticleApi.parseMedia(json)
            },
            onError = { _ -> }
        )
    }

    fun checkUpdates(manual: Boolean) {
        ArticleApi.fetchJson(
            context = context,
            path = "/v1/app-config",
            onResult = { json, fromCache ->
                if (fromCache) return@fetchJson
                val upd = ArticleApi.parseUpdate(json)
                if (upd != null && upd.latestCode > BuildConfig.VERSION_CODE) {
                    updateDialog = upd
                } else if (manual) {
                    Toast.makeText(context, "Up to date (v${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                }
            },
            onError = { msg ->
                if (manual) {
                    Toast.makeText(context, "Update check failed: $msg", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        loadAll()
        checkUpdates(false)
    }

    BackHandler(enabled = openedArticle != null || openedMedia != null) {
        openedArticle = null
        openedMedia = null
    }

    ArticleEduTheme(mode = themeMode) {
        val showDetail = openedArticle != null || openedMedia != null
        Scaffold(
            topBar = {
                if (!showDetail) {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentTab) {
                                    Tab.HOME -> "Article Edu"
                                    else -> currentTab.label
                                },
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            },
            bottomBar = {
                if (!showDetail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                        Tab.values().forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = {
                                    Text(
                                        text = tab.label.take(1),
                                        fontSize = 14.sp,
                                        fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                label = { Text(tab.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                val art = openedArticle
                val med = openedMedia
                when {
                    art != null -> ArticleReaderScreen(article = art, onBack = { openedArticle = null })
                    med != null -> MediaDetailScreen(item = med, onBack = { openedMedia = null })
                    else -> Crossfade(targetState = currentTab, label = "tab") { tab ->
                        when (tab) {
                            Tab.HOME -> HomeScreen(
                                articles = articles,
                                media = media,
                                trafficText = ArticleApi.formatBytes(ArticleApi.getUidTrafficBytes()),
                                isLoading = loading,
                                error = errorMsg,
                                onOpenArticle = { openedArticle = it },
                                onOpenMedia = { openedMedia = it }
                            )
                            Tab.ARTICLES -> ArticlesScreen(
                                articles = articles,
                                isLoading = loading,
                                error = errorMsg,
                                onOpenArticle = { openedArticle = it }
                            )
                            Tab.MEDIA -> MediaScreen(
                                media = media,
                                isLoading = loading,
                                error = errorMsg,
                                onOpenMedia = { openedMedia = it }
                            )
                            Tab.CHAT -> ChatPlaceholderScreen()
                            Tab.SETTINGS -> SettingsScreen(
                                themeMode = themeMode,
                                onThemeChange = { themeMode = it },
                                onCheckUpdates = { checkUpdates(true) },
                                onCacheCleared = { loadAll() }
                            )
                        }
                    }
                }
            }
        }

        val upd = updateDialog
        if (upd != null) {
            AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("Update available (v${upd.latestName})") },
                text = { Text(upd.notes) },
                confirmButton = {
                    TextButton(onClick = {
                        updateDialog = null
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upd.apkUrl)))
                        }
                    }) {
                        Text("Update")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { updateDialog = null }) {
                        Text("Later")
                    }
                }
            )
        }
    }
}
