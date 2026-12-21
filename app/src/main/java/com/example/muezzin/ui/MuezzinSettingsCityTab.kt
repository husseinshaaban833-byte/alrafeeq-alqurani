package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.CityLocation
import com.example.data.model.PrayerCalculationMethod
import com.example.muezzin.HighLatitudeRule
import com.example.muezzin.HijriCalendarEngine
import com.example.muezzin.HijriCalendarMode
import com.example.muezzin.MuezzinAudioCatalog
import com.example.muezzin.MuezzinCitiesCatalog
import com.example.muezzin.MuezzinExtraState
import com.example.muezzin.MuezzinPrayerEngine
import com.example.muezzin.MuezzinUiState
import com.example.muezzin.PrayerId
import com.example.muezzin.TimeFormatMode
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuezzinSettingsCityTab(
    state: MuezzinUiState,
    extra: MuezzinExtraState,
    appSettings: AppSettings,
    downloadedBytes: Long,
    onRequestGpsLocation: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCountryFilter: (String?) -> Unit,
    onSelectGovernorateFilter: (String?) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onSelectAsrMadhab: (AsrMadhabChoice) -> Unit,
    onSelectHighLatitudeRule: (HighLatitudeRule) -> Unit,
    onSetPrayerMinuteOffset: (String, Int) -> Unit,
    onResetPrayerOffsets: () -> Unit,
    onSelectTimeFormat: (TimeFormatMode) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectHijriMode: (HijriCalendarMode) -> Unit,
    onSetHijriDayOffset: (Int) -> Unit,
    onDeleteAllAudio: () -> Unit,
    onResetMuezzinDefaults: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    val governorates = remember(state.selectedCountryFilter) {
        MuezzinCitiesCatalog.governoratesForCountry(state.selectedCountryFilter)
    }
    val filteredCities = remember(
        state.citySearchQuery,
        state.selectedCountryFilter,
        state.selectedGovernorateFilter
    ) {
        MuezzinCitiesCatalog.filterCities(
            query = state.citySearchQuery,
            country = state.selectedCountryFilter,
            governorate = state.selectedGovernorateFilter
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Current Location + TimeZone/DST Card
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الموقع الجغرافي والمنطقة الزمنية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الحالي: ${state.currentCity.formattedDisplay()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(28.dp)
                    )
                }

                state.tzInfo?.let { tz ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${tz.timeZoneId} • ${tz.offsetLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tz.dstSummaryArabic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Button(
                    onClick = onRequestGpsLocation,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = DarkGoldText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("muezzin_gps_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("تحديث الموقع تلقائيًا عبر GPS")
                }

                Text(
                    text = "يُستخدم الموقع محليًا فقط لحساب مواقيت الصلاة واتجاه القبلة، ولا يُرسل إلى أي خادم خارجي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // City Search & Country/Governorate Picker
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
                Text(
                    text = "اختيار المدينة يدويًا (${ArabicTextUtils.toArabicDigits(filteredCities.size)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.citySearchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("muezzin_city_search_input"),
                    singleLine = true,
                    placeholder = { Text("ابحث بالعربية أو الإنجليزية (مثل: القاهرة، London)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
                    trailingIcon = {
                        if (state.citySearchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                            }
                        }
                    }
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = state.selectedCountryFilter == null,
                        onClick = { onSelectCountryFilter(null) },
                        label = { Text("جميع الدول") },
                        modifier = Modifier.testTag("muezzin_country_all_chip")
                    )
                    MuezzinCitiesCatalog.countries.take(12).forEach { country ->
                        FilterChip(
                            selected = state.selectedCountryFilter == country,
                            onClick = {
                                onSelectCountryFilter(
                                    if (state.selectedCountryFilter == country) null else country
                                )
                            },
                            label = { Text(country) }
                        )
                    }
                }

                if (governorates.isNotEmpty()) {
                    Text(
                        text = "المحافظة / المنطقة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedGovernorateFilter == null,
                            onClick = { onSelectGovernorateFilter(null) },
                            label = { Text("الكل") }
                        )
                        governorates.forEach { gov ->
                            FilterChip(
                                selected = state.selectedGovernorateFilter == gov,
                                onClick = {
                                    onSelectGovernorateFilter(
                                        if (state.selectedGovernorateFilter == gov) null else gov
                                    )
                                },
                                label = { Text(gov) }
                            )
                        }
                    }
                }

                if (filteredCities.isEmpty()) {
                    Text(
                        text = "لا توجد مدن مطابقة لبحثك.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        filteredCities.take(18).forEach { entry ->
                            val isSelected = entry.cityArabic == state.currentCity.nameArabic &&
                                entry.countryArabic == state.currentCity.countryArabic
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectCity(entry.toCityLocation()) }
                                    .testTag("muezzin_city_${entry.cityArabic}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    AntiqueGold.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.2.dp else 0.7.dp,
                                    color = if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.cityArabic,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${entry.governorateArabic} • ${entry.countryArabic} (${entry.timeZoneId})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "المدينة الحالية",
                                            tint = AntiqueGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (filteredCities.size > 18) {
                            Text(
                                text = "اكتب اسم المدينة في خانة البحث لعرض باقي النتائج (${ArabicTextUtils.toArabicDigits(filteredCities.size - 18)} مدينة إضافية).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Calculation Methods (10 canonical methods)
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
                Text(
                    text = "طريقة حساب مواقيت الصلاة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                MuezzinPrayerEngine.primaryCalculationMethods.forEach { method ->
                    val selected = appSettings.prayerCalculationMethod == method ||
                        (appSettings.prayerCalculationMethod == PrayerCalculationMethod.MWL && method == PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE) ||
                        (appSettings.prayerCalculationMethod == PrayerCalculationMethod.NORTH_AMERICA && method == PrayerCalculationMethod.ISNA)
                    val paramsLabel = buildString {
                        append("الفجر ${method.fajrAngle}°")
                        append(" • ")
                        if (method.ishaIntervalMinutes != null) {
                            append("العشاء +${method.ishaIntervalMinutes} د")
                        } else {
                            append("العشاء ${method.ishaAngle ?: 17.5}°")
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCalculationMethod(method) }
                            .testTag("muezzin_method_${method.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) AntiqueGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            if (selected) 1.2.dp else 0.7.dp,
                            if (selected) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.arabicLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = paramsLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "الطريقة المختارة",
                                    tint = AntiqueGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Asr Madhab + High Latitude Rules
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
                Text(
                    text = "مذهب العصر وخطوط العرض العليا",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AsrMadhabChoice.entries.forEach { madhab ->
                        FilterChip(
                            selected = appSettings.asrMadhab == madhab,
                            onClick = { onSelectAsrMadhab(madhab) },
                            label = { Text(madhab.arabicLabel) },
                            modifier = Modifier.testTag("muezzin_madhab_${madhab.name}")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                Text(
                    text = "قاعدة التعديل لخطوط العرض العليا (أوروبا وشمال الكرة الأرضية)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HighLatitudeRule.entries.forEach { rule ->
                    val selected = state.preferences.highLatitudeRule == rule
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHighLatitudeRule(rule) }
                            .testTag("muezzin_highlat_${rule.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) AntiqueGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            if (selected) 1.2.dp else 0.7.dp,
                            if (selected) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = rule.arabicLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = rule.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Manual Minute Offsets per prayer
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "التصحيح اليدوي للدقائق (±٣٠)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onResetPrayerOffsets,
                        modifier = Modifier.testTag("muezzin_reset_offsets_button")
                    ) {
                        Text("تصفير")
                    }
                }
                val offsetPairs = listOf(
                    Triple(PrayerId.FAJR, "fajr", appSettings.fajrOffsetMin),
                    Triple(PrayerId.SUNRISE, "sunrise", appSettings.sunriseOffsetMin),
                    Triple(PrayerId.DHUHR, "dhuhr", appSettings.dhuhrOffsetMin),
                    Triple(PrayerId.ASR, "asr", appSettings.asrOffsetMin),
                    Triple(PrayerId.MAGHRIB, "maghrib", appSettings.maghribOffsetMin),
                    Triple(PrayerId.ISHA, "isha", appSettings.ishaOffsetMin)
                )
                offsetPairs.forEach { (prayerId, key, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prayerId.arabicName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetPrayerMinuteOffset(key, (value - 1).coerceIn(-30, 30)) },
                                modifier = Modifier.testTag("muezzin_offset_minus_$key")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص دقيقة ل${prayerId.arabicName}")
                            }
                            Text(
                                text = if (value > 0) "+$value د" else "$value د",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (value != 0) AntiqueGold else MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { onSetPrayerMinuteOffset(key, (value + 1).coerceIn(-30, 30)) },
                                modifier = Modifier.testTag("muezzin_offset_plus_$key")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة دقيقة ل${prayerId.arabicName}")
                            }
                        }
                    }
                }
            }
        }

        // Display & Hijri Calendar Preferences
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
                Text(
                    text = "العرض والتقويم الهجري",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (appSettings.isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            tint = AntiqueGold
                        )
                        Text("المظهر الداكن", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = appSettings.isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("muezzin_dark_mode_switch")
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeFormatMode.entries.forEach { fmt ->
                        FilterChip(
                            selected = state.preferences.timeFormatMode == fmt,
                            onClick = { onSelectTimeFormat(fmt) },
                            label = { Text(fmt.arabicLabel) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                Text(
                    text = "نوع التقويم الهجري",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HijriCalendarMode.entries.forEach { hMode ->
                        FilterChip(
                            selected = extra.hijri.mode == hMode,
                            onClick = { onSelectHijriMode(hMode) },
                            label = { Text(hMode.arabicLabel) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تصحيح التاريخ الهجري يدويًا", style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onSetHijriDayOffset((extra.hijri.dayOffset - 1).coerceIn(-2, 2)) },
                            modifier = Modifier.testTag("muezzin_hijri_minus_btn")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص يوم هجري")
                        }
                        Text(
                            text = if (extra.hijri.dayOffset > 0) "+${extra.hijri.dayOffset} يوم" else "${extra.hijri.dayOffset} يوم",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { onSetHijriDayOffset((extra.hijri.dayOffset + 1).coerceIn(-2, 2)) },
                            modifier = Modifier.testTag("muezzin_hijri_plus_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة يوم هجري")
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = HijriCalendarEngine.OFFICIAL_DISCLAIMER_ARABIC,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Privacy, Storage & Reset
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = AntiqueGold)
                    Text(
                        text = "الخصوصية والتخزين وإعادة الضبط",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "مساحة ملفات الأذان الخارجية المحمّلة محليًا: ${MuezzinAudioCatalog.formatBytesArabic(downloadedBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDeleteAllAudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muezzin_settings_delete_audio_btn")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مسح الصوتيات", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("muezzin_reset_defaults_btn")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استعادة الافتراضي", maxLines = 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("استعادة الإعدادات الافتراضية؟") },
            text = {
                Text("سيتم إعادة تفضيلات المؤذن، الإقامة، التذكيرات، التقويم الهجري، ووضع رمضان إلى القيم الافتراضية دون المساس ببيانات القرآن أو الأذكار أو الأدعية.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetMuezzinDefaults()
                    },
                    modifier = Modifier.testTag("muezzin_confirm_reset_btn")
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
