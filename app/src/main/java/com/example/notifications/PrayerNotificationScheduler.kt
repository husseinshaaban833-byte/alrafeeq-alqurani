package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.husseinshaaban.rafiqquran.R
import com.example.data.model.AppSettings
import com.example.data.model.CityLocation
import com.example.data.model.MuezzinChoice
import com.example.util.PrayerTimesCalculator
import java.util.Calendar

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIF_ID, 2001)
        val openTarget = intent.getStringExtra(EXTRA_TARGET_SCREEN) ?: TARGET_PRAYER
        val vibrate = intent.getBooleanExtra(EXTRA_VIBRATE, true)
        val playAthanSound = intent.getBooleanExtra(EXTRA_PLAY_SOUND, true)

        PrayerNotificationScheduler.showSmartNotification(
            context = context,
            notificationId = notificationId,
            title = title,
            body = body,
            openTarget = openTarget,
            vibrate = vibrate,
            playAthanSound = playAthanSound
        )
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_TARGET_SCREEN = "extra_target_screen"
        const val EXTRA_VIBRATE = "extra_vibrate"
        const val EXTRA_PLAY_SOUND = "extra_play_sound"
        const val TARGET_PRAYER = "target_prayer"
        const val TARGET_ADHKAR = "target_adhkar"
    }
}

object PrayerNotificationScheduler {

