package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.AudioRepeatUnit
import com.example.data.model.AudioStorageMode
import com.example.data.model.BrowseMode
import com.example.data.model.CardCornerStyle
import com.example.data.model.CityLocation
import com.example.data.model.DisplayDensity
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.LastReadBehavior
import com.example.data.model.MuezzinChoice
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.QuranTextAlign
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingDisplayMode
import com.example.data.model.RecitationBgStyle
import com.example.data.model.SurahLoadMode
import com.example.data.model.TafsirSourceEdition
import com.example.data.model.WordMeaningSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

class SettingsRepository(private val context: Context) {

    private val dataStore: DataStore<Preferences>
        get() = context.quranPrefsDataStore

    private object Keys {
        // Shared with UserPreferencesDataStore
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val CUSTOM_BG_COLOR = longPreferencesKey("custom_bg_color")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val ARABIC_FONT_WEIGHT = stringPreferencesKey("arabic_font_weight")
        val ISLAMIC_FRAME_STYLE = stringPreferencesKey("islamic_frame_style")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val SHOW_TAJWEED = booleanPreferencesKey("show_tajweed")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")

        // 1. العرض والمظهر
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val BROWSE_MODE = stringPreferencesKey("browse_mode")
        val SURAH_LOAD_MODE = stringPreferencesKey("surah_load_mode")
        val LAST_READ_BEHAVIOR = stringPreferencesKey("last_read_behavior")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val SHOW_DECORATIVE_BG = booleanPreferencesKey("show_decorative_bg")
        val APP_THEME_PRESET = stringPreferencesKey("app_theme_preset")
        val RECITATION_BG_STYLE = stringPreferencesKey("recitation_bg_style")
        val SHOW_AYAH_NUMBERS = booleanPreferencesKey("show_ayah_numbers")
        val SHOW_TASHKEEL = booleanPreferencesKey("show_tashkeel")
        val QURAN_TEXT_ALIGN = stringPreferencesKey("quran_text_align")
        val SELECTION_HIGHLIGHT_COLOR = longPreferencesKey("selection_highlight_color")
        val CARD_CORNER_STYLE = stringPreferencesKey("card_corner_style")
        val DISPLAY_DENSITY = stringPreferencesKey("display_density")
        val AUTO_SCROLL_SPEED = floatPreferencesKey("auto_scroll_speed")
        val SHOW_READING_SIDEBARS = booleanPreferencesKey("show_reading_sidebars")
        val AUTO_HIDE_READING_SIDEBARS = booleanPreferencesKey("auto_hide_reading_sidebars")

        // 2. خط القرآن الكريم
        val QURAN_TEXT_COLOR = longPreferencesKey("quran_text_color")
        val IS_QURAN_TEXT_BOLD = booleanPreferencesKey("is_quran_text_bold")
        val SHOW_LETTER_OUTLINE = booleanPreferencesKey("show_letter_outline")
        val LETTER_OUTLINE_COLOR = longPreferencesKey("letter_outline_color")

        // 3. الصوتيات والتلاوة
        val PREFERRED_RECITER_ID = stringPreferencesKey("preferred_reciter_id")
        val AUDIO_STORAGE_MODE = stringPreferencesKey("audio_storage_mode")
        val WIFI_ONLY_DOWNLOAD = booleanPreferencesKey("wifi_only_download")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val AUDIO_REPEAT_UNIT = stringPreferencesKey("audio_repeat_unit")
        val REPEAT_AYAH_ENABLED = booleanPreferencesKey("repeat_ayah_enabled")
        val AYAH_REPEAT_COUNT = intPreferencesKey("ayah_repeat_count")

