package online.uzarticle.edu.data

import android.os.Build

import android.content.Context
import android.net.TrafficStats
import android.os.Handler
import android.os.Looper
import android.os.Process
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

object ArticleApi {
    /**
     * Converts raw network/DNS/socket exceptions into clean user-facing messages
     * without ever exposing internal server hostnames or technical jargon.
     */
    fun friendlyError(e: Throwable?, fallback: String = "Unable to connect. Please try again."): String {
        val raw = e?.message?.lowercase().orEmpty()
        return when {
            e is java.net.UnknownHostException ||
                e is java.net.ConnectException ||
                e is java.net.NoRouteToHostException ||
                "unable to resolve host" in raw ||
                "no address associated" in raw ||
                "failed to connect" in raw ||
                "network is unreachable" in raw ||
                "connection refused" in raw ||
                "software caused connection abort" in raw ->
                "No internet connection. Please check your network and try again."
            e is java.net.SocketTimeoutException || "timed out" in raw ->
                "Connection timed out. Please try again."
            e is javax.net.ssl.SSLException || "ssl" in raw ->
                "Secure connection failed. Please try again."
            "eduapi" in raw || "uzarticle.online" in raw || "cloudflare" in raw || "java.net" in raw ->
                fallback
            else -> {
                val msg = e?.message?.trim().orEmpty()
                if (msg.isBlank() || msg.startsWith("http", ignoreCase = true) || msg.length > 140) fallback
                else msg
            }
        }
    }