    private const val CHANNEL_ATHAN_ID = "prayer_athan_channel_v2"
    private const val CHANNEL_REMINDER_ID = "prayer_reminder_channel_v2"
    private const val TOTAL_ALARM_SLOTS = 40

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        if (nm.getNotificationChannel(CHANNEL_ATHAN_ID) == null) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val athanChannel = NotificationChannel(
                CHANNEL_ATHAN_ID,
                "مواقيت الصلاة والأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات دخول وقت الصلاة والأذان الذكي"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 280, 140, 280)
                setSound(soundUri, android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .build())
            }
            nm.createNotificationChannel(athanChannel)
        }

        if (nm.getNotificationChannel(CHANNEL_REMINDER_ID) == null) {
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                "تذكيرات ما قبل وما بعد الصلاة",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تنبيهات قبل الصلاة بـ 15 و 10 و 5 دقائق وأذكار ما بعد الصلاة"
                enableVibration(true)
            }
            nm.createNotificationChannel(reminderChannel)
        }
    }

    fun rescheduleAll(
        context: Context,
        city: CityLocation,
        settings: AppSettings
    ) {
        cancelAllPrayerAlarms(context)
        if (!settings.prayerNotificationsEnabled) return

        ensureNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val nowCal = Calendar.getInstance()
        val nowMillis = nowCal.timeInMillis
        var slotIndex = 0

        // Schedule for today and tomorrow
        for (dayOffset in 0..1) {
            val targetCal = (nowCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, dayOffset)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val result = PrayerTimesCalculator.calculate(city, settings, targetCal)
            val majorPrayers = result.prayers.filter { it.isMajorPrayer }

            majorPrayers.forEach { prayer ->
                val prayerMillis = (targetCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, prayer.totalMinutes / 60)
                    set(Calendar.MINUTE, prayer.totalMinutes % 60)
                }.timeInMillis

                // 15, 10, 5 minutes before prayer
                val preMinutes = listOf(15, 10, 5)
                preMinutes.forEach { minsBefore ->
                    val triggerAt = prayerMillis - minsBefore * 60_000L
                    if (triggerAt > nowMillis + 5_000L && slotIndex < TOTAL_ALARM_SLOTS) {
                        val unitLabel = if (minsBefore == 15) "دقيقة" else "دقائق"
                        val body = "🔔 متبقي $minsBefore $unitLabel على صلاة ${prayer.nameArabic}"
                        scheduleSingleAlarm(
                            context = context,
                            alarmManager = alarmManager,
                            slot = slotIndex++,
                            triggerAtMillis = triggerAt,
                            title = "اقتراب صلاة ${prayer.nameArabic}",
                            body = body,
                            target = PrayerAlarmReceiver.TARGET_PRAYER,
                            vibrate = settings.prayerVibrationEnabled,
                            playSound = true
                        )
                    }
                }

                // At prayer time
                if (prayerMillis > nowMillis + 5_000L && slotIndex < TOTAL_ALARM_SLOTS) {
                    val body = if (settings.athanEnabled) {
                        "🕌 حان الآن موعد صلاة ${prayer.nameArabic} • بصوت ${settings.muezzin.arabicLabel}"
                    } else {
                        "🕌 حان الآن موعد صلاة ${prayer.nameArabic}"
                    }
                    scheduleSingleAlarm(
                        context = context,
                        alarmManager = alarmManager,
                        slot = slotIndex++,
                        triggerAtMillis = prayerMillis,
                        title = "حان وقت صلاة ${prayer.nameArabic}",
                        body = body,
                        target = PrayerAlarmReceiver.TARGET_PRAYER,
                        vibrate = settings.prayerVibrationEnabled,
                        playSound = settings.athanEnabled
                    )
                }

                // 20 minutes after prayer -> Post-prayer Adhkar reminder
                val afterPrayerMillis = prayerMillis + 20 * 60_000L
                if (afterPrayerMillis > nowMillis + 5_000L && slotIndex < TOTAL_ALARM_SLOTS) {
                    scheduleSingleAlarm(
                        context = context,
                        alarmManager = alarmManager,
                        slot = slotIndex++,
                        triggerAtMillis = afterPrayerMillis,
                        title = "أذكار ما بعد صلاة ${prayer.nameArabic}",
                        body = "🌿 لا تنس أذكار ما بعد الصلاة",
                        target = PrayerAlarmReceiver.TARGET_ADHKAR,
                        vibrate = false,
                        playSound = false
                    )
                }
            }
        }
    }

    fun cancelAllPrayerAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (slot in 0 until TOTAL_ALARM_SLOTS) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                BASE_REQUEST_CODE + slot,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    fun sendPreviewSmartNotification(
        context: Context,
        prayerName: String,
        muezzin: MuezzinChoice,
        vibrate: Boolean,
        athanEnabled: Boolean
    ) {
        ensureNotificationChannels(context)
        val body = if (athanEnabled) {
            "🕌 حان الآن موعد صلاة $prayerName (${muezzin.arabicLabel}) • 🔔 وتنبيهات قبلها بـ 15 و 10 و 5 دقائق"
        } else {
            "🕌 حان الآن موعد صلاة $prayerName"
        }
        showSmartNotification(
            context = context,
            notificationId = 9901,
            title = "معاينة إشعارات الصلاة الذكية",
            body = body,
            openTarget = PrayerAlarmReceiver.TARGET_PRAYER,
            vibrate = vibrate,
            playAthanSound = athanEnabled
        )
    }

    internal fun showSmartNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        openTarget: String,
        vibrate: Boolean,
        playAthanSound: Boolean
    ) {
        ensureNotificationChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(PrayerAlarmReceiver.EXTRA_TARGET_SCREEN, openTarget)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (playAthanSound) CHANNEL_ATHAN_ID else CHANNEL_REMINDER_ID
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (playAthanSound) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)

        if (!vibrate) {
            builder.setVibrate(longArrayOf(0L))
        }
        if (!playAthanSound) {
            builder.setSilent(true)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        slot: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        target: String,
        vibrate: Boolean,
        playSound: Boolean
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_TITLE, title)
            putExtra(PrayerAlarmReceiver.EXTRA_BODY, body)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIF_ID, 3000 + slot)
            putExtra(PrayerAlarmReceiver.EXTRA_TARGET_SCREEN, target)
            putExtra(PrayerAlarmReceiver.EXTRA_VIBRATE, vibrate)
            putExtra(PrayerAlarmReceiver.EXTRA_PLAY_SOUND, playSound)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            BASE_REQUEST_CODE + slot,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    private const val BASE_REQUEST_CODE = 54000
}
