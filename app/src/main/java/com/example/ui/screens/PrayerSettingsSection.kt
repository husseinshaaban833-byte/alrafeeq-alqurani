package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppSettings
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.MuezzinChoice
import com.example.data.model.PrayerCalculationMethod
import com.example.ui.QuranViewModel
import com.example.ui.components.SettingsDropdownRow
import com.example.ui.components.SettingsSectionCard
import com.example.ui.components.SettingsSwitchRow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText

@Composable
fun PrayerAndQiblaSettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val context = LocalContext.current
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    var showCityPicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            viewModel.setPrayerNotificationsEnabled(false)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.refreshGpsLocationNow(showFeedback = true)
        }
    }

    fun requestGpsOrFetch() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.refreshGpsLocationNow(showFeedback = true)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    fun requestNotificationPermIfNeeded(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        onGranted()
    }

    if (showCityPicker) {
        CityPickerBottomSheet(
            selectedCity = selectedCity,
            onDismiss = { showCityPicker = false },
            onSelectCity = { city ->
                showCityPicker = false
                viewModel.selectCity(city)
            }
        )
    }

    SettingsSectionCard(
        title = "٦. مواقيت الصلاة والقبلة",
        subtitle = "${selectedCity.formattedDisplay()} • ${settings.prayerCalculationMethod.arabicLabel}",
        icon = Icons.Filled.Mosque,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        testTag = "section_prayer_qibla_settings"
    ) {
        // Location Card & GPS / City Picker Buttons
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "📍 الموقع النشط: ${prayerTimes.displayLocation()}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { requestGpsOrFetch() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_prayer_gps_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تحديث GPS")
                    }
                    OutlinedButton(
                        onClick = { showCityPicker = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_prayer_city_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("اختيار المدينة")
                    }
                }
            }
        }

        // Astronomical Calculation Method & Asr Madhab & Muezzin Dropdowns
        SettingsDropdownRow(
            title = "طريقة الحساب",
            subtitle = "اختر الهيئة الفلكية المعتمدة لبلدك",
            selectedLabel = settings.prayerCalculationMethod.arabicLabel,
            options = PrayerCalculationMethod.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setPrayerCalculationMethod,
            testTag = "setting_prayer_calc_method"
        )

        SettingsDropdownRow(
            title = "المذهب في العصر",
            selectedLabel = settings.asrMadhab.arabicLabel,
            options = AsrMadhabChoice.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setAsrMadhab,
            testTag = "setting_asr_madhab"
        )

        SettingsDropdownRow(
            title = "المؤذن",
            subtitle = settings.muezzin.subtitle,
            selectedLabel = settings.muezzin.arabicLabel,
            options = MuezzinChoice.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setMuezzin,
            testTag = "setting_muezzin"
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        // 7 Feature Switches
        SettingsSwitchRow(
            title = "تفعيل الأذان",
            subtitle = "تشغيل صوت الأذان وتنبيهات دخول وقت الصلاة",
            checked = settings.athanEnabled,
            onCheckedChange = viewModel::setAthanEnabled,
            testTag = "setting_athan_enabled"
        )

        SettingsSwitchRow(
            title = "تفعيل الإشعارات",
            subtitle = "تنبيهات قبل الصلاة بـ 15 و 10 و 5 دقائق وأذكار ما بعد الصلاة",
            checked = settings.prayerNotificationsEnabled,
            onCheckedChange = { enabled ->
                if (enabled) requestNotificationPermIfNeeded { viewModel.setPrayerNotificationsEnabled(true) }
                else viewModel.setPrayerNotificationsEnabled(false)
            },
            testTag = "setting_prayer_notif_main"
        )

        SettingsSwitchRow(
            title = "تحديث الموقع تلقائياً",
            subtitle = "ضبط المواقيت والقبلة تلقائياً عند السفر لمسافة تتجاوز 5 كم",
            checked = settings.autoUpdateLocation,
            onCheckedChange = viewModel::setAutoUpdateLocation,
            testTag = "setting_auto_update_location"
        )

        SettingsSwitchRow(
            title = "تشغيل الاهتزاز",
            subtitle = "اهتزاز لطيف عند تطابق اتجاه القبلة وإشعارات الصلاة",
            checked = settings.prayerVibrationEnabled,
            onCheckedChange = viewModel::setPrayerVibrationEnabled,
            testTag = "setting_prayer_vibration"
        )

        SettingsSwitchRow(
            title = "إظهار العد التنازلي",
            subtitle = "عرض الوقت المتبقي بالثواني للصلاة القادمة",
            checked = settings.showPrayerCountdown,
            onCheckedChange = viewModel::setShowPrayerCountdown,
            testTag = "setting_show_prayer_countdown"
        )

        SettingsSwitchRow(
            title = "التصحيح التلقائي للبوصلة",
            subtitle = "حساب الانحراف المغناطيسي تلقائياً للحصول على الشمال الحقيقي",
            checked = settings.autoCompassCorrection,
            onCheckedChange = viewModel::setAutoCompassCorrection,
            testTag = "setting_auto_compass_correction"
        )

        SettingsSwitchRow(
            title = "عرض التاريخ الهجري",
            subtitle = "إظهار التاريخ الهجري بجانب الميلادي في بطاقة المواقيت",
            checked = settings.showHijriDate,
            onCheckedChange = viewModel::setShowHijriDate,
            testTag = "setting_show_hijri_date"
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        // Per-Prayer Manual Offsets (± دقيقة)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التعديل اليدوي للصلوات (± دقيقة)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { viewModel.resetPrayerMinuteOffsets() }) {
                    Text("تصفير الكل")
                }
            }

            listOf(
                Triple("fajr", "الفجر", settings.fajrOffsetMin),
                Triple("dhuhr", "الظهر", settings.dhuhrOffsetMin),
                Triple("asr", "العصر", settings.asrOffsetMin),
                Triple("maghrib", "المغرب", settings.maghribOffsetMin),
                Triple("isha", "العشاء", settings.ishaOffsetMin)
            ).forEach { (id, label, offset) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setPrayerMinuteOffset(id, offset - 1) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص $label")
                        }
                        Text(
                            text = if (offset > 0) "+$offset د" else "$offset د",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(54.dp)
                        )
                        IconButton(
                            onClick = { viewModel.setPrayerMinuteOffset(id, offset + 1) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة $label")
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                requestNotificationPermIfNeeded {
                    viewModel.sendTestSmartPrayerNotification()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("test_smart_prayer_notif_btn"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AntiqueGold,
                contentColor = DarkGoldText
            )
        ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("معاينة الإشعار الذكي للصلاة", fontWeight = FontWeight.Bold)
        }
    }
}
