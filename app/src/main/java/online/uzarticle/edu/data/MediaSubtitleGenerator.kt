package online.uzarticle.edu.data

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.ByteOrder

data class SubtitleLine(
    val text: String,
    val startSec: Float,
    val endSec: Float
)

/**
 * Offline media-to-subtitle generator using Android MediaExtractor/MediaCodec + TinyASR file API.
 * Decodes audio track to 16 kHz mono float PCM and caches timestamped lines locally.
 */
object MediaSubtitleGenerator {
    private fun cacheFile(context: Context, mediaId: String, lang: String): File {
        val dir = File(context.applicationContext.filesDir, "tinyasr_subs").apply { mkdirs() }
        val safeId = mediaId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(dir, "sub_${safeId}_$lang.json")
    }

    fun loadCached(context: Context, mediaId: String, lang: String): List<SubtitleLine> {
        val f = cacheFile(context, mediaId, lang)
        if (!f.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(f.readText())
            val out = ArrayList<SubtitleLine>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val txt = o.optString("text").trim()
                if (txt.isNotEmpty()) {
                    out.add(
                        SubtitleLine(
                            text = txt,
                            startSec = o.optDouble("start", 0.0).toFloat(),
                            endSec = o.optDouble("end", 0.0).toFloat()
                        )
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun saveCached(context: Context, mediaId: String, lang: String, lines: List<SubtitleLine>) {
        runCatching {
            val arr = JSONArray()
            lines.forEach {
                arr.put(
                    JSONObject()
                        .put("text", it.text)
                        .put("start", it.startSec.toDouble())
                        .put("end", it.endSec.toDouble())
                )
            }
            cacheFile(context, mediaId, lang).writeText(arr.toString())
        }
    }

    fun formatTimestamp(sec: Float): String {
        val total = sec.toInt().coerceAtLeast(0)
        return "%d:%02d".format(total / 60, total % 60)
    }

    fun generate(
        context: Context,
        mediaId: String,
        mediaFile: File,
        lang: String,
        onProgress: (Int) -> Unit,
        onLinesUpdated: (List<SubtitleLine>) -> Unit,
        shouldStop: (() -> Boolean)? = null
    ): Result<List<SubtitleLine>> {
        val loadRes = TinyAsrEngine.ensureLoaded(context)
        if (loadRes.isFailure) return Result.failure(loadRes.exceptionOrNull() ?: IllegalStateException("Subtitles are unavailable on this device."))

        val fileHandle = TinyAsrEngine.fileNew(lang)
        if (fileHandle == 0L) {
            return Result.failure(IllegalStateException(TinyAsrEngine.lastError().ifBlank { "Could not start subtitle generation." }))
        }

        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        val collected = mutableListOf<SubtitleLine>()

        return runCatching {
            extractor.setDataSource(mediaFile.absolutePath)
            var audioTrack = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    format = f
                    break
                }
            }
            if (audioTrack < 0 || format == null) {
                throw IllegalStateException("No audio track found in this media file.")
            }

            extractor.selectTrack(audioTrack)
            val mime = format.getString(MediaFormat.KEY_MIME)!!
            val srcRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) format.getInteger(MediaFormat.KEY_SAMPLE_RATE) else 16_000
            val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 1
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) format.getLong(MediaFormat.KEY_DURATION) else 0L

            val decoder = MediaCodec.createDecoderByType(mime).apply {
                configure(format, null, null, 0)
                start()
            }
            codec = decoder

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val targetRate = TinyAsrEngine.SAMPLE_RATE.toDouble()
            val ratio = srcRate.toDouble() / targetRate
            var resamplePos = 0.0
            val chunkBuf = ArrayList<Float>(16_000)

            fun drainTinyAsr() {
                while (true) {
                    val json = TinyAsrEngine.fileNext(fileHandle) ?: break
                    val parsed = parseWordArray(json)
                    if (parsed.isNotEmpty()) {
                        collected.addAll(parsed)
                        onLinesUpdated(groupIntoLines(collected))
                    }
                }
            }

            var lastPct = -1
            while (!outputDone) {
                if (shouldStop?.invoke() == true) {
                    break
                }
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val pts = extractor.sampleTime
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                            extractor.advance()
                            if (durationUs > 0L && pts > 0L) {
                                val pct = ((pts * 95L) / durationUs).toInt().coerceIn(0, 95)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(info, 10_000)
                if (outIdx >= 0) {
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        outputDone = true
                    }
                    if (info.size > 0) {
                        val outBuf = decoder.getOutputBuffer(outIdx)!!
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val totalShorts = shortBuf.remaining()
                        val frames = totalShorts / channels.coerceAtLeast(1)
                        val mono = FloatArray(frames)
                        for (fIdx in 0 until frames) {
                            var sum = 0f
                            for (ch in 0 until channels.coerceAtLeast(1)) {
                                sum += shortBuf.get(fIdx * channels + ch) / 32768f
                            }
                            mono[fIdx] = sum / channels.coerceAtLeast(1)
                        }
                        if (srcRate == TinyAsrEngine.SAMPLE_RATE) {
                            for (v in mono) chunkBuf.add(v)
                        } else {
                            while (resamplePos < mono.size) {
                                val idx = resamplePos.toInt()
                                chunkBuf.add(mono[idx])
                                resamplePos += ratio
                            }
                            resamplePos -= mono.size
                        }
                        if (chunkBuf.size >= 8_000) {
                            val pcm = FloatArray(chunkBuf.size) { chunkBuf[it] }
                            chunkBuf.clear()
                            TinyAsrEngine.filePush(fileHandle, pcm)
                            drainTinyAsr()
                        }
                    }
                    decoder.releaseOutputBuffer(outIdx, false)
                }
            }

            if (chunkBuf.isNotEmpty()) {
                TinyAsrEngine.filePush(fileHandle, FloatArray(chunkBuf.size) { chunkBuf[it] })
                chunkBuf.clear()
            }
            TinyAsrEngine.fileFinish(fileHandle)
            drainTinyAsr()
            val finalLines = groupIntoLines(collected)
            saveCached(context, mediaId, lang, finalLines)
            onProgress(100)
            finalLines
        }.also {
            runCatching { codec?.stop(); codec?.release() }
            runCatching { extractor.release() }
            TinyAsrEngine.fileFree(fileHandle)
        }
    }

