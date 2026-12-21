package com.example.muezzin

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

val Context.muezzinPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "muezzin_prefs")

@Immutable
enum class PrayerAlertMode(val arabicLabel: String) {
    FULL_ADHAN("أذان كامل"),
    SHORT_CHIME("نغمة تنبيه قصيرة"),
    VIBRATE_ONLY("اهتزاز فقط"),
    SILENT_NOTIFICATION("إشعار نصي صامت");

    companion object {
        fun fromRaw(raw: String?): PrayerAlertMode =
            entries.firstOrNull { it.name == raw } ?: FULL_ADHAN
    }
}

@Immutable
data class HijriSettings(
    val mode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA,
    val dayOffset: Int = 0
)

@Immutable
data class RamadanSettings(
    val forceRamadanMode: Boolean = false,
    val imsakOffsetMinutes: Int = 10,
    val suhoorReminderEnabled: Boolean = true,
    val suhoorMinutesBeforeFajr: Int = 45,
    val fastingAdhkarReminderEnabled: Boolean = true
)

@Immutable
data class AudioCoordinationSettings(
    val pauseQuranOnAdhan: Boolean = true,
    val autoResumeQuranAfterAdhan: Boolean = false,
    val pauseRadioOnAdhan: Boolean = true
)

@Immutable
data class MuezzinExtraState(
    val alertModes: Map<PrayerId, PrayerAlertMode> = PrayerId.obligatoryPrayers.associateWith { PrayerAlertMode.FULL_ADHAN },
    val hijri: HijriSettings = HijriSettings(),
    val ramadan: RamadanSettings = RamadanSettings(),
    val audioCoordination: AudioCoordinationSettings = AudioCoordinationSettings(),
    val savedIqamahPrayerKey: String? = null,
    val savedIqamahStartMillis: Long = 0L,
    val savedIqamahTargetMillis: Long = 0L,
    val savedIqamahManual: Boolean = false
) {
    fun alertModeFor(prayerId: PrayerId): PrayerAlertMode =
        alertModes[prayerId] ?: if (prayerId.isObligatory) PrayerAlertMode.FULL_ADHAN else PrayerAlertMode.SILENT_NOTIFICATION
}

data class FullMuezzinSettingsBundle(
    val preferences: MuezzinPreferences = MuezzinPreferences(),
    val extra: MuezzinExtraState = MuezzinExtraState()
)

class MuezzinPreferencesRepository(private val context: Context) {

    private val dataStore: DataStore<Preferences>
        get() = context.muezzinPrefsDataStore

    private object Keys {
        val DEFAULT_MUEZZIN_ID = stringPreferencesKey("default_muezzin_id")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val TIME_FORMAT_MODE = stringPreferencesKey("time_format_mode")
        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume_fraction")
        val RESPECT_SILENT_DND = booleanPreferencesKey("respect_silent_dnd")
        val SHOW_LOCK_SCREEN_NOTIF = booleanPreferencesKey("show_lock_screen_notif")
        val PRAYER_CONFIGS_JSON = stringPreferencesKey("prayer_configs_json")
        val REMINDERS_JSON = stringPreferencesKey("smart_reminders_json")
        val TRIGGERED_KEYS_JSON = stringPreferencesKey("triggered_adhan_keys_json")
        val ALERT_MODES_JSON = stringPreferencesKey("alert_modes_json")
        val HIJRI_MODE = stringPreferencesKey("hijri_mode")
        val HIJRI_DAY_OFFSET = intPreferencesKey("hijri_day_offset")
        val FORCE_RAMADAN_MODE = booleanPreferencesKey("force_ramadan_mode")
        val IMSAK_OFFSET_MIN = intPreferencesKey("imsak_offset_min")
        val SUHOOR_REMINDER_ENABLED = booleanPreferencesKey("suhoor_reminder_enabled")
        val SUHOOR_MINUTES_BEFORE_FAJR = intPreferencesKey("suhoor_minutes_before_fajr")
        val FASTING_ADHKAR_ENABLED = booleanPreferencesKey("fasting_adhkar_enabled")
        val PAUSE_QURAN_ON_ADHAN = booleanPreferencesKey("pause_quran_on_adhan")
        val AUTO_RESUME_QURAN = booleanPreferencesKey("auto_resume_quran")
        val PAUSE_RADIO_ON_ADHAN = booleanPreferencesKey("pause_radio_on_adhan")
        val IQAMAH_PRAYER_KEY = stringPreferencesKey("active_iqamah_prayer_key")
        val IQAMAH_START_MILLIS = longPreferencesKey("active_iqamah_start_millis")
        val IQAMAH_TARGET_MILLIS = longPreferencesKey("active_iqamah_target_millis")
        val IQAMAH_MANUAL = booleanPreferencesKey("active_iqamah_manual")
    }

