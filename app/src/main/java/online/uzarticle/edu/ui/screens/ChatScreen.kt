package online.uzarticle.edu.ui.screens

import android.widget.Toast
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
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald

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
    onCloseRoom: () -> Unit
) {
    val context = LocalContext.current
    val token = remember { UserStore.getToken(context) }
    var rooms by remember { mutableStateOf<List<ChatRoom>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var globalUsers by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalMessages by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalArticles by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var globalMedia by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            globalUsers = emptyList(); globalMessages = emptyList(); globalArticles = emptyList(); globalMedia = emptyList()
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(250)
        ArticleApi.globalSearch(
            context = context,
            query = q,
            onResult = { u, m, a, med ->
                globalUsers = u; globalMessages = m; globalArticles = a; globalMedia = med
            },
            onError = {}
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
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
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
                            "Search chats...",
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

        // Telegram Folder Tabs / Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "all" to "All Chats",
                "ai" to "UzFPS AI",
                "bot" to "Bots",
                "support" to "Support",
                "channel" to "Channels"
            ).forEach { (key, label) ->
                val selected = selectedFilter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )
                        .clickable { selectedFilter = key }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredRooms, key = { it.id }) { room ->
                TelegramChatRow(room = room, onClick = { onOpenRoom(room) })
                HorizontalDivider(
                    modifier = Modifier.padding(start = 78.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }
            if (!loading && filteredRooms.isEmpty()) {
                item(key = "empty_rooms") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching chats" else "No chats yet",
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

@Composable
private fun ChatRoomConversationScreen(
    room: ChatRoom,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val style = roomStyle(room)
    var messages by remember(room.id) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by remember(room.id) { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var loading by remember(room.id) { mutableStateOf(true) }
    var errorMsg by remember(room.id) { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    fun loadMessages() {
        loading = true
        errorMsg = null
        ArticleApi.fetchChatMessages(
            context = context,
            roomId = room.id,
            onResult = { list -> messages = list; loading = false },
            onError = { msg -> errorMsg = msg; loading = false }
        )
    }

    fun sendText(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || sending) return
        sending = true
        draft = ""
        ArticleApi.sendChatMessage(
            context = context,
            roomId = room.id,
            text = clean,
            onResult = { msg ->
                if (msg != null) messages = messages + msg
                sending = false
            },
            onError = { err ->
                sending = false
                draft = clean
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            },
            onReply = { reply ->
                messages = messages + reply
            }
        )
    }

    LaunchedEffect(room.id) { loadMessages() }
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
                        .background(Brush.linearGradient(style.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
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
                            "No messages yet. Say hello or pick a prompt below.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            TelegramBubble(msg = msg, accent = style.accent)
                        }
                    }
                }
            }
        }

        // Telegram-style floating input bar
        Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    if (draft.isEmpty()) {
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
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        ),
                        cursorBrush = SolidColor(BrandBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(8.dp))
                val canSend = draft.trim().isNotEmpty() && !sending
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (canSend) BrandBlue else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = canSend) { sendText(draft) },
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
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelegramBubble(msg: ChatMessage, accent: Color) {
    val isMine = msg.isMine
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 5.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 5.dp, bottomEnd = 18.dp)
    }
    val bubbleBg = if (isMine) Color(0xFF2563EB) else MaterialTheme.colorScheme.surface
    val textFg = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
    val metaFg = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(bubbleShape)
                .background(bubbleBg)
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
                Text(
                    text = msg.text,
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
        }
    }
}
