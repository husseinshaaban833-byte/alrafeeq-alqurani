package com.example.muezzin

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.husseinshaaban.rafiqquran.R
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.data.model.CityLocation
import com.example.util.PrayerMinuteOffsets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class MuezzinAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handleAlarm(context.applicationContext, intent)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleAlarm(context: Context, intent: Intent) {
        val eventType = intent.getStringExtra(EXTRA_EVENT_TYPE) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 42001)
        val openTarget = intent.getStringExtra(EXTRA_TARGET_SCREEN) ?: MuezzinSmartScheduler.TARGET_MUEZZIN

        when (eventType) {
            EVENT_ADHAN -> {
                val prayerId = PrayerId.fromKey(intent.getStringExtra(EXTRA_PRAYER_KEY)) ?: return
                val dedupKey = intent.getStringExtra(EXTRA_DEDUP_KEY).orEmpty()
                val city = intent.getStringExtra(EXTRA_CITY).orEmpty()
                val timeFormatted = intent.getStringExtra(EXTRA_TIME_FORMATTED).orEmpty()

                val repo = MuezzinPreferencesRepository(context)
                val bundle = repo.getSnapshot()

                // Deduplicate strictly across restarts / reschedules / duplicate broadcasts
                if (dedupKey.isNotBlank()) {
                    val claimedInMemory = MuezzinAdhanPlayer.claimInMemoryTrigger(dedupKey)
                    val claimedInStore = repo.markAdhanTriggeredIfNew(dedupKey)
                    if (!claimedInMemory || !claimedInStore) return
                }

                val prayerCfg = bundle.preferences.configFor(prayerId)
                if (!prayerCfg.adhanEnabled) return

                val alertMode = bundle.extra.alertModeFor(prayerId)
                when (alertMode) {
                    PrayerAlertMode.SILENT_NOTIFICATION -> {
                        MuezzinSmartScheduler.postNotification(
                            context, notifId, title, body, openTarget, vibrate = false, silent = true, highPriority = false
                        )
                    }
                    PrayerAlertMode.VIBRATE_ONLY -> {
                        MuezzinSmartScheduler.postNotification(
                            context, notifId, title, body, openTarget, vibrate = true, silent = true, highPriority = true
                        )
                    }
                    PrayerAlertMode.SHORT_CHIME -> {
                        MuezzinSmartScheduler.postNotification(
                            context, notifId, title, body, openTarget, vibrate = true, silent = false, highPriority = true
                        )
                        MuezzinAdhanPlayer.playShortChime(context, bundle.preferences.adhanVolumeFraction)
                    }
                    PrayerAlertMode.FULL_ADHAN -> {
                        val effectiveMuezzin = bundle.preferences.effectiveMuezzinId(prayerId)
                        val serviceIntent = Intent(context, MuezzinAdhanService::class.java).apply {
                            action = MuezzinAdhanService.ACTION_START_ADHAN
                            putExtra(MuezzinAdhanService.EXTRA_PRAYER_KEY, prayerId.key)
                            putExtra(MuezzinAdhanService.EXTRA_CITY, city)
                            putExtra(MuezzinAdhanService.EXTRA_MUEZZIN_ID, effectiveMuezzin)
                            putExtra(MuezzinAdhanService.EXTRA_TIME_FORMATTED, timeFormatted)
                            putExtra(MuezzinAdhanService.EXTRA_VOLUME, bundle.preferences.adhanVolumeFraction)
                            putExtra(MuezzinAdhanService.EXTRA_RESPECT_DND, bundle.preferences.respectSilentAndDnd)
                            putExtra(MuezzinAdhanService.EXTRA_SHOW_LOCK_SCREEN, bundle.preferences.showLockScreenNotification)
                            putExtra(MuezzinAdhanService.EXTRA_PAUSE_QURAN, bundle.extra.audioCoordination.pauseQuranOnAdhan)
                            putExtra(MuezzinAdhanService.EXTRA_PAUSE_RADIO, bundle.extra.audioCoordination.pauseRadioOnAdhan)
                            putExtra(MuezzinAdhanService.EXTRA_AUTO_RESUME, bundle.extra.audioCoordination.autoResumeQuranAfterAdhan)
                        }
                        MuezzinAdhanService.startSafely(context, serviceIntent)
                    }
                }
            }
            EVENT_IQAMAH -> {
                val repo = MuezzinPreferencesRepository(context)
                val bundle = repo.getSnapshot()
                val soundType = bundle.preferences.reminders.iqamahSoundType
                val silent = soundType == IqamahSoundType.SILENT_VIBRATE
                val vibrate = soundType == IqamahSoundType.SILENT_VIBRATE ||
                    soundType == IqamahSoundType.SOFT_CHIME ||
                    soundType == IqamahSoundType.MUEZZIN_SHORT
                MuezzinSmartScheduler.postNotification(
                    context, notifId, title, body, openTarget, vibrate = vibrate, silent = silent, highPriority = true
                )
                if (soundType == IqamahSoundType.SOFT_CHIME || soundType == IqamahSoundType.MUEZZIN_SHORT) {
                    MuezzinAdhanPlayer.playShortChime(context, bundle.preferences.adhanVolumeFraction * 0.9f)
                }
            }
            else -> {
                MuezzinSmartScheduler.postNotification(
                    context, notifId, title, body, openTarget, vibrate = true, silent = false, highPriority = false
                )
            }
        }
    }

    companion object {
        const val EXTRA_EVENT_TYPE = "extra_event_type"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_TARGET_SCREEN = "extra_target_screen"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_DEDUP_KEY = "extra_dedup_key"
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_TIME_FORMATTED = "extra_time_formatted"
        const val EVENT_ADHAN = "event_adhan"
        const val EVENT_IQAMAH = "event_iqamah"
        const val EVENT_REMINDER = "event_reminder"
    }
}

