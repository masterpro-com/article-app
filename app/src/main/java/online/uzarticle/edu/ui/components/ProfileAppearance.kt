package online.uzarticle.edu.ui.components

import android.content.Context
import java.io.File
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

data class ProfileThemePreset(
    val id: String,
    val label: String,
    val colors: List<Color>,
    val accent: Color
)

data class ProfilePatternOption(
    val id: String,
    val label: String
)

data class StatusBadgeOption(
    val id: String,
    val label: String,
    val icon: ImageVector?,
    val tint: Color
)

object AppearanceCatalog {
    val themes = listOf(
        ProfileThemePreset(
            id = "ocean",
            label = "Ocean",
            colors = listOf(Color(0xFF1D4ED8), Color(0xFF0EA5E9), Color(0xFF06B6D4)),
            accent = Color(0xFF38BDF8)
        ),
        ProfileThemePreset(
            id = "violet",
            label = "Violet",
            colors = listOf(Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFFA855F7)),
            accent = Color(0xFFC084FC)
        ),
        ProfileThemePreset(
            id = "emerald",
            label = "Emerald",
            colors = listOf(Color(0xFF065F46), Color(0xFF059669), Color(0xFF10B981)),
            accent = Color(0xFF34D399)
        ),
        ProfileThemePreset(
            id = "sunset",
            label = "Sunset",
            colors = listOf(Color(0xFF9D174D), Color(0xFFE11D48), Color(0xFFF59E0B)),
            accent = Color(0xFFFBBF24)
        ),
        ProfileThemePreset(
            id = "midnight",
            label = "Midnight",
            colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155)),
            accent = Color(0xFF94A3B8)
        ),
        ProfileThemePreset(
            id = "gold",
            label = "Gold",
            colors = listOf(Color(0xFF78350F), Color(0xFFB45309), Color(0xFFD97706)),
            accent = Color(0xFFFDE047)
        )
    )

    val patterns = listOf(
        ProfilePatternOption("none", "Clean"),
        ProfilePatternOption("stars", "Stars"),
        ProfilePatternOption("waves", "Waves"),
        ProfilePatternOption("grid", "Dots"),
        ProfilePatternOption("diamonds", "Diamonds")
    )

    val badges = listOf(
        StatusBadgeOption("none", "None", null, Color.Gray),
        StatusBadgeOption("verified_star", "Star", Icons.Rounded.Star, Color(0xFFFBBF24)),
        StatusBadgeOption("diamond", "Diamond", Icons.Rounded.Diamond, Color(0xFF38BDF8)),
        StatusBadgeOption("bolt", "Bolt", Icons.Rounded.Bolt, Color(0xFFFACC15)),
        StatusBadgeOption("crown", "Crown", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B)),
        StatusBadgeOption("flame", "Flame", Icons.Rounded.LocalFireDepartment, Color(0xFFFB7185)),
        StatusBadgeOption("book", "Scholar", Icons.Rounded.MenuBook, Color(0xFF34D399)),
        StatusBadgeOption("spark", "Spark", Icons.Rounded.AutoAwesome, Color(0xFFC084FC)),
        StatusBadgeOption("shield", "Shield", Icons.Rounded.Shield, Color(0xFF60A5FA))
    )

    fun themeById(id: String): ProfileThemePreset =
        themes.firstOrNull { it.id == id } ?: themes.first()

    fun badgeById(id: String): StatusBadgeOption =
        badges.firstOrNull { it.id == id } ?: badges.first()
}

object AppearanceStore {
    private const val PREF = "article_edu_appearance"
    private const val KEY_THEME = "profile_theme"
    private const val KEY_PATTERN = "profile_pattern"
    private const val KEY_BADGE = "profile_badge"
    private const val KEY_APP_PALETTE = "app_palette"
    private const val KEY_CHAT_WALLPAPER = "chat_wallpaper"
    private const val KEY_QUOTE_THEME = "quote_theme"

    fun getTheme(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_THEME, "ocean") ?: "ocean"

    fun getPattern(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_PATTERN, "stars") ?: "stars"

    fun getBadge(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_BADGE, "verified_star") ?: "verified_star"

    fun getAppPalette(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_APP_PALETTE, "default") ?: "default"

    fun getChatWallpaper(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_CHAT_WALLPAPER, "default") ?: "default"

    fun getQuoteTheme(ctx: Context): String =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_QUOTE_THEME, "editorial") ?: "editorial"

    fun save(ctx: Context, theme: String, pattern: String, badge: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, theme)
            .putString(KEY_PATTERN, pattern)
            .putString(KEY_BADGE, badge)
            .apply()
    }

    fun saveAppPalette(ctx: Context, palette: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_APP_PALETTE, palette).apply()
    }

    fun saveChatWallpaper(ctx: Context, wallpaper: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_CHAT_WALLPAPER, wallpaper).apply()
    }

    fun saveQuoteTheme(ctx: Context, quoteTheme: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_QUOTE_THEME, quoteTheme).apply()
    }
}

