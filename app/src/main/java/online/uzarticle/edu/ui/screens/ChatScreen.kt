package online.uzarticle.edu.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.R
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.ChatMessage
import online.uzarticle.edu.data.ChatRoom
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.RawGifIcon
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald

@Composable
fun ChatScreen(
    openedRoom: ChatRoom?,
    onOpenRoom: (ChatRoom) -> Unit,
    onCloseRoom: () -> Unit
) {
    val context = LocalContext.current
    var token by remember { mutableStateOf(UserStore.getToken(context)) }
    var tokenInput by remember { mutableStateOf(token) }
    var rooms by remember { mutableStateOf<List<ChatRoom>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (token.isBlank()) {
            item(key = "token_gate") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(BrandBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Connect 24/7 Chat API", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Paste your Bearer token or sign in via @UzArticleBot", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            label = { Text("Bearer Token") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                modifier = Modifier.weight(1f),
                                enabled = tokenInput.trim().length >= 8,
                                onClick = {
                                    val clean = tokenInput.trim()
                                    UserStore.setToken(context, clean)
                                    token = clean
                                    loadRooms()
                                }
                            ) { Text("Connect") }
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleBot?start=edu_login")))
                                    }
                                }
                            ) { Text("@UzArticleBot") }
                        }
                    }
                }
            }
        } else {
            item(key = "rooms_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (UserStore.getDisplayName(context).isNotBlank()) "Chats • ${UserStore.getDisplayName(context)}" else "Chats (24/7 API)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = { loadRooms() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                        }
                    }
                }
            }
        }

        if (errorMsg != null) {
            item(key = "chat_err") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(errorMsg ?: "Error", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Check token in Settings or re-deploy api-uzarticle-worker-v2.js.",
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        items(rooms, key = { it.id }) { room ->
            ChatRoomCard(room = room) { onOpenRoom(room) }
        }

        item(key = "tg_channel_btn") {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/UzArticleOnline")))
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Official @UzArticleOnline")
            }
        }
    }
}

@Composable
private fun ChatRoomCard(room: ChatRoom, onClick: () -> Unit) {
    val (icon, tint) = when (room.id) {
        "channel" -> Icons.Rounded.Campaign to BrandBlue
        "support" -> Icons.Rounded.SupportAgent to BrandEmerald
        "ai" -> Icons.Rounded.AutoAwesome to Color(0xFF8B5CF6)
        "wallet_bot" -> Icons.Rounded.AccountBalanceWallet to Color(0xFFF59E0B)
        "article_bot" -> Icons.Rounded.SmartToy to Color(0xFF0EA5E9)
        else -> Icons.Rounded.Forum to BrandBlue
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(room.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = if (room.lastMessage.isNotBlank()) room.lastMessage else room.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (room.count > 0) {
                Box(
                    modifier = Modifier.clip(CircleShape).background(tint.copy(alpha = 0.18f)).padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("${room.count}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tint)
                }
                Spacer(Modifier.width(6.dp))
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChatRoomConversationScreen(
    room: ChatRoom,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var messages by remember(room.id) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by remember(room.id) { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var sendAnimTrigger by remember(room.id) { mutableStateOf(0) }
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

    LaunchedEffect(room.id) { loadMessages() }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.size - 1)
        }
    }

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
            Column(modifier = Modifier.weight(1f)) {
                Text(room.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(room.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            IconButton(onClick = { loadMessages() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        }

        if (loading && messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        } else if (errorMsg != null && messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(errorMsg ?: "Unable to load messages", color = MaterialTheme.colorScheme.error)
            }
        } else if (messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No messages yet. Start a conversation below.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (msg.isMine) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                if (!msg.isMine && msg.senderName.isNotBlank()) {
                                    Text(
                                        text = msg.senderName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandEmerald
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    color = if (msg.isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (msg.createdAt.length >= 16) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = msg.createdAt.substring(11, 16),
                                        fontSize = 10.sp,
                                        color = (if (msg.isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.7f),
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Write a message...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                enabled = draft.isNotBlank() && !sending,
                onClick = {
                    val text = draft.trim()
                    draft = ""
                    sending = true
                    sendAnimTrigger += 1
                    ArticleApi.sendChatMessage(
                        context = context,
                        roomId = room.id,
                        text = text,
                        onResult = { created ->
                            sending = false
                            if (created != null) messages = messages + created
                            else loadMessages()
                        },
                        onError = { err ->
                            sending = false
                            draft = text
                            Toast.makeText(context, "Send failed: $err", Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (draft.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                RawGifIcon(
                    resId = R.raw.anim_send,
                    fallbackIcon = Icons.AutoMirrored.Rounded.Send,
                    tint = Color.White,
                    playTrigger = sendAnimTrigger,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
