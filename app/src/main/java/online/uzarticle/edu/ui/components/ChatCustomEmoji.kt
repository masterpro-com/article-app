package online.uzarticle.edu.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import online.uzarticle.edu.R
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme

data class CustomEmojiItem(
    val id: String,
    val label: String,
    val pack: String,
    val glyph: String,
    val icon: ImageVector,
    val tint: Color,
    val imageUrl: String? = null,
    val isAdaptive: Boolean = false,
    val isAnimated: Boolean = false
) {
    val token: String get() = "[ce:$id]"
}

object CustomEmojiCatalog {
    private const val OFFICIAL_LOGO_BASE = "https://raw.githubusercontent.com/masterpro-com/eduapi/main/official-emojis/article"

    val items: List<CustomEmojiItem> = listOf(
        // Official Article Logo Pack (12) — hosted on server/R2
        CustomEmojiItem("logo_pure", "Article", "Article", "\uD83D\uDCD8", Icons.Rounded.MenuBook, Color(0xFF0066FF), "$OFFICIAL_LOGO_BASE/logo_pure.png"),
        CustomEmojiItem("logo_adaptive", "Adaptive", "Article", "\uD83D\uDCD8", Icons.Rounded.MenuBook, Color(0xFF38BDF8), "$OFFICIAL_LOGO_BASE/logo_adaptive.png", isAdaptive = true),
        CustomEmojiItem("logo_rainbow", "Rainbow", "Article", "\uD83C\uDF08", Icons.Rounded.AutoAwesome, Color(0xFFEC4899), "$OFFICIAL_LOGO_BASE/logo_rainbow.png"),
        CustomEmojiItem("logo_gold", "Gold", "Article", "\uD83C\uDFC6", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B), "$OFFICIAL_LOGO_BASE/logo_gold.png"),
        CustomEmojiItem("logo_emerald", "Emerald", "Article", "\uD83D\uDC9A", Icons.Rounded.MenuBook, Color(0xFF10B981), "$OFFICIAL_LOGO_BASE/logo_emerald.png"),
        CustomEmojiItem("logo_crimson", "Crimson", "Article", "\u2764", Icons.Rounded.Favorite, Color(0xFFE11D48), "$OFFICIAL_LOGO_BASE/logo_crimson.png"),
        CustomEmojiItem("logo_violet", "Violet", "Article", "\uD83D\uDC9C", Icons.Rounded.AutoAwesome, Color(0xFF7C3AED), "$OFFICIAL_LOGO_BASE/logo_violet.png"),
        CustomEmojiItem("logo_sunset", "Sunset", "Article", "\uD83C\uDF05", Icons.Rounded.LocalFireDepartment, Color(0xFFF97316), "$OFFICIAL_LOGO_BASE/logo_sunset.png"),
        CustomEmojiItem("logo_cyan", "Cyan", "Article", "\uD83D\uDC8E", Icons.Rounded.Diamond, Color(0xFF06B6D4), "$OFFICIAL_LOGO_BASE/logo_cyan.png"),
        CustomEmojiItem("logo_midnight", "Midnight", "Article", "\uD83C\uDF19", Icons.Rounded.NightsStay, Color(0xFF475569), "$OFFICIAL_LOGO_BASE/logo_midnight.png"),
        CustomEmojiItem("logo_anim_pulse", "Pulse", "Article", "\u2728", Icons.Rounded.Bolt, Color(0xFF0066FF), "$OFFICIAL_LOGO_BASE/logo_anim_pulse.gif", isAnimated = true),
        CustomEmojiItem("logo_anim_prism", "Prism", "Article", "\uD83C\uDF08", Icons.Rounded.AutoAwesome, Color(0xFFA855F7), "$OFFICIAL_LOGO_BASE/logo_anim_prism.gif", isAnimated = true),
        // Plus Icons (8)
        CustomEmojiItem("star", "Star", "Plus", "\u2B50", Icons.Rounded.Star, Color(0xFFFBBF24)),
        CustomEmojiItem("diamond", "Diamond", "Plus", "\uD83D\uDC8E", Icons.Rounded.Diamond, Color(0xFF38BDF8)),
        CustomEmojiItem("bolt", "Bolt", "Plus", "\u26A1", Icons.Rounded.Bolt, Color(0xFFFACC15)),
        CustomEmojiItem("crown", "Crown", "Plus", "\uD83D\uDC51", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B)),
        CustomEmojiItem("flame", "Flame", "Plus", "\uD83D\uDD25", Icons.Rounded.LocalFireDepartment, Color(0xFFFB7185)),
        CustomEmojiItem("book", "Scholar", "Plus", "\uD83D\uDCDA", Icons.Rounded.MenuBook, Color(0xFF34D399)),
        CustomEmojiItem("spark", "Spark", "Plus", "\u2728", Icons.Rounded.AutoAwesome, Color(0xFFC084FC)),
        CustomEmojiItem("shield", "Shield", "Plus", "\uD83D\uDEE1", Icons.Rounded.Shield, Color(0xFF60A5FA)),
        // Study (8)
        CustomEmojiItem("rocket", "Rocket", "Study", "\uD83D\uDE80", Icons.Rounded.RocketLaunch, Color(0xFFF97316)),
        CustomEmojiItem("heart", "Heart", "Study", "\u2764", Icons.Rounded.Favorite, Color(0xFFEF4444)),
        CustomEmojiItem("trophy", "Trophy", "Study", "\uD83C\uDFC6", Icons.Rounded.EmojiEvents, Color(0xFFEAB308)),
        CustomEmojiItem("target", "Focus", "Study", "\uD83C\uDFAF", Icons.Rounded.TrackChanges, Color(0xFF14B8A6)),
        CustomEmojiItem("bulb", "Idea", "Study", "\uD83D\uDCA1", Icons.Rounded.Lightbulb, Color(0xFFFDE047)),
        CustomEmojiItem("check", "Done", "Study", "\u2705", Icons.Rounded.CheckCircle, Color(0xFF22C55E)),
        CustomEmojiItem("music", "Music", "Study", "\uD83C\uDFB5", Icons.Rounded.MusicNote, Color(0xFFA855F7)),
        CustomEmojiItem("coffee", "Coffee", "Study", "\u2615", Icons.Rounded.LocalCafe, Color(0xFFD97706)),
        // Mood (8)
        CustomEmojiItem("smile", "Smile", "Mood", "\uD83D\uDE0A", Icons.Rounded.Mood, Color(0xFFFBBF24)),
        CustomEmojiItem("laugh", "Joy", "Mood", "\uD83D\uDE04", Icons.Rounded.SentimentVerySatisfied, Color(0xFFF59E0B)),
        CustomEmojiItem("like", "Nice", "Mood", "\uD83D\uDC4D", Icons.Rounded.ThumbUp, Color(0xFF3B82F6)),
        CustomEmojiItem("mind", "Brain", "Mood", "\uD83E\uDDE0", Icons.Rounded.Psychology, Color(0xFFEC4899)),
        CustomEmojiItem("night", "Night", "Mood", "\uD83C\uDF19", Icons.Rounded.NightsStay, Color(0xFF818CF8)),
        CustomEmojiItem("party", "Party", "Mood", "\uD83C\uDF89", Icons.Rounded.Celebration, Color(0xFFF43F5E)),
        CustomEmojiItem("zen", "Calm", "Mood", "\uD83E\uDDD8", Icons.Rounded.SelfImprovement, Color(0xFF2DD4BF)),
        CustomEmojiItem("badge", "Verified", "Mood", "\uD83D\uDCAB", Icons.Rounded.Verified, Color(0xFF38BDF8)),
        // Social (8)
        CustomEmojiItem("globe", "Global", "Social", "\uD83C\uDF0D", Icons.Rounded.Public, Color(0xFF0EA5E9)),
        CustomEmojiItem("chat", "Chat", "Social", "\uD83D\uDCAC", Icons.Rounded.ChatBubble, Color(0xFF6366F1)),
        CustomEmojiItem("mic", "Voice", "Social", "\uD83C\uDF99", Icons.Rounded.Mic, Color(0xFFF97316)),
        CustomEmojiItem("cam", "Snap", "Social", "\uD83D\uDCF8", Icons.Rounded.CameraAlt, Color(0xFF06B6D4)),
        CustomEmojiItem("medal", "Medal", "Social", "\uD83C\uDFC5", Icons.Rounded.MilitaryTech, Color(0xFFEAB308)),
        CustomEmojiItem("gift", "Gift", "Social", "\uD83C\uDF81", Icons.Rounded.CardGiftcard, Color(0xFFEC4899)),
        CustomEmojiItem("time", "Time", "Social", "\u23F0", Icons.Rounded.AccessTime, Color(0xFF64748B)),
        CustomEmojiItem("comp", "Guide", "Social", "\uD83E\uDDED", Icons.Rounded.Explore, Color(0xFF10B981))
    )

    val byId: Map<String, CustomEmojiItem> = items.associateBy { it.id }

    fun hasCustomEmoji(text: String): Boolean = text.contains("[ce:")
}

