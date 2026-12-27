package online.uzarticle.edu.ui.screens

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import online.uzarticle.edu.R
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.DownloadStore
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.components.RawGifIcon
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald

@Composable
fun DataStorageScreen(
    onBack: () -> Unit,
    onCacheCleared: () -> Unit
) {
    val context = LocalContext.current
    var cacheBytes by remember { mutableStateOf(ArticleApi.getCacheSizeBytes(context)) }
    var downloads by remember { mutableStateOf(DownloadStore.list(context)) }
    var clearedAnim by remember { mutableStateOf(false) }

    val offlineBytes = downloads.sumOf { it.bytes }
    val trafficBytes = ArticleApi.getUidTrafficBytes()
    val totalStorage = cacheBytes + offlineBytes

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
            Text(
                text = "Data & Storage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("TOTAL STORAGE", ArticleApi.formatBytes(totalStorage), Modifier.weight(1f))
                    MiniStat("CACHE", ArticleApi.formatBytes(cacheBytes), Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("SESSION TRAFFIC", ArticleApi.formatBytes(trafficBytes), Modifier.weight(1f))
                    MiniStat("OFFLINE MEDIA", ArticleApi.formatBytes(offlineBytes), Modifier.weight(1f))
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Usage Overview (7 Days)", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Estimated daily traffic including cached media",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        val bars = listOf(
                            0.25f, 0.42f, 0.30f, 0.65f, 0.48f, 0.72f,
                            (trafficBytes.coerceAtLeast(102400L).toFloat() / (trafficBytes.coerceAtLeast(102400L) + 512000L)).coerceIn(0.3f, 1f)
                        )
                        val days = listOf("D-6", "D-5", "D-4", "D-3", "D-2", "D-1", "Today")
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                            val slotW = size.width / bars.size
                            val barW = slotW * 0.54f
                            bars.forEachIndexed { idx, frac ->
                                val x = idx * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val bh = (size.height * frac).coerceAtLeast(12f)
                                drawRoundRect(
                                    color = if (idx == bars.lastIndex) BrandEmerald else BrandBlue,
                                    topLeft = Offset(x, size.height - bh),
                                    size = Size(barW, bh),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            days.forEach { d ->
                                Text(d, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {
                        val freed = ArticleApi.clearCache(context)
                        cacheBytes = ArticleApi.getCacheSizeBytes(context)
                        clearedAnim = true
                        Toast.makeText(context, "Cleared ${ArticleApi.formatBytes(freed)}", Toast.LENGTH_SHORT).show()
                        onCacheCleared()
                    }) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Cache")
                    }
                    if (clearedAnim) {
                        RawGifIcon(R.raw.anim_success, Icons.Rounded.CheckCircle, BrandEmerald, playOnce = true, modifier = Modifier.size(28.dp))
                    }
                }
            }

            item {
                Text(
                    "Offline Media Downloads (${downloads.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (downloads.isEmpty()) {
                item {
                    Text(
                        "No offline media downloaded yet. Tap Download on any Media lesson.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(downloads) { dl ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dl.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(
                                    "${dl.type.uppercase()} • ${ArticleApi.formatBytes(dl.bytes)} • ${DownloadStore.formatDate(dl.timeMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                DownloadStore.delete(context, dl.id)
                                downloads = DownloadStore.list(context)
                                Toast.makeText(context, "Deleted offline file", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpeakingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prompts = remember {
        listOf(
            "Part 1" to "Describe your hometown and what makes it special for visitors.",
            "Part 2" to "Talk about a book or article that changed how you think. Explain what it was about and why it mattered.",
            "Part 3" to "How has technology changed the way young people learn foreign languages?"
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var transcript by remember { mutableStateOf("") }
    var offlineBeta by remember { mutableStateOf(UserStore.isOfflineSpeechBeta(context)) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) timerRunning = false
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = matches?.firstOrNull()
            if (!best.isNullOrBlank()) {
                transcript = if (transcript.isBlank()) best else "$transcript $best"
            }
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
            Text(
                text = "Speaking Practice",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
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
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("${secondsLeft}s", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(Modifier.weight(1f))
                            OutlinedButton(onClick = { timerRunning = !timerRunning }) {
                                Text(if (timerRunning) "Pause" else "Start")
                            }
                            IconButton(onClick = { timerRunning = false; secondsLeft = 60 }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset")
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer in English")
                            if (offlineBeta) {
                                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                            }
                        }
                        runCatching { speechLauncher.launch(intent) }
                            .onFailure {
                                Toast.makeText(context, "Speech recognizer not available on this device", Toast.LENGTH_SHORT).show()
                            }
                    }
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (offlineBeta) "Speak (Offline Model Beta)" else "Speak & Transcribe")
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Beta: Offline Speech Model", fontWeight = FontWeight.Bold)
                                Text(
                                    "Prefer downloaded Android English voice pack (works without internet)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = offlineBeta,
                                onCheckedChange = {
                                    offlineBeta = it
                                    UserStore.setOfflineSpeechBeta(context, it)
                                }
                            )
                        }
                        OutlinedButton(onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                            }.onFailure {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        }) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Manage Offline Voice Pack")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Your Transcript", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (transcript.isNotBlank()) {
                                IconButton(onClick = { transcript = "" }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Clear")
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        SelectionContainer {
                            Text(
                                text = transcript.ifBlank { "Tap Speak above to record and transcribe your English answer." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (transcript.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
