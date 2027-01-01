package online.uzarticle.edu.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.FlashcardItem
import online.uzarticle.edu.data.GlobalAudioPlayer
import online.uzarticle.edu.data.GrammarItem
import online.uzarticle.edu.data.ListeningItem
import online.uzarticle.edu.data.MediaItem
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald

@Composable
fun GrammarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<GrammarItem>>(emptyList()) }
    var opened by remember { mutableStateOf<GrammarItem?>(null) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        ArticleApi.fetchParsedGrammar(
            context = context,
            onResult = { list, _ -> items = list; loading = false },
            onError = { err -> errorMsg = err; loading = false }
        )
    }

    val current = opened
    if (current != null) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { opened = null }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Grammar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
                Text(current.level.uppercase(), color = BrandEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                SelectionContainer {
                    Column {
                        Text(current.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(if (current.body.isNotBlank()) current.body else current.summary, style = MaterialTheme.typography.bodyLarge, lineHeight = 25.sp)
                    }
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Grammar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrandEmerald, modifier = Modifier.padding(end = 12.dp))
        }
        if (loading && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (errorMsg != null && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Unable to load grammar ($errorMsg)", color = MaterialTheme.colorScheme.error)
            }
        } else if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No grammar lessons synced yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { g ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { opened = g },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(BrandEmerald.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrandEmerald, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.level.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandEmerald)
                                Text(g.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (g.summary.isNotBlank()) {
                                    Text(g.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListeningScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<ListeningItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    var openedTrack by remember { mutableStateOf<ListeningItem?>(null) }
    var selectedAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    LaunchedEffect(reloadKey) {
        loading = true
        errorMsg = null
        ArticleApi.fetchParsedListening(
            context = context,
            onResult = { list, _ -> items = list; loading = false },
            onError = { err -> errorMsg = err; loading = false }
        )
    }

    val currentTrack = openedTrack
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (currentTrack != null) {
                    openedTrack = null
                    selectedAnswers = emptyMap()
                } else {
                    onBack()
                }
            }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(
                text = currentTrack?.title ?: "Listening",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = BrandBlue, modifier = Modifier.padding(end = 12.dp))
        }

        if (currentTrack != null) {
            val fakeMedia = MediaItem(
                id = "lst_${currentTrack.id}",
                title = currentTrack.title,
                description = currentTrack.description,
                mediaUrl = currentTrack.audioUrl,
                mediaType = "audio",
                level = currentTrack.level,
                authorName = "Article Listening",
                viewsCount = 0
            )
            val active = GlobalAudioPlayer.currentMedia?.id == fakeMedia.id && GlobalAudioPlayer.isPlaying
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = listOfNotNull(currentTrack.level.uppercase().takeIf { it.isNotBlank() }, currentTrack.duration.takeIf { it.isNotBlank() }).joinToString(" · "),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue
                            )
                            Text(currentTrack.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (currentTrack.description.isNotBlank()) {
                                Text(currentTrack.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (currentTrack.audioUrl.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = { GlobalAudioPlayer.toggleOrPlay(context, fakeMedia) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (active) "Pause audio" else "Play audio")
                                }
                            } else {
                                Text(
                                    text = "Transcript mode — read the dialogue carefully and complete the quiz below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (currentTrack.transcript.isNotBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Transcript", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandBlue)
                                Text(
                                    text = currentTrack.transcript,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }

                if (currentTrack.questions.isNotEmpty()) {
                    item {
                        val correctCount = currentTrack.questions.indices.count { i ->
                            selectedAnswers[i] == currentTrack.questions[i].answerIndex
                        }
                        Text(
                            text = if (selectedAnswers.size == currentTrack.questions.size) {
                                "Comprehension Check · Score $correctCount/${currentTrack.questions.size}"
                            } else {
                                "Comprehension Check"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    currentTrack.questions.forEachIndexed { qIdx, qItem ->
                        item(key = "q_$qIdx") {
                            val chosen = selectedAnswers[qIdx]
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("${qIdx + 1}. ${qItem.q}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    qItem.options.forEachIndexed { oIdx, opt ->
                                        val isPicked = chosen == oIdx
                                        val isRight = oIdx == qItem.answerIndex
                                        val bg = when {
                                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            isRight -> BrandEmerald.copy(alpha = 0.16f)
                                            isPicked -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        }
                                        val fg = when {
                                            chosen != null && isRight -> BrandEmerald
                                            chosen != null && isPicked -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bg)
                                                .clickable {
                                                    selectedAnswers = selectedAnswers + (qIdx to oIdx)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(opt, style = MaterialTheme.typography.bodySmall, color = fg, fontWeight = if (isPicked || (chosen != null && isRight)) FontWeight.SemiBold else FontWeight.Normal)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (loading && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (errorMsg != null && items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Unable to load listening ($errorMsg)", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { reloadKey++ }) { Text("Retry") }
            }
        } else if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No listening lessons yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { reloadKey++ }) { Text("Refresh") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { track ->
                    val fakeMedia = MediaItem(
                        id = "lst_${track.id}",
                        title = track.title,
                        description = track.description,
                        mediaUrl = track.audioUrl,
                        mediaType = "audio",
                        level = track.level,
                        authorName = "Article Listening",
                        viewsCount = 0
                    )
                    val active = GlobalAudioPlayer.currentMedia?.id == fakeMedia.id && GlobalAudioPlayer.isPlaying
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            openedTrack = track
                            selectedAnswers = emptyMap()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (active) BrandEmerald else BrandBlue.copy(alpha = 0.16f))
                                    .clickable {
                                        if (track.audioUrl.isNotBlank()) {
                                            GlobalAudioPlayer.toggleOrPlay(context, fakeMedia)
                                        } else {
                                            openedTrack = track
                                            selectedAnswers = emptyMap()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        active -> Icons.Rounded.Pause
                                        track.audioUrl.isNotBlank() -> Icons.Rounded.PlayArrow
                                        else -> Icons.Rounded.Headphones
                                    },
                                    contentDescription = "Open",
                                    tint = if (active) Color.White else BrandBlue
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val meta = listOfNotNull(
                                    track.level.uppercase().takeIf { it.isNotBlank() },
                                    track.duration.takeIf { it.isNotBlank() },
                                    if (track.questions.isNotEmpty()) "${track.questions.size} quiz Qs" else null
                                ).joinToString(" · ")
                                Text(meta, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                                Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (track.description.isNotBlank()) {
                                    Text(track.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
fun FlashcardsScreen(onBack: () -> Unit) {
    var deck by remember {
        mutableStateOf(
            listOf(
                FlashcardItem("1", "Ubiquitous", "Present, appearing, or found everywhere", "Smartphones have become ubiquitous in daily education."),
                FlashcardItem("2", "Mitigate", "Make less severe, serious, or painful", "Public transport can mitigate urban traffic congestion."),
                FlashcardItem("3", "Coherent", "Logical and consistent (IELTS Band 7+)", "Her essay presented a coherent argument with clear examples."),
                FlashcardItem("4", "Resilient", "Able to recover quickly from difficulties", "Resilient learners treat mistakes as feedback."),
                FlashcardItem("5", "Pragmatic", "Dealing with things sensibly and realistically", "We need a pragmatic plan for our weekly study schedule.")
            )
        )
    }
    var idx by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var newWord by remember { mutableStateOf("") }
    var newMeaning by remember { mutableStateOf("") }

    val card = deck[idx.coerceIn(0, deck.lastIndex)]

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Vocabulary Cards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${idx + 1}/${deck.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 14.dp))
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clickable { flipped = !flipped },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (flipped) BrandEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Style, contentDescription = null, tint = if (flipped) BrandEmerald else BrandBlue, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (flipped) card.meaning else card.word,
                            style = if (flipped) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (flipped) card.example else "Tap card to reveal meaning",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { idx = (idx - 1 + deck.size) % deck.size; flipped = false }
                ) { Text("Previous") }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { idx = (idx + 1) % deck.size; flipped = false }
                ) { Text("Next") }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Your Own Card", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = newWord, onValueChange = { newWord = it }, label = { Text("Word or phrase") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newMeaning, onValueChange = { newMeaning = it }, label = { Text("Meaning / translation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        enabled = newWord.isNotBlank() && newMeaning.isNotBlank(),
                        onClick = {
                            deck = deck + FlashcardItem("${System.currentTimeMillis()}", newWord.trim(), newMeaning.trim(), "")
                            idx = deck.lastIndex
                            flipped = false
                            newWord = ""
                            newMeaning = ""
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Card")
                    }
                }
            }
        }
    }
}
