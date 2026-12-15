package com.example.virtues

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Calendar

private val Context.virtuesDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_virtues_prefs")

class VirtuesRepository(
    private val context: Context
) {
    private val dataStore = context.virtuesDataStore

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("virtues_onboarding_done")
        val FAVORITE_IDS = stringSetPreferencesKey("virtues_favorite_ids")
        val RECENT_SEARCHES = stringPreferencesKey("virtues_recent_searches_json")
        val READ_COUNTS = stringPreferencesKey("virtues_read_counts_json")
        val REMINDERS_JSON = stringPreferencesKey("virtues_reminders_json")
        val CACHED_CATALOG_JSON = stringPreferencesKey("virtues_cached_catalog_json")
    }

    val onboardingCompletedFlow: Flow<Boolean> = dataStore.data
        .catchIO()
        .map { it[Keys.ONBOARDING_DONE] ?: false }

    val favoriteIdsFlow: Flow<Set<String>> = dataStore.data
        .catchIO()
        .map { it[Keys.FAVORITE_IDS] ?: emptySet() }

    val recentSearchesFlow: Flow<List<String>> = dataStore.data
        .catchIO()
        .map { prefs -> parseStringList(prefs[Keys.RECENT_SEARCHES]) }

    val readCountsFlow: Flow<Map<String, Int>> = dataStore.data
        .catchIO()
        .map { prefs -> parseReadCounts(prefs[Keys.READ_COUNTS]) }

    val remindersFlow: Flow<List<VirtueReminderItem>> = dataStore.data
        .catchIO()
        .map { prefs -> parseReminders(prefs[Keys.REMINDERS_JSON]) }

    suspend fun markOnboardingCompleted() {
        dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun toggleFavorite(id: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(id)) {
                current.remove(id)
                added = false
            } else {
                current.add(id)
                added = true
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
        return added
    }

    suspend fun setFavorite(id: String, isFavorite: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (isFavorite) current.add(id) else current.remove(id)
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun recordSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        dataStore.edit { prefs ->
            val list = parseStringList(prefs[Keys.RECENT_SEARCHES]).toMutableList()
            list.removeAll { it == trimmed }
            list.add(0, trimmed)
            val capped = list.take(8)
            prefs[Keys.RECENT_SEARCHES] = JSONArray(capped).toString()
        }
    }

    suspend fun clearRecentSearches() {
        dataStore.edit { prefs -> prefs.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun recordVirtueRead(id: String) {
        dataStore.edit { prefs ->
            val map = parseReadCounts(prefs[Keys.READ_COUNTS]).toMutableMap()
            map[id] = (map[id] ?: 0) + 1
            val json = JSONObject()
            map.forEach { (k, v) -> json.put(k, v) }
            prefs[Keys.READ_COUNTS] = json.toString()
        }
    }

    suspend fun saveReminder(item: VirtueReminderItem) {
        dataStore.edit { prefs ->
            val list = parseReminders(prefs[Keys.REMINDERS_JSON]).toMutableList()
            list.removeAll { it.id == item.id }
            list.add(0, item)
            prefs[Keys.REMINDERS_JSON] = encodeReminders(list)
        }
        if (item.enabled) {
            VirtueReminderScheduler.scheduleReminder(context, item)
        } else {
            VirtueReminderScheduler.cancelReminder(context, item.id)
        }
    }

    suspend fun toggleReminderEnabled(id: String) {
        var updated: VirtueReminderItem? = null
        dataStore.edit { prefs ->
            val list = parseReminders(prefs[Keys.REMINDERS_JSON]).map { item ->
                if (item.id == id) {
                    item.copy(enabled = !item.enabled).also { updated = it }
                } else {
                    item
                }
            }
            prefs[Keys.REMINDERS_JSON] = encodeReminders(list)
        }
        updated?.let { item ->
            if (item.enabled) {
                VirtueReminderScheduler.scheduleReminder(context, item)
            } else {
                VirtueReminderScheduler.cancelReminder(context, item.id)
            }
        }
    }

    suspend fun deleteReminder(id: String) {
        VirtueReminderScheduler.cancelReminder(context, id)
        dataStore.edit { prefs ->
            val list = parseReminders(prefs[Keys.REMINDERS_JSON]).filterNot { it.id == id }
            prefs[Keys.REMINDERS_JSON] = encodeReminders(list)
        }
    }

    suspend fun loadCatalog(forceRefresh: Boolean = false): List<VirtueItem> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val cached = runCatching {
                dataStore.data.catchIO().first()[Keys.CACHED_CATALOG_JSON]
            }.getOrNull()
            if (!cached.isNullOrBlank()) {
                val parsedCache = runCatching { parseVirtuesJson(cached) }.getOrNull()
                if (!parsedCache.isNullOrEmpty()) {
                    return@withContext parsedCache
                }
            }
        }

        val rawAssetJson = context.assets.open(ASSET_FILE_NAME).bufferedReader().use { it.readText() }
        val items = parseVirtuesJson(rawAssetJson)
        runCatching {
            dataStore.edit { it[Keys.CACHED_CATALOG_JSON] = rawAssetJson }
        }
        items
    }

    private fun Flow<Preferences>.catchIO(): Flow<Preferences> = catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    companion object {
        const val ASSET_FILE_NAME = "virtues_of_quran.json"

        fun parseVirtuesJson(rawJson: String): List<VirtueItem> {
            val array = JSONArray(rawJson)
            val result = ArrayList<VirtueItem>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim()
                if (id.isBlank() || title.isBlank()) continue

                val tagsArray = obj.optJSONArray("tags")
                val tags = buildList {
                    if (tagsArray != null) {
                        for (t in 0 until tagsArray.length()) {
                            val tag = tagsArray.optString(t).trim()
                            if (tag.isNotBlank()) add(tag)
                        }
                    }
                }
                result.add(
                    VirtueItem(
                        id = id,
                        title = title,
                        type = obj.optString("type").trim(),
                        category = obj.optString("category").trim(),
                        group = obj.optString("group").trim(),
                        surah = obj.optString("surah").trim(),
                        ayah = obj.optString("ayah").trim(),
                        virtueText = obj.optString("virtueText").trim(),
                        evidenceText = obj.optString("evidenceText").trim(),
                        evidenceType = obj.optString("evidenceType").trim(),
                        source = obj.optString("source").trim(),
                        hadithGrade = obj.optString("hadithGrade").trim(),
                        tags = tags,
                        favorite = obj.optBoolean("favorite", false)
                    )
                )
            }
            return result
        }

        fun filterByTab(items: List<VirtueItem>, tab: VirtueTab): List<VirtueItem> {
            return when (tab) {
                VirtueTab.ALL -> items
                VirtueTab.SURAHS -> items.filter { it.type == "فضل سورة" || it.category == "السور" }
                VirtueTab.AYAHS -> items.filter {
                    it.type == "فضل آية" || it.type == "فضل مجموعة آيات" || it.category == "الآيات"
                }
                VirtueTab.JUMUAH -> items.filter {
                    it.category == "الجمعة" || it.group == "يوم الجمعة" ||
                        it.tags.any { tag -> tag.contains("الجمعة") || tag.contains("جمعة") }
                }
                VirtueTab.BEFORE_SLEEP -> items.filter {
                    it.category == "قبل النوم" || it.group == "ورد قبل النوم" ||
                        it.tags.any { tag -> tag.contains("قبل_النوم") || tag.contains("نوم") }
                }
                VirtueTab.PROTECTION -> items.filter {
                    it.category == "التحصين" || it.group == "التحصين" ||
                        it.tags.any { tag -> tag.contains("التحصين") || tag.contains("رقية") }
                }
                VirtueTab.DAILY -> items.filter {
                    it.category == "اليومية" || it.group == "الورد اليومي" ||
                        it.tags.any { tag -> tag.contains("الورد_اليومي") || tag.contains("يومي") }
                }
                VirtueTab.PRAYER -> items.filter {
                    it.category == "الصلاة" || it.group == "الصلاة" ||
                        it.tags.any { tag -> tag.contains("الصلاة") }
                }
                VirtueTab.GENERAL -> items.filter {
                    it.type == "فضل القرآن العام" || it.category == "العامة"
                }
            }
        }

        fun filterByQuickSection(items: List<VirtueItem>, section: VirtueQuickSection): List<VirtueItem> {
            return when (section) {
                VirtueQuickSection.TRANQUILITY -> filterBySmartGroup(items, VirtueSmartGroup.TRANQUILITY)
                else -> filterByTab(items, section.correspondingTab ?: VirtueTab.ALL)
            }
        }

        fun filterBySmartGroup(items: List<VirtueItem>, group: VirtueSmartGroup): List<VirtueItem> {
            return items.filter { item ->
                when (group) {
                    VirtueSmartGroup.BEFORE_SLEEP -> item.group == group.title || item.category == "قبل النوم" || item.tags.any { it.contains("قبل_النوم") }
                    VirtueSmartGroup.DAILY_WIRD -> item.group == group.title || item.category == "اليومية" || item.tags.any { it.contains("الورد_اليومي") }
                    VirtueSmartGroup.JUMUAH -> item.group == group.title || item.category == "الجمعة" || item.tags.any { it.contains("جمعة") }
                    VirtueSmartGroup.PRAYER -> item.group == group.title || item.category == "الصلاة" || item.tags.any { it.contains("الصلاة") }
                    VirtueSmartGroup.PROTECTION -> item.group == group.title || item.category == "التحصين" || item.tags.any { it.contains("التحصين") }
                    VirtueSmartGroup.TRANQUILITY -> item.group == group.title || item.category == "السكينة" || item.tags.any { it.contains("السكينة") || it.contains("الطمأنينة") }
                    VirtueSmartGroup.MEMORIZATION -> item.group == group.title || item.tags.any { it.contains("الحفظ") || it.contains("التدبر") }
                    VirtueSmartGroup.SPECIAL_SURAHS -> item.group == group.title
                }
            }
        }

        fun searchAndFilter(
            items: List<VirtueItem>,
            query: String,
            filters: VirtueFilterState = VirtueFilterState()
        ): List<VirtueItem> {
            val normalizedQuery = ArabicTextUtils.normalizeForSearch(query).trim()
            return items.filter { item ->
                val matchesType = filters.typeFilter == null || item.type == filters.typeFilter
                val matchesOccasion = filters.occasionFilter == null ||
                    item.category == filters.occasionFilter ||
                    item.group == filters.occasionFilter ||
                    item.tags.any { it.contains(filters.occasionFilter.replace(' ', '_')) }
                val matchesEvidence = filters.evidenceTypeFilter == null || item.evidenceType == filters.evidenceTypeFilter
                val matchesSurahOnly = !filters.onlySurahLinked || item.surahNumber != null
                val matchesAyahOnly = !filters.onlyAyahLinked || item.ayahNumber != null

                if (!(matchesType && matchesOccasion && matchesEvidence && matchesSurahOnly && matchesAyahOnly)) {
                    return@filter false
                }
                if (normalizedQuery.isBlank()) return@filter true

                val haystack = buildString {
                    append(item.title).append(' ')
                    append(item.surah).append(' ')
                    append(item.ayah).append(' ')
                    append(item.type).append(' ')
                    append(item.category).append(' ')
                    append(item.group).append(' ')
                    append(item.evidenceType).append(' ')
                    append(item.source).append(' ')
                    append(item.virtueText).append(' ')
                    append(item.tags.joinToString(" ") { it.replace('_', ' ') })
                }
                val normHaystack = ArabicTextUtils.normalizeForSearch(haystack)
                normalizedQuery.split(" ").filter { it.isNotBlank() }.all { token ->
                    normHaystack.contains(token)
                }
            }
        }

        fun pickDailyVirtue(
            items: List<VirtueItem>,
            dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR),
            offset: Int = 0
        ): VirtueItem? {
            if (items.isEmpty()) return null
            val featured = items.filter {
                it.id in setOf(
                    "ayah_kursi",
                    "surah_018_kahf_jumuah",
                    "surah_067_mulk",
                    "ayah_khawatim_baqarah",
                    "surah_036_yasin",
                    "surah_055_rahman",
                    "surah_056_waqiah",
                    "gen_ahl_ul_quran",
                    "gen_maher_bilquran",
                    "surah_112_ikhlas_sleep",
                    "surah_001_fatihah",
                    "ayah_noor_rad_tamaenah"
                )
            }.ifEmpty { items }
            val idx = ((dayOfYear + offset).coerceAtLeast(0)) % featured.size
            return featured[idx]
        }

        fun relatedVirtues(target: VirtueItem, allItems: List<VirtueItem>, limit: Int = 6): List<VirtueItem> {
            return allItems.asSequence()
                .filter { it.id != target.id }
                .map { candidate ->
                    var score = 0
                    if (candidate.group == target.group && candidate.group.isNotBlank()) score += 4
                    if (candidate.category == target.category && candidate.category.isNotBlank()) score += 3
                    if (candidate.surah.isNotBlank() && candidate.surah == target.surah) score += 5
                    score += candidate.tags.count { it in target.tags } * 2
                    candidate to score
                }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .take(limit)
                .map { it.first }
                .toList()
        }

        fun mostReadVirtues(
            items: List<VirtueItem>,
            readCounts: Map<String, Int>,
            limit: Int = 6
        ): List<VirtueItem> {
            if (readCounts.isEmpty()) {
                val defaults = listOf(
                    "surah_018_kahf_jumuah",
                    "surah_067_mulk",
                    "ayah_kursi",
                    "surah_036_yasin",
                    "ayah_khawatim_baqarah",
                    "surah_056_waqiah"
                )
                return defaults.mapNotNull { id -> items.firstOrNull { it.id == id } }
                    .ifEmpty { items.take(limit) }
            }
            return items.sortedByDescending { readCounts[it.id] ?: 0 }.take(limit)
        }

        private fun parseStringList(raw: String?): List<String> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.isNotBlank()) add(s)
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun parseReadCounts(raw: String?): Map<String, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val obj = JSONObject(raw)
                buildMap {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        put(k, obj.optInt(k, 0))
                    }
                }
            }.getOrDefault(emptyMap())
        }

        private fun parseReminders(raw: String?): List<VirtueReminderItem> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val scheduleName = o.optString("schedule")
                        val schedule = VirtueReminderSchedule.entries.firstOrNull { it.name == scheduleName }
                            ?: VirtueReminderSchedule.DAILY
                        add(
                            VirtueReminderItem(
                                id = o.optString("id"),
                                virtueId = o.optString("virtueId"),
                                virtueTitle = o.optString("virtueTitle"),
                                schedule = schedule,
                                hour = o.optInt("hour", schedule.defaultHour),
                                minute = o.optInt("minute", schedule.defaultMinute),
                                enabled = o.optBoolean("enabled", true)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun encodeReminders(items: List<VirtueReminderItem>): String {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("virtueId", item.virtueId)
                        put("virtueTitle", item.virtueTitle)
                        put("schedule", item.schedule.name)
                        put("hour", item.hour)
                        put("minute", item.minute)
                        put("enabled", item.enabled)
                    }
                )
            }
            return arr.toString()
        }
    }
}