        // 4. التفسير، الترجمة، والتدبر
        val WORD_TAP_ENABLED = booleanPreferencesKey("word_tap_enabled")
        val WORD_MEANING_SOURCE = stringPreferencesKey("word_meaning_source")
        val SHOW_MUTASHABIHAT = booleanPreferencesKey("show_mutashabihat")
        val SHOW_QURAN_TOPICS = booleanPreferencesKey("show_quran_topics")
        val SHOW_TAFSIR_UNDER_AYAH = booleanPreferencesKey("show_tafsir_under_ayah")
        val SELECTED_TAFSIR_EDITION = stringPreferencesKey("selected_tafsir_edition")
        val TAFSIR_FONT_SIZE_SP = intPreferencesKey("tafsir_font_size_sp")

        // 5. البحث، التنبيهات، والمزامنة
        val SEARCH_HISTORY_JSON = stringPreferencesKey("search_history_json")
        val PRAYER_NOTIFICATIONS = booleanPreferencesKey("prayer_notifications_enabled")
        val WIRD_REMINDER = booleanPreferencesKey("wird_reminder_enabled")
        val DAILY_READING_REMINDER = booleanPreferencesKey("daily_reading_reminder_enabled")
        val WIRD_REMINDER_HOUR = intPreferencesKey("wird_reminder_hour")
        val WIRD_REMINDER_MINUTE = intPreferencesKey("wird_reminder_minute")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val CLOUD_BACKUP_ENABLED = booleanPreferencesKey("cloud_backup_enabled")
        val LAST_CLOUD_SYNC_MILLIS = longPreferencesKey("last_cloud_sync_millis")

        // 6. مواقيت الصلاة والقبلة والموقع
        val PRAYER_CALC_METHOD = stringPreferencesKey("prayer_calc_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
        val ATHAN_ENABLED = booleanPreferencesKey("athan_enabled")
        val MUEZZIN_CHOICE = stringPreferencesKey("muezzin_choice")
        val AUTO_UPDATE_LOCATION = booleanPreferencesKey("auto_update_location")
        val PRAYER_VIBRATION_ENABLED = booleanPreferencesKey("prayer_vibration_enabled")
        val SHOW_PRAYER_COUNTDOWN = booleanPreferencesKey("show_prayer_countdown")
        val AUTO_COMPASS_CORRECTION = booleanPreferencesKey("auto_compass_correction")
        val SHOW_HIJRI_DATE = booleanPreferencesKey("show_hijri_date")
        val FAJR_OFFSET_MIN = intPreferencesKey("fajr_offset_min")
        val SUNRISE_OFFSET_MIN = intPreferencesKey("sunrise_offset_min")
        val DHUHR_OFFSET_MIN = intPreferencesKey("dhuhr_offset_min")
        val ASR_OFFSET_MIN = intPreferencesKey("asr_offset_min")
        val MAGHRIB_OFFSET_MIN = intPreferencesKey("maghrib_offset_min")
        val ISHA_OFFSET_MIN = intPreferencesKey("isha_offset_min")
        val LOCATION_ONBOARDING_COMPLETED = booleanPreferencesKey("location_onboarding_completed")
        val USING_GPS_LOCATION = booleanPreferencesKey("using_gps_location")
        val SAVED_LOCATION_NAME = stringPreferencesKey("saved_location_name")
        val SAVED_COUNTRY_NAME = stringPreferencesKey("saved_country_name")
        val SAVED_LATITUDE = doublePreferencesKey("saved_latitude")
        val SAVED_LONGITUDE = doublePreferencesKey("saved_longitude")
        val SAVED_TIMEZONE_ID = stringPreferencesKey("saved_timezone_id")
    }

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        val legacyDisplayMode = prefs[Keys.DISPLAY_MODE]
        val defaultBrowseMode = if (legacyDisplayMode == ReadingDisplayMode.MUSHAF_PAGE.name) {
            BrowseMode.PAGE_BY_PAGE
        } else {
            BrowseMode.CONTINUOUS_SCROLL
        }
        val browseMode = prefs[Keys.BROWSE_MODE]?.let { BrowseMode.fromRaw(it) } ?: defaultBrowseMode
        val boldEnabled = prefs[Keys.IS_QURAN_TEXT_BOLD] ?: true
        val fontWeight = prefs[Keys.ARABIC_FONT_WEIGHT]?.let { ArabicFontWeightChoice.fromRaw(it) }
            ?: if (boldEnabled) ArabicFontWeightChoice.BOLD else ArabicFontWeightChoice.REGULAR

