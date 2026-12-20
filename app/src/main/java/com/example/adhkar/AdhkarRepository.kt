package com.example.adhkar

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.adhkarDataStore: DataStore<Preferences> by preferencesDataStore(name = "adhkar_prefs")

class AdhkarRepository(private val context: Context) {
    private object Keys {
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val RECENT_IDS_JSON = stringPreferencesKey("recent_ids_json")
        val REPEAT_PROGRESS_JSON = stringPreferencesKey("repeat_progress_json")
        val FONT_SIZE_OFFSET = intPreferencesKey("font_size_offset_sp")
    }

    val prefsFlow: Flow<AdhkarUserPrefs> = context.adhkarDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            AdhkarUserPrefs(
                favoriteIds = decodeStringList(prefs[Keys.FAVORITES_JSON]).toSet(),
                recentReadIds = decodeStringList(prefs[Keys.RECENT_IDS_JSON]),
                repeatProgress = decodeIntMap(prefs[Keys.REPEAT_PROGRESS_JSON]),
                fontSizeOffsetSp = (prefs[Keys.FONT_SIZE_OFFSET] ?: 0).coerceIn(-4, 12)
            )
        }

    suspend fun toggleFavorite(id: String) {
        context.adhkarDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.FAVORITES_JSON]).toMutableSet()
            if (!current.add(id)) {
                current.remove(id)
            }
            prefs[Keys.FAVORITES_JSON] = encodeStringList(current.toList())
        }
    }

    suspend fun recordRecent(id: String) {
        context.adhkarDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.RECENT_IDS_JSON]).toMutableList()
            current.remove(id)
            current.add(0, id)
            val trimmed = current.take(MAX_RECENT_COUNT)
            prefs[Keys.RECENT_IDS_JSON] = encodeStringList(trimmed)
        }
    }

    suspend fun setRepeatProgress(progressKey: String, value: Int) {
        context.adhkarDataStore.edit { prefs ->
            val map = decodeIntMap(prefs[Keys.REPEAT_PROGRESS_JSON]).toMutableMap()
            if (value <= 0) {
                map.remove(progressKey)
            } else {
                map[progressKey] = value
            }
            prefs[Keys.REPEAT_PROGRESS_JSON] = encodeIntMap(map)
        }
    }

    suspend fun resetEntryProgress(entry: AdhkarEntry) {
        context.adhkarDataStore.edit { prefs ->
            val map = decodeIntMap(prefs[Keys.REPEAT_PROGRESS_JSON]).toMutableMap()
            entry.effectiveRepeatParts.forEach { part ->
                map.remove(progressKey(entry.id, part.id))
            }
            prefs[Keys.REPEAT_PROGRESS_JSON] = encodeIntMap(map)
        }
    }

    suspend fun adjustFontSizeOffset(delta: Int) {
        context.adhkarDataStore.edit { prefs ->
            val current = prefs[Keys.FONT_SIZE_OFFSET] ?: 0
            prefs[Keys.FONT_SIZE_OFFSET] = (current + delta).coerceIn(-4, 12)
        }
    }

    companion object {
        private const val MAX_RECENT_COUNT = 50

        fun progressKey(entryId: String, partId: String): String = "$entryId|$partId"

        private fun decodeStringList(raw: String?): List<String> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i, "")
                        if (s.isNotBlank()) add(s)
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun encodeStringList(values: List<String>): String {
            val arr = JSONArray()
            values.forEach { arr.put(it) }
            return arr.toString()
        }

        private fun decodeIntMap(raw: String?): Map<String, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val obj = JSONObject(raw)
                val map = LinkedHashMap<String, Int>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val v = obj.optInt(key, 0)
                    if (v > 0) map[key] = v
                }
                map
            }.getOrDefault(emptyMap())
        }

        private fun encodeIntMap(map: Map<String, Int>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj.toString()
        }
    }
}
