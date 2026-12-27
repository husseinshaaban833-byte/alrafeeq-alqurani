package com.example.virtues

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
import com.example.notifications.PrayerAlarmReceiver
import java.util.Calendar

class VirtueReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "تذكير بفضائل القرآن الكريم"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "حافظ على وردك القرآني اليومي"
        val virtueId = intent.getStringExtra(EXTRA_VIRTUE_ID).orEmpty()
        val notificationId = intent.getIntExtra(EXTRA_NOTIF_ID, 7101)

        VirtueReminderScheduler.showReminderNotification(
            context = context,
            notificationId = notificationId,
            title = title,
            body = body,
            virtueId = virtueId
        )
    }

    companion object {
        const val EXTRA_TITLE = "virtue_extra_title"
        const val EXTRA_BODY = "virtue_extra_body"
        const val EXTRA_VIRTUE_ID = "virtue_extra_id"
        const val EXTRA_NOTIF_ID = "virtue_extra_notif_id"
    }
}

object VirtueReminderScheduler {

    const val CHANNEL_ID = "virtues_reminder_channel_v1"
    const val TARGET_VIRTUES_SCREEN = "target_virtues_screen"
    const val EXTRA_TARGET_VIRTUE_ID = "extra_target_virtue_id"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكيرات فضائل القرآن والأوراد",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات التذكير بالأوراد القرآنية وفضائل السور والآيات"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(context: Context, reminder: VirtueReminderItem) {
        cancelReminder(context, reminder.id)
        if (!reminder.enabled) return

        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAtMillis = computeNextTriggerMillis(reminder)
        val requestCode = requestCodeFor(reminder.id)

        val intent = Intent(context, VirtueReminderReceiver::class.java).apply {
            putExtra(VirtueReminderReceiver.EXTRA_TITLE, "📖 تذكير: ${reminder.virtueTitle}")
            putExtra(VirtueReminderReceiver.EXTRA_BODY, "موعد وردك (${reminder.schedule.label}) — اضغط لفتح الفضيلة وقراءة السورة")
            putExtra(VirtueReminderReceiver.EXTRA_VIRTUE_ID, reminder.virtueId)
            putExtra(VirtueReminderReceiver.EXTRA_NOTIF_ID, requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val intervalMillis = when (reminder.schedule) {
            VirtueReminderSchedule.WEEKLY, VirtueReminderSchedule.JUMUAH_NIGHT -> AlarmManager.INTERVAL_DAY * 7
            else -> AlarmManager.INTERVAL_DAY
        }

        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                intervalMillis,
                pending
            )
        }
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VirtueReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCodeFor(reminderId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    internal fun showReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        virtueId: String
    ) {
        ensureNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(PrayerAlarmReceiver.EXTRA_TARGET_SCREEN, TARGET_VIRTUES_SCREEN)
            putExtra(EXTRA_TARGET_VIRTUE_ID, virtueId)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun computeNextTriggerMillis(reminder: VirtueReminderItem, nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, reminder.hour.coerceIn(0, 23))
            set(Calendar.MINUTE, reminder.minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (reminder.schedule) {
            VirtueReminderSchedule.JUMUAH_NIGHT -> {
                while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.THURSDAY || cal.timeInMillis <= nowMillis) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            VirtueReminderSchedule.WEEKLY -> {
                while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || cal.timeInMillis <= nowMillis) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            else -> {
                if (cal.timeInMillis <= nowMillis) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
        return cal.timeInMillis
    }

    private fun requestCodeFor(id: String): Int = 62000 + (id.hashCode() and 0x1FFF)
}
