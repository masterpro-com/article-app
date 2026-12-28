package online.uzarticle.edu.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Native in-app PDF reader powered by Android's built-in PdfRenderer (zero external browser bounce).
 */
@Composable
fun PdfViewerScreen(
    title: String,
    pdfUrl: String,
    localFile: File? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var loading by remember(pdfUrl, localFile) { mutableStateOf(true) }
    var errorMsg by remember(pdfUrl, localFile) { mutableStateOf<String?>(null) }
    var fileToRender by remember(pdfUrl, localFile) { mutableStateOf<File?>(localFile) }
    var pageIndex by remember(pdfUrl, localFile) { mutableIntStateOf(0) }
    var pageCount by remember(pdfUrl, localFile) { mutableIntStateOf(0) }
    var pageBitmap by remember(pdfUrl, localFile) { mutableStateOf<Bitmap?>(null) }
    var renderer by remember(pdfUrl, localFile) { mutableStateOf<PdfRenderer?>(null) }
    var pfd by remember(pdfUrl, localFile) { mutableStateOf<ParcelFileDescriptor?>(null) }

    LaunchedEffect(pdfUrl, localFile) {
        if (localFile != null && localFile.exists()) {
            fileToRender = localFile
            loading = false
            return@LaunchedEffect
        }
        loading = true
        errorMsg = null
        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
                val safeName = pdfUrl.hashCode().toUInt().toString() + ".pdf"
                val dst = File(dir, safeName)
                if (!dst.exists() || dst.length() == 0L) {
                    val conn = (URL(pdfUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 25_000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode !in 200..299) throw RuntimeException("HTTP ${conn.responseCode}")
                        conn.inputStream.use { inp -> dst.outputStream().use { out -> inp.copyTo(out) } }
                    } finally {
                        conn.disconnect()
                    }
                }
                dst
            }
        }
        fetched.onSuccess {
            fileToRender = it
            loading = false
        }.onFailure {
            errorMsg = it.message ?: "Could not open PDF"
            loading = false
        }
    }

    LaunchedEffect(fileToRender) {
        val f = fileToRender ?: return@LaunchedEffect
        runCatching {
            val descriptor = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(descriptor)
            pfd = descriptor
            renderer = r
            pageCount = r.pageCount
            pageIndex = 0
        }.onFailure {
            errorMsg = "Invalid or unreadable PDF file"
        }
    }

    LaunchedEffect(renderer, pageIndex) {
        val r = renderer ?: return@LaunchedEffect
        if (pageIndex < 0 || pageIndex >= r.pageCount) return@LaunchedEffect
        val bmp = withContext(Dispatchers.Default) {
            r.openPage(pageIndex).use { page ->
                val width = (page.width * 2).coerceIn(720, 1600)
                val height = (page.height * (width.toFloat() / page.width.toFloat())).toInt().coerceAtLeast(1)
                val b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                b.eraseColor(android.graphics.Color.WHITE)
                page.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                b
            }
        }
        pageBitmap = bmp
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (pageCount > 0) {
                Text(
                    text = "${pageIndex + 1} / $pageCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when {
                loading -> CircularProgressIndicator()
                errorMsg != null -> Text(errorMsg ?: "Error", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(20.dp))
                pageBitmap != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = pageBitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${pageIndex + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth().background(Color.White)
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }

        if (pageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(enabled = pageIndex > 0, onClick = { pageIndex-- }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous page", modifier = Modifier.size(28.dp))
                }
                Text("Page ${pageIndex + 1} of $pageCount", style = MaterialTheme.typography.labelMedium)
                IconButton(enabled = pageIndex < pageCount - 1, onClick = { pageIndex++ }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next page", modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}
