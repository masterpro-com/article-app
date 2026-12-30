package online.uzarticle.edu.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.delay
import kotlin.random.Random
import online.uzarticle.edu.data.ArticleApi
import online.uzarticle.edu.data.DeviceSession
import online.uzarticle.edu.data.UserStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityDevicesScreen(
    onBack: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val context = LocalContext.current
    var sessions by remember { mutableStateOf<List<DeviceSession>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    fun refresh() {
        loading = true
        errorMsg = null
        ArticleApi.listSessions(
            context = context,
            onResult = { list ->
                sessions = list
                loading = false
            },
            onError = { err ->
                errorMsg = err
                loading = false
            }
        )
    }

    LaunchedEffect(Unit) { refresh() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Security & Devices", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active Devices", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Manage devices signed in to your account.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (statusMsg != null) {
                item {
                    Text(statusMsg ?: "", color = Color(0xFF059669), style = MaterialTheme.typography.bodySmall)
                }
            }

            if (loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (errorMsg != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(errorMsg ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { refresh() }) { Text("Retry") }
                    }
                }
            } else {
                items(sessions, key = { it.id }) { s ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (s.isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (s.isCurrent) Icons.Rounded.PhoneAndroid else Icons.Rounded.Devices,
                                    contentDescription = null,
                                    tint = if (s.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    s.deviceName + if (s.isCurrent) " (This device)" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    listOf(s.osVersion, s.location).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { s.createdAt.take(16) },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!s.isCurrent) {
                                TextButton(onClick = {
                                    ArticleApi.terminateSession(
                                        context = context,
                                        sessionId = s.id,
                                        onSuccess = {
                                            statusMsg = "Session terminated."
                                            refresh()
                                        },
                                        onError = { err -> errorMsg = err }
                                    )
                                }) {
                                    Text("Terminate", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDC2626).copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color(0xFFDC2626))
                            Spacer(Modifier.width(8.dp))
                            Text("Danger Zone", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                        Text(
                            "Permanently delete your account and personal data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete Account")
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        var step by remember { mutableStateOf(1) }
        var a by remember { mutableStateOf(Random.nextInt(12, 39)) }
        var b by remember { mutableStateOf(Random.nextInt(6, 19)) }
        var isMultiply by remember { mutableStateOf(false) }
        var puzzleInput by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var showPass by remember { mutableStateOf(false) }
        var confirmHandle by remember { mutableStateOf("") }
        var deleteErr by remember { mutableStateOf<String?>(null) }
        var countdown by remember { mutableStateOf(5) }
        val expectedAnswer = if (isMultiply) a * b else a + b
        val expectedUsername = UserStore.getUsername(context).trim().removePrefix("@")

        LaunchedEffect(step) {
            if (step == 3) {
                countdown = 5
                while (countdown > 0) {
                    delay(1000)
                    countdown--
                }
            }
        }

        AlertDialog(
            onDismissRequest = { if (!deleting) showDeleteConfirm = false },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when (step) {
                            1 -> "Step 1 of 3 · Solve Puzzle"
                            2 -> "Step 2 of 3 · Enter Password"
                            else -> "Step 3 of 3 · Final Confirmation"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { step / 3f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFFDC2626)
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (step) {
                        1 -> {
                            Text(
                                "To prevent accidental deletion, solve this quick challenge first:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isMultiply) "$a × $b = ?" else "$a + $b = ?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = {
                                    isMultiply = !isMultiply
                                    if (isMultiply) {
                                        a = Random.nextInt(3, 12)
                                        b = Random.nextInt(3, 9)
                                    } else {
                                        a = Random.nextInt(12, 39)
                                        b = Random.nextInt(6, 19)
                                    }
                                    puzzleInput = ""
                                }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "New puzzle")
                                }
                            }
                            OutlinedTextField(
                                value = puzzleInput,
                                onValueChange = { puzzleInput = it.filter { ch -> ch.isDigit() }.take(5) },
                                label = { Text("Your answer") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        2 -> {
                            Text(
                                "Enter your account password to confirm ownership.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; deleteErr = null },
                                label = { Text("Account password") },
                                singleLine = true,
                                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPass = !showPass }) {
                                        Icon(
                                            if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password"
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            Text(
                                "This action is permanent and cannot be undone. All your data will be removed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (expectedUsername.isNotBlank()) {
                                OutlinedTextField(
                                    value = confirmHandle,
                                    onValueChange = { confirmHandle = it; deleteErr = null },
                                    label = { Text("Type @$expectedUsername to confirm") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (deleteErr != null) {
                                Text(deleteErr ?: "", color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                when (step) {
                    1 -> TextButton(
                        enabled = puzzleInput.toIntOrNull() == expectedAnswer,
                        onClick = { step = 2 }
                    ) { Text("Next") }
                    2 -> TextButton(
                        enabled = password.length >= 4,
                        onClick = { step = 3 }
                    ) { Text("Next") }
                    else -> {
                        val handleOk = expectedUsername.isBlank() ||
                            confirmHandle.trim().removePrefix("@").equals(expectedUsername, ignoreCase = true)
                        Button(
                            enabled = !deleting && countdown == 0 && handleOk,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            onClick = {
                                deleting = true
                                deleteErr = null
                                ArticleApi.deleteMyAccount(
                                    context = context,
                                    password = password,
                                    onSuccess = {
                                        deleting = false
                                        showDeleteConfirm = false
                                        UserStore.signOut(context)
                                        onAccountDeleted()
                                    },
                                    onError = { err ->
                                        deleting = false
                                        deleteErr = err
                                    }
                                )
                            }
                        ) {
                            Text(
                                when {
                                    deleting -> "Deleting..."
                                    countdown > 0 -> "Wait ${countdown}s"
                                    else -> "Delete Permanently"
                                }
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        if (step > 1) step-- else showDeleteConfirm = false
                    }
                ) { Text(if (step > 1) "Back" else "Cancel") }
            }
        )
    }
}
