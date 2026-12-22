package com.example.mushafs.madaniimages

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.BookmarkColorTag
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafPageSurahSegment
import com.example.mushafs.core.MushafReadingPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private val Context.madaniImagesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "madani_images_mushaf_prefs"
)

/**
 * File 2 of 4 — Isolated DataStore & Multi-Source Page Image Repository / Offline Cache.
 *
 * Load priority for every page (e.g. `page_440.png`):
 * 1. Bundled asset: `app/src/main/assets/mushafs/madani_pages/page_440.png` (instant, offline)
 * 2. Local disk cache: `context.filesDir/mushafs/madani_pages/page_440.png` (instant, offline)
 * 3. Remote HTTPS CDN mirrors (validated PNG magic bytes, saved atomically to cache)
 */
class MadaniImagesDataStore(private val context: Context) {

    private object Keys {
        val LAST_PAGE = intPreferencesKey("madani_img_last_page")
        val LAST_SURAH = intPreferencesKey("madani_img_last_surah")
        val LAST_SURAH_NAME = stringPreferencesKey("madani_img_last_surah_name")
        val LAST_AYAH = intPreferencesKey("madani_img_last_ayah")
        val LAST_JUZ = intPreferencesKey("madani_img_last_juz")
        val LAST_UPDATED_MS = longPreferencesKey("madani_img_last_updated_ms")
        val BOOKMARKS_JSON = stringPreferencesKey("madani_img_bookmarks_json")
        val FOLLOW_AUDIO = booleanPreferencesKey("madani_img_follow_audio")
        val WARM_PAPER_TINT = booleanPreferencesKey("madani_img_warm_paper_tint")
        val ORIENTATION_MODE = stringPreferencesKey("madani_img_orientation_mode")
        val LANDSCAPE_LAYOUT_MODE = stringPreferencesKey("madani_img_landscape_layout_mode")
        val FULL_SCREEN_PREF = booleanPreferencesKey("madani_img_full_screen_pref")
    }

    val lastPosition: Flow<MushafReadingPosition?> = context.madaniImagesDataStore.data.map { prefs ->
        val page = prefs[Keys.LAST_PAGE] ?: return@map null
        val updated = prefs[Keys.LAST_UPDATED_MS] ?: 0L
        val safePage = page.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
        val surah = (prefs[Keys.LAST_SURAH] ?: MadaniImagesPageMap.getPrimarySurahForPage(safePage)).coerceIn(1, 114)
        val surahName = prefs[Keys.LAST_SURAH_NAME]
            ?.takeIf { it.isNotBlank() }
            ?: MadaniImagesPageMap.getSurahInfo(surah).arabicName
        val ayah = (prefs[Keys.LAST_AYAH] ?: 1).coerceAtLeast(1)
        val juz = (prefs[Keys.LAST_JUZ] ?: MadaniImagesPageMap.getJuzForPage(safePage)).coerceIn(1, 30)
        MushafReadingPosition(
            mushafId = MadaniImagesMushafProfile.MUSHAF_ID,
            pageNumber = safePage,
            surahNumber = surah,
            surahName = surahName,
            ayahNumber = ayah,
            juzNumber = juz,
            updatedAtMillis = updated
        )
    }

    val bookmarks: Flow<List<MushafBookmarkEntry>> = context.madaniImagesDataStore.data.map { prefs ->
        parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
    }

    val followAudioRecitation: Flow<Boolean> = context.madaniImagesDataStore.data.map { prefs ->
        prefs[Keys.FOLLOW_AUDIO] ?: true
    }

    val warmPaperTint: Flow<Boolean> = context.madaniImagesDataStore.data.map { prefs ->
        prefs[Keys.WARM_PAPER_TINT] ?: true
    }

    val orientationMode: Flow<MushafOrientationMode> = context.madaniImagesDataStore.data.map { prefs ->
        MushafOrientationMode.fromRaw(prefs[Keys.ORIENTATION_MODE])
    }

    val landscapeLayoutMode: Flow<MushafPageLayoutMode> = context.madaniImagesDataStore.data.map { prefs ->
        MushafPageLayoutMode.fromRaw(prefs[Keys.LANDSCAPE_LAYOUT_MODE])
    }

