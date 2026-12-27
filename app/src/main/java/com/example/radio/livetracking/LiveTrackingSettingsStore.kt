package com.example.radio.livetracking

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.liveTrackingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quran_radio_live_tracking_prefs"
)

class LiveTrackingSettingsStore(private val context: Context) {

    private object Keys {
        val AUTO_RECOGNIZE = booleanPreferencesKey("auto_recognize_enabled")
        val HIGHLIGHT_AYAH = booleanPreferencesKey("highlight_ayah_enabled")
        val FOLLOW_IN_MUSHAF = booleanPreferencesKey("follow_in_mushaf_enabled")
        val AUTO_TURN_PAGES = booleanPreferencesKey("auto_turn_pages_enabled")
        val KEEP_MUSHAF_SYNCED = booleanPreferencesKey("keep_mushaf_synced_enabled")
    }

    val settingsFlow: Flow<LiveTrackingSettings> = context.liveTrackingDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw ex
        }
        .map { prefs ->
            LiveTrackingSettings(
                autoRecognizeEnabled = prefs[Keys.AUTO_RECOGNIZE] ?: true,
                highlightAyahEnabled = prefs[Keys.HIGHLIGHT_AYAH] ?: true,
                followInMushafEnabled = prefs[Keys.FOLLOW_IN_MUSHAF] ?: true,
                autoTurnPagesEnabled = prefs[Keys.AUTO_TURN_PAGES] ?: true,
                keepMushafSyncedEnabled = prefs[Keys.KEEP_MUSHAF_SYNCED] ?: true
            )
        }

    suspend fun update(settings: LiveTrackingSettings) {
        context.liveTrackingDataStore.edit { prefs ->
            prefs[Keys.AUTO_RECOGNIZE] = settings.autoRecognizeEnabled
            prefs[Keys.HIGHLIGHT_AYAH] = settings.highlightAyahEnabled
            prefs[Keys.FOLLOW_IN_MUSHAF] = settings.followInMushafEnabled
            prefs[Keys.AUTO_TURN_PAGES] = settings.autoTurnPagesEnabled
            prefs[Keys.KEEP_MUSHAF_SYNCED] = settings.keepMushafSyncedEnabled
        }
    }
}
