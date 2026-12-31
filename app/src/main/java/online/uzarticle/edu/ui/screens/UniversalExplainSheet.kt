package online.uzarticle.edu.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.UserStore
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.IosShimmerLines
import online.uzarticle.edu.ui.theme.iosGlassShimmer
import online.uzarticle.edu.ui.theme.iosGlassSurface
import online.uzarticle.edu.ui.theme.iosPressClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalExplainSheet(
    blockType: String,
    title: String,
    selectedText: String,
    contentContext: String,
    subtitleContext: String = "",
    onHighlightColor: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val strongFg = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mutedFg = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    var noteInput by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun askAi(note: String) {
        loading = true
        errorMsg = null
        ArticleApi.explainBlock(
            context = context,
            blockType = blockType,
            title = title,
            selectedText = selectedText,
            content = contentContext,
            subtitleText = subtitleContext,
            userNote = note,
            onSuccess = { res ->
                loading = false
                aiAnswer = res
            },
            onError = { err ->
                loading = false
                errorMsg = err
            }
        )
    }

    LaunchedEffect(selectedText, title, blockType) {
        askAi("")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .iosGlassSurface(RoundedCornerShape(28.dp))
                .iosGlassShimmer(active = loading)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f))
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Column {
                    Text(
                        text = "AI Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = strongFg
                    )
                    Text(
                        text = "Summary, highlight & notes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selectedText.isNotBlank() || title.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosGlassSurface(RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (selectedText.isNotBlank()) selectedText else title,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = strongFg
                    )
                }
            }

            if (onHighlightColor != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Highlight",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        "yellow" to Color(0xFFF59E0B),
                        "blue" to BrandBlue,
                        "green" to BrandEmerald
                    ).forEach { (key, col) ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                .iosPressClickable {
                                    onHighlightColor(key)
                                    Toast.makeText(context, "Highlighted", Toast.LENGTH_SHORT).show()
                                }
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = Triple(loading, aiAnswer, errorMsg),
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(tween(240), initialScale = 0.97f)) togetherWith
                        fadeOut(tween(150))
                },
                label = "glassSummaryReveal"
            ) { (isLoading, ans, err) ->
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosGlassSurface(RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            IosShimmerLines()
                        }
                    }
                    !ans.isNullOrBlank() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosGlassSurface(RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = ans,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                color = strongFg
                            )
                        }
                    }
                    !err.isNullOrBlank() -> {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedFg
                        )
                    }
                    else -> Spacer(Modifier.height(4.dp))
                }
            }

            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("Add a note or question") },
                placeholder = { Text("e.g. Explain this part simply") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !loading && noteInput.isNotBlank(),
                    onClick = { askAi(noteInput.trim()) }
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Explain")
                }
                if (!aiAnswer.isNullOrBlank()) {
                    OutlinedButton(
                        shape = RoundedCornerShape(14.dp),
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("AI Summary", aiAnswer))
                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                if (selectedText.isNotBlank() && selectedText.length <= 100) {
                    OutlinedButton(
                        shape = RoundedCornerShape(14.dp),
                        onClick = {
                            UserStore.saveVocabWord(context, selectedText, aiAnswer ?: "")
                            Toast.makeText(context, "Saved to Vocabulary", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save word", modifier = Modifier.size(16.dp))
                    }
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    }
}