    val fullScreenPreference: Flow<Boolean> = context.madaniImagesDataStore.data.map { prefs ->
        prefs[Keys.FULL_SCREEN_PREF] ?: false
    }

    suspend fun getLastPositionSnapshot(): MushafReadingPosition? = lastPosition.first()

    suspend fun saveLastPosition(
        pageNumber: Int,
        surahNumber: Int = MadaniImagesPageMap.getPrimarySurahForPage(pageNumber),
        ayahNumber: Int = MadaniImagesPageMap.getAyahRangeForPage(pageNumber).first.ayahNumber,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val safePage = pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahInfo = MadaniImagesPageMap.getSurahInfo(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahInfo.ayahCount)
        val juz = MadaniImagesPageMap.getJuzForPage(safePage)
        context.madaniImagesDataStore.edit { prefs ->
            prefs[Keys.LAST_PAGE] = safePage
            prefs[Keys.LAST_SURAH] = safeSurah
            prefs[Keys.LAST_SURAH_NAME] = surahInfo.arabicName
            prefs[Keys.LAST_AYAH] = safeAyah
            prefs[Keys.LAST_JUZ] = juz
            prefs[Keys.LAST_UPDATED_MS] = timestampMillis
        }
    }

    suspend fun saveOrUpdateBookmark(
        pageNumber: Int,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        colorTag: BookmarkColorTag,
        note: String,
        pageLevel: Boolean,
        existingId: String? = null
    ): Boolean {
        val safePage = pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahInfo = MadaniImagesPageMap.getSurahInfo(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahInfo.ayahCount)
        val cleanName = surahName.ifBlank { surahInfo.arabicName }.take(80)
        val cleanNote = note.trim().take(500)
        val now = System.currentTimeMillis()

        var saved = false
        context.madaniImagesDataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty()).toMutableList()
            if (!existingId.isNullOrBlank()) {
                val idx = current.indexOfFirst { it.id == existingId }
                if (idx >= 0) {
                    val prev = current[idx]
                    current[idx] = prev.copy(
                        pageNumber = safePage,
                        surahNumber = safeSurah,
                        surahName = cleanName,
                        ayahNumber = safeAyah,
                        note = cleanNote,
                        colorTag = colorTag,
                        pageLevel = pageLevel,
                        updatedAtMillis = now
                    )
                    saved = true
                }
            }
            if (!saved) {
                val duplicate = current.firstOrNull {
                    it.pageNumber == safePage &&
                        it.pageLevel == pageLevel &&
                        (pageLevel || (it.surahNumber == safeSurah && it.ayahNumber == safeAyah)) &&
                        it.note.trim() == cleanNote &&
                        it.colorTag == colorTag
                }
                if (duplicate != null) {
                    saved = false
                } else {
                    val id = existingId?.takeIf { it.isNotBlank() }
                        ?: if (pageLevel) {
                            "madani_img_page_${safePage}_${now}"
                        } else {
                            "madani_img_ayah_${safePage}_${safeSurah}_${safeAyah}_${now}"
                        }
                    current.add(
                        0,
                        MushafBookmarkEntry(
                            id = id,
                            mushafId = MadaniImagesMushafProfile.MUSHAF_ID,
                            pageNumber = safePage,
                            surahNumber = safeSurah,
                            surahName = cleanName,
                            ayahNumber = safeAyah,
                            note = cleanNote,
                            colorTag = colorTag,
                            pageLevel = pageLevel,
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    )
                    saved = true
                }
            }
            if (saved) {
                prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current)
            }
        }
        return saved
    }

    suspend fun deleteBookmark(bookmarkId: String) {
        context.madaniImagesDataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
            val updated = current.filterNot { it.id == bookmarkId }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(updated)
        }
    }

    suspend fun setFollowAudioRecitation(follow: Boolean) {
        context.madaniImagesDataStore.edit { it[Keys.FOLLOW_AUDIO] = follow }
    }

    suspend fun setWarmPaperTint(enabled: Boolean) {
        context.madaniImagesDataStore.edit { it[Keys.WARM_PAPER_TINT] = enabled }
    }

    suspend fun setOrientationMode(mode: MushafOrientationMode) {
        context.madaniImagesDataStore.edit { it[Keys.ORIENTATION_MODE] = mode.raw }
    }

    suspend fun setLandscapeLayoutMode(mode: MushafPageLayoutMode) {
        context.madaniImagesDataStore.edit { it[Keys.LANDSCAPE_LAYOUT_MODE] = mode.raw }
    }

    suspend fun setFullScreenPreference(enabled: Boolean) {
        context.madaniImagesDataStore.edit { it[Keys.FULL_SCREEN_PREF] = enabled }
    }

    private fun encodeBookmarks(list: List<MushafBookmarkEntry>): String {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("mushafId", b.mushafId)
                    put("pageNumber", b.pageNumber)
                    put("surahNumber", b.surahNumber)
                    put("surahName", b.surahName)
                    put("ayahNumber", b.ayahNumber)
                    put("note", b.note)
                    put("colorTag", b.colorTag.name)
                    put("pageLevel", b.pageLevel)
                    put("createdAtMillis", b.createdAtMillis)
                    put("updatedAtMillis", b.updatedAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun parseBookmarks(raw: String): List<MushafBookmarkEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val page = obj.optInt("pageNumber", 1).coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
                val surah = obj.optInt("surahNumber", 1).coerceIn(1, 114)
                val surahName = obj.optString("surahName")
                    .ifBlank { MadaniImagesPageMap.getSurahInfo(surah).arabicName }
                val ayah = obj.optInt("ayahNumber", 1).coerceAtLeast(1)
                val colorTag = BookmarkColorTag.fromRaw(obj.optString("colorTag"))
                val created = obj.optLong("createdAtMillis", 0L)
                MushafBookmarkEntry(
                    id = id,
                    mushafId = obj.optString("mushafId", MadaniImagesMushafProfile.MUSHAF_ID),
                    pageNumber = page,
                    surahNumber = surah,
                    surahName = surahName,
                    ayahNumber = ayah,
                    note = obj.optString("note", ""),
                    colorTag = colorTag,
                    pageLevel = obj.optBoolean("pageLevel", true),
                    createdAtMillis = created,
                    updatedAtMillis = obj.optLong("updatedAtMillis", created)
                )
            }.sortedByDescending { it.updatedAtMillis }
        }.getOrDefault(emptyList())
    }
}

