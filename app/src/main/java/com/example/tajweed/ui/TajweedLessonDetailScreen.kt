package com.example.tajweed.ui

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArabicFontChoice
import com.example.tajweed.TajweedCurriculum
import com.example.tajweed.TajweedLesson
import com.example.tajweed.TajweedUiState
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.components.SectionSidebarsToggleButton
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.quranTextStyle
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun TajweedLessonDetailScreen(
    uiState: TajweedUiState,
    arabicFont: ArabicFontChoice,
    onBack: () -> Unit,
    onSelectLesson: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSpeakPronunciation: (text: String, fallbackPlayAyah: (() -> Unit)?) -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onStartLessonQuiz: (TajweedLesson) -> Unit
) {
    val allLessons = uiState.allLessons
    val initialIndex = allLessons.indexOfFirst { it.id == uiState.openedLessonId }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { allLessons.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.openedLessonId) {
        val targetIdx = allLessons.indexOfFirst { it.id == uiState.openedLessonId }
        if (targetIdx >= 0 && targetIdx != pagerState.currentPage) {
            pagerState.animateScrollToPage(targetIdx)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                val settledLesson = allLessons.getOrNull(settled)
                if (settledLesson != null && settledLesson.id != uiState.openedLessonId) {
                    onSelectLesson(settledLesson.id)
                }
            }
    }

    val currentLesson = allLessons.getOrElse(pagerState.currentPage) { allLessons.first() }
    val isBookmarked = currentLesson.id in uiState.progress.bookmarkedLessonIds
    val isCompleted = currentLesson.id in uiState.progress.completedLessonIds

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tajweed_lesson_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentLesson.title,
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentLesson.category.shortTitle} • درس ${ArabicTextUtils.toArabicDigits(pagerState.currentPage + 1)} من ${ArabicTextUtils.toArabicDigits(allLessons.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionSidebarsToggleButton(
                            testTag = "tajweed_detail_sidebars_toggle_btn"
                        )
                        IconButton(
                            onClick = { onToggleBookmark(currentLesson.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tajweed_detail_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "حفظ في المفضلة",
                                tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        enabled = pagerState.currentPage > 0,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("السابق")
                    }

                    Button(
                        onClick = { onToggleCompleted(currentLesson.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) Color(0xFF2E9E6B) else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("tajweed_mark_complete_btn")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isCompleted) "تم إتمام الدرس" else "تحديد كمكتمل")
                    }

                    TextButton(
                        enabled = pagerState.currentPage < allLessons.lastIndex,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    ) {
                        Text("التالي")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) { pageIndex ->
                val lesson = allLessons[pageIndex]
                TajweedLessonPageContent(
                    lesson = lesson,
                    arabicFont = arabicFont,
                    onSpeakPronunciation = onSpeakPronunciation,
                    onPlaySurahAyah = onPlaySurahAyah,
                    onOpenSurahAyah = onOpenSurahAyah,
                    onStartLessonQuiz = { onStartLessonQuiz(lesson) },
                    onSelectLesson = onSelectLesson
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TajweedLessonPageContent(
    lesson: TajweedLesson,
    arabicFont: ArabicFontChoice,
    onSpeakPronunciation: (text: String, fallbackPlayAyah: (() -> Unit)?) -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onStartLessonQuiz: () -> Unit,
    onSelectLesson: (String) -> Unit
) {
    val quranFamily = arabicFont.toFontFamily()
    val relatedNext = TajweedCurriculum.lessonsForCategory(lesson.category)
        .filter { it.id != lesson.id }
        .take(2)

    LazyColumnWithReadingSidebars(
        sectionLabel = "الدرس",
        contentKey = "tajweed_lesson_${lesson.id}",
        modifier = Modifier.fillMaxSize(),
        listModifier = Modifier.testTag("tajweed_lesson_content_${lesson.id}"),
        topPadding = 16.dp,
        bottomPadding = 24.dp,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        testTagPrefix = "tajweed"
    ) {
        // 1. Definition & Visual Formula Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, lesson.colorKey.color.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(lesson.colorKey.color)
                            )
                            Text(
                                text = "لون الحكم في المصحف: ${lesson.colorKey.arabicName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = lesson.colorKey.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DifficultyPill(lesson.difficulty)
                    }

                    Text(
                        text = lesson.definition,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = lesson.colorKey.color.copy(alpha = 0.12f),
                        border = BorderStroke(0.8.dp, lesson.colorKey.color.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = lesson.visualRuleFormula,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // 2. Letters, Duration & Pronunciation Guide
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "الحروف والمقدار والنطق",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "الحروف: ${lesson.letters}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "المقدار: ${lesson.durationHarakat}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lesson.colorKey.color,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = lesson.pronunciationGuide,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Quranic Examples with Color Highlight + Audio Pronunciation
        item {
            Text(
                text = "أمثلة قرآنية وتطبيق صوتي",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        lesson.examples.forEachIndexed { idx, ex ->
            item(key = "${lesson.id}_ex_$idx") {
                val annotatedVerse = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = ex.arabicText,
                    baseColor = MaterialTheme.colorScheme.onSurface,
                    fontChoice = arabicFont,
                    enableTajweed = true
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = lesson.colorKey.color.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "موضع الشاهد: ${ex.highlightWord}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = lesson.colorKey.color,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "سورة ${ex.surahName} • آية ${ArabicTextUtils.toArabicDigits(ex.ayahNumber)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = annotatedVerse,
                            style = quranTextStyle(
                                fontFamily = quranFamily,
                                fontSize = 24.sp,
                                lineHeight = 42.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = ex.ruleNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSpeakPronunciation(ex.pronunciationTtsText) {
                                        onPlaySurahAyah(ex.surahNumber, ex.ayahNumber)
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("استماع للنطق")
                            }
                            Button(
                                onClick = { onPlaySurahAyah(ex.surahNumber, ex.ayahNumber) }
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تلاوة الآية")
                            }
                            TextButton(
                                onClick = { onOpenSurahAyah(ex.surahNumber, ex.ayahNumber) }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("فتح بالمصحف")
                            }
                        }
                    }
                }
            }
        }

        // 4. Tips & Common Mistakes
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                        Text("تلميحات تساعدك على الإتقان", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    lesson.tips.forEach { tip ->
                        Text("• $tip", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.32f),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                        Text("أخطاء شائعة احذرها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                    lesson.commonMistakes.forEach { mistake ->
                        Text("• $mistake", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // 5. "Did you know?" card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = AntiqueGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "هل تعلم؟",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = lesson.didYouKnow,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // 6. Short Lesson Quiz CTA
        item {
            Button(
                onClick = onStartLessonQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("tajweed_lesson_quiz_btn")
            ) {
                Icon(Icons.Filled.Quiz, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("اختبار قصير لهذا الدرس (${ArabicTextUtils.toArabicDigits(lesson.shortQuiz.size)} أسئلة)")
            }
        }

        // 7. Suggested Related Lessons
        if (relatedNext.isNotEmpty()) {
            item {
                Text(
                    text = "دروس مرتبطة في نفس الوحدة",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    relatedNext.forEach { nextLesson ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLesson(nextLesson.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(nextLesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                DifficultyPill(nextLesson.difficulty)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
