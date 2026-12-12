package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppSettings
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.PrayerTimesResult
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils
import kotlin.math.roundToInt

enum class PrayerQiblaTab(val label: String) {
    PRAYER_TIMES("مواقيت الصلاة"),
    QIBLA("اتجاه القبلة")
}

@Composable
fun PrayerTimesAndQiblaSection(
    viewModel: QuranViewModel,
    initialTab: PrayerQiblaTab = PrayerQiblaTab.PRAYER_TIMES,
    onOpenPrayerSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showCityPicker by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.refreshGpsLocationNow(showFeedback = true)
        }
    }

    fun requestOrRefreshGps() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.refreshGpsLocationNow(showFeedback = true)
        } else {
            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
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

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Top Segmented Switcher + GPS & Settings Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PrayerQiblaTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable { activeTab = tab }
                                .testTag("prayer_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (tab == PrayerQiblaTab.PRAYER_TIMES) Icons.Filled.Mosque else Icons.Filled.Explore,
                                    contentDescription = tab.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { requestOrRefreshGps() }
                    .testTag("prayer_gps_btn"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "تحديث الموقع GPS",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onOpenPrayerSettings() }
                    .testTag("prayer_open_settings_btn"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "إعدادات مواقيت الصلاة",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (activeTab == PrayerQiblaTab.PRAYER_TIMES) {
            PrayerTimesTabContent(
                prayerTimes = prayerTimes,
                settings = settings,
                onOpenCityPicker = { showCityPicker = true },
                onAdjustOffset = { prayerId, newOffset -> viewModel.setPrayerMinuteOffset(prayerId, newOffset) },
                onResetOffsets = { viewModel.resetPrayerMinuteOffsets() }
            )
        } else {
            QiblaCompassTabContent(
                prayerTimes = prayerTimes,
                settings = settings,
                onRequestLocation = { requestOrRefreshGps() },
                onOpenCityPicker = { showCityPicker = true }
            )
        }
    }
}

@Composable
private fun PrayerTimesTabContent(
    prayerTimes: PrayerTimesResult,
    settings: AppSettings,
    onOpenCityPicker: () -> Unit,
    onAdjustOffset: (prayerId: String, offsetMinutes: Int) -> Unit,
    onResetOffsets: () -> Unit
) {
    var expandManualOffsets by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Top Header Card: City - Country + Dates + Calculation Method (20dp rounded)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_location_header_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "🕌 مواقيت الصلاة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "📍 ${prayerTimes.displayLocation()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            append(prayerTimes.gregorianDateFormatted)
                            if (settings.showHijriDate && prayerTimes.hijriDate.isNotBlank()) {
                                append(" • ")
                                append(prayerTimes.hijriDate)
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = prayerTimes.calculationMethodLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedButton(
                    onClick = onOpenCityPicker,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prayer_change_city_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("المدينة")
                }
            }
        }

        // Next Prayer Hero Glassmorphic Card (20dp rounded)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_next_hero_card"),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(EmeraldGlow, EmeraldDeep, Color(0xFF09211C))
                        )
                    )
            ) {
                IslamicGeometricBackground(modifier = Modifier.matchParentSize(), lineAlpha = 0.06f)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "الصلاة التالية",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftGold
                            )
                            Text(
                                text = prayerTimes.nextPrayerName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = WarmIvoryText
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AntiqueGold,
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = prayerTimes.nextPrayerTimeFormatted12h,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DarkGoldText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (settings.showPrayerCountdown) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "متبقي: ${prayerTimes.nextPrayerCountdownHms}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits((prayerTimes.nextPrayerProgressFraction * 100f).roundToInt())}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmIvoryText.copy(alpha = 0.85f)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { prayerTimes.nextPrayerProgressFraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = AntiqueGold,
                            trackColor = Color.White.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Daily Prayers List Card (with current active prayer in Emerald Green)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_daily_list_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                prayerTimes.prayers.forEach { entry ->
                    val isCurrentActive = entry.nameArabic == prayerTimes.currentActivePrayerName
                    val isNext = entry.nameArabic == prayerTimes.nextPrayerName
                    PrayerRowCard(
                        entry = entry,
                        isCurrentActive = isCurrentActive,
                        isNext = isNext
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )

                // Expandable Manual Offset Adjustment (± دقيقة)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expandManualOffsets = !expandManualOffsets }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("prayer_manual_offset_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "تعديل الأوقات يدوياً (± دقيقة)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = if (expandManualOffsets) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = expandManualOffsets) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        prayerTimes.prayers.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${prayerEmoji(entry.id)} ${entry.nameArabic}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustOffset(entry.id, entry.manualOffsetMinutes - 1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص دقيقة")
                                    }
                                    Text(
                                        text = formatSignedMinutes(entry.manualOffsetMinutes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(58.dp)
                                    )
                                    IconButton(
                                        onClick = { onAdjustOffset(entry.id, entry.manualOffsetMinutes + 1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "زيادة دقيقة")
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = onResetOffsets,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("تصفير التعديلات اليدوية")
                        }
                    }
                }
            }
        }

        // Additional Astronomical & Night Worship Times Card (20dp rounded)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_sunnah_night_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "الأوقات الفلكية والسنن",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AstronomicalMiniBox("🌄 الشروق", prayerTimes.sunriseTime, Modifier.weight(1f))
                    AstronomicalMiniBox("☀️ الضحى", prayerTimes.duhaTime, Modifier.weight(1f))
                    AstronomicalMiniBox("🕛 الزوال", prayerTimes.zawalTime, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AstronomicalMiniBox("🌃 منتصف الليل", prayerTimes.islamicMidnightTime, Modifier.weight(1f))
                    AstronomicalMiniBox("🌌 الثلث الأخير", prayerTimes.lastThirdNightTime, Modifier.weight(1f))
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌙 وقت قيام الليل المبارك",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = prayerTimes.qiyamTimeWindow,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerRowCard(
    entry: PrayerTimeEntry,
    isCurrentActive: Boolean,
    isNext: Boolean
) {
    val activeEmerald = Color(0xFF10B981)
    val bgColor = when {
        isCurrentActive -> activeEmerald.copy(alpha = 0.16f)
        isNext -> AntiqueGold.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }
    val borderColor = when {
        isCurrentActive -> activeEmerald
        isNext -> AntiqueGold
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }
    val textColor = when {
        isCurrentActive -> activeEmerald
        isNext -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_row_${entry.id}"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrentActive || isNext) 1.4.dp else 0.7.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${prayerEmoji(entry.id)} ${entry.nameArabic}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isCurrentActive || isNext) FontWeight.Bold else FontWeight.Medium,
                    color = textColor
                )
                if (isCurrentActive) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = activeEmerald
                    ) {
                        Text(
                            text = "الحالية",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else if (isNext) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AntiqueGold
                    ) {
                        Text(
                            text = "القادمة",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkGoldText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (entry.manualOffsetMinutes != 0) {
                    Text(
                        text = formatSignedMinutes(entry.manualOffsetMinutes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = entry.timeFormatted12h,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun AstronomicalMiniBox(
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = time,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun prayerEmoji(id: String): String = when (id) {
    "fajr" -> "🌅"
    "sunrise" -> "🌄"
    "dhuhr" -> "☀️"
    "asr" -> "🕌"
    "maghrib" -> "🌇"
    "isha" -> "🌙"
    else -> "🕌"
}

private fun formatSignedMinutes(min: Int): String = when {
    min > 0 -> "+$min د"
    min < 0 -> "$min د"
    else -> "0 د"
}
