package online.uzarticle.edu.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val WC_BASE = "https://eduapi.uzarticle.online"

private data class WcPlayer(
    val userId: String,
    val name: String,
    val alive: Boolean,
    val strikes: Int,
    val score: Int,
    val bonusXp: Int,
    val wordsPlayed: Int
)

private data class WcRoom(
    val code: String,
    val mode: String,
    val maxPlayers: Int,
    val status: String,
    val version: Int,
    val round: Int,
    val direction: Int,
    val currentLetter: String,
    val turnEndsAtMs: Long,
    val twistId: String,
    val twistLabel: String,
    val lastWord: String,
    val lastEvent: String,
    val recentWords: List<String>,
    val winnerId: String,
    val winnerName: String,
    val hostId: String,
    val myUserId: String,
    val activeUserId: String,
    val activeUserName: String,
    val shareUrl: String,
    val players: List<WcPlayer>
)

private fun parseWcRoom(o: JSONObject?): WcRoom? {
    o ?: return null
    val pArr = o.optJSONArray("players") ?: JSONArray()
    val players = List(pArr.length()) { i ->
        val p = pArr.optJSONObject(i) ?: JSONObject()
        WcPlayer(
            userId = p.optString("user_id"),
            name = p.optString("display_name", "Player"),
            alive = p.optBoolean("alive", true),
            strikes = p.optInt("strikes", 0),
            score = p.optInt("score", 0),
            bonusXp = p.optInt("bonus_xp", 0),
            wordsPlayed = p.optInt("words_played", 0)
        )
    }
    val rwArr = o.optJSONArray("recent_words") ?: JSONArray()
    val recent = List(rwArr.length()) { i -> rwArr.optString(i) }.filter { it.isNotBlank() }
    return WcRoom(
        code = o.optString("code"),
        mode = o.optString("mode", "classic"),
        maxPlayers = o.optInt("max_players", 6),
        status = o.optString("status", "waiting"),
        version = o.optInt("version", 1),
        round = o.optInt("round", 1),
        direction = o.optInt("direction", 1),
        currentLetter = o.optString("current_letter", "a"),
        turnEndsAtMs = o.optLong("turn_ends_at_ms", 0L),
        twistId = o.optString("twist_id", "normal"),
        twistLabel = o.optString("twist_label", "Standard Round"),
        lastWord = o.optString("last_word", ""),
        lastEvent = o.optString("last_event", ""),
        recentWords = recent,
        winnerId = o.optString("winner_id", ""),
        winnerName = o.optString("winner_name", ""),
        hostId = o.optString("host_id", ""),
        myUserId = o.optString("my_user_id", ""),
        activeUserId = o.optString("active_user_id", ""),
        activeUserName = o.optString("active_user_name", ""),
        shareUrl = o.optString("share_url", "https://go.uzarticle.online/w/${o.optString("code")}"),
        players = players
    )
}

private fun wcRequest(
    token: String,
    method: String,
    path: String,
    body: JSONObject? = null
): Pair<Int, JSONObject> {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL("$WC_BASE$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        code to (runCatching { JSONObject(text) }.getOrNull() ?: JSONObject().put("error", "Server error"))
    } catch (e: Exception) {
        0 to JSONObject().put("error", e.message ?: "Connection failed.")
    } finally {
        conn?.disconnect()
    }
}

