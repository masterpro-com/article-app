package online.uzarticle.edu.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.runtime.DisposableEffect
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import online.uzarticle.edu.data.TinyAsrEngine
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.R
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ChatMessage
import online.uzarticle.edu.data.ChatRoom
import online.uzarticle.edu.data.UserStore
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import online.uzarticle.edu.ui.components.RichFormatToolbarContainer
import online.uzarticle.edu.ui.components.RichFormatVisualTransformation
import online.uzarticle.edu.ui.components.applyRichFormat
import online.uzarticle.edu.ui.components.buildRichAnnotatedText
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import online.uzarticle.edu.data.ChatCacheStore
import online.uzarticle.edu.data.PublicProfileData
import online.uzarticle.edu.ui.components.ChatCustomEmojiPicker
import online.uzarticle.edu.ui.components.CombinedChatInputTransformation
import online.uzarticle.edu.ui.components.FirstRunMotionHint
import online.uzarticle.edu.ui.components.buildRichWithCustomEmoji
import online.uzarticle.edu.ui.components.rememberCustomEmojiInlineContent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.floatingGlassChip
import online.uzarticle.edu.ui.theme.floatingGlassPill

private data class RoomStyle(
    val icon: ImageVector,
    val gradient: List<Color>,
    val accent: Color,
    val verified: Boolean,
    val statusText: String
)

private fun roomStyle(room: ChatRoom): RoomStyle {
    return when (room.type.lowercase()) {
        "channel" -> RoomStyle(
            icon = Icons.Rounded.Campaign,
            gradient = listOf(Color(0xFF0284C7), Color(0xFF38BDF8)),
            accent = Color(0xFF0284C7),
            verified = true,
            statusText = "official channel"
        )
        "support" -> RoomStyle(
            icon = Icons.Rounded.SupportAgent,
            gradient = listOf(Color(0xFF059669), Color(0xFF34D399)),
            accent = Color(0xFF059669),
            verified = true,
            statusText = "support team"
        )
        "dm", "direct" -> RoomStyle(
            icon = Icons.Rounded.Person,
            gradient = listOf(Color(0xFF2563EB), Color(0xFF60A5FA)),
            accent = Color(0xFF2563EB),
            verified = false,
            statusText = if (room.subtitle.isNotBlank()) room.subtitle else "direct message"
        )
        "ai" -> RoomStyle(
            icon = Icons.Rounded.AutoAwesome,
            gradient = listOf(Color(0xFF7C3AED), Color(0xFFA78BFA)),
            accent = Color(0xFF7C3AED),
            verified = true,
            statusText = "UzFPS AI · online"
        )
        else -> {
            if (room.id.contains("wallet")) {
                RoomStyle(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    gradient = listOf(Color(0xFFD97706), Color(0xFFFBBF24)),
                    accent = Color(0xFFD97706),
                    verified = true,
                    statusText = "bot"
                )
            } else {
                RoomStyle(
                    icon = Icons.Rounded.SmartToy,
                    gradient = listOf(Color(0xFF0891B2), Color(0xFF22D3EE)),
                    accent = Color(0xFF0891B2),
                    verified = true,
                    statusText = "bot"
                )
            }
        }
    }
}

private fun formatShortTime(raw: String): String {
    if (raw.isBlank()) return ""
    val tIdx = raw.indexOf('T')
    return if (tIdx != -1 && raw.length >= tIdx + 6) raw.substring(tIdx + 1, tIdx + 6) else raw.take(10)
}

