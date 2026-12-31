package online.uzarticle.edu.ui.screens

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.roundToInt

private const val FOCUS_BASE_URL = "https://eduapi.uzarticle.online"
private val focusExec = Executors.newSingleThreadExecutor()

private data class BlockableApp(val pkg: String, val label: String, val standard: Boolean)

private val FOCUS_APP_CATALOG = listOf(
    BlockableApp("com.instagram.android", "Instagram", true),
    BlockableApp("com.zhiliaoapp.musically", "TikTok", true),
    BlockableApp("com.google.android.youtube", "YouTube", true),
    BlockableApp("org.telegram.messenger", "Telegram", false),
    BlockableApp("com.facebook.katana", "Facebook", false),
    BlockableApp("com.twitter.android", "X", false),
    BlockableApp("com.reddit.frontpage", "Reddit", false),
    BlockableApp("com.snapchat.android", "Snapchat", false)
)

private fun appLabelFor(pkg: String): String =
    FOCUS_APP_CATALOG.firstOrNull { it.pkg == pkg }?.label ?: pkg.substringAfterLast('.')

private fun hasUsageAccess(ctx: Context): Boolean {
    return runCatching {
        val appOps = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)
}

private fun detectOpenedBlockedApp(ctx: Context, blocked: Set<String>, sinceMs: Long): String? {
    if (blocked.isEmpty() || !hasUsageAccess(ctx)) return null
    return runCatching {
        val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(sinceMs.coerceAtLeast(now - 10_000L), now)
        val ev = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            @Suppress("DEPRECATION")
            val isResume = ev.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ev.eventType == UsageEvents.Event.ACTIVITY_RESUMED)
            if (isResume && ev.packageName in blocked) {
                return@runCatching ev.packageName
            }
        }
        null
    }.getOrNull()
}

