package com.example.mushafs.tajweed

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private val Context.tajweedMushafDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tajweed_mushaf_prefs"
)

/**
 * Isolated DataStore for the Tajweed Mushaf reading position, bookmarks, and display preferences.
 * Warm paper tint defaults to FALSE so Dar Al-Ma'rifah color-coded Tajweed markings remain vivid and accurate.
 */
class TajweedMushafDataStore(private val context: Context) {

    private object Keys {
        val LAST_PAGE = intPreferencesKey("tajweed_last_page")
        val LAST_SURAH = intPreferencesKey("tajweed_last_surah")
        val LAST_SURAH_NAME = stringPreferencesKey("tajweed_last_surah_name")
        val LAST_AYAH = intPreferencesKey("tajweed_last_ayah")
        val LAST_JUZ = intPreferencesKey("tajweed_last_juz")
        val LAST_UPDATED_MS = longPreferencesKey("tajweed_last_updated_ms")
        val BOOKMARKS_JSON = stringPreferencesKey("tajweed_bookmarks_json")
        val FOLLOW_AUDIO = booleanPreferencesKey("tajweed_follow_audio")
        val WARM_PAPER_TINT = booleanPreferencesKey("tajweed_warm_paper_tint")
        val ORIENTATION_MODE = stringPreferencesKey("tajweed_orientation_mode")
        val LANDSCAPE_LAYOUT_MODE = stringPreferencesKey("tajweed_landscape_layout_mode")
    }

    val lastPosition: Flow<MushafReadingPosition?> = context.tajweedMushafDataStore.data.map { prefs ->
        val page = prefs[Keys.LAST_PAGE] ?: return@map null
        val updated = prefs[Keys.LAST_UPDATED_MS] ?: 0L
        val safePage = page.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
        val surah = (prefs[Keys.LAST_SURAH] ?: TajweedMushafPageMap.getPrimarySurahForPage(safePage)).coerceIn(1, 114)
        val surahName = prefs[Keys.LAST_SURAH_NAME]
            ?.takeIf { it.isNotBlank() }
            ?: TajweedMushafPageMap.getSurahInfo(surah).arabicName
        val ayah = (prefs[Keys.LAST_AYAH] ?: 1).coerceAtLeast(1)
        val juz = (prefs[Keys.LAST_JUZ] ?: TajweedMushafPageMap.getJuzForPage(safePage)).coerceIn(1, 30)
        MushafReadingPosition(
            mushafId = TajweedMushafProfile.MUSHAF_ID,
            pageNumber = safePage,
            surahNumber = surah,
            surahName = surahName,
            ayahNumber = ayah,
            juzNumber = juz,
            updatedAtMillis = updated
        )
    }

    val bookmarks: Flow<List<MushafBookmarkEntry>> = context.tajweedMushafDataStore.data.map { prefs ->
        parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
    }

    val followAudioRecitation: Flow<Boolean> = context.tajweedMushafDataStore.data.map { prefs ->
        prefs[Keys.FOLLOW_AUDIO] ?: true
    }

    // Default false to preserve authentic Tajweed rule color fidelity
    val warmPaperTint: Flow<Boolean> = context.tajweedMushafDataStore.data.map { prefs ->
        prefs[Keys.WARM_PAPER_TINT] ?: false
    }

    val orientationMode: Flow<MushafOrientationMode> = context.tajweedMushafDataStore.data.map { prefs ->
        MushafOrientationMode.fromRaw(prefs[Keys.ORIENTATION_MODE])
    }

    val landscapeLayoutMode: Flow<MushafPageLayoutMode> = context.tajweedMushafDataStore.data.map { prefs ->
        MushafPageLayoutMode.fromRaw(prefs[Keys.LANDSCAPE_LAYOUT_MODE])
    }

    suspend fun getLastPositionSnapshot(): MushafReadingPosition? = lastPosition.first()

