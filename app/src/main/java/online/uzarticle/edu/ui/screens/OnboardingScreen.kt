package online.uzarticle.edu.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.iosGlassSurface

private data class OnboardingPage(
    val icon: ImageVector,
    val accent: Color,
    val badge: String,
    val title: String,
    val body: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            icon = Icons.Rounded.AutoStories,
            accent = BrandBlue,
            badge = "READING",
            title = "Read smarter, faster",
            body = "Highlight exact words in color, adjust reading size, and double-tap any article for an instant AI summary."
        ),
        OnboardingPage(
            icon = Icons.Rounded.PlayCircle,
            accent = BrandEmerald,
            badge = "MEDIA & SUBTITLES",
            title = "Watch & listen with clarity",
            body = "Follow live subtitles right inside the video and tap any transcript line below to jump straight to that moment."
        ),
        OnboardingPage(
            icon = Icons.Rounded.Mic,
            accent = Color(0xFF7C3AED),
            badge = "SPEAKING",
            title = "Practice speaking privately",
            body = "Train for IELTS Parts 1–3 right on your phone with live text, word count, and speaking pace tracking."
        ),
        OnboardingPage(
            icon = Icons.Rounded.AutoAwesome,
            accent = Color(0xFFD97706),
            badge = "ARTICLE EDU",
            title = "Everything in one clean app",
            body = "Articles, study guides, saved notes, and smart explanations — calm, focused, and built for real progress."
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isDark = LocalIsDarkTheme.current
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF111B33), Color(0xFF0B1120)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF0F6FF), Color(0xFFFFFFFF), Color(0xFFEEF2FF)))
    }
    val fg = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subFg = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Article Edu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = fg
            )
            TextButton(onClick = onFinish) {
                Text("Skip", color = subFg)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { idx ->
            val p = pages[idx]
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosGlassSurface(RoundedCornerShape(30.dp), dark = isDark)
                        .padding(horizontal = 26.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(p.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = p.icon,
                            contentDescription = null,
                            tint = p.accent,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Text(
                        text = p.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = p.accent
                    )
                    Text(
                        text = p.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = fg,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = p.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = subFg,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pages.size) { i ->
                val active = pagerState.currentPage == i
                val width by animateDpAsState(
                    targetValue = if (active) 24.dp else 8.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                    label = "dotW_$i"
                )
                val col by animateColorAsState(
                    targetValue = if (active) pages[pagerState.currentPage].accent else subFg.copy(alpha = 0.3f),
                    animationSpec = tween(220),
                    label = "dotC_$i"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .size(width = width, height = 8.dp)
                        .clip(CircleShape)
                        .background(col)
                )
            }
        }

        val isLast = pagerState.currentPage == pages.lastIndex
        Button(
            onClick = {
                if (isLast) onFinish()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                text = if (isLast) "Get Started" else "Next",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}