sealed interface PageImageSource {
    data object BundledAsset : PageImageSource
    data object OfflineCache : PageImageSource
    data object DownloadedNow : PageImageSource
}

sealed interface MadaniPageLoadState {
    data object Loading : MadaniPageLoadState
    data class Ready(
        val bitmap: Bitmap,
        val source: PageImageSource,
        val aspectRatio: Float
    ) : MadaniPageLoadState
    data class Error(val message: String) : MadaniPageLoadState
}

@Immutable
data class CacheSummary(
    val cachedCount: Int,
    val totalSizeMb: Float
)

/**
 * Resolves, decodes, caches in memory (LRU) + disk, and optionally prefetches
 * authentic 604-page Madani Mushaf PNG images (`page_001.png` ... `page_604.png`).
 */
class MadaniPageImageRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val cacheDir: File by lazy {
        File(appContext.filesDir, MadaniImagesMushafProfile.CACHE_DIR).apply { mkdirs() }
    }

    private val memoryCache: LruCache<Int, Bitmap> by lazy {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheKb = (maxKb / 8).coerceIn(12 * 1024, 48 * 1024)
        object : LruCache<Int, Bitmap>(cacheKb) {
            override fun sizeOf(key: Int, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    private val pageLocks = ConcurrentHashMap<Int, Mutex>()
    private val bundledAssetsCache: Set<String> by lazy {
        runCatching {
            appContext.assets.list(MadaniImagesMushafProfile.ASSET_DIR)?.toSet().orEmpty()
        }.getOrDefault(emptySet())
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun cacheFileForPage(pageNumber: Int): File =
        File(cacheDir, MadaniImagesMushafProfile.pageFileName(pageNumber))

    fun isPageAvailableOffline(pageNumber: Int): Boolean {
        val fileName = MadaniImagesMushafProfile.pageFileName(pageNumber)
        if (bundledAssetsCache.contains(fileName)) return true
        val file = cacheFileForPage(pageNumber)
        return file.exists() && file.length() > MIN_VALID_IMAGE_BYTES
    }

    suspend fun loadPage(pageNumber: Int, forceRetry: Boolean = false): MadaniPageLoadState =
        withContext(Dispatchers.IO) {
            val safePage = pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)

            if (!forceRetry) {
                memoryCache.get(safePage)?.takeIf { !it.isRecycled }?.let { cached ->
                    val source = if (bundledAssetsCache.contains(MadaniImagesMushafProfile.pageFileName(safePage))) {
                        PageImageSource.BundledAsset
                    } else {
                        PageImageSource.OfflineCache
                    }
                    return@withContext MadaniPageLoadState.Ready(
                        bitmap = cached,
                        source = source,
                        aspectRatio = safeAspectRatio(cached)
                    )
                }
            }

            val mutex = pageLocks.getOrPut(safePage) { Mutex() }
            mutex.withLock {
                if (!forceRetry) {
                    memoryCache.get(safePage)?.takeIf { !it.isRecycled }?.let { cached ->
                        return@withContext MadaniPageLoadState.Ready(
                            bitmap = cached,
                            source = PageImageSource.OfflineCache,
                            aspectRatio = safeAspectRatio(cached)
                        )
                    }
                }

                // 1. Check bundled local asset (e.g. assets/mushafs/madani_pages/page_440.png)
                val fileName = MadaniImagesMushafProfile.pageFileName(safePage)
                if (bundledAssetsCache.contains(fileName)) {
                    decodeFromAssets(MadaniImagesMushafProfile.assetPathForPage(safePage))?.let { bmp ->
                        memoryCache.put(safePage, bmp)
                        return@withContext MadaniPageLoadState.Ready(
                            bitmap = bmp,
                            source = PageImageSource.BundledAsset,
                            aspectRatio = safeAspectRatio(bmp)
                        )
                    }
                }

                // 2. Check local disk cache
                val cachedFile = cacheFileForPage(safePage)
                if (!forceRetry && cachedFile.exists() && cachedFile.length() > MIN_VALID_IMAGE_BYTES) {
                    decodeFromFile(cachedFile)?.let { bmp ->
                        memoryCache.put(safePage, bmp)
                        return@withContext MadaniPageLoadState.Ready(
                            bitmap = bmp,
                            source = PageImageSource.OfflineCache,
                            aspectRatio = safeAspectRatio(bmp)
                        )
                    } ?: run {
                        cachedFile.delete()
                    }
                }

                // 3. Fetch from verified HTTPS CDN mirrors and persist to disk cache
                val downloaded = downloadPageToCache(safePage, cachedFile)
                if (downloaded) {
                    decodeFromFile(cachedFile)?.let { bmp ->
                        memoryCache.put(safePage, bmp)
                        return@withContext MadaniPageLoadState.Ready(
                            bitmap = bmp,
                            source = PageImageSource.DownloadedNow,
                            aspectRatio = safeAspectRatio(bmp)
                        )
                    }
                }

                MadaniPageLoadState.Error(
                    "تعذّر تحميل الصفحة ${com.example.util.ArabicTextUtils.toArabicDigits(safePage)}. " +
                        "تأكد من الاتصال بالإنترنت أو أضف ملفات page_001.png إلى page_604.png داخل المشروع."
                )
            }
        }

    /**
     * Ensures the page file is stored in the local cache (or bundled assets) without holding a decoded Bitmap in RAM.
     */
    suspend fun ensurePageCached(pageNumber: Int): Boolean = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
        if (isPageAvailableOffline(safePage)) return@withContext true
        val mutex = pageLocks.getOrPut(safePage) { Mutex() }
        mutex.withLock {
            if (isPageAvailableOffline(safePage)) return@withLock true
            downloadPageToCache(safePage, cacheFileForPage(safePage))
        }
    }

    /**
     * Downloads all pages in a Juz or custom range into offline cache with live progress callback.
     */
    suspend fun downloadPageRange(
        range: IntRange,
        onProgress: (completed: Int, total: Int) -> Unit
    ): Int = withContext(Dispatchers.IO) {
        val pages = range.filter { it in 1..MadaniImagesMushafProfile.TOTAL_PAGES }
        var successCount = 0
        pages.forEachIndexed { index, page ->
            if (ensurePageCached(page)) successCount++
            onProgress(index + 1, pages.size)
        }
        successCount
    }

    suspend fun getCacheSummary(): CacheSummary = withContext(Dispatchers.IO) {
        val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".png") && f.length() > MIN_VALID_IMAGE_BYTES }.orEmpty()
        val totalBytes = files.sumOf { it.length() }
        CacheSummary(
            cachedCount = files.size,
            totalSizeMb = totalBytes / (1024f * 1024f)
        )
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        memoryCache.evictAll()
        cacheDir.listFiles()?.forEach { file ->
            if (file.isFile) file.delete()
        }
    }

    fun evictMemoryCache() {
        memoryCache.evictAll()
    }

    private fun downloadPageToCache(pageNumber: Int, targetFile: File): Boolean {
        val urls = MadaniImagesMushafProfile.remoteUrlsForPage(pageNumber)
        val tempFile = File(cacheDir, "${targetFile.name}.tmp")
        for (url in urls) {
            val ok = runCatching {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "QuranCompanionAndroid/1.0")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use false
                    val body = response.body ?: return@use false
                    val bytes = body.bytes()
                    if (!isValidImageBytes(bytes)) return@use false
                    FileOutputStream(tempFile).use { out ->
                        out.write(bytes)
                        out.flush()
                    }
                    if (targetFile.exists()) targetFile.delete()
                    tempFile.renameTo(targetFile) || run {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                        true
                    }
                }
            }.getOrDefault(false)
            if (ok && targetFile.exists() && targetFile.length() > MIN_VALID_IMAGE_BYTES) {
                return true
            }
            if (tempFile.exists()) tempFile.delete()
        }
        return false
    }

    private fun decodeFromAssets(assetPath: String): Bitmap? = runCatching {
        appContext.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, defaultDecodeOptions())
        }
    }.getOrNull()

    private fun decodeFromFile(file: File): Bitmap? = runCatching {
        BitmapFactory.decodeFile(file.absolutePath, defaultDecodeOptions())
    }.getOrNull()

    private fun defaultDecodeOptions(): BitmapFactory.Options =
        BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inMutable = false
        }

    private fun safeAspectRatio(bitmap: Bitmap): Float {
        if (bitmap.height <= 0) return 0.65f
        return (bitmap.width.toFloat() / bitmap.height.toFloat()).coerceIn(0.45f, 1.2f)
    }

    companion object {
        private const val MIN_VALID_IMAGE_BYTES = 2_048L

        /**
         * Validates PNG (89 50 4E 47) or JPEG (FF D8 FF) or WebP (RIFF..WEBP) magic header
         * so HTML error pages are never cached as Mushaf pages.
         */
        fun isValidImageBytes(bytes: ByteArray): Boolean {
            if (bytes.size < MIN_VALID_IMAGE_BYTES) return false
            val isPng = bytes[0] == 0x89.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x4E.toByte() &&
                bytes[3] == 0x47.toByte()
            val isJpeg = bytes[0] == 0xFF.toByte() &&
                bytes[1] == 0xD8.toByte() &&
                bytes[2] == 0xFF.toByte()
            val isWebp = bytes.size >= 12 &&
                bytes[0] == 'R'.code.toByte() &&
                bytes[1] == 'I'.code.toByte() &&
                bytes[2] == 'F'.code.toByte() &&
                bytes[3] == 'F'.code.toByte() &&
                bytes[8] == 'W'.code.toByte() &&
                bytes[9] == 'E'.code.toByte() &&
                bytes[10] == 'B'.code.toByte() &&
                bytes[11] == 'P'.code.toByte()
            return isPng || isJpeg || isWebp
        }
    }
}