@Composable
fun WordChainArenaScreen(
    initialRoomCode: String = "",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val token = remember { UserStore.getToken(context) }
    var myId by remember { mutableStateOf("") }

    var selectedMode by remember { mutableStateOf("experimental") }
    var maxPlayersSlider by remember { mutableFloatStateOf(6f) }
    var joinCodeInput by remember { mutableStateOf(initialRoomCode.uppercase()) }
    var room by remember { mutableStateOf<WcRoom?>(null) }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var bonusBanner by remember { mutableStateOf("") }
    var wordInput by remember { mutableStateOf("") }
    var myTurnStartedMs by remember { mutableLongStateOf(0L) }
    var secondsLeft by remember { mutableIntStateOf(0) }

    fun openRoomByCode(code: String) {
        val clean = code.trim().uppercase()
        if (clean.length < 4) return
        if (token.isBlank()) {
            errorMsg = "Please sign in first to play."
            return
        }
        busy = true
        errorMsg = ""
        scope.launch {
            val (codeHttp, json) = withContext(Dispatchers.IO) {
                wcRequest(token, "POST", "/v1/word-chain/rooms/$clean/join", JSONObject())
            }
            busy = false
            val parsed = parseWcRoom(json.optJSONObject("room"))
            if (codeHttp in 200..299 && parsed != null) {
                room = parsed
            } else {
                errorMsg = json.optString("error", "Could not join room.")
            }
        }
    }

    LaunchedEffect(initialRoomCode) {
        if (initialRoomCode.isNotBlank()) openRoomByCode(initialRoomCode)
    }

    // Lightweight delta polling every 1.5s while in a room
    LaunchedEffect(room?.myUserId) {
        val uid = room?.myUserId.orEmpty()
        if (uid.isNotBlank()) myId = uid
    }

    LaunchedEffect(room?.code, room?.status) {
        val r = room ?: return@LaunchedEffect
        if (r.status == "finished") return@LaunchedEffect
        while (true) {
            delay(1500L)
            val cur = room ?: break
            val (httpCode, json) = withContext(Dispatchers.IO) {
                wcRequest(token, "GET", "/v1/word-chain/rooms/${cur.code}?v=${cur.version}")
            }
            if (httpCode in 200..299 && !json.optBoolean("unchanged", false)) {
                parseWcRoom(json.optJSONObject("room"))?.let { updated ->
                    room = updated
                    if (updated.status == "finished") return@LaunchedEffect
                }
            }
        }
    }

    // Track exact time my turn started (for anti-paste speed check) + smooth local countdown
    LaunchedEffect(room?.activeUserId, room?.turnEndsAtMs, room?.status) {
        val r = room ?: return@LaunchedEffect
        if (r.status == "active" && r.activeUserId == myId) {
            myTurnStartedMs = System.currentTimeMillis()
        }
        while (r.status == "active" && r.turnEndsAtMs > 0L) {
            val rem = ((r.turnEndsAtMs - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
            secondsLeft = rem
            delay(250L)
        }
    }

    fun submitWord() {
        val r = room ?: return
        val w = wordInput.trim().lowercase()
        if (w.length < 3) {
            errorMsg = "Enter at least 3 letters."
            return
        }
        val elapsed = if (myTurnStartedMs > 0L) System.currentTimeMillis() - myTurnStartedMs else 0L
        busy = true
        errorMsg = ""
        scope.launch {
            val (httpCode, json) = withContext(Dispatchers.IO) {
                wcRequest(
                    token, "POST", "/v1/word-chain/rooms/${r.code}/move",
                    JSONObject().put("word", w).put("elapsed_ms", elapsed)
                )
            }
            busy = false
            if (httpCode in 200..299) {
                wordInput = ""
                parseWcRoom(json.optJSONObject("room"))?.let { room = it }
                val note = json.optString("bonus_note", "")
                val attack = json.optBoolean("attack", false)
                bonusBanner = listOf(
                    if (note.isNotBlank()) note else "",
                    if (attack) "Check! -2s to next player!" else ""
                ).filter { it.isNotBlank() }.joinToString(" · ")
                if (bonusBanner.isNotBlank()) {
                    Toast.makeText(context, bonusBanner, Toast.LENGTH_SHORT).show()
                }
            } else {
                errorMsg = json.optString("error", "Invalid word.")
            }
        }
    }

    fun shareExternal(r: WcRoom) {
        val modeLabel = if (r.mode == "experimental") "Experimental" else "Classic"
        val txt = "Join my Word Chain Arena ($modeLabel, up to ${r.maxPlayers} players)!\nRoom code: ${r.code}\n${r.shareUrl}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, txt)
        }
        context.startActivity(Intent.createChooser(intent, "Share Room Invite"))
    }

    fun shareToChat(r: WcRoom) {
        val modeLabel = if (r.mode == "experimental") "Experimental" else "Classic"
        val msg = "Join my Word Chain Arena match! Mode: $modeLabel · Code: ${r.code} · ${r.shareUrl}"
        ArticleApi.sendChatMessage(
            context = context,
            roomId = "general",
            text = msg,
            onResult = { Toast.makeText(context, "Invite sent to General Chat!", Toast.LENGTH_SHORT).show() },
            onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        )
    }

    BackHandler {
        if (room != null) {
            val curCode = room!!.code
            room = null
            scope.launch(Dispatchers.IO) { wcRequest(token, "POST", "/v1/word-chain/rooms/$curCode/leave", JSONObject()) }
        } else {
            onBack()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (room != null) {
                        val curCode = room!!.code
                        room = null
                        scope.launch(Dispatchers.IO) { wcRequest(token, "POST", "/v1/word-chain/rooms/$curCode/leave", JSONObject()) }
                    } else onBack()
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (room == null) "Word Chain Arena" else "Room ${room!!.code}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (room == null) "2–10 players · Real-time English duel"
                        else "${room!!.mode.replaceFirstChar { it.uppercase() }} · Round ${room!!.round}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (room != null) {
                    IconButton(onClick = { shareToChat(room!!) }) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Invite in Chat")
                    }
                    IconButton(onClick = { shareExternal(room!!) }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share Invite Link")
                    }
                }
            }
        }

        val currentRoom = room
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentRoom == null) {
                // LOBBY
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Choose Mode", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = selectedMode == "classic",
                                    onClick = { selectedMode = "classic" },
                                    label = { Text("Classic") }
                                )
                                FilterChip(
                                    selected = selectedMode == "experimental",
                                    onClick = { selectedMode = "experimental" },
                                    label = { Text("Experimental") }
                                )
                            }
                            Text(
                                text = if (selectedMode == "experimental")
                                    "Escalating rounds, attack letters (Q/X/Z/J/K cut -2s), and random twists every round!"
                                else
                                    "Clean English word chain duel with instant long-word bonuses and speed rounds.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("Max Players: ${maxPlayersSlider.toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Slider(
                                value = maxPlayersSlider,
                                onValueChange = { maxPlayersSlider = it },
                                valueRange = 2f..10f,
                                steps = 7
                            )
                            Button(
                                onClick = {
                                    if (token.isBlank()) { errorMsg = "Please sign in first."; return@Button }
                                    busy = true; errorMsg = ""
                                    scope.launch {
                                        val (hc, j) = withContext(Dispatchers.IO) {
                                            wcRequest(token, "POST", "/v1/word-chain/quick-match", JSONObject().put("mode", selectedMode))
                                        }
                                        busy = false
                                        val p = parseWcRoom(j.optJSONObject("room"))
                                        if (hc in 200..299 && p != null) room = p
                                        else errorMsg = j.optString("error", "Could not start quick match.")
                                    }
                                },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Quick Match")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (token.isBlank()) { errorMsg = "Please sign in first."; return@OutlinedButton }
                                    busy = true; errorMsg = ""
                                    scope.launch {
                                        val (hc, j) = withContext(Dispatchers.IO) {
                                            wcRequest(
                                                token, "POST", "/v1/word-chain/rooms",
                                                JSONObject().put("mode", selectedMode).put("max_players", maxPlayersSlider.toInt())
                                            )
                                        }
                                        busy = false
                                        val p = parseWcRoom(j.optJSONObject("room"))
                                        if (hc in 200..299 && p != null) room = p
                                        else errorMsg = j.optString("error", "Could not create room.")
                                    }
                                },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create Private Room")
                            }
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Join by Code", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = joinCodeInput,
                                    onValueChange = { joinCodeInput = it.uppercase().take(8) },
                                    label = { Text("Room Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { openRoomByCode(joinCodeInput) },
                                    enabled = !busy && joinCodeInput.length >= 4,
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text("Join") }
                            }
                            Text(
                                "Shareable link format: go.uzarticle.online/w/CODE",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // IN-ROOM (Waiting / Active / Finished)
                item {
                    // Players strip
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentRoom.players.forEach { p ->
                            val isTurn = currentRoom.status == "active" && currentRoom.activeUserId == p.userId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    !p.alive -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    isTurn -> BrandBlue.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                tonalElevation = if (isTurn) 3.dp else 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = p.name.take(12),
                                        fontWeight = if (isTurn) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (!p.alive) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (!p.alive) "OUT" else "${p.score} pts · +${p.bonusXp} XP",
                                        fontSize = 10.sp,
                                        color = if (isTurn) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (currentRoom.status == "waiting") {
                    item {
                        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Waiting for players (${currentRoom.players.size}/${currentRoom.maxPlayers})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(currentRoom.shareUrl, fontSize = 12.sp, color = BrandBlue)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = { shareToChat(currentRoom) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                        Text("Chat Invite")
                                    }
                                    OutlinedButton(onClick = { shareExternal(currentRoom) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                        Text("Share Link")
                                    }
                                }
                                if (currentRoom.hostId == myId) {
                                    Button(
                                        onClick = {
                                            busy = true; errorMsg = ""
                                            scope.launch {
                                                val (hc, j) = withContext(Dispatchers.IO) {
                                                    wcRequest(token, "POST", "/v1/word-chain/rooms/${currentRoom.code}/start", JSONObject())
                                                }
                                                busy = false
                                                parseWcRoom(j.optJSONObject("room"))?.let { room = it }
                                                if (hc !in 200..299) errorMsg = j.optString("error", "Need at least 2 players.")
                                            }
                                        },
                                        enabled = !busy && currentRoom.players.size >= 2,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Start Match")
                                    }
                                } else {
                                    Text("Waiting for host to start...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else if (currentRoom.status == "active") {
                    item {
                        val isMyTurn = currentRoom.activeUserId == myId
                        val barProgress = (secondsLeft / 12f).coerceIn(0f, 1f)
                        val barCol = when {
                            secondsLeft <= 3 -> Color(0xFFDC2626)
                            secondsLeft <= 6 -> Color(0xFFD97706)
                            else -> BrandEmerald
                        }
                        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (currentRoom.twistId != "normal") Color(0xFF7C3AED).copy(alpha = 0.14f) else BrandBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = currentRoom.twistLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (currentRoom.twistId != "normal") Color(0xFF7C3AED) else BrandBlue,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = currentRoom.currentLetter.uppercase(),
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandBlue
                                )
                                Text(
                                    text = if (isMyTurn) "YOUR TURN · ${secondsLeft}s" else "${currentRoom.activeUserName}'s turn · ${secondsLeft}s",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isMyTurn) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { barProgress },
                                    color = barCol,
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                )
                                if (currentRoom.lastEvent.isNotBlank()) {
                                    Text(
                                        currentRoom.lastEvent,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                // No-paste word input: blocks pasting (+2 chars in one event)
                                OutlinedTextField(
                                    value = wordInput,
                                    onValueChange = { next ->
                                        val clean = next.lowercase().filter { it in 'a'..'z' }.take(24)
                                        val delta = clean.length - wordInput.length
                                        if (delta <= 1) {
                                            wordInput = clean
                                        } else {
                                            Toast.makeText(context, "Paste disabled — type manually!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    enabled = isMyTurn && !busy,
                                    label = { Text("Start with \"${currentRoom.currentLetter.uppercase()}\" (no paste)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { if (isMyTurn) submitWord() }),
                                    trailingIcon = {
                                        IconButton(onClick = { submitWord() }, enabled = isMyTurn && !busy) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Submit")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "Bonuses: 8+ letters +10 XP · 11+ +25 XP · 15+ +50 XP (kept even if you lose!)",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    if (currentRoom.recentWords.isNotEmpty()) {
                        item {
                            Text("Recent: ${currentRoom.recentWords.joinToString(" → ") { it.uppercase() }}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    // FINISHED
                    item {
                        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(44.dp))
                                Text("Winner: ${currentRoom.winnerName.ifBlank { "Match Finished" }}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                if (currentRoom.lastEvent.isNotBlank()) {
                                    Text(currentRoom.lastEvent, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                }
                                Button(
                                    onClick = { room = null; bonusBanner = ""; wordInput = "" },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Play Again")
                                }
                            }
                        }
                    }
                }
            }

            if (busy) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            }
            if (errorMsg.isNotBlank()) {
                item {
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }
    }
}
