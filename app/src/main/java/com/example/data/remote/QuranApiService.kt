package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.model.Ayah
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahDetail
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.File
import java.util.concurrent.TimeUnit
import okhttp3.ResponseBody

interface AlQuranApi {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,ar.muyassar,en.sahih")
    suspend fun getSurahEditions(@Path("surahNumber") surahNumber: Int): ResponseBody

    @GET("v1/search/{query}/all/ar.muyassar")
    suspend fun searchQuranArabic(@Path("query") query: String): ResponseBody
}

class QuranRepository(private val context: Context) {

    private val cacheDir: File by lazy {
        File(context.filesDir, "quran_cache").apply { mkdirs() }
    }

    private val api: AlQuranApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(client)
            .build()
            .create(AlQuranApi::class.java)
    }

    suspend fun getSurah(surahNumber: Int): SurahDetail = withContext(Dispatchers.IO) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val info = QuranCatalog.getSurah(safeNumber)

        // 1. Check local JSON cache first for instant offline full-surah access
        val cachedFile = File(cacheDir, "surah_$safeNumber.json")
        if (cachedFile.exists()) {
            try {
                val cachedAyahs = parseCachedSurah(cachedFile.readText(), info.arabicName)
                if (cachedAyahs.isNotEmpty()) {
                    return@withContext SurahDetail(info = info, ayahs = cachedAyahs, isFromNetwork = true)
                }
            } catch (e: Exception) {
                Log.w("QuranRepo", "Failed reading cached surah $safeNumber", e)
            }
        }

        // 2. Fetch full Surah (Uthmani + Tafsir Muyassar + Sahih En) from AlQuran Cloud API
        try {
            val rawJson = api.getSurahEditions(safeNumber).string()
            val parsed = parseApiEditions(rawJson, safeNumber, info.arabicName)
            if (parsed.isNotEmpty()) {
                saveCache(cachedFile, parsed)
                return@withContext SurahDetail(info = info, ayahs = parsed, isFromNetwork = true)
            }
        } catch (e: Exception) {
            Log.w("QuranRepo", "Network fetch failed for surah $safeNumber; falling back to offline", e)
        }

        // 3. Fallback to bundled offline Quran dataset
        val offline = OfflineQuranData.getOfflineSurahAyahs(safeNumber)
        if (offline.isNotEmpty()) {
            return@withContext SurahDetail(info = info, ayahs = offline, isFromNetwork = false)
        }

        // 4. Placeholder summary notice if a large surah wasn't cached yet while offline
        SurahDetail(
            info = info,
            ayahs = emptyList(),
            isFromNetwork = false
        )
    }

    suspend fun searchVerses(query: String): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()

        val results = mutableListOf<SearchResultItem>()
        val seenKeys = HashSet<String>()

        // 1. Instant local search across offline + cached Surahs (Tashkeel-insensitive)
        val normQuery = ArabicTextUtils.normalizeForSearch(trimmed)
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

        cacheDir.listFiles()?.forEach { file ->
            try {
                val surahNum = file.nameWithoutExtension.removePrefix("surah_").toIntOrNull() ?: return@forEach
                val surahName = QuranCatalog.getSurah(surahNum).arabicName
                parseCachedSurah(file.readText(), surahName).forEach { ayah ->
                    if (ArabicTextUtils.normalizeForSearch(ayah.textUthmani).contains(normQuery) ||
                        ArabicTextUtils.normalizeForSearch(ayah.tafsirMuyassar).contains(normQuery)
                    ) {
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
                }
            } catch (_: Exception) {
            }
        }

        // 2. Also match Surah names directly
        QuranCatalog.surahs.filter {
            ArabicTextUtils.normalizeForSearch(it.arabicName).contains(normQuery) ||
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

        val list = ArrayList<Ayah>(uthmaniAyahs.length())
        for (i in 0 until uthmaniAyahs.length()) {
            val u = uthmaniAyahs.getJSONObject(i)
            val t = tafsirAyahs.optJSONObject(i)
            val e = enAyahs.optJSONObject(i)
            val numberInSurah = u.optInt("numberInSurah", i + 1)
            list.add(
                Ayah(
                    globalNumber = u.optInt("number", QuranCatalog.getGlobalAyahNumber(surahNumber, numberInSurah)),
                    surahNumber = surahNumber,
                    surahName = surahName,
                    numberInSurah = numberInSurah,
                    page = u.optInt("page", 1),
                    juz = u.optInt("juz", 1),
                    textUthmani = u.optString("text", ""),
                    tafsirMuyassar = t?.optString("text", "").orEmpty(),
                    translationEn = e?.optString("text", "").orEmpty(),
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
        file.writeText(arr.toString())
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
                textUthmani = o.getString("textUthmani"),
                tafsirMuyassar = o.optString("tafsirMuyassar", ""),
                translationEn = o.optString("translationEn", "")
            )
        }
    }
}
