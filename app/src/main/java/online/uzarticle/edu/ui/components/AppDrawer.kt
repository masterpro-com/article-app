package online.uzarticle.edu.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import online.uzarticle.edu.R
import online.uzarticle.edu.data.UserStore

@Composable
fun AppDrawerContent(
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    pdfEnabled: Boolean = true,
    walletEnabled: Boolean = true,
    onOpenEditProfile: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenCards: () -> Unit,
    onOpenWriting: () -> Unit,
    onOpenWritingCheck: () -> Unit = {},
    onOpenSpeaking: () -> Unit,
    onOpenSubtitleStudio: () -> Unit = {},
    onOpenOfflineGames: () -> Unit = {},
    onOpenWordChain: () -> Unit = {},
    onOpenPremium: () -> Unit = {},
    onOpenQuoteReel: () -> Unit = {},
    onOpenFocusChallenge: () -> Unit = {},
    onOpenPdfLibrary: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenWheel: () -> Unit,
    onOpenSecurityDevices: () -> Unit,
    onOpenDataStorage: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val name = UserStore.getDisplayName(context).ifBlank { "Article Student" }
    val username = UserStore.getUsername(context)
    val email = UserStore.getEmail(context)
    val avatarUrl = UserStore.getAvatarUrl(context)
    val isVerified = UserStore.isVerified(context)
    val handle = when {
        username.isNotBlank() -> "@$username"
        email.isNotBlank() -> email
        else -> "Article Edu"
    }
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1E3A8A), Color(0xFF2563EB))
                        )
                    )
                    .clickable { onOpenEditProfile() }
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(62.dp).clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = initial,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = name,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isVerified) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_telegram_verified),
                                contentDescription = "Verified",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = handle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            DrawerSectionLabel("LEARN")
            DrawerRow("Grammar", Icons.Rounded.MenuBook, onOpenGrammar)
            DrawerRow("Listening", Icons.Rounded.Headphones, onOpenListening)
            DrawerRow("Vocabulary", Icons.Rounded.Style, onOpenVocabulary)
            DrawerRow("Flashcards", Icons.Rounded.Style, onOpenCards)
            DrawerRow("Writing Practice", Icons.Rounded.Edit, onOpenWriting)
            DrawerRow("Writing AI Check", Icons.Rounded.EditNote, onOpenWritingCheck)
            DrawerRow("Speaking", Icons.Rounded.Mic, onOpenSpeaking)
            DrawerRow("Subtitle Studio", Icons.Rounded.Subtitles, onOpenSubtitleStudio)
            DrawerRow("Word Chain Arena", Icons.Rounded.Groups, onOpenWordChain)
            DrawerRow("Offline Games", Icons.Rounded.SportsEsports, onOpenOfflineGames)
            if (pdfEnabled) {
                DrawerRow("PDF Library", Icons.Rounded.PictureAsPdf, onOpenPdfLibrary)
            }
            DrawerRow("Saved Articles", Icons.Rounded.Bookmark, onOpenSaved)

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            DrawerSectionLabel("PROGRESS & REWARDS")
            if (walletEnabled) {
                DrawerRow("Wallet & Streak", Icons.Rounded.AccountBalanceWallet, onOpenWallet)
                DrawerRow("Lucky Wheel", Icons.Rounded.Casino, onOpenWheel)
            }
            DrawerRow("Leaderboard", Icons.Rounded.EmojiEvents, onOpenLeaderboard)
            DrawerRow("Article Edu Plus", Icons.Rounded.WorkspacePremium, onOpenPremium)
        DrawerRow("Quote-Reel Studio", Icons.Rounded.Style, onOpenQuoteReel)
        DrawerRow("Zero-Scroll Focus", Icons.Rounded.Timer, onOpenFocusChallenge)

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            DrawerSectionLabel("SYSTEM")
            DrawerRow("Security & Devices", Icons.Rounded.Security, onOpenSecurityDevices)
            DrawerRow("Data & Storage", Icons.Rounded.Storage, onOpenDataStorage)
            DrawerRow("Settings", Icons.Rounded.Settings, onOpenSettings)
            Spacer(Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleDarkMode() }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = "Theme",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = if (isDarkMode) "Night Mode" else "Day Mode",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = isDarkMode,
                onCheckedChange = { onToggleDarkMode() }
            )
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = FontWeight.Medium) },
        icon = { Icon(icon, contentDescription = label) },
        selected = false,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}
