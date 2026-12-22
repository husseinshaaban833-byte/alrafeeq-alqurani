package com.example.data.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Environment
import com.example.data.local.QuranCatalog
import com.example.data.model.AudioStorageMode
import com.example.data.model.Reciter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class AudioDownloadUiState(
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String = ""
)

data class DownloadedReciterAudioSummary(
    val reciter: Reciter,
    val fileCount: Int,
    val totalBytes: Long,
    val folderPath: String
)

class AudioDownloadManager(private val context: Context) {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun getStorageDir(mode: AudioStorageMode): File {
        val base = when (mode) {
            AudioStorageMode.INTERNAL_APP -> context.filesDir
            AudioStorageMode.APP_EXTERNAL_MEDIA ->
                context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: context.filesDir
        }
        return File(base, "quran_audio").apply { mkdirs() }
    }

    fun getStorageDisplayPath(mode: AudioStorageMode): String =
        getStorageDir(mode).absolutePath

    fun resolveLocalAudioFile(
        reciterId: String,
        globalAyah: Int,
        preferredMode: AudioStorageMode
    ): File? {
        val primary = File(getStorageDir(preferredMode), "$reciterId/$globalAyah.mp3")
        if (primary.exists() && primary.length() > 128L) return primary

        val fallbackMode = if (preferredMode == AudioStorageMode.INTERNAL_APP) {
            AudioStorageMode.APP_EXTERNAL_MEDIA
        } else {
            AudioStorageMode.INTERNAL_APP
        }
        val secondary = File(getStorageDir(fallbackMode), "$reciterId/$globalAyah.mp3")
        return if (secondary.exists() && secondary.length() > 128L) secondary else null
    }

    fun isWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun downloadSurahAudio(
        reciter: Reciter,
        surahNumber: Int,
        storageMode: AudioStorageMode,
        onProgress: (completed: Int, total: Int, status: String) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val surah = QuranCatalog.getSurah(surahNumber.coerceIn(1, 114))
            val reciterDir = File(getStorageDir(storageMode), reciter.id).apply { mkdirs() }
            val total = surah.ayahCount
            var downloaded = 0
            for (ayah in 1..total) {
                val globalAyah = QuranCatalog.getGlobalAyahNumber(surah.number, ayah)
                val target = File(reciterDir, "$globalAyah.mp3")
                if (target.exists() && target.length() > 128L) {
                    downloaded++
                } else {
                    val candidateUrls = reciter.audioCandidateUrls(surah.number, ayah, globalAyah)
                    var lastError: Exception? = null
                    var saved = false
                    for (url in candidateUrls) {
                        try {
                            val req = Request.Builder().url(url).build()
                            client.newCall(req).execute().use { resp ->
                                if (!resp.isSuccessful) {
                                    throw IllegalStateException("HTTP ${resp.code} for $url")
                                }
                                val bytes = resp.body?.bytes() ?: throw IllegalStateException("Empty body")
                                if (bytes.size <= 128) throw IllegalStateException("Audio payload too small")
                                target.writeBytes(bytes)
                                downloaded++
                                saved = true
                            }
                            if (saved) break
                        } catch (e: Exception) {
                            lastError = e
                        }
                    }
                    if (!saved) {
                        throw (lastError ?: IllegalStateException("Unable to download ayah audio"))
                    }
                }
                onProgress(ayah, total, "جاري تحميل سورة ${surah.arabicName} (${reciter.arabicName}): $ayah / $total")
            }
            Result.success(downloaded)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun scanDownloadedAudio(): List<DownloadedReciterAudioSummary> = withContext(Dispatchers.IO) {
        val summaries = mutableListOf<DownloadedReciterAudioSummary>()
        val reciterDirs = AudioStorageMode.entries.flatMap { mode ->
            val root = getStorageDir(mode)
            QuranCatalog.reciters.mapNotNull { reciter ->
                val dir = File(root, reciter.id)
                if (dir.exists() && dir.isDirectory) {
                    val files = dir.listFiles { f -> f.isFile && f.extension == "mp3" } ?: emptyArray()
                    if (files.isNotEmpty()) {
                        reciter to files.toList()
                    } else null
                } else null
            }
        }
        reciterDirs.groupBy { it.first.id }.forEach { (_, entries) ->
            val reciter = entries.first().first
            val allFiles = entries.flatMap { it.second }
            summaries.add(
                DownloadedReciterAudioSummary(
                    reciter = reciter,
                    fileCount = allFiles.size,
                    totalBytes = allFiles.sumOf { it.length() },
                    folderPath = allFiles.firstOrNull()?.parent.orEmpty()
                )
            )
        }
        summaries
    }

    suspend fun deleteReciterDownloads(reciterId: String): Int = withContext(Dispatchers.IO) {
        var deletedCount = 0
        AudioStorageMode.entries.forEach { mode ->
            val dir = File(getStorageDir(mode), reciterId)
            if (dir.exists()) {
                dir.listFiles()?.forEach { file ->
                    if (file.delete()) deletedCount++
                }
                dir.delete()
            }
        }
        deletedCount
    }

    suspend fun deleteAllDownloads(): Int = withContext(Dispatchers.IO) {
        var deletedCount = 0
        AudioStorageMode.entries.forEach { mode ->
            val dir = getStorageDir(mode)
            dir.walkBottomUp().forEach { f ->
                if (f != dir && f.isFile && f.delete()) deletedCount++
                else if (f != dir && f.isDirectory) f.delete()
            }
        }
        deletedCount
    }
}