@Composable
fun CustomEmojiIcon(
    item: CustomEmojiItem,
    size: Dp,
    adaptiveTint: Color? = null,
    modifier: Modifier = Modifier
) {
    val animModifier = if (item.isAnimated) {
        val infinite = rememberInfiniteTransition(label = "ce_anim_${item.id}")
        val pulse by infinite.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ce_scale"
        )
        val glow by infinite.animateFloat(
            initialValue = 0.80f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ce_alpha"
        )
        modifier.scale(pulse).alpha(glow)
    } else {
        modifier
    }

    if (item.imageUrl != null) {
        val tintColor = if (item.isAdaptive) (adaptiveTint ?: MaterialTheme.colorScheme.onSurface) else null
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.label,
            contentScale = ContentScale.Fit,
            colorFilter = if (tintColor != null) ColorFilter.tint(tintColor) else null,
            error = painterResource(id = R.drawable.article_logo),
            placeholder = painterResource(id = R.drawable.article_logo),
            modifier = animModifier.size(size)
        )
    } else {
        Box(
            modifier = animModifier
                .size(size)
                .background(item.tint.copy(alpha = 0.17f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = item.tint,
                modifier = Modifier.size(size * 0.68f)
            )
        }
    }
}

private val CE_REGEX = Regex("\\[ce:([a-z0-9_]+)]")

