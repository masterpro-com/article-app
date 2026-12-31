package online.uzarticle.edu.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.BrandEmerald
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import online.uzarticle.edu.ui.theme.floatingGlassPill
import kotlin.random.Random

private data class GameWord(val en: String, val uz: String, val level: String)

private data class GapQuestion(
    val sentence: String,
    val answer: String,
    val options: List<String>,
    val hint: String
)

private val BUILTIN_WORDS = listOf(
    GameWord("achieve", "erishmoq", "B1"),
    GameWord("reliable", "ishonchli", "B2"),
    GameWord("curious", "qiziquvchan", "B1"),
    GameWord("improve", "yaxshilamoq", "A2"),
    GameWord("evidence", "dalil", "B2"),
    GameWord("habit", "odat", "B1"),
    GameWord("decision", "qaror", "B1"),
    GameWord("patience", "sabr", "B2"),
    GameWord("effort", "harakat", "B1"),
    GameWord("flexible", "moslashuvchan", "B2"),
    GameWord("concise", "lo'nda", "C1"),
    GameWord("insight", "chuqur tushuncha", "C1"),
    GameWord("benefit", "foyda", "B1"),
    GameWord("challenge", "qiyinchilik", "B1"),
    GameWord("creative", "ijodkor", "B1"),
    GameWord("fluent", "ravon", "B2"),
    GameWord("growth", "o'sish", "B1"),
    GameWord("journey", "sayohat", "A2"),
    GameWord("outcome", "natija", "B2"),
    GameWord("purpose", "maqsad", "B1"),
    GameWord("research", "tadqiqot", "B2"),
    GameWord("solution", "yechim", "B1"),
    GameWord("steady", "barqaror", "B2"),
    GameWord("summary", "xulosa", "B1"),
    GameWord("balance", "muvozanat", "B1"),
    GameWord("context", "kontekst", "B2"),
    GameWord("memory", "xotira", "A2"),
    GameWord("support", "qo'llab-quvvatlash", "B1"),
    GameWord("persist", "qat'iyatli bo'lmoq", "C1"),
    GameWord("discover", "kashf qilmoq", "B1")
)

private val GAP_QUESTIONS = listOf(
    GapQuestion("She studied every morning to ___ her speaking skills.", "improve", listOf("improve", "ignore", "cancel", "borrow"), "make better"),
    GapQuestion("Reading books daily is a great ___ for building vocabulary.", "habit", listOf("habit", "noise", "border", "ticket"), "repeated routine"),
    GapQuestion("We need strong ___ before making a final decision.", "evidence", listOf("evidence", "weather", "shadow", "pocket"), "proof or facts"),
    GapQuestion("His answer was short, clear, and ___.", "concise", listOf("concise", "noisy", "heavy", "broken"), "brief and clear"),
    GapQuestion("Learning a new language requires ___ and daily practice.", "patience", listOf("patience", "traffic", "danger", "wallet"), "staying calm over time"),
    GapQuestion("A ___ schedule lets you study when you feel most focused.", "flexible", listOf("flexible", "frozen", "narrow", "silent"), "able to adapt"),
    GapQuestion("After testing three ideas, we finally found the right ___.", "solution", listOf("solution", "accent", "season", "island"), "answer to a problem"),
    GapQuestion("Good sleep gives you a clear ___ during the whole day.", "benefit", listOf("benefit", "mistake", "burden", "delay"), "positive advantage"),
    GapQuestion("He stayed calm and ___ even when the task became hard.", "steady", listOf("steady", "absent", "fragile", "random"), "consistent and firm"),
    GapQuestion("Sharing short summaries helps your ___ last much longer.", "memory", listOf("memory", "engine", "corner", "mirror"), "ability to recall")
)

private fun getBestScore(ctx: Context, key: String): Int =
    ctx.applicationContext.getSharedPreferences("article_edu_games", Context.MODE_PRIVATE).getInt(key, 0)

