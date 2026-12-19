package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.local.db.CachedAyahEntity
import com.example.data.local.db.QuranAppDatabase
import com.example.data.local.db.QuranLocalDao
import com.example.data.model.Ayah
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahDetail
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.File
import java.util.concurrent.TimeUnit

interface AlQuranApi {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,ar.muyassar,en.sahih")
    suspend fun getSurahEditions(@Path("surahNumber") surahNumber: Int): ResponseBody

    @GET("v1/quran/{edition}")
    suspend fun getFullQuranEdition(@Path("edition") edition: String): ResponseBody

    @GET("v1/search/{query}/all/ar.muyassar")
    suspend fun searchQuranArabic(@Path("query") query: String): ResponseBody
}

class QuranRepository(
    private val context: Context,
    private val localDao: QuranLocalDao = QuranAppDatabase.getInstance(context).quranLocalDao()
) {

    private val cacheDir: File by lazy {
        File(context.filesDir, "quran_cache").apply { mkdirs() }
    }

    private val api: AlQuranApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(client)
            .build()
            .create(AlQuranApi::class.java)
    }

    fun observeCachedSurahCount(): Flow<Int> =
        localDao.observeCachedSurahNumbers().map { list ->
            val bundledCompleteSurahs = setOf(1, 93, 97, 103, 108, 112, 113, 114)
            (list.toSet() + bundledCompleteSurahs).size.coerceAtMost(114)
        }

    fun observeCachedSurahNumbers(): Flow<Set<Int>> =
        localDao.observeCachedSurahNumbers().map { list ->
            val bundledCompleteSurahs = setOf(1, 93, 97, 103, 108, 112, 113, 114)
            list.toSet() + bundledCompleteSurahs
        }

    suspend fun seedBundledOfflineIfNeeded() = withContext(Dispatchers.IO) {
        try {
            if (localDao.countCachedAyahs() == 0) {
                val initialEntities = OfflineQuranData.getAllOfflineAyahs().map { a -> a.toEntity() }
                localDao.upsertAyahs(initialEntities)
            } else {
                repairDuplicateOpeningBasmalasInRoom()
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Failed seeding initial offline ayahs", e)
        }
    }

    private suspend fun repairDuplicateOpeningBasmalasInRoom() {
        try {
            val openingAyahs = localDao.getOpeningAyahsExcludingFatihahAndTawbah()
            val cleanedEntities = openingAyahs.mapNotNull { entity ->
                val cleaned = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                    surahNumber = entity.surahNumber,
                    ayahNumberInSurah = entity.numberInSurah,
                    text = entity.textUthmani
                )
                if (cleaned != entity.textUthmani) entity.copy(textUthmani = cleaned) else null
            }
            if (cleanedEntities.isNotEmpty()) {
                localDao.upsertAyahs(cleanedEntities)
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Failed repairing duplicate opening Basmala rows", e)
        }
    }

    suspend fun getSurah(surahNumber: Int): SurahDetail = withContext(Dispatchers.IO) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val info = QuranCatalog.getSurah(safeNumber)

        // 1. Check Room SQLite database first (covers full downloaded Mushaf & individual cached Surahs)
        try {
            val roomRows = localDao.getSurahAyahs(safeNumber)
            if (roomRows.size >= info.ayahCount) {
                val dirtyRows = roomRows.mapNotNull { entity ->
                    val cleaned = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                        surahNumber = entity.surahNumber,
                        ayahNumberInSurah = entity.numberInSurah,
                        text = entity.textUthmani
                    )
                    if (cleaned != entity.textUthmani) entity.copy(textUthmani = cleaned) else null
                }
                if (dirtyRows.isNotEmpty()) {
                    runCatching { localDao.upsertAyahs(dirtyRows) }
                }
                return@withContext SurahDetail(
                    info = info,
                    ayahs = roomRows.map { it.toAyah() },
                    isFromNetwork = true
                )
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Room read failed for surah $safeNumber", e)
        }

        // 2. Check legacy local JSON cache and migrate it into Room
        val cachedFile = File(cacheDir, "surah_$safeNumber.json")
        if (cachedFile.exists()) {
            try {
                val rawCached = cachedFile.readText(Charsets.UTF_8)
                val cachedAyahs = parseCachedSurah(rawCached, info.arabicName)
                if (cachedAyahs.isNotEmpty()) {
                    saveCache(cachedFile, cachedAyahs)
                    localDao.upsertAyahs(cachedAyahs.map { it.toEntity() })
                    return@withContext SurahDetail(info = info, ayahs = cachedAyahs, isFromNetwork = true)
                }
            } catch (e: Exception) {
                Log.w("QuranRepo", "Failed reading cached surah $safeNumber", e)
            }
        }

        // 3. Return complete bundled offline Surahs immediately without waiting for network timeouts
        val bundledOffline = OfflineQuranData.getOfflineSurahAyahs(safeNumber)
        if (bundledOffline.size >= info.ayahCount) {
            runCatching { localDao.upsertAyahs(bundledOffline.map { it.toEntity() }) }
            return@withContext SurahDetail(info = info, ayahs = bundledOffline, isFromNetwork = false)
        }

        // 4. Fetch full Surah (Uthmani + Tafsir Muyassar + Sahih En) from AlQuran Cloud API if online
        try {
            val rawJson = api.getSurahEditions(safeNumber).string()
            val parsed = parseApiEditions(rawJson, safeNumber, info.arabicName)
            if (parsed.isNotEmpty()) {
                saveCache(cachedFile, parsed)
                localDao.upsertAyahs(parsed.map { it.toEntity() })
                return@withContext SurahDetail(info = info, ayahs = parsed, isFromNetwork = true)
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Network fetch failed for surah $safeNumber; falling back to offline", e)
        }

        // 5. Fallback to any partial offline Quran dataset
        if (bundledOffline.isNotEmpty()) {
            return@withContext SurahDetail(info = info, ayahs = bundledOffline, isFromNetwork = false)
        }

        SurahDetail(
            info = info,
            ayahs = emptyList(),
            isFromNetwork = false
        )
    }

    suspend fun downloadSurahsOffline(
        surahNumbers: List<Int>,
        onProgress: (completed: Int, total: Int, currentSurahName: String) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            var downloaded = 0
            val total = surahNumbers.size
            surahNumbers.forEachIndexed { index, surahNum ->
                val info = QuranCatalog.getSurah(surahNum)
                onProgress(index, total, info.arabicName)
                val existing = localDao.getSurahAyahs(surahNum)
                if (existing.size >= info.ayahCount) {
                    downloaded++
                } else {
                    val rawJson = api.getSurahEditions(surahNum).string()
                    val parsed = parseApiEditions(rawJson, surahNum, info.arabicName)
                    if (parsed.isNotEmpty()) {
                        localDao.upsertAyahs(parsed.map { it.toEntity() })
                        saveCache(File(cacheDir, "surah_$surahNum.json"), parsed)
                        downloaded++
                    }
                }
                onProgress(index + 1, total, info.arabicName)
            }
            Result.success(downloaded)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFullQuranOffline(
        onStatus: (message: String, progress: Float) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            onStatus("جاري تحميل النص العثماني الكامل (114 سورة)...", 0.15f)
            val uthmaniRoot = JSONObject(api.getFullQuranEdition("quran-uthmani").string())
            val uthmaniSurahs = uthmaniRoot.getJSONObject("data").getJSONArray("surahs")

            onStatus("جاري تحميل التفسير الميسر كاملاً...", 0.45f)
            val tafsirRoot = JSONObject(api.getFullQuranEdition("ar.muyassar").string())
            val tafsirSurahs = tafsirRoot.getJSONObject("data").getJSONArray("surahs")

            onStatus("جاري تحميل الترجمة الإنجليزية المعتمدة...", 0.72f)
            val enRoot = JSONObject(api.getFullQuranEdition("en.sahih").string())
            val enSurahs = enRoot.getJSONObject("data").getJSONArray("surahs")

            onStatus("جاري حفظ 6,236 آية في قاعدة البيانات المحلية للعمل أوفلاين...", 0.88f)
            val tafsirMap = HashMap<Pair<Int, Int>, String>(6236)
            for (sIdx in 0 until tafsirSurahs.length()) {
                val tSurah = tafsirSurahs.optJSONObject(sIdx) ?: continue
                val sNum = tSurah.optInt("number", sIdx + 1)
                val tAyahs = tSurah.optJSONArray("ayahs") ?: continue
                for (aIdx in 0 until tAyahs.length()) {
                    val t = tAyahs.optJSONObject(aIdx) ?: continue
                    tafsirMap[sNum to t.optInt("numberInSurah", aIdx + 1)] = t.optString("text", "")
                }
            }
            val enMap = HashMap<Pair<Int, Int>, String>(6236)
            for (sIdx in 0 until enSurahs.length()) {
                val eSurah = enSurahs.optJSONObject(sIdx) ?: continue
                val sNum = eSurah.optInt("number", sIdx + 1)
                val eAyahs = eSurah.optJSONArray("ayahs") ?: continue
                for (aIdx in 0 until eAyahs.length()) {
                    val e = eAyahs.optJSONObject(aIdx) ?: continue
                    enMap[sNum to e.optInt("numberInSurah", aIdx + 1)] = e.optString("text", "")
                }
            }

            val allEntities = ArrayList<CachedAyahEntity>(6236)
            for (sIdx in 0 until uthmaniSurahs.length()) {
                val uSurah = uthmaniSurahs.getJSONObject(sIdx)
                val surahNum = uSurah.optInt("number", sIdx + 1)
                val surahName = QuranCatalog.getSurah(surahNum).arabicName
                val uAyahs = uSurah.getJSONArray("ayahs")

                for (aIdx in 0 until uAyahs.length()) {
                    val u = uAyahs.getJSONObject(aIdx)
                    val numberInSurah = u.optInt("numberInSurah", aIdx + 1)
                    val key = surahNum to numberInSurah
                    allEntities.add(
                        CachedAyahEntity(
                            globalNumber = u.optInt("number", QuranCatalog.getGlobalAyahNumber(surahNum, numberInSurah)),
                            surahNumber = surahNum,
                            surahName = surahName,
                            numberInSurah = numberInSurah,
                            page = u.optInt("page", 1),
                            juz = u.optInt("juz", 1),
                            textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                                surahNumber = surahNum,
                                ayahNumberInSurah = numberInSurah,
                                text = u.optString("text", "")
                            ),
                            tafsirMuyassar = tafsirMap[key].orEmpty(),
                            translationEn = enMap[key].orEmpty(),
                            wordMeaning = ""
                        )
                    )
                }
            }

            if (allEntities.isNotEmpty()) {
                localDao.upsertAyahs(allEntities)
            }
            onStatus("اكتمل تحميل المصحف الشريف كاملاً للعمل بدون إنترنت", 1.0f)
            Result.success(allEntities.size)
        } catch (e: Exception) {
            Log.w("QuranRepo", "Full Quran download failed", e)
            Result.failure(e)
        }
    }

    suspend fun downloadEditionOffline(
        editionId: String,
        editionLabel: String,
        onStatus: (message: String, progress: Float) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            onStatus("جاري تحميل $editionLabel...", 0.2f)
            val jsonText = api.getFullQuranEdition(editionId).string()
            val root = JSONObject(jsonText)
            val surahs = root.getJSONObject("data").getJSONArray("surahs")
            val flatMap = JSONObject()
            var count = 0
            for (sIdx in 0 until surahs.length()) {
                val surahObj = surahs.getJSONObject(sIdx)
                val sNum = surahObj.optInt("number", sIdx + 1)
                val ayahs = surahObj.getJSONArray("ayahs")
                for (aIdx in 0 until ayahs.length()) {
                    val a = ayahs.getJSONObject(aIdx)
                    val aNum = a.optInt("numberInSurah", aIdx + 1)
                    flatMap.put("${sNum}_${aNum}", a.optString("text", ""))
                    count++
                }
            }
            onStatus("جاري حفظ $editionLabel للعمل أوفلاين...", 0.85f)
            File(cacheDir, "edition_${editionId.replace(".", "_")}.json")
                .writeText(flatMap.toString(), Charsets.UTF_8)
            if (editionId == "ar.muyassar" || editionId == "en.sahih") {
                if (localDao.countCachedAyahs() < 6236) {
                    downloadFullQuranOffline(onStatus)
                }
            }
            onStatus("تم تحميل $editionLabel ($count نص) بنجاح", 1.0f)
            Result.success(count)
        } catch (e: Exception) {
            Log.w("QuranRepo", "Edition download failed for $editionId", e)
            Result.failure(e)
        }
    }

    fun isEditionDownloaded(editionId: String): Boolean {
        val f = File(cacheDir, "edition_${editionId.replace(".", "_")}.json")
        return f.exists() && f.length() > 1024L
    }

    fun loadDownloadedEditionMap(editionId: String): Map<String, String> {
        val f = File(cacheDir, "edition_${editionId.replace(".", "_")}.json")
        if (!f.exists()) return emptyMap()
        return runCatching {
            val obj = JSONObject(f.readText(Charsets.UTF_8))
            val out = HashMap<String, String>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optString(k, "")
            }
            out
        }.getOrDefault(emptyMap())
    }

    suspend fun searchVerses(query: String): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()

        val results = mutableListOf<SearchResultItem>()
        val seenKeys = HashSet<String>()
        val normQuery = ArabicTextUtils.normalizeForSearch(trimmed)

        // 1. Search full Room offline database (supports Tashkeel-insensitive Arabic search across all cached Surahs)
        try {
            localDao.getAllCachedAyahs().forEach { entity ->
                if (ArabicTextUtils.normalizeForSearch(entity.textUthmani).contains(normQuery) ||
                    ArabicTextUtils.normalizeForSearch(entity.tafsirMuyassar).contains(normQuery) ||
                    entity.translationEn.contains(trimmed, ignoreCase = true)
                ) {
                    val key = "${entity.surahNumber}_${entity.numberInSurah}"
                    if (seenKeys.add(key)) {
                        results.add(
                            SearchResultItem(
                                surahNumber = entity.surahNumber,
                                surahName = entity.surahName,
                                ayahNumber = entity.numberInSurah,
                                pageNumber = entity.page,
                                ayahText = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                                    surahNumber = entity.surahNumber,
                                    ayahNumberInSurah = entity.numberInSurah,
                                    text = entity.textUthmani
                                ),
                                tafsirSnippet = entity.tafsirMuyassar
                            )
                        )
                    }
                    if (results.size >= 40) return@withContext results
                }
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Room search error", e)
        }

        // 2. Bundled offline dataset fallback
        OfflineQuranData.searchOffline(trimmed).forEach { ayah ->
            val key = "${ayah.surahNumber}_${ayah.numberInSurah}"
            if (seenKeys.add(key)) {
                results.add(
                    SearchResultItem(
                        surahNumber = ayah.surahNumber,
                        surahName = ayah.surahName,
                        ayahNumber = ayah.numberInSurah,
                        pageNumber = ayah.page,
                        ayahText = ayah.textUthmani,
                        tafsirSnippet = ayah.tafsirMuyassar
                    )
                )
            }
        }

        // 3. Match Surah names & themes directly (100% offline)
        QuranCatalog.surahs.filter {
            ArabicTextUtils.normalizeForSearch(it.arabicName).contains(normQuery) ||
                ArabicTextUtils.normalizeForSearch(it.themeSummary).contains(normQuery) ||
                it.englishName.contains(trimmed, ignoreCase = true)
        }.forEach { surah ->
            val key = "${surah.number}_1"
            if (seenKeys.add(key)) {
                results.add(
                    SearchResultItem(
                        surahNumber = surah.number,
                        surahName = surah.arabicName,
                        ayahNumber = 1,
                        pageNumber = surah.startPage,
                        ayahText = "سورة ${surah.arabicName} (${surah.revelationType} • ${surah.ayahCount} آية)",
                        tafsirSnippet = surah.themeSummary
                    )
                )
            }
        }

        results.take(40)
    }

    private fun parseApiEditions(rawJson: String, surahNumber: Int, surahName: String): List<Ayah> {
        val root = JSONObject(rawJson)
        val dataArray = root.optJSONArray("data") ?: return emptyList()
        if (dataArray.length() < 3) return emptyList()

        val uthmaniAyahs = dataArray.getJSONObject(0).getJSONArray("ayahs")
        val tafsirAyahs = dataArray.getJSONObject(1).getJSONArray("ayahs")
        val enAyahs = dataArray.getJSONObject(2).getJSONArray("ayahs")

        val tafsirByNum = HashMap<Int, String>(tafsirAyahs.length())
        for (i in 0 until tafsirAyahs.length()) {
            val t = tafsirAyahs.optJSONObject(i) ?: continue
            tafsirByNum[t.optInt("numberInSurah", i + 1)] = t.optString("text", "")
        }
        val enByNum = HashMap<Int, String>(enAyahs.length())
        for (i in 0 until enAyahs.length()) {
            val e = enAyahs.optJSONObject(i) ?: continue
            enByNum[e.optInt("numberInSurah", i + 1)] = e.optString("text", "")
        }

        val list = ArrayList<Ayah>(uthmaniAyahs.length())
        for (i in 0 until uthmaniAyahs.length()) {
            val u = uthmaniAyahs.getJSONObject(i)
            val numberInSurah = u.optInt("numberInSurah", i + 1)
            list.add(
                Ayah(
                    globalNumber = u.optInt("number", QuranCatalog.getGlobalAyahNumber(surahNumber, numberInSurah)),
                    surahNumber = surahNumber,
                    surahName = surahName,
                    numberInSurah = numberInSurah,
                    page = u.optInt("page", 1),
                    juz = u.optInt("juz", 1),
                    textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                        surahNumber = surahNumber,
                        ayahNumberInSurah = numberInSurah,
                        text = u.optString("text", "")
                    ),
                    tafsirMuyassar = tafsirByNum[numberInSurah].orEmpty(),
                    translationEn = enByNum[numberInSurah].orEmpty(),
                    wordMeaning = ""
                )
            )
        }
        return list
    }

    private fun saveCache(file: File, ayahs: List<Ayah>) {
        val arr = JSONArray()
        ayahs.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("globalNumber", a.globalNumber)
                    put("surahNumber", a.surahNumber)
                    put("numberInSurah", a.numberInSurah)
                    put("page", a.page)
                    put("juz", a.juz)
                    put("textUthmani", a.textUthmani)
                    put("tafsirMuyassar", a.tafsirMuyassar)
                    put("translationEn", a.translationEn)
                }
            )
        }
        file.writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun parseCachedSurah(raw: String, surahName: String): List<Ayah> {
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Ayah(
                globalNumber = o.getInt("globalNumber"),
                surahNumber = o.getInt("surahNumber"),
                surahName = surahName,
                numberInSurah = o.getInt("numberInSurah"),
                page = o.getInt("page"),
                juz = o.getInt("juz"),
                textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                    surahNumber = o.getInt("surahNumber"),
                    ayahNumberInSurah = o.getInt("numberInSurah"),
                    text = o.getString("textUthmani")
                ),
                tafsirMuyassar = o.optString("tafsirMuyassar", ""),
                translationEn = o.optString("translationEn", "")
            )
        }
    }

    private fun CachedAyahEntity.toAyah(): Ayah = Ayah(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        page = page,
        juz = juz,
        textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(
            surahNumber = surahNumber,
            ayahNumberInSurah = numberInSurah,
            text = textUthmani
        ),
        tafsirMuyassar = tafsirMuyassar,
        translationEn = translationEn,
        wordMeaning = wordMeaning
    )

    private fun Ayah.toEntity(): CachedAyahEntity = CachedAyahEntity(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        page = page,
        juz = juz,
        textUthmani = textUthmani,
        tafsirMuyassar = tafsirMuyassar,
        translationEn = translationEn,
        wordMeaning = wordMeaning
    )
}