/**
 * VisualTransformation wrapper that hides raw `[ce:...]` codes inside the chat
 * message input box and displays the clean emoji glyph immediately as you type.
 */
class CombinedChatInputTransformation(
    private val richTransform: VisualTransformation
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (!CustomEmojiCatalog.hasCustomEmoji(raw)) {
            return richTransform.filter(text)
        }

        val origToTrans = IntArray(raw.length + 1)
        val transToOrigList = ArrayList<Int>(raw.length + 1)
        val out = StringBuilder()

        var cursor = 0
        for (m in CE_REGEX.findAll(raw)) {
            val start = m.range.first
            val end = m.range.last + 1
            while (cursor < start) {
                origToTrans[cursor] = out.length
                out.append(raw[cursor])
                transToOrigList.add(cursor)
                cursor++
            }
            val item = CustomEmojiCatalog.byId[m.groupValues[1]]
            val repl = item?.glyph ?: m.value
            val replStartTrans = out.length
            for (k in start until end) {
                origToTrans[k] = replStartTrans
            }
            out.append(repl)
            repeat(repl.length) { transToOrigList.add(end) }
            cursor = end
        }
        while (cursor < raw.length) {
            origToTrans[cursor] = out.length
            out.append(raw[cursor])
            transToOrigList.add(cursor)
            cursor++
        }
        origToTrans[raw.length] = out.length
        transToOrigList.add(raw.length)

        val transStr = out.toString()
        val transToOrig = transToOrigList.toIntArray()

        val inner = richTransform.filter(AnnotatedString(transStr))
        val finalText = inner.text
        val innerMap = inner.offsetMapping

        val combined = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                return innerMap.originalToTransformed(origToTrans[safe])
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, finalText.length)
                val mid = innerMap.transformedToOriginal(safe).coerceIn(0, transStr.length)
                return transToOrig[mid]
            }
        }
        return TransformedText(finalText, combined)
    }
}

