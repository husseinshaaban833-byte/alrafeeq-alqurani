package com.example.radio.livetracking

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight, independent audio chunk capturer for live HTTP/HTTPS Quran radio streams.
 *
 * Opens a short-lived read connection alongside ExoPlayer (never interrupting playback),
 * suppresses ICY metadata interleaving, handles redirects and HLS (.m3u8) live segments,
 * and returns strictly real audio bytes — never fabricated or silent placeholder data.
 */
class LiveStreamAudioCapturer {

    data class CapturedAudioChunk(
        val bytes: ByteArray,
        val mimeType: String,
        val sourceUrl: String,
        val captureStartedAtMs: Long,
        val captureDurationMs: Long
    )

    sealed interface CaptureResult {
        data class Success(val chunk: CapturedAudioChunk) : CaptureResult
        data class Unavailable(val reasonArabic: String) : CaptureResult
        data class Error(val reasonArabic: String) : CaptureResult
    }

    suspend fun captureChunk(
        streamUrl: String,
        targetDurationMs: Long = DEFAULT_CAPTURE_DURATION_MS,
        maxBytes: Int = MAX_CHUNK_BYTES
    ): CaptureResult = withContext(Dispatchers.IO) {
        val cleanedUrl = streamUrl.trim()
        if (!cleanedUrl.startsWith("http://", ignoreCase = true) &&
            !cleanedUrl.startsWith("https://", ignoreCase = true)
        ) {
            return@withContext CaptureResult.Unavailable("رابط البث غير مدعوم للتحليل الصوتي المباشر.")
        }

        val startedAt = System.currentTimeMillis()
        try {
            val resolvedUrl = resolvePlayableSegmentUrl(cleanedUrl)
                ?: return@withContext CaptureResult.Unavailable("تعذر قراءة قائمة البث المباشر (HLS) لهذه الإذاعة.")

            currentCoroutineContext().ensureActive()

            val conn = openFollowedConnection(resolvedUrl)
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@withContext if (code == 401 || code == 403) {
                        CaptureResult.Unavailable("هذا البث محمي ولا يسمح بالتقاط مقاطع للتحليل.")
                    } else {
                        CaptureResult.Error("تعذر الاتصال ببث الإذاعة (رمز الاستجابة: $code).")
                    }
                }

                val rawContentType = conn.contentType.orEmpty().lowercase()
                if ("text/html" in rawContentType) {
                    return@withContext CaptureResult.Unavailable("رابط الإذاعة لا يوفّر تدفقاً صوتياً مباشراً.")
                }

                // If the response unexpectedly turns out to be an m3u8 playlist, resolve once
                if ("mpegurl" in rawContentType || resolvedUrl.substringBefore('?').endsWith(".m3u8", ignoreCase = true)) {
                    val playlistText = conn.inputStream.bufferedReader().use { it.readText() }
                    val segmentUrl = extractLatestHlsSegmentUrl(resolvedUrl, playlistText)
                        ?: return@withContext CaptureResult.Unavailable("لا تتوفر مقاطع صوتية حالية في بث HLS.")
                    return@withContext captureDirectStream(segmentUrl, startedAt, targetDurationMs, maxBytes)
                }

                val mimeType = resolveSupportedMimeType(rawContentType, resolvedUrl)
                    ?: return@withContext CaptureResult.Unavailable("صيغة البث الصوتي غير مدعومة حالياً للتحليل التلقائي.")

                val icyMetaInt = conn.getHeaderField("icy-metaint")?.trim()?.toIntOrNull() ?: 0
                val bytes = readBoundedAudio(
                    input = conn.inputStream,
                    targetDurationMs = targetDurationMs,
                    maxBytes = maxBytes,
                    icyMetaInt = icyMetaInt
                )

                val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
                if (bytes.size < MIN_VALID_AUDIO_BYTES) {
                    return@withContext CaptureResult.Error("لم يصل حجم كافٍ من الصوت من البث المباشر.")
                }

                CaptureResult.Success(
                    CapturedAudioChunk(
                        bytes = bytes,
                        mimeType = mimeType,
                        sourceUrl = resolvedUrl,
                        captureStartedAtMs = startedAt,
                        captureDurationMs = elapsed
                    )
                )
            } finally {
                conn.disconnect()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            CaptureResult.Error("تعذر التقاط مقطع صوتي من البث حالياً.")
        }
    }

    private suspend fun captureDirectStream(
        segmentUrl: String,
        startedAt: Long,
        targetDurationMs: Long,
        maxBytes: Int
    ): CaptureResult {
        val conn = openFollowedConnection(segmentUrl)
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                return CaptureResult.Error("تعذر تحميل مقطع البث المباشر (رمز $code).")
            }
            val mimeType = resolveSupportedMimeType(conn.contentType.orEmpty().lowercase(), segmentUrl)
                ?: "audio/aac"
            val bytes = readBoundedAudio(
                input = conn.inputStream,
                targetDurationMs = targetDurationMs,
                maxBytes = maxBytes,
                icyMetaInt = 0
            )
            if (bytes.size < MIN_VALID_AUDIO_BYTES) {
                return CaptureResult.Error("مقطع البث قصير جداً للتحليل.")
            }
            CaptureResult.Success(
                CapturedAudioChunk(
                    bytes = bytes,
                    mimeType = mimeType,
                    sourceUrl = segmentUrl,
                    captureStartedAtMs = startedAt,
                    captureDurationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
                )
            )
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun resolvePlayableSegmentUrl(url: String, depth: Int = 0): String? {
        if (depth > 3) return null
        val pathNoQuery = url.substringBefore('?').substringBefore('#').lowercase()
        if (!pathNoQuery.endsWith(".m3u8")) return url

        val conn = openFollowedConnection(url)
        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val next = extractLatestHlsSegmentUrl(url, body) ?: return null
            if (next.substringBefore('?').endsWith(".m3u8", ignoreCase = true)) {
                resolvePlayableSegmentUrl(next, depth + 1)
            } else {
                next
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun extractLatestHlsSegmentUrl(baseUrl: String, playlist: String): String? {
        val entries = playlist.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toList()
        if (entries.isEmpty()) return null
        // Pick the latest complete segment for minimal live delay (or first variant playlist)
        val chosen = if (entries.any { it.substringBefore('?').endsWith(".m3u8", ignoreCase = true) }) {
            entries.first()
        } else {
            entries.last()
        }
        return runCatching { URL(URL(baseUrl), chosen).toString() }.getOrNull()
    }

    private suspend fun readBoundedAudio(
        input: InputStream,
        targetDurationMs: Long,
        maxBytes: Int,
        icyMetaInt: Int
    ): ByteArray {
        val out = ByteArrayOutputStream(minOf(maxBytes, 192 * 1024))
        val buffer = ByteArray(8192)
        val deadline = System.currentTimeMillis() + targetDurationMs
        var bytesUntilMeta = icyMetaInt

        input.use { stream ->
            while (out.size() < maxBytes && System.currentTimeMillis() < deadline) {
                currentCoroutineContext().ensureActive()
                val remainingCap = maxBytes - out.size()
                val readLen = if (icyMetaInt > 0) {
                    minOf(buffer.size, remainingCap, bytesUntilMeta.coerceAtLeast(1))
                } else {
                    minOf(buffer.size, remainingCap)
                }
                val read = stream.read(buffer, 0, readLen)
                if (read <= 0) break

                out.write(buffer, 0, read)
                if (icyMetaInt > 0) {
                    bytesUntilMeta -= read
                    if (bytesUntilMeta <= 0) {
                        val metaLenByte = stream.read()
                        if (metaLenByte < 0) break
                        var skipRemaining = metaLenByte * 16
                        while (skipRemaining > 0) {
                            val skipped = stream.skip(skipRemaining.toLong())
                            if (skipped <= 0L) {
                                if (stream.read() < 0) return out.toByteArray()
                                skipRemaining--
                            } else {
                                skipRemaining -= skipped.toInt()
                            }
                        }
                        bytesUntilMeta = icyMetaInt
                    }
                }
            }
        }
        return out.toByteArray()
    }

    private fun openFollowedConnection(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("User-Agent", "QuranCompanionRadio/1.0 (Android)")
                setRequestProperty("Icy-MetaData", "0")
                setRequestProperty("Accept", "audio/*,*/*;q=0.8")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) return conn
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                return conn
            }
        }
        return (URL(currentUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Icy-MetaData", "0")
        }
    }

    private fun resolveSupportedMimeType(contentType: String, url: String): String? {
        val cleanUrl = url.substringBefore('?').substringBefore('#').lowercase()
        return when {
            "audio/mpeg" in contentType || "audio/mp3" in contentType || cleanUrl.endsWith(".mp3") -> "audio/mpeg"
            "audio/aac" in contentType || "audio/aacp" in contentType || "audio/x-aac" in contentType ||
                cleanUrl.endsWith(".aac") -> "audio/aac"
            "audio/mp4" in contentType || "audio/m4a" in contentType || cleanUrl.endsWith(".m4a") -> "audio/mp4"
            "audio/ogg" in contentType || cleanUrl.endsWith(".ogg") || cleanUrl.endsWith(".opus") -> "audio/ogg"
            "audio/wav" in contentType || "audio/x-wav" in contentType || cleanUrl.endsWith(".wav") -> "audio/wav"
            "video/mp2t" in contentType || cleanUrl.endsWith(".ts") -> "audio/aac"
            "octet-stream" in contentType -> "audio/mpeg"
            contentType.isBlank() -> "audio/mpeg"
            else -> null
        }
    }

    companion object {
        const val DEFAULT_CAPTURE_DURATION_MS = 7_500L
        const val MAX_CHUNK_BYTES = 1_200_000 // ~1.2 MB max, well below Gemini inline limits
        private const val MIN_VALID_AUDIO_BYTES = 8 * 1024
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val READ_TIMEOUT_MS = 10_000
    }
}
