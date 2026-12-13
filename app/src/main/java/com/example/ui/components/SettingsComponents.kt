package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranData
import com.example.data.model.Ayah
import com.example.data.model.RecitationBgStyle
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.quranTextStyle
import com.example.util.ArabicTextUtils
import com.example.util.ShareCardHelper

@Composable
fun OutlinedQuranText(
    annotatedText: AnnotatedString,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    textAlign: TextAlign = TextAlign.Start,
    showOutline: Boolean = false,
    outlineColor: Color = Color(0xFFD32F2F),
    modifier: Modifier = Modifier
) {
    val baseStyle = quranTextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = lineHeight,
        textAlign = textAlign
    )
    if (!showOutline) {
        Text(
            text = annotatedText,
            style = baseStyle,
            modifier = modifier
        )
    } else {
        // Mirror every non-color span attribute (fontWeight, fontFamily, fontFeatureSettings, etc.)
        // into the outline layer so stroke and fill share identical horizontal glyph metrics.
        val outlineAnnotated = androidx.compose.runtime.remember(annotatedText, outlineColor) {
            buildAnnotatedString {
                append(annotatedText.text)
                annotatedText.spanStyles.forEach { range ->
                    addStyle(
                        style = range.item.copy(
                            color = outlineColor,
                            background = Color.Unspecified
                        ),
                        start = range.start,
                        end = range.end
                    )
                }
            }
        }
        Box(modifier = modifier.padding(horizontal = 2.dp, vertical = 2.dp)) {
            Text(
                text = outlineAnnotated,
                style = baseStyle.copy(
                    color = outlineColor,
                    drawStyle = Stroke(
                        width = 3.2f,
                        join = StrokeJoin.Round
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = annotatedText,
                style = baseStyle,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "طي القسم" else "توسيع القسم",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
fun SettingsSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
    steps: Int = 0
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
fun <T> SettingsDropdownRow(
    title: String,
    subtitle: String? = null,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .testTag(testTag),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (item, label) ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (label == selectedLabel) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(label)
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsColorPickerRow(
    title: String,
    subtitle: String,
    selectedColorArgb: Long,
    allowAutoZero: Boolean = false,
    swatches: List<Long>,
    onColorSelected: (Long) -> Unit,
    testTag: String
) {
    var showDialog by remember { mutableStateOf(false) }
    val isAuto = allowAutoZero && selectedColorArgb == 0L

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true }
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAuto) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "تلقائي",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(selectedColorArgb))
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
                Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }

    if (showDialog) {
        SettingsColorPickerDialog(
            title = title,
            initialColorArgb = if (isAuto) 0xFF0E6B54L else selectedColorArgb,
            allowAutoZero = allowAutoZero,
            isCurrentlyAuto = isAuto,
            swatches = swatches,
            onColorSelected = {
                onColorSelected(it)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsColorPickerDialog(
    title: String,
    initialColorArgb: Long,
    allowAutoZero: Boolean,
    isCurrentlyAuto: Boolean,
    swatches: List<Long>,
    onColorSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var workingArgb by remember(initialColorArgb) { mutableStateOf(initialColorArgb) }
    val c = Color(workingArgb)
    var r by remember(initialColorArgb) { mutableIntStateOf((c.red * 255f).toInt().coerceIn(0, 255)) }
    var g by remember(initialColorArgb) { mutableIntStateOf((c.green * 255f).toInt().coerceIn(0, 255)) }
    var b by remember(initialColorArgb) { mutableIntStateOf((c.blue * 255f).toInt().coerceIn(0, 255)) }

    fun syncRgb(newR: Int, newG: Int, newB: Int) {
        r = newR
        g = newG
        b = newB
        workingArgb = Color(newR / 255f, newG / 255f, newB / 255f).toArgb().toLong() and 0xFFFFFFFFL
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    swatches.forEach { swatch ->
                        if (allowAutoZero && swatch == 0L) {
                            FilterChip(
                                selected = isCurrentlyAuto,
                                onClick = { onColorSelected(0L) },
                                label = { Text("تلقائي حسب الثيم") }
                            )
                        } else {
                            val selected = !isCurrentlyAuto && swatch == workingArgb
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatch))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        val sc = Color(swatch)
                                        syncRgb((sc.red * 255).toInt(), (sc.green * 255).toInt(), (sc.blue * 255).toInt())
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(workingArgb))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = String.format("#%02X%02X%02X", r, g, b),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Slider(value = r.toFloat(), onValueChange = { syncRgb(it.toInt(), g, b) }, valueRange = 0f..255f)
                Slider(value = g.toFloat(), onValueChange = { syncRgb(r, it.toInt(), b) }, valueRange = 0f..255f)
                Slider(value = b.toFloat(), onValueChange = { syncRgb(r, g, it.toInt()) }, valueRange = 0f..255f)
            }
        },
        confirmButton = {
            Button(onClick = { onColorSelected(workingArgb) }) {
                Text("تطبيق اللون")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun TajweedColorGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "دليل أحكام التجويد الملوّن",
                fontFamily = CalligraphyFontFamily,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TajweedRuleGuideItem(
                    color = Color(0xFFD47B5B),
                    title = "المدود (اللازم، المتصل، المنفصل، الألف الخنجرية)",
                    rule = "إطالة الصوت بحرف المد (ا، و، ي) بمقدار حركتين إلى ست حركات حسب نوع المد.",
                    example = "﴿الضَّالِّينَ﴾ • ﴿جَاءَ﴾ • ﴿ذَٰلِكَ﴾"
                )
                TajweedRuleGuideItem(
                    color = Color(0xFF52B788),
                    title = "الغنة والإخفاء والإدغام والتنوين",
                    rule = "صوت رخيم يخرج من الخيشوم بمقدار حركتين عند النون والميم المشددتين أو التنوين والنون الساكنة.",
                    example = "﴿إِنَّ﴾ • ﴿ثُمَّ﴾ • ﴿مِن قَبْلِ﴾"
                )
                TajweedRuleGuideItem(
                    color = Color(0xFF56B4D3),
                    title = "القلقلة (قطب جد)",
                    rule = "اهتزاز الصوت في مخرج الحرف الساكن من حروف (ق ط ب ج د) لبيان نطقه بوضوح.",
                    example = "﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ﴾ • ﴿خَلَقْنا﴾"
                )
                TajweedRuleGuideItem(
                    color = AntiqueGold,
                    title = "علامات الوقف والابتداء",
                    rule = "رموز مصحف المدينة المنورة (مـ وقف لازم، قلى الوقف أولى، صلى الوصل أولى، جـ جائز).",
                    example = "﴿ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ﴾"
                )
                TajweedRuleGuideItem(
                    color = Color(0xFF9C7CE8),
                    title = "التفخيم والترقيق",
                    rule = "تسمين الحرف عند النطق بحروف الاستعلاء (خص ضغط قظ) واللام في لفظ الجلالة بعد فتح أو ضم.",
                    example = "﴿قَالَ اللَّهُ﴾ • ﴿الصِّرَاطَ﴾"
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("فهمت الدليل")
            }
        }
    )
}

@Composable
private fun TajweedRuleGuideItem(
    color: Color,
    title: String,
    rule: String,
    example: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.9.dp, color.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
                Text(title, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
            }
            Text(rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text(example, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranImageCardGeneratorDialog(
    initialBgStyle: RecitationBgStyle,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sampleVerses = remember { OfflineQuranData.dailyVerses }
    var selectedVerseIdx by remember { mutableIntStateOf(0) }
    var selectedStyle by remember { mutableStateOf(initialBgStyle) }
    val activeAyah: Ayah = sampleVerses[selectedVerseIdx.coerceIn(0, sampleVerses.lastIndex)]

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "مولّد البطاقات والصور القرآنية",
                fontFamily = CalligraphyFontFamily,
                fontSize = 23.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual Card Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(selectedStyle.startHex),
                                    Color(selectedStyle.midHex),
                                    Color(selectedStyle.endHex)
                                )
                            )
                        )
                        .border(1.5.dp, AntiqueGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الرفيق القرآني",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 18.sp,
                            color = AntiqueGold
                        )
                        Text(
                            text = "﴿${activeAyah.textUthmani}﴾",
                            style = quranTextStyle(
                                fontFamily = com.example.ui.theme.QuranFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 35.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFFF5F0E6)
                            )
                        )
                        Text(
                            text = "سورة ${activeAyah.surahName} • الآية ${ArabicTextUtils.toArabicDigits(activeAyah.numberInSurah)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AntiqueGold
                        )
                    }
                }

                Text("اختر الآية:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sampleVerses.forEachIndexed { idx, v ->
                        FilterChip(
                            selected = selectedVerseIdx == idx,
                            onClick = { selectedVerseIdx = idx },
                            label = { Text("${v.surahName} (${ArabicTextUtils.toArabicDigits(v.numberInSurah)})") }
                        )
                    }
                }

                Text("خلفية التصميم:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecitationBgStyle.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStyle == st,
                            onClick = { selectedStyle = st },
                            label = { Text(st.arabicLabel) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    ShareCardHelper.shareAyahAsImageCard(
                        context = context,
                        ayah = activeAyah,
                        bgStartHex = Color(selectedStyle.startHex).toArgb(),
                        bgMidHex = Color(selectedStyle.midHex).toArgb(),
                        bgEndHex = Color(selectedStyle.endHex).toArgb()
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("توليد ومشاركة الصورة")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun ReminderTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var hour by remember(initialHour) { mutableIntStateOf(initialHour) }
    var minute by remember(initialMinute) { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الساعة", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { hour = (hour + 1) % 24 }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = "زيادة ساعة")
                    }
                    Text(
                        text = ArabicTextUtils.toArabicDigits(hour).padStart(2, '٠'),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { hour = (hour + 23) % 24 }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص ساعة")
                    }
                }
                Text(" : ", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الدقيقة", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { minute = (minute + 5) % 60 }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = "زيادة 5 دقائق")
                    }
                    Text(
                        text = ArabicTextUtils.toArabicDigits(minute).padStart(2, '٠'),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { minute = (minute + 55) % 60 }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص 5 دقائق")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(hour, minute)
                onDismiss()
            }) {
                Text("حفظ الوقت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
