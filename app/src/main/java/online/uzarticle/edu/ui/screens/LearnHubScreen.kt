package online.uzarticle.edu.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class HubTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnHubScreen(
    gameEnabled: Boolean = true,
    pdfEnabled: Boolean = true,
    walletEnabled: Boolean = true,
    onBack: () -> Unit,
    onOpenGame: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenCards: () -> Unit,
    onOpenWriting: () -> Unit,
    onOpenSpeaking: () -> Unit,
    onOpenPdfLibrary: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenWheel: () -> Unit
) {
    BackHandler(onBack = onBack)

    val learningTiles = buildList {
        add(HubTile("Grammar", "Rules & drills", Icons.Rounded.MenuBook, Color(0xFF059669), onOpenGrammar))
        add(HubTile("Listening", "Audio lessons", Icons.Rounded.Headphones, Color(0xFF0284C7), onOpenListening))
        add(HubTile("Vocabulary", "Word bank", Icons.Rounded.Style, Color(0xFFD97706), onOpenVocabulary))
        add(HubTile("Flashcards", "Flip cards", Icons.Rounded.Style, Color(0xFF6366F1), onOpenCards))
        add(HubTile("Writing", "Task 1 & 2", Icons.Rounded.Edit, Color(0xFF0EA5E9), onOpenWriting))
        add(HubTile("Speaking", "Voice practice", Icons.Rounded.Mic, Color(0xFFEC4899), onOpenSpeaking))
        if (pdfEnabled) {
            add(HubTile("PDF Library", "Guides & notes", Icons.Rounded.PictureAsPdf, Color(0xFFDC2626), onOpenPdfLibrary))
        }
        add(HubTile("Saved", "Bookmarks", Icons.Rounded.Bookmark, Color(0xFF8B5CF6), onOpenSaved))
    }

    val communityTiles = buildList {
        add(HubTile("Leaderboard", "XP & streaks", Icons.Rounded.EmojiEvents, Color(0xFFEAB308), onOpenLeaderboard))
        if (walletEnabled) {
            add(HubTile("Lucky Wheel", "Daily spin", Icons.Rounded.Casino, Color(0xFF7C3AED), onOpenWheel))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Learn & Games", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (gameEnabled) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenGame() },
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF1E1B4B), Color(0xFF7C2D12))
                                    )
                                )
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.SportsEsports,
                                    contentDescription = "Level Devil",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Level Devil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Offline built-in mini game · Play instantly", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "STUDY TOOLS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val rows = learningTiles.chunked(2)
            rows.forEach { pair ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { tile ->
                            LearnHubTileCard(tile = tile, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            item {
                Text(
                    "PROGRESS & REWARDS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    communityTiles.forEach { tile ->
                        LearnHubTileCard(tile = tile, modifier = Modifier.weight(1f))
                    }
                    if (communityTiles.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LearnHubTileCard(tile: HubTile, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { tile.onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tile.color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tile.icon, contentDescription = tile.title, tint = tile.color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(tile.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(tile.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
