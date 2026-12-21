package com.example.duas

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.io.IOException

private val Context.duasDataStore: DataStore<Preferences> by preferencesDataStore(name = "duas_prefs")

class DuasRepository(private val context: Context) {
    private object Keys {
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val RECENT_IDS_JSON = stringPreferencesKey("recent_ids_json")
        val FONT_SIZE_OFFSET = intPreferencesKey("font_size_offset_sp")
    }

    val prefsFlow: Flow<DuasUserPrefs> = context.duasDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences())
            else throw e
        }
        .map { prefs ->
            DuasUserPrefs(
                favoriteIds = decodeStringList(prefs[Keys.FAVORITES_JSON]).toSet(),
                recentReadIds = decodeStringList(prefs[Keys.RECENT_IDS_JSON]),
                fontSizeOffsetSp = (prefs[Keys.FONT_SIZE_OFFSET] ?: 0).coerceIn(-4, 12)
            )
        }

    suspend fun toggleFavorite(id: String) {
        context.duasDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.FAVORITES_JSON]).toMutableSet()
            if (!current.add(id)) {
                current.remove(id)
            }
            prefs[Keys.FAVORITES_JSON] = encodeStringList(current.toList())
        }
    }

    suspend fun recordRecent(id: String) {
        context.duasDataStore.edit { prefs ->
            val current = decodeStringList(prefs[Keys.RECENT_IDS_JSON]).toMutableList()
            current.remove(id)
            current.add(0, id)
            prefs[Keys.RECENT_IDS_JSON] = encodeStringList(current.take(MAX_RECENT_COUNT))
        }
    }

    suspend fun adjustFontSizeOffset(delta: Int) {
        context.duasDataStore.edit { prefs ->
            val current = prefs[Keys.FONT_SIZE_OFFSET] ?: 0
            prefs[Keys.FONT_SIZE_OFFSET] = (current + delta).coerceIn(-4, 12)
        }
    }

    companion object {
        private const val MAX_RECENT_COUNT = 50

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
    }
}