        AppSettings(
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            appLanguage = AppLanguage.fromRaw(prefs[Keys.APP_LANGUAGE]),
            browseMode = browseMode,
            surahLoadMode = SurahLoadMode.fromRaw(prefs[Keys.SURAH_LOAD_MODE]),
            lastReadBehavior = LastReadBehavior.fromRaw(prefs[Keys.LAST_READ_BEHAVIOR]),
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            showDecorativeBg = prefs[Keys.SHOW_DECORATIVE_BG] ?: true,
            appThemePreset = AppThemePreset.fromRaw(prefs[Keys.APP_THEME_PRESET]),
            readerTheme = ReaderTheme.fromRaw(prefs[Keys.READER_THEME]),
            customBgColorArgb = prefs[Keys.CUSTOM_BG_COLOR] ?: 0xFF152927L,
            recitationBgStyle = RecitationBgStyle.fromRaw(prefs[Keys.RECITATION_BG_STYLE]),
            showAyahNumbers = prefs[Keys.SHOW_AYAH_NUMBERS] ?: true,
            showTashkeel = prefs[Keys.SHOW_TASHKEEL] ?: true,
            quranTextAlign = QuranTextAlign.fromRaw(prefs[Keys.QURAN_TEXT_ALIGN]),
            selectionHighlightColorArgb = prefs[Keys.SELECTION_HIGHLIGHT_COLOR] ?: 0xFFC9A961L,
            cardCornerStyle = CardCornerStyle.fromRaw(prefs[Keys.CARD_CORNER_STYLE]),
            displayDensity = DisplayDensity.fromRaw(prefs[Keys.DISPLAY_DENSITY]),
            frameStyle = IslamicFrameStyle.fromRaw(prefs[Keys.ISLAMIC_FRAME_STYLE]),
            autoScrollSpeed = (prefs[Keys.AUTO_SCROLL_SPEED] ?: 1.0f).coerceIn(0.5f, 3.0f),
            showReadingSidebars = prefs[Keys.SHOW_READING_SIDEBARS] ?: true,
            autoHideReadingSidebars = prefs[Keys.AUTO_HIDE_READING_SIDEBARS] ?: true,

            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 24).coerceIn(16, 38),
            arabicFont = ArabicFontChoice.fromRaw(prefs[Keys.ARABIC_FONT]),
            arabicFontWeight = fontWeight,
            quranTextColorArgb = prefs[Keys.QURAN_TEXT_COLOR] ?: 0L,
            isQuranTextBold = boldEnabled,
            showLetterOutline = prefs[Keys.SHOW_LETTER_OUTLINE] ?: false,
            letterOutlineColorArgb = prefs[Keys.LETTER_OUTLINE_COLOR] ?: 0xFFD32F2FL,

            preferredReciterId = prefs[Keys.PREFERRED_RECITER_ID] ?: "ar.alafasy",
            audioStorageMode = AudioStorageMode.fromRaw(prefs[Keys.AUDIO_STORAGE_MODE]),
            wifiOnlyDownload = prefs[Keys.WIFI_ONLY_DOWNLOAD] ?: false,
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.75f, 1.5f),
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            audioRepeatUnit = AudioRepeatUnit.fromRaw(prefs[Keys.AUDIO_REPEAT_UNIT]),
            repeatAyahEnabled = prefs[Keys.REPEAT_AYAH_ENABLED] ?: false,
            ayahRepeatCount = (prefs[Keys.AYAH_REPEAT_COUNT] ?: 3).coerceIn(1, 20),

