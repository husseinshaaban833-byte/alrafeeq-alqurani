package com.example.adhkar

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdhkarEntryCard(
    entry: AdhkarEntry,
    isFavorite: Boolean,
    repeatProgress: Map<String, Int>,
    fontSizeOffsetSp: Int,
    onToggleFavorite: () -> Unit,
    onIncrementPart: (AdhkarRepeatPart) -> Unit,
    onResetCounter: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onReadInteract: () -> Unit,
    modifier: Modifier = Modifier,
    defaultExpandedDetails: Boolean = false
) {
    var detailsExpanded by rememberSaveable(entry.id) { mutableStateOf(defaultExpandedDetails) }
    val haptic = LocalHapticFeedback.current
    val baseBodySp = (21 + fontSizeOffsetSp).coerceIn(16, 34)
    val lineHeightSp = (baseBodySp * 1.72f).sp

    val isFullyCompleted = entry.hasPrescribedCount && entry.effectiveRepeatParts.all { part ->
        (repeatProgress[AdhkarRepository.progressKey(entry.id, part.id)] ?: 0) >= part.targetCount
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("adhkar_card_${entry.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isFullyCompleted) 1.5.dp else 1.dp,
            color = if (isFullyCompleted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header badges + favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdhkarPillBadge(
                            text = if (entry.itemNumber != null) {
                                "ذكر ${ArabicTextUtils.toArabicDigits(entry.itemNumber)}"
                            } else {
                                "فضل الذكر"
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (entry.isQuranVerse) {
                            AdhkarPillBadge(
                                text = "آية قرآنية",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        if (entry.hasPrescribedCount && entry.repeatLabel.isNotBlank()) {
                            AdhkarPillBadge(
                                text = entry.repeatLabel,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Repeat,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            )
                        }
                    }

                    Text(
                        text = entry.chapterTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        onReadInteract()
                        onToggleFavorite()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("adhkar_fav_${entry.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Full untruncated Arabic dhikr text
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onReadInteract()
                        detailsExpanded = !detailsExpanded
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ) {
                Text(
                    text = entry.text,
                    fontFamily = if (entry.isQuranVerse) CalligraphyFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                    fontSize = baseBodySp.sp,
                    lineHeight = lineHeightSp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }

            // Interactive repetition counter ONLY when source explicitly specifies a count
            if (entry.hasPrescribedCount) {
                AdhkarRepeatCounterBlock(
                    entry = entry,
                    repeatProgress = repeatProgress,
                    isFullyCompleted = isFullyCompleted,
                    onIncrementPart = { part ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReadInteract()
                        onIncrementPart(part)
                    },
                    onReset = {
                        onReadInteract()
                        onResetCounter()
                    }
                )
            }

            // Expandable Source / Takhrij / Variants / Benefit metadata
            AnimatedVisibility(visible = detailsExpanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (entry.variants.isNotEmpty()) {
                        AdhkarInfoBox(
                            title = "روايات وألفاظ أخرى من المصدر",
                            body = entry.variants.joinToString("\n") { "• $it" },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        )
                    }
                    if (entry.benefitNote.isNotBlank()) {
                        AdhkarInfoBox(
                            title = "الفضل والفائدة",
                            body = entry.benefitNote,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    }
                    AdhkarInfoBox(
                        title = "المصدر والتخريج",
                        body = buildString {
                            append("الكتاب: ${entry.sourceBook} — صفحة ${ArabicTextUtils.toArabicDigits(entry.pageNumber)}")
                            if (entry.takhrij.isNotBlank()) {
                                append("\nالتخريج: ${entry.takhrij}")
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    )
                }
            }

            // Source mini footer & Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${entry.sourceBook} • ص ${ArabicTextUtils.toArabicDigits(entry.pageNumber)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    IconButton(
                        onClick = {
                            onReadInteract()
                            onCopy()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("adhkar_copy_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "نسخ الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            onReadInteract()
                            onShare()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("adhkar_share_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "مشاركة الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TextButton(
                        onClick = {
                            onReadInteract()
                            detailsExpanded = !detailsExpanded
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adhkar_details_toggle_${entry.id}")
                    ) {
                        Text(
                            text = if (detailsExpanded) "إخفاء" else "المصدر",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = if (detailsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdhkarRepeatCounterBlock(
    entry: AdhkarEntry,
    repeatProgress: Map<String, Int>,
    isFullyCompleted: Boolean,
    onIncrementPart: (AdhkarRepeatPart) -> Unit,
    onReset: () -> Unit
) {
    val parts = entry.effectiveRepeatParts
    val hasAnyProgress = parts.any { (repeatProgress[AdhkarRepository.progressKey(entry.id, it.id)] ?: 0) > 0 }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("adhkar_counter_block_${entry.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isFullyCompleted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isFullyCompleted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isFullyCompleted) Icons.Filled.CheckCircle else Icons.Filled.Repeat,
                        contentDescription = null,
                        tint = if (isFullyCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isFullyCompleted) "تم إكمال العدد المأثور" else "عدّاد التكرار المأثور",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isFullyCompleted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }

                if (hasAnyProgress) {
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("adhkar_counter_reset_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة ضبط العدّاد",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            parts.forEach { part ->
                val count = (repeatProgress[AdhkarRepository.progressKey(entry.id, part.id)] ?: 0)
                    .coerceIn(0, part.targetCount)
                val partDone = count >= part.targetCount
                val fraction = if (part.targetCount > 0) count.toFloat() / part.targetCount.toFloat() else 0f

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !partDone) { onIncrementPart(part) }
                        .semantics {
                            contentDescription = "${part.label}، ${ArabicTextUtils.toArabicDigits(count)} من ${ArabicTextUtils.toArabicDigits(part.targetCount)}"
                        }
                        .testTag("adhkar_counter_btn_${entry.id}_${part.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (partDone) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (partDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = part.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits(count)} من ${ArabicTextUtils.toArabicDigits(part.targetCount)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (partDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("adhkar_counter_value_${entry.id}_${part.id}")
                            )
                        }
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdhkarPillBadge(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    icon: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Box { icon() }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
private fun AdhkarInfoBox(
    title: String,
    body: String,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
