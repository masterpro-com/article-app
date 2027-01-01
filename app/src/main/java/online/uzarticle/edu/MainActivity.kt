package online.uzarticle.edu

import androidx.compose.ui.graphics.Color
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.floatingGlassPill

import androidx.compose.foundation.layout.Arrangement

import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import online.uzarticle.edu.ui.components.AppDrawerContent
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import online.uzarticle.edu.data.AppUpdateInfo
import online.uzarticle.edu.data.RemoteAppConfig
import online.uzarticle.edu.data.AppUpdater
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ArticleItem
import online.uzarticle.edu.data.GlobalAudioPlayer
import online.uzarticle.edu.data.ChatRoom
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.data.OAuthHelper
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.screens.ArticleReaderScreen
import online.uzarticle.edu.ui.screens.ArticlesScreen
import online.uzarticle.edu.ui.screens.AuthGateScreen
import online.uzarticle.edu.ui.screens.OnboardingScreen
import online.uzarticle.edu.ui.screens.ChatScreen
import online.uzarticle.edu.ui.screens.DataStorageScreen
import online.uzarticle.edu.ui.screens.FlashcardsScreen
import online.uzarticle.edu.ui.screens.GrammarScreen
import online.uzarticle.edu.ui.screens.LearnHubScreen
import online.uzarticle.edu.ui.screens.SecurityDevicesScreen
import online.uzarticle.edu.ui.screens.ListeningScreen
import online.uzarticle.edu.ui.screens.HomeScreen
import online.uzarticle.edu.ui.screens.MediaDetailScreen
import online.uzarticle.edu.ui.screens.MediaScreen
import online.uzarticle.edu.ui.screens.PublicProfileScreen
import online.uzarticle.edu.ui.screens.EditProfileScreen
import online.uzarticle.edu.ui.screens.WalletScreen
import online.uzarticle.edu.ui.screens.LeaderboardScreen
import online.uzarticle.edu.ui.screens.WheelScreen
import online.uzarticle.edu.ui.screens.WritingScreen
import online.uzarticle.edu.ui.screens.VocabularyScreen
import online.uzarticle.edu.ui.screens.PdfLibraryScreen
import online.uzarticle.edu.ui.screens.OfflineGamesScreen
import online.uzarticle.edu.ui.screens.WordChainArenaScreen
import online.uzarticle.edu.ui.screens.PremiumHubScreen
import online.uzarticle.edu.ui.screens.QuoteReelScreen
import online.uzarticle.edu.ui.screens.FocusChallengeScreen
import online.uzarticle.edu.ui.screens.InAppBrowserScreen
import online.uzarticle.edu.ui.screens.SubtitleStudioScreen
import online.uzarticle.edu.ui.screens.WritingCheckScreen
import online.uzarticle.edu.ui.screens.SavedScreen
import online.uzarticle.edu.ui.screens.SettingsScreen
import online.uzarticle.edu.ui.screens.SpeakingTinyAsrScreen
import online.uzarticle.edu.ui.theme.ArticleEduTheme
import online.uzarticle.edu.ui.theme.ThemeMode

