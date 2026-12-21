package com.example.muezzin.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.muezzin.AudioCoordinationSettings
import com.example.muezzin.IqamahSoundType
import com.example.muezzin.MuezzinExtraState
import com.example.muezzin.MuezzinSmartScheduler
import com.example.muezzin.MuezzinUiState
import com.example.muezzin.PrayerAlertMode
import com.example.muezzin.PrayerId
import com.example.muezzin.SmartReminderSettings
import com.example.ui.theme.AntiqueGold
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuezzinRemindersTab(
    state: MuezzinUiState,
    extra: MuezzinExtraState,
    onRequestNotificationPermission: () -> Unit,
    onUpdateReminders: ((SmartReminderSettings) -> SmartReminderSettings) -> Unit,
    onSetIqamahMinutes: (PrayerId, Int) -> Unit,
    onSetIqamahEnabled: (PrayerId, Boolean) -> Unit,
    onStartManualIqamah: (PrayerId) -> Unit,
    onSetPrayerAlertMode: (PrayerId, PrayerAlertMode) -> Unit,
    onUpdateAudioCoordination: ((AudioCoordinationSettings) -> AudioCoordinationSettings) -> Unit
) {
    val context = LocalContext.current
    val r = state.preferences.reminders
    val notifGranted = MuezzinSmartScheduler.hasNotificationPermission(context)
    val exactAlarmGranted = MuezzinSmartScheduler.canScheduleExactAlarms(context)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Permissions Health Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حالة صلاحيات التنبيهات في النظام", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                PermissionRow(
                    title = "إشعارات الصلاة والأذان",
                    granted = notifGranted,
                    actionLabel = "تفعيل",
                    onAction = onRequestNotificationPermission
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PermissionRow(
                        title = "المنبّهات الدقيقة (Exact Alarms)",
                        granted = exactAlarmGranted,
                        actionLabel = "فتح الإعدادات",
                        onAction = {
                            runCatching {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                    if (!exactAlarmGranted) {
                        Text(
                            text = "بدون هذه الصلاحية يعمل التطبيق تلقائيًا بجدولة مرنة (setAndAllowWhileIdle) لتجنب توقف التنبيهات.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quran & Radio Audio Coordination
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("التكامل مع تلاوة القرآن والإذاعة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                ToggleRow(
                    title = "إيقاف التلاوة مؤقتًا عند بدء الأذان",
                    subtitle = "يحافظ على موضع الآية دون فقدان مكان القراءة أو الاستماع",
                    checked = extra.audioCoordination.pauseQuranOnAdhan,
                    testTag = "muezzin_pause_quran_switch",
                    onCheckedChange = { onUpdateAudioCoordination { cur -> cur.copy(pauseQuranOnAdhan = it) } }
                )
                ToggleRow(
                    title = "استئناف التلاوة تلقائيًا بعد انتهاء الأذان",
                    subtitle = "خيار اختياري يعيد تشغيل التلاوة من نفس الموضع",
                    checked = extra.audioCoordination.autoResumeQuranAfterAdhan,
                    testTag = "muezzin_resume_quran_switch",
                    onCheckedChange = { onUpdateAudioCoordination { cur -> cur.copy(autoResumeQuranAfterAdhan = it) } }
                )
                ToggleRow(
                    title = "إيقاف الإذاعة المباشرة أثناء الأذان",
                    subtitle = "يمنع تداخل صوت البث المباشر مع الأذان",
                    checked = extra.audioCoordination.pauseRadioOnAdhan,
                    testTag = "muezzin_pause_radio_switch",
                    onCheckedChange = { onUpdateAudioCoordination { cur -> cur.copy(pauseRadioOnAdhan = it) } }
                )
            }
        }

        // Pre-prayer reminder offsets
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToggleRow(
                    title = "تنبيه ما قبل الصلاة",
                    subtitle = "إشعار تذكيري قبل دخول الوقت",
                    checked = r.prePrayerEnabled,
                    testTag = "muezzin_pre_prayer_switch",
                    onCheckedChange = { onUpdateReminders { cur -> cur.copy(prePrayerEnabled = it) } }
                )
                if (r.prePrayerEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { mins ->
                            FilterChip(
                                selected = r.prePrayerMinutes == mins,
                                onClick = { onUpdateReminders { cur -> cur.copy(prePrayerMinutes = mins) } },
                                label = { Text("${ArabicTextUtils.toArabicDigits(mins)} دقيقة") }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تخصيص دقيق:", style = MaterialTheme.typography.bodySmall)
                        IconButton(
                            onClick = { onUpdateReminders { cur -> cur.copy(prePrayerMinutes = (cur.prePrayerMinutes - 1).coerceIn(1, 60)) } },
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Filled.Remove, contentDescription = "تقليل الدقائق") }
                        Text("${ArabicTextUtils.toArabicDigits(r.prePrayerMinutes)} د", fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = { onUpdateReminders { cur -> cur.copy(prePrayerMinutes = (cur.prePrayerMinutes + 1).coerceIn(1, 60)) } },
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Filled.Add, contentDescription = "زيادة الدقائق") }
                    }
                }
            }
        }

        // Per-prayer alert styles
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("أسلوب التنبيه لكل صلاة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                PrayerId.obligatoryPrayers.forEach { prayer ->
                    PerPrayerAlertModeRow(
                        prayerId = prayer,
                        selectedMode = extra.alertModeFor(prayer),
                        onSelect = { onSetPrayerAlertMode(prayer, it) }
                    )
                }
            }
        }

        // Iqamah Configuration
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("نظام الإقامة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(
                    text = "تنبيه: المُدد الافتراضية (الفجر ٢٠، الظهر ١٥، العصر ١٥، المغرب ١٠، العشاء ١٥ دقيقة) قابلة للتخصيص ولا تمثل جدول مسجد رسمي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ToggleRow(
                    title = "تفعيل تنبيهات الإقامة",
                    subtitle = "تنبيه قبل الإقامة وعند حلول وقتها",
                    checked = r.iqamahAlertsEnabled,
                    testTag = "muezzin_iqamah_master_switch",
                    onCheckedChange = { onUpdateReminders { cur -> cur.copy(iqamahAlertsEnabled = it) } }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IqamahSoundType.entries.forEach { sound ->
                        FilterChip(
                            selected = r.iqamahSoundType == sound,
                            onClick = { onUpdateReminders { cur -> cur.copy(iqamahSoundType = sound) } },
                            label = { Text(sound.arabicLabel) }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                PrayerId.obligatoryPrayers.forEach { prayer ->
                    val cfg = state.preferences.configFor(prayer)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prayer.arabicName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            Text("قبل الإقامة بـ ${ArabicTextUtils.toArabicDigits(cfg.preIqamahAlertMinutes)} د", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetIqamahMinutes(prayer, cfg.iqamahMinutesAfterAdhan - 1) },
                                modifier = Modifier.size(48.dp)
                            ) { Icon(Icons.Filled.Remove, contentDescription = "إنقاص مدة الإقامة") }
                            Text("${ArabicTextUtils.toArabicDigits(cfg.iqamahMinutesAfterAdhan)} د", fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = { onSetIqamahMinutes(prayer, cfg.iqamahMinutesAfterAdhan + 1) },
                                modifier = Modifier.size(48.dp)
                            ) { Icon(Icons.Filled.Add, contentDescription = "زيادة مدة الإقامة") }
                            IconButton(
                                onClick = { onStartManualIqamah(prayer) },
                                modifier = Modifier.size(48.dp)
                            ) { Icon(Icons.Filled.Timer, contentDescription = "بدء عدّاد الإقامة يدويًا", tint = AntiqueGold) }
                            Switch(
                                checked = cfg.iqamahAlertEnabled,
                                onCheckedChange = { onSetIqamahEnabled(prayer, it) }
                            )
                        }
                    }
                }
            }
        }

        // Islamic Daily & Weekly Smart Reminders
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("التذكيرات الإسلامية الذكية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                ToggleRow("أذكار الصباح", "بعد الفجر بـ ${ArabicTextUtils.toArabicDigits(r.morningAdhkarMinutesAfterFajr)} دقيقة", r.morningAdhkarEnabled, "rem_morning") {
                    onUpdateReminders { cur -> cur.copy(morningAdhkarEnabled = it) }
                }
                ToggleRow("أذكار المساء", "بعد العصر بـ ${ArabicTextUtils.toArabicDigits(r.eveningAdhkarMinutesAfterAsr)} دقيقة", r.eveningAdhkarEnabled, "rem_evening") {
                    onUpdateReminders { cur -> cur.copy(eveningAdhkarEnabled = it) }
                }
                ToggleRow("أذكار النوم", "يوميًا الساعة ${String.format("%02d:%02d", r.sleepAdhkarHour, r.sleepAdhkarMinute)}", r.sleepAdhkarEnabled, "rem_sleep") {
                    onUpdateReminders { cur -> cur.copy(sleepAdhkarEnabled = it) }
                }
                ToggleRow("صلاة الضحى", "بعد الشروق بـ ${ArabicTextUtils.toArabicDigits(r.duhaMinutesAfterSunrise)} دقيقة", r.duhaEnabled, "rem_duha") {
                    onUpdateReminders { cur -> cur.copy(duhaEnabled = it) }
                }
                ToggleRow("قيام الليل والثلث الأخير", "تذكير اختياري قبل الفجر بساعتين", r.qiyamEnabled, "rem_qiyam") {
                    onUpdateReminders { cur -> cur.copy(qiyamEnabled = it) }
                }
                ToggleRow("يوم الجمعة وسورة الكهف", "صباح كل جمعة قبل الظهر", r.fridayReminderEnabled, "rem_friday") {
                    onUpdateReminders { cur -> cur.copy(fridayReminderEnabled = it) }
                }
                ToggleRow("صيام الإثنين والخميس", "تذكير قبل الفجر في يومي الإثنين والخميس", r.mondayThursdayFastingEnabled, "rem_mon_thu") {
                    onUpdateReminders { cur -> cur.copy(mondayThursdayFastingEnabled = it) }
                }
                ToggleRow("صيام الأيام البيض", "تذكير أيام ١٣ و١٤ و١٥ من كل شهر هجري", r.whiteDaysFastingEnabled, "rem_white_days") {
                    onUpdateReminders { cur -> cur.copy(whiteDaysFastingEnabled = it) }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(title: String, granted: Boolean, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else AntiqueGold
            )
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(if (granted) "مُفعّلة" else "غير مُفعّلة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!granted) {
            TextButton(onClick = onAction, modifier = Modifier.height(48.dp)) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PerPrayerAlertModeRow(
    prayerId: PrayerId,
    selectedMode: PrayerAlertMode,
    onSelect: (PrayerAlertMode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(prayerId.arabicName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Column {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(selectedMode.arabicLabel)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                PrayerAlertMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.arabicLabel) },
                        onClick = {
                            expanded = false
                            onSelect(mode)
                        }
                    )
                }
            }
        }
    }
}
