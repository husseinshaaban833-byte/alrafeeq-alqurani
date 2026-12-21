package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerCalculationMethod
import com.example.muezzin.MethodComparisonRow
import com.example.muezzin.MuezzinUiState
import com.example.muezzin.PrayerDaySchedule
import com.example.muezzin.PrayerId
import com.example.muezzin.ScheduleRangeMode
import com.example.muezzin.TimeFormatMode
import com.example.ui.theme.AntiqueGold

@Composable
fun MuezzinScheduleTab(
    state: MuezzinUiState,
    onSelectRangeMode: (ScheduleRangeMode) -> Unit,
    onSelectTimeFormat: (TimeFormatMode) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit
) {
    val mode = state.preferences.timeFormatMode
    val rows = if (state.scheduleMode == ScheduleRangeMode.WEEKLY) state.weeklySchedule else state.monthlySchedule

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Range + Time Format selectors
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
                    text = "جدول المواقيت • ${state.currentCity.formattedDisplay()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScheduleRangeMode.entries.forEach { range ->
                        FilterChip(
                            selected = state.scheduleMode == range,
                            onClick = { onSelectRangeMode(range) },
                            label = { Text(range.arabicLabel) },
                            modifier = Modifier.testTag("schedule_range_${range.name.lowercase()}")
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeFormatMode.entries.forEach { tf ->
                        FilterChip(
                            selected = mode == tf,
                            onClick = { onSelectTimeFormat(tf) },
                            label = { Text(tf.arabicLabel) },
                            modifier = Modifier.testTag("schedule_tf_${tf.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Scrollable Prayer Schedule Table
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                ScheduleHeaderRow()
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                rows.forEach { day ->
                    ScheduleDataRow(day = day, mode = mode)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }

        // Calculation Methods Comparison Table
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
                    text = "مقارنة طرق الحساب العالمية (اليوم)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اضغط على أي طريقة لاعتمادها فورًا — يظهر الفرق بالدقائق للفجر والعشاء مقارنة بالطريقة المختارة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.methodComparisons.forEach { row ->
                    MethodComparisonCard(
                        row = row,
                        onSelect = { onSelectCalculationMethod(row.method) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleHeaderRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("التاريخ", Modifier.width(106.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء").forEach { label ->
            Text(label, Modifier.width(72.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ScheduleDataRow(day: PrayerDaySchedule, mode: TimeFormatMode) {
    val bgColor = when {
        day.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        day.isFriday -> AntiqueGold.copy(alpha = 0.14f)
        day.isWhiteDay -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surface
    }
    Surface(color = bgColor, shape = RoundedCornerShape(8.dp)) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.width(106.dp)) {
                Text(
                    text = "${day.weekdayArabic.take(5)} ${day.gregorianShort}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append("${day.hijriDay} ${day.hijriMonthName}")
                        if (day.isWhiteDay) append(" • بيض")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            PrayerId.entries.forEach { id ->
                Text(
                    text = day.slot(id).formatted(mode),
                    modifier = Modifier.width(72.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MethodComparisonCard(
    row: MethodComparisonRow,
    onSelect: () -> Unit
) {
    val fajrDiff = when {
        row.fajrDiffMinutes == 0 -> "مطابق"
        row.fajrDiffMinutes > 0 -> "+${row.fajrDiffMinutes} د"
        else -> "${row.fajrDiffMinutes} د"
    }
    val ishaDiff = when {
        row.ishaDiffMinutes == 0 -> "مطابق"
        row.ishaDiffMinutes > 0 -> "+${row.ishaDiffMinutes} د"
        else -> "${row.ishaDiffMinutes} د"
    }
    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("method_compare_${row.method.name.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = if (row.isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(if (row.isSelected) 1.2.dp else 0.7.dp, if (row.isSelected) AntiqueGold else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = row.method.arabicLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (row.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (row.isSelected) {
                    Text("معتمدة", style = MaterialTheme.typography.labelSmall, color = AntiqueGold, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("فجر: ${row.fajrFormatted} ($fajrDiff)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("ظهر: ${row.dhuhrFormatted}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("عصر: ${row.asrFormatted}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("مغرب: ${row.maghribFormatted}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("عشاء: ${row.ishaFormatted} ($ishaDiff)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
