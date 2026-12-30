package online.uzarticle.edu.ui.screens

import androidx.compose.runtime.LaunchedEffect

import java.io.File
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import online.uzarticle.edu.R
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import kotlin.random.Random

@Composable
private fun EcoTopBar(title: String, onBack: () -> Unit) {
    Surface(tonalElevation = 1.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ── 1. Full-Screen Smooth Edit Profile Screen ───────────────────────────────
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(UserStore.getDisplayName(context)) }
    var username by remember { mutableStateOf(UserStore.getUsername(context)) }
    var bio by remember { mutableStateOf(UserStore.getBio(context)) }
    var avatarUrl by remember { mutableStateOf(UserStore.getAvatarUrl(context)) }
    var saving by remember { mutableStateOf(false) }
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Empty photo")
                val rawBmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: throw IllegalStateException("Invalid image")
                val maxSide = 512f
                val scale = minOf(maxSide / rawBmp.width, maxSide / rawBmp.height, 1f)
                val scaled = if (scale < 1f) {
                    android.graphics.Bitmap.createScaledBitmap(
                        rawBmp,
                        (rawBmp.width * scale).toInt().coerceAtLeast(1),
                        (rawBmp.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else rawBmp
                val out = java.io.ByteArrayOutputStream()
                scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, out)
                val jpegBytes = out.toByteArray()
                val dest = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                dest.writeBytes(jpegBytes)
                val localUri = dest.toURI().toString()
                avatarUrl = localUri
                UserStore.setAvatarUrl(context, localUri)
                saving = true
                ArticleApi.uploadAvatar(
                    context = context,
                    jpegBytes = jpegBytes,
                    onSuccess = { remoteUrl ->
                        saving = false
                        avatarUrl = remoteUrl
                        UserStore.setAvatarUrl(context, remoteUrl)
                        Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
                    },
                    onError = { err ->
                        saving = false
                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                    }
                )
            }.onFailure {
                Toast.makeText(context, "Could not load photo", Toast.LENGTH_SHORT).show()
            }
        }
    }
    var targetBand by remember { mutableStateOf(UserStore.getTargetBand(context)) }
    var premiumTheme by remember { mutableStateOf(UserStore.getPremiumTheme(context)) }
    var customStatus by remember { mutableStateOf(UserStore.getCustomStatus(context)) }

    val themes = listOf(
        Triple("default", "Standard", listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)),
        Triple("amber", "Amber", listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B))),
        Triple("ocean", "Ocean", listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF38BDF8))),
        Triple("emerald", "Emerald", listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))),
        Triple("violet", "Violet", listOf(Color(0xFF5B21B6), Color(0xFF7C3AED), Color(0xFFA78BFA))),
        Triple("midnight", "Midnight", listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155)))
    )
    val isPrem = premiumTheme != "default"
    val previewColors = themes.firstOrNull { it.first == premiumTheme }?.third
        ?: listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
    val fg = if (isPrem) Color.White else MaterialTheme.colorScheme.onSurface
    val sub = if (isPrem) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        EcoTopBar(title = "Edit Profile", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Profile Preview Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(previewColors))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF1E293B)).border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Text(name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(name.ifBlank { "Your Name" }, color = fg, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (UserStore.isVerified(context)) {
                                    Spacer(Modifier.width(5.dp))
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_telegram_verified),
                                        contentDescription = "Verified",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = listOfNotNull(
                                    username.takeIf { it.isNotBlank() }?.let { "@$it" },
                                    customStatus.takeIf { it.isNotBlank() },
                                    "Band $targetBand"
                                ).joinToString(" · "),
                                color = sub,
                                fontSize = 12.sp
                            )
                            if (bio.isNotBlank()) {
                                Text(bio, color = sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Inputs Card
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = username, onValueChange = { username = it.replace(" ", "").removePrefix("@") }, label = { Text("Username") }, prefix = { Text("@") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customStatus, onValueChange = { customStatus = it.take(32) }, label = { Text("Status Badge (e.g. Developer)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            onClick = { galleryPicker.launch("image/*") }
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Choose Photo from Gallery", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Target IELTS Band Selector
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Target IELTS Band", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("6.0", "6.5", "7.0", "7.5", "8.0", "8.5", "9.0").forEach { b ->
                                val sel = targetBand == b
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (sel) BrandBlue else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { targetBand = b }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(b, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Premium Design Theme Swatches
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Profile Design Theme", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            themes.forEach { (key, label, colors) ->
                                val sel = key == premiumTheme
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { premiumTheme = key }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(colors))
                                            .border(if (sel) 3.dp else 1.dp, if (sel) BrandBlue else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(label, fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !saving && name.trim().isNotEmpty(),
                    onClick = {
                        saving = true
                        UserStore.setTargetBand(context, targetBand)
                        UserStore.setPremiumTheme(context, premiumTheme)
                        UserStore.setCustomStatus(context, customStatus)
                        ArticleApi.updateProfile(
                            context = context,
                            name = name,
                            username = username,
                            bio = bio,
                            avatarUrl = avatarUrl,
                            onSuccess = {
                                saving = false
                                Toast.makeText(context, "Profile saved", Toast.LENGTH_SHORT).show()
                                onSaved()
                            },
                            onError = { err ->
                                saving = false
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                ) {
                    if (saving) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Save Profile", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

// ── 2. Wallet & Premium Screen (Live D1) ────────────────────────────────────
@Composable
fun WalletScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val isPrem = UserStore.isPremium(context)
    var coins by remember { mutableStateOf(0) }
    var xp by remember { mutableStateOf(0) }
    var streak by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var checkinMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        ArticleApi.fetchWallet(
            context = context,
            onResult = { c, x, s, _ -> coins = c; xp = x; streak = s; loading = false },
            onError = { loading = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        EcoTopBar(title = "Wallet & Streak", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFD97706))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Coins", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Text(if (loading) "..." else "$coins", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF0284C7))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("XP · Streak", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Text(if (loading) "..." else "$xp · ${streak}d", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFD97706))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isPrem) "Premium Active" else "Daily Streak Bonus", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            checkinMsg ?: "Claim your daily study check-in to earn +10 Coins, +15 XP, and keep your streak alive.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            onClick = {
                                ArticleApi.dailyCheckin(
                                    context = context,
                                    onResult = { already, s, c, x ->
                                        streak = s; coins = c; xp = x
                                        checkinMsg = if (already) "Already checked in today! Current streak: ${s}d." else "Checked in! +10 Coins, +15 XP (${s}d streak)."
                                    },
                                    onError = { err -> checkinMsg = err }
                                )
                            }
                        ) {
                            Text("Claim Daily Check-in")
                        }
                    }
                }
            }
        }
    }
}

// ── 3. Leaderboard Screen (Live D1) ─────────────────────────────────────────
@Composable
fun LeaderboardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var rows by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        ArticleApi.fetchLeaderboard(
            context = context,
            onResult = { rows = it; loading = false },
            onError = { loading = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        EcoTopBar(title = "Leaderboard", onBack = onBack)
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (rows.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No learners ranked yet. Claim a daily check-in or spin the wheel to appear #1!", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(rows) { idx, obj ->
                    val n = obj.optString("name", "Learner")
                    val xpVal = obj.optInt("xp", 0)
                    val streakVal = obj.optInt("streak", 0)
                    val ver = obj.optInt("verified", 0) == 1
                    val medalColor = when (idx) {
                        0 -> Color(0xFFEAB308)
                        1 -> Color(0xFF94A3B8)
                        else -> Color(0xFFB45309)
                    }
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(medalColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("#${idx + 1}", color = medalColor, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(n, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (ver) {
                                        Spacer(Modifier.width(5.dp))
                                        Image(painter = painterResource(id = R.drawable.ic_telegram_verified), contentDescription = "Verified", modifier = Modifier.size(15.dp))
                                    }
                                }
                                Text("$xpVal XP", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${streakVal}d", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandEmerald)
                        }
                    }
                }
            }
        }
    }
}

// ── 4. Smooth Animated Fortune Wheel Screen ─────────────────────────────────
@Composable
fun WheelScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Tap Spin to win daily XP & coins!") }
    val prizes = listOf("+10 XP", "+25 XP", "+50 Coins", "Try Again", "+100 XP", "+1 Gem")
    val sliceColors = listOf(Color(0xFF2563EB), Color(0xFF059669), Color(0xFFD97706), Color(0xFF475569), Color(0xFF7C3AED), Color(0xFF0284C7))

    Column(modifier = Modifier.fillMaxSize()) {
        EcoTopBar(title = "Lucky Wheel", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweep = 360f / prizes.size
                    rotate(rotation.value) {
                        prizes.indices.forEach { i ->
                            drawArc(
                                color = sliceColors[i % sliceColors.size],
                                startAngle = i * sweep,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(resultText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            Button(
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = !spinning,
                onClick = {
                    spinning = true
                    val pick = Random.nextInt(prizes.size)
                    val target = rotation.value + 1440f + pick * (360f / prizes.size)
                    scope.launch {
                        rotation.animateTo(target, animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing))
                        ArticleApi.spinWheel(
                            context = context,
                            onResult = { rc, rx, nc, nx ->
                                resultText = "Won +$rc Coins & +$rx XP! (Total: $nc Coins, $nx XP)"
                            },
                            onError = { err ->
                                resultText = err
                            }
                        )
                        spinning = false
                    }
                }
            ) {
                Text(if (spinning) "Spinning..." else "Spin Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── 5. IELTS Writing Practice Screen ────────────────────────────────────────
@Composable
fun WritingScreen(onBack: () -> Unit) {
    var task by remember { mutableIntStateOf(2) }
    var essay by remember { mutableStateOf("") }
    val prompt = if (task == 2) {
        "Some people believe technology makes education more effective, while others argue it reduces critical thinking. Discuss both views and give your opinion."
    } else {
        "Summarize the main changes in urban public transport usage between 2010 and 2025, making comparisons where relevant."
    }
    val wordCount = essay.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    val targetWords = if (task == 2) 250 else 150

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        EcoTopBar(title = "Writing Practice", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "Task 1 (150w)", 2 to "Task 2 (250w)").forEach { (id, label) ->
                        val sel = task == id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) BrandBlue else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { task = id }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(prompt, modifier = Modifier.padding(14.dp), fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
            item {
                OutlinedTextField(
                    value = essay,
                    onValueChange = { essay = it },
                    label = { Text("Write your response...") },
                    minLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$wordCount / $targetWords words", fontWeight = FontWeight.Bold, color = if (wordCount >= targetWords) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant)
                    if (wordCount >= targetWords) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Target reached", color = BrandEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ── 6. Vocabulary Screen ────────────────────────────────────────────────────
@Composable
fun VocabularyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val bank = listOf(
        Triple("Resilient", "B2 · adj", "Able to recover quickly from difficulties."),
        Triple("Pragmatic", "C1 · adj", "Dealing with things sensibly and realistically."),
        Triple("Mitigate", "C1 · verb", "Make less severe, serious, or painful."),
        Triple("Coherent", "B2 · adj", "Logical, clear, and consistent in structure."),
        Triple("Versatile", "B2 · adj", "Able to adapt to many different functions."),
        Triple("Ubiquitous", "C1 · adj", "Present, appearing, or found everywhere.")
    )
    val filtered = bank.filter { query.isBlank() || it.first.contains(query, true) || it.third.contains(query, true) }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        EcoTopBar(title = "Vocabulary", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search word...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            items(filtered) { (word, tag, def) ->
                val key = "vocab_$word"
                val saved = remember(refresh) { UserStore.isBookmarked(context, key) }
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tag.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandEmerald)
                            Text(word, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(def, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { UserStore.toggleBookmark(context, key); refresh++ }) {
                            Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "Save", tint = if (saved) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// ── 7. PDF Library Screen ───────────────────────────────────────────────────
@Composable
fun PdfLibraryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val itemsList = listOf(
        Triple("IELTS Writing Band 8 Guide", "Academic · PDF", "https://uzarticle.online/pdf"),
        Triple("Essential Grammar Reference", "B1–C1 · PDF", "https://uzarticle.online/pdf"),
        Triple("Speaking Part 2 Cue Cards", "All Levels · PDF", "https://uzarticle.online/pdf")
    )
    Column(modifier = Modifier.fillMaxSize()) {
        EcoTopBar(title = "PDF Library", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(itemsList) { (title, meta, url) ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFDC2626).copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(meta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