    const val BASE_URL = "https://eduapi.uzarticle.online"
    private const val PREFS = "article_edu_cache"
    private val exec = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())

    // Pre-compiled regexes to avoid lag on every item parse
    private val RX_BR = Regex("(?i)<br\\s*/?>")
    private val RX_P_END = Regex("(?i)</p>")
    private val RX_H_END = Regex("(?i)</h[1-6]>")
    private val RX_LI_START = Regex("(?i)<li>")
    private val RX_LI_END = Regex("(?i)</li>")
    private val RX_TAG = Regex("<[^>]+>")

    fun fetchJson(
        context: Context,
        path: String,
        useCache: Boolean = true,
        onResult: (json: String, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cached = if (useCache) prefs.getString(path, null) else null
        if (cached != null) {
            main.post { onResult(cached, true) }
        }

        val token = UserStore.getToken(appCtx)
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(BASE_URL + path)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                    if (token.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }?.trim() ?: ""
                if (code !in 200..299) {
                    val errText = runCatching { JSONObject(body).optString("error") }.getOrDefault("")
                    throw RuntimeException(if (errText.isNotBlank()) errText else "HTTP $code")
                }
                if (!body.startsWith("{") && !body.startsWith("[")) {
                    throw RuntimeException("Invalid JSON response")
                }
                if (useCache) prefs.edit().putString(path, body).apply()
                main.post { onResult(body, false) }
            } catch (e: Exception) {
                if (cached == null) {
                    main.post { onError(friendlyError(e)) }
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun postJsonAuth(
        context: Context,
        path: String,
        payload: JSONObject,
        onResult: (json: String) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val token = UserStore.getToken(appCtx)
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(BASE_URL + path)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    if (token.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                }
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }?.trim() ?: ""
                if (code !in 200..299) {
                    val errText = runCatching { JSONObject(body).optString("error") }.getOrDefault("")
                    throw RuntimeException(if (errText.isNotBlank()) errText else "HTTP $code")
                }
                main.post { onResult(body) }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    /** Parses articles off the main thread for smooth scrolling and instant startup. */
    fun fetchParsedArticles(
        context: Context,
        onResult: (items: List<ArticleItem>, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val path = "/v1/articles"
        exec.execute {
            val cached = prefs.getString(path, null)
            if (cached != null) {
                val parsed = parseArticles(cached)
                main.post { onResult(parsed, true) }
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code !in 200..299) throw RuntimeException("HTTP $code")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                if (!body.startsWith("{") && !body.startsWith("[")) throw RuntimeException("Invalid JSON")
                prefs.edit().putString(path, body).apply()
                val parsed = parseArticles(body)
                main.post { onResult(parsed, false) }
            } catch (e: Exception) {
                if (cached == null) main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    /** Parses media off the main thread. */
    fun fetchParsedMedia(
        context: Context,
        onResult: (items: List<MediaItem>, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val path = "/v1/media"
        exec.execute {
            val cached = prefs.getString(path, null)
            if (cached != null) {
                val parsed = parseMedia(cached)
                main.post { onResult(parsed, true) }
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code !in 200..299) throw RuntimeException("HTTP $code")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                if (!body.startsWith("{") && !body.startsWith("[")) throw RuntimeException("Invalid JSON")
                prefs.edit().putString(path, body).apply()
                val parsed = parseMedia(body)
                main.post { onResult(parsed, false) }
            } catch (e: Exception) {
                if (cached == null) main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun loginWithEmail(
        context: Context,
        email: String,
        password: String,
        onSuccess: (AuthUser?) -> Unit,
        onError: (String) -> Unit
    ) {
        val payload = JSONObject()
            .put("email", email.trim().lowercase(Locale.US))
            .put("password", password)
            .put("device_name", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
            .put("os_version", "Android ${Build.VERSION.RELEASE}")
        postJsonAuth(
            context = context,
            path = "/v1/auth/login",
            payload = payload,
            onResult = { json ->
                val obj = runCatching { JSONObject(json) }.getOrNull()
                val token = obj?.optString("token").orEmpty()
                if (token.isBlank()) {
                    onError("Server did not return a session token.")
                    return@postJsonAuth
                }
                UserStore.setToken(context, token)
                UserStore.setEmail(context, email)
                val user = parseAuthUser(json)
                if (user != null) {
                    UserStore.setDisplayName(context, user.name)
                    UserStore.setVerified(context, user.verified)
                    UserStore.setPremium(context, user.isPremium)
                    UserStore.setRole(context, user.role)
                    if (user.username.isNotBlank()) UserStore.setUsername(context, user.username)
                    val uObj = obj?.optJSONObject("user")
                    if (uObj != null) {
                        val av = uObj.optString("avatar_url")
                        if (av.isNotBlank()) UserStore.setAvatarUrl(context, av)
                        val bio = uObj.optString("bio")
                        if (bio.isNotBlank()) UserStore.setBio(context, bio)
                    }
                }
                onSuccess(user)
            },
            onError = onError
        )
    }

    fun registerWithEmail(
        context: Context,
        name: String,
        username: String = "",
        email: String,
        password: String,
        onSuccess: (AuthUser?) -> Unit,
        onError: (String) -> Unit
    ) {
        val payload = JSONObject()
            .put("name", name.trim())
            .put("display_name", name.trim())
            .put("username", username.trim().lowercase(Locale.US).removePrefix("@"))
            .put("email", email.trim().lowercase(Locale.US))
            .put("password", password)
            .put("device_name", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
            .put("os_version", "Android ${Build.VERSION.RELEASE}")
        postJsonAuth(
            context = context,
            path = "/v1/auth/register",
            payload = payload,
            onResult = { json ->
                val obj = runCatching { JSONObject(json) }.getOrNull()
                val token = obj?.optString("token").orEmpty()
                if (token.isBlank()) {
                    onError("Server did not return a session token.")
                    return@postJsonAuth
                }
                UserStore.setToken(context, token)
                UserStore.setDisplayName(context, name)
                if (username.isNotBlank()) UserStore.setUsername(context, username)
                UserStore.setEmail(context, email)
                onSuccess(parseAuthUser(json))
            },
            onError = onError
        )
    }

    fun verifyToken(
        context: Context,
        onResult: (AuthUser) -> Unit,
        onError: (String) -> Unit
    ) {
        fetchJson(
            context = context,
            path = "/v1/me",
            useCache = false,
            onResult = { json, _ ->
                val user = parseAuthUser(json)
                if (user != null) {
                    UserStore.setDisplayName(context, user.name)
                    if (user.phone.isNotBlank()) UserStore.setPhone(context, user.phone)
                    onResult(user)
                } else {
                    onError("Invalid user response")
                }
            },
            onError = onError
        )
    }

    fun fetchChatRooms(
        context: Context,
        onResult: (List<ChatRoom>) -> Unit,
        onError: (String) -> Unit
    ) {
        fetchJson(
            context = context,
            path = "/v1/chats",
            useCache = false,
            onResult = { json, _ -> onResult(parseChatRooms(json)) },
            onError = onError
        )
    }

    fun openDirectChat(
        context: Context,
        userId: String = "",
        username: String = "",
        onResult: (ChatRoom) -> Unit,
        onError: (String) -> Unit
    ) {
        val payload = JSONObject().apply {
            if (userId.isNotBlank()) put("user_id", userId)
            if (username.isNotBlank()) put("username", username.trim().removePrefix("@"))
        }
        postJsonAuth(
            context = context,
            path = "/v1/chats/dm",
            payload = payload,
            onResult = { json ->
                val obj = runCatching { JSONObject(json).optJSONObject("room") }.getOrNull()
                if (obj == null) {
                    onError("Could not open conversation.")
                } else {
                    onResult(
                        ChatRoom(
                            id = obj.optString("id"),
                            title = obj.optString("title", "User"),
                            subtitle = obj.optString("subtitle", "Direct message"),
                            type = obj.optString("type", "dm"),
                            count = obj.optInt("count", obj.optInt("message_count", 0)),
                            lastMessage = obj.optString("last_message", ""),
                            lastTime = obj.optString("last_time", obj.optString("last_at", ""))
                        )
                    )
                }
            },
            onError = onError
        )
    }

    fun fetchChatMessages(
        context: Context,
        roomId: String,
        after: String = "",
        onResult: (List<ChatMessage>) -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanAfter = after.trim()
        val path = if (cleanAfter.isNotBlank()) {
            val enc = java.net.URLEncoder.encode(cleanAfter, "UTF-8")
            "/v1/chats/$roomId/messages?after=$enc"
        } else {
            "/v1/chats/$roomId/messages"
        }
        fetchJson(
            context = context,
            path = path,
            useCache = cleanAfter.isBlank() && !roomId.startsWith("dm_"),
            onResult = { json, _ -> onResult(parseChatMessages(json)) },
            onError = onError
        )
    }

    fun fetchCustomEmojis(
        context: Context,
        onResult: (List<JSONObject>) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        fetchJson(
            context = context,
            path = "/v1/custom-emojis",
            useCache = false,
            onResult = { json, _ ->
                val arr = extractArray(json, "items")
                val out = ArrayList<JSONObject>(arr.length())
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { out.add(it) }
                }
                onResult(out)
            },
            onError = onError
        )
    }

    fun sendChatMessage(
        context: Context,
        roomId: String,
        text: String,
        onResult: (ChatMessage?) -> Unit,
        onError: (String) -> Unit,
        onReply: (ChatMessage) -> Unit = {}
    ) {
        val payload = JSONObject().put("text", text)
        postJsonAuth(
            context = context,
            path = "/v1/chats/$roomId/messages",
            payload = payload,
            onResult = { json ->
                val rootObj = runCatching { JSONObject(json) }.getOrNull()
                val msgObj = rootObj?.optJSONObject("message")
                onResult(msgObj?.let { parseSingleMessage(it) })
                val replyObj = rootObj?.optJSONObject("reply")
                if (replyObj != null) {
                    onReply(parseSingleMessage(replyObj))
                }
            },
            onError = onError
        )
    }


    fun editChatMessage(
        context: Context,
        roomId: String,
        messageId: String,
        text: String,
        onResult: (ChatMessage?) -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        if (token.isBlank()) {
            onError("Sign in required.")
            return
        }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val payload = JSONObject().put("text", text).toString().toByteArray(Charsets.UTF_8)
                conn = (URL("$BASE_URL/v1/chats/$roomId/messages/$messageId").openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Authorization", "Bearer $token")
                }
                conn.outputStream.use { it.write(payload) }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.readText().orEmpty()
                if (code !in 200..299) {
                    val errText = runCatching { JSONObject(body).optString("error") }.getOrNull()
                        .orEmpty().ifBlank { "Could not edit message." }
                    main.post { onError(errText) }
                    return@execute
                }
                val msgObj = runCatching { JSONObject(body).optJSONObject("message") }.getOrNull()
                val updated = msgObj?.let { parseSingleMessage(it) }
                main.post { onResult(updated) }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e, "Could not edit message.")) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun parseAuthUser(rawJson: String): AuthUser? {
        return try {
            val u = JSONObject(rawJson).optJSONObject("user") ?: return null
            AuthUser(
                id = u.optString("id"),
                name = u.optString("name", "Student"),
                username = u.optString("username", ""),
                phone = u.optString("phone", ""),
                role = u.optString("role", "user"),
                verified = u.optBoolean("verified", false),
                isPremium = u.optBoolean("is_premium", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseChatRooms(rawJson: String): List<ChatRoom> {
        val arr = extractArray(rawJson, "rooms")
        val out = ArrayList<ChatRoom>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                ChatRoom(
                    id = o.optString("id", "room_$i"),
                    title = o.optString("title", "Chat"),
                    subtitle = o.optString("subtitle", ""),
                    type = o.optString("type", "chat"),
                    count = o.optInt("count", o.optInt("message_count", 0)),
                    lastMessage = o.optString("last_message", ""),
                    lastTime = o.optString("last_time", o.optString("last_at", ""))
                )
            )
        }
        return out
    }

    fun parseChatMessages(rawJson: String, myUserId: String = ""): List<ChatMessage> {
        val arr = extractArray(rawJson, "messages")
        val out = ArrayList<ChatMessage>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(parseSingleMessage(o, myUserId))
        }
        return out
    }

    private fun parseSingleMessage(o: JSONObject, myUserId: String = ""): ChatMessage {
        val sid = o.optString("sender_id", "")
        val isMine = if (o.has("is_mine")) o.optBoolean("is_mine", false)
            else myUserId.isNotBlank() && sid.equals(myUserId, ignoreCase = true)
        return ChatMessage(
            id = o.optString("id", "${System.currentTimeMillis()}"),
            room = o.optString("room", ""),
            senderId = sid,
            senderName = o.optString("sender_name", "User"),
            isMine = isMine,
            text = o.optString("text", ""),
            createdAt = o.optString("created_at", "")
        )
    }

    fun fetchParsedGrammar(
        context: Context,
        onResult: (items: List<GrammarItem>, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val path = "/v1/grammar"
        exec.execute {
            val cached = prefs.getString(path, null)
            if (cached != null) {
                val parsed = parseGrammar(cached)
                main.post { onResult(parsed, true) }
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 12000; requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) throw RuntimeException("HTTP ${conn.responseCode}")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                prefs.edit().putString(path, body).apply()
                main.post { onResult(parseGrammar(body), false) }
            } catch (e: Exception) {
                if (cached == null) main.post { onError(friendlyError(e)) }
            } finally { conn?.disconnect() }
        }
    }

    fun fetchParsedListening(
        context: Context,
        onResult: (items: List<ListeningItem>, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val path = "/v1/listening"
        exec.execute {
            val cached = prefs.getString(path, null)
            if (cached != null) {
                val parsed = parseListening(cached)
                main.post { onResult(parsed, true) }
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 12000; requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) throw RuntimeException("HTTP ${conn.responseCode}")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                prefs.edit().putString(path, body).apply()
                main.post { onResult(parseListening(body), false) }
            } catch (e: Exception) {
                if (cached == null) main.post { onError(friendlyError(e)) }
            } finally { conn?.disconnect() }
        }
    }

    private fun parseGrammar(rawJson: String): List<GrammarItem> {
        val arr = extractArray(rawJson, "grammar")
        val out = ArrayList<GrammarItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val content = stripHtml(firstNonEmpty(o.optString("content"), o.optString("body"), o.optString("explanation"), o.optString("summary")))
            out.add(
                GrammarItem(
                    id = o.optString("id", "$i"),
                    title = firstNonEmpty(o.optString("title"), "Grammar Lesson"),
                    level = firstNonEmpty(o.optString("level"), "ALL"),
                    summary = stripHtml(firstNonEmpty(o.optString("summary"), o.optString("excerpt"), content.take(120))),
                    body = content
                )
            )
        }
        return out
    }

    fun fetchPublicProfile(
        context: Context,
        handle: String,
        onResult: (PublicProfileData?) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        val clean = handle.trim().removePrefix("@")
        if (clean.isBlank()) {
            onResult(null)
            return
        }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val encoded = java.net.URLEncoder.encode(clean, "UTF-8").replace("+", "%20")
                val url = URL("$BASE_URL/v1/users/$encoded")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 12000; requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) {
                    main.post { onResult(null) }
                    return@execute
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                val root = JSONObject(body)
                val p = root.optJSONObject("profile") ?: run {
                    main.post { onResult(null) }
                    return@execute
                }
                val st = root.optJSONObject("stats")
                val achArr = root.optJSONArray("achievements")
                val achList = ArrayList<ProfileAchievement>()
                if (achArr != null) {
                    for (i in 0 until achArr.length()) {
                        val ao = achArr.optJSONObject(i) ?: continue
                        val t = ao.optString("title").trim()
                        if (t.isNotBlank()) {
                            achList.add(ProfileAchievement(ao.optString("id", "$i"), t, ao.optString("subtitle")))
                        }
                    }
                }
                val data = PublicProfileData(
                    id = p.optString("id"),
                    name = firstNonEmpty(p.optString("name"), clean),
                    username = p.optString("username").trim().removePrefix("@"),
                    avatarUrl = p.optString("avatar_url").trim(),
                    bio = p.optString("bio").trim(),
                    status = p.optString("status").trim(),
                    badge = p.optString("badge", "none").trim(),
                    verified = p.optBoolean("verified", false),
                    isPremium = p.optBoolean("is_premium", false),
                    createdAt = p.optString("created_at").trim(),
                    mediaCount = st?.optInt("media_count", 0) ?: 0,
                    viewsCount = st?.optInt("views_count", 0) ?: 0,
                    xp = st?.optInt("xp", 0) ?: 0,
                    streak = st?.optInt("streak", 0) ?: 0,
                    focusSessions = st?.optInt("focus_sessions", 0) ?: 0,
                    achievements = achList
                )
                main.post { onResult(data) }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun fetchParsedSpeaking(
        context: Context,
        onResult: (items: List<SpeakingPromptItem>, fromCache: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val path = "/v1/speaking"
        exec.execute {
            val cached = prefs.getString(path, null)
            if (cached != null) {
                val parsed = parseSpeaking(cached)
                if (parsed.isNotEmpty()) main.post { onResult(parsed, true) }
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 12000; requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) throw RuntimeException("HTTP ${conn.responseCode}")
                val body = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                prefs.edit().putString(path, body).apply()
                main.post { onResult(parseSpeaking(body), false) }
            } catch (e: Exception) {
                if (cached == null) main.post { onError(friendlyError(e)) }
            } finally { conn?.disconnect() }
        }
    }

    private fun parseSpeaking(rawJson: String): List<SpeakingPromptItem> {
        val arr = extractArray(rawJson, "speaking")
        val out = ArrayList<SpeakingPromptItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val bArr = o.optJSONArray("bullets")
            val bullets = if (bArr != null) {
                (0 until bArr.length()).mapNotNull { idx -> bArr.optString(idx).trim().takeIf { it.isNotEmpty() } }
            } else emptyList()
            val promptText = stripHtml(firstNonEmpty(o.optString("prompt"), o.optString("question"), o.optString("body")))
            if (promptText.isBlank()) continue
            out.add(
                SpeakingPromptItem(
                    id = o.optString("id", "$i"),
                    part = firstNonEmpty(o.optString("part"), "Part 1"),
                    topic = firstNonEmpty(o.optString("topic"), o.optString("title"), "General"),
                    level = firstNonEmpty(o.optString("level"), "B1–B2"),
                    prompt = promptText,
                    bullets = bullets,
                    tip = stripHtml(o.optString("tip"))
                )
            )
        }
        return out
    }

    private fun parseListening(rawJson: String): List<ListeningItem> {
        val arr = extractArray(rawJson, "listening")
        val out = ArrayList<ListeningItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val qArr = o.optJSONArray("questions")
            val questions = ArrayList<ListeningQuestion>()
            if (qArr != null) {
                for (j in 0 until qArr.length()) {
                    val qo = qArr.optJSONObject(j) ?: continue
                    val optArr = qo.optJSONArray("options") ?: continue
                    val opts = (0 until optArr.length()).map { idx -> optArr.optString(idx) }.filter { it.isNotBlank() }
                    if (opts.size >= 2) {
                        questions.add(
                            ListeningQuestion(
                                q = qo.optString("q", qo.optString("question")),
                                options = opts,
                                answerIndex = qo.optInt("answer", qo.optInt("answer_index", 0)).coerceIn(0, opts.lastIndex)
                            )
                        )
                    }
                }
            }
            val transcript = stripHtml(firstNonEmpty(o.optString("transcript"), o.optString("script"), o.optString("body")))
            out.add(
                ListeningItem(
                    id = o.optString("id", "$i"),
                    title = firstNonEmpty(o.optString("title"), "Listening Track"),
                    level = firstNonEmpty(o.optString("level"), "ALL"),
                    description = stripHtml(firstNonEmpty(o.optString("description"), o.optString("summary"), transcript.take(140))),
                    audioUrl = firstNonEmpty(o.optString("audio_url"), o.optString("media_url"), o.optString("url")),
                    duration = o.optString("duration").trim(),
                    transcript = transcript,
                    questions = questions
                )
            )
        }
        return out
    }

    fun parseArticles(rawJson: String): List<ArticleItem> {
        val arr = extractArray(rawJson, "articles")
        val out = ArrayList<ArticleItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val content = firstNonEmpty(
                o.optString("content"),
                o.optString("body"),
                o.optString("summary"),
                o.optString("excerpt")
            )
            val excerpt = stripHtml(
                firstNonEmpty(
                    o.optString("excerpt"),
                    o.optString("summary"),
                    content
                )
            )
            out.add(
                ArticleItem(
                    id = o.optString("id", "$i"),
                    slug = firstNonEmpty(o.optString("slug"), o.optString("id")),
                    title = o.optString("title", "Untitled Article"),
                    excerpt = excerpt,
                    body = stripHtml(content),
                    level = firstNonEmpty(o.optString("level"), "IELTS"),
                    createdAt = o.optString("created_at", "")
                )
            )
        }
        return out
    }

    fun parseMedia(rawJson: String): List<MediaItem> {
        val arr = extractArray(rawJson, "media")
        val out = ArrayList<MediaItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                MediaItem(
                    id = o.optString("id", "$i"),
                    title = o.optString("title", "Media Lesson"),
                    description = stripHtml(o.optString("description", "")),
                    mediaUrl = o.optString("media_url", ""),
                    mediaType = firstNonEmpty(o.optString("media_type"), "audio"),
                    level = firstNonEmpty(o.optString("level"), "ALL"),
                    authorName = firstNonEmpty(o.optString("author_name"), "Article"),
                    viewsCount = o.optInt("views_count", 0)
                )
            )
        }
        return out
    }

    fun parseUpdate(rawJson: String): AppUpdateInfo? {
        return try {
            val root = JSONObject(rawJson)
            val cfg = root.optJSONObject("config") ?: root
            val obj = cfg.optJSONObject("update") ?: return null
            AppUpdateInfo(
                latestCode = obj.optInt("latest_version_code", 1),
                latestName = obj.optString("latest_version_name", "3.0.0"),
                notes = obj.optString("notes", "A new version is available."),
                apkUrl = obj.optString("apk_url", "https://github.com/masterpro-com/article-app/releases/latest/download/Article-Edu.apk"),
                sha256 = obj.optString("sha256", "").trim().lowercase()
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseRemoteConfig(rawJson: String): RemoteAppConfig {
        return try {
            val root = JSONObject(rawJson)
            val cfg = root.optJSONObject("config") ?: root
            val flagsObj = cfg.optJSONObject("flags")
            val annObj = cfg.optJSONObject("announcement")
            RemoteAppConfig(
                update = parseUpdate(rawJson),
                flags = RemoteFlags(
                    gameEnabled = flagsObj?.optBoolean("game_enabled", true) ?: true,
                    pdfEnabled = flagsObj?.optBoolean("pdf_enabled", true) ?: true,
                    mediaEnabled = flagsObj?.optBoolean("media_enabled", true) ?: true,
                    walletEnabled = flagsObj?.optBoolean("wallet_enabled", true) ?: true,
                    chatEnabled = flagsObj?.optBoolean("chat_enabled", true) ?: true,
                    maintenanceMode = flagsObj?.optBoolean("maintenance_mode", false) ?: false
                ),
                announcement = RemoteAnnouncement(
                    enabled = annObj?.optBoolean("enabled", false) ?: false,
                    title = annObj?.optString("title", "") ?: "",
                    body = annObj?.optString("body", "") ?: ""
                )
            )
        } catch (_: Exception) {
            RemoteAppConfig()
        }
    }

    fun getUidTrafficBytes(): Long {
        val uid = Process.myUid()
        val rx = TrafficStats.getUidRxBytes(uid)
        val tx = TrafficStats.getUidTxBytes(uid)
        return (if (rx > 0) rx else 0L) + (if (tx > 0) tx else 0L)
    }

    fun getCacheSizeBytes(context: Context): Long {
        val prefsSize = File(context.applicationInfo.dataDir, "shared_prefs/$PREFS.xml").let {
            if (it.exists()) it.length() else 0L
        }
        return prefsSize + folderSize(context.cacheDir)
    }

    fun clearCache(context: Context): Long {
        val before = getCacheSizeBytes(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        deleteChildren(context.cacheDir)
        val after = getCacheSizeBytes(context)
        return (before - after).coerceAtLeast(0L)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.2f MB", mb)
        return String.format(Locale.US, "%.2f GB", mb / 1024.0)
    }

    fun stripHtml(html: String): String {
        if (html.isEmpty() || !html.contains('<') && !html.contains('&')) return html.trim()
        return html
            .replace(RX_BR, "\n")
            .replace(RX_P_END, "\n\n")
            .replace(RX_H_END, "\n\n")
            .replace(RX_LI_START, "• ")
            .replace(RX_LI_END, "\n")
            .replace(RX_TAG, "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .trim()
    }

    private fun extractArray(rawJson: String, key: String): JSONArray {
        return try {
            val t = rawJson.trim()
            if (t.startsWith("[")) return JSONArray(t)
            val obj = JSONObject(t)
            obj.optJSONArray(key)
                ?: obj.optJSONArray("data")
                ?: obj.optJSONArray("items")
                ?: JSONArray()
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun firstNonEmpty(vararg vals: String): String {
        return vals.firstOrNull { it.isNotBlank() }?.trim() ?: ""
    }

    private fun folderSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach {
            if (it.isDirectory) deleteChildren(it)
            it.delete()
        }
    }

    fun patchJsonAuth(
        context: Context,
        path: String,
        payload: JSONObject,
        onResult: (json: String) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val token = UserStore.getToken(appCtx)
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(BASE_URL + path)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    requestMethod = "PUT"
                    doOutput = true
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    if (token.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                }
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }?.trim() ?: ""
                if (code !in 200..299) {
                    val errText = runCatching { JSONObject(body).optString("error") }.getOrDefault("")
                    throw RuntimeException(if (errText.isNotBlank()) errText else "HTTP $code")
                }
                main.post { onResult(body) }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun updateProfile(
        context: Context,
        name: String,
        username: String,
        bio: String,
        avatarUrl: String,
        onSuccess: (displayName: String) -> Unit,
        onError: (String) -> Unit
    ) {
        val payload = JSONObject().apply {
            put("name", name.trim())
            put("username", username.trim().lowercase().removePrefix("@"))
            put("bio", bio.trim())
            put("avatar_url", avatarUrl.trim())
        }
        patchJsonAuth(
            context = context,
            path = "/v1/me",
            payload = payload,
            onResult = { body ->
                runCatching {
                    val u = JSONObject(body).optJSONObject("user")
                    val finalName = u?.optString("name")?.ifBlank { name.trim() } ?: name.trim()
                    UserStore.setDisplayName(context, finalName)
                    UserStore.setVerified(context, u?.optBoolean("verified", UserStore.isVerified(context)) ?: UserStore.isVerified(context))
                    UserStore.setPremium(context, u?.optBoolean("is_premium", UserStore.isPremium(context)) ?: UserStore.isPremium(context))
                    UserStore.setRole(context, u?.optString("role", UserStore.getRole(context)) ?: UserStore.getRole(context))
                    UserStore.setUsername(context, u?.optString("username") ?: username)
                    UserStore.setBio(context, u?.optString("bio") ?: bio)
                    UserStore.setAvatarUrl(context, u?.optString("avatar_url") ?: avatarUrl)
                    onSuccess(finalName)
                }.onFailure {
                    onError(friendlyError(it, "Could not load profile."))
                }
            },
            onError = onError
        )
    }

    fun logout(context: Context, onDone: () -> Unit) {
        postJsonAuth(
            context = context,
            path = "/v1/auth/logout",
            payload = JSONObject(),
            onResult = {
                UserStore.signOut(context)
                onDone()
            },
            onError = {
                UserStore.signOut(context)
                onDone()
            }
        )
    }

    fun fetchWallet(
        context: Context,
        onResult: (coins: Int, xp: Int, streak: Int, lastSpinDate: String) -> Unit,
        onError: (String) -> Unit
    ) {
        fetchJson(
            context = context,
            path = "/v1/wallet",
            useCache = false,
            onResult = { body, _ ->
                val w = runCatching { JSONObject(body).optJSONObject("wallet") }.getOrNull()
                if (w == null) onError("Invalid wallet response")
                else onResult(w.optInt("coins", 0), w.optInt("xp", 0), w.optInt("streak", 0), w.optString("last_spin_date", ""))
            },
            onError = onError
        )
    }

    fun spinWheel(
        context: Context,
        onResult: (rewardCoins: Int, rewardXp: Int, newCoins: Int, newXp: Int) -> Unit,
        onError: (String) -> Unit
    ) {
        postJsonAuth(
            context = context,
            path = "/v1/wallet/spin",
            payload = JSONObject(),
            onResult = { body ->
                val o = runCatching { JSONObject(body) }.getOrNull()
                val w = o?.optJSONObject("wallet")
                if (o == null || w == null) onError("Invalid spin response")
                else onResult(o.optInt("reward_coins", 0), o.optInt("reward_xp", 0), w.optInt("coins", 0), w.optInt("xp", 0))
            },
            onError = onError
        )
    }

    fun dailyCheckin(
        context: Context,
        onResult: (alreadyDone: Boolean, streak: Int, coins: Int, xp: Int) -> Unit,
        onError: (String) -> Unit
    ) {
        postJsonAuth(
            context = context,
            path = "/v1/wallet/checkin",
            payload = JSONObject(),
            onResult = { body ->
                val o = runCatching { JSONObject(body) }.getOrNull()
                val w = o?.optJSONObject("wallet")
                if (o == null || w == null) onError("Invalid checkin response")
                else onResult(o.optBoolean("already_checked_in", false), w.optInt("streak", 0), w.optInt("coins", 0), w.optInt("xp", 0))
            },
            onError = onError
        )
    }

    fun fetchLeaderboard(
        context: Context,
        onResult: (List<JSONObject>) -> Unit,
        onError: (String) -> Unit
    ) {
        fetchJson(
            context = context,
            path = "/v1/leaderboard",
            useCache = true,
            onResult = { body, _ ->
                val arr = extractArray(body, "items")
                val out = mutableListOf<JSONObject>()
                for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
                onResult(out)
            },
            onError = onError
        )
    }

    fun globalSearch(
        context: Context,
        query: String,
        onResult: (users: List<JSONObject>, messages: List<JSONObject>, articles: List<JSONObject>, media: List<JSONObject>) -> Unit,
        onError: (String) -> Unit
    ) {
        val enc = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        fetchJson(
            context = context,
            path = "/v1/search?q=$enc",
            useCache = false,
            onResult = { body, _ ->
                val obj = runCatching { JSONObject(body) }.getOrNull()
                fun toList(key: String): List<JSONObject> {
                    val arr = obj?.optJSONArray(key) ?: return emptyList()
                    val out = ArrayList<JSONObject>(arr.length())
                    for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
                    return out
                }
                onResult(toList("users"), toList("messages"), toList("articles"), toList("media"))
            },
            onError = onError
        )
    }

    fun listSessions(
        context: Context,
        onResult: (List<DeviceSession>) -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        if (token.isBlank()) {
            onError("Sign in required.")
            return
        }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/sessions").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer $token")
                    connectTimeout = 10_000
                    readTimeout = 12_000
                }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    main.post { onError("Failed to load devices (HTTP $code)") }
                    return@execute
                }
                val arr = JSONObject(body).optJSONArray("sessions")
                val out = mutableListOf<DeviceSession>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        out.add(
                            DeviceSession(
                                id = o.optString("id"),
                                deviceName = o.optString("device_name", "Device"),
                                osVersion = o.optString("os_version", ""),
                                location = o.optString("location", ""),
                                createdAt = o.optString("created_at", ""),
                                isCurrent = o.optBoolean("is_current", false)
                            )
                        )
                    }
                }
                main.post { onResult(out) }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun terminateSession(
        context: Context,
        sessionId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        if (token.isBlank()) { onError("Sign in required."); return }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/sessions/$sessionId").openConnection() as HttpURLConnection).apply {
                    requestMethod = "DELETE"
                    setRequestProperty("Authorization", "Bearer $token")
                    connectTimeout = 10_000
                    readTimeout = 12_000
                }
                val code = conn.responseCode
                if (code in 200..299) main.post { onSuccess() }
                else main.post { onError("Failed to terminate (HTTP $code)") }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun deleteMyAccount(
        context: Context,
        password: String = "",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        if (token.isBlank()) { onError("Sign in required."); return }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/me").openConnection() as HttpURLConnection).apply {
                    requestMethod = "DELETE"
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    if (password.isNotBlank()) {
                        doOutput = true
                    }
                }
                if (password.isNotBlank()) {
                    val payload = JSONObject().apply { put("password", password) }.toString()
                    conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    main.post { onSuccess() }
                } else {
                    val errText = runCatching {
                        val s = conn.errorStream?.bufferedReader()?.readText().orEmpty()
                        JSONObject(s).optString("error", "")
                    }.getOrDefault("")
                    val msg = if (errText.isNotBlank()) errText else "Could not delete account. Please check your password."
                    main.post { onError(msg) }
                }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }


    fun explainBlock(
        context: Context,
        blockType: String,
        title: String,
        selectedText: String,
        content: String,
        subtitleText: String = "",
        userNote: String = "",
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/ai/explain").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
                    connectTimeout = 15_000
                    readTimeout = 30_000
                }
                val payload = JSONObject().apply {
                    put("block_type", blockType.take(40))
                    put("title", title.take(240))
                    put("selected_text", selectedText.take(2000))
                    put("content", content.take(6000))
                    put("subtitle_text", subtitleText.take(4000))
                    put("user_note", userNote.take(800))
                }.toString()
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val raw = runCatching {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    stream?.bufferedReader()?.readText().orEmpty()
                }.getOrDefault("")
                if (code in 200..299) {
                    val obj = JSONObject(raw)
                    val ans = obj.optString("answer", obj.optString("summary", "")).trim()
                    if (ans.isNotBlank()) main.post { onSuccess(ans) }
                    else main.post { onError("Explanation is not available right now.") }
                } else {
                    main.post { onError("Explanation is not available right now. Please try again later.") }
                }
            } catch (_: Exception) {
                main.post { onError("Could not load explanation. Please check your connection.") }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun summarizeArticle(
        context: Context,
        title: String,
        body: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/ai/summarize").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
                    connectTimeout = 15_000
                    readTimeout = 30_000
                }
                val payload = JSONObject().apply {
                    put("title", title.take(240))
                    put("body", body.take(8000))
                }.toString()
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val raw = runCatching {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    stream?.bufferedReader()?.readText().orEmpty()
                }.getOrDefault("")
                if (code in 200..299) {
                    val summary = JSONObject(raw).optString("summary", "").trim()
                    if (summary.isNotBlank()) main.post { onSuccess(summary) }
                    else main.post { onError("Summary is not available right now.") }
                } else {
                    main.post { onError("Summary is not available right now. Please try again later.") }
                }
            } catch (_: Exception) {
                main.post { onError("Could not load summary right now. Please check your connection.") }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun uploadAvatar(
        context: Context,
        jpegBytes: ByteArray,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context)
        if (token.isBlank()) {
            onError("Please sign in first.")
            return
        }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/me/avatar").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "image/jpeg")
                    connectTimeout = 15_000
                    readTimeout = 25_000
                }
                conn.outputStream.use { it.write(jpegBytes) }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code in 200..299) {
                    val url = JSONObject(body).optString("avatar_url", "")
                    if (url.isNotBlank()) main.post { onSuccess(url) }
                    else main.post { onError("Upload failed.") }
                } else {
                    val msg = runCatching { JSONObject(body).optString("error") }.getOrNull().orEmpty()
                    main.post { onError(msg.ifBlank { "Upload failed (HTTP $code)" }) }
                }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun updateAppearance(
        context: Context,
        theme: String,
        pattern: String,
        badge: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val token = UserStore.getToken(context).trim()
        if (token.isBlank()) {
            onError("Sign in required.")
            return
        }
        exec.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$BASE_URL/v1/me/appearance").openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 10_000
                    readTimeout = 15_000
                }
                val payload = JSONObject()
                    .put("theme", theme)
                    .put("pattern", pattern)
                    .put("badge", badge)
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code in 200..299) {
                    main.post { onSuccess() }
                } else {
                    val msg = runCatching { JSONObject(body).optString("error") }.getOrNull().orEmpty()
                    main.post { onError(msg.ifBlank { "Could not save appearance." }) }
                }
            } catch (e: Exception) {
                main.post { onError(friendlyError(e)) }
            } finally {
                conn?.disconnect()
            }
        }
    }
}
