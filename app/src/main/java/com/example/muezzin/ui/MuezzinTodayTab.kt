package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muezzin.ActiveIqamahState
import com.example.muezzin.MuezzinAudioCatalog
import com.example.muezzin.MuezzinExtraState
import com.example.muezzin.MuezzinPrayerEngine
import com.example.muezzin.MuezzinUiState
import com.example.muezzin.PrayerId
import com.example.muezzin.PrayerScheduleSlot
import com.example.muezzin.TimeFormatMode
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuezzinTodayTab(
    state: MuezzinUiState,
    extra: MuezzinExtraState,
    clockText: String,
    athanEnabledGlobally: Boolean,
    ramadanCountdownLabel: String,
    ramadanCountdownHms: String,
    onToggleGlobalAthan: (Boolean) -> Unit,
    onTogglePrayerAdhan: (PrayerId, Boolean) -> Unit,
    onStartManualIqamah: (PrayerId) -> Unit,
    onCancelIqamah: () -> Unit,
    onTestAdhanScreen: (PrayerId) -> Unit,
    onOpenCitiesTab: () -> Unit,
    onOpenRemindersTab: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenHijriCalendar: () -> Unit,
    onOpenRamadanMode: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDuas: () -> Unit
) {
    val today = state.todaySchedule ?: return
    val mode = state.preferences.timeFormatMode
    val nextSlot = today.slot(today.nextPrayerId)
    val isRamadanBannerVisible = extra.ramadan.forceRamadanMode || today.hijriMonthName == "رمضان"

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Hero Next Prayer Card
        LuxuryHeroGradientCard(
            modifier = Modifier.testTag("muezzin_hero_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = state.currentCity.formattedDisplay(),
                                style = MaterialTheme.typography.titleSmall,
                                color = SoftGold,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${today.weekdayArabic} • ${today.gregorianShort}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvoryText.copy(alpha = 0.85f)
                        )
                        Text(
                            text = today.hijriShort,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold.copy(alpha = 0.95f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.25f),
                        border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = clockText.ifBlank { "--:--:--" },
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmIvoryText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "الصلاة القادمة",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmIvoryText.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "${nextSlot.nameArabic} • ${nextSlot.formatted(mode)}",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 30.sp,
                            color = WarmIvoryText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AntiqueGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("المتبقي", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                            Text(
                                text = today.nextCountdownHms,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvoryText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { today.nextProgressFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = AntiqueGold,
                    trackColor = WarmIvoryText.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onToggleGlobalAthan(!athanEnabledGlobally) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("muezzin_global_adhan_toggle"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (athanEnabledGlobally) AntiqueGold else Color(0xFF3A4A47),
                            contentColor = if (athanEnabledGlobally) DarkGoldText else WarmIvoryText
                        )
                    ) {
                        Icon(
                            imageVector = if (athanEnabledGlobally) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (athanEnabledGlobally) "الأذان مُفعّل" else "الأذان مُعطّل",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { onTestAdhanScreen(today.nextPrayerId.takeIf { it.isObligatory } ?: PrayerId.FAJR) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("muezzin_preview_adhan_screen_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("معاينة الأذان", color = SoftGold, maxLines = 1)
                    }
                }
            }
        }

        // Active Iqamah Countdown Banner
        state.activeIqamah?.let { iqamah ->
            ActiveIqamahCard(iqamah = iqamah, onCancel = onCancelIqamah)
        }

        // Ramadan Mode Banner (auto in Ramadan or when enabled manually)
        if (isRamadanBannerVisible) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenRamadanMode)
                    .testTag("muezzin_ramadan_banner"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, AntiqueGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.NightsStay, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(28.dp))
                        Column {
                            Text(
                                text = "وضع رمضان الكريم",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$ramadanCountdownLabel: $ramadanCountdownHms",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text("التفاصيل", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // High-latitude fallback notice when applicable
        if (today.highLatitudeFallbackApplied) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "تم تطبيق قاعدة خطوط العرض العليا (${state.preferences.highLatitudeRule.arabicLabel}) لتقدير الفجر/العشاء بدقة مناسبة لهذه المدينة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Quick Actions Grid
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MuezzinQuickChip("تغيير المدينة", Icons.Filled.LocationCity, "muezzin_quick_city", onOpenCitiesTab)
            MuezzinQuickChip("إعداد الأذان", Icons.Filled.Settings, "muezzin_quick_settings", onOpenRemindersTab)
            MuezzinQuickChip("القبلة", Icons.Filled.Explore, "muezzin_quick_qibla", onOpenQibla)
            MuezzinQuickChip("التقويم الهجري", Icons.Filled.CalendarMonth, "muezzin_quick_hijri", onOpenHijriCalendar)
            MuezzinQuickChip("وضع رمضان", Icons.Filled.NightsStay, "muezzin_quick_ramadan", onOpenRamadanMode)
            MuezzinQuickChip("الأذكار", Icons.Filled.Spa, "muezzin_quick_adhkar", onOpenAdhkar)
            MuezzinQuickChip("الأدعية", Icons.Filled.VolunteerActivism, "muezzin_quick_duas", onOpenDuas)
        }

        // Daily Prayers List
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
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
                        text = "مواقيت اليوم",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أوقات الإقامة افتراضية وقابلة للتخصيص",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                today.slots.forEach { slot ->
                    val cfg = state.preferences.configFor(slot.prayerId)
                    val muezzinName = MuezzinAudioCatalog.findById(state.preferences.effectiveMuezzinId(slot.prayerId)).nameArabic
                    DailyPrayerSlotRow(
                        slot = slot,
                        mode = mode,
                        adhanEnabled = cfg.adhanEnabled && slot.prayerId.isObligatory,
                        iqamahMin = cfg.iqamahMinutesAfterAdhan,
                        muezzinShortLabel = muezzinName.substringBefore(" ("),
                        onToggleAdhan = { onTogglePrayerAdhan(slot.prayerId, !cfg.adhanEnabled) },
                        onStartIqamah = { onStartManualIqamah(slot.prayerId) }
                    )
                }
            }
        }

        // Extra Islamic times (Duha, Zawal, Midnight, Last Third)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "أوقات شرعية إضافية",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ExtraTimeBadge("الضحى", if (mode == TimeFormatMode.HOUR_24) today.duhaFormatted24h else today.duhaFormatted12h, Modifier.weight(1f))
                    ExtraTimeBadge("الزوال", if (mode == TimeFormatMode.HOUR_24) today.zawalFormatted24h else today.zawalFormatted12h, Modifier.weight(1f))
                    ExtraTimeBadge("منتصف الليل", if (mode == TimeFormatMode.HOUR_24) today.midnightFormatted24h else today.midnightFormatted12h, Modifier.weight(1f))
                    ExtraTimeBadge("الثلث الأخير", if (mode == TimeFormatMode.HOUR_24) today.lastThirdFormatted24h else today.lastThirdFormatted12h, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ActiveIqamahCard(
    iqamah: ActiveIqamahState,
    onCancel: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muezzin_active_iqamah_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, AntiqueGold)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = if (iqamah.isCompleted) "حان وقت إقامة صلاة ${iqamah.prayerNameArabic}"
                            else "عدّاد الإقامة • صلاة ${iqamah.prayerNameArabic}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "الموعد التقديري: ${iqamah.expectedTimeFormatted} ${if (iqamah.isManual) "• بدء يدوي" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = MuezzinPrayerEngine.formatDurationHms(iqamah.remainingSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "إيقاف عدّاد الإقامة")
                    }
                }
            }
            LinearProgressIndicator(
                progress = { iqamah.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AntiqueGold,
                trackColor = MaterialTheme.colorScheme.surface,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun DailyPrayerSlotRow(
    slot: PrayerScheduleSlot,
    mode: TimeFormatMode,
    adhanEnabled: Boolean,
    iqamahMin: Int,
    muezzinShortLabel: String,
    onToggleAdhan: () -> Unit,
    onStartIqamah: () -> Unit
) {
    val icon = when (slot.prayerId) {
        PrayerId.FAJR -> Icons.Filled.WbTwilight
        PrayerId.SUNRISE -> Icons.Filled.WbSunny
        PrayerId.DHUHR -> Icons.Filled.WbSunny
        PrayerId.ASR -> Icons.Filled.Schedule
        PrayerId.MAGHRIB -> Icons.Filled.WbTwilight
        PrayerId.ISHA -> Icons.Filled.NightsStay
    }
    val containerColor = when {
        slot.isNext -> MaterialTheme.colorScheme.primaryContainer
        slot.isCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        else -> Color.Transparent
    }
    val borderColor = when {
        slot.isNext -> AntiqueGold
        slot.isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muezzin_slot_${slot.prayerId.key}"),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = if (slot.isNext) AntiqueGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = slot.nameArabic,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (slot.isNext || slot.isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (slot.isNext) {
                            Text(
                                text = "القادمة",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueGold,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (slot.isCurrent) {
                            Text(
                                text = "الوقت الحالي",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (slot.manualOffsetMinutes != 0) {
                            val sign = if (slot.manualOffsetMinutes > 0) "+" else ""
                            Text(
                                text = "($sign${ArabicTextUtils.toArabicDigits(slot.manualOffsetMinutes)} د)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (slot.prayerId.isObligatory) {
                        Text(
                            text = "إقامة +${ArabicTextUtils.toArabicDigits(iqamahMin)} د • $muezzinShortLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = slot.formatted(mode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (slot.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (slot.prayerId.isObligatory) {
                    IconButton(
                        onClick = onStartIqamah,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("muezzin_start_iqamah_${slot.prayerId.key}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "بدء عدّاد إقامة ${slot.nameArabic}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAdhan,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("muezzin_toggle_${slot.prayerId.key}")
                    ) {
                        Icon(
                            imageVector = if (adhanEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = if (adhanEnabled) "كتم أذان ${slot.nameArabic}" else "تفعيل أذان ${slot.nameArabic}",
                            tint = if (adhanEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MuezzinQuickChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun ExtraTimeBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}
