package com.example.mushafs.lazuli569

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BookmarkColorTag
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafReadingPosition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.lazuli569DataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lazuli569_mushaf_prefs"
)

/**
 * Isolated storage for the 569-page PDF Mushaf (last reading position, bookmarks, and reader toggles).
 * Completely independent of QuranAppDatabase and other Mushafs' data.
 */
class Lazuli569DataStore(private val context: Context) {

    private object Keys {
        val LAST_PAGE = intPreferencesKey("lazuli569_last_page")
        val LAST_SURAH = intPreferencesKey("lazuli569_last_surah")
        val LAST_SURAH_NAME = stringPreferencesKey("lazuli569_last_surah_name")
        val LAST_AYAH = intPreferencesKey("lazuli569_last_ayah")
        val LAST_JUZ = intPreferencesKey("lazuli569_last_juz")
        val LAST_UPDATED_MS = longPreferencesKey("lazuli569_last_updated_ms")
        val BOOKMARKS_JSON = stringPreferencesKey("lazuli569_bookmarks_json")
        val VERTICAL_SCROLL = booleanPreferencesKey("lazuli569_vertical_scroll")
        val FOLLOW_AUDIO = booleanPreferencesKey("lazuli569_follow_audio")
        val ORIENTATION_MODE = stringPreferencesKey("lazuli569_orientation_mode")
        val LANDSCAPE_LAYOUT_MODE = stringPreferencesKey("lazuli569_landscape_layout_mode")
        val FULL_SCREEN_PREF = booleanPreferencesKey("lazuli569_full_screen_pref")
    }

    val lastPosition: Flow<MushafReadingPosition?> = context.lazuli569DataStore.data.map { prefs ->
        val page = prefs[Keys.LAST_PAGE] ?: return@map null
        val updated = prefs[Keys.LAST_UPDATED_MS] ?: 0L
        val safePage = page.coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
        val surah = (prefs[Keys.LAST_SURAH] ?: Lazuli569MushafPageMap.getPrimarySurahForPage(safePage)).coerceIn(1, 114)
        val surahName = prefs[Keys.LAST_SURAH_NAME]
            ?.takeIf { it.isNotBlank() }
            ?: Lazuli569MushafPageMap.getSurahEntry(surah).arabicName
        val ayah = (prefs[Keys.LAST_AYAH] ?: 1).coerceAtLeast(1)
        val juz = (prefs[Keys.LAST_JUZ] ?: Lazuli569MushafPageMap.getJuzForPage(safePage)).coerceIn(1, 30)
        MushafReadingPosition(
            mushafId = Lazuli569MushafProfile.MUSHAF_ID,
            pageNumber = safePage,
            surahNumber = surah,
            surahName = surahName,
            ayahNumber = ayah,
            juzNumber = juz,
            updatedAtMillis = updated
        )
    }

    val bookmarks: Flow<List<MushafBookmarkEntry>> = context.lazuli569DataStore.data.map { prefs ->
        parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
    }

    val isVerticalScroll: Flow<Boolean> = context.lazuli569DataStore.data.map { prefs ->
        prefs[Keys.VERTICAL_SCROLL] ?: false
    }

    val followAudioRecitation: Flow<Boolean> = context.lazuli569DataStore.data.map { prefs ->
        prefs[Keys.FOLLOW_AUDIO] ?: true
    }

    val orientationMode: Flow<MushafOrientationMode> = context.lazuli569DataStore.data.map { prefs ->
        MushafOrientationMode.fromRaw(prefs[Keys.ORIENTATION_MODE])
    }

    val landscapeLayoutMode: Flow<MushafPageLayoutMode> = context.lazuli569DataStore.data.map { prefs ->
        MushafPageLayoutMode.fromRaw(prefs[Keys.LANDSCAPE_LAYOUT_MODE])
    }

    val fullScreenPreference: Flow<Boolean> = context.lazuli569DataStore.data.map { prefs ->
        prefs[Keys.FULL_SCREEN_PREF] ?: false
    }

    suspend fun getLastPositionSnapshot(): MushafReadingPosition? = lastPosition.first()

    suspend fun saveLastPosition(
        pageNumber: Int,
        surahNumber: Int = Lazuli569MushafPageMap.getPrimarySurahForPage(pageNumber),
        ayahNumber: Int = Lazuli569MushafPageMap.getAyahRangeForPage(pageNumber).first.ayahNumber,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val safePage = pageNumber.coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val entry = Lazuli569MushafPageMap.getSurahEntry(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, entry.ayahCount)
        val juz = Lazuli569MushafPageMap.getJuzForPage(safePage)
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.LAST_PAGE] = safePage
            prefs[Keys.LAST_SURAH] = safeSurah
            prefs[Keys.LAST_SURAH_NAME] = entry.arabicName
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
        val safePage = pageNumber.coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahEntry = Lazuli569MushafPageMap.getSurahEntry(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahEntry.ayahCount)
        val cleanName = surahName.ifBlank { surahEntry.arabicName }.take(80)
        val cleanNote = note.trim().take(500)
        val now = System.currentTimeMillis()

        var saved = false
        context.lazuli569DataStore.edit { prefs ->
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
                            "lazuli569_page_${safePage}_${now}"
                        } else {
                            "lazuli569_ayah_${safePage}_${safeSurah}_${safeAyah}_${now}"
                        }
                    current.add(
                        0,
                        MushafBookmarkEntry(
                            id = id,
                            mushafId = Lazuli569MushafProfile.MUSHAF_ID,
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
        context.lazuli569DataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
            val updated = current.filterNot { it.id == bookmarkId }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(updated)
        }
    }

    suspend fun setVerticalScroll(vertical: Boolean) {
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.VERTICAL_SCROLL] = vertical
        }
    }

    suspend fun setFollowAudioRecitation(follow: Boolean) {
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.FOLLOW_AUDIO] = follow
        }
    }

    suspend fun setOrientationMode(mode: MushafOrientationMode) {
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.ORIENTATION_MODE] = mode.raw
        }
    }

    suspend fun setLandscapeLayoutMode(mode: MushafPageLayoutMode) {
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.LANDSCAPE_LAYOUT_MODE] = mode.raw
        }
    }

    suspend fun setFullScreenPreference(enabled: Boolean) {
        context.lazuli569DataStore.edit { prefs ->
            prefs[Keys.FULL_SCREEN_PREF] = enabled
        }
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
                val page = obj.optInt("pageNumber", 1).coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
                val surah = obj.optInt("surahNumber", 1).coerceIn(1, 114)
                val surahName = obj.optString("surahName")
                    .ifBlank { Lazuli569MushafPageMap.getSurahEntry(surah).arabicName }
                val ayah = obj.optInt("ayahNumber", 1).coerceAtLeast(1)
                val colorTag = BookmarkColorTag.fromRaw(obj.optString("colorTag"))
                val created = obj.optLong("createdAtMillis", 0L)
                MushafBookmarkEntry(
                    id = id,
                    mushafId = obj.optString("mushafId", Lazuli569MushafProfile.MUSHAF_ID),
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
