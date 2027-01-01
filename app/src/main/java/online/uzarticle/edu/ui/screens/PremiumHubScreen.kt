package online.uzarticle.edu.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import online.uzarticle.edu.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.AnimatedStatusBadge
import online.uzarticle.edu.ui.components.AppearanceCatalog
import online.uzarticle.edu.ui.components.AppearanceStore
import online.uzarticle.edu.ui.components.ProfilePatternBackground
import online.uzarticle.edu.ui.theme.BrandBlue

private data class PlusPerk(
    val id: String,
    val title: String,
    val subtitle: String,
    val detail: String,
    val status: String, // "LIVE" | "SOON"
    val icon: ImageVector,
    val gradient: List<Color>
)

private val PLUS_PERKS = listOf(
    PlusPerk(
        id = "colors",
        title = "Profile Colors & Patterns",
        subtitle = "Customize your profile header with 6 gradients and 5 geometric patterns.",
        detail = "Stand out with Ocean, Violet, Emerald, Sunset, Midnight, or Gold backgrounds paired with Stars, Waves, Dots, or Diamonds.",
        status = "LIVE",
        icon = Icons.Rounded.Palette,
        gradient = listOf(Color(0xFFF97316), Color(0xFFFB923C))
    ),
    PlusPerk(
        id = "status",
        title = "Animated Emoji Status",
        subtitle = "Show an expressive glowing icon beside your name with optional timers.",
        detail = "Tap the icon beside your name on your profile card to switch status instantly and set Forever, 1h, 4h, or 24h duration.",
        status = "LIVE",
        icon = Icons.Rounded.Mood,
        gradient = listOf(Color(0xFFEF4444), Color(0xFFF43F5E))
    ),
    PlusPerk(
        id = "custom_emoji",
        title = "Chat Custom Emojis",
        subtitle = "Send 32+ custom vector emojis across 4 packs right inside messages.",
        detail = "Open the smile button in any chat to pick from Plus, Study, Mood, and Social packs. Zero raw codes inside the message box.",
        status = "LIVE",
        icon = Icons.Rounded.EmojiEmotions,
        gradient = listOf(Color(0xFFEC4899), Color(0xFFF472B6))
    ),
    PlusPerk(
        id = "emoji_studio",
        title = "Emoji Studio & Custom Packs",
        subtitle = "Create square 1:1 emojis from images, GIFs, or short clips up to 10s.",
        detail = "Build your own personal emoji packs in Emoji Studio and use them immediately as your profile status badge.",
        status = "LIVE",
        icon = Icons.Rounded.Brush,
        gradient = listOf(Color(0xFFA855F7), Color(0xFFC084FC))
    ),
    PlusPerk(
        id = "badge",
        title = "Plus Profile Badge",
        subtitle = "A distinct star emblem recognizing your Article Edu Plus membership.",
        detail = "Your exclusive Plus emblem appears alongside your name to highlight supporters of the platform.",
        status = "LIVE",
        icon = Icons.Rounded.WorkspacePremium,
        gradient = listOf(Color(0xFF7C3AED), Color(0xFF8B5CF6))
    ),
    PlusPerk(
        id = "quote_cards",
        title = "Quote-Card Themes",
        subtitle = "Extra editorial, dark glass, and gradient frames for shared quotes.",
        detail = "Highlight lines in any article and export stunning styled Quote-Cards tailored to your reading mood.",
        status = "LIVE",
        icon = Icons.Rounded.Style,
        gradient = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
    ),
    PlusPerk(
        id = "chat_themes",
        title = "Custom Chat Wallpapers",
        subtitle = "Personalize chat backgrounds and message bubble accents.",
        detail = "Apply custom color gradients and subtle patterns to your favorite direct messages and study rooms.",
        status = "LIVE",
        icon = Icons.Rounded.ChatBubble,
        gradient = listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
    ),
    PlusPerk(
        id = "app_themes",
        title = "Exclusive App Themes",
        subtitle = "Midnight, Sepia, and Emerald frosted glass palettes.",
        detail = "Go beyond Day and Night modes with curated reading-friendly color themes across the whole app.",
        status = "LIVE",
        icon = Icons.Rounded.ColorLens,
        gradient = listOf(Color(0xFF14B8A6), Color(0xFF2DD4BF))
    ),
    PlusPerk(
        id = "cloud_sync",
        title = "Cloud Pack Sync",
        subtitle = "Automatic sync for custom emoji packs across your devices.",
        detail = "Every custom square emoji you create automatically backs up and stays ready wherever you sign in.",
        status = "LIVE",
        icon = Icons.Rounded.CloudSync,
        gradient = listOf(Color(0xFF10B981), Color(0xFF34D399))
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumHubScreen(
    onBack: () -> Unit,
    onAppearanceUpdated: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPremium = remember { UserStore.isPremium(context) }
    val displayName = remember { UserStore.getDisplayName(context).ifBlank { "Article Learner" } }
    val username = remember { UserStore.getUsername(context) }
    val avatarUrl = remember { UserStore.getAvatarUrl(context) }
    val handleText = if (username.isNotBlank()) "@$username" else "@learner"
    val initialChar = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"

    var selectedTheme by remember { mutableStateOf(AppearanceStore.getTheme(context)) }
    var selectedPattern by remember { mutableStateOf(AppearanceStore.getPattern(context)) }
    var selectedBadge by remember { mutableStateOf(AppearanceStore.getBadge(context)) }
    var selectedPalette by remember { mutableStateOf(AppearanceStore.getAppPalette(context)) }
    var selectedWallpaper by remember { mutableStateOf(AppearanceStore.getChatWallpaper(context)) }
    var selectedQuoteTheme by remember { mutableStateOf(AppearanceStore.getQuoteTheme(context)) }
    var saving by remember { mutableStateOf(false) }
    var previewPerk by remember { mutableStateOf<PlusPerk?>(null) }

    val activePreset = AppearanceCatalog.themeById(selectedTheme)
    val infinite = rememberInfiniteTransition(label = "plus_star_hero")
    val starPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    var isDraggingStar by remember { mutableStateOf(false) }
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }
    var burstTrigger by remember { mutableIntStateOf(0) }
    val burstProgress = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    val rotX by animateFloatAsState(
        targetValue = if (isDraggingStar) targetRotX else 0f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
        label = "star_rot_x"
    )
    val rotY by animateFloatAsState(
        targetValue = if (isDraggingStar) targetRotY else 0f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
        label = "star_rot_y"
    )
    val starScale by animateFloatAsState(
        targetValue = if (isDraggingStar) 1.09f else starPulse,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        label = "star_drag_scale"
    )

    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing))
        }
    }

    Scaffold(
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            if (!isPremium) {
                                runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://t.me/idiscoverycreator"))) }.onFailure { Toast.makeText(context, "Contact @idiscoverycreator to activate Plus.", Toast.LENGTH_SHORT).show() }
                                return@Button
                            }
                            if (saving) return@Button
                            saving = true
                            AppearanceStore.save(context, selectedTheme, selectedPattern, selectedBadge)
                            onAppearanceUpdated()
                            ArticleApi.updateAppearance(
                                context = context,
                                theme = selectedTheme,
                                pattern = selectedPattern,
                                badge = selectedBadge,
                                onSuccess = {
                                    saving = false
                                    Toast.makeText(context, "Profile appearance saved.", Toast.LENGTH_SHORT).show()
                                },
                                onError = { msg ->
                                    saving = false
                                    Toast.makeText(context, "Saved on device. $msg", Toast.LENGTH_SHORT).show()
                                }
                            )
                        },
                        enabled = !saving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPremium) BrandBlue else Color(0xFF6366F1),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = if (isPremium) Icons.Rounded.Check else Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                saving -> "Saving..."
                                isPremium -> "Save & Apply Profile Style"
                                else -> "Coming Soon · Article Edu Plus"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isPremium) {
                            "Plus is active on this account"
                        } else {
                            "Core learning, reading, offline tools, and chats stay free."
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            // ── Starry Hero Header (Telegram Premium style) ───────────────
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF1E1B4B),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .padding(top = 12.dp, bottom = 22.dp, start = 16.dp, end = 16.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val pts = listOf(
                            0.12f to 0.22f, 0.24f to 0.65f, 0.36f to 0.18f,
                            0.50f to 0.10f, 0.66f to 0.20f, 0.78f to 0.58f,
                            0.89f to 0.24f, 0.18f to 0.44f, 0.84f to 0.40f
                        )
                        val pShiftX = -rotY * 0.45f
                        val pShiftY = rotX * 0.45f
                        pts.forEachIndexed { idx, (px, py) ->
                            val depth = if (idx % 2 == 0) 1.3f else 0.7f
                            drawCircle(
                                color = Color.White.copy(alpha = if (idx % 2 == 0) 0.44f else 0.22f),
                                radius = if (idx % 3 == 0) 4.5f else 2.6f,
                                center = Offset(
                                    size.width * px + pShiftX * depth,
                                    size.height * py + pShiftY * depth
                                )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.align(Alignment.CenterStart)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isPremium) Color(0xFF10B981).copy(alpha = 0.22f)
                                        else Color(0xFFF59E0B).copy(alpha = 0.22f)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isPremium) "ACTIVE" else "PLUS",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isPremium) Color(0xFF34D399) else Color(0xFFFBBF24)
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(152.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        burstTrigger++
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = {
                                            isDraggingStar = true
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        onDragEnd = {
                                            isDraggingStar = false
                                            targetRotX = 0f
                                            targetRotY = 0f
                                        },
                                        onDragCancel = {
                                            isDraggingStar = false
                                            targetRotX = 0f
                                            targetRotY = 0f
                                        }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        targetRotY = (targetRotY + dragAmount.x * 0.36f).coerceIn(-30f, 30f)
                                        targetRotX = (targetRotX - dragAmount.y * 0.36f).coerceIn(-30f, 30f)
                                    }
                                }
                        ) {
                            // Ambient glowing aura shifted subtly for parallax depth
                            Box(
                                modifier = Modifier
                                    .size(126.dp)
                                    .graphicsLayer {
                                        scaleX = starScale * 1.06f
                                        scaleY = starScale * 1.06f
                                        translationX = rotY * 0.5f
                                        translationY = -rotX * 0.5f
                                    }
                                    .alpha(glowAlpha)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color(0xFF38BDF8).copy(alpha = 0.55f),
                                                Color(0xFFA855F7).copy(alpha = 0.45f),
                                                Color.Transparent
                                            )
                                        ),
                                        CircleShape
                                    )
                            )

                            // Tap sparkle burst particles
                            val bp = burstProgress.value
                            if (bp > 0.01f && bp < 0.99f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val maxR = size.minDimension * 0.54f
                                    val count = 12
                                    val colors = listOf(
                                        Color(0xFF38BDF8),
                                        Color(0xFFA855F7),
                                        Color(0xFFEC4899),
                                        Color(0xFFFDE047)
                                    )
                                    for (i in 0 until count) {
                                        val angle = (2.0 * PI * i / count) + (if (i % 2 == 0) 0.0 else 0.14)
                                        val dist = maxR * (0.28f + 0.72f * bp)
                                        val px = cx + (cos(angle) * dist).toFloat()
                                        val py = cy + (sin(angle) * dist).toFloat()
                                        val radius = (1f - bp) * (if (i % 2 == 0) 8f else 5f)
                                        drawCircle(
                                            color = colors[i % colors.size].copy(alpha = (1f - bp).coerceIn(0f, 1f)),
                                            radius = radius,
                                            center = Offset(px, py)
                                        )
                                    }
                                }
                            }

                            // 3D Crystal Star emblem rotating in place under the finger
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(128.dp)
                                    .graphicsLayer {
                                        rotationX = rotX
                                        rotationY = rotY
                                        cameraDistance = 14f * density
                                        scaleX = starScale
                                        scaleY = starScale
                                    }
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.plus_star_3d),
                                    contentDescription = "Article Edu Plus 3D Star",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Specular glass glare reacting to tilt angle
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val glareCenter = Offset(
                                        x = size.width * (0.5f + (rotY / 58f)),
                                        y = size.height * (0.42f - (rotX / 58f))
                                    )
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (isDraggingStar) 0.36f else 0.16f),
                                                Color.Transparent
                                            ),
                                            center = glareCenter,
                                            radius = size.minDimension * 0.48f
                                        ),
                                        radius = size.minDimension * 0.42f,
                                        center = glareCenter
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Article Edu Plus",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isPremium) {
                                "Thank you for supporting Article Edu. Customize your profile and explore every Plus feature below."
                            } else {
                                "Open for everyone to preview. Explore every personalization feature coming to Article Edu Plus."
                            },
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // ── Rainbow Perk List (Telegram Premium style) ────────────────
            item(key = "perks_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column {
                        PLUS_PERKS.forEachIndexed { idx, perk ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { previewPerk = perk }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(Brush.linearGradient(perk.gradient)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = perk.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = perk.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (perk.status == "SOON") {
                                            Text(
                                                text = "SOON",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFD97706),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = perk.subtitle,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (idx < PLUS_PERKS.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 64.dp, end = 14.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }

            // ── Live Profile Preview & Customizer ─────────────────────────
            item(key = "live_customizer_hdr") {
                Text(
                    text = "LIVE PROFILE PREVIEW",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            item(key = "preview") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    ProfilePatternBackground(
                        themeId = selectedTheme,
                        patternId = selectedPattern,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F172A).copy(alpha = 0.55f))
                                .border(2.5.dp, Color.White, CircleShape),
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
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            AnimatedStatusBadge(
                                badgeId = selectedBadge,
                                size = 18.dp,
                                withHalo = true
                            )
                        }
                        Text(
                            text = handleText,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.5.sp
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }

            item(key = "colors_picker") {
                SectionCard(
                    title = "Profile Color",
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppearanceCatalog.themes.forEach { preset ->
                            val isSelected = selectedTheme == preset.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { selectedTheme = preset.id }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(preset.colors))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.35f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(preset.label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }

            item(key = "patterns_picker") {
                SectionCard(
                    title = "Background Pattern",
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppearanceCatalog.patterns.forEach { pat ->
                            val isSelected = selectedPattern == pat.id
                            Box(
                                modifier = Modifier
                                    .width(84.dp)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) activePreset.accent else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedPattern = pat.id }
                            ) {
                                ProfilePatternBackground(
                                    themeId = selectedTheme,
                                    patternId = pat.id,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.32f))
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(pat.label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }

            item(key = "badges_picker") {
                SectionCard(
                    title = "Animated Status Icon",
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppearanceCatalog.badges.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { badge ->
                                    val isSelected = selectedBadge == badge.id
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { selectedBadge = badge.id },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) BrandBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, BrandBlue) else null
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (badge.icon != null) {
                                                AnimatedStatusBadge(badgeId = badge.id, size = 19.dp, withHalo = true)
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(27.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("-", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(badge.label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
            item(key = "studio_pickers") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Themes & Studio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "App Reading Palette",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("default", "Default", Color(0xFF2563EB)),
                                Triple("midnight", "Midnight", Color(0xFF0F172A)),
                                Triple("sepia", "Sepia", Color(0xFFB45309)),
                                Triple("emerald", "Emerald", Color(0xFF059669))
                            ).forEach { (id, label, swatch) ->
                                val active = selectedPalette == id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) swatch.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.clickable {
                                        selectedPalette = id
                                        AppearanceStore.saveAppPalette(context, id)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(swatch))
                                        Text(
                                            text = label,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) swatch else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Chat Wallpaper",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("default", "Clean", Color(0xFF64748B)),
                                Triple("aurora", "Aurora", Color(0xFF7C3AED)),
                                Triple("ocean", "Ocean", Color(0xFF0284C7)),
                                Triple("sunset", "Sunset", Color(0xFFDB2777))
                            ).forEach { (id, label, swatch) ->
                                val active = selectedWallpaper == id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) swatch.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.clickable {
                                        selectedWallpaper = id
                                        AppearanceStore.saveChatWallpaper(context, id)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(swatch))
                                        Text(
                                            text = label,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) swatch else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Quote-Card Style",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("editorial", "Paper", Color(0xFF475569)),
                                Triple("obsidian", "Obsidian", Color(0xFF1E293B)),
                                Triple("royal", "Royal", Color(0xFF4F46E5)),
                                Triple("sage", "Sage", Color(0xFF0D9488))
                            ).forEach { (id, label, swatch) ->
                                val active = selectedQuoteTheme == id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) swatch.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.clickable {
                                        selectedQuoteTheme = id
                                        AppearanceStore.saveQuoteTheme(context, id)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(swatch))
                                        Text(
                                            text = label,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) swatch else MaterialTheme.colorScheme.onSurface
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

    // ── Tap-to-Preview Modal Sheet for any perk row ───────────────────────
    val perk = previewPerk
    if (perk != null) {
        ModalBottomSheet(
            onDismissRequest = { previewPerk = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(perk.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(perk.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(perk.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (perk.status == "LIVE") Color(0xFF10B981).copy(alpha = 0.16f)
                                else Color(0xFFF59E0B).copy(alpha = 0.16f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = perk.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (perk.status == "LIVE") Color(0xFF059669) else Color(0xFFD97706)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = perk.detail,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { previewPerk = null },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(
                        if (perk.status == "LIVE") Icons.Rounded.Check else Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (perk.status == "LIVE") "Got it" else "Coming Soon",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
