package com.example.virtues

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.components.SectionSidebarsToggleButton
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VirtueDetailScreen(
    item: VirtueItem,
    relatedItems: List<VirtueItem>,
    palette: VirtuesPalette,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopyText: () -> Unit,
    onShareClick: () -> Unit,
    onCreateReminderClick: () -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int?) -> Unit,
    onOpenRelated: (String) -> Unit
) {
    var pulseTrigger by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 1.32f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "favorite_heart_pulse"
    )
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger) {
            delay(220L)
            pulseTrigger = false
        }
    }

    VirtueEntranceContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("virtue_detail_screen")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
            ) {
                // Top Header Bar
                Surface(color = palette.card, tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("virtue_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "رجوع",
                                tint = palette.primaryGreen
                            )
                        }
                        Text(
                            text = "تفاصيل الفضيلة",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 23.sp,
                            color = palette.textPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionSidebarsToggleButton(
                                tintActive = palette.primaryGreen,
                                tintInactive = palette.textSecondary,
                                testTag = "virtue_detail_sidebars_toggle_btn"
                            )
                            IconButton(
                                onClick = {
                                    pulseTrigger = true
                                    onToggleFavorite()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("virtue_detail_top_fav_btn")
                            ) {
                                Icon(
                                    imageVector = if (item.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = if (item.favorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                                    tint = if (item.favorite) Color(0xFFD64550) else palette.textSecondary,
                                    modifier = Modifier.scale(heartScale)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.cardBorder)

                LazyColumnWithReadingSidebars(
                    sectionLabel = "الفضيلة",
                    contentKey = "virtue_detail_${item.id}",
                    modifier = Modifier.weight(1f),
                    topPadding = 16.dp,
                    bottomPadding = 24.dp,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    paletteOverride = palette.toSidebarReaderPalette(),
                    testTagPrefix = "virtues"
                ) {
                    // 1- Title + Type Badge
                    item(key = "detail_title") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .islamicGeometricPattern(palette.gold.copy(alpha = 0.06f))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VirtueBadgePill(
                                        text = item.type,
                                        bgColor = palette.softGreenBg,
                                        contentColor = palette.primaryGreen
                                    )
                                    if (item.surah.isNotBlank()) {
                                        val refLabel = if (item.ayah.isNotBlank()) {
                                            "سورة ${item.surah} • الآية ${ArabicTextUtils.convertDigitsToArabicIndic(item.ayah)}"
                                        } else {
                                            "سورة ${item.surah}"
                                        }
                                        VirtueBadgePill(
                                            text = refLabel,
                                            bgColor = palette.softGoldBg,
                                            contentColor = palette.gold
                                        )
                                    }
                                }
                                Text(
                                    text = item.title,
                                    fontFamily = CalligraphyFontFamily,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    lineHeight = 34.sp
                                )
                            }
                        }
                    }

                    // 2- Virtue Card
                    item(key = "detail_virtue_card") {
                        DetailSectionCard(
                            sectionTitle = "الفضل",
                            accentColor = palette.gold,
                            palette = palette
                        ) {
                            Text(
                                text = item.virtueText,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 28.sp,
                                color = palette.textPrimary
                            )
                        }
                    }

                    // 3- Evidence Card
                    item(key = "detail_evidence_card") {
                        DetailSectionCard(
                            sectionTitle = "الدليل",
                            accentColor = palette.primaryGreen,
                            palette = palette
                        ) {
                            Text(
                                text = item.evidenceText,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 29.sp,
                                color = palette.textPrimary
                            )
                        }
                    }

                    // 4- Source & Hadith Grade Card
                    item(key = "detail_source_card") {
                        DetailSectionCard(
                            sectionTitle = "المصدر",
                            accentColor = palette.gold,
                            palette = palette
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "نوع الدليل:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = item.evidenceType,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primaryGreen
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "المرجع:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = item.source,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary
                                    )
                                }
                                if (item.hadithGrade.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.softGoldBg,
                                        border = BorderStroke(0.7.dp, palette.gold.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = "درجة الحديث أو الأثر: ${item.hadithGrade}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.gold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5- Tags
                    if (item.tags.isNotEmpty()) {
                        item(key = "detail_tags") {
                            DetailSectionCard(
                                sectionTitle = "التصنيفات",
                                accentColor = palette.primaryGreen,
                                palette = palette
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item.tags.forEach { tag ->
                                        VirtueBadgePill(
                                            text = "#$tag",
                                            bgColor = palette.softGreenBg,
                                            contentColor = palette.primaryGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6- Related Virtues Carousel
                    if (relatedItems.isNotEmpty()) {
                        item(key = "detail_related") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "فضائل مشابهة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(relatedItems, key = { "rel_${it.id}" }) { rel ->
                                        Surface(
                                            modifier = Modifier
                                                .width(220.dp)
                                                .clickable { onOpenRelated(rel.id) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = palette.card,
                                            border = BorderStroke(1.dp, palette.cardBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Star,
                                                        contentDescription = null,
                                                        tint = palette.gold,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = rel.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.primaryGreen,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Text(
                                                    text = rel.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.textPrimary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = rel.summaryText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7- Bottom Action Bar
                Surface(
                    color = palette.card,
                    tonalElevation = 4.dp,
                    border = BorderStroke(0.8.dp, palette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            DetailIconAction(
                                icon = if (item.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                label = if (item.favorite) "في المفضلة" else "المفضلة",
                                tint = if (item.favorite) Color(0xFFD64550) else palette.primaryGreen,
                                textColor = palette.textPrimary,
                                testTag = "virtue_detail_fav_action",
                                onClick = {
                                    pulseTrigger = true
                                    onToggleFavorite()
                                }
                            )
                            DetailIconAction(
                                icon = Icons.Filled.ContentCopy,
                                label = "نسخ النص",
                                tint = palette.primaryGreen,
                                textColor = palette.textPrimary,
                                testTag = "virtue_detail_copy_action",
                                onClick = onCopyText
                            )
                            DetailIconAction(
                                icon = Icons.Filled.Share,
                                label = "مشاركة",
                                tint = palette.gold,
                                textColor = palette.textPrimary,
                                testTag = "virtue_detail_share_action",
                                onClick = onShareClick
                            )
                            DetailIconAction(
                                icon = Icons.Filled.Notifications,
                                label = "إنشاء تذكير",
                                tint = palette.gold,
                                textColor = palette.textPrimary,
                                testTag = "virtue_detail_reminder_action",
                                onClick = onCreateReminderClick
                            )
                        }

                        val surahNum = item.surahNumber
                        if (surahNum != null) {
                            val ayahNum = item.ayahNumber
                            Button(
                                onClick = { onOpenSurahAyah(surahNum, ayahNum) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("virtue_detail_open_mushaf_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = if (ayahNum != null) Icons.Filled.LocationOn else Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (ayahNum != null) {
                                        "الانتقال للآية (${ArabicTextUtils.toArabicDigits(ayahNum)}) في المصحف"
                                    } else {
                                        "قراءة سورة ${item.surah} في المصحف"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    sectionTitle: String,
    accentColor: Color,
    palette: VirtuesPalette,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            content()
        }
    }
}

@Composable
private fun DetailIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    textColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1
        )
    }
}