/** Reschedules all alarms after reboot, timezone change, system clock change, or app update. */
class MuezzinSystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appSettings = SettingsRepository(context.applicationContext).settingsFlow.first()
                val bundle = MuezzinPreferencesRepository(context.applicationContext).getSnapshot()
                val city = CityLocation(
                    nameArabic = appSettings.savedLocationName,
                    countryArabic = appSettings.savedCountryName,
                    latitude = appSettings.savedLatitude,
                    longitude = appSettings.savedLongitude,
                    timeZoneOffsetHours = 2.0,
                    timeZoneId = appSettings.savedTimeZoneId
                )
                MuezzinSmartScheduler.rescheduleAll(
                    context = context.applicationContext,
                    city = city,
                    appSettings = appSettings,
                    bundle = bundle
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}

object MuezzinSmartScheduler {

    const val TARGET_MUEZZIN = "target_muezzin"
    const val TARGET_ADHKAR = "target_adhkar"
    const val TARGET_DUAS = "target_duas"

    private const val CHANNEL_REMINDERS_ID = "smart_muezzin_reminders_v1"
    private const val CHANNEL_SILENT_ID = "smart_muezzin_silent_v1"
    private const val BASE_REQUEST_CODE = 62000
    private const val MAX_ALARM_SLOTS = 80

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(CHANNEL_REMINDERS_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REMINDERS_ID,
                    "تذكيرات المؤذن الذكي والإقامة",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تذكيرات ما قبل الصلاة والإقامة والأذكار والصيام والجمعة"
                    enableVibration(true)
                }
            )
        }
        if (nm.getNotificationChannel(CHANNEL_SILENT_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_SILENT_ID,
                    "إشعارات الصلاة الصامتة",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "إشعارات نصية هادئة بدون صوت"
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (slot in 0 until MAX_ALARM_SLOTS) {
            val intent = Intent(context, MuezzinAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                BASE_REQUEST_CODE + slot,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        }
    }

    fun rescheduleAll(
        context: Context,
        city: CityLocation,
        appSettings: AppSettings,
        bundle: FullMuezzinSettingsBundle
    ): Int {
        cancelAll(context)
        if (!appSettings.prayerNotificationsEnabled) return 0

        ensureChannels(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        val useExact = canScheduleExactAlarms(context)
        val nowMillis = System.currentTimeMillis()
        val tz = MuezzinPrayerEngine.resolveTimeZone(city)
        val reminders = bundle.preferences.reminders
        val offsets = PrayerMinuteOffsets.fromSettings(appSettings)
        var slotIndex = 0

        fun schedule(
            triggerAt: Long,
            eventType: String,
            title: String,
            body: String,
            target: String = TARGET_MUEZZIN,
            prayerId: PrayerId? = null,
            dedupKey: String? = null,
            timeFormatted: String? = null
        ) {
            if (triggerAt <= nowMillis + 5_000L || slotIndex >= MAX_ALARM_SLOTS) return
            val slot = slotIndex++
            val intent = Intent(context, MuezzinAlarmReceiver::class.java).apply {
                putExtra(MuezzinAlarmReceiver.EXTRA_EVENT_TYPE, eventType)
                putExtra(MuezzinAlarmReceiver.EXTRA_TITLE, title)
                putExtra(MuezzinAlarmReceiver.EXTRA_BODY, body)
                putExtra(MuezzinAlarmReceiver.EXTRA_NOTIF_ID, 43000 + slot)
                putExtra(MuezzinAlarmReceiver.EXTRA_TARGET_SCREEN, target)
                putExtra(MuezzinAlarmReceiver.EXTRA_CITY, city.formattedDisplay())
                prayerId?.let { putExtra(MuezzinAlarmReceiver.EXTRA_PRAYER_KEY, it.key) }
                dedupKey?.let { putExtra(MuezzinAlarmReceiver.EXTRA_DEDUP_KEY, it) }
                timeFormatted?.let { putExtra(MuezzinAlarmReceiver.EXTRA_TIME_FORMATTED, it) }
            }
            val pi = PendingIntent.getBroadcast(
                context,
                BASE_REQUEST_CODE + slot,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                if (useExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            }
        }

        // Schedule next 2 days for tight alarm accuracy without exhausting OS limits
        for (dayOffset in 0..1) {
            val dayCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_MONTH, dayOffset)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dateStamp = "${dayCal.get(Calendar.YEAR)}-${dayCal.get(Calendar.MONTH) + 1}-${dayCal.get(Calendar.DAY_OF_MONTH)}"
            val schedule = MuezzinPrayerEngine.buildDaySchedule(
                city = city,
                targetDateMillis = dayCal.timeInMillis,
                nowMillis = nowMillis,
                method = appSettings.prayerCalculationMethod,
                madhab = appSettings.asrMadhab,
                offsets = offsets,
                highLatRule = bundle.preferences.highLatitudeRule,
                hijriDayOffset = bundle.extra.hijri.dayOffset,
                hijriMode = bundle.extra.hijri.mode
            )

            fun millisForPrayer(pSlot: PrayerScheduleSlot): Long =
                (dayCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, pSlot.totalMinutes / 60)
                    set(Calendar.MINUTE, pSlot.totalMinutes % 60)
                }.timeInMillis

            val hijriParts = HijriCalendarEngine.toHijriParts(
                timeMillis = dayCal.timeInMillis,
                dayOffset = bundle.extra.hijri.dayOffset,
                mode = bundle.extra.hijri.mode,
                timeZoneId = tz.id
            )

            PrayerId.obligatoryPrayers.forEach { prayerId ->
                val pSlot = schedule.slot(prayerId)
                val prayerMillis = millisForPrayer(pSlot)
                val cfg = bundle.preferences.configFor(prayerId)
                val formatted = pSlot.formatted(bundle.preferences.timeFormatMode)

                // Pre-prayer reminder
                if (reminders.prePrayerEnabled && cfg.adhanEnabled) {
                    val preTrigger = prayerMillis - reminders.prePrayerMinutes * 60_000L
                    schedule(
                        triggerAt = preTrigger,
                        eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                        title = "اقتربت صلاة ${prayerId.arabicName}",
                        body = "متبقي ${reminders.prePrayerMinutes} دقيقة على أذان ${prayerId.arabicName} ($formatted)"
                    )
                }

                // Exact Adhan trigger (deduplicated per date + prayer)
                if (cfg.adhanEnabled && appSettings.athanEnabled) {
                    val dedupKey = "${dateStamp}_${prayerId.key}"
                    schedule(
                        triggerAt = prayerMillis,
                        eventType = MuezzinAlarmReceiver.EVENT_ADHAN,
                        title = "حان الآن موعد صلاة ${prayerId.arabicName}",
                        body = "${city.formattedDisplay()} • $formatted",
                        target = MuezzinAdhanService.TARGET_ADHAN_OVERLAY,
                        prayerId = prayerId,
                        dedupKey = dedupKey,
                        timeFormatted = formatted
                    )
                }

                // Pre-Iqamah alert
                if (reminders.iqamahAlertsEnabled && cfg.iqamahAlertEnabled && cfg.preIqamahAlertMinutes > 0) {
                    val iqamahMillis = prayerMillis + cfg.iqamahMinutesAfterAdhan * 60_000L
                    val preIqamahMillis = iqamahMillis - cfg.preIqamahAlertMinutes * 60_000L
                    schedule(
                        triggerAt = preIqamahMillis,
                        eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                        title = "اقتراب إقامة صلاة ${prayerId.arabicName}",
                        body = "متبقي ${cfg.preIqamahAlertMinutes} دقائق على الإقامة التقديرية"
                    )
                }

                // Iqamah alert
                if (reminders.iqamahAlertsEnabled && cfg.iqamahAlertEnabled) {
                    val iqamahMillis = prayerMillis + cfg.iqamahMinutesAfterAdhan * 60_000L
                    schedule(
                        triggerAt = iqamahMillis,
                        eventType = MuezzinAlarmReceiver.EVENT_IQAMAH,
                        title = "وقت إقامة صلاة ${prayerId.arabicName}",
                        body = "مضى ${cfg.iqamahMinutesAfterAdhan} دقيقة على الأذان (وقت افتراضي قابل للتخصيص)"
                    )
                }
            }

            // Morning Adhkar
            if (reminders.morningAdhkarEnabled) {
                val fajrMillis = millisForPrayer(schedule.slot(PrayerId.FAJR))
                schedule(
                    triggerAt = fajrMillis + reminders.morningAdhkarMinutesAfterFajr * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "أذكار الصباح",
                    body = "وقت أذكار الصباح — حافظ على وردك اليومي من حصن المسلم",
                    target = TARGET_ADHKAR
                )
            }

            // Evening Adhkar
            if (reminders.eveningAdhkarEnabled) {
                val asrMillis = millisForPrayer(schedule.slot(PrayerId.ASR))
                schedule(
                    triggerAt = asrMillis + reminders.eveningAdhkarMinutesAfterAsr * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "أذكار المساء",
                    body = "وقت أذكار المساء — طمأنينة لقلبك وحفظٌ لك بإذن الله",
                    target = TARGET_ADHKAR
                )
            }

            // Sleep Adhkar
            if (reminders.sleepAdhkarEnabled) {
                val sleepMillis = (dayCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, reminders.sleepAdhkarHour)
                    set(Calendar.MINUTE, reminders.sleepAdhkarMinute)
                }.timeInMillis
                schedule(
                    triggerAt = sleepMillis,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "أذكار النوم",
                    body = "لا تنس أذكار النوم وآية الكرسي قبل أن تنام",
                    target = TARGET_ADHKAR
                )
            }

            // Duha prayer reminder
            if (reminders.duhaEnabled) {
                val sunriseMillis = millisForPrayer(schedule.slot(PrayerId.SUNRISE))
                schedule(
                    triggerAt = sunriseMillis + reminders.duhaMinutesAfterSunrise * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "صلاة الضحى",
                    body = "دخل وقت صلاة الضحى — صلاة الأوابين"
                )
            }

            // Qiyam (last third of night — approximate 2 hours before Fajr if enabled)
            if (reminders.qiyamEnabled) {
                val fajrMillis = millisForPrayer(schedule.slot(PrayerId.FAJR))
                schedule(
                    triggerAt = fajrMillis - 120 * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "قيام الليل والثلث الأخير",
                    body = "أفضل وقت للدعاء والاستغفار وقيام الليل",
                    target = TARGET_DUAS
                )
            }

            // Friday & Surah Al-Kahf reminder
            if (reminders.fridayReminderEnabled && schedule.isFriday) {
                val dhuhrMillis = millisForPrayer(schedule.slot(PrayerId.DHUHR))
                schedule(
                    triggerAt = dhuhrMillis - 90 * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "جمعة مباركة • سورة الكهف",
                    body = "تذكير بقراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ"
                )
            }

            // Monday/Thursday & White Days fasting reminder (evening before or Fajr morning)
            if (reminders.mondayThursdayFastingEnabled && schedule.isMondayOrThursday) {
                val fajrMillis = millisForPrayer(schedule.slot(PrayerId.FAJR))
                schedule(
                    triggerAt = fajrMillis - 45 * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "تذكير صيام السنّة (الإثنين/الخميس)",
                    body = "يُستحب صيام اليوم — نية السحور والصيام قبل طلوع الفجر"
                )
            }

            if (reminders.whiteDaysFastingEnabled && schedule.isWhiteDay) {
                val fajrMillis = millisForPrayer(schedule.slot(PrayerId.FAJR))
                schedule(
                    triggerAt = fajrMillis - 45 * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "صيام الأيام البيض (${hijriParts.day} ${hijriParts.monthNameArabic})",
                    body = "اليوم من الأيام البيض (١٣، ١٤، ١٥) من الشهر الهجري"
                )
            }

            // Ramadan Suhoor reminder
            if ((bundle.extra.ramadan.forceRamadanMode || hijriParts.isRamadan) &&
                bundle.extra.ramadan.suhoorReminderEnabled
            ) {
                val fajrMillis = millisForPrayer(schedule.slot(PrayerId.FAJR))
                val suhoorBefore = bundle.extra.ramadan.suhoorMinutesBeforeFajr
                schedule(
                    triggerAt = fajrMillis - suhoorBefore * 60_000L,
                    eventType = MuezzinAlarmReceiver.EVENT_REMINDER,
                    title = "تذكير السحور (رمضان)",
                    body = "متبقي $suhoorBefore دقيقة على أذان الفجر — تسحّروا فإن في السحور بركة"
                )
            }
        }
        return slotIndex
    }

    fun postNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        openTarget: String,
        vibrate: Boolean,
        silent: Boolean,
        highPriority: Boolean
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_target_screen", openTarget)
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (silent) CHANNEL_SILENT_ID else CHANNEL_REMINDERS_ID
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (highPriority) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)

        if (!vibrate) builder.setVibrate(longArrayOf(0L))
        if (silent) builder.setSilent(true)

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }
}