@Composable
fun rememberCustomEmojiInlineContent(): Map<String, InlineTextContent> {
    return remember {
        CustomEmojiCatalog.items.associate { item ->
            "ce_${item.id}" to InlineTextContent(
                placeholder = Placeholder(
                    width = 21.sp,
                    height = 21.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                CustomEmojiIcon(item = item, size = 21.dp)
            }
        }
    }
}

/**
 * Renders rich text (**bold**, _italic_, `mono`, ||spoiler||) AND replaces
 * valid `[ce:<id>]` tokens with inline custom emoji placeholders.
 */
fun buildRichWithCustomEmoji(
    raw: String,
    revealSpoilers: Boolean,
    spoilerBg: Color,
    monoBg: Color
): AnnotatedString {
    if (!CustomEmojiCatalog.hasCustomEmoji(raw)) {
        return buildRichAnnotatedText(raw, revealSpoilers, spoilerBg, monoBg)
    }
    return buildAnnotatedString {
        var cursor = 0
        for (m in CE_REGEX.findAll(raw)) {
            if (m.range.first > cursor) {
                append(
                    buildRichAnnotatedText(
                        raw.substring(cursor, m.range.first),
                        revealSpoilers,
                        spoilerBg,
                        monoBg
                    )
                )
            }
            val id = m.groupValues[1]
            if (CustomEmojiCatalog.byId.containsKey(id)) {
                appendInlineContent("ce_$id", m.value)
            } else {
                append(m.value)
            }
            cursor = m.range.last + 1
        }
        if (cursor < raw.length) {
            append(
                buildRichAnnotatedText(
                    raw.substring(cursor),
                    revealSpoilers,
                    spoilerBg,
                    monoBg
                )
            )
        }
    }
}

@Composable
fun ChatCustomEmojiPicker(
    isPremium: Boolean,
    onInsertEmoji: (String) -> Unit,
    onBackspace: () -> Unit,
    onLockedTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var activePack by remember { mutableStateOf("Article") }
    val packs = listOf("All", "Article", "Plus", "Study", "Mood", "Social")
    val visibleItems = remember(activePack) {
        if (activePack == "All") CustomEmojiCatalog.items
        else CustomEmojiCatalog.items.filter { it.pack == activePack }
    }

    val panelBg = if (isDark) Color(0xFF17212B) else Color(0xFFF1F5F9)
    val chipBg = if (isDark) Color(0xFF232E3C) else Color.White
    val borderCol = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = panelBg,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    packs.forEach { pack ->
                        val selected = activePack == pack
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) BrandBlue else chipBg)
                                .border(
                                    1.dp,
                                    if (selected) BrandBlue else borderCol,
                                    RoundedCornerShape(50)
                                )
                                .clickable { activePack = pack }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = pack,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onBackspace,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isPremium) "Official Emoji (${visibleItems.size})" else "Official Emoji · Plus",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
                if (!isPremium) {
                    Text(
                        text = "PLUS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD97706),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            visibleItems.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(chipBg)
                                .clickable {
                                    if (isPremium) onInsertEmoji(item.token)
                                    else onLockedTap()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CustomEmojiIcon(item = item, size = 28.dp)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            if (!isPremium) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(11.dp)
                                )
                            }
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