    suspend fun saveLastPosition(
        pageNumber: Int,
        surahNumber: Int = TajweedMushafPageMap.getPrimarySurahForPage(pageNumber),
        ayahNumber: Int = TajweedMushafPageMap.getAyahRangeForPage(pageNumber).first.ayahNumber,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val safePage = pageNumber.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahInfo = TajweedMushafPageMap.getSurahInfo(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahInfo.ayahCount)
        val juz = TajweedMushafPageMap.getJuzForPage(safePage)
        context.tajweedMushafDataStore.edit { prefs ->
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
        val safePage = pageNumber.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahInfo = TajweedMushafPageMap.getSurahInfo(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahInfo.ayahCount)
        val cleanName = surahName.ifBlank { surahInfo.arabicName }.take(80)
        val cleanNote = note.trim().take(500)
        val now = System.currentTimeMillis()

        var saved = false
        context.tajweedMushafDataStore.edit { prefs ->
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
                if (duplicate == null) {
                    val id = existingId?.takeIf { it.isNotBlank() }
                        ?: if (pageLevel) {
                            "tajweed_page_${safePage}_${now}"
                        } else {
                            "tajweed_ayah_${safePage}_${safeSurah}_${safeAyah}_${now}"
                        }
                    current.add(
                        0,
                        MushafBookmarkEntry(
                            id = id,
                            mushafId = TajweedMushafProfile.MUSHAF_ID,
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
        context.tajweedMushafDataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current.filterNot { it.id == bookmarkId })
        }
    }

    suspend fun setFollowAudioRecitation(follow: Boolean) {
        context.tajweedMushafDataStore.edit { it[Keys.FOLLOW_AUDIO] = follow }
    }

    suspend fun setWarmPaperTint(enabled: Boolean) {
        context.tajweedMushafDataStore.edit { it[Keys.WARM_PAPER_TINT] = enabled }
    }

    suspend fun setOrientationMode(mode: MushafOrientationMode) {
        context.tajweedMushafDataStore.edit { it[Keys.ORIENTATION_MODE] = mode.raw }
    }

    suspend fun setLandscapeLayoutMode(mode: MushafPageLayoutMode) {
        context.tajweedMushafDataStore.edit { it[Keys.LANDSCAPE_LAYOUT_MODE] = mode.raw }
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
                val page = obj.optInt("pageNumber", 1).coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
                val surah = obj.optInt("surahNumber", 1).coerceIn(1, 114)
                val surahName = obj.optString("surahName")
                    .ifBlank { TajweedMushafPageMap.getSurahInfo(surah).arabicName }
                val ayah = obj.optInt("ayahNumber", 1).coerceAtLeast(1)
                val created = obj.optLong("createdAtMillis", 0L)
                MushafBookmarkEntry(
                    id = id,
                    mushafId = obj.optString("mushafId", TajweedMushafProfile.MUSHAF_ID),
                    pageNumber = page,
                    surahNumber = surah,
                    surahName = surahName,
                    ayahNumber = ayah,
                    note = obj.optString("note", ""),
                    colorTag = BookmarkColorTag.fromRaw(obj.optString("colorTag")),
                    pageLevel = obj.optBoolean("pageLevel", true),
                    createdAtMillis = created,
                    updatedAtMillis = obj.optLong("updatedAtMillis", created)
                )
            }.sortedByDescending { it.updatedAtMillis }
        }.getOrDefault(emptyList())
    }
}

sealed interface TajweedPageLoadState {
    data object Loading : TajweedPageLoadState
    data class Ready(val bitmap: Bitmap, val aspectRatio: Float) : TajweedPageLoadState
    data class Error(val message: String) : TajweedPageLoadState
}

/**
 * Pure offline asset loader for the bundled 604 original Tajweed Mushaf pages
 * (`app/src/main/assets/mushafs/tajweed_pages/page_001.jpg` .. `page_604.jpg`) and extras.
 */
class TajweedPageImageRepository(context: Context) {

    private val appContext = context.applicationContext

    private val memoryCache: LruCache<String, Bitmap> by lazy {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheKb = (maxKb / 8).coerceIn(12 * 1024, 48 * 1024)
        object : LruCache<String, Bitmap>(cacheKb) {
            override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    private val decodeLocks = ConcurrentHashMap<String, Mutex>()

    suspend fun loadPage(pageNumber: Int): TajweedPageLoadState = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
        val cacheKey = "p_$safePage"
        memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { cached ->
            return@withContext TajweedPageLoadState.Ready(cached, safeAspectRatio(cached))
        }

        val lock = decodeLocks.getOrPut(cacheKey) { Mutex() }
        lock.withLock {
            memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { cached ->
                return@withLock TajweedPageLoadState.Ready(cached, safeAspectRatio(cached))
            }
            val bitmap = decodeAsset(TajweedMushafProfile.assetPathForPage(safePage))
            if (bitmap != null) {
                memoryCache.put(cacheKey, bitmap)
                TajweedPageLoadState.Ready(bitmap, safeAspectRatio(bitmap))
            } else {
                TajweedPageLoadState.Error(
                    "تعذّر فتح الصفحة ${com.example.util.ArabicTextUtils.toArabicDigits(safePage)} من مصحف التجويد."
                )
            }
        }
    }

    suspend fun loadExtraPage(extra: TajweedExtraPage): TajweedPageLoadState = withContext(Dispatchers.IO) {
        val cacheKey = "e_${extra.name}"
        memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { cached ->
            return@withContext TajweedPageLoadState.Ready(cached, safeAspectRatio(cached))
        }
        val lock = decodeLocks.getOrPut(cacheKey) { Mutex() }
        lock.withLock {
            memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { cached ->
                return@withLock TajweedPageLoadState.Ready(cached, safeAspectRatio(cached))
            }
            val bitmap = decodeAsset(TajweedMushafProfile.extraAssetPath(extra))
            if (bitmap != null) {
                memoryCache.put(cacheKey, bitmap)
                TajweedPageLoadState.Ready(bitmap, safeAspectRatio(bitmap))
            } else {
                TajweedPageLoadState.Error("تعذّر تحميل ${extra.arabicTitle}.")
            }
        }
    }

    suspend fun prefetchPages(pages: List<Int>) = withContext(Dispatchers.IO) {
        pages.filter { it in 1..TajweedMushafProfile.TOTAL_PAGES }.forEach { p ->
            val key = "p_$p"
            if (memoryCache.get(key) == null) {
                decodeAsset(TajweedMushafProfile.assetPathForPage(p))?.let { bmp ->
                    memoryCache.put(key, bmp)
                }
            }
        }
    }

    fun evictMemoryCache() {
        memoryCache.evictAll()
    }

    private fun decodeAsset(assetPath: String): Bitmap? = runCatching {
        appContext.assets.open(assetPath).use { stream ->
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inMutable = false
            }
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }.getOrNull()

    private fun safeAspectRatio(bitmap: Bitmap): Float {
        if (bitmap.height <= 0) return 0.65f
        return (bitmap.width.toFloat() / bitmap.height.toFloat()).coerceIn(0.45f, 1.2f)
    }
}

/**
 * Self-contained exact 604-page ayah boundary resolver so Tajweed Mushaf recitation sync
 * remains decoupled from any other Mushaf plugin.
 */
class TajweedExactPageMetadataResolver(context: Context) {

