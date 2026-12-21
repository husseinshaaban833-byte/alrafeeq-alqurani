package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muezzin.HijriCalendarDay
import com.example.muezzin.HijriCalendarEngine
import com.example.muezzin.HijriCalendarMode
import com.example.muezzin.HijriMonthGrid
import com.example.muezzin.HijriSettings
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HijriCalendarSheet(
    grid: HijriMonthGrid?,
    hijriSettings: HijriSettings,
    onShiftMonth: (Int) -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onSelectMode: (HijriCalendarMode) -> Unit,
    onSetDayOffset: (Int) -> Unit,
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
                .testTag("hijri_calendar_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التقويم الهجري",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("hijri_sheet_close_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق التقويم الهجري")
                }
            }

            if (grid != null) {
                // Month navigation header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            modifier = Modifier.testTag("hijri_prev_month_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "الشهر الهجري السابق"
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${grid.hijriMonthNameArabic} ${ArabicTextUtils.toArabicDigits(grid.hijriYear)} هـ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = grid.gregorianSpanLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier.testTag("hijri_next_month_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "الشهر الهجري التالي"
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HijriCalendarMode.entries.forEach { mode ->
                            FilterChip(
                                selected = hijriSettings.mode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.arabicLabel) }
                            )
                        }
                    }
                    TextButton(onClick = onResetToCurrentMonth) {
                        Text("اليوم")
                    }
                }

                // Weekday Header
                Row(modifier = Modifier.fillMaxWidth()) {
                    HijriCalendarEngine.SHORT_WEEKDAYS.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (idx == 5) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 7-Column Calendar Grid
                val weeks = grid.days.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { day ->
                                HijriDayCell(
                                    day = day,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Legend
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LegendDot(AntiqueGold, "اليوم")
                    LegendDot(Color(0xFF2E7D6F), "الأيام البيض (١٣-١٥)")
                    LegendDot(Color(0xFF7B5EA7), "مناسبة إسلامية")
                    LegendDot(MaterialTheme.colorScheme.primary, "الجمعة")
                }

                // Manual day offset control
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تصحيح رؤية الهلال يدويًا",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetDayOffset((hijriSettings.dayOffset - 1).coerceIn(-2, 2)) }
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص يوم")
                            }
                            Text(
                                text = if (hijriSettings.dayOffset > 0) "+${hijriSettings.dayOffset}" else "${hijriSettings.dayOffset}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onSetDayOffset((hijriSettings.dayOffset + 1).coerceIn(-2, 2)) }
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة يوم")
                            }
                        }
                    }
                }

                // Occasions in this month
                if (grid.monthOccasions.isNotEmpty()) {
                    Text(
                        text = "المناسبات الإسلامية في هذا الشهر",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    grid.monthOccasions.forEach { (dateParts, occ) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Event,
                                    contentDescription = null,
                                    tint = AntiqueGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${occ.titleArabic} • ${ArabicTextUtils.toArabicDigits(dateParts.day)} ${dateParts.monthNameArabic}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${occ.descriptionArabic} (يوافق ${dateParts.gregorianShort})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Moon-sighting disclaimer
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = AntiqueGold.copy(alpha = 0.1f),
                border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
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
                        text = HijriCalendarEngine.OFFICIAL_DISCLAIMER_ARABIC,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HijriDayCell(
    day: HijriCalendarDay,
    modifier: Modifier = Modifier
) {
    val hasOccasion = day.occasions.isNotEmpty()
    val bgColor = when {
        day.isToday -> AntiqueGold
        day.date.isRamadan && day.isCurrentMonth -> AntiqueGold.copy(alpha = 0.16f)
        day.date.isWhiteDay && day.isCurrentMonth -> Color(0xFF2E7D6F).copy(alpha = 0.16f)
        hasOccasion && day.isCurrentMonth -> Color(0xFF7B5EA7).copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (day.isCurrentMonth) 0.3f else 0.12f)
    }
    val textColor = when {
        day.isToday -> DarkGoldText
        day.isFriday && day.isCurrentMonth -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier
            .aspectRatio(0.95f)
            .alpha(if (day.isCurrentMonth) 1f else 0.42f),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = if (hasOccasion && !day.isToday) {
            BorderStroke(0.9.dp, Color(0xFF7B5EA7).copy(alpha = 0.65f))
        } else null
    ) {
        Column(
            modifier = Modifier.padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = ArabicTextUtils.toArabicDigits(day.date.day),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (day.isToday || hasOccasion) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
            Text(
                text = "${day.date.gregorianDay}",
                style = MaterialTheme.typography.labelSmall,
                color = if (day.isToday) DarkGoldText.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp
            )
            if (hasOccasion || (day.date.isWhiteDay && day.isCurrentMonth)) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(
                            if (day.isToday) DarkGoldText
                            else if (hasOccasion) Color(0xFF7B5EA7)
                            else Color(0xFF2E7D6F),
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