            wordTapEnabled = prefs[Keys.WORD_TAP_ENABLED] ?: true,
            wordMeaningSource = WordMeaningSource.fromRaw(prefs[Keys.WORD_MEANING_SOURCE]),
            showMutashabihat = prefs[Keys.SHOW_MUTASHABIHAT] ?: true,
            showQuranTopics = prefs[Keys.SHOW_QURAN_TOPICS] ?: true,
            showTajweed = prefs[Keys.SHOW_TAJWEED] ?: true,
            showTafsirUnderAyah = prefs[Keys.SHOW_TAFSIR_UNDER_AYAH] ?: (prefs[Keys.SHOW_TRANSLATION] ?: false),
            selectedTafsirEdition = TafsirSourceEdition.fromRaw(prefs[Keys.SELECTED_TAFSIR_EDITION]),
            tafsirFontSizeSp = (prefs[Keys.TAFSIR_FONT_SIZE_SP] ?: 15).coerceIn(12, 26),

            searchHistory = decodeHistory(prefs[Keys.SEARCH_HISTORY_JSON]),
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIFICATIONS] ?: true,
            wirdReminderEnabled = prefs[Keys.WIRD_REMINDER] ?: false,
            dailyReadingReminderEnabled = prefs[Keys.DAILY_READING_REMINDER] ?: false,
            wirdReminderHour = (prefs[Keys.WIRD_REMINDER_HOUR] ?: 6).coerceIn(0, 23),
            wirdReminderMinute = (prefs[Keys.WIRD_REMINDER_MINUTE] ?: 30).coerceIn(0, 59),
            dailyReminderHour = (prefs[Keys.DAILY_REMINDER_HOUR] ?: 21).coerceIn(0, 23),
            dailyReminderMinute = (prefs[Keys.DAILY_REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            cloudBackupEnabled = prefs[Keys.CLOUD_BACKUP_ENABLED] ?: false,
            lastCloudSyncMillis = prefs[Keys.LAST_CLOUD_SYNC_MILLIS] ?: 0L,

            prayerCalculationMethod = PrayerCalculationMethod.fromRaw(prefs[Keys.PRAYER_CALC_METHOD]),
            asrMadhab = AsrMadhabChoice.fromRaw(prefs[Keys.ASR_MADHAB]),
            athanEnabled = prefs[Keys.ATHAN_ENABLED] ?: true,
            muezzin = MuezzinChoice.fromRaw(prefs[Keys.MUEZZIN_CHOICE]),
            autoUpdateLocation = prefs[Keys.AUTO_UPDATE_LOCATION] ?: true,
            prayerVibrationEnabled = prefs[Keys.PRAYER_VIBRATION_ENABLED] ?: true,
            showPrayerCountdown = prefs[Keys.SHOW_PRAYER_COUNTDOWN] ?: true,
            autoCompassCorrection = prefs[Keys.AUTO_COMPASS_CORRECTION] ?: true,
            showHijriDate = prefs[Keys.SHOW_HIJRI_DATE] ?: true,
            fajrOffsetMin = (prefs[Keys.FAJR_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            sunriseOffsetMin = (prefs[Keys.SUNRISE_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            dhuhrOffsetMin = (prefs[Keys.DHUHR_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            asrOffsetMin = (prefs[Keys.ASR_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            maghribOffsetMin = (prefs[Keys.MAGHRIB_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            ishaOffsetMin = (prefs[Keys.ISHA_OFFSET_MIN] ?: 0).coerceIn(-60, 60),
            locationOnboardingCompleted = prefs[Keys.LOCATION_ONBOARDING_COMPLETED] ?: false,
            usingGpsLocation = prefs[Keys.USING_GPS_LOCATION] ?: false,
            savedLocationName = prefs[Keys.SAVED_LOCATION_NAME] ?: "القاهرة",
            savedCountryName = prefs[Keys.SAVED_COUNTRY_NAME] ?: "مصر",
            savedLatitude = prefs[Keys.SAVED_LATITUDE] ?: 30.0444,
            savedLongitude = prefs[Keys.SAVED_LONGITUDE] ?: 31.2357,
            savedTimeZoneId = prefs[Keys.SAVED_TIMEZONE_ID] ?: "Africa/Cairo"
        )
    }

    // 1. Display & Appearance setters
    suspend fun setKeepScreenOn(enabled: Boolean) = edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    suspend fun setAppLanguage(language: AppLanguage) = edit { it[Keys.APP_LANGUAGE] = language.name }
    suspend fun setBrowseMode(mode: BrowseMode) = edit {
        it[Keys.BROWSE_MODE] = mode.name
        it[Keys.DISPLAY_MODE] = when (mode) {
            BrowseMode.PAGE_BY_PAGE -> ReadingDisplayMode.MUSHAF_PAGE.name
            BrowseMode.CONTINUOUS_SCROLL, BrowseMode.SWIPE_UP -> ReadingDisplayMode.FLOW_LIST.name
        }
    }
    suspend fun setSurahLoadMode(mode: SurahLoadMode) = edit { it[Keys.SURAH_LOAD_MODE] = mode.name }
    suspend fun setLastReadBehavior(behavior: LastReadBehavior) = edit { it[Keys.LAST_READ_BEHAVIOR] = behavior.name }
    suspend fun setDarkMode(enabled: Boolean) = edit { it[Keys.IS_DARK_MODE] = enabled }
    suspend fun setShowDecorativeBg(enabled: Boolean) = edit { it[Keys.SHOW_DECORATIVE_BG] = enabled }
    suspend fun setAppThemePreset(preset: AppThemePreset) = edit { it[Keys.APP_THEME_PRESET] = preset.name }
    suspend fun setReaderTheme(theme: ReaderTheme) = edit { it[Keys.READER_THEME] = theme.name }
    suspend fun setCustomBgColor(argbLong: Long) = edit {
        it[Keys.CUSTOM_BG_COLOR] = argbLong
        it[Keys.READER_THEME] = ReaderTheme.CUSTOM_COLOR.name
    }
    suspend fun setRecitationBgStyle(style: RecitationBgStyle) = edit { it[Keys.RECITATION_BG_STYLE] = style.name }
    suspend fun setShowAyahNumbers(enabled: Boolean) = edit { it[Keys.SHOW_AYAH_NUMBERS] = enabled }
    suspend fun setShowTashkeel(enabled: Boolean) = edit { it[Keys.SHOW_TASHKEEL] = enabled }
    suspend fun setQuranTextAlign(align: QuranTextAlign) = edit { it[Keys.QURAN_TEXT_ALIGN] = align.name }
    suspend fun setSelectionHighlightColor(argbLong: Long) = edit { it[Keys.SELECTION_HIGHLIGHT_COLOR] = argbLong }
    suspend fun setCardCornerStyle(style: CardCornerStyle) = edit { it[Keys.CARD_CORNER_STYLE] = style.name }
    suspend fun setDisplayDensity(density: DisplayDensity) = edit { it[Keys.DISPLAY_DENSITY] = density.name }
    suspend fun setFrameStyle(style: IslamicFrameStyle) = edit { it[Keys.ISLAMIC_FRAME_STYLE] = style.name }
    suspend fun setAutoScrollSpeed(speed: Float) = edit { it[Keys.AUTO_SCROLL_SPEED] = speed.coerceIn(0.5f, 3.0f) }
    suspend fun setShowReadingSidebars(enabled: Boolean) = edit { it[Keys.SHOW_READING_SIDEBARS] = enabled }
    suspend fun setAutoHideReadingSidebars(enabled: Boolean) = edit { it[Keys.AUTO_HIDE_READING_SIDEBARS] = enabled }

    // 2. Quran Typography setters
    suspend fun setFontSizeSp(size: Int) = edit { it[Keys.FONT_SIZE_SP] = size.coerceIn(16, 38) }
    suspend fun setArabicFont(choice: ArabicFontChoice) = edit { it[Keys.ARABIC_FONT] = choice.name }
    suspend fun setArabicFontWeight(weight: ArabicFontWeightChoice) = edit {
        it[Keys.ARABIC_FONT_WEIGHT] = weight.name
        it[Keys.IS_QURAN_TEXT_BOLD] = weight.weightValue >= 600
    }
    suspend fun setQuranTextColor(argbLong: Long) = edit { it[Keys.QURAN_TEXT_COLOR] = argbLong }
    suspend fun setQuranTextBold(bold: Boolean) = edit {
        it[Keys.IS_QURAN_TEXT_BOLD] = bold
        it[Keys.ARABIC_FONT_WEIGHT] = if (bold) ArabicFontWeightChoice.BOLD.name else ArabicFontWeightChoice.REGULAR.name
    }
    suspend fun setShowLetterOutline(enabled: Boolean) = edit { it[Keys.SHOW_LETTER_OUTLINE] = enabled }
    suspend fun setLetterOutlineColor(argbLong: Long) = edit { it[Keys.LETTER_OUTLINE_COLOR] = argbLong }

    // 3. Audio & Recitation setters
    suspend fun setPreferredReciterId(reciterId: String) = edit { it[Keys.PREFERRED_RECITER_ID] = reciterId }
    suspend fun setAudioStorageMode(mode: AudioStorageMode) = edit { it[Keys.AUDIO_STORAGE_MODE] = mode.name }
    suspend fun setWifiOnlyDownload(enabled: Boolean) = edit { it[Keys.WIFI_ONLY_DOWNLOAD] = enabled }
    suspend fun setPlaybackSpeed(speed: Float) = edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    suspend fun setAutoPlayNext(enabled: Boolean) = edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    suspend fun setAudioRepeatUnit(unit: AudioRepeatUnit) = edit { it[Keys.AUDIO_REPEAT_UNIT] = unit.name }
    suspend fun setRepeatAyahEnabled(enabled: Boolean) = edit { it[Keys.REPEAT_AYAH_ENABLED] = enabled }
    suspend fun setAyahRepeatCount(count: Int) = edit { it[Keys.AYAH_REPEAT_COUNT] = count.coerceIn(1, 20) }

    // 4. Tafsir, Translation & Study setters
    suspend fun setWordTapEnabled(enabled: Boolean) = edit { it[Keys.WORD_TAP_ENABLED] = enabled }
    suspend fun setWordMeaningSource(source: WordMeaningSource) = edit { it[Keys.WORD_MEANING_SOURCE] = source.name }
    suspend fun setShowMutashabihat(enabled: Boolean) = edit { it[Keys.SHOW_MUTASHABIHAT] = enabled }
    suspend fun setShowQuranTopics(enabled: Boolean) = edit { it[Keys.SHOW_QURAN_TOPICS] = enabled }
    suspend fun setShowTajweed(enabled: Boolean) = edit { it[Keys.SHOW_TAJWEED] = enabled }
    suspend fun setShowTafsirUnderAyah(enabled: Boolean) = edit { it[Keys.SHOW_TAFSIR_UNDER_AYAH] = enabled }
    suspend fun setSelectedTafsirEdition(edition: TafsirSourceEdition) = edit { it[Keys.SELECTED_TAFSIR_EDITION] = edition.name }
    suspend fun setTafsirFontSizeSp(size: Int) = edit { it[Keys.TAFSIR_FONT_SIZE_SP] = size.coerceIn(12, 26) }

    // 5. Search, Reminders, Sync setters
    suspend fun recordSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        edit { prefs ->
            val current = decodeHistory(prefs[Keys.SEARCH_HISTORY_JSON]).toMutableList()
            current.removeAll { it == clean }
            current.add(0, clean)
            val trimmed = current.take(12)
            prefs[Keys.SEARCH_HISTORY_JSON] = encodeHistory(trimmed)
        }
    }

    suspend fun clearSearchHistory() = edit { it.remove(Keys.SEARCH_HISTORY_JSON) }
    suspend fun setPrayerNotificationsEnabled(enabled: Boolean) = edit { it[Keys.PRAYER_NOTIFICATIONS] = enabled }
    suspend fun setWirdReminderEnabled(enabled: Boolean) = edit { it[Keys.WIRD_REMINDER] = enabled }
    suspend fun setDailyReadingReminderEnabled(enabled: Boolean) = edit { it[Keys.DAILY_READING_REMINDER] = enabled }
    suspend fun setWirdReminderTime(hour: Int, minute: Int) = edit {
        it[Keys.WIRD_REMINDER_HOUR] = hour.coerceIn(0, 23)
        it[Keys.WIRD_REMINDER_MINUTE] = minute.coerceIn(0, 59)
    }
    suspend fun setDailyReminderTime(hour: Int, minute: Int) = edit {
        it[Keys.DAILY_REMINDER_HOUR] = hour.coerceIn(0, 23)
        it[Keys.DAILY_REMINDER_MINUTE] = minute.coerceIn(0, 59)
    }
    suspend fun setCloudBackupEnabled(enabled: Boolean) = edit { it[Keys.CLOUD_BACKUP_ENABLED] = enabled }
    suspend fun markCloudSyncCompleted(timestampMillis: Long = System.currentTimeMillis()) = edit {
        it[Keys.LAST_CLOUD_SYNC_MILLIS] = timestampMillis
    }

    // 6. Prayer & Qibla setters
    suspend fun setPrayerCalculationMethod(method: PrayerCalculationMethod) = edit {
        it[Keys.PRAYER_CALC_METHOD] = method.name
    }
    suspend fun setAsrMadhab(madhab: AsrMadhabChoice) = edit {
        it[Keys.ASR_MADHAB] = madhab.name
    }
    suspend fun setAthanEnabled(enabled: Boolean) = edit { it[Keys.ATHAN_ENABLED] = enabled }
    suspend fun setMuezzin(muezzin: MuezzinChoice) = edit { it[Keys.MUEZZIN_CHOICE] = muezzin.name }
    suspend fun setAutoUpdateLocation(enabled: Boolean) = edit { it[Keys.AUTO_UPDATE_LOCATION] = enabled }
    suspend fun setPrayerVibrationEnabled(enabled: Boolean) = edit { it[Keys.PRAYER_VIBRATION_ENABLED] = enabled }
    suspend fun setShowPrayerCountdown(enabled: Boolean) = edit { it[Keys.SHOW_PRAYER_COUNTDOWN] = enabled }
    suspend fun setAutoCompassCorrection(enabled: Boolean) = edit { it[Keys.AUTO_COMPASS_CORRECTION] = enabled }
    suspend fun setShowHijriDate(enabled: Boolean) = edit { it[Keys.SHOW_HIJRI_DATE] = enabled }

    suspend fun setPrayerMinuteOffset(prayerId: String, offsetMinutes: Int) = edit { prefs ->
        val clamped = offsetMinutes.coerceIn(-60, 60)
        when (prayerId) {
            "fajr" -> prefs[Keys.FAJR_OFFSET_MIN] = clamped
            "sunrise" -> prefs[Keys.SUNRISE_OFFSET_MIN] = clamped
            "dhuhr" -> prefs[Keys.DHUHR_OFFSET_MIN] = clamped
            "asr" -> prefs[Keys.ASR_OFFSET_MIN] = clamped
            "maghrib" -> prefs[Keys.MAGHRIB_OFFSET_MIN] = clamped
            "isha" -> prefs[Keys.ISHA_OFFSET_MIN] = clamped
        }
    }

    suspend fun resetPrayerOffsets() = edit { prefs ->
        prefs[Keys.FAJR_OFFSET_MIN] = 0
        prefs[Keys.SUNRISE_OFFSET_MIN] = 0
        prefs[Keys.DHUHR_OFFSET_MIN] = 0
        prefs[Keys.ASR_OFFSET_MIN] = 0
        prefs[Keys.MAGHRIB_OFFSET_MIN] = 0
        prefs[Keys.ISHA_OFFSET_MIN] = 0
    }

    suspend fun setLocationOnboardingCompleted(completed: Boolean) = edit {
        it[Keys.LOCATION_ONBOARDING_COMPLETED] = completed
    }

    suspend fun saveLocation(city: CityLocation, usingGps: Boolean) = edit { prefs ->
        prefs[Keys.SAVED_LOCATION_NAME] = city.nameArabic.ifBlank { "موقعك الحالي" }
        prefs[Keys.SAVED_COUNTRY_NAME] = city.countryArabic
        prefs[Keys.SAVED_LATITUDE] = city.latitude
        prefs[Keys.SAVED_LONGITUDE] = city.longitude
        prefs[Keys.SAVED_TIMEZONE_ID] = city.timeZoneId.ifBlank { java.util.TimeZone.getDefault().id }
        prefs[Keys.USING_GPS_LOCATION] = usingGps
        prefs[Keys.LOCATION_ONBOARDING_COMPLETED] = true
    }

    suspend fun resetAllSettings() {
        edit { prefs ->
            prefs.remove(Keys.APP_LANGUAGE)
            prefs.remove(Keys.BROWSE_MODE)
            prefs.remove(Keys.SURAH_LOAD_MODE)
            prefs.remove(Keys.LAST_READ_BEHAVIOR)
            prefs[Keys.IS_DARK_MODE] = true
            prefs[Keys.SHOW_DECORATIVE_BG] = true
            prefs[Keys.APP_THEME_PRESET] = AppThemePreset.EMERALD_ISLAMIC.name
            prefs[Keys.READER_THEME] = ReaderTheme.AUTO_BY_THEME.name
            prefs[Keys.RECITATION_BG_STYLE] = RecitationBgStyle.EMERALD_DOME.name
            prefs[Keys.SHOW_AYAH_NUMBERS] = true
            prefs[Keys.SHOW_TASHKEEL] = true
            prefs[Keys.QURAN_TEXT_ALIGN] = QuranTextAlign.START.name
            prefs[Keys.SELECTION_HIGHLIGHT_COLOR] = 0xFFC9A961L
            prefs[Keys.CARD_CORNER_STYLE] = CardCornerStyle.SOFT.name
            prefs[Keys.DISPLAY_DENSITY] = DisplayDensity.BALANCED.name
            prefs[Keys.ISLAMIC_FRAME_STYLE] = IslamicFrameStyle.MADINAH_MUSHAF.name
            prefs[Keys.AUTO_SCROLL_SPEED] = 1.0f
            prefs[Keys.SHOW_READING_SIDEBARS] = true
            prefs[Keys.AUTO_HIDE_READING_SIDEBARS] = true
            prefs[Keys.FONT_SIZE_SP] = 24
            prefs[Keys.ARABIC_FONT] = ArabicFontChoice.AMIRI_QURAN.name
            prefs[Keys.ARABIC_FONT_WEIGHT] = ArabicFontWeightChoice.BOLD.name
            prefs[Keys.QURAN_TEXT_COLOR] = 0L
            prefs[Keys.IS_QURAN_TEXT_BOLD] = true
            prefs[Keys.SHOW_LETTER_OUTLINE] = false
            prefs[Keys.LETTER_OUTLINE_COLOR] = 0xFFD32F2FL
            prefs[Keys.PLAYBACK_SPEED] = 1.0f
            prefs[Keys.AUTO_PLAY_NEXT] = true
            prefs[Keys.AUDIO_REPEAT_UNIT] = AudioRepeatUnit.NONE.name
            prefs[Keys.REPEAT_AYAH_ENABLED] = false
            prefs[Keys.AYAH_REPEAT_COUNT] = 3
            prefs[Keys.WORD_TAP_ENABLED] = true
            prefs[Keys.SHOW_MUTASHABIHAT] = true
            prefs[Keys.SHOW_QURAN_TOPICS] = true
            prefs[Keys.SHOW_TAJWEED] = true
            prefs[Keys.SHOW_TAFSIR_UNDER_AYAH] = false
            prefs[Keys.TAFSIR_FONT_SIZE_SP] = 15
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit(block)
    }

    private fun decodeHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeHistory(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}