private fun saveBestScore(ctx: Context, key: String, score: Int): Int {
    val prefs = ctx.applicationContext.getSharedPreferences("article_edu_games", Context.MODE_PRIVATE)
    val prev = prefs.getInt(key, 0)
    return if (score > prev) {
        prefs.edit().putInt(key, score).apply()
        score
    } else prev
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineGamesScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val isDark = LocalIsDarkTheme.current
    val tabs = remember { listOf("sprint" to "Word Sprint", "builder" to "Word Builder", "gap" to "Gap Fill") }
    var activeTab by remember { mutableStateOf("sprint") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline Games", fontWeight = FontWeight.Bold) },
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
            // Sliding liquid-glass game selector capsule
            val selectedIdx = tabs.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .floatingGlassPill(shape = RoundedCornerShape(22.dp), dark = isDark, elevation = 6.dp)
                    .padding(4.dp)
            ) {
                val segW = maxWidth / tabs.size
                val indX by animateDpAsState(
                    targetValue = segW * selectedIdx,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                    label = "gameTabX"
                )
                val segShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .offset(x = indX)
                        .width(segW)
                        .fillMaxHeight()
                        .clip(segShape)
                        .background(BrandBlue.copy(alpha = if (isDark) 0.30f else 0.16f), segShape)
                        .border(
                            0.8.dp,
                            Brush.verticalGradient(listOf(BrandBlue.copy(alpha = 0.48f), BrandBlue.copy(alpha = 0.12f))),
                            segShape
                        )
                )
                Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    tabs.forEach { (key, label) ->
                        val active = key == activeTab
                        val txtCol by animateColorAsState(
                            targetValue = if (active) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(180),
                            label = "gameTabCol"
                        )
                        val interaction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(interactionSource = interaction, indication = null) { activeTab = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = txtCol,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    "sprint" -> WordSprintGame(isDark = isDark)
                    "builder" -> WordBuilderGame(isDark = isDark)
                    else -> GapFillGame(isDark = isDark)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun WordSprintGame(isDark: Boolean) {
    val context = LocalContext.current
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(getBestScore(context, "sprint_best")) }
    var current by remember { mutableStateOf(BUILTIN_WORDS.random()) }
    var options by remember { mutableStateOf(emptyList<String>()) }
    var feedbackKey by remember { mutableStateOf<String?>(null) }

    fun nextRound() {
        val target = BUILTIN_WORDS.random()
        val wrong = BUILTIN_WORDS.filter { it.en != target.en }.shuffled().take(3).map { it.uz }
        current = target
        options = (wrong + target.uz).shuffled()
        feedbackKey = null
    }

    fun startNew() {
        started = true
        finished = false
        timeLeft = 60
        lives = 3
        score = 0
        combo = 0
        nextRound()
    }

    LaunchedEffect(started, finished) {
        if (started && !finished) {
            while (timeLeft > 0 && lives > 0) {
                delay(1000)
                timeLeft--
            }
            finished = true
            best = saveBestScore(context, "sprint_best", score)
        }
    }

    LaunchedEffect(feedbackKey) {
        if (feedbackKey != null) {
            delay(360)
            if (lives <= 0) {
                finished = true
                best = saveBestScore(context, "sprint_best", score)
            } else {
                nextRound()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .floatingGlassPill(shape = RoundedCornerShape(24.dp), dark = isDark, elevation = 6.dp)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Stats row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Best: $best", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(3) { i ->
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = if (i < lives) Color(0xFFEF4444) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("${timeLeft}s", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
            }
        }

        if (!started || finished) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (finished) "Score: $score" else "60-Second Word Sprint",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (finished)
                    if (score >= best && score > 0) "New personal record!" else "Keep practicing offline to beat $best."
                else
                    "Match each English word to its Uzbek meaning before the timer ends.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Button(onClick = { startNew() }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (finished) "Play Again" else "Start Sprint")
            }
        } else {
            LinearProgressIndicator(
                progress = { timeLeft / 60f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = BrandBlue
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Score: $score", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (combo >= 2) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("x${minOf(combo, 4)} combo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandEmerald)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandBlue.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(current.level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
            }
            Text(
                text = current.en,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            options.forEach { opt ->
                val isCorrect = opt == current.uz
                val isPicked = opt == feedbackKey
                val bg = when {
                    feedbackKey == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                    isCorrect -> BrandEmerald.copy(alpha = 0.28f)
                    isPicked -> Color(0xFFEF4444).copy(alpha = 0.28f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(
                            1.dp,
                            when {
                                feedbackKey != null && isCorrect -> BrandEmerald
                                feedbackKey != null && isPicked -> Color(0xFFEF4444)
                                else -> Color.Transparent
                            },
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = feedbackKey == null) {
                            feedbackKey = opt
                            if (isCorrect) {
                                combo++
                                score += 10 * minOf(combo, 4)
                            } else {
                                combo = 0
                                lives--
                            }
                        }
                        .padding(vertical = 13.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(opt, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBuilderGame(isDark: Boolean) {
    val context = LocalContext.current
    var target by remember { mutableStateOf(BUILTIN_WORDS.random()) }
    val shuffledLetters = remember { mutableStateListOf<Pair<Int, Char>>() }
    val pickedIndices = remember { mutableStateListOf<Int>() }
    var solved by remember { mutableStateOf(0) }
    var best by remember { mutableIntStateOf(getBestScore(context, "builder_best")) }
    var showHint by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    fun loadWord(w: GameWord = BUILTIN_WORDS.random()) {
        target = w
        shuffledLetters.clear()
        pickedIndices.clear()
        val chars = w.en.uppercase().toList().shuffled(Random(System.nanoTime()))
        chars.forEachIndexed { idx, c -> shuffledLetters.add(idx to c) }
        showHint = false
        status = ""
    }

    LaunchedEffect(Unit) { loadWord() }

    val built = pickedIndices.mapNotNull { i -> shuffledLetters.firstOrNull { it.first == i }?.second }.joinToString("")
    LaunchedEffect(built) {
        if (built.length == target.en.length && built.isNotEmpty()) {
            if (built.equals(target.en, ignoreCase = true)) {
                solved++
                best = saveBestScore(context, "builder_best", solved)
                status = "Correct!"
                delay(700)
                loadWord()
            } else {
                status = "Try again"
                delay(500)
                pickedIndices.clear()
                status = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .floatingGlassPill(shape = RoundedCornerShape(24.dp), dark = isDark, elevation = 6.dp)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Solved: $solved", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Best: $best", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B))
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(BrandBlue.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text("${target.level} · Uzbek meaning", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
        }
        Text(target.uz, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

        if (showHint) {
            Text(
                text = "Starts with “${target.en.take(2).uppercase()}...” (${target.en.length} letters)",
                fontSize = 12.sp,
                color = BrandEmerald,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Answer slots
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (built.isEmpty()) "_ ".repeat(target.en.length).trim() else built,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = when (status) {
                    "Correct!" -> BrandEmerald
                    "Try again" -> Color(0xFFEF4444)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // Letter tiles
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            shuffledLetters.forEach { (id, ch) ->
                val used = pickedIndices.contains(id)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            else BrandBlue.copy(alpha = if (isDark) 0.28f else 0.16f)
                        )
                        .border(
                            1.dp,
                            if (used) Color.Transparent else BrandBlue.copy(alpha = 0.45f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = !used && status != "Correct!") {
                            pickedIndices.add(id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f) else BrandBlue
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (pickedIndices.isNotEmpty()) pickedIndices.removeAt(pickedIndices.lastIndex) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Undo", fontSize = 12.sp)
            }
            OutlinedButton(onClick = { showHint = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Hint", fontSize = 12.sp)
            }
            OutlinedButton(onClick = { loadWord() }, modifier = Modifier.weight(1f)) {
                Text("Skip", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun GapFillGame(isDark: Boolean) {
    val context = LocalContext.current
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(getBestScore(context, "gap_best")) }
    var picked by remember { mutableStateOf<String?>(null) }

    val order = remember { GAP_QUESTIONS.shuffled() }
    val q = order[qIndex % order.size]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .floatingGlassPill(shape = RoundedCornerShape(24.dp), dark = isDark, elevation = 6.dp)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Best: $best", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B))
        }
        Text(
            text = "Hint: ${q.hint}",
            fontSize = 12.sp,
            color = BrandBlue,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = q.sentence,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 27.sp
        )
        q.options.forEach { opt ->
            val isCorrect = opt == q.answer
            val isChosen = opt == picked
            val bg = when {
                picked == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                isCorrect -> BrandEmerald.copy(alpha = 0.28f)
                isChosen -> Color(0xFFEF4444).copy(alpha = 0.28f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .clickable(enabled = picked == null) {
                        picked = opt
                        if (isCorrect) {
                            score += 10
                            best = saveBestScore(context, "gap_best", score)
                        }
                    }
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(opt, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (picked != null) {
            Button(
                onClick = {
                    picked = null
                    qIndex++
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next Sentence")
            }
        }
    }
}
