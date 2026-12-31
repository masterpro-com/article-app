package online.uzarticle.edu.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme

data class CustomEmojiItem(
    val id: String,
    val label: String,
    val pack: String,
    val icon: ImageVector,
    val tint: Color
) {
    val token: String get() = "[ce:$id]"
}

object CustomEmojiCatalog {
    val items: List<CustomEmojiItem> = listOf(
        // Plus Icons pack
        CustomEmojiItem("star", "Star", "Plus", Icons.Rounded.Star, Color(0xFFFBBF24)),
        CustomEmojiItem("diamond", "Diamond", "Plus", Icons.Rounded.Diamond, Color(0xFF38BDF8)),
        CustomEmojiItem("bolt", "Bolt", "Plus", Icons.Rounded.Bolt, Color(0xFFFACC15)),
        CustomEmojiItem("crown", "Crown", "Plus", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B)),
        CustomEmojiItem("flame", "Flame", "Plus", Icons.Rounded.LocalFireDepartment, Color(0xFFFB7185)),
        CustomEmojiItem("book", "Scholar", "Plus", Icons.Rounded.MenuBook, Color(0xFF34D399)),
        CustomEmojiItem("spark", "Spark", "Plus", Icons.Rounded.AutoAwesome, Color(0xFFC084FC)),
        CustomEmojiItem("shield", "Shield", "Plus", Icons.Rounded.Shield, Color(0xFF60A5FA)),
        // Study & Mood pack
        CustomEmojiItem("rocket", "Rocket", "Study", Icons.Rounded.RocketLaunch, Color(0xFFF97316)),
        CustomEmojiItem("heart", "Heart", "Study", Icons.Rounded.Favorite, Color(0xFFEF4444)),
        CustomEmojiItem("trophy", "Trophy", "Study", Icons.Rounded.EmojiEvents, Color(0xFFEAB308)),
        CustomEmojiItem("target", "Focus", "Study", Icons.Rounded.TrackChanges, Color(0xFF14B8A6)),
        CustomEmojiItem("bulb", "Idea", "Study", Icons.Rounded.Lightbulb, Color(0xFFFDE047)),
        CustomEmojiItem("check", "Done", "Study", Icons.Rounded.CheckCircle, Color(0xFF22C55E)),
        CustomEmojiItem("music", "Music", "Study", Icons.Rounded.MusicNote, Color(0xFFA855F7)),
        CustomEmojiItem("coffee", "Coffee", "Study", Icons.Rounded.LocalCafe, Color(0xFFD97706))
    )

    val byId: Map<String, CustomEmojiItem> = items.associateBy { it.id }

    fun hasCustomEmoji(text: String): Boolean = text.contains("[ce:")
}

private val CE_REGEX = Regex("\\[ce:([a-z0-9_]+)]")

@Composable
fun rememberCustomEmojiInlineContent(): Map<String, InlineTextContent> {
    return remember {
        CustomEmojiCatalog.items.associate { item ->
            "ce_${item.id}" to InlineTextContent(
                placeholder = Placeholder(
                    width = 20.sp,
                    height = 20.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(item.tint.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = item.tint,
                        modifier = Modifier.size(14.dp)
                    )
                }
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
    var activePack by remember { mutableStateOf("All") }
    val packs = listOf("All", "Plus", "Study")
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
            // Top pack selector bar + backspace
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
                    text = if (isPremium) "Custom Emoji" else "Custom Emoji · Plus",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
                if (!isPremium) {
                    Text(
                        text = "SOON",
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

            // 4-column emoji grid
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
                                .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                                .clickable {
                                    if (isPremium) onInsertEmoji(item.token)
                                    else onLockedTap()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(item.tint.copy(alpha = 0.16f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = item.tint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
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
