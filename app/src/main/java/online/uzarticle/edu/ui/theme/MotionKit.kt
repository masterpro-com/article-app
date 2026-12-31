package online.uzarticle.edu.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clean iOS-inspired frosted glassmorphism & 2D motion primitives (pure Compose, 0 MB overhead).
 */
object IosMotion {
    val EnterFloat = spring<Float>(dampingRatio = 0.78f, stiffness = 360f)
    val PressFloat = spring<Float>(dampingRatio = 0.65f, stiffness = 520f)
    val ExitTween = tween<Float>(durationMillis = 155)
}

/**
 * Translucent frosted-glass surface with a crisp 1dp top-left specular rim border.
 */
fun Modifier.iosGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    dark: Boolean? = null
): Modifier = composed {
    val isDark = dark ?: isSystemInDarkTheme()
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF1A2234).copy(alpha = 0.94f),
                Color(0xFF0F172A).copy(alpha = 0.96f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color(0xFFF1F5F9).copy(alpha = 0.93f)
            )
        )
    }
    val rimBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFFCBD5E1).copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.65f)
            )
        )
    }
    this
        .clip(shape)
        .background(fillBrush, shape)
        .border(width = 1.dp, brush = rimBrush, shape = shape)
}


/**
 * Floating translucent glass capsule with soft depth shadow and thin specular rim highlight.
 */
fun Modifier.floatingGlassPill(
    shape: Shape = RoundedCornerShape(26.dp),
    dark: Boolean? = null,
    elevation: Dp = 10.dp
): Modifier = composed {
    val isDark = dark ?: isSystemInDarkTheme()
    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF1E293B).copy(alpha = 0.80f),
                Color(0xFF0F172A).copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFF1F5F9).copy(alpha = 0.82f)
            )
        )
    }
    val rimBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.12f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.96f),
                Color(0xFFCBD5E1).copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.72f)
            )
        )
    }
    this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = if (isDark) Color.Black.copy(alpha = 0.45f) else Color(0xFF0F172A).copy(alpha = 0.12f),
            spotColor = if (isDark) Color.Black.copy(alpha = 0.50f) else Color(0xFF0F172A).copy(alpha = 0.14f)
        )
        .clip(shape)
        .background(fillBrush, shape)
        .border(width = 0.9.dp, brush = rimBrush, shape = shape)
}

/**
 * Soft tinted glass highlight for active pill tabs / filter chips.
 */
fun Modifier.floatingGlassChip(
    selected: Boolean,
    accent: Color = BrandBlue,
    shape: Shape = RoundedCornerShape(18.dp),
    dark: Boolean? = null
): Modifier = composed {
    val isDark = dark ?: isSystemInDarkTheme()
    val bg = when {
        selected -> accent.copy(alpha = if (isDark) 0.28f else 0.16f)
        else -> Color.Transparent
    }
    val rim = when {
        selected -> Brush.verticalGradient(
            listOf(
                accent.copy(alpha = if (isDark) 0.55f else 0.38f),
                accent.copy(alpha = if (isDark) 0.18f else 0.12f)
            )
        )
        else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    this
        .clip(shape)
        .background(bg, shape)
        .border(width = if (selected) 0.8.dp else 0.dp, brush = rim, shape = shape)
}

/**
 * Diagonal light-sweep shimmer overlay for frosted glass cards while loading.
 */
fun Modifier.iosGlassShimmer(active: Boolean): Modifier = composed {
    if (!active) return@composed this
    val inf = rememberInfiniteTransition(label = "iosShimmer")
    val shift by inf.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.36f),
                Color.Transparent
            ),
            start = Offset(w * (shift - 0.35f), 0f),
            end = Offset(w * (shift + 0.35f), h)
        )
        drawRect(brush = brush)
    }
}

/**
 * Crisp tactile press-bounce modifier (0.965x spring scale while held).
 */
fun Modifier.iosPressClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = IosMotion.PressFloat,
        label = "iosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = src,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Staggered iOS-style enter/exit wrapper for cards, toolbars, and AI blocks.
 */
@Composable
fun IosGlassReveal(
    visible: Boolean,
    delayMs: Int = 0,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220, delayMillis = delayMs)) +
            slideInVertically(tween(260, delayMillis = delayMs)) { it / 6 } +
            scaleIn(tween(240, delayMillis = delayMs), initialScale = 0.96f),
        exit = fadeOut(tween(150)) +
            slideOutVertically(tween(160)) { it / 8 } +
            scaleOut(tween(150), targetScale = 0.97f)
    ) {
        content()
    }
}

/**
 * Soft frosted shimmer skeleton lines shown while AI prepares a summary/explanation.
 */
@Composable
fun IosShimmerLines(
    modifier: Modifier = Modifier,
    lineHeight: Dp = 13.dp
) {
    val isDark = isSystemInDarkTheme()
    val baseCol = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF94A3B8).copy(alpha = 0.22f)
    val inf = rememberInfiniteTransition(label = "skelSweep")
    val x by inf.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skelX"
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        listOf(1f, 0.92f, 0.78f, 0.62f).forEach { frac ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(lineHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .background(baseCol)
                    .drawWithContent {
                        drawContent()
                        val brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (isDark) 0.18f else 0.62f),
                                Color.Transparent
                            ),
                            start = Offset(size.width * (x - 0.35f), 0f),
                            end = Offset(size.width * (x + 0.35f), 0f)
                        )
                        drawRect(brush)
                    }
            )
        }
    }
}
