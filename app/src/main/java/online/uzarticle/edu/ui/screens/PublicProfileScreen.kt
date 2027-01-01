package online.uzarticle.edu.ui.screens

import online.uzarticle.edu.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.data.PublicProfileData
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald

@Composable
fun PublicProfileScreen(
    authorName: String,
    allMedia: List<MediaItem>,
    onOpenMedia: (MediaItem) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val cleanQuery = authorName.trim().removePrefix("@").ifBlank { "Article" }
    var profile by remember(cleanQuery) { mutableStateOf<PublicProfileData?>(null) }
    var loading by remember(cleanQuery) { mutableStateOf(true) }

    LaunchedEffect(cleanQuery) {
        loading = true
        ArticleApi.fetchPublicProfile(
            context = context,
            handle = cleanQuery,
            onResult = { data ->
                profile = data
                loading = false
            },
            onError = { loading = false }
        )
    }

    val displayName = profile?.name?.ifBlank { cleanQuery } ?: cleanQuery
    val handle = remember(profile, cleanQuery) {
        val u = profile?.username?.trim()?.removePrefix("@").orEmpty()
        if (u.isNotBlank()) "@$u"
        else "@" + cleanQuery.lowercase().replace(Regex("[^a-z0-9_]+"), "")
    }
    val authoredMedia = remember(displayName, profile, allMedia) {
        val uname = profile?.username.orEmpty()
        allMedia.filter {
            it.authorName.equals(displayName, ignoreCase = true) ||
                (uname.isNotBlank() && it.authorName.equals(uname, ignoreCase = true))
        }
    }
    val lessonsCount = maxOf(profile?.mediaCount ?: 0, authoredMedia.size)
    val totalViews = maxOf(profile?.viewsCount ?: 0, authoredMedia.sumOf { it.viewsCount })

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.padding(end = 14.dp).size(18.dp), strokeWidth = 2.dp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "profile_header") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(BrandBlue, Color(0xFF6366F1))))
                                .border(2.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val av = profile?.avatarUrl.orEmpty()
                            if (av.isNotBlank()) {
                                AsyncImage(
                                    model = av,
                                    contentDescription = displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (profile?.verified == true) {
                                Spacer(Modifier.width(5.dp))
                                Image(
                                    painter = painterResource(id = R.drawable.ic_telegram_verified),
                                    contentDescription = "Verified",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (profile?.isPremium == true) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Plus",
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Text(handle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        val statusText = profile?.status.orEmpty()
                        if (statusText.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BrandBlue.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = statusText.replaceFirstChar { it.uppercase() },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val bioText = profile?.bio.orEmpty()
                        if (bioText.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = bioText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileStat("Lessons", "$lessonsCount")
                            ProfileStat("XP", "${profile?.xp ?: 0}")
                            ProfileStat("Streak", "${profile?.streak ?: 0}d")
                            ProfileStat("Focus", "${profile?.focusSessions ?: 0}")
                        }
                        if (totalViews > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "$totalViews total views",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            val ach = profile?.achievements.orEmpty()
            if (ach.isNotEmpty()) {
                item(key = "hdr_ach") {
                    Text("Achievements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(ach, key = { "ach_${it.id}" }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(BrandBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (item.subtitle.isNotBlank()) {
                                    Text(item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            if (authoredMedia.isNotEmpty()) {
                item(key = "hdr_lessons") {
                    Text("Published Media (${authoredMedia.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(authoredMedia, key = { "pm_${it.id}" }) { med ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenMedia(med) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(BrandEmerald.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(med.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${med.level.uppercase()} • ${med.viewsCount} views", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
