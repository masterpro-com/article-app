package online.uzarticle.edu.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.data.MediaSubtitleGenerator
import online.uzarticle.edu.data.SubtitleLine
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.floatingGlassPill
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

private fun resolveDisplayName(context: Context, uri: Uri): String {
    var name = "selected_media"
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val v = c.getString(idx)
                    if (!v.isNullOrBlank()) name = v
                }
            }
        }
    }
    return name
}

private fun formatSrtTime(sec: Float): String {
    val totalMs = (sec.coerceAtLeast(0f) * 1000f).toLong()
    val h = totalMs / 3_600_000L
    val m = (totalMs % 3_600_000L) / 60_000L
    val s = (totalMs % 60_000L) / 1000L
    val ms = totalMs % 1000L
    return String.format(Locale.US, "%02d:%02d:%02d,%03d", h, m, s, ms)
}

private fun buildSrtContent(lines: List<SubtitleLine>): String {
    val sb = StringBuilder()
    lines.forEachIndexed { idx, line ->
        sb.append(idx + 1).append('\n')
        sb.append(formatSrtTime(line.startSec))
            .append(" --> ")
            .append(formatSrtTime(line.endSec.coerceAtLeast(line.startSec + 0.5f)))
            .append('\n')
        sb.append(line.text.trim()).append("\n\n")
    }
    return sb.toString()
}