    val bundleFlow: Flow<FullMuezzinSettingsBundle> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs -> parseBundle(prefs) }

    suspend fun getSnapshot(): FullMuezzinSettingsBundle = bundleFlow.first()

    suspend fun setDefaultMuezzinId(id: String) {
        dataStore.edit { it[Keys.DEFAULT_MUEZZIN_ID] = id.ifBlank { MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID } }
    }

    suspend fun setHighLatitudeRule(rule: HighLatitudeRule) {
        dataStore.edit { it[Keys.HIGH_LAT_RULE] = rule.name }
    }

    suspend fun setTimeFormatMode(mode: TimeFormatMode) {
        dataStore.edit { it[Keys.TIME_FORMAT_MODE] = mode.name }
    }

    suspend fun setAdhanVolume(volume: Float) {
        dataStore.edit { it[Keys.ADHAN_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setRespectSilentAndDnd(enabled: Boolean) {
        dataStore.edit { it[Keys.RESPECT_SILENT_DND] = enabled }
    }

    suspend fun setShowLockScreenNotification(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_LOCK_SCREEN_NOTIF] = enabled }
    }

    suspend fun updatePrayerConfig(prayerId: PrayerId, transform: (PerPrayerConfig) -> PerPrayerConfig) {
        dataStore.edit { prefs ->
            val currentMap = parsePrayerConfigs(prefs[Keys.PRAYER_CONFIGS_JSON]).toMutableMap()
            val updated = transform(
                currentMap[prayerId] ?: PerPrayerConfig(
                    adhanEnabled = prayerId.isObligatory,
                    iqamahMinutesAfterAdhan = prayerId.defaultIqamahMinutes
                )
            )
            currentMap[prayerId] = updated.copy(
                iqamahMinutesAfterAdhan = updated.iqamahMinutesAfterAdhan.coerceIn(1, 60),
                preIqamahAlertMinutes = updated.preIqamahAlertMinutes.coerceIn(0, 15)
            )
            prefs[Keys.PRAYER_CONFIGS_JSON] = encodePrayerConfigs(currentMap)
        }
    }

    suspend fun setAlertMode(prayerId: PrayerId, mode: PrayerAlertMode) {
        dataStore.edit { prefs ->
            val map = parseAlertModes(prefs[Keys.ALERT_MODES_JSON]).toMutableMap()
            map[prayerId] = mode
            prefs[Keys.ALERT_MODES_JSON] = encodeAlertModes(map)
        }
    }

    suspend fun updateReminders(transform: (SmartReminderSettings) -> SmartReminderSettings) {
        dataStore.edit { prefs ->
            val current = parseReminders(prefs[Keys.REMINDERS_JSON])
            val next = transform(current)
            prefs[Keys.REMINDERS_JSON] = encodeReminders(
                next.copy(
                    prePrayerMinutes = next.prePrayerMinutes.coerceIn(1, 60),
                    morningAdhkarMinutesAfterFajr = next.morningAdhkarMinutesAfterFajr.coerceIn(5, 180),
                    eveningAdhkarMinutesAfterAsr = next.eveningAdhkarMinutesAfterAsr.coerceIn(5, 180),
                    sleepAdhkarHour = next.sleepAdhkarHour.coerceIn(0, 23),
                    sleepAdhkarMinute = next.sleepAdhkarMinute.coerceIn(0, 59),
                    duhaMinutesAfterSunrise = next.duhaMinutesAfterSunrise.coerceIn(15, 120)
                )
            )
        }
    }

    suspend fun updateHijriSettings(transform: (HijriSettings) -> HijriSettings) {
        dataStore.edit { prefs ->
            val current = HijriSettings(
                mode = HijriCalendarMode.fromRaw(prefs[Keys.HIJRI_MODE]),
                dayOffset = (prefs[Keys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2)
            )
            val next = transform(current)
            prefs[Keys.HIJRI_MODE] = next.mode.name
            prefs[Keys.HIJRI_DAY_OFFSET] = next.dayOffset.coerceIn(-2, 2)
        }
    }

    suspend fun updateRamadanSettings(transform: (RamadanSettings) -> RamadanSettings) {
        dataStore.edit { prefs ->
            val current = parseRamadan(prefs)
            val next = transform(current)
            prefs[Keys.FORCE_RAMADAN_MODE] = next.forceRamadanMode
            prefs[Keys.IMSAK_OFFSET_MIN] = next.imsakOffsetMinutes.coerceIn(0, 60)
            prefs[Keys.SUHOOR_REMINDER_ENABLED] = next.suhoorReminderEnabled
            prefs[Keys.SUHOOR_MINUTES_BEFORE_FAJR] = next.suhoorMinutesBeforeFajr.coerceIn(10, 120)
            prefs[Keys.FASTING_ADHKAR_ENABLED] = next.fastingAdhkarReminderEnabled
        }
    }

    suspend fun updateAudioCoordination(transform: (AudioCoordinationSettings) -> AudioCoordinationSettings) {
        dataStore.edit { prefs ->
            val current = AudioCoordinationSettings(
                pauseQuranOnAdhan = prefs[Keys.PAUSE_QURAN_ON_ADHAN] ?: true,
                autoResumeQuranAfterAdhan = prefs[Keys.AUTO_RESUME_QURAN] ?: false,
                pauseRadioOnAdhan = prefs[Keys.PAUSE_RADIO_ON_ADHAN] ?: true
            )
            val next = transform(current)
            prefs[Keys.PAUSE_QURAN_ON_ADHAN] = next.pauseQuranOnAdhan
            prefs[Keys.AUTO_RESUME_QURAN] = next.autoResumeQuranAfterAdhan
            prefs[Keys.PAUSE_RADIO_ON_ADHAN] = next.pauseRadioOnAdhan
        }
    }

    suspend fun saveActiveIqamah(state: ActiveIqamahState?) {
        dataStore.edit { prefs ->
            if (state == null) {
                prefs.remove(Keys.IQAMAH_PRAYER_KEY)
                prefs.remove(Keys.IQAMAH_START_MILLIS)
                prefs.remove(Keys.IQAMAH_TARGET_MILLIS)
                prefs.remove(Keys.IQAMAH_MANUAL)
            } else {
                prefs[Keys.IQAMAH_PRAYER_KEY] = state.prayerId.key
                prefs[Keys.IQAMAH_START_MILLIS] = state.startTimeMillis
                prefs[Keys.IQAMAH_TARGET_MILLIS] = state.targetTimeMillis
                prefs[Keys.IQAMAH_MANUAL] = state.isManual
            }
        }
    }

    /** Atomically records a prayer trigger key and returns true only if not already triggered. */
    suspend fun markAdhanTriggeredIfNew(dedupKey: String): Boolean {
        if (dedupKey.isBlank()) return false
        var wasNew = false
        dataStore.edit { prefs ->
            val existing = parseStringSet(prefs[Keys.TRIGGERED_KEYS_JSON]).toMutableList()
            if (existing.contains(dedupKey)) {
                wasNew = false
            } else {
                existing.add(dedupKey)
                val trimmed = if (existing.size > 60) existing.takeLast(60) else existing
                prefs[Keys.TRIGGERED_KEYS_JSON] = encodeStringSet(trimmed)
                wasNew = true
            }
        }
        return wasNew
    }

    suspend fun clearTriggeredKeys() {
        dataStore.edit { it.remove(Keys.TRIGGERED_KEYS_JSON) }
    }

    suspend fun resetAllToDefaults() {
        dataStore.edit { it.clear() }
    }

    companion object {
        internal fun parseBundle(prefs: Preferences): FullMuezzinSettingsBundle {
            val defaultMuezzin = prefs[Keys.DEFAULT_MUEZZIN_ID]?.takeIf { it.isNotBlank() }
                ?: MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID
            val bundlePrefs = MuezzinPreferences(
                defaultMuezzinId = defaultMuezzin,
                highLatitudeRule = HighLatitudeRule.fromRaw(prefs[Keys.HIGH_LAT_RULE]),
                timeFormatMode = TimeFormatMode.fromRaw(prefs[Keys.TIME_FORMAT_MODE]),
                adhanVolumeFraction = (prefs[Keys.ADHAN_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
                respectSilentAndDnd = prefs[Keys.RESPECT_SILENT_DND] ?: true,
                showLockScreenNotification = prefs[Keys.SHOW_LOCK_SCREEN_NOTIF] ?: true,
                prayerConfigs = parsePrayerConfigs(prefs[Keys.PRAYER_CONFIGS_JSON]),
                reminders = parseReminders(prefs[Keys.REMINDERS_JSON]),
                lastTriggeredAdhanKeys = parseStringSet(prefs[Keys.TRIGGERED_KEYS_JSON]).toSet()
            )
            val extra = MuezzinExtraState(
                alertModes = parseAlertModes(prefs[Keys.ALERT_MODES_JSON]),
                hijri = HijriSettings(
                    mode = HijriCalendarMode.fromRaw(prefs[Keys.HIJRI_MODE]),
                    dayOffset = (prefs[Keys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2)
                ),
                ramadan = parseRamadan(prefs),
                audioCoordination = AudioCoordinationSettings(
                    pauseQuranOnAdhan = prefs[Keys.PAUSE_QURAN_ON_ADHAN] ?: true,
                    autoResumeQuranAfterAdhan = prefs[Keys.AUTO_RESUME_QURAN] ?: false,
                    pauseRadioOnAdhan = prefs[Keys.PAUSE_RADIO_ON_ADHAN] ?: true
                ),
                savedIqamahPrayerKey = prefs[Keys.IQAMAH_PRAYER_KEY],
                savedIqamahStartMillis = prefs[Keys.IQAMAH_START_MILLIS] ?: 0L,
                savedIqamahTargetMillis = prefs[Keys.IQAMAH_TARGET_MILLIS] ?: 0L,
                savedIqamahManual = prefs[Keys.IQAMAH_MANUAL] ?: false
            )
            return FullMuezzinSettingsBundle(preferences = bundlePrefs, extra = extra)
        }

        private fun parseRamadan(prefs: Preferences): RamadanSettings = RamadanSettings(
            forceRamadanMode = prefs[Keys.FORCE_RAMADAN_MODE] ?: false,
            imsakOffsetMinutes = (prefs[Keys.IMSAK_OFFSET_MIN] ?: 10).coerceIn(0, 60),
            suhoorReminderEnabled = prefs[Keys.SUHOOR_REMINDER_ENABLED] ?: true,
            suhoorMinutesBeforeFajr = (prefs[Keys.SUHOOR_MINUTES_BEFORE_FAJR] ?: 45).coerceIn(10, 120),
            fastingAdhkarReminderEnabled = prefs[Keys.FASTING_ADHKAR_ENABLED] ?: true
        )

        internal fun encodePrayerConfigs(map: Map<PrayerId, PerPrayerConfig>): String {
            val root = JSONObject()
            map.forEach { (id, cfg) ->
                root.put(
                    id.key,
                    JSONObject().apply {
                        put("adhanEnabled", cfg.adhanEnabled)
                        put("muezzinId", cfg.muezzinId ?: "")
                        put("iqamahMin", cfg.iqamahMinutesAfterAdhan)
                        put("iqamahAlert", cfg.iqamahAlertEnabled)
                        put("preIqamahMin", cfg.preIqamahAlertMinutes)
                    }
                )
            }
            return root.toString()
        }

        internal fun parsePrayerConfigs(json: String?): Map<PrayerId, PerPrayerConfig> {
            val defaults = MuezzinPreferences.defaultPrayerConfigs().toMutableMap()
            if (json.isNullOrBlank()) return defaults
            return runCatching {
                val root = JSONObject(json)
                PrayerId.obligatoryPrayers.forEach { prayer ->
                    val obj = root.optJSONObject(prayer.key) ?: return@forEach
                    val mId = obj.optString("muezzinId", "").takeIf { it.isNotBlank() }
                    defaults[prayer] = PerPrayerConfig(
                        adhanEnabled = obj.optBoolean("adhanEnabled", true),
                        muezzinId = mId,
                        iqamahMinutesAfterAdhan = obj.optInt("iqamahMin", prayer.defaultIqamahMinutes).coerceIn(1, 60),
                        iqamahAlertEnabled = obj.optBoolean("iqamahAlert", true),
                        preIqamahAlertMinutes = obj.optInt("preIqamahMin", 3).coerceIn(0, 15)
                    )
                }
                defaults
            }.getOrDefault(defaults)
        }

        internal fun encodeAlertModes(map: Map<PrayerId, PrayerAlertMode>): String {
            val root = JSONObject()
            map.forEach { (id, mode) -> root.put(id.key, mode.name) }
            return root.toString()
        }

        internal fun parseAlertModes(json: String?): Map<PrayerId, PrayerAlertMode> {
            val defaults = PrayerId.obligatoryPrayers.associateWith { PrayerAlertMode.FULL_ADHAN }.toMutableMap()
            if (json.isNullOrBlank()) return defaults
            return runCatching {
                val root = JSONObject(json)
                PrayerId.obligatoryPrayers.forEach { prayer ->
                    if (root.has(prayer.key)) {
                        defaults[prayer] = PrayerAlertMode.fromRaw(root.optString(prayer.key))
                    }
                }
                defaults
            }.getOrDefault(defaults)
        }

        internal fun encodeReminders(r: SmartReminderSettings): String = JSONObject().apply {
            put("prePrayerEnabled", r.prePrayerEnabled)
            put("prePrayerMinutes", r.prePrayerMinutes)
            put("nextPrayerReminderEnabled", r.nextPrayerReminderEnabled)
            put("iqamahAlertsEnabled", r.iqamahAlertsEnabled)
            put("iqamahSoundType", r.iqamahSoundType.name)
            put("morningAdhkarEnabled", r.morningAdhkarEnabled)
            put("morningAdhkarMinutesAfterFajr", r.morningAdhkarMinutesAfterFajr)
            put("eveningAdhkarEnabled", r.eveningAdhkarEnabled)
            put("eveningAdhkarMinutesAfterAsr", r.eveningAdhkarMinutesAfterAsr)
            put("sleepAdhkarEnabled", r.sleepAdhkarEnabled)
            put("sleepAdhkarHour", r.sleepAdhkarHour)
            put("sleepAdhkarMinute", r.sleepAdhkarMinute)
            put("duhaEnabled", r.duhaEnabled)
            put("duhaMinutesAfterSunrise", r.duhaMinutesAfterSunrise)
            put("qiyamEnabled", r.qiyamEnabled)
            put("fridayReminderEnabled", r.fridayReminderEnabled)
            put("mondayThursdayFastingEnabled", r.mondayThursdayFastingEnabled)
            put("whiteDaysFastingEnabled", r.whiteDaysFastingEnabled)
        }.toString()

        internal fun parseReminders(json: String?): SmartReminderSettings {
            val d = SmartReminderSettings()
            if (json.isNullOrBlank()) return d
            return runCatching {
                val o = JSONObject(json)
                SmartReminderSettings(
                    prePrayerEnabled = o.optBoolean("prePrayerEnabled", d.prePrayerEnabled),
                    prePrayerMinutes = o.optInt("prePrayerMinutes", d.prePrayerMinutes).coerceIn(1, 60),
                    nextPrayerReminderEnabled = o.optBoolean("nextPrayerReminderEnabled", d.nextPrayerReminderEnabled),
                    iqamahAlertsEnabled = o.optBoolean("iqamahAlertsEnabled", d.iqamahAlertsEnabled),
                    iqamahSoundType = IqamahSoundType.fromRaw(o.optString("iqamahSoundType")),
                    morningAdhkarEnabled = o.optBoolean("morningAdhkarEnabled", d.morningAdhkarEnabled),
                    morningAdhkarMinutesAfterFajr = o.optInt("morningAdhkarMinutesAfterFajr", d.morningAdhkarMinutesAfterFajr).coerceIn(5, 180),
                    eveningAdhkarEnabled = o.optBoolean("eveningAdhkarEnabled", d.eveningAdhkarEnabled),
                    eveningAdhkarMinutesAfterAsr = o.optInt("eveningAdhkarMinutesAfterAsr", d.eveningAdhkarMinutesAfterAsr).coerceIn(5, 180),
                    sleepAdhkarEnabled = o.optBoolean("sleepAdhkarEnabled", d.sleepAdhkarEnabled),
                    sleepAdhkarHour = o.optInt("sleepAdhkarHour", d.sleepAdhkarHour).coerceIn(0, 23),
                    sleepAdhkarMinute = o.optInt("sleepAdhkarMinute", d.sleepAdhkarMinute).coerceIn(0, 59),
                    duhaEnabled = o.optBoolean("duhaEnabled", d.duhaEnabled),
                    duhaMinutesAfterSunrise = o.optInt("duhaMinutesAfterSunrise", d.duhaMinutesAfterSunrise).coerceIn(15, 120),
                    qiyamEnabled = o.optBoolean("qiyamEnabled", d.qiyamEnabled),
                    fridayReminderEnabled = o.optBoolean("fridayReminderEnabled", d.fridayReminderEnabled),
                    mondayThursdayFastingEnabled = o.optBoolean("mondayThursdayFastingEnabled", d.mondayThursdayFastingEnabled),
                    whiteDaysFastingEnabled = o.optBoolean("whiteDaysFastingEnabled", d.whiteDaysFastingEnabled)
                )
            }.getOrDefault(d)
        }

        internal fun encodeStringSet(items: Collection<String>): String =
            JSONArray().apply { items.forEach { put(it) } }.toString()

        internal fun parseStringSet(json: String?): List<String> {
            if (json.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(json)
                List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
            }.getOrDefault(emptyList())
        }
    }
}
