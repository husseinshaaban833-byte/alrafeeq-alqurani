package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muezzin.MuezzinPrayerEngine
import com.example.muezzin.RamadanDayEntry
import com.example.muezzin.RamadanSettings
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamadanModeSheet(
    ramadanSettings: RamadanSettings,
    ramadanDays: List<RamadanDayEntry>,
    countdownLabel: String,
    countdownHms: String,
    cityDisplay: String,
    onUpdateRamadanSettings: ((RamadanSettings) -> RamadanSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("ramadan_mode_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "وضع رمضان المبارك",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ramadan_sheet_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق وضع رمضان")
                }
            }

            // Live Iftar / Fajr Countdown Hero Card
            LuxuryHeroGradientCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightsStay,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = countdownLabel.ifBlank { "المتبقي على الأذان" },
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftGold
                    )
                    Text(
                        text = countdownHms,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmIvoryText
                    )
                    Text(
                        text = cityDisplay,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvoryText.copy(alpha = 0.8f)
                    )
                }
            }

            // Ramadan Mode Controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                                text = "إظهار شريط رمضان دائمًا",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "للاستعداد أو المعاينة خارج شهر رمضان",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = ramadanSettings.forceRamadanMode,
                            onCheckedChange = { checked ->
                                onUpdateRamadanSettings { it.copy(forceRamadanMode = checked) }
                            },
                            modifier = Modifier.testTag("ramadan_force_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "وقت الإمساك قبل الفجر",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "احتياطي قابل للتخصيص (٠ - ٦٠ دقيقة)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onUpdateRamadanSettings {
                                        it.copy(imsakOffsetMinutes = (it.imsakOffsetMinutes - 5).coerceIn(0, 60))
                                    }
                                },
                                modifier = Modifier.testTag("ramadan_imsak_minus_btn")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص دقائق الإمساك")
                            }
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits(ramadanSettings.imsakOffsetMinutes)} د",
                                fontWeight = FontWeight.Bold,
                                color = AntiqueGold
                            )
                            IconButton(
                                onClick = {
                                    onUpdateRamadanSettings {
                                        it.copy(imsakOffsetMinutes = (it.imsakOffsetMinutes + 5).coerceIn(0, 60))
                                    }
                                },
                                modifier = Modifier.testTag("ramadan_imsak_plus_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة دقائق الإمساك")
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = AntiqueGold.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = MuezzinPrayerEngine.IMSAK_EXPLANATION_ARABIC,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تذكير السحور",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "قبل أذان الفجر بـ ${ArabicTextUtils.toArabicDigits(ramadanSettings.suhoorMinutesBeforeFajr)} دقيقة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = ramadanSettings.suhoorReminderEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRamadanSettings { it.copy(suhoorReminderEnabled = checked) }
                            },
                            modifier = Modifier.testTag("ramadan_suhoor_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تفعيل أذكار الصيام والإفطار",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = ramadanSettings.fastingAdhkarReminderEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRamadanSettings { it.copy(fastingAdhkarReminderEnabled = checked) }
                            }
                        )
                    }
                }
            }

            // Documented Ramadan Duas (from Hisn al-Muslim)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "أدعية مأثورة لرمضان والصيام",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "عند الإفطار: «ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ»",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "المصدر: سنن أبي داود (٢٣٥٧) • حصن المسلم (١٧٦)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Text(
                        text = "عند رؤية الهلال: «اللَّهُ أَكْبَرُ، اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالأَمْنِ وَالإِيمَانِ، وَالسَّلاَمَةِ وَالإِسْلاَمِ، وَالتَّوْفِيقِ لِمَا تُحِبُّ رَبَّنَا وَتَرْضَى، رَبُّنَا وَرَبُّكَ اللَّهُ»",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "المصدر: سنن الترمذي (٣٤٥١) • حصن المسلم (١٧٥)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 30-day Ramadan Imsakiyah Table
            Text(
                text = "إمساكية رمضان (٣٠ يومًا)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RamadanHeaderCell("اليوم", 52)
                        RamadanHeaderCell("التاريخ", 88)
                        RamadanHeaderCell("الإمساك", 76)
                        RamadanHeaderCell("الفجر", 76)
                        RamadanHeaderCell("الظهر", 76)
                        RamadanHeaderCell("العصر", 76)
                        RamadanHeaderCell("المغرب", 76)
                        RamadanHeaderCell("العشاء", 76)
                        RamadanHeaderCell("الصيام", 84)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ramadanDays.forEach { entry ->
                        Surface(
                            color = if (entry.isToday) AntiqueGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RamadanBodyCell("${entry.ramadanDayNumber}", 52, bold = entry.isToday)
                                RamadanBodyCell("${entry.weekdayArabic} ${entry.gregorianShort}", 88, bold = false)
                                RamadanBodyCell(entry.imsakFormatted, 76, accent = true)
                                RamadanBodyCell(entry.fajrFormatted, 76, bold = true)
                                RamadanBodyCell(entry.dhuhrFormatted, 76)
                                RamadanBodyCell(entry.asrFormatted, 76)
                                RamadanBodyCell(entry.maghribIftarFormatted, 76, accent = true, bold = true)
                                RamadanBodyCell(entry.ishaFormatted, 76)
                                RamadanBodyCell(entry.fastingDurationLabel, 84)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RamadanHeaderCell(text: String, widthDp: Int) {
    Text(
        text = text,
        modifier = Modifier.width(widthDp.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun RamadanBodyCell(
    text: String,
    widthDp: Int,
    bold: Boolean = false,
    accent: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier.width(widthDp.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = if (accent) AntiqueGold else MaterialTheme.colorScheme.onSurface,
        maxLines = 1
    )
}
