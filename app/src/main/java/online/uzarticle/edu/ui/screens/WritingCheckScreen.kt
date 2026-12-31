package online.uzarticle.edu.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.ui.theme.IosShimmerLines
import online.uzarticle.edu.ui.theme.iosGlassShimmer
import online.uzarticle.edu.ui.theme.iosGlassSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingCheckScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val strongFg = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    var taskType by remember { mutableStateOf("Task 2") }
    var prompt by remember { mutableStateOf("") }
    var essay by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var errMsg by remember { mutableStateOf<String?>(null) }
    val wordCount = remember(essay) { essay.trim().split(Regex("\\s+")).count { it.isNotBlank() } }

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Writing Check", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Task 1", "Task 2").forEach { t ->
                    FilterChip(
                        selected = taskType == t,
                        onClick = { taskType = t },
                        label = { Text(t) }
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "$wordCount words",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Topic / Question (optional)") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            OutlinedTextField(
                value = essay,
                onValueChange = { essay = it; errMsg = null },
                label = { Text("Write or paste your response") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(210.dp),
                maxLines = 14
            )

            Button(
                onClick = {
                    loading = true
                    errMsg = null
                    ArticleApi.explainBlock(
                        context = context,
                        blockType = "writing",
                        title = "IELTS $taskType",
                        selectedText = essay.trim(),
                        content = prompt.trim(),
                        userNote = "Evaluate this IELTS $taskType essay ($wordCount words). Give an estimated band range, 3 key grammar/vocabulary improvements, and a short improved example sentence.",
                        onSuccess = { res ->
                            loading = false
                            feedback = res
                        },
                        onError = { err ->
                            loading = false
                            errMsg = err
                        }
                    )
                },
                enabled = !loading && wordCount >= 15,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (loading) "Checking..." else "Check Writing")
            }

            AnimatedContent(
                targetState = Triple(loading, feedback, errMsg),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "writingFeedback"
            ) { (isLoad, ans, err) ->
                when {
                    isLoad -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosGlassSurface(RoundedCornerShape(18.dp), dark = isDark)
                                .iosGlassShimmer(true)
                                .padding(16.dp)
                        ) { IosShimmerLines() }
                    }
                    !ans.isNullOrBlank() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosGlassSurface(RoundedCornerShape(18.dp), dark = isDark)
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Feedback", fontWeight = FontWeight.Bold, color = strongFg)
                                }
                                Text(ans, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp, color = strongFg)
                            }
                        }
                    }
                    !err.isNullOrBlank() -> {
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    else -> Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