/**
 * Resolves the **exact** authentic Madinah 604-page Mushaf ayah boundaries for any displayed page
 * (e.g. page 440 -> Fatir 35:45 followed by Yasin 36:1..12).
 *
 * Resolution order:
 * 1. In-memory map (instant)
 * 2. Persistent local JSON cache (`exact_page_segments.json`)
 * 3. AlQuran Cloud official page endpoint (`https://api.alquran.cloud/v1/page/{page}/quran-uthmani`)
 * 4. Quran.com v4 backup endpoint (`https://api.quran.com/api/v4/verses/by_page/{page}?per_page=50`)
 * 5. Local Room DB (`cached_ayahs WHERE page = :page`)
 * 6. Fallback approximation via [MadaniImagesPageMap.getSurahAyahSegmentsOnPage]
 */
class MadaniExactPageMetadataResolver(private val context: Context) {

    private val appContext = context.applicationContext
    private val cacheFile: File by lazy {
        File(
            File(appContext.filesDir, MadaniImagesMushafProfile.CACHE_DIR).apply { mkdirs() },
            "exact_page_segments.json"
        )
    }

    private val memoryMap = ConcurrentHashMap<Int, List<MushafPageSurahSegment>>()
    private val diskMutex = Mutex()
    private val pageLocks = ConcurrentHashMap<Int, Mutex>()

