package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingDisplayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_companion_prefs")

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TOTAL = longPreferencesKey("tasbih_total")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PHRASE = stringPreferencesKey("tasbih_phrase")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val CUSTOM_BG_COLOR = longPreferencesKey("custom_bg_color")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val ARABIC_FONT_WEIGHT = stringPreferencesKey("arabic_font_weight")
        val ISLAMIC_FRAME_STYLE = stringPreferencesKey("islamic_frame_style")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val SHOW_TAJWEED = booleanPreferencesKey("show_tajweed")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ZEN_MODE = booleanPreferencesKey("zen_mode")
    }

    val tasbihCount: Flow<Int> = context.dataStore.data.map { it[Keys.TASBIH_COUNT] ?: 0 }
    val tasbihTotal: Flow<Long> = context.dataStore.data.map { it[Keys.TASBIH_TOTAL] ?: 0L }
    val tasbihTarget: Flow<Int> = context.dataStore.data.map { it[Keys.TASBIH_TARGET] ?: 33 }
    val tasbihPhrase: Flow<String> = context.dataStore.data.map { it[Keys.TASBIH_PHRASE] ?: "سبحان الله" }
    val selectedCityName: Flow<String> = context.dataStore.data.map { it[Keys.SELECTED_CITY] ?: "مكة المكرمة" }

    val readerTheme: Flow<ReaderTheme> = context.dataStore.data.map {
        ReaderTheme.fromRaw(it[Keys.READER_THEME])
    }

    val customBgColorArgb: Flow<Long> = context.dataStore.data.map {
        it[Keys.CUSTOM_BG_COLOR] ?: 0xFF152927L
    }

    val arabicFont: Flow<ArabicFontChoice> = context.dataStore.data.map {
        ArabicFontChoice.fromRaw(it[Keys.ARABIC_FONT])
    }

    val arabicFontWeight: Flow<ArabicFontWeightChoice> = context.dataStore.data.map {
        ArabicFontWeightChoice.fromRaw(it[Keys.ARABIC_FONT_WEIGHT])
    }

    val frameStyle: Flow<IslamicFrameStyle> = context.dataStore.data.map {
        IslamicFrameStyle.fromRaw(it[Keys.ISLAMIC_FRAME_STYLE])
    }

    val displayMode: Flow<ReadingDisplayMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.DISPLAY_MODE]
        ReadingDisplayMode.entries.firstOrNull { it.name == raw } ?: ReadingDisplayMode.FLOW_LIST
    }

    val fontSizeSp: Flow<Int> = context.dataStore.data.map { (it[Keys.FONT_SIZE_SP] ?: 24).coerceIn(16, 38) }
    val showTajweed: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHOW_TAJWEED] ?: true }
    val showTranslation: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHOW_TRANSLATION] ?: false }
    val keepScreenOn: Flow<Boolean> = context.dataStore.data.map { it[Keys.KEEP_SCREEN_ON] ?: true }

    suspend fun incrementTasbih() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val target = prefs[Keys.TASBIH_TARGET] ?: 33
            prefs[Keys.TASBIH_COUNT] = if (current + 1 >= target) 0 else current + 1
            prefs[Keys.TASBIH_TOTAL] = (prefs[Keys.TASBIH_TOTAL] ?: 0L) + 1L
        }
    }

    suspend fun resetTasbihCount() {
        context.dataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
    }

    suspend fun setTasbihTarget(target: Int) {
        context.dataStore.edit { it[Keys.TASBIH_TARGET] = target }
    }

    suspend fun setTasbihPhrase(phrase: String) {
        context.dataStore.edit {
            it[Keys.TASBIH_PHRASE] = phrase
            it[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun setSelectedCity(cityName: String) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = cityName }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        context.dataStore.edit { it[Keys.READER_THEME] = theme.name }
    }

    suspend fun setCustomBgColor(argbLong: Long) {
        context.dataStore.edit {
            it[Keys.CUSTOM_BG_COLOR] = argbLong
            it[Keys.READER_THEME] = ReaderTheme.CUSTOM_COLOR.name
        }
    }

    suspend fun setArabicFont(choice: ArabicFontChoice) {
        context.dataStore.edit { it[Keys.ARABIC_FONT] = choice.name }
    }

    suspend fun setArabicFontWeight(weight: ArabicFontWeightChoice) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_WEIGHT] = weight.name }
    }

    suspend fun setFrameStyle(style: IslamicFrameStyle) {
        context.dataStore.edit { it[Keys.ISLAMIC_FRAME_STYLE] = style.name }
    }

    suspend fun resetArabicDesignDefaults() {
        context.dataStore.edit {
            it[Keys.ARABIC_FONT] = ArabicFontChoice.AMIRI_QURAN.name
            it[Keys.ARABIC_FONT_WEIGHT] = ArabicFontWeightChoice.REGULAR.name
            it[Keys.FONT_SIZE_SP] = 24
            it[Keys.READER_THEME] = ReaderTheme.DARK_LUXURY.name
            it[Keys.ISLAMIC_FRAME_STYLE] = IslamicFrameStyle.MADINAH_MUSHAF.name
        }
    }

    suspend fun setDisplayMode(mode: ReadingDisplayMode) {
        context.dataStore.edit { it[Keys.DISPLAY_MODE] = mode.name }
    }

    suspend fun setFontSizeSp(size: Int) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = size.coerceIn(16, 38) }
    }

    suspend fun setShowTajweed(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TAJWEED] = enabled }
    }

    suspend fun setShowTranslation(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }
}
