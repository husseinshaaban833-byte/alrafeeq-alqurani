package com.example.muezzin

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.husseinshaaban.rafiqquran.R

/**
 * Foreground mediaPlayback service used when playing active Adhan audio so the OS
 * keeps playback reliable and surfaces Stop / Open actions on the lock screen.
 */
class MuezzinAdhanService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ADHAN -> {
                MuezzinAdhanPlayer.stopAdhan()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_ADHAN -> {
                val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: PrayerId.FAJR.key
                val prayerId = PrayerId.fromKey(prayerKey) ?: PrayerId.FAJR
                val city = intent.getStringExtra(EXTRA_CITY).orEmpty()
                val muezzinId = intent.getStringExtra(EXTRA_MUEZZIN_ID) ?: MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID
                val timeFormatted = intent.getStringExtra(EXTRA_TIME_FORMATTED).orEmpty()
                val volume = intent.getFloatExtra(EXTRA_VOLUME, 0.85f)
                val respectDnd = intent.getBooleanExtra(EXTRA_RESPECT_DND, true)
                val showLockScreen = intent.getBooleanExtra(EXTRA_SHOW_LOCK_SCREEN, true)
                val pauseQuran = intent.getBooleanExtra(EXTRA_PAUSE_QURAN, true)
                val pauseRadio = intent.getBooleanExtra(EXTRA_PAUSE_RADIO, true)
                val autoResume = intent.getBooleanExtra(EXTRA_AUTO_RESUME, false)

                ensureChannel(this)
                val notification = buildNotification(this, prayerId, city, timeFormatted, showLockScreen)
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(
                            NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                        )
                    } else {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                }

                MuezzinAdhanPlayer.startAdhan(
                    context = applicationContext,
                    prayerId = prayerId,
                    cityDisplayName = city,
                    muezzinId = muezzinId,
                    timeFormatted = timeFormatted,
                    volumeFraction = volume,
                    respectSilentAndDnd = respectDnd,
                    isPreview = false,
                    pauseQuran = pauseQuran,
                    pauseRadio = pauseRadio,
                    autoResumeAfter = autoResume
                )
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        MuezzinAdhanPlayer.stopAdhan()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "smart_muezzin_playback_v1"
        const val NOTIFICATION_ID = 41001
        const val ACTION_START_ADHAN = "com.example.muezzin.ACTION_START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.muezzin.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"
        const val EXTRA_TIME_FORMATTED = "extra_time_formatted"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_RESPECT_DND = "extra_respect_dnd"
        const val EXTRA_SHOW_LOCK_SCREEN = "extra_show_lock_screen"
        const val EXTRA_PAUSE_QURAN = "extra_pause_quran"
        const val EXTRA_PAUSE_RADIO = "extra_pause_radio"
        const val EXTRA_AUTO_RESUME = "extra_auto_resume"
        const val TARGET_ADHAN_OVERLAY = "target_adhan_overlay"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تشغيل الأذان الذكي",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعار تشغيل الأذان مع أزرار الإيقاف وفتح شاشة الأذان"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null) // audio managed cleanly by MuezzinAdhanPlayer
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        fun buildNotification(
            context: Context,
            prayerId: PrayerId,
            city: String,
            timeFormatted: String,
            showLockScreen: Boolean
        ): Notification {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("extra_target_screen", TARGET_ADHAN_OVERLAY)
            }
            val openPending = PendingIntent.getActivity(
                context,
                41010,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val stopIntent = Intent(context, MuezzinAdhanService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
            val stopPending = PendingIntent.getService(
                context,
                41011,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = "حان الآن موعد صلاة ${prayerId.arabicName}"
            val subtitle = buildString {
                if (timeFormatted.isNotBlank()) append(timeFormatted)
                if (city.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(city)
                }
            }.ifBlank { "اضغط لفتح شاشة الأذان أو إيقاف الصوت" }

            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(
                    if (showLockScreen) NotificationCompat.VISIBILITY_PUBLIC
                    else NotificationCompat.VISIBILITY_PRIVATE
                )
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(openPending)
                .addAction(0, "إيقاف الأذان", stopPending)
                .addAction(0, "فتح الأذان", openPending)
                .build()
        }

        fun startSafely(context: Context, intent: Intent) {
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stopSafely(context: Context) {
            val stopIntent = Intent(context, MuezzinAdhanService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
            runCatching {
                context.stopService(stopIntent)
            }
        }
    }
}