private fun buildPlainTranscript(lines: List<SubtitleLine>): String =
    lines.joinToString("\n") { "[${MediaSubtitleGenerator.formatTimestamp(it.startSec)}] ${it.text.trim()}" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleStudioScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()

    val languages = remember { listOf("en" to "English", "ru" to "Russian", "uk" to "Ukrainian") }
    var selectedLang by remember { mutableStateOf("en") }

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var progressPct by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var lines by remember { mutableStateOf<List<SubtitleLine>>(emptyList()) }
    var pendingExportFormat by remember { mutableStateOf("srt") }

    val cancelFlag = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            cancelFlag.set(true)
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            pickedName = resolveDisplayName(context, uri)
            lines = emptyList()
            progressPct = 0
            errorMsg = null
            statusText = "Ready to generate subtitles offline."
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { outUri ->
        if (outUri != null && lines.isNotEmpty()) {
            val content = if (pendingExportFormat == "srt") buildSrtContent(lines) else buildPlainTranscript(lines)
            val ok = runCatching {
                context.contentResolver.openOutputStream(outUri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                true
            }.getOrDefault(false)
            Toast.makeText(
                context,
                if (ok) "Saved ${pendingExportFormat.uppercase(Locale.US)} file." else "Could not save file.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun startGeneration() {
        val uri = pickedUri ?: return
        if (running) return
        running = true
        progressPct = 0
        errorMsg = null
        lines = emptyList()
        statusText = "Preparing media on device..."
        cancelFlag.set(false)
        val lang = selectedLang
        val display = pickedName.ifBlank { "media" }

        Thread {
            val main = Handler(Looper.getMainLooper())
            val studioDir = File(context.applicationContext.filesDir, "subtitle_studio").apply { mkdirs() }
            val tempFile = File(studioDir, "input_${System.currentTimeMillis()}.media")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output -> input.copyTo(output, bufferSize = 64 * 1024) }
                } ?: throw IllegalStateException("Could not open the selected file.")

                if (cancelFlag.get()) {
                    main.post { running = false; statusText = "Cancelled." }
                    return@Thread
                }

                main.post { statusText = "Generating subtitles offline..." }
                val res = MediaSubtitleGenerator.generate(
                    context = context,
                    mediaId = "studio_${display.hashCode()}",
                    mediaFile = tempFile,
                    lang = lang,
                    onProgress = { pct -> main.post { progressPct = pct } },
                    onLinesUpdated = { updated -> main.post { lines = updated } },
                    shouldStop = { cancelFlag.get() }
                )
                main.post {
                    running = false
                    res.onSuccess { finalLines ->
                        lines = finalLines
                        progressPct = if (cancelFlag.get()) progressPct else 100
                        statusText = when {
                            cancelFlag.get() -> "Stopped (${finalLines.size} lines captured)."
                            finalLines.isEmpty() -> "No clear speech detected in this file."
                            else -> "Done — ${finalLines.size} subtitle lines ready."
                        }
                    }.onFailure { err ->
                        errorMsg = err.message ?: "Could not generate subtitles."
                        statusText = ""
                    }
                }
            } catch (e: Exception) {
                main.post {
                    running = false
                    errorMsg = e.message ?: "Could not read this media file."
                    statusText = ""
                }
            } finally {
                runCatching { if (tempFile.exists()) tempFile.delete() }
            }
        }.start()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subtitle Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero pick-media card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .floatingGlassPill(shape = RoundedCornerShape(24.dp), dark = isDark, elevation = 6.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(BrandBlue.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (pickedUri == null) Icons.Rounded.Subtitles else Icons.Rounded.AudioFile,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (pickedName.isBlank()) "Offline Media Subtitles" else pickedName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (pickedUri == null)
                                "Pick any audio or video on your phone. Nothing is uploaded."
                            else
                                "Processed privately on your device.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sliding language selector capsule
                val selectedIdx = languages.indexOfFirst { it.first == selectedLang }.coerceAtLeast(0)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(4.dp)
                ) {
                    val segW = maxWidth / languages.size
                    val indX by animateDpAsState(
                        targetValue = segW * selectedIdx,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                        label = "studioLangX"
                    )
                    val segShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .offset(x = indX)
                            .width(segW)
                            .fillMaxHeight()
                            .clip(segShape)
                            .background(BrandBlue.copy(alpha = if (isDark) 0.30f else 0.16f), segShape)
                            .border(
                                0.8.dp,
                                Brush.verticalGradient(listOf(BrandBlue.copy(alpha = 0.45f), BrandBlue.copy(alpha = 0.12f))),
                                segShape
                            )
                    )
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        languages.forEach { (code, label) ->
                            val active = code == selectedLang
                            val txtColor by animateColorAsState(
                                targetValue = if (active) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(180),
                                label = "studioLangCol"
                            )
                            val interaction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(interactionSource = interaction, indication = null, enabled = !running) {
                                        selectedLang = code
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = txtColor
                                )
                            }
                        }
                    }
                }

                // Action row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { mediaPicker.launch(arrayOf("audio/*", "video/*")) },
                        enabled = !running,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick File")
                    }
                    if (running) {
                        Button(
                            onClick = { cancelFlag.set(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Stop")
                        }
                    } else {
                        Button(
                            onClick = { startGeneration() },
                            enabled = pickedUri != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Subtitles, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate")
                        }
                    }
                }

                if (running || progressPct in 1..99) {
                    LinearProgressIndicator(
                        progress = { (progressPct.coerceIn(0, 100)) / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = BrandBlue
                    )
                    Text(
                        text = "$progressPct% · $statusText",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (statusText.isNotBlank()) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        color = if (lines.isNotEmpty()) BrandEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg ?: "",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Export bar when subtitles exist
            if (lines.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val base = pickedName.substringBeforeLast(".").ifBlank { "subtitles" }
                    OutlinedButton(
                        onClick = {
                            pendingExportFormat = "srt"
                            exportLauncher.launch("${base}.srt")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Save .SRT", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingExportFormat = "txt"
                            exportLauncher.launch("${base}.txt")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Save .TXT", fontSize = 12.sp)
                    }
                    IconButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Subtitles", buildPlainTranscript(lines)))
                            Toast.makeText(context, "Transcript copied.", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy all")
                    }
                }
            }

            // Generated lines list
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(lines, key = { i, l -> "${i}_${l.startSec}" }) { _, line ->
                    val ts = MediaSubtitleGenerator.formatTimestamp(line.startSec)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .clickable {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Subtitle", line.text))
                                Toast.makeText(context, "Copied line.", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = ts,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue,
                            modifier = Modifier.width(54.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = line.text,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
