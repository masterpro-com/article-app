package online.uzarticle.edu.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.SpeakingPromptItem
import online.uzarticle.edu.data.TinyAsrEngine
import online.uzarticle.edu.ui.theme.BrandEmerald
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun SpeakingTinyAsrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val defaultPrompts = remember {
        listOf(
            SpeakingPromptItem(
                id = "def_p1",
                part = "Part 1",
                topic = "Hometown",
                level = "A2–B1",
                prompt = "Describe your hometown and what makes it special for visitors.",
                bullets = listOf("Where it is located", "What people visit there", "Recent changes"),
                tip = "Aim for 3–4 natural sentences with one concrete detail."
            ),
            SpeakingPromptItem(
                id = "def_p2",
                part = "Part 2",
                topic = "A Memorable Article",
                level = "B2",
                prompt = "Talk about a book or article that changed how you think.",
                bullets = listOf("What it was about", "When you read it", "Why it mattered to you"),
                tip = "Speak steadily for 1.5–2 minutes covering every bullet point."
            ),
            SpeakingPromptItem(
                id = "def_p3",
                part = "Part 3",
                topic = "Technology & Learning",
                level = "B2–C1",
                prompt = "How has technology changed the way young people learn foreign languages?",
                bullets = listOf("Authentic media access", "Feedback vs deep practice", "Risks of distraction"),
                tip = "Give a clear opinion, a reason, and a brief real-world example."
            )
        )
    }
    var allPrompts by remember { mutableStateOf(defaultPrompts) }
    val partLabels = remember { listOf("Part 1", "Part 2", "Part 3") }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var promptOffset by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        ArticleApi.fetchParsedSpeaking(
            context = context,
            onResult = { list, _ -> if (list.isNotEmpty()) allPrompts = list },
            onError = { /* Keep built-in offline prompts */ }
        )
    }

    val currentPart = partLabels[selectedIdx]
    val partPrompts = allPrompts.filter { it.part.equals(currentPart, ignoreCase = true) }.ifEmpty { defaultPrompts.filter { it.part == currentPart } }
    val activePrompt = partPrompts[promptOffset % partPrompts.size]
    var selectedLang by remember { mutableStateOf("auto") }
    var detectedLangLabel by remember { mutableStateOf("") }
    var committedText by remember { mutableStateOf("") }
    var partialText by remember { mutableStateOf("") }
    var isLoadingModel by remember { mutableStateOf(false) }
    var modelReady by remember { mutableStateOf(false) }
    var modelError by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var secondsElapsed by remember { mutableIntStateOf(0) }
    val stopFlag = remember { AtomicBoolean(false) }

    LaunchedEffect(Unit) {
        isLoadingModel = true
        val res = withContext(Dispatchers.IO) { TinyAsrEngine.ensureLoaded(context) }
        isLoadingModel = false
        res.onSuccess {
            modelReady = true
            modelError = null
        }.onFailure { err ->
            modelReady = false
            modelError = err.message ?: "Offline speech model unavailable."
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            secondsElapsed += 1
        }
    }

    @SuppressLint("MissingPermission")
    fun startRecording() {
        if (!modelReady || isRecording) return
        stopFlag.set(false)
        isRecording = true
        partialText = ""
        val chosenLang = selectedLang
        Thread {
            val mainPre = android.os.Handler(android.os.Looper.getMainLooper())
            if (chosenLang != "auto") {
                val lRes = TinyAsrEngine.ensureLoaded(context, chosenLang)
                if (lRes.isFailure) {
                    mainPre.post {
                        modelError = lRes.exceptionOrNull()?.message ?: "Language model unavailable."
                        isRecording = false
                    }
                    return@Thread
                }
            }
            var activeLang = if (chosenLang == "auto") "en" else chosenLang
            var session = if (chosenLang == "auto" && TinyAsrEngine.isAutoDetectReady()) 0L else TinyAsrEngine.startSession(activeLang)
            if (chosenLang != "auto" && session == 0L) {
                val msg = TinyAsrEngine.lastError().ifBlank { "Could not start listening." }
                mainPre.post {
                    modelError = msg
                    isRecording = false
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
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    modelError = "Microphone could not be initialized."
                    isRecording = false
                }
                return@Thread
            }

            val main = android.os.Handler(android.os.Looper.getMainLooper())
            val shortBuf = ShortArray(sr / 5)
            val floatBuf = FloatArray(shortBuf.size)
            runCatching { recorder.startRecording() }
            val introChunks = ArrayList<FloatArray>()
            var introSamples = 0
            while (!stopFlag.get()) {
                val n = recorder.read(shortBuf, 0, shortBuf.size)
                if (n > 0) {
                    for (i in 0 until n) floatBuf[i] = shortBuf[i] / 32768f
                    val chunk = if (n == floatBuf.size) floatBuf.copyOf() else floatBuf.copyOf(n)
                    if (session == 0L) {
                        introChunks.add(chunk)
                        introSamples += chunk.size
                        if (introSamples >= (sr * 3) / 2) {
                            val combined = FloatArray(introSamples)
                            var pos = 0
                            for (c in introChunks) {
                                System.arraycopy(c, 0, combined, pos, c.size)
                                pos += c.size
                            }
                            val cand = if (TinyAsrEngine.hasUzbekPack(context)) "en,ru,uz-Latn" else "en,ru"
                            val det = TinyAsrEngine.detectLanguage(combined, cand)
                            if (det != null && det.second >= 0.45f) {
                                activeLang = det.first
                            }
                            TinyAsrEngine.ensureLoaded(context, activeLang)
                            session = TinyAsrEngine.startSession(activeLang)
                            main.post { detectedLangLabel = activeLang.uppercase() }
                            if (session != 0L) {
                                for (c in introChunks) {
                                    TinyAsrEngine.pushAudio(session, c)
                                }
                            }
                            introChunks.clear()
                        }
                        continue
                    }
                    val ev = TinyAsrEngine.parseEvents(TinyAsrEngine.pushAudio(session, chunk))
                    if (ev.committedAppend.isNotEmpty() || ev.partial != null) {
                        main.post {
                            if (ev.committedAppend.isNotEmpty()) {
                                committedText = if (committedText.isBlank()) ev.committedAppend
                                else "$committedText ${ev.committedAppend}"
                            }
                            if (ev.partial != null) partialText = ev.partial
                        }
                    }
                }
            }
            runCatching { recorder.stop(); recorder.release() }
            val finEv = TinyAsrEngine.parseEvents(TinyAsrEngine.finishSession(session))
            TinyAsrEngine.closeSession(session)
            main.post {
                if (finEv.replaceAll != null && finEv.replaceAll.isNotBlank()) {
                    committedText = finEv.replaceAll
                } else if (finEv.committedAppend.isNotEmpty()) {
                    committedText = if (committedText.isBlank()) finEv.committedAppend
                    else "$committedText ${finEv.committedAppend}"
                }
                partialText = ""
                isRecording = false
            }
        }.start()
    }

    DisposableEffect(Unit) { onDispose { stopFlag.set(true) } }
    BackHandler { stopFlag.set(true); onBack() }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording()
        else Toast.makeText(context, "Microphone permission is required.", Toast.LENGTH_SHORT).show()
    }

    val fullText = listOf(committedText, partialText).filter { it.isNotBlank() }.joinToString(" ").trim()
    val wordCount = if (fullText.isBlank()) 0 else fullText.split(Regex("\\s+")).size
    val wpm = if (secondsElapsed >= 3 && wordCount > 0) ((wordCount * 60f) / secondsElapsed).toInt() else 0
    val mins = secondsElapsed / 60
    val secs = secondsElapsed % 60
    val formattedTime = "%d:%02d".format(mins, secs)

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val micBgColor by animateColorAsState(
        targetValue = when {
            isRecording -> Color(0xFFDC2626)
            modelReady -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(250),
        label = "micBg"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header with clean status pill
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { stopFlag.set(true); onBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Speaking Practice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Practice speaking fluently",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        modelReady -> BrandEmerald.copy(alpha = 0.14f)
                        isLoadingModel -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isLoadingModel) {
                            CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.6.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (modelReady) BrandEmerald else Color(0xFF94A3B8))
                            )
                        }
                        Text(
                            text = when {
                                modelReady -> "Offline Ready"
                                isLoadingModel -> "Loading"
                                else -> "Unavailable"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (modelReady) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented IELTS Part Tabs
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        partLabels.forEachIndexed { idx, label ->
                            val selected = selectedIdx == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { selectedIdx = idx; promptOffset = 0 }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Prompt Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        MaterialTheme.colorScheme.surface
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "IELTS ${activePrompt.part.uppercase()} · ${activePrompt.topic.uppercase()}",
                                fontSize = 11.sp,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            if (partPrompts.size > 1) {
                                Text(
                                    text = "Next (${(promptOffset % partPrompts.size) + 1}/${partPrompts.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { promptOffset += 1 }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        SelectionContainer {
                            Text(
                                text = activePrompt.prompt,
                                style = MaterialTheme.typography.titleMedium,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (activePrompt.bullets.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                activePrompt.bullets.forEach { b ->
                                    Text(
                                        text = "• $b",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (activePrompt.tip.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Tip: ${activePrompt.tip}",
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("auto" to (if (detectedLangLabel.isNotBlank()) "Auto · $detectedLangLabel" else "Auto"), "uz" to "O‘zbek", "en" to "English", "ru" to "Русский").forEach { (code, label) ->
                                FilterChip(
                                    selected = selectedLang == code,
                                    onClick = { if (!isRecording) selectedLang = code },
                                    label = { Text(label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Compact 3-Metric Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpeakingMetricCard(
                        label = "Duration",
                        value = formattedTime,
                        icon = Icons.Rounded.Timer,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    SpeakingMetricCard(
                        label = "Words",
                        value = "$wordCount",
                        icon = Icons.Rounded.TextFields,
                        accent = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f)
                    )
                    SpeakingMetricCard(
                        label = "Pace",
                        value = if (wpm > 0) "$wpm WPM" else "—",
                        icon = Icons.Rounded.Speed,
                        accent = if (wpm in 110..170) BrandEmerald else Color(0xFFD97706),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Live Centered Pulse Microphone
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isRecording) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDC2626).copy(alpha = 0.22f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(micBgColor)
                                .clickable(enabled = modelReady && !isLoadingModel) {
                                    if (isRecording) {
                                        stopFlag.set(true)
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) startRecording()
                                        else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isRecording) "Stop" else "Speak",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when {
                            isRecording -> "Listening live · Tap to stop"
                            isLoadingModel -> "Preparing voice recognition..."
                            modelReady -> "Tap microphone to speak"
                            else -> modelError ?: "Voice recognition is unavailable on this device"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (modelError != null && !modelReady) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Elevated Live Transcript Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Live Transcript",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (fullText.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Speaking", fullText))
                                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        committedText = ""
                                        partialText = ""
                                        secondsElapsed = 0
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                            IconButton(
                                onClick = { secondsElapsed = 0 },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset Timer", modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        if (fullText.isBlank()) {
                            Text(
                                text = if (isRecording) "Speak naturally — your words will appear here in real time."
                                else "Your transcribed speech will appear here with zero internet required.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            SelectionContainer {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (committedText.isNotBlank()) {
                                        Text(
                                            text = committedText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            lineHeight = 24.sp
                                        )
                                    }
                                    if (partialText.isNotBlank()) {
                                        Text(
                                            text = partialText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeakingMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
