package online.uzarticle.edu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

val BrandNavy = Color(0xFF0B1F3A)
val BrandNavySurface = Color(0xFF132B4D)
val BrandNavyBar = Color(0xFF0F2544)
val BrandBlue = Color(0xFF2563EB)
val BrandSky = Color(0xFF60A5FA)
val BrandEmerald = Color(0xFF10B981)
val BrandSlateBg = Color(0xFFF1F5F9)
val BrandSlateText = Color(0xFF0F172A)
val BrandMutedDark = Color(0xFF94A3B8)
val BrandMutedLight = Color(0xFF64748B)

private val DarkColors = darkColorScheme(
    primary = BrandSky,
    onPrimary = Color(0xFF0B1F3A),
    secondary = BrandEmerald,
    background = BrandNavy,
    surface = BrandNavySurface,
    surfaceVariant = BrandNavyBar,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = BrandMutedDark
)

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    secondary = BrandEmerald,
    background = BrandSlateBg,
    surface = Color.White,
    surfaceVariant = Color.White,
    onBackground = BrandSlateText,
    onSurface = BrandSlateText,
    onSurfaceVariant = BrandMutedLight
)

enum class ThemeMode { SYSTEM, DARK, LIGHT }

val LocalIsDarkTheme = compositionLocalOf { false }

@Composable
fun ArticleEduTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    CompositionLocalProvider(LocalIsDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            content = content
        )
    }
}