private enum class Tab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    ARTICLES("Articles", Icons.Rounded.Article, Icons.Outlined.Article),
    MEDIA("Media", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
    CHAT("Chat", Icons.Rounded.Forum, Icons.Outlined.Forum),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

class MainActivity : FragmentActivity() {
    private var authEpoch = mutableStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (OAuthHelper.handleAuthIntent(this, intent)) {
            authEpoch.value += 1
            Toast.makeText(this, "Signed in successfully", Toast.LENGTH_SHORT).show()
            ArticleApi.verifyToken(this, onResult = {}, onError = {})
        }
    }

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    private fun requestRuntimePermissionsIfNeeded() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.RECORD_AUDIO)
        }
        if (needed.isNotEmpty()) {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestRuntimePermissionsIfNeeded()
        if (OAuthHelper.handleAuthIntent(this, intent)) {
            authEpoch.value += 1
            ArticleApi.verifyToken(this, onResult = {}, onError = {})
        }
        val bm = BiometricManager.from(this)
        val bioAvailable = bm.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ) == BiometricManager.BIOMETRIC_SUCCESS
        val needLock = bioAvailable && UserStore.isBiometricEnabled(this)

        setContent {
            var unlocked by remember { mutableStateOf(!needLock) }
            var showBootSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(900)
                showBootSplash = false
            }
            LaunchedEffect(Unit) {
                if (needLock) {
                    val prompt = BiometricPrompt(
                        this@MainActivity,
                        ContextCompat.getMainExecutor(this@MainActivity),
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                unlocked = true
                            }
                            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                finish()
                            }
                        }
                    )
                    val info = BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Unlock Article Edu")
                        .setSubtitle("Verify your identity to continue")
                        .setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL
                        )
                        .build()
                    prompt.authenticate(info)
                }
            }
            if (unlocked) {
                var onboardingDone by remember { mutableStateOf(UserStore.hasSeenOnboarding(this@MainActivity)) }
                val signedIn = authEpoch.value >= 0 && UserStore.getToken(this@MainActivity).isNotBlank()
                if (!onboardingDone) {
                    ArticleEduTheme {
                        OnboardingScreen(onFinish = {
                            UserStore.setSeenOnboarding(this@MainActivity)
                            onboardingDone = true
                        })
                    }
                } else if (signedIn) {
                    ArticleEduApp(
                        biometricAvailable = bioAvailable,
                        onSignedOut = { authEpoch.value += 1 }
                    )
                } else {
                    ArticleEduTheme {
                        AuthGateScreen(onAuthenticated = { authEpoch.value += 1 })
                    }
                }
            } else {
                ArticleEduTheme {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Locked", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            AnimatedVisibility(
                visible = showBootSplash,
                exit = fadeOut(animationSpec = tween(260))
            ) {
                ArticleEduTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.article_logo),
                                contentDescription = "Article Edu",
                                modifier = Modifier.size(88.dp)
                            )
                            Text(
                                text = "Article Edu",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        // Subtle 'from Meta'-style footer
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 28.dp)
                                .alpha(0.72f),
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
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleEduApp(biometricAvailable: Boolean, onSignedOut: () -> Unit) {
    val context = LocalContext.current
    var themeMode by remember {
        mutableStateOf(
            runCatching { ThemeMode.valueOf(UserStore.getThemeMode(context)) }
                .getOrDefault(ThemeMode.SYSTEM)
        )
    }
    var currentTab by remember { mutableStateOf(Tab.HOME) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    var articles by remember { mutableStateOf<List<ArticleItem>>(emptyList()) }
    var media by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var openedArticle by remember { mutableStateOf<ArticleItem?>(null) }
    var openedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var openedChatRoom by remember { mutableStateOf<ChatRoom?>(null) }
    var showDataStorage by remember { mutableStateOf(false) }
    var showSpeaking by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }
    var showGrammar by remember { mutableStateOf(false) }
    var showListening by remember { mutableStateOf(false) }
    var showCards by remember { mutableStateOf(false) }
    var openedProfileAuthor by remember { mutableStateOf<String?>(null) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var showWheel by remember { mutableStateOf(false) }
    var showWriting by remember { mutableStateOf(false) }
    var showWritingCheck by remember { mutableStateOf(false) }
    var showVocabulary by remember { mutableStateOf(false) }
    var showPdfLibrary by remember { mutableStateOf(false) }
    var showSubtitleStudio by remember { mutableStateOf(false) }
    var showOfflineGames by remember { mutableStateOf(false) }
    var showWordChain by remember { mutableStateOf(false) }
    var wordChainJoinCode by remember { mutableStateOf("") }
    var showPremium by remember { mutableStateOf(false) }
    var showQuoteReel by remember { mutableStateOf(false) }
    var showFocusChallenge by remember { mutableStateOf(false) }
    var inAppBrowserUrl by remember { mutableStateOf<String?>(null) }
    var quoteReelQuote by remember { mutableStateOf("Consistency beats intensity every single day. Small reading habits compound into mastery.") }
    var quoteReelSource by remember { mutableStateOf("Article Edu · Daily Reading") }
    var showLearnHub by remember { mutableStateOf(false) }
    var showSecurityDevices by remember { mutableStateOf(false) }
    var remoteConfig by remember { mutableStateOf(RemoteAppConfig()) }
    var updateDialog by remember { mutableStateOf<AppUpdateInfo?>(null) }

    fun loadAll() {
        loading = true
        errorMsg = null
        ArticleApi.fetchParsedArticles(
            context = context,
            onResult = { items, _ -> articles = items; loading = false },
            onError = { msg -> errorMsg = msg; loading = false }
        )
        ArticleApi.fetchParsedMedia(
            context = context,
            onResult = { items, _ -> media = items },
            onError = { _ -> }
        )
    }

    fun checkUpdates(manual: Boolean) {
        ArticleApi.fetchJson(
            context = context,
            path = "/v1/app-config",
            onResult = { json, fromCache ->
                if (fromCache) return@fetchJson
                val cfg = ArticleApi.parseRemoteConfig(json)
                remoteConfig = cfg
                val upd = cfg.update
                if (upd != null && upd.latestCode > BuildConfig.VERSION_CODE) {
                    updateDialog = upd
                } else if (manual) {
                    Toast.makeText(context, "Up to date (v${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                }
            },
            onError = { msg ->
                if (manual) Toast.makeText(context, "Update check failed: $msg", Toast.LENGTH_SHORT).show()
            }
        )
    }

    LaunchedEffect(Unit) {
        val data = (context as? android.app.Activity)?.intent?.data
        val rawPath = data?.path.orEmpty()
        val invite = when {
            data?.scheme == "https" && data.host == "go.uzarticle.online" && rawPath.startsWith("/w/") ->
                rawPath.removePrefix("/w/").trim('/').uppercase()
            data?.scheme == "articleedu" && data.host == "w" ->
                rawPath.trim('/').uppercase()
            else -> ""
        }
        if (invite.length in 4..10) {
            wordChainJoinCode = invite
            showWordChain = true
        }
    }

    LaunchedEffect(Unit) {
        loadAll()
        checkUpdates(false)
    }

    val showDetail = openedArticle != null || openedMedia != null || openedChatRoom != null || showDataStorage || showSpeaking || showSaved || showGrammar || showListening || showCards || openedProfileAuthor != null || showEditProfile || showWallet || showLeaderboard || showWheel || showWriting || showWritingCheck || showVocabulary || showPdfLibrary || showSubtitleStudio || showOfflineGames || showWordChain || showPremium || showQuoteReel || showFocusChallenge || inAppBrowserUrl != null || showLearnHub || showSecurityDevices
    BackHandler(enabled = showDetail) {
        openedArticle = null
        openedMedia = null
        openedChatRoom = null
        showDataStorage = false
        showSpeaking = false
        showSaved = false
        showGrammar = false
        showListening = false
        showCards = false
        openedProfileAuthor = null
        showEditProfile = false
        showWallet = false
        showLeaderboard = false
        showWheel = false
        showWriting = false
        showWritingCheck = false
        showVocabulary = false
        showPdfLibrary = false
        showSubtitleStudio = false
        showOfflineGames = false
        showWordChain = false
        wordChainJoinCode = ""
        showPremium = false
        showLearnHub = false
        showSecurityDevices = false
    }

    ArticleEduTheme(mode = themeMode) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !showDetail,
            drawerContent = {
                AppDrawerContent(
                    isDarkMode = themeMode == ThemeMode.DARK,
                    onToggleDarkMode = {
                        val nextMode = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                        themeMode = nextMode
                        UserStore.setThemeMode(context, nextMode.name)
                    },
                    pdfEnabled = remoteConfig.flags.pdfEnabled,
                    walletEnabled = remoteConfig.flags.walletEnabled,
                    onOpenEditProfile = { drawerScope.launch { drawerState.close() }; showEditProfile = true },
                    onOpenGrammar = { drawerScope.launch { drawerState.close() }; showGrammar = true },
                    onOpenListening = { drawerScope.launch { drawerState.close() }; showListening = true },
                    onOpenVocabulary = { drawerScope.launch { drawerState.close() }; showVocabulary = true },
                    onOpenCards = { drawerScope.launch { drawerState.close() }; showCards = true },
                    onOpenWriting = { drawerScope.launch { drawerState.close() }; showWriting = true },
                    onOpenWritingCheck = { drawerScope.launch { drawerState.close() }; showWritingCheck = true },
                    onOpenSpeaking = { drawerScope.launch { drawerState.close() }; showSpeaking = true },
                    onOpenPdfLibrary = { drawerScope.launch { drawerState.close() }; showPdfLibrary = true },
                    onOpenSubtitleStudio = { drawerScope.launch { drawerState.close() }; showSubtitleStudio = true },
                    onOpenOfflineGames = { drawerScope.launch { drawerState.close() }; showOfflineGames = true },
                    onOpenWordChain = { drawerScope.launch { drawerState.close() }; wordChainJoinCode = ""; showWordChain = true },
                    onOpenPremium = { drawerScope.launch { drawerState.close() }; showPremium = true },
                    onOpenQuoteReel = { drawerScope.launch { drawerState.close() }; showQuoteReel = true },
                    onOpenFocusChallenge = { drawerScope.launch { drawerState.close() }; showFocusChallenge = true },
                    onOpenSaved = { drawerScope.launch { drawerState.close() }; showSaved = true },
                    onOpenWallet = { drawerScope.launch { drawerState.close() }; showWallet = true },
                    onOpenLeaderboard = { drawerScope.launch { drawerState.close() }; showLeaderboard = true },
                    onOpenWheel = { drawerScope.launch { drawerState.close() }; showWheel = true },
                    onOpenSecurityDevices = { drawerScope.launch { drawerState.close() }; showSecurityDevices = true },
                    onOpenDataStorage = { drawerScope.launch { drawerState.close() }; showDataStorage = true },
                    onOpenSettings = { drawerScope.launch { drawerState.close() }; currentTab = Tab.SETTINGS }
                )
            }
        ) {
        Scaffold(
            topBar = {
                if (!showDetail) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { drawerScope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.article_logo),
                                    contentDescription = "Article Edu",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = when (currentTab) {
                                        Tab.HOME -> "Article Edu"
                                        else -> currentTab.label
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            },
            bottomBar = {
                if (!showDetail) {
                    val isNavDark = themeMode == ThemeMode.DARK
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeMedia = GlobalAudioPlayer.currentMedia
                        if (activeMedia != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .floatingGlassPill(
                                        shape = RoundedCornerShape(22.dp),
                                        dark = isNavDark,
                                        elevation = 4.dp
                                    )
                                    .clickable { openedMedia = activeMedia }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.article_logo),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeMedia.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (GlobalAudioPlayer.isPlaying) "Playing • Tap to open" else "Paused",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { GlobalAudioPlayer.togglePlayPause() }) {
                                    Icon(
                                        imageVector = if (GlobalAudioPlayer.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = BrandBlue
                                    )
                                }
                                IconButton(onClick = { GlobalAudioPlayer.stop() }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                                }
                            }
                        }
                        val tabs = remember { listOf(Tab.HOME, Tab.ARTICLES, Tab.CHAT, Tab.SETTINGS) }
                        val selectedIdx = tabs.indexOf(currentTab).coerceAtLeast(0)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(66.dp)
                                .floatingGlassPill(
                                    shape = RoundedCornerShape(30.dp),
                                    dark = isNavDark,
                                    elevation = 4.dp
                                )
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            val tabWidth = maxWidth / tabs.size
                            val indicatorX by animateDpAsState(
                                targetValue = tabWidth * selectedIdx,
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                                label = "navPillX"
                            )
                            val pillShape = RoundedCornerShape(24.dp)
                            val pillFill = if (isNavDark) {
                                Brush.verticalGradient(
                                    listOf(
                                        BrandBlue.copy(alpha = 0.24f),
                                        BrandBlue.copy(alpha = 0.13f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        BrandBlue.copy(alpha = 0.18f),
                                        BrandBlue.copy(alpha = 0.10f)
                                    )
                                )
                            }
                            // Gliding liquid-glass capsule behind active tab
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorX)
                                    .width(tabWidth)
                                    .fillMaxHeight()
                                    .clip(pillShape)
                                    .background(pillFill, pillShape)
                            )
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentTab == tab
                                    val tint by animateColorAsState(
                                        targetValue = if (selected) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(180),
                                        label = "navTint"
                                    )
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (selected) 1.12f else 1f,
                                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
                                        label = "navScale"
                                    )
                                    val interaction = remember { MutableInteractionSource() }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(pillShape)
                                            .clickable(
                                                interactionSource = interaction,
                                                indication = null
                                            ) { currentTab = tab },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = tint,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = tint,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                val detailKey = when {
                    openedArticle != null -> "article:${openedArticle!!.id}"
                    openedMedia != null -> "media:${openedMedia!!.id}"
                    openedChatRoom != null -> "chat:${openedChatRoom!!.id}"
                    showDataStorage -> "storage"
                    showSpeaking -> "speaking"
                    showSaved -> "saved"
                    showGrammar -> "grammar"
                    showListening -> "listening"
                    showCards -> "cards"
                    openedProfileAuthor != null -> "profile:${openedProfileAuthor}"
                    showEditProfile -> "edit_profile"
                    showWallet -> "wallet"
                    showLeaderboard -> "leaderboard"
                    showWheel -> "wheel"
                    showWriting -> "writing"
                    showWritingCheck -> "writing_check"
                    showVocabulary -> "vocabulary"
                    showPdfLibrary -> "pdf_library"
                    showSubtitleStudio -> "subtitle_studio"
                    showOfflineGames -> "offline_games"
                    showWordChain -> "word_chain"
                    showPremium -> "premium"
                    inAppBrowserUrl != null -> "in_app_browser"
        showFocusChallenge -> "focus_challenge"
        showQuoteReel -> "quote_reel"
                    showLearnHub -> "learn_hub"
                    showSecurityDevices -> "security_devices"
                    else -> "tabs"
                }
                AnimatedContent(
                    targetState = detailKey,
                    transitionSpec = {
                        if (targetState != "tabs") {
                            (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(180)))
                        } else {
                            (slideInHorizontally(tween(220)) { -it / 6 } + fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(180)))
                        }
                    },
                    label = "detailNav"
                ) { key ->
                    when {
                        key.startsWith("article:") && openedArticle != null ->
                            ArticleReaderScreen(
                                article = openedArticle!!,
                                onOpenQuoteReel = { q, src ->
                                    quoteReelQuote = q
                                    quoteReelSource = src.ifBlank { "Article Edu" }
                                    showQuoteReel = true
                                },
                                onBack = { openedArticle = null }
                            )
                        key.startsWith("media:") && openedMedia != null ->
                            MediaDetailScreen(
                                item = openedMedia!!,
                                allMedia = media,
                                onSelectMedia = { openedMedia = it },
                                onOpenProfile = { openedMedia = null; openedProfileAuthor = it },
                                onBack = { openedMedia = null }
                            )
                        key.startsWith("chat:") && openedChatRoom != null ->
                            ChatScreen(openedRoom = openedChatRoom, onOpenRoom = { openedChatRoom = it }, onCloseRoom = { openedChatRoom = null }, onOpenProfile = { openedChatRoom = null; openedProfileAuthor = it })
                        key == "storage" ->
                            DataStorageScreen(onBack = { showDataStorage = false }, onCacheCleared = { loadAll() })
                        key == "speaking" ->
                            SpeakingTinyAsrScreen(onBack = { showSpeaking = false })
                        key == "grammar" -> GrammarScreen(onBack = { showGrammar = false })
                        key == "listening" -> ListeningScreen(onBack = { showListening = false })
                        key == "cards" -> FlashcardsScreen(onBack = { showCards = false })
                        key == "edit_profile" -> EditProfileScreen(onBack = { showEditProfile = false }, onSaved = { showEditProfile = false })
                        key == "wallet" -> WalletScreen(onBack = { showWallet = false })
                        key == "leaderboard" -> LeaderboardScreen(onBack = { showLeaderboard = false })
                        key == "wheel" -> WheelScreen(onBack = { showWheel = false })
                        key == "writing" -> WritingScreen(onBack = { showWriting = false })
                        key == "writing_check" -> WritingCheckScreen(onBack = { showWritingCheck = false })
                        key == "vocabulary" -> VocabularyScreen(onBack = { showVocabulary = false })
                        key == "pdf_library" -> PdfLibraryScreen(onBack = { showPdfLibrary = false })
                        key == "subtitle_studio" -> SubtitleStudioScreen(onBack = { showSubtitleStudio = false })
                        key == "offline_games" -> OfflineGamesScreen(onBack = { showOfflineGames = false })
                        key == "word_chain" -> WordChainArenaScreen(initialRoomCode = wordChainJoinCode, onBack = { showWordChain = false; wordChainJoinCode = "" })
                        key == "in_app_browser" -> InAppBrowserScreen(initialUrl = inAppBrowserUrl ?: "https://uzarticle.online", onBack = { inAppBrowserUrl = null })
                        key == "focus_challenge" -> FocusChallengeScreen(onBack = { showFocusChallenge = false }, onOpenPlus = { showFocusChallenge = false; showPremium = true })
                        key == "quote_reel" -> QuoteReelScreen(initialQuote = quoteReelQuote, initialSource = quoteReelSource, onBack = { showQuoteReel = false }, onOpenPlus = { showQuoteReel = false; showPremium = true })
                        key == "premium" -> PremiumHubScreen(onBack = { showPremium = false })
                        key == "security_devices" -> SecurityDevicesScreen(
                            onBack = { showSecurityDevices = false },
                            onAccountDeleted = { showSecurityDevices = false; onSignedOut() }
                        )
                        key == "learn_hub" -> LearnHubScreen(
                            pdfEnabled = remoteConfig.flags.pdfEnabled,
                            walletEnabled = remoteConfig.flags.walletEnabled,
                            onBack = { showLearnHub = false },
                            onOpenGrammar = { showLearnHub = false; showGrammar = true },
                            onOpenListening = { showLearnHub = false; showListening = true },
                            onOpenVocabulary = { showLearnHub = false; showVocabulary = true },
                            onOpenCards = { showLearnHub = false; showCards = true },
                            onOpenWriting = { showLearnHub = false; showWriting = true },
                            onOpenSpeaking = { showLearnHub = false; showSpeaking = true },
                            onOpenPdfLibrary = { showLearnHub = false; showPdfLibrary = true },
                            onOpenSaved = { showLearnHub = false; showSaved = true },
                            onOpenLeaderboard = { showLearnHub = false; showLeaderboard = true },
                            onOpenWheel = { showLearnHub = false; showWheel = true }
                        )
                        key.startsWith("profile:") && openedProfileAuthor != null ->
                            PublicProfileScreen(
                                authorName = openedProfileAuthor!!,
                                allMedia = media,
                                onOpenMedia = { openedProfileAuthor = null; openedMedia = it },
                                onBack = { openedProfileAuthor = null }
                            )
                        key == "saved" ->
                            SavedScreen(
                                articles = articles,
                                media = media,
                                onOpenArticle = { showSaved = false; openedArticle = it },
                                onOpenMedia = { showSaved = false; openedMedia = it },
                                onBack = { showSaved = false }
                            )
                        else -> when (currentTab) {
                                Tab.HOME -> HomeScreen(
                                    articles = articles,
                                    media = media,
                                    trafficText = remember(loading, articles.size, media.size) { ArticleApi.formatBytes(ArticleApi.getUidTrafficBytes()) },
                                    isLoading = loading,
                                    error = errorMsg,
                                    onOpenArticle = { openedArticle = it },
                                    onOpenMedia = { openedMedia = it },
                                    onOpenSpeaking = { showSpeaking = true },
                                    onOpenDataStorage = { showDataStorage = true },
                                    onOpenSaved = { showSaved = true },
                                    onOpenGrammar = { showGrammar = true },
                                    onOpenListening = { showListening = true },
                                    onOpenCards = { showCards = true },
                                    onOpenProfile = { openedProfileAuthor = it },
                                    onOpenLearnHub = { showLearnHub = true },
                                    announcementTitle = remoteConfig.announcement.title,
                                    announcementBody = remoteConfig.announcement.body,
                                    announcementEnabled = remoteConfig.announcement.enabled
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
                                    onOpenMedia = { openedMedia = it },
                                    onOpenProfile = { openedProfileAuthor = it }
                                )
                                Tab.CHAT -> ChatScreen(openedRoom = openedChatRoom, onOpenRoom = { openedChatRoom = it }, onCloseRoom = { openedChatRoom = null }, onOpenProfile = { openedChatRoom = null; openedProfileAuthor = it })
                                Tab.SETTINGS -> SettingsScreen(
                                    themeMode = themeMode,
                                    onThemeChange = { themeMode = it; UserStore.setThemeMode(context, it.name) },
                                    onCheckUpdates = { checkUpdates(true) },
                                    onOpenDataStorage = { showDataStorage = true },
                                    onOpenSaved = { showSaved = true },
                                    onOpenSpeaking = { showSpeaking = true },
                                    onOpenGrammar = { showGrammar = true },
                                    onOpenListening = { showListening = true },
                                    onOpenCards = { showCards = true },
                                    onOpenProfile = { openedProfileAuthor = it },
                                    onOpenEditProfile = { showEditProfile = true },
                                    onOpenWallet = { showWallet = true },
                                    onOpenLeaderboard = { showLeaderboard = true },
                                    onOpenWheel = { showWheel = true },
                                    onOpenWriting = { showWriting = true },
                                    onOpenVocabulary = { showVocabulary = true },
                                    onOpenPdfLibrary = { showPdfLibrary = true },
                                    onOpenLearnHub = { showLearnHub = true },
                                    onOpenSecurityDevices = { showSecurityDevices = true },
                                    biometricAvailable = biometricAvailable,
                                    onSignedOut = onSignedOut
                                )
                            }
                    }
                }
            }
        }
        }

        val upd = updateDialog
        if (upd != null) {
            var dlProgress by remember(upd.latestCode) { mutableStateOf<Int?>(null) }
            var dlError by remember(upd.latestCode) { mutableStateOf<String?>(null) }
            AlertDialog(
                onDismissRequest = { if (dlProgress == null) updateDialog = null },
                title = { Text("Update available (v${upd.latestName})") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(upd.notes)
                        if (dlProgress != null) {
                            Text("Downloading update: ${dlProgress}%", fontWeight = FontWeight.SemiBold)
                        }
                        if (dlError != null) {
                            Text(dlError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = dlProgress == null,
                        onClick = {
                            dlError = null
                            dlProgress = 0
                            AppUpdater.downloadAndInstall(
                                context = context,
                                apkUrl = upd.apkUrl,
                                expectedSha256 = upd.sha256,
                                onProgress = { pct -> dlProgress = pct },
                                onError = { err -> dlProgress = null; dlError = err },
                                onReady = { dlProgress = null; updateDialog = null }
                            )
                        }
                    ) { Text(if (dlProgress != null) "${dlProgress}%" else "Update Now") }
                },
                dismissButton = {
                    TextButton(enabled = dlProgress == null, onClick = { updateDialog = null }) { Text("Later") }
                }
            )
        }
    }
}
