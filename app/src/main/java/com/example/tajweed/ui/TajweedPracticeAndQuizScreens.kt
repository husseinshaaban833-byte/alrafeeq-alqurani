package com.example.tajweed.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArabicFontChoice
import com.example.tajweed.TajweedCategory
import com.example.tajweed.TajweedPracticeQuestion
import com.example.tajweed.TajweedPracticeType
import com.example.tajweed.TajweedUiState
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.quranTextStyle
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedPracticeScreen(
    uiState: TajweedUiState,
    arabicFont: ArabicFontChoice,
    onSelectCategory: (TajweedCategory?) -> Unit,
    onSelectPracticeType: (TajweedPracticeType?) -> Unit,
    onRecordPracticeSuccess: (String) -> Unit,
    onStartUnitExam: (TajweedCategory) -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val selectedMcqOptions = remember { mutableStateMapOf<String, Int>() }
    val tappedWordIndices = remember { mutableStateMapOf<String, Int>() }

    LazyColumnWithReadingSidebars(
        sectionLabel = "التمارين",
        contentKey = "tajweed_practice_${uiState.selectedCategory}_${uiState.selectedPracticeType}",
        modifier = Modifier.fillMaxSize(),
        listModifier = Modifier.testTag("tajweed_practice_list"),
        topPadding = 16.dp,
        bottomPadding = 24.dp,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        testTagPrefix = "tajweed"
    ) {
        // Unit Comprehensive Exams Showcase
        item {
            Text(
                text = "الاختبارات الشاملة للوحدات",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TajweedCategory.entries.forEach { cat ->
                    val best = uiState.progress.quizBestScores["unit_${cat.name}"]
                    Surface(
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onStartUnitExam(cat) }
                            .testTag("tajweed_unit_exam_${cat.name.lowercase()}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = cat.shortTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = cat.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (best != null) "أعلى درجة: ${ArabicTextUtils.toArabicDigits(best)}%" else "ابدأ الاختبار الشامل",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Practice Type Filters
        item {
            Text(
                text = "تمارين التطبيق العملي التفاعلية",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedPracticeType == null,
                    onClick = { onSelectPracticeType(null) },
                    label = { Text("كل التمارين") }
                )
                TajweedPracticeType.entries.forEach { pType ->
                    FilterChip(
                        selected = uiState.selectedPracticeType == pType,
                        onClick = {
                            onSelectPracticeType(if (uiState.selectedPracticeType == pType) null else pType)
                        },
                        label = { Text(pType.arabicLabel) },
                        modifier = Modifier.testTag("tajweed_practice_type_${pType.name.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("كل الوحدات") }
                )
                TajweedCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = uiState.selectedCategory == cat,
                        onClick = {
                            onSelectCategory(if (uiState.selectedCategory == cat) null else cat)
                        },
                        label = { Text(cat.shortTitle) }
                    )
                }
            }
        }

        items(uiState.filteredPracticeQuestions, key = { it.id }) { q ->
            PracticeQuestionCard(
                question = q,
                arabicFont = arabicFont,
                selectedMcqIndex = selectedMcqOptions[q.id],
                tappedWordIndex = tappedWordIndices[q.id],
                alreadyEarned = q.id in uiState.progress.completedPracticeIds,
                onSelectMcqOption = { idx ->
                    selectedMcqOptions[q.id] = idx
                    if (idx == q.correctOptionIndex) {
                        onRecordPracticeSuccess(q.id)
                    }
                },
                onTapWord = { wordIdx ->
                    tappedWordIndices[q.id] = wordIdx
                    if (q.wordSegments.getOrNull(wordIdx)?.isTarget == true) {
                        onRecordPracticeSuccess(q.id)
                    }
                },
                onPlayAudio = { onPlaySurahAyah(q.surahNumber, q.ayahNumber) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeQuestionCard(
    question: TajweedPracticeQuestion,
    arabicFont: ArabicFontChoice,
    selectedMcqIndex: Int?,
    tappedWordIndex: Int?,
    alreadyEarned: Boolean,
    onSelectMcqOption: (Int) -> Unit,
    onTapWord: (Int) -> Unit,
    onPlayAudio: () -> Unit
) {
    val quranFamily = arabicFont.toFontFamily()
    val hasAnswered = when (question.type) {
        TajweedPracticeType.TAP_POSITION -> tappedWordIndex != null
        else -> selectedMcqIndex != null
    }
    val answeredCorrectly = when (question.type) {
        TajweedPracticeType.TAP_POSITION -> tappedWordIndex != null &&
            question.wordSegments.getOrNull(tappedWordIndex)?.isTarget == true
        else -> selectedMcqIndex == question.correctOptionIndex
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_practice_card_${question.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                hasAnswered && answeredCorrectly -> Color(0xFF2E9E6B)
                hasAnswered && !answeredCorrectly -> MaterialTheme.colorScheme.error
                else -> question.colorKey.color.copy(alpha = 0.55f)
            }
        )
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
                    color = question.colorKey.color.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when (question.type) {
                                TajweedPracticeType.TAP_POSITION -> Icons.Filled.TouchApp
                                TajweedPracticeType.AUDIO_DISCRIMINATION -> Icons.Filled.GraphicEq
                                TajweedPracticeType.MULTIPLE_CHOICE -> Icons.Filled.Quiz
                            },
                            contentDescription = null,
                            tint = question.colorKey.color,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = question.type.arabicLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = question.colorKey.color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (alreadyEarned || (hasAnswered && answeredCorrectly)) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "تم الحل بنجاح",
                        tint = Color(0xFF2E9E6B),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (question.type == TajweedPracticeType.AUDIO_DISCRIMINATION) {
                Button(
                    onClick = onPlayAudio,
                    modifier = Modifier.testTag("tajweed_audio_play_${question.id}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("استمع للتلاوة")
                }
            }

            if (question.type == TajweedPracticeType.TAP_POSITION) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    question.wordSegments.forEachIndexed { wIdx, segment ->
                        val isTapped = tappedWordIndex == wIdx
                        val showColors = tappedWordIndex != null
                        val bgColor = when {
                            !showColors -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            segment.isTarget -> Color(0xFF1F6E4E)
                            isTapped && !segment.isTarget -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                        val fgColor = when {
                            !showColors -> MaterialTheme.colorScheme.onSurface
                            segment.isTarget -> Color.White
                            isTapped && !segment.isTarget -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val annotatedWord = ArabicTextUtils.buildTajweedAnnotatedText(
                            text = segment.word,
                            baseColor = fgColor,
                            fontChoice = arabicFont,
                            enableTajweed = showColors && !segment.isTarget
                        )
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onTapWord(wIdx) }
                                .testTag("tajweed_word_${question.id}_$wIdx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(
                                1.dp,
                                if (isTapped) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = annotatedWord,
                                    style = quranTextStyle(
                                        fontFamily = quranFamily,
                                        fontSize = 22.sp,
                                        lineHeight = 34.sp,
                                        color = fgColor
                                    )
                                )
                            }
                        }
                    }
                }
                if (tappedWordIndex != null) {
                    val segFeedback = question.wordSegments.getOrNull(tappedWordIndex)?.explanation.orEmpty()
                    if (segFeedback.isNotBlank()) {
                        Text(
                            text = segFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (answeredCorrectly) Color(0xFF2E9E6B) else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                // Show full Ayah card cleanly
                val ayahAnnotated = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = question.ayahText,
                    baseColor = MaterialTheme.colorScheme.onSurface,
                    fontChoice = arabicFont,
                    enableTajweed = hasAnswered
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = ayahAnnotated,
                        style = quranTextStyle(
                            fontFamily = quranFamily,
                            fontSize = 22.sp,
                            lineHeight = 38.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.options.forEachIndexed { oIdx, option ->
                        val isSelected = selectedMcqIndex == oIdx
                        val isCorrect = oIdx == question.correctOptionIndex
                        val bg = when {
                            selectedMcqIndex == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            isCorrect -> Color(0xFF1F6E4E)
                            isSelected -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                        val fg = if (selectedMcqIndex != null && (isCorrect || isSelected)) Color.White
                        else MaterialTheme.colorScheme.onSurface

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(enabled = selectedMcqIndex == null) { onSelectMcqOption(oIdx) }
                                .testTag("tajweed_option_${question.id}_$oIdx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(text = option, style = MaterialTheme.typography.bodyMedium, color = fg)
                            }
                        }
                    }
                }
            }

            if (hasAnswered) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "التوضيح: ${question.explanation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TajweedQuizScreen(
    title: String,
    questions: List<TajweedPracticeQuestion>,
    arabicFont: ArabicFontChoice,
    onBack: () -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onSubmitScore: (correctCount: Int, totalCount: Int) -> Unit
) {
    var currentIdx by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions) { mutableStateOf<Int?>(null) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }
    var finished by remember(questions) { mutableStateOf(false) }

    val safeQuestions = questions.ifEmpty { emptyList() }
    val currentQ = safeQuestions.getOrNull(currentIdx)
    val quranFamily = arabicFont.toFontFamily()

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tajweed_quiz_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "إغلاق الاختبار",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = title,
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 21.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("tajweed_quiz_root"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (finished || currentQ == null) {
                    val total = safeQuestions.size.coerceAtLeast(1)
                    val percent = (correctCount * 100) / total
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, AntiqueGold)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = if (percent >= 70) "أحسنت! نتيجة مشرّفة" else "استمر في المراجعة",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "أجبت إجابة صحيحة عن ${ArabicTextUtils.toArabicDigits(correctCount)} من ${ArabicTextUtils.toArabicDigits(total)} (${ArabicTextUtils.toArabicDigits(percent)}%)",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tajweed_quiz_finish_btn")
                            ) {
                                Text("العودة إلى الدليل")
                            }
                        }
                    }
                } else {
                    val progressFrac = (currentIdx + 1).toFloat() / safeQuestions.size.toFloat()
                    Text(
                        text = "السؤال ${ArabicTextUtils.toArabicDigits(currentIdx + 1)} من ${ArabicTextUtils.toArabicDigits(safeQuestions.size)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = AntiqueGold
                    )

                    Text(
                        text = currentQ.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val annotatedVerse = ArabicTextUtils.buildTajweedAnnotatedText(
                        text = currentQ.ayahText,
                        baseColor = MaterialTheme.colorScheme.onSurface,
                        fontChoice = arabicFont,
                        enableTajweed = selectedOption != null
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = annotatedVerse,
                                style = quranTextStyle(
                                    fontFamily = quranFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 40.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            OutlinedButton(
                                onClick = { onPlaySurahAyah(currentQ.surahNumber, currentQ.ayahNumber) }
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("استماع للآية")
                            }
                        }
                    }

                    currentQ.options.forEachIndexed { oIdx, option ->
                        val isSelected = selectedOption == oIdx
                        val isCorrect = oIdx == currentQ.correctOptionIndex
                        val bg = when {
                            selectedOption == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            isCorrect -> Color(0xFF1F6E4E)
                            isSelected -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                        val fg = if (selectedOption != null && (isCorrect || isSelected)) Color.White
                        else MaterialTheme.colorScheme.onSurface

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(enabled = selectedOption == null) {
                                    selectedOption = oIdx
                                    if (oIdx == currentQ.correctOptionIndex) {
                                        correctCount++
                                    }
                                }
                                .testTag("tajweed_quiz_opt_$oIdx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(0.8.dp, if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outline)
                        ) {
                            Box(
                                modifier = Modifier.padding(14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(text = option, color = fg, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    if (selectedOption != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = currentQ.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Button(
                            onClick = {
                                if (currentIdx < safeQuestions.lastIndex) {
                                    currentIdx++
                                    selectedOption = null
                                } else {
                                    onSubmitScore(correctCount, safeQuestions.size)
                                    finished = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tajweed_quiz_next_btn")
                        ) {
                            Text(if (currentIdx < safeQuestions.lastIndex) "السؤال التالي" else "إنهاء وعرض النتيجة")
                        }
                    }
                }
            }
        }
    }
}