@Composable
fun ChatScreen(
    openedRoom: ChatRoom?,
    onOpenRoom: (ChatRoom) -> Unit,
    onCloseRoom: () -> Unit,
    onOpenProfile: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val token = remember { UserStore.getToken(context) }
    var rooms by remember { mutableStateOf(ChatCacheStore.loadRooms(context)) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    val myUsername = remember { UserStore.getUsername(context).trim().removePrefix("@").lowercase() }
    var globalSearching by remember { mutableStateOf(false) }
    var openingDmId by remember { mutableStateOf<String?>(null) }
    var globalUsers by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalMessages by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalArticles by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalMedia by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            globalSearching = false
            globalUsers = emptyList(); globalMessages = emptyList(); globalArticles = emptyList(); globalMedia = emptyList()
            return@LaunchedEffect
        }
        globalSearching = true
        delay(250)
        ArticleApi.globalSearch(
            context = context,
            query = q,
            onResult = { u, m, a, med ->
                globalUsers = u; globalMessages = m; globalArticles = a; globalMedia = med
                globalSearching = false
            },
            onError = {
                globalSearching = false
            }
        )
    }

    fun loadRooms() {
        if (token.isBlank()) return
        loading = true
        errorMsg = null
        ArticleApi.fetchChatRooms(
            context = context,
            onResult = { list -> rooms = list; loading = false },
            onError = { msg -> errorMsg = msg; loading = false }
        )
    }

    LaunchedEffect(token) {
        if (token.isNotBlank()) loadRooms()
    }

    if (openedRoom != null) {
        ChatRoomConversationScreen(
            room = openedRoom,
            onBack = {
                onCloseRoom()
                loadRooms()
            }
        )
        return
    }

    val filteredRooms = remember(rooms, searchQuery, selectedFilter) {
        rooms.filter { room ->
            val matchFilter = when (selectedFilter) {
                "all" -> true
                "dm" -> room.type.equals("dm", true) || room.type.equals("direct", true)
                "ai" -> room.type.equals("ai", true)
                "bot" -> room.type.equals("bot", true)
                "support" -> room.type.equals("support", true)
                "channel" -> room.type.equals("channel", true)
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchSearch = q.isEmpty() ||
                room.title.lowercase().contains(q) ||
                room.subtitle.lowercase().contains(q) ||
                room.lastMessage.lowercase().contains(q)
            matchFilter && matchSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Telegram-style Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .floatingGlassPill(shape = RoundedCornerShape(22.dp), elevation = 5.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            "Search chats or @username...",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(BrandBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp).clickable { searchQuery = "" }
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            if (loading) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            } else {
                IconButton(onClick = { loadRooms() }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                }
            }
        }

        // Sliding Liquid-Glass Folder Tabs Capsule
        val folderTabs = remember {
            listOf(
                "all" to "All Chats",
                "dm" to "Direct",
                "ai" to "UzFPS AI",
                "bot" to "Bots",
                "support" to "Support",
                "channel" to "Channels"
            )
        }
        val tabBounds = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
        val density = LocalDensity.current
        val isDarkTabs = LocalIsDarkTheme.current
        val activeBounds = tabBounds[selectedFilter]
        val targetX = with(density) { (activeBounds?.first ?: 0f).toDp() }
        val targetW = with(density) { (activeBounds?.second ?: 0f).toDp() }
        val animX by animateDpAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
            label = "chatTabX"
        )
        val animW by animateDpAsState(
            targetValue = targetW,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
            label = "chatTabW"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .floatingGlassPill(shape = RoundedCornerShape(22.dp), elevation = 5.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            if (activeBounds != null && targetW > 0.dp) {
                val chipShape = RoundedCornerShape(17.dp)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = animX)
                            .width(animW)
                            .height(31.dp)
                            .clip(chipShape)
                            .background(BrandBlue.copy(alpha = if (isDarkTabs) 0.28f else 0.16f), chipShape)
                            .border(
                                width = 0.8.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        BrandBlue.copy(alpha = if (isDarkTabs) 0.55f else 0.36f),
                                        BrandBlue.copy(alpha = if (isDarkTabs) 0.18f else 0.10f)
                                    )
                                ),
                                shape = chipShape
                            )
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                folderTabs.forEach { (key, label) ->
                    val selected = selectedFilter == key
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "chatTabColor"
                    )
                    val chipInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .height(31.dp)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x
                                val w = coords.size.width.toFloat()
                                if (tabBounds[key]?.first != x || tabBounds[key]?.second != w) {
                                    tabBounds[key] = x to w
                                }
                            }
                            .clip(RoundedCornerShape(17.dp))
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = null
                            ) { selectedFilter = key }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        if (token.isBlank()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Sign in to Chat", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Sign in with your email and password to access your messages.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Column
        }

        if (errorMsg != null) {
            Text(
                text = errorMsg ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        val isSearchingGlobal = searchQuery.trim().length >= 2
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (isSearchingGlobal && globalSearching) {
                item(key = "global_loading") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Searching people and messages...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (isSearchingGlobal && globalUsers.isNotEmpty()) {
                item(key = "hdr_people") {
                    Text(
                        text = "PEOPLE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(globalUsers, key = { "u_" + it.optString("id") }) { u ->
                    val uid = u.optString("id")
                    val name = u.optString("name", "User")
                    val uname = u.optString("username", "")
                    val avUrl = u.optString("avatar_url", "").trim()
                    val bioText = u.optString("bio", "").trim()
                    val verified = u.optBoolean("verified", false)
                    val isMe = myUsername.isNotBlank() && uname.trim().removePrefix("@").lowercase() == myUsername
                    val isOpening = openingDmId == uid
                    val profileHandle = uname.ifBlank { name }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProfile(profileHandle) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF60A5FA)))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avUrl.isNotBlank()) {
                                AsyncImage(
                                    model = avUrl,
                                    contentDescription = name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = name.trim().take(1).uppercase().ifBlank { "U" },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (verified) {
                                    Spacer(Modifier.width(4.dp))
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_telegram_verified),
                                        contentDescription = "Verified",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    bioText.isNotBlank() -> bioText
                                    uname.isNotBlank() -> "@$uname"
                                    else -> "Article Edu user"
                                },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isMe) {
                            Text(
                                text = "You",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        } else if (isOpening) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BrandBlue.copy(alpha = 0.14f))
                                    .clickable {
                                        openingDmId = uid
                                        ArticleApi.openDirectChat(
                                            context = context,
                                            userId = uid,
                                            username = uname,
                                            onResult = { dmRoom ->
                                                openingDmId = null
                                                onOpenRoom(dmRoom)
                                            },
                                            onError = { err ->
                                                openingDmId = null
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Message",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandBlue
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 74.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                }
            }

            if (isSearchingGlobal && filteredRooms.isNotEmpty()) {
                item(key = "hdr_chats") {
                    Text(
                        text = "CHATS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            items(filteredRooms, key = { it.id }) { room ->
                TelegramChatRow(room = room, onClick = { onOpenRoom(room) })
                HorizontalDivider(
                    modifier = Modifier.padding(start = 78.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }

            if (isSearchingGlobal && globalMessages.isNotEmpty()) {
                item(key = "hdr_msgs") {
                    Text(
                        text = "MESSAGES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(globalMessages, key = { "m_" + it.optString("id") }) { m ->
                    val rId = m.optString("room")
                    val sender = m.optString("sender_name", "User")
                    val text = m.optString("text", "")
                    val ts = formatShortTime(m.optString("created_at", ""))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val existing = rooms.firstOrNull { it.id == rId }
                                if (existing != null) onOpenRoom(existing)
                                else onOpenRoom(
                                    ChatRoom(
                                        id = rId,
                                        title = if (rId.startsWith("dm_")) sender else rId,
                                        subtitle = if (rId.startsWith("dm_")) "Direct message" else "Chat",
                                        type = if (rId.startsWith("dm_")) "dm" else "chat",
                                        count = 0,
                                        lastMessage = text,
                                        lastTime = m.optString("created_at", "")
                                    )
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sender, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(
                                text,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (ts.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(ts, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                }
            }

            if (!loading && !globalSearching && filteredRooms.isEmpty() && (!isSearchingGlobal || (globalUsers.isEmpty() && globalMessages.isEmpty()))) {
                item(key = "empty_rooms") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching users or chats" else "No chats yet",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelegramChatRow(room: ChatRoom, onClick: () -> Unit) {
    val style = roomStyle(room)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 52dp circular gradient avatar
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(style.gradient)),
            contentAlignment = Alignment.Center
        ) {
            Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = room.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (style.verified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Rounded.Verified,
                        contentDescription = "Verified",
                        tint = BrandBlue,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                val ts = formatShortTime(room.lastTime)
                if (ts.isNotBlank()) {
                    Text(ts, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (room.lastMessage.isNotBlank()) room.lastMessage else room.subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (room.count > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(style.accent)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${room.count}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private const val REPLY_PREFIX = "\u2063reply:"
private const val REPLY_SEP = "\u2063\n"

private fun encodeReply(replyTo: ChatMessage?, body: String): String {
    if (replyTo == null) return body
    val cleanAuthor = replyTo.senderName.ifBlank { "User" }.replace("|", " ").take(36)
    val (_, rawBody) = decodeReply(replyTo.text)
    val snippet = rawBody.replace("\n", " ").replace("|", " ").trim().take(80)
    return "${REPLY_PREFIX}${cleanAuthor}|${snippet}${REPLY_SEP}$body"
}

private fun decodeReply(full: String): Pair<Pair<String, String>?, String> {
    if (!full.startsWith(REPLY_PREFIX)) return null to full
    val endIdx = full.indexOf(REPLY_SEP)
    if (endIdx < 0) return null to full
    val meta = full.substring(REPLY_PREFIX.length, endIdx)
    val pipeIdx = meta.indexOf('|')
    if (pipeIdx < 0) return null to full.substring(endIdx + REPLY_SEP.length)
    val author = meta.substring(0, pipeIdx)
    val snippet = meta.substring(pipeIdx + 1)
    return (author to snippet) to full.substring(endIdx + REPLY_SEP.length)
}

@Composable
private fun ChatRoomConversationScreen(
    room: ChatRoom,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val style = roomStyle(room)
    var messages by remember(room.id) { mutableStateOf(ChatCacheStore.loadMessages(context, room.id)) }
    var draft by remember(room.id) { mutableStateOf(TextFieldValue("")) }
    var replyToMsg by remember(room.id) { mutableStateOf<ChatMessage?>(null) }
    var editingMsg by remember(room.id) { mutableStateOf<ChatMessage?>(null) }
    var sending by remember { mutableStateOf(false) }
    var loading by remember(room.id) { mutableStateOf(true) }
    var errorMsg by remember(room.id) { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val isDm = room.type.equals("dm", true) || room.type.equals("direct", true) || room.id.startsWith("dm_")
    var partnerProfile by remember(room.id) { mutableStateOf<PublicProfileData?>(null) }
    LaunchedEffect(room.id, isDm) {
        if (isDm && room.title.isNotBlank()) {
            ArticleApi.fetchPublicProfile(
                context = context,
                handle = room.title,
                onResult = { data -> partnerProfile = data }
            )
        }
    }

    // Offline Voice-to-Text state
    var isRecording by remember(room.id) { mutableStateOf(false) }
    var voicePreparing by remember(room.id) { mutableStateOf(false) }
    val stopVoiceFlag = remember(room.id) { AtomicBoolean(false) }
    var voiceBaseDraft by remember(room.id) { mutableStateOf("") }
    var voiceCommitted by remember(room.id) { mutableStateOf("") }

    fun loadMessages(silent: Boolean = false) {
        if (!silent) loading = true
        errorMsg = null
        val afterId = if (silent && messages.isNotEmpty()) messages.last().id else ""
        ArticleApi.fetchChatMessages(
            context = context,
            roomId = room.id,
            after = afterId,
            onResult = { list ->
                if (afterId.isNotBlank()) {
                    if (list.isNotEmpty()) {
                        val merged = (messages + list).distinctBy { it.id }
                        messages = merged
                        ChatCacheStore.saveMessages(context, room.id, merged)
                    }
                } else {
                    messages = list
                    ChatCacheStore.saveMessages(context, room.id, list)
                }
                loading = false
            },
            onError = { msg ->
                if (!silent) errorMsg = msg
                loading = false
            }
        )
    }

    @SuppressLint("MissingPermission")
    fun beginVoiceInput() {
        if (isRecording || voicePreparing) return
        voicePreparing = true
        voiceBaseDraft = draft.text.trim()
        voiceCommitted = ""
        stopVoiceFlag.set(false)
        Thread {
            val main = Handler(Looper.getMainLooper())
            val loadRes = TinyAsrEngine.ensureLoaded(context)
            if (loadRes.isFailure) {
                main.post {
                    voicePreparing = false
                    Toast.makeText(context, "Voice input is not ready yet.", Toast.LENGTH_SHORT).show()
                }
                return@Thread
            }
            val session = TinyAsrEngine.startSession("en")
            if (session == 0L) {
                main.post {
                    voicePreparing = false
                    Toast.makeText(context, "Could not start voice input.", Toast.LENGTH_SHORT).show()
                }
                return@Thread
            }
            val sr = TinyAsrEngine.SAMPLE_RATE
            val minBuf = AudioRecord.getMinBufferSize(
                sr,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sr / 2)
            val recorder = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    sr,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            }.getOrNull()
            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                TinyAsrEngine.closeSession(session)
                main.post {
                    voicePreparing = false
                    Toast.makeText(context, "Microphone could not be started.", Toast.LENGTH_SHORT).show()
                }
                return@Thread
            }
            main.post {
                voicePreparing = false
                isRecording = true
            }
            val shortBuf = ShortArray(sr / 5)
            val floatBuf = FloatArray(shortBuf.size)
            runCatching { recorder.startRecording() }
            while (!stopVoiceFlag.get()) {
                val n = recorder.read(shortBuf, 0, shortBuf.size)
                if (n > 0) {
                    for (i in 0 until n) floatBuf[i] = shortBuf[i] / 32768f
                    val chunk = if (n == floatBuf.size) floatBuf else floatBuf.copyOf(n)
                    val ev = TinyAsrEngine.parseEvents(TinyAsrEngine.pushAudio(session, chunk))
                    if (ev.committedAppend.isNotEmpty() || ev.partial != null) {
                        main.post {
                            if (ev.committedAppend.isNotEmpty()) {
                                voiceCommitted = if (voiceCommitted.isBlank()) ev.committedAppend
                                else "$voiceCommitted ${ev.committedAppend}"
                            }
                            val live = listOf(voiceCommitted, ev.partial.orEmpty())
                                .filter { it.isNotBlank() }.joinToString(" ").trim()
                            val combinedLive = listOf(voiceBaseDraft, live)
                                .filter { it.isNotBlank() }.joinToString(" ").trim()
                            draft = TextFieldValue(combinedLive, TextRange(combinedLive.length))
                        }
                    }
                }
            }
            runCatching { recorder.stop(); recorder.release() }
            val finEv = TinyAsrEngine.parseEvents(TinyAsrEngine.finishSession(session))
            TinyAsrEngine.closeSession(session)
            main.post {
                val replacedText = finEv.replaceAll
                val finalSpoken = when {
                    !replacedText.isNullOrBlank() -> replacedText
                    finEv.committedAppend.isNotEmpty() ->
                        if (voiceCommitted.isBlank()) finEv.committedAppend
                        else "$voiceCommitted ${finEv.committedAppend}"
                    else -> voiceCommitted
                }.trim()
                if (finalSpoken.isNotBlank()) {
                    val combinedFinal = listOf(voiceBaseDraft, finalSpoken)
                        .filter { it.isNotBlank() }.joinToString(" ").trim()
                    draft = TextFieldValue(combinedFinal, TextRange(combinedFinal.length))
                }
                isRecording = false
            }
        }.start()
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) beginVoiceInput()
        else Toast.makeText(context, "Microphone permission is needed for voice input.", Toast.LENGTH_SHORT).show()
    }

    DisposableEffect(room.id) {
        onDispose {
            stopVoiceFlag.set(true)
        }
    }

    fun sendText(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || sending) return
        val editTarget = editingMsg
        if (editTarget != null) {
            sending = true
            val (origQuote, _) = decodeReply(editTarget.text)
            val rebuilt = if (origQuote != null) {
                "${REPLY_PREFIX}${origQuote.first}|${origQuote.second}${REPLY_SEP}$clean"
            } else clean
            draft = TextFieldValue("")
            editingMsg = null
            ArticleApi.editChatMessage(
                context = context,
                roomId = room.id,
                messageId = editTarget.id,
                text = rebuilt,
                onResult = { updated ->
                    if (updated != null) {
                        messages = messages.map { if (it.id == updated.id) updated else it }
                    } else {
                        messages = messages.map { if (it.id == editTarget.id) it.copy(text = rebuilt) else it }
                    }
                    sending = false
                    Toast.makeText(context, "Message updated", Toast.LENGTH_SHORT).show()
                },
                onError = { err ->
                    sending = false
                    editingMsg = editTarget
                    draft = TextFieldValue(clean, TextRange(clean.length))
                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                }
            )
            return
        }

        sending = true
        val payloadText = encodeReply(replyToMsg, clean)
        val prevReply = replyToMsg
        replyToMsg = null
        draft = TextFieldValue("")
        ArticleApi.sendChatMessage(
            context = context,
            roomId = room.id,
            text = payloadText,
            onResult = { msg ->
                if (msg != null) messages = messages + msg
                sending = false
            },
            onError = { err ->
                sending = false
                replyToMsg = prevReply
                draft = TextFieldValue(clean, TextRange(clean.length))
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            },
            onReply = { reply ->
                messages = messages + reply
            }
        )
    }

    LaunchedEffect(room.id) {
        loadMessages(silent = false)
        if (isDm) {
            while (true) {
                delay(4000)
                loadMessages(silent = true)
            }
        }
    }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = remember(room.type) {
        when (room.type.lowercase()) {
            "ai" -> listOf("Check my grammar", "IELTS Writing tips", "5 new B2 words")
            "support" -> listOf("Account help", "Sync question", "Feature request")
            else -> listOf("/start", "/help")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Telegram-style Top Conversation Header
        Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(style.gradient))
                        .clickable(enabled = isDm) {
                            onOpenProfile(partnerProfile?.username?.ifBlank { room.title } ?: room.title)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val pAv = partnerProfile?.avatarUrl.orEmpty()
                    if (isDm && pAv.isNotBlank()) {
                        AsyncImage(
                            model = pAv,
                            contentDescription = room.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else if (isDm) {
                        Text(
                            text = room.title.trim().take(1).uppercase().ifBlank { "U" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = isDm) {
                            onOpenProfile(partnerProfile?.username?.ifBlank { room.title } ?: room.title)
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = room.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (style.verified) {
                            Spacer(Modifier.width(4.dp))
                            Image(painter = painterResource(id = R.drawable.ic_telegram_verified), contentDescription = "Verified", modifier = Modifier.size(15.dp))
                        }
                    }
                    Text(
                        text = style.statusText,
                        fontSize = 12.sp,
                        color = if (room.type.equals("ai", true)) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { loadMessages() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                }
            }
        }

        // Messages area
        val patternColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.045f)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .drawBehind {
                    val step = 64.dp.toPx()
                    val rSmall = 3.dp.toPx()
                    val dSize = 9.dp.toPx()
                    var rowIdx = 0
                    var y = 0f
                    while (y < size.height + step) {
                        var x = if (rowIdx % 2 == 0) 0f else step / 2f
                        while (x < size.width + step) {
                            drawCircle(color = patternColor, radius = rSmall, center = Offset(x, y))
                            val p = Path().apply {
                                moveTo(x + step * 0.5f, y + step * 0.25f - dSize)
                                lineTo(x + step * 0.5f + dSize, y + step * 0.25f)
                                lineTo(x + step * 0.5f, y + step * 0.25f + dSize)
                                lineTo(x + step * 0.5f - dSize, y + step * 0.25f)
                                close()
                            }
                            drawPath(path = p, color = patternColor, style = Stroke(width = 1.2.dp.toPx()))
                            x += step
                        }
                        y += step
                        rowIdx++
                    }
                }
        ) {
            when {
                loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    }
                }
                errorMsg != null && messages.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(errorMsg ?: "Error loading messages", color = MaterialTheme.colorScheme.error)
                    }
                }
                messages.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(style.gradient)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(room.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isDm) "No messages yet. Say hello!" else "No messages yet. Say hello or pick a prompt below.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isDm) {
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickPrompts.forEach { p ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(style.accent.copy(alpha = 0.14f))
                                            .clickable { sendText(p) }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(p, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = style.accent)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            TelegramBubble(
                                msg = msg,
                                accent = style.accent,
                                onReply = {
                                    editingMsg = null
                                    replyToMsg = msg
                                },
                                onEdit = {
                                    replyToMsg = null
                                    editingMsg = msg
                                    val (_, bodyOnly) = decodeReply(msg.text)
                                    draft = TextFieldValue(bodyOnly, TextRange(bodyOnly.length))
                                }
                            )
                        }
                    }
                }
            }
        }

        // Telegram-style floating input bar with Voice-to-Text
        Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val activeReply = replyToMsg
                val activeEdit = editingMsg
                if (activeReply != null || activeEdit != null) {
                    val isEditBanner = activeEdit != null
                    val (_, previewRaw) = decodeReply((activeEdit ?: activeReply)!!.text)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BrandBlue.copy(alpha = 0.10f))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isEditBanner) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEditBanner) "Editing message" else "Reply to ${activeReply?.senderName?.ifBlank { "User" }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue
                            )
                            Text(
                                text = previewRaw.replace("\n", " "),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                replyToMsg = null
                                if (isEditBanner) {
                                    editingMsg = null
                                    draft = TextFieldValue("")
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (isRecording || voicePreparing) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (voicePreparing) "Preparing voice input..." else "Listening... tap stop when done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFDC2626)
                        )
                    }
                }
                FirstRunMotionHint(
                    tipKey = "tip_chat_v1",
                    title = "Custom Emoji & Rich Text",
                    message = "Tap the smile button for 32 custom emojis, or select text for Bold, Italic, and Spoiler.",
                    icon = Icons.Rounded.SentimentSatisfied,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
                val isPlusUser = remember { UserStore.isPremium(context) }
                val keyboardController = LocalSoftwareKeyboardController.current
                var showEmojiPicker by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val richTransform = remember {
                        RichFormatVisualTransformation(
                            spoilerBg = Color(0xFF64748B).copy(alpha = 0.55f),
                            monoBg = Color(0xFF64748B).copy(alpha = 0.18f)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        RichFormatToolbarContainer(
                            onApplyFormat = { style ->
                                draft = applyRichFormat(draft, style)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .floatingGlassPill(shape = RoundedCornerShape(24.dp), elevation = 4.dp)
                                    .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (showEmojiPicker) Icons.Rounded.Keyboard else Icons.Rounded.SentimentSatisfied,
                                    contentDescription = "Custom Emoji",
                                    tint = if (showEmojiPicker) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            showEmojiPicker = !showEmojiPicker
                                            if (showEmojiPicker) keyboardController?.hide()
                                            else keyboardController?.show()
                                        }
                                        .padding(2.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (draft.text.isEmpty()) {
                                        Text(
                                            "Message",
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    BasicTextField(
                                        value = draft,
                                        onValueChange = { draft = it },
                                        maxLines = 4,
                                        visualTransformation = remember(richTransform) { CombinedChatInputTransformation(richTransform) },
                                        textStyle = TextStyle(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.sp
                                        ),
                                        cursorBrush = SolidColor(BrandBlue),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isRecording -> Color(0xFFEF4444)
                                    voicePreparing -> BrandBlue.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .clickable(enabled = !voicePreparing && !sending) {
                                if (isRecording) {
                                    stopVoiceFlag.set(true)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) beginVoiceInput()
                                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            voicePreparing -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BrandBlue
                            )
                            isRecording -> Icon(
                                Icons.Rounded.Stop,
                                contentDescription = "Stop voice input",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            else -> Icon(
                                Icons.Rounded.Mic,
                                contentDescription = "Voice input",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    val canSend = draft.text.trim().isNotEmpty() && !sending
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (canSend) BrandBlue else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(enabled = canSend) {
                                if (isRecording) stopVoiceFlag.set(true)
                                sendText(draft.text)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (sending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                if (editingMsg != null) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (showEmojiPicker) {
                    ChatCustomEmojiPicker(
                        isPremium = isPlusUser,
                        onInsertEmoji = { token ->
                            val cur = draft.text
                            val sel = draft.selection.end.coerceIn(0, cur.length)
                            val next = cur.substring(0, sel) + token + cur.substring(sel)
                            draft = TextFieldValue(
                                text = next,
                                selection = TextRange(sel + token.length)
                            )
                        },
                        onBackspace = {
                            val cur = draft.text
                            if (cur.isNotEmpty()) {
                                val sel = draft.selection.end.coerceIn(0, cur.length)
                                if (sel > 0) {
                                    // Delete full [ce:...] token if cursor is right after it
                                    val before = cur.substring(0, sel)
                                    val m = Regex("\\[ce:[a-z0-9_]+]$").find(before)
                                    val cutFrom = m?.range?.first ?: (sel - 1)
                                    val next = cur.substring(0, cutFrom) + cur.substring(sel)
                                    draft = TextFieldValue(
                                        text = next,
                                        selection = TextRange(cutFrom)
                                    )
                                }
                            }
                        },
                        onLockedTap = {
                            Toast.makeText(
                                context,
                                "Official Article emoji are available with Article Edu Plus.",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TelegramBubble(
    msg: ChatMessage,
    accent: Color,
    onReply: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    val context = LocalContext.current
    var menuOpen by remember(msg.id) { mutableStateOf(false) }
    val (replyQuote, bodyText) = remember(msg.text) { decodeReply(msg.text) }
    val isMine = msg.isMine
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 5.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 5.dp, bottomEnd = 18.dp)
    }
    val bubbleBg = if (isMine) Color(0xFF2563EB) else MaterialTheme.colorScheme.surface
    val textFg = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
    val metaFg = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant

    var spoilerRevealed by remember(msg.id) { mutableStateOf(false) }
    val hasSpoiler = remember(bodyText) { bodyText.contains("||") }
    val inlineEmoji = rememberCustomEmojiInlineContent()
    val richMsg = remember(bodyText, spoilerRevealed, isMine) {
        buildRichWithCustomEmoji(
            raw = bodyText,
            revealSpoilers = spoilerRevealed,
            spoilerBg = if (isMine) Color.White.copy(alpha = 0.36f) else Color(0xFF64748B).copy(alpha = 0.45f),
            monoBg = if (isMine) Color.White.copy(alpha = 0.18f) else Color(0xFF64748B).copy(alpha = 0.18f)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(bubbleShape)
                .background(bubbleBg)
                .clickable {
                    if (hasSpoiler && !spoilerRevealed) {
                        spoilerRevealed = true
                    } else {
                        menuOpen = true
                    }
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column {
                if (!isMine && msg.senderName.isNotBlank()) {
                    Text(
                        text = msg.senderName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.height(1.dp))
                }
                if (replyQuote != null) {
                    Row(
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMine) Color.White.copy(alpha = 0.16f) else accent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isMine) Color.White else accent)
                        )
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(
                                text = replyQuote.first,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMine) Color.White else accent,
                                maxLines = 1
                            )
                            Text(
                                text = replyQuote.second,
                                fontSize = 11.sp,
                                color = if (isMine) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = richMsg,
                    inlineContent = inlineEmoji,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = textFg
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatShortTime(msg.createdAt),
                        fontSize = 10.sp,
                        color = metaFg
                    )
                    if (isMine) {
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = metaFg,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Reply") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null) },
                    onClick = { menuOpen = false; onReply() }
                )
                if (isMine) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Copy") },
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                    onClick = {
                        menuOpen = false
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Message", bodyText))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Share") },
                    leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                    onClick = {
                        menuOpen = false
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, bodyText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share message"))
                    }
                )
            }
        }
    }
}