    private fun parseWordArray(json: String): List<SubtitleLine> {
        return runCatching {
            val arr = JSONArray(json)
            val out = ArrayList<SubtitleLine>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val txt = o.optString("text").trim()
                if (txt.isNotEmpty()) {
                    out.add(
                        SubtitleLine(
                            text = txt,
                            startSec = o.optDouble("start", 0.0).toFloat(),
                            endSec = o.optDouble("end", 0.0).toFloat()
                        )
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun groupIntoLines(words: List<SubtitleLine>): List<SubtitleLine> {
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<SubtitleLine>()
        val buf = StringBuilder()
        var start = words.first().startSec
        var end = words.first().endSec
        var count = 0
        for (w in words) {
            if (buf.isEmpty()) start = w.startSec
            if (buf.isNotEmpty() && !w.text.startsWith("\n")) buf.append(' ')
            buf.append(w.text.replace("\n", " "))
            end = w.endSec
            count += 1
            val endsSentence = w.text.endsWith(".") || w.text.endsWith("?") || w.text.endsWith("!")
            if (count >= 12 || (endsSentence && count >= 5)) {
                lines.add(SubtitleLine(buf.toString().trim(), start, end))
                buf.setLength(0)
                count = 0
            }
        }
        if (buf.isNotEmpty()) {
            lines.add(SubtitleLine(buf.toString().trim(), start, end))
        }
        return lines
    }
}