private fun focusHttpJson(
    ctx: Context,
    method: String,
    path: String,
    body: JSONObject? = null,
    onDone: (code: Int, json: JSONObject?, error: String?) -> Unit
) {
    val token = UserStore.getToken(ctx)
    if (token.isBlank()) {
        onDone(401, null, "Sign in to track verified Focus Challenges.")
        return
    }
    val mainHandler = android.os.Handler(ctx.mainLooper)
    focusExec.execute {
        try {
            val conn = (URL("$FOCUS_BASE_URL$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
                if (body != null) {
                    doOutput = true
                    outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            val parsed = runCatching { JSONObject(raw) }.getOrNull()
            mainHandler.post { onDone(code, parsed, if (code in 200..299) null else parsed?.optString("error", "Request failed")) }
        } catch (e: Exception) {
            mainHandler.post { onDone(0, null, "Connection unavailable.") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FocusChallengeScreen(
    onBack: () -> Unit,
    onOpenPlus: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPlus by remember { mutableStateOf(UserStore.isPremium(context)) }
    var usageGranted by remember { mutableStateOf(hasUsageAccess(context)) }
    var loadingSummary by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    var streak by remember { mutableIntStateOf(0) }
    var totalMinutes by remember { mutableIntStateOf(0) }
    var totalXp by remember { mutableIntStateOf(0) }
    var completedCount by remember { mutableIntStateOf(0) }

    var selectedMinutes by remember { mutableIntStateOf(15) }
    var selectedApps by remember {
        mutableStateOf(FOCUS_APP_CATALOG.filter { it.standard }.map { it.pkg }.toSet())
    }

    var activeSessionId by remember { mutableStateOf<String?>(null) }
    var activeDurationMin by remember { mutableIntStateOf(15) }
    var activeBlocked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var activeStartedMs by remember { mutableLongStateOf(0L) }
    var activeEndsMs by remember { mutableLongStateOf(0L) }
    var serverClockSkewMs by remember { mutableLongStateOf(0L) }
    var remainingSec by remember { mutableLongStateOf(0L) }
    var lastStatusBanner by remember { mutableStateOf<String?>(null) }
    var lastStatusIsGood by remember { mutableStateOf(true) }
    var lastPollMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun applyStats(obj: JSONObject?) {
        val st = obj?.optJSONObject("stats") ?: return
        streak = st.optInt("streak", streak)
        totalMinutes = st.optInt("total_minutes", totalMinutes)
        totalXp = st.optInt("total_xp", totalXp)
        completedCount = st.optInt("completed_count", completedCount)
    }

    fun loadSummary() {
        loadingSummary = true
        focusHttpJson(context, "GET", "/v1/focus/summary") { code, obj, err ->
            loadingSummary = false
            if (code in 200..299 && obj != null) {
                isPlus = obj.optBoolean("is_plus", isPlus)
                val serverNow = obj.optLong("server_now_ms", System.currentTimeMillis())
                serverClockSkewMs = serverNow - System.currentTimeMillis()
                applyStats(obj)
                val act = obj.optJSONObject("active_session")
                if (act != null && act.optString("status") == "active") {
                    activeSessionId = act.optString("session_id")
                    activeDurationMin = act.optInt("duration_min", 15)
                    activeStartedMs = act.optLong("started_at_ms", serverNow)
                    activeEndsMs = act.optLong("ends_at_ms", serverNow)
                    val arr = act.optJSONArray("blocked_apps")
                    activeBlocked = if (arr != null) {
                        (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
                    } else FOCUS_APP_CATALOG.filter { it.standard }.map { it.pkg }.toSet()
                } else {
                    activeSessionId = null
                }
            } else if (err != null) {
                lastStatusBanner = err
                lastStatusIsGood = false
            }
        }
    }

    fun reportBreak(reasonPkg: String) {
        val sid = activeSessionId ?: return
        if (busy) return
        busy = true
        val body = JSONObject().put("session_id", sid).put("action", "break").put("broken_app", reasonPkg)
        focusHttpJson(context, "POST", "/v1/focus/report", body) { _, obj, _ ->
            busy = false
            activeSessionId = null
            applyStats(obj)
            val label = if (reasonPkg == "left_app") "leaving the app" else "opening ${appLabelFor(reasonPkg)}"
            lastStatusBanner = "Challenge interrupted by $label."
            lastStatusIsGood = false
        }
    }

    fun reportComplete() {
        val sid = activeSessionId ?: return
        if (busy) return
        busy = true
        val body = JSONObject().put("session_id", sid).put("action", "complete")
        focusHttpJson(context, "POST", "/v1/focus/report", body) { code, obj, err ->
            busy = false
            if (code in 200..299 && obj != null) {
                val xp = obj.optInt("reward_xp", 0)
                activeSessionId = null
                applyStats(obj)
                lastStatusBanner = "Completed! Verified reward: +$xp XP"
                lastStatusIsGood = true
            } else if (code == 409 && obj != null) {
                val sNow = obj.optLong("server_now_ms", System.currentTimeMillis())
                serverClockSkewMs = sNow - System.currentTimeMillis()
                activeEndsMs = obj.optLong("ends_at_ms", activeEndsMs)
                lastStatusBanner = "Waiting for server clock confirmation..."
                lastStatusIsGood = false
            } else {
                lastStatusBanner = err ?: "Could not verify completion."
                lastStatusIsGood = false
            }
        }
    }

    LaunchedEffect(Unit) { loadSummary() }

    // Re-check Usage Access permission on resume
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                usageGranted = hasUsageAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Countdown + real UsageStatsManager anti-cheat polling while session is active
    LaunchedEffect(activeSessionId, activeEndsMs, serverClockSkewMs, usageGranted) {
        val sid = activeSessionId ?: return@LaunchedEffect
        lastPollMs = System.currentTimeMillis()
        while (activeSessionId == sid) {
            val serverNow = System.currentTimeMillis() + serverClockSkewMs
            val left = ((activeEndsMs - serverNow) / 1000L).coerceAtLeast(0L)
            remainingSec = left
            if (usageGranted) {
                val opened = detectOpenedBlockedApp(context, activeBlocked, lastPollMs)
                lastPollMs = System.currentTimeMillis()
                if (opened != null) {
                    reportBreak(opened)
                    break
                }
            }
            if (left <= 0L) {
                reportComplete()
                break
            }
            delay(1000L)
        }
    }

    val totalSec = (activeDurationMin * 60L).coerceAtLeast(1L)
    val targetProgress = if (activeSessionId != null) (1f - remainingSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f) else 0f
    val animProgress by animateFloatAsState(targetProgress, tween(600), label = "focus_prog")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Zero-Scroll Focus", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Verified server stats header
            item(key = "stats") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FocusStatBox("Streak", "$streak d", Icons.Rounded.LocalFireDepartment, Color(0xFFF97316))
                        FocusStatBox("Focus", "$totalMinutes m", Icons.Rounded.Timer, BrandBlue)
                        FocusStatBox("Reward", "$totalXp XP", Icons.Rounded.CheckCircle, BrandEmerald)
                        FocusStatBox("Done", "$completedCount", Icons.Rounded.Shield, Color(0xFF8B5CF6))
                    }
                }
            }

            if (lastStatusBanner != null) {
                item(key = "banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (lastStatusIsGood) BrandEmerald.copy(alpha = 0.14f) else Color(0xFFEF4444).copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lastStatusBanner ?: "",
                            color = if (lastStatusIsGood) BrandEmerald else Color(0xFFDC2626),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Active countdown ring OR setup ring
            item(key = "ring") {
                val mins = if (activeSessionId != null) remainingSec / 60 else selectedMinutes.toLong()
                val secs = if (activeSessionId != null) remainingSec % 60 else 0L
                val timeStr = String.format("%02d:%02d", mins, secs)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(204.dp)) {
                        val stroke = 14.dp.toPx()
                        val inset = stroke / 2f
                        drawArc(
                            color = Color(0xFF94A3B8).copy(alpha = 0.2f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(BrandBlue, Color(0xFF8B5CF6), BrandEmerald, BrandBlue)),
                            startAngle = -90f,
                            sweepAngle = (if (activeSessionId != null) animProgress else 0.18f) * 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeStr,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (activeSessionId != null) {
                                if (usageGranted) "Anti-cheat active" else "Stay in session"
                            } else {
                                if (isPlus) "Plus · Custom Mode" else "Free · Standard Mode"
                            },
                            fontSize = 12.sp,
                            color = if (activeSessionId != null && usageGranted) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Usage Access card
            item(key = "usage_access") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (usageGranted) BrandEmerald.copy(alpha = 0.12f)
                    else Color(0xFFF59E0B).copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (usageGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (usageGranted) BrandEmerald else Color(0xFFD97706),
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (usageGranted) "App detection enabled" else "Enable Usage Access",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (usageGranted) {
                                    "Opening a restricted app immediately breaks the challenge."
                                } else {
                                    "Tap to verify you stay off Instagram, TikTok, and YouTube."
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Duration selector
            if (activeSessionId == null) {
                item(key = "duration") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Duration", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(
                                text = if (isPlus) "$selectedMinutes min (Plus)" else "Fixed 15 / 25 min",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isPlus) {
                            Slider(
                                value = selectedMinutes.toFloat(),
                                onValueChange = { selectedMinutes = (it / 5f).roundToInt() * 5 },
                                valueRange = 5f..120f,
                                steps = 22
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(15, 25).forEach { m ->
                                    val active = selectedMinutes == m
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) BrandBlue.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.clickable { selectedMinutes = m }
                                    ) {
                                        Text(
                                            text = "$m min",
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) BrandBlue else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.clickable { onOpenPlus() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Custom", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // Restricted apps selector
                item(key = "apps") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Restricted Apps", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(
                                text = if (isPlus) "Customize list" else "Standard 3 apps",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FOCUS_APP_CATALOG.forEach { app ->
                                val allowedForTier = isPlus || app.standard
                                val selected = if (isPlus) app.pkg in selectedApps else app.standard
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        selected -> Color(0xFFEF4444).copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                    modifier = Modifier.clickable {
                                        if (!allowedForTier) {
                                            Toast.makeText(context, "Custom app selection is part of Article Edu Plus.", Toast.LENGTH_SHORT).show()
                                            onOpenPlus()
                                            return@clickable
                                        }
                                        if (isPlus) {
                                            val next = selectedApps.toMutableSet()
                                            if (app.pkg in next && next.size > 1) next.remove(app.pkg) else next.add(app.pkg)
                                            selectedApps = next
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (allowedForTier) Icons.Rounded.Block else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (selected) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = app.label,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Start / Give Up action
            item(key = "cta") {
                if (activeSessionId == null) {
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            lastStatusBanner = null
                            val pkgs = JSONArray()
                            val chosen = if (isPlus) selectedApps else FOCUS_APP_CATALOG.filter { it.standard }.map { it.pkg }.toSet()
                            chosen.forEach { pkgs.put(it) }
                            val body = JSONObject()
                                .put("duration_min", selectedMinutes)
                                .put("blocked_apps", pkgs)
                            focusHttpJson(context, "POST", "/v1/focus/start", body) { code, obj, err ->
                                busy = false
                                if (code in 200..299 && obj != null) {
                                    val sNow = obj.optLong("server_now_ms", System.currentTimeMillis())
                                    serverClockSkewMs = sNow - System.currentTimeMillis()
                                    activeSessionId = obj.optString("session_id")
                                    activeDurationMin = obj.optInt("duration_min", selectedMinutes)
                                    activeStartedMs = obj.optLong("started_at_ms", sNow)
                                    activeEndsMs = obj.optLong("ends_at_ms", sNow + selectedMinutes * 60_000L)
                                    val arr = obj.optJSONArray("blocked_apps")
                                    activeBlocked = if (arr != null) {
                                        (0 until arr.length()).map { arr.optString(it) }.toSet()
                                    } else chosen
                                    lastPollMs = System.currentTimeMillis()
                                } else {
                                    lastStatusBanner = err ?: "Could not start challenge."
                                    lastStatusIsGood = false
                                }
                            }
                        },
                        enabled = !busy && !loadingSummary,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (busy) "Starting..." else "Start Verified Focus",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    Button(
                        onClick = { reportBreak("left_app") },
                        enabled = !busy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Give Up & End Session", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Timers and rewards are verified centrally — device clock changes cannot bypass challenges.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FocusStatBox(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Text(label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
