package com.example.tajweed.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.husseinshaaban.rafiqquran.R
import com.example.data.model.ArabicFontChoice
import com.example.tajweed.TajweedColorKey
import com.example.tajweed.TajweedCurriculum
import com.example.tajweed.TajweedUiState
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.quranTextStyle
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.util.ArabicTextUtils

@Composable
fun TajweedQuickReferenceScreen(
    uiState: TajweedUiState,
    arabicFont: ArabicFontChoice,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val quranFamily = arabicFont.toFontFamily()
    LazyColumnWithReadingSidebars(
        sectionLabel = "المرجع",
        contentKey = "tajweed_quick_ref",
        modifier = Modifier.fillMaxSize(),
        listModifier = Modifier.testTag("tajweed_quick_reference_list"),
        topPadding = 16.dp,
        bottomPadding = 24.dp,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        testTagPrefix = "tajweed"
    ) {
        item {
            Text(
                text = "خريطة ألوان المصحف الملوّن",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "دليل سريع ومرتب لدلالة كل لون وحكم في صفحات المصحف الشريف.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(TajweedColorKey.entries, key = { it.name }) { key ->
            TajweedColorKeyRowCard(colorKey = key, arabicFont = arabicFont)
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = "الجدول المختصر لجميع أحكام التجويد (${ArabicTextUtils.toArabicDigits(TajweedCurriculum.lessons.size)})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        items(TajweedCurriculum.lessons, key = { "ref_${it.id}" }) { lesson ->
            val bookmarked = lesson.id in uiState.progress.bookmarkedLessonIds
            val firstExample = lesson.examples.firstOrNull()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLesson(lesson.id) }
                    .testTag("tajweed_ref_row_${lesson.id}"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, lesson.colorKey.color.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(lesson.colorKey.color)
                            )
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(lesson.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "حفظ المرجع",
                                tint = if (bookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = lesson.quickReferenceSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "المقدار: ${lesson.durationHarakat}",
                        style = MaterialTheme.typography.labelMedium,
                        color = lesson.colorKey.color,
                        fontWeight = FontWeight.Bold
                    )
                    if (firstExample != null) {
                        Text(
                            text = ArabicTextUtils.buildTajweedAnnotatedText(
                                text = firstExample.highlightWord,
                                baseColor = MaterialTheme.colorScheme.primary,
                                fontChoice = arabicFont,
                                enableTajweed = true
                            ),
                            style = quranTextStyle(
                                fontFamily = quranFamily,
                                fontSize = 20.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
internal fun TajweedColorKeyRowCard(
    colorKey: TajweedColorKey,
    arabicFont: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN
) {
    val quranFamily = arabicFont.toFontFamily()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_legend_item_${colorKey.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(0.9.dp, colorKey.color.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(colorKey.color)
                )
                Text(
                    text = colorKey.arabicName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorKey.color,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = colorKey.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "الحروف / العلامات: ${colorKey.lettersSummary}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = colorKey.exampleVerse,
                style = quranTextStyle(
                    fontFamily = quranFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

/**
 * Unified Quick Color-Legend Modal opened from the Top Bar icon in Mushaf readers
 * and from Reader / App Settings, featuring an instant Tajweed-colors toggle and
 * a direct link to the comprehensive Tajweed Guide.
 */
@Composable
fun TajweedColorLegendModal(
    showTajweedColors: Boolean,
    onToggleShowTajweedColors: ((Boolean) -> Unit)? = null,
    onOpenFullGuide: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_tajweed_guide),
                    contentDescription = "دليل أحكام التجويد",
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "دليل ألوان أحكام التجويد",
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 23.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "مرجع سريع أثناء تلاوة المصحف الشريف",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 390.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onToggleShowTajweedColors != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tajweed_modal_toggle_row"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ألوان أحكام التجويد",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "إظهار أو إخفاء تلوين الحروف والكلمات وفق أحكام التجويد أثناء القراءة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = showTajweedColors,
                                    onCheckedChange = onToggleShowTajweedColors,
                                    modifier = Modifier.testTag("tajweed_modal_colors_switch")
                                )
                            }
                        }
                    }

                    TajweedColorKey.entries.forEach { colorKey ->
                        TajweedColorKeyRowCard(colorKey = colorKey)
                    }
                }

                if (onOpenFullGuide != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenFullGuide()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tajweed_modal_open_full_guide"),
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("فتح دليل أحكام التجويد التفاعلي")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("tajweed_modal_close_btn")
            ) {
                Text("إغلاق")
            }
        }
    )
}