    private val appContext = context.applicationContext
    private val cacheFile: File by lazy {
        File(
            File(appContext.filesDir, "mushafs/tajweed_meta").apply { mkdirs() },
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
        memoryMap[pageNumber.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)]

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
            val safePage = pageNumber.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES)
            ensureDiskCacheLoaded()
            memoryMap[safePage]?.takeIf { it.isNotEmpty() }?.let { return@withContext it }

            val lock = pageLocks.getOrPut(safePage) { Mutex() }
            lock.withLock {
                memoryMap[safePage]?.takeIf { it.isNotEmpty() }?.let { return@withLock it }

                fetchFromAlQuranCloud(safePage)?.takeIf { it.isNotEmpty() }?.let { exact ->
                    memoryMap[safePage] = exact
                    persistDiskCache()
                    return@withLock exact
                }

                fetchFromQuranCom(safePage)?.takeIf { it.isNotEmpty() }?.let { exact ->
                    memoryMap[safePage] = exact
                    persistDiskCache()
                    return@withLock exact
                }

                val roomRows = runCatching {
                    QuranAppDatabase.getInstance(appContext).quranLocalDao().getAyahsForPage(safePage)
                }.getOrDefault(emptyList())
                if (roomRows.isNotEmpty()) {
                    val refs = roomRows.map { it.surahNumber to it.numberInSurah }
                    val fromRoom = groupAyahRefsToSegments(refs)
                    if (fromRoom.isNotEmpty()) return@withLock fromRoom
                }

                TajweedMushafPageMap.getSurahAyahSegmentsOnPage(safePage)
            }
        }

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
                                    surahName = TajweedMushafPageMap.getSurahInfo(s).arabicName,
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

    private fun fetchFromAlQuranCloud(pageNumber: Int): List<MushafPageSurahSegment>? = runCatching {
        val request = Request.Builder()
            .url("https://api.alquran.cloud/v1/page/$pageNumber/quran-uthmani")
            .header("User-Agent", "QuranCompanionAndroid/1.0")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val body = resp.body?.string() ?: return@use null
            val ayahs = JSONObject(body).optJSONObject("data")?.optJSONArray("ayahs") ?: return@use null
            val refs = ArrayList<Pair<Int, Int>>(ayahs.length())
            for (i in 0 until ayahs.length()) {
                val a = ayahs.optJSONObject(i) ?: continue
                val s = a.optJSONObject("surah")?.optInt("number", 0) ?: 0
                val n = a.optInt("numberInSurah", 0)
                if (s in 1..114 && n >= 1) refs.add(s to n)
            }
            groupAyahRefsToSegments(refs)
        }
    }.getOrNull()

    private fun fetchFromQuranCom(pageNumber: Int): List<MushafPageSurahSegment>? = runCatching {
        val request = Request.Builder()
            .url("https://api.quran.com/api/v4/verses/by_page/$pageNumber?per_page=50")
            .header("User-Agent", "QuranCompanionAndroid/1.0")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val body = resp.body?.string() ?: return@use null
            val verses = JSONObject(body).optJSONArray("verses") ?: return@use null
            val refs = ArrayList<Pair<Int, Int>>(verses.length())
            for (i in 0 until verses.length()) {
                val parts = verses.optJSONObject(i)?.optString("verse_key", "").orEmpty().split(":")
                if (parts.size == 2) {
                    val s = parts[0].toIntOrNull() ?: 0
                    val n = parts[1].toIntOrNull() ?: 0
                    if (s in 1..114 && n >= 1) refs.add(s to n)
                }
            }
            groupAyahRefsToSegments(refs)
        }
    }.getOrNull()

    private fun groupAyahRefsToSegments(refs: List<Pair<Int, Int>>): List<MushafPageSurahSegment> {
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
                        surahName = TajweedMushafPageMap.getSurahInfo(currentSurah).arabicName,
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
                surahName = TajweedMushafPageMap.getSurahInfo(currentSurah).arabicName,
                startAyah = startAyah,
                endAyah = endAyah
            )
        )
        return result
    }
}