    @Volatile
    private var diskLoaded = false

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun getCachedSegments(pageNumber: Int): List<MushafPageSurahSegment>? =
        memoryMap[pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)]

    /**
     * Looks up the exact cached page number containing `(surahNumber, ayahNumber)`.
     * Returns null when not yet resolved so audio-follow never guesses and jumps to a wrong page.
     */
    fun findExactCachedPageForAyah(surahNumber: Int, ayahNumber: Int): Int? {
        for ((page, segments) in memoryMap) {
            if (segments.any { it.surahNumber == surahNumber && ayahNumber in it.startAyah..it.endAyah }) {
                return page
            }
        }
        return null
    }

    suspend fun resolveExactSegments(pageNumber: Int): List<MushafPageSurahSegment> =
        withContext(Dispatchers.IO) {
            val safePage = pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
            ensureDiskCacheLoaded()

            memoryMap[safePage]?.takeIf { it.isNotEmpty() }?.let { return@withContext it }

            val lock = pageLocks.getOrPut(safePage) { Mutex() }
            lock.withLock {
                memoryMap[safePage]?.takeIf { it.isNotEmpty() }?.let { return@withLock it }

                // 1. Authoritative remote API: AlQuran Cloud
                fetchFromAlQuranCloud(safePage)?.takeIf { it.isNotEmpty() }?.let { exact ->
                    memoryMap[safePage] = exact
                    persistDiskCache()
                    return@withLock exact
                }

                // 2. Backup remote API: Quran.com v4
                fetchFromQuranCom(safePage)?.takeIf { it.isNotEmpty() }?.let { exact ->
                    memoryMap[safePage] = exact
                    persistDiskCache()
                    return@withLock exact
                }

                // 3. Offline Room DB (exact if the full Quran or surrounding surahs are cached)
                val roomRows = runCatching {
                    QuranAppDatabase.getInstance(appContext).quranLocalDao().getAyahsForPage(safePage)
                }.getOrDefault(emptyList())
                if (roomRows.isNotEmpty()) {
                    val refs = roomRows.map { it.surahNumber to it.numberInSurah }
                    val fromRoom = groupAyahRefsToSegments(refs)
                    if (fromRoom.isNotEmpty()) {
                        return@withLock fromRoom
                    }
                }

                // 4. Last-resort offline approximation (do NOT cache as exact)
                MadaniImagesPageMap.getSurahAyahSegmentsOnPage(safePage)
            }
        }

    /**
     * Resolves whether the page metadata came from an exact verified source vs offline approximation.
     */
    fun isPageExactCached(pageNumber: Int): Boolean =
        memoryMap.containsKey(pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES))

    private suspend fun ensureDiskCacheLoaded() {
        if (diskLoaded) return
        diskMutex.withLock {
            if (diskLoaded) return
            runCatching {
                if (cacheFile.exists() && cacheFile.length() > 2L) {
                    val root = JSONObject(cacheFile.readText(Charsets.UTF_8))
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val page = key.toIntOrNull() ?: continue
                        val arr = root.optJSONArray(key) ?: continue
                        val list = (0 until arr.length()).mapNotNull { idx ->
                            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                            val s = obj.optInt("s", 0)
                            val start = obj.optInt("a", 0)
                            val end = obj.optInt("e", 0)
                            if (s in 1..114 && start >= 1 && end >= start) {
                                MushafPageSurahSegment(
                                    surahNumber = s,
                                    surahName = MadaniImagesPageMap.getSurahInfo(s).arabicName,
                                    startAyah = start,
                                    endAyah = end
                                )
                            } else null
                        }
                        if (list.isNotEmpty()) memoryMap[page] = list
                    }
                }
            }
            diskLoaded = true
        }
    }

    private suspend fun persistDiskCache() {
        diskMutex.withLock {
            runCatching {
                val root = JSONObject()
                memoryMap.forEach { (page, segments) ->
                    val arr = JSONArray()
                    segments.forEach { seg ->
                        arr.put(
                            JSONObject().apply {
                                put("s", seg.surahNumber)
                                put("a", seg.startAyah)
                                put("e", seg.endAyah)
                            }
                        )
                    }
                    root.put(page.toString(), arr)
                }
                cacheFile.writeText(root.toString(), Charsets.UTF_8)
            }
        }
    }

    private fun fetchFromAlQuranCloud(pageNumber: Int): List<MushafPageSurahSegment>? =
        runCatching {
            val request = Request.Builder()
                .url("https://api.alquran.cloud/v1/page/$pageNumber/quran-uthmani")
                .header("User-Agent", "QuranCompanionAndroid/1.0")
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                parseAlQuranCloudPageSegments(body)
            }
        }.getOrNull()

    private fun fetchFromQuranCom(pageNumber: Int): List<MushafPageSurahSegment>? =
        runCatching {
            val request = Request.Builder()
                .url("https://api.quran.com/api/v4/verses/by_page/$pageNumber?per_page=50")
                .header("User-Agent", "QuranCompanionAndroid/1.0")
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                parseQuranComPageSegments(body)
            }
        }.getOrNull()

    companion object {

        fun parseAlQuranCloudPageSegments(rawJson: String): List<MushafPageSurahSegment> {
            return runCatching {
                val root = JSONObject(rawJson)
                val data = root.optJSONObject("data") ?: return@runCatching emptyList()
                val ayahs = data.optJSONArray("ayahs") ?: return@runCatching emptyList()
                val refs = ArrayList<Pair<Int, Int>>(ayahs.length())
                for (i in 0 until ayahs.length()) {
                    val a = ayahs.optJSONObject(i) ?: continue
                    val surahNum = a.optJSONObject("surah")?.optInt("number", 0) ?: 0
                    val ayahNum = a.optInt("numberInSurah", 0)
                    if (surahNum in 1..114 && ayahNum >= 1) {
                        refs.add(surahNum to ayahNum)
                    }
                }
                groupAyahRefsToSegments(refs)
            }.getOrDefault(emptyList())
        }

        fun parseQuranComPageSegments(rawJson: String): List<MushafPageSurahSegment> {
            return runCatching {
                val root = JSONObject(rawJson)
                val verses = root.optJSONArray("verses") ?: return@runCatching emptyList()
                val refs = ArrayList<Pair<Int, Int>>(verses.length())
                for (i in 0 until verses.length()) {
                    val v = verses.optJSONObject(i) ?: continue
                    val key = v.optString("verse_key", "")
                    val parts = key.split(":")
                    if (parts.size == 2) {
                        val surahNum = parts[0].toIntOrNull() ?: 0
                        val ayahNum = parts[1].toIntOrNull() ?: 0
                        if (surahNum in 1..114 && ayahNum >= 1) {
                            refs.add(surahNum to ayahNum)
                        }
                    }
                }
                groupAyahRefsToSegments(refs)
            }.getOrDefault(emptyList())
        }

        fun groupAyahRefsToSegments(refs: List<Pair<Int, Int>>): List<MushafPageSurahSegment> {
            if (refs.isEmpty()) return emptyList()
            val result = mutableListOf<MushafPageSurahSegment>()
            var currentSurah = refs.first().first
            var startAyah = refs.first().second
            var endAyah = startAyah

            for (i in 1 until refs.size) {
                val (s, a) = refs[i]
                if (s == currentSurah) {
                    if (a < startAyah) startAyah = a
                    if (a > endAyah) endAyah = a
                } else {
                    result.add(
                        MushafPageSurahSegment(
                            surahNumber = currentSurah,
                            surahName = MadaniImagesPageMap.getSurahInfo(currentSurah).arabicName,
                            startAyah = startAyah,
                            endAyah = endAyah
                        )
                    )
                    currentSurah = s
                    startAyah = a
                    endAyah = a
                }
            }
            result.add(
                MushafPageSurahSegment(
                    surahNumber = currentSurah,
                    surahName = MadaniImagesPageMap.getSurahInfo(currentSurah).arabicName,
                    startAyah = startAyah,
                    endAyah = endAyah
                )
            )
            return result
        }
    }
}

