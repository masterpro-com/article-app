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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import online.uzarticle.edu.data.CustomEmojiPackStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import java.io.File

/**
 * Floating Telegram-style status picker popup anchored directly beneath the user's
 * status icon on the profile header card. Includes pack tabs, search, optional timer,
 * custom user packs, and a "+ Create" shortcut for making square emojis.
 */
@Composable
fun StatusPickerPopup(
    expanded: Boolean,
    selectedBadgeId: String,
    onDismiss: () -> Unit,
    onSelectBadge: (badgeId: String, expiresAtMs: Long) -> Unit,
    onOpenCreator: () -> Unit
) {
    if (!expanded) return

    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val panelBg = if (isDark) Color(0xFF17212B).copy(alpha = 0.97f) else Color.White.copy(alpha = 0.98f)
    val inputBg = if (isDark) Color(0xFF232E3C) else Color(0xFFF1F5F9)
    val borderCol = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)

    var searchQuery by remember { mutableStateOf("") }
    var activePack by remember { mutableStateOf("All") }
    var durationMs by remember { mutableLongStateOf(0L) } // 0 = Forever
    val userEmojis = remember(expanded) { CustomEmojiPackStore.getAll(context) }

    val builtInPacks = listOf("All", "My Packs", "Plus", "Study", "Mood", "Social")
    val durations = listOf(
        0L to "Forever",
        3_600_000L to "1h",
        14_400_000L to "4h",
        86_400_000L to "24h"
    )

    val q = searchQuery.trim().lowercase()
    val filteredBuiltIn = remember(activePack, q) {
        if (activePack == "My Packs") emptyList()
        else CustomEmojiCatalog.items.filter { item ->
            (activePack == "All" || item.pack == activePack) &&
                (q.isEmpty() || item.label.lowercase().contains(q) || item.id.contains(q))
        }
    }
    val filteredUser = remember(activePack, q, userEmojis) {
        if (activePack != "All" && activePack != "My Packs") emptyList()
        else userEmojis.filter { e ->
            q.isEmpty() || e.label.lowercase().contains(q) || e.packName.lowercase().contains(q)
        }
    }

    Popup(
        alignment = Alignment.TopCenter,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true, clippingEnabled = false)
    ) {
        Surface(
            modifier = Modifier
                .width(326.dp)
                .padding(top = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = panelBg,
            shadowElevation = 14.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Header with Create button & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Emoji Status",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(BrandBlue.copy(alpha = 0.14f))
                            .clickable {
                                onDismiss()
                                onOpenCreator()
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Create", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onDismiss() }
                            .padding(3.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Pack strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    builtInPacks.forEach { pack ->
                        val selected = activePack == pack
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) BrandBlue else inputBg)
                                .clickable { activePack = pack }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = pack,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(inputBg)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                "Search status...",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.5.sp
                            ),
                            cursorBrush = SolidColor(BrandBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Optional timer chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Duration:",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    durations.forEach { (ms, label) ->
                        val active = durationMs == ms
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) BrandBlue.copy(alpha = 0.16f) else inputBg)
                                .border(
                                    width = if (active) 1.dp else 0.dp,
                                    color = if (active) BrandBlue else Color.Transparent,
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { durationMs = ms }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) BrandBlue else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Scrollable grid of user + built-in emojis
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filteredUser.isNotEmpty()) {
                        Text(
                            "My Custom Packs",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        filteredUser.chunked(5).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { ue ->
                                    val isSelected = selectedBadgeId == ue.id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) BrandBlue.copy(alpha = 0.18f) else inputBg)
                                            .border(
                                                if (isSelected) 1.5.dp else 0.dp,
                                                if (isSelected) BrandBlue else Color.Transparent,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                val exp = if (durationMs > 0L) System.currentTimeMillis() + durationMs else 0L
                                                onSelectBadge(ue.id, exp)
                                                onDismiss()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = File(ue.previewPath),
                                            contentDescription = ue.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                }
                                repeat(5 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }

                    if (filteredBuiltIn.isNotEmpty()) {
                        filteredBuiltIn.chunked(5).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { item ->
                                    val isSelected = selectedBadgeId == item.id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) BrandBlue.copy(alpha = 0.18f) else inputBg)
                                            .border(
                                                if (isSelected) 1.5.dp else 0.dp,
                                                if (isSelected) BrandBlue else Color.Transparent,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                val exp = if (durationMs > 0L) System.currentTimeMillis() + durationMs else 0L
                                                onSelectBadge(item.id, exp)
                                                onDismiss()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = item.tint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                repeat(5 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }

                    if (filteredUser.isEmpty() && filteredBuiltIn.isEmpty()) {
                        Text(
                            text = if (activePack == "My Packs") "No custom emojis yet. Tap + Create." else "No matches found.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