@Composable
fun ProfilePatternBackground(
    themeId: String,
    patternId: String,
    modifier: Modifier = Modifier
) {
    val preset = AppearanceCatalog.themeById(themeId)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(colors = preset.colors)
        )
    ) {
        if (patternId != "none") {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val tint = Color.White.copy(alpha = 0.14f)
                val softTint = Color.White.copy(alpha = 0.08f)

                when (patternId) {
                    "stars" -> {
                        val pts = listOf(
                            0.08f to 0.18f, 0.22f to 0.72f, 0.35f to 0.25f,
                            0.52f to 0.14f, 0.68f to 0.80f, 0.82f to 0.28f,
                            0.92f to 0.64f, 0.15f to 0.45f, 0.45f to 0.62f,
                            0.76f to 0.52f, 0.60f to 0.36f, 0.88f to 0.15f
                        )
                        pts.forEachIndexed { idx, (px, py) ->
                            val cx = w * px
                            val cy = h * py
                            val r = if (idx % 3 == 0) 9f else 5.5f
                            val star = Path().apply {
                                moveTo(cx, cy - r)
                                lineTo(cx + r * 0.28f, cy - r * 0.28f)
                                lineTo(cx + r, cy)
                                lineTo(cx + r * 0.28f, cy + r * 0.28f)
                                lineTo(cx, cy + r)
                                lineTo(cx - r * 0.28f, cy + r * 0.28f)
                                lineTo(cx - r, cy)
                                lineTo(cx - r * 0.28f, cy - r * 0.28f)
                                close()
                            }
                            drawPath(star, if (idx % 2 == 0) tint else softTint)
                        }
                    }

                    "waves" -> {
                        for (row in 0..3) {
                            val baseY = h * (0.2f + row * 0.22f)
                            val path = Path()
                            var x = 0f
                            val step = 18f
                            path.moveTo(0f, baseY)
                            while (x <= w + step) {
                                val y = baseY + sin((x / w) * 2.0 * PI * 2.0 + row * 1.1).toFloat() * 14f
                                path.lineTo(x, y)
                                x += step
                            }
                            drawPath(
                                path = path,
                                color = if (row % 2 == 0) tint else softTint,
                                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    "grid" -> {
                        val step = 36f
                        var y = step / 2f
                        while (y < h) {
                            var x = step / 2f
                            while (x < w) {
                                drawCircle(
                                    color = softTint,
                                    radius = 3.2f,
                                    center = Offset(x, y)
                                )
                                x += step
                            }
                            y += step
                        }
                    }

                    "diamonds" -> {
                        val stepX = 72f
                        val stepY = 58f
                        var row = 0
                        var y = 24f
                        while (y < h + stepY) {
                            var x = if (row % 2 == 0) 20f else 56f
                            while (x < w + stepX) {
                                val r = 10f
                                val p = Path().apply {
                                    moveTo(x, y - r)
                                    lineTo(x + r, y)
                                    lineTo(x, y + r)
                                    lineTo(x - r, y)
                                    close()
                                }
                                drawPath(
                                    path = p,
                                    color = if (row % 2 == 0) tint else softTint,
                                    style = Stroke(width = 2f)
                                )
                                x += stepX
                            }
                            row++
                            y += stepY
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedStatusBadge(
    badgeId: String,
    size: Dp = 18.dp,
    tintOverride: Color? = null,
    withHalo: Boolean = false
) {
    val officialItem = remember(badgeId) { CustomEmojiCatalog.byId[badgeId] }
    if (officialItem != null && officialItem.imageUrl != null) {
        Box(
            modifier = Modifier
                .size(if (withHalo) size + 8.dp else size)
                .then(
                    if (withHalo) Modifier.background(officialItem.tint.copy(alpha = 0.16f), CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            CustomEmojiIcon(
                item = officialItem,
                size = size,
                adaptiveTint = tintOverride
            )
        }
        return
    }
    val badge = AppearanceCatalog.badgeById(badgeId)
    val icon = badge.icon ?: return

    val infinite = rememberInfiniteTransition(label = "status_badge_$badgeId")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_scale"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_alpha"
    )

    val color = tintOverride ?: badge.tint
    Box(
        modifier = Modifier
            .size(if (withHalo) size + 8.dp else size)
            .then(
                if (withHalo) {
                    Modifier.background(color.copy(alpha = 0.18f), CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = badge.label,
            tint = color,
            modifier = Modifier
                .size(size)
                .scale(pulse)
                .alpha(glow)
        )
    }
}
