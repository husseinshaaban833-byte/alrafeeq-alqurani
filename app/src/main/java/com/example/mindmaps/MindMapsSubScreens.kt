package com.example.mindmaps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.QuranCatalog
import com.example.ui.theme.AntiqueGold
import com.example.util.ArabicTextUtils

@Composable
internal fun MindMapSurahIndexSection(
    maps: List<SurahMindMap>,
    searchQuery: String,
    onlyApproved: Boolean,
    selectedSurahNumber: Int,
    reviewSessionsCompleted: Int,
    masteryCount: Int,
    onSearchChange: (String) -> Unit,
    onToggleOnlyApproved: (Boolean) -> Unit,
    onSelectSurah: (Int) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    val approvedCount = remember(maps) { maps.count { it.isApproved } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Stats & Achievements summary card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("المعتمدة", ArabicTextUtils.toArabicDigits(approvedCount))
                StatItem("الإجمالي", ArabicTextUtils.toArabicDigits(QuranCatalog.surahs.size))
                StatItem("المقاطع المقيّمة", ArabicTextUtils.toArabicDigits(masteryCount))
                StatItem("المراجعات", ArabicTextUtils.toArabicDigits(reviewSessionsCompleted))
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mind_map_search_input"),
            placeholder = { Text("ابحث في السور أو المحاور أو المصادر المعتمدة...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !onlyApproved,
                onClick = { onToggleOnlyApproved(false) },
                label = { Text("جميع السور (١١٤)") }
            )
            FilterChip(
                selected = onlyApproved,
                onClick = { onToggleOnlyApproved(true) },
                label = { Text("المعتمدة فقط") }
            )
        }

        maps.forEach { map ->
            val isSelected = map.surahNumber == selectedSurahNumber
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSurah(map.surahNumber) }
                    .testTag("mind_map_surah_item_${map.surahNumber}"),
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 0.9.dp,
                    color = if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ArabicTextUtils.toArabicDigits(map.surahNumber),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "سورة ${map.arabicName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            ReviewStatusChip(map.reviewStatus)
                        }
                        Text(
                            text = "${map.revelationType} • ${ArabicTextUtils.toArabicDigits(map.ayahCount)} آية • ${map.objective}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            map.primaryCategories.forEach { cat ->
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(cat.colorForTheme(isDark))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GrandQuranMapSection(
    clusters: List<GrandQuranCluster>,
    allMapsByNumber: Map<Int, SurahMindMap>,
    onSelectSurah: (Int) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "خريطة القرآن الكبرى (١١٤ سورة)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "توزيع موضوعي تنظيمي يجمع سور المصحف في مجموعات مترابطة لتسهيل الرؤية الكلية، اضغط على أي سورة لفتح خريطتها.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        clusters.forEach { cluster ->
            val color = cluster.category.colorForTheme(isDark)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, color.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Text(
                            text = cluster.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = cluster.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cluster.surahNumbers.forEach { num ->
                            val surah = allMapsByNumber[num] ?: return@forEach
                            val approved = surah.isApproved
                            Surface(
                                modifier = Modifier
                                    .clickable { onSelectSurah(num) }
                                    .testTag("grand_map_surah_$num"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (approved) color.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = if (approved) 1.2.dp else 0.7.dp,
                                    color = if (approved) color else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(num)}. ${surah.arabicName}" + if (approved) " ✓" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (approved) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HafizReviewSection(
    map: SurahMindMap,
    revealedIds: Set<String>,
    masteryByPassageId: Map<String, MasteryLevel>,
    onlyNeedsReview: Boolean,
    quizQuestions: List<MindMapQuizQuestion>,
    onToggleReveal: (String) -> Unit,
    onToggleOnlyNeedsReview: (Boolean) -> Unit,
    onSetMastery: (String, MasteryLevel) -> Unit,
    onPlayPassage: (Int, Int) -> Unit,
    onJumpToAyah: (Int, Int) -> Unit
) {
    val selectedAnswers = remember(map.surahNumber) { mutableStateMapOf<String, Int>() }
    val allEntries = remember(map) {
        map.axes.flatMap { axis ->
            axis.subTopics.flatMap { sub ->
                sub.passages.map { passage -> axis to passage }
            }
        }
    }
    val visibleEntries = if (onlyNeedsReview) {
        allEntries.filter { (_, p) -> masteryByPassageId[p.id] == MasteryLevel.NEEDS_REVIEW }
    } else {
        allEntries
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
        ) {
            Text(
                text = MindMapDisclaimers.HAFIZ_REMINDER,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !onlyNeedsReview,
                onClick = { onToggleOnlyNeedsReview(false) },
                label = { Text("كل المقاطع (${ArabicTextUtils.toArabicDigits(allEntries.size)})") }
            )
            FilterChip(
                selected = onlyNeedsReview,
                onClick = { onToggleOnlyNeedsReview(true) },
                label = {
                    val count = allEntries.count { (_, p) -> masteryByPassageId[p.id] == MasteryLevel.NEEDS_REVIEW }
                    Text("تحتاج مراجعة (${ArabicTextUtils.toArabicDigits(count)})")
                }
            )
        }

        if (visibleEntries.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "لا توجد مقاطع موسومة بـ «يحتاج مراجعة» حالياً في سورة ${map.arabicName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        visibleEntries.forEach { (axis, passage) ->
            val revealed = passage.id in revealedIds
            val mastery = masteryByPassageId[passage.id] ?: MasteryLevel.UNRATED
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${axis.title} — الآيات ${ArabicTextUtils.toArabicDigits(passage.startAyah)}" +
                                    if (passage.endAyah > passage.startAyah) "–${ArabicTextUtils.toArabicDigits(passage.endAyah)}" else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = passage.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleReveal(passage.id) }) {
                            Icon(
                                imageVector = if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (revealed) "إخفاء التفاصيل" else "إظهار التفاصيل"
                            )
                        }
                    }

                    if (revealed) {
                        Text(
                            text = passage.tafsirSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "المصدر: ${passage.tafsirSource}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (passage.benefits.isNotEmpty()) {
                            Text(
                                text = "الفوائد: ${passage.benefits.joinToString(" • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "التفاصيل مخفية لاختبار الاستحضار — اضغط على أيقونة العين بعد التسميع من حفظك.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(MasteryLevel.MASTERED, MasteryLevel.AVERAGE, MasteryLevel.NEEDS_REVIEW).forEach { level ->
                            val selected = mastery == level
                            FilterChip(
                                selected = selected,
                                onClick = { onSetMastery(passage.id, level) },
                                label = { Text(level.arabicLabel) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onPlayPassage(map.surahNumber, passage.startAyah) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("استماع للمقطع")
                        }
                        TextButton(onClick = { onJumpToAyah(map.surahNumber, passage.startAyah) }) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("فتح في المصحف")
                        }
                    }
                }
            }
        }

        if (quizQuestions.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "أسئلة مراجعة سريعة (مستنبطة من العناوين المعتمدة فقط)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            quizQuestions.forEach { q ->
                val chosen = selectedAnswers[q.id]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        q.options.forEachIndexed { idx, opt ->
                            val isCorrect = idx == q.correctIndex
                            val isChosen = chosen == idx
                            val bg = when {
                                chosen == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                isCorrect -> Color(0xFF1B5E3A)
                                isChosen -> Color(0xFF8C252E)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                            val fg = if (chosen != null && (isCorrect || isChosen)) Color.White else MaterialTheme.colorScheme.onSurface
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = chosen == null) { selectedAnswers[q.id] = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = bg
                            ) {
                                Text(opt, modifier = Modifier.padding(12.dp), color = fg, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (chosen != null) {
                            Text("المرجع: ${q.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SurahComparisonSection(
    comparison: SurahComparisonResult,
    onChangeLeft: (Int) -> Unit,
    onChangeRight: (Int) -> Unit,
    onOpenMap: (Int) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    val featured = remember { listOf(1, 18, 36, 55, 67, 103, 112, 113, 114) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("المقارنة الموضوعية بين سورتين", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text("اختر السورة الأولى:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    featured.forEach { n ->
                        val info = QuranCatalog.getSurah(n)
                        FilterChip(
                            selected = comparison.left.surahNumber == n,
                            onClick = { onChangeLeft(n) },
                            label = { Text(info.arabicName) }
                        )
                    }
                }
                Text("اختر السورة الثانية:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    featured.forEach { n ->
                        val info = QuranCatalog.getSurah(n)
                        FilterChip(
                            selected = comparison.right.surahNumber == n,
                            onClick = { onChangeRight(n) },
                            label = { Text(info.arabicName) }
                        )
                    }
                }
            }
        }

        // Side-by-side Objectives
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompareSurahCard(comparison.left, Modifier.weight(1f), onOpenMap)
            CompareSurahCard(comparison.right, Modifier.weight(1f), onOpenMap)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("المحاور المشتركة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (comparison.sharedCategories.isEmpty()) {
                    Text(
                        "لا توجد فئات تنظيمية مشتركة ظاهرة بين الخريطتين المختارتين.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        comparison.sharedCategories.forEach { cat ->
                            val c = cat.colorForTheme(isDark)
                            Surface(shape = RoundedCornerShape(10.dp), color = c.copy(alpha = 0.16f)) {
                                Text(cat.arabicLabel, color = c, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (comparison.directLinks.isNotEmpty()) {
                    HorizontalDivider()
                    Text("الروابط الموثقة بين السورتين:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    comparison.directLinks.forEach { link ->
                        Text(
                            text = "• ${link.linkSummary}\n  المصدر: ${link.source}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareSurahCard(map: SurahMindMap, modifier: Modifier, onOpenMap: (Int) -> Unit) {
    Surface(
        modifier = modifier.clickable { onOpenMap(map.surahNumber) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("سورة ${map.arabicName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("${map.revelationType} • ${ArabicTextUtils.toArabicDigits(map.ayahCount)} آية", style = MaterialTheme.typography.labelSmall)
            Text(map.objective, style = MaterialTheme.typography.bodySmall, maxLines = 4, overflow = TextOverflow.Ellipsis)
            ReviewStatusChip(map.reviewStatus)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScientificReviewCmsSection(
    currentMap: SurahMindMap,
    activeRole: EditorialRole,
    onSelectRole: (EditorialRole) -> Unit,
    onUpdateStatus: (Int, MindMapReviewStatus) -> Unit,
    onEditAxis: (String, String, String) -> Unit
) {
    var editingAxis by remember { mutableStateOf<MindMapAxis?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("لوحة المراجعة العلمية وإدارة المحتوى", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "لا تُنشر أي خريطة كـ «معتمدة» إلا بصلاحية «مراجع علمي» أو «مشرف» وبعد توثيق المصدر.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("الدور النشط:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialRole.entries.forEach { role ->
                        FilterChip(
                            selected = activeRole == role,
                            onClick = { onSelectRole(role) },
                            label = { Text(role.arabicLabel) }
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حالة سورة ${currentMap.arabicName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ReviewStatusChip(currentMap.reviewStatus)
                }
                if (currentMap.reviewerNote.isNotBlank()) {
                    Text(currentMap.reviewerNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MindMapReviewStatus.entries.forEach { status ->
                        FilterChip(
                            selected = currentMap.reviewStatus == status,
                            onClick = { onUpdateStatus(currentMap.surahNumber, status) },
                            label = { Text(status.arabicLabel) }
                        )
                    }
                }
            }
        }

        currentMap.axes.forEach { axis ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(axis.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("المصدر: ${axis.tafsirSource}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("${axis.category.arabicLabel} • ${ArabicTextUtils.toArabicDigits(axis.totalPassages)} مقاطع", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { editingAxis = axis }) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل بيانات المحور")
                    }
                }
            }
        }
    }

    editingAxis?.let { axis ->
        var title by remember(axis.id) { mutableStateOf(axis.title) }
        var source by remember(axis.id) { mutableStateOf(axis.tafsirSource) }
        AlertDialog(
            onDismissRequest = { editingAxis = null },
            title = { Text("تحديث المحور وتوثيق المصدر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان المحور") },
                        singleLine = false
                    )
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        label = { Text("مصدر التفسير المعتمد") },
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onEditAxis(axis.id, title, source)
                    editingAxis = null
                }) {
                    Text("حفظ التعديل")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingAxis = null }) { Text("إلغاء") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun PassageDetailBottomSheet(
    surahNumber: Int,
    surahName: String,
    axis: MindMapAxis,
    passage: MindMapPassage,
    mastery: MasteryLevel,
    onDismiss: () -> Unit,
    onPlayPassage: (Int, Int) -> Unit,
    onJumpToAyah: (Int, Int) -> Unit,
    onSetMastery: (MasteryLevel) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    val accent = passage.category.colorForTheme(isDark)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.16f)) {
                    Text(
                        text = passage.category.arabicLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "سورة $surahName • الآيات ${ArabicTextUtils.toArabicDigits(passage.startAyah)}" +
                        if (passage.endAyah > passage.startAyah) "–${ArabicTextUtils.toArabicDigits(passage.endAyah)}" else "",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(passage.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("المحور: ${axis.title}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Level 4: Documented Tafsir Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ملخص تفسيري موثق", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(passage.tafsirSummary, style = MaterialTheme.typography.bodyMedium)
                    Text("المصدر: ${passage.tafsirSource}", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.SemiBold)
                }
            }

            if (passage.educationalSummary.isNotBlank()) {
                Text("تلخيص تعليمي (غير قرآني): ${passage.educationalSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Level 5: Guidance & Benefits
            if (passage.benefits.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("الفوائد والهدايات المستنبطة:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    passage.benefits.forEach { benefit ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                            Text(benefit, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Text("تقييم استيعاب المقطع:", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(MasteryLevel.MASTERED, MasteryLevel.AVERAGE, MasteryLevel.NEEDS_REVIEW).forEach { level ->
                    FilterChip(
                        selected = mastery == level,
                        onClick = { onSetMastery(level) },
                        label = { Text(level.arabicLabel) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onPlayPassage(surahNumber, passage.startAyah)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استماع للتلاوة")
                }
                OutlinedButton(
                    onClick = {
                        onJumpToAyah(surahNumber, passage.startAyah)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فتح الآيات")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun ReviewStatusChip(status: MindMapReviewStatus) {
    val bg = when (status) {
        MindMapReviewStatus.APPROVED -> Color(0xFF2E7D32).copy(alpha = 0.16f)
        MindMapReviewStatus.IN_REVIEW -> Color(0xFFB8860B).copy(alpha = 0.18f)
        MindMapReviewStatus.DRAFT -> Color(0xFF546E7A).copy(alpha = 0.18f)
    }
    val fg = when (status) {
        MindMapReviewStatus.APPROVED -> Color(0xFF2E7D32)
        MindMapReviewStatus.IN_REVIEW -> Color(0xFF9E6B00)
        MindMapReviewStatus.DRAFT -> Color(0xFF546E7A)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = status.arabicLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
