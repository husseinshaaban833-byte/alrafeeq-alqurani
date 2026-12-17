package com.example.memorization

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.tasmeeDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasmee_memorization_prefs")

class TasmeeRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_MODE = stringPreferencesKey("tasmee_default_mode")
        val AUTO_SCROLL_NEXT_PAGE = booleanPreferencesKey("tasmee_auto_scroll_next_page")
        val STRICT_WORD_ORDER = booleanPreferencesKey("tasmee_strict_word_order")
        val ALLOW_SKIP_BASMALA = booleanPreferencesKey("tasmee_allow_skip_basmala")
        val VIBRATE_ON_MISTAKE = booleanPreferencesKey("tasmee_vibrate_on_mistake")
        val HISTORY_JSON = stringPreferencesKey("tasmee_history_json")
    }

    val preferencesFlow: Flow<TasmeePreferences> = context.tasmeeDataStore.data.map { prefs ->
        TasmeePreferences(
            defaultMode = TasmeeSessionMode.fromRaw(prefs[Keys.DEFAULT_MODE]),
            autoScrollNextPage = prefs[Keys.AUTO_SCROLL_NEXT_PAGE] ?: true,
            strictWordOrder = prefs[Keys.STRICT_WORD_ORDER] ?: false,
            allowSkipBasmala = prefs[Keys.ALLOW_SKIP_BASMALA] ?: true,
            vibrateOnMistake = prefs[Keys.VIBRATE_ON_MISTAKE] ?: true
        )
    }

    val historyFlow: Flow<List<TasmeeSessionRecord>> = context.tasmeeDataStore.data.map { prefs ->
        decodeHistory(prefs[Keys.HISTORY_JSON])
    }

    suspend fun setDefaultMode(mode: TasmeeSessionMode) {
        context.tasmeeDataStore.edit { it[Keys.DEFAULT_MODE] = mode.name }
    }

    suspend fun setAutoScrollNextPage(enabled: Boolean) {
        context.tasmeeDataStore.edit { it[Keys.AUTO_SCROLL_NEXT_PAGE] = enabled }
    }

    suspend fun setStrictWordOrder(enabled: Boolean) {
        context.tasmeeDataStore.edit { it[Keys.STRICT_WORD_ORDER] = enabled }
    }

    suspend fun setAllowSkipBasmala(enabled: Boolean) {
        context.tasmeeDataStore.edit { it[Keys.ALLOW_SKIP_BASMALA] = enabled }
    }

    suspend fun setVibrateOnMistake(enabled: Boolean) {
        context.tasmeeDataStore.edit { it[Keys.VIBRATE_ON_MISTAKE] = enabled }
    }

    suspend fun addSessionRecord(record: TasmeeSessionRecord) {
        context.tasmeeDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
            current.add(0, record)
            val trimmed = current.take(60)
            prefs[Keys.HISTORY_JSON] = encodeHistory(trimmed)
        }
    }

    suspend fun clearHistory() {
        context.tasmeeDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = "[]"
        }
    }

    private fun decodeHistory(raw: String?): List<TasmeeSessionRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                TasmeeSessionRecord(
                    id = obj.optString("id"),
                    timestampMillis = obj.optLong("timestampMillis", 0L),
                    scopeTitle = obj.optString("scopeTitle"),
                    surahNumber = obj.optInt("surahNumber", 1),
                    pageNumber = obj.optInt("pageNumber", 1),
                    mistakesCount = obj.optInt("mistakesCount", 0),
                    durationSeconds = obj.optLong("durationSeconds", 0L),
                    revealedWordsCount = obj.optInt("revealedWordsCount", 0),
                    totalWordsCount = obj.optInt("totalWordsCount", 0),
                    modeName = obj.optString("modeName", TasmeeSessionMode.HIDE_ALL.arabicLabel)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeHistory(records: List<TasmeeSessionRecord>): String {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("timestampMillis", rec.timestampMillis)
                    put("scopeTitle", rec.scopeTitle)
                    put("surahNumber", rec.surahNumber)
                    put("pageNumber", rec.pageNumber)
                    put("mistakesCount", rec.mistakesCount)
                    put("durationSeconds", rec.durationSeconds)
                    put("revealedWordsCount", rec.revealedWordsCount)
                    put("totalWordsCount", rec.totalWordsCount)
                    put("modeName", rec.modeName)
                }
            )
        }
        return arr.toString()
    }
}
