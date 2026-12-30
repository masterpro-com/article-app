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
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import online.uzarticle.edu.data.TinyAsrEngine
import online.uzarticle.edu.ui.theme.BrandEmerald
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun SpeakingTinyAsrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prompts = remember {
        listOf(
            "Part 1" to "Describe your hometown and what makes it special for visitors.",
            "Part 2" to "Talk about a book or article that changed how you think. Explain what it was about and why it mattered.",
            "Part 3" to "How has technology changed the way young people learn foreign languages?"
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf("en") }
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

    val recordThreadRef = remember { mutableStateOf<Thread?>(null) }

    @SuppressLint("MissingPermission")
    fun startRecording() {
        if (!modelReady || isRecording) return
        stopFlag.set(false)
        isRecording = true
        partialText = ""
        val lang = selectedLang
        val t = Thread {
            val session = TinyAsrEngine.startSession(lang)
            if (session == 0L) {
                val msg = TinyAsrEngine.lastError().ifBlank { "Could not start TinyASR session." }
                android.os.Handler(android.os.Looper.getMainLooper()).post {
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
            val shortBuf = ShortArray(sr / 5) // 200ms smooth streaming chunks
            val floatBuf = FloatArray(shortBuf.size)
            runCatching { recorder.startRecording() }
            while (!stopFlag.get()) {
                val n = recorder.read(shortBuf, 0, shortBuf.size)
                if (n > 0) {
                    for (i in 0 until n) {
                        floatBuf[i] = shortBuf[i] / 32768f
                    }
                    val chunk = if (n == floatBuf.size) floatBuf else floatBuf.copyOf(n)
                    val evJson = TinyAsrEngine.pushAudio(session, chunk)
                    val ev = TinyAsrEngine.parseEvents(evJson)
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
            val finJson = TinyAsrEngine.finishSession(session)
            val finEv = TinyAsrEngine.parseEvents(finJson)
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
        }
        recordThreadRef.value = t
        t.start()
    }

    fun stopRecording() {
        stopFlag.set(true)
    }

    DisposableEffect(Unit) {
        onDispose {
            stopFlag.set(true)
        }
    }

    BackHandler {
        stopFlag.set(true)
        onBack()
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording()
        else Toast.makeText(context, "Microphone permission is required.", Toast.LENGTH_SHORT).show()
    }

    val fullText = listOf(committedText, partialText).filter { it.isNotBlank() }.joinToString(" ").trim()
    val wordCount = if (fullText.isBlank()) 0 else fullText.split(Regex("\\s+")).size
    val wpm = if (secondsElapsed >= 3 && wordCount > 0) ((wordCount * 60f) / secondsElapsed).toInt() else 0

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 6.dp, vertical = 6.dp),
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
                    text = if (modelReady) "TinyASR Offline Engine Ready" else "On-device Speech Recognition",
                    fontSize = 11.sp,
                    color = if (modelReady) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    prompts.forEachIndexed { idx, (label, _) ->
                        if (selectedIdx == idx) {
                            Button(onClick = { selectedIdx = idx }, modifier = Modifier.weight(1f)) { Text(label) }
                        } else {
                            OutlinedButton(onClick = { selectedIdx = idx }, modifier = Modifier.weight(1f)) { Text(label) }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            prompts[selectedIdx].first.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandEmerald
                        )
                        Spacer(Modifier.height(6.dp))
                        SelectionContainer {
                            Text(
                                prompts[selectedIdx].second,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("en" to "English", "ru" to "Russian", "uk" to "Ukrainian").forEach { (code, label) ->
                                FilterChip(
                                    selected = selectedLang == code,
                                    onClick = { if (!isRecording) selectedLang = code },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${secondsElapsed}s", fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "$wordCount words",
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "$wpm WPM",
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.Bold,
                            color = if (wpm in 110..170) BrandEmerald else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isLoadingModel) {
                item {
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Text("Preparing bundled offline TinyASR model...")
                        }
                    }
                }
            }

            if (modelError != null) {
                item {
                    Text(
                        modelError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = modelReady && !isLoadingModel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                    ),
                    onClick = {
                        if (isRecording) {
                            stopRecording()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) startRecording()
                            else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                ) {
                    Icon(
                        if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isRecording) "Stop Listening" else "Start Speaking (Offline)")
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Live Transcript", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (fullText.isNotBlank()) {
                                IconButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Speaking", fullText))
                                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy")
                                }
                                IconButton(onClick = {
                                    committedText = ""
                                    partialText = ""
                                    secondsElapsed = 0
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Clear")
                                }
                            }
                            IconButton(onClick = { secondsElapsed = 0 }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset Timer")
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            if (fullText.isBlank()) {
                                Text(
                                    if (isRecording) "Listening..." else "Tap Start Speaking and talk naturally. Words appear here live without internet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                SelectionContainer {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (committedText.isNotBlank()) {
                                            Text(committedText, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        if (partialText.isNotBlank()) {
                                            Text(
                                                partialText,
                                                style = MaterialTheme.typography.bodyLarge,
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
}
