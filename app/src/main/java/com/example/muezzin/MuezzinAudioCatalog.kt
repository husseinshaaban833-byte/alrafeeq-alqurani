package com.example.muezzin

import android.content.Context
import com.example.data.model.MuezzinChoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object MuezzinAudioCatalog {

    const val DEFAULT_BUILT_IN_ID = "builtin_islamic_chime"
    const val BUILT_IN_FAJR_ID = "builtin_fajr_soft"
    const val BUILT_IN_IQAMAH_ID = "builtin_iqamah_tone"
    const val BUILT_IN_SILENT_ID = "builtin_system_silent"

    private const val AUDIO_DIR_NAME = "muezzin_audio"

    /**
     * Licensing transparency:
     * - No unlicensed/copyrighted commercial recordings are bundled in the APK.
     * - Built-in tones are original synthesized harmonic alerts generated locally inside the app.
     * - Optional external streams are only downloaded on explicit user action into app-private storage,
     *   with clear source attribution and safe offline fallback.
     */
    val items: List<MuezzinCatalogItem> = listOf(
        // Built-in original synthesized tones (always available offline, 100% copyright-clean)
        MuezzinCatalogItem(
            id = DEFAULT_BUILT_IN_ID,
            nameArabic = "نغمة التنبيه الإيماني (مدمجة)",
            subtitleArabic = "نغمة أصلية هادئة ومُركّبة داخل التطبيق — تعمل بدون إنترنت دائمًا",
            category = MuezzinCategory.SYSTEM,
            remoteUrl = null,
            sourceNote = "مُنتجة برمجيًا داخل التطبيق (مرخّصة للاستخدام المحلي الكامل)",
            estimatedSizeLabel = "مدمجة • أوفلاين",
            isBuiltInTone = true
        ),
        MuezzinCatalogItem(
            id = BUILT_IN_FAJR_ID,
            nameArabic = "نغمة الفجر الهادئة (مدمجة)",
            subtitleArabic = "تدرّج صوتي لطيف ومناسب لوقت الفجر والسحر — تعمل بدون إنترنت",
            category = MuezzinCategory.SYSTEM,
            remoteUrl = null,
            sourceNote = "مُنتجة برمجيًا داخل التطبيق (مرخّصة للاستخدام المحلي الكامل)",
            estimatedSizeLabel = "مدمجة • أوفلاين",
            isBuiltInTone = true
        ),
        MuezzinCatalogItem(
            id = BUILT_IN_IQAMAH_ID,
            nameArabic = "نغمة الإقامة القصيرة (مدمجة)",
            subtitleArabic = "تنبيه نغمي مقتضب للإقامة وما قبل الصلاة — بدون إنترنت",
            category = MuezzinCategory.SYSTEM,
            remoteUrl = null,
            sourceNote = "مُنتجة برمجيًا داخل التطبيق (مرخّصة للاستخدام المحلي الكامل)",
            estimatedSizeLabel = "مدمجة • أوفلاين",
            isBuiltInTone = true
        ),
        MuezzinCatalogItem(
            id = BUILT_IN_SILENT_ID,
            nameArabic = "إشعار النظام الصامت / الافتراضي",
            subtitleArabic = "الاعتماد على نغمة إشعارات النظام أو الصمت حسب إعداد الهاتف",
            category = MuezzinCategory.SYSTEM,
            remoteUrl = null,
            sourceNote = "نظام Android الافتراضي",
            estimatedSizeLabel = "مدمجة • أوفلاين",
            isBuiltInTone = true
        ),
        // Optional downloadable audio streams (explicitly labeled as external sources; not bundled in APK)
        MuezzinCatalogItem(
            id = "haram_makki",
            nameArabic = "أذان الحرم المكي (اختياري خارجي)",
            subtitleArabic = "بث/تحميل اختياري من مصدر خارجي عام — غير مُضمّن داخل APK",
            category = MuezzinCategory.HARAMAIN,
            remoteUrl = MuezzinChoice.HARAM_MAKKI.streamUrl,
            sourceNote = "مصدر خارجي اختياري (islamcan.com) • يرجى التحقق من حقوق الاستخدام في منطقتك",
            estimatedSizeLabel = "~١.٢ ميجابايت",
            legacyChoice = MuezzinChoice.HARAM_MAKKI
        ),
        MuezzinCatalogItem(
            id = "masjid_nabawi",
            nameArabic = "أذان المسجد النبوي (اختياري خارجي)",
            subtitleArabic = "بث/تحميل اختياري من مصدر خارجي عام — غير مُضمّن داخل APK",
            category = MuezzinCategory.HARAMAIN,
            remoteUrl = MuezzinChoice.MASJID_NABAWI.streamUrl,
            sourceNote = "مصدر خارجي اختياري (islamcan.com) • يعمل كبديل فوري بالنغمة المدمجة عند التعذر",
            estimatedSizeLabel = "~١.٤ ميجابايت",
            legacyChoice = MuezzinChoice.MASJID_NABAWI
        ),
        MuezzinCatalogItem(
            id = "alafasy",
            nameArabic = "أذان بأسلوب خليجي ١ (اختياري خارجي)",
            subtitleArabic = "تسجيل خارجي اختياري مرتبط بخيار الإعدادات السابق",
            category = MuezzinCategory.GULF,
            remoteUrl = MuezzinChoice.ALAFASY.streamUrl,
            sourceNote = "مصدر خارجي اختياري (islamcan.com) • لا يتم نسب الصوت دون ترخيص موثّق",
            estimatedSizeLabel = "~١.٣ ميجابايت",
            legacyChoice = MuezzinChoice.ALAFASY
        ),
        MuezzinCatalogItem(
            id = "abdulbasit",
            nameArabic = "أذان بالمدرسة المصرية (اختياري خارجي)",
            subtitleArabic = "تسجيل خارجي اختياري مرتبط بخيار الإعدادات السابق",
            category = MuezzinCategory.EGYPTIAN,
            remoteUrl = MuezzinChoice.ABDULBASIT.streamUrl,
            sourceNote = "مصدر خارجي اختياري (islamcan.com) • لا يتم تضمين ملف غير مرخّص داخل التطبيق",
            estimatedSizeLabel = "~١.٥ ميجابايت",
            legacyChoice = MuezzinChoice.ABDULBASIT
        ),
        MuezzinCatalogItem(
            id = "al_qatami",
            nameArabic = "أذان بأسلوب خليجي ٢ (اختياري خارجي)",
            subtitleArabic = "تسجيل خارجي اختياري مرتبط بخيار الإعدادات السابق",
            category = MuezzinCategory.GULF,
            remoteUrl = MuezzinChoice.AL_QATAMI.streamUrl,
            sourceNote = "مصدر خارجي اختياري (islamcan.com) • بديل فوري بالنغمة المدمجة عند انقطاع الشبكة",
            estimatedSizeLabel = "~١.٢ ميجابايت",
            legacyChoice = MuezzinChoice.AL_QATAMI
        )
    )

    fun findById(id: String?): MuezzinCatalogItem =
        items.firstOrNull { it.id == id } ?: items.first()

    fun idForLegacyChoice(choice: MuezzinChoice): String =
        items.firstOrNull { it.legacyChoice == choice }?.id ?: DEFAULT_BUILT_IN_ID

    fun audioDirectory(context: Context): File {
        val dir = File(context.filesDir, AUDIO_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun localAudioFile(context: Context, muezzinId: String): File {
        val safeName = muezzinId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val item = findById(muezzinId)
        val ext = if (item.isBuiltInTone) "wav" else "mp3"
        return File(audioDirectory(context), "$safeName.$ext")
    }

    fun isDownloadedLocally(context: Context, muezzinId: String): Boolean {
        val item = findById(muezzinId)
        if (item.isBuiltInTone) return true
        val file = localAudioFile(context, muezzinId)
        return file.exists() && file.length() > 1024L
    }

    fun totalDownloadedBytes(context: Context): Long {
        val dir = audioDirectory(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.equals("mp3", ignoreCase = true) }
            ?.sumOf { it.length() } ?: 0L
    }

    fun formatBytesArabic(bytes: Long): String {
        if (bytes <= 0L) return "٠ بايت"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            String.format(java.util.Locale.US, "%.2f م.ب", mb)
        } else {
            String.format(java.util.Locale.US, "%.0f ك.ب", kb.coerceAtLeast(1.0))
        }
    }

    /** Generates a gentle original synthesized WAV tone in app-private storage for reliable offline playback. */
    fun ensureBuiltInToneFile(context: Context, toneId: String): File {
        val file = localAudioFile(context, toneId)
        if (file.exists() && file.length() > 44L) return file
        val notesHz = when (toneId) {
            BUILT_IN_FAJR_ID -> doubleArrayOf(293.66, 329.63, 392.00, 329.63, 293.66) // D4 - E4 - G4 - E4 - D4
            BUILT_IN_IQAMAH_ID -> doubleArrayOf(440.00, 523.25) // A4 - C5 short chime
            else -> doubleArrayOf(329.63, 392.00, 440.00, 392.00) // E4 - G4 - A4 - G4 calm Islamic-feel motif
        }
        val noteDurationSec = if (toneId == BUILT_IN_IQAMAH_ID) 0.45 else 0.72
        val wavBytes = synthesizeChimeWav(notesHz, noteDurationSec)
        runCatching {
            FileOutputStream(file).use { it.write(wavBytes) }
        }
        return file
    }

    private fun synthesizeChimeWav(notesHz: DoubleArray, noteDurationSec: Double): ByteArray {
        val sampleRate = 16000
        val samplesPerNote = (sampleRate * noteDurationSec).toInt()
        val totalSamples = samplesPerNote * notesHz.size
        val dataSize = totalSamples * 2
        val out = ByteArrayOutputStream(44 + dataSize)

        fun writeIntLE(v: Int) {
            out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(v).array())
        }
        fun writeShortLE(v: Short) {
            out.write(ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(v).array())
        }

        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeIntLE(36 + dataSize)
        out.write("WAVE".toByteArray(Charsets.US_ASCII))
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(sampleRate * 2)
        writeShortLE(2)
        writeShortLE(16)
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeIntLE(dataSize)

        for (freq in notesHz) {
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate.toDouble()
                val attack = (t / 0.035).coerceIn(0.0, 1.0)
                val decay = exp(-3.2 * t / noteDurationSec)
                val fundamental = sin(2.0 * PI * freq * t)
                val overtone = 0.25 * sin(2.0 * PI * freq * 2.0 * t)
                val sample = ((fundamental + overtone) * 0.42 * attack * decay).coerceIn(-0.98, 0.98)
                writeShortLE((sample * Short.MAX_VALUE).toInt().toShort())
            }
        }
        return out.toByteArray()
    }
}

class MuezzinDownloadManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val _downloads = MutableStateFlow(scanExistingState())
    val downloads: StateFlow<Map<String, MuezzinDownloadInfo>> = _downloads.asStateFlow()

    fun refresh() {
        _downloads.value = scanExistingState()
    }

    private fun scanExistingState(): Map<String, MuezzinDownloadInfo> =
        MuezzinAudioCatalog.items.associate { item ->
            if (item.isBuiltInTone) {
                item.id to MuezzinDownloadInfo(
                    muezzinId = item.id,
                    state = DownloadState.DOWNLOADED,
                    fileSizeBytes = 0L,
                    progressPercent = 100
                )
            } else {
                val f = MuezzinAudioCatalog.localAudioFile(context, item.id)
                if (f.exists() && f.length() > 1024L) {
                    item.id to MuezzinDownloadInfo(
                        muezzinId = item.id,
                        state = DownloadState.DOWNLOADED,
                        fileSizeBytes = f.length(),
                        progressPercent = 100
                    )
                } else {
                    item.id to MuezzinDownloadInfo(
                        muezzinId = item.id,
                        state = DownloadState.NOT_DOWNLOADED,
                        fileSizeBytes = 0L,
                        progressPercent = 0
                    )
                }
            }
        }

    suspend fun download(muezzinId: String): Result<File> = withContext(Dispatchers.IO) {
        val item = MuezzinAudioCatalog.findById(muezzinId)
        if (item.isBuiltInTone) {
            val file = MuezzinAudioCatalog.ensureBuiltInToneFile(context, item.id)
            return@withContext Result.success(file)
        }
        val url = item.remoteUrl
        if (url.isNullOrBlank()) {
            updateEntry(muezzinId, DownloadState.ERROR, 0L, 0, "لا يوجد رابط تحميل خارجي لهذا الصوت")
            return@withContext Result.failure(IllegalStateException("Missing remoteUrl"))
        }

        updateEntry(muezzinId, DownloadState.DOWNLOADING, 0L, 5, null)
        val target = MuezzinAudioCatalog.localAudioFile(context, muezzinId)
        val temp = File(target.parentFile, "${target.name}.tmp")

        return@withContext try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val msg = "تعذّر التحميل (HTTP ${response.code}). يمكنك استخدام النغمة المدمجة."
                    updateEntry(muezzinId, DownloadState.ERROR, 0L, 0, msg)
                    return@withContext Result.failure(IOException(msg))
                }
                val body = response.body ?: throw IOException("Empty response body")
                val totalLen = body.contentLength()
                var bytesReadTotal = 0L
                val buffer = ByteArray(8 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(temp).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            if (totalLen > 0L) {
                                val pct = ((bytesReadTotal * 100L) / totalLen).toInt().coerceIn(5, 99)
                                updateEntry(muezzinId, DownloadState.DOWNLOADING, bytesReadTotal, pct, null)
                            }
                        }
                        output.flush()
                    }
                }
                if (temp.length() < 1024L) {
                    temp.delete()
                    val msg = "الملف المحمّل غير مكتمل أو غير صالح."
                    updateEntry(muezzinId, DownloadState.ERROR, 0L, 0, msg)
                    return@withContext Result.failure(IOException(msg))
                }
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                    temp.delete()
                }
                updateEntry(muezzinId, DownloadState.DOWNLOADED, target.length(), 100, null)
                Result.success(target)
            }
        } catch (e: Exception) {
            temp.delete()
            val msg = "تعذّر الاتصال لتنزيل الصوت — تحقق من الإنترنت أو استخدم النغمة المدمجة"
            updateEntry(muezzinId, DownloadState.ERROR, 0L, 0, msg)
            Result.failure(e)
        }
    }

    fun deleteDownloaded(muezzinId: String): Boolean {
        val item = MuezzinAudioCatalog.findById(muezzinId)
        if (item.isBuiltInTone) return false
        val f = MuezzinAudioCatalog.localAudioFile(context, muezzinId)
        val deleted = if (f.exists()) f.delete() else false
        updateEntry(muezzinId, DownloadState.NOT_DOWNLOADED, 0L, 0, null)
        return deleted
    }

    fun deleteAllDownloaded(): Int {
        var count = 0
        MuezzinAudioCatalog.items.filter { !it.isBuiltInTone }.forEach { item ->
            val f = MuezzinAudioCatalog.localAudioFile(context, item.id)
            if (f.exists() && f.delete()) count++
        }
        refresh()
        return count
    }

    private fun updateEntry(
        id: String,
        state: DownloadState,
        size: Long,
        progress: Int,
        error: String?
    ) {
        _downloads.update { current ->
            current + (id to MuezzinDownloadInfo(id, state, size, progress, error))
        }
    }
}
