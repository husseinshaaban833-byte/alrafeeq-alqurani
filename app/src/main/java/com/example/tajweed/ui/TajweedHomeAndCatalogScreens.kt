package com.example.tajweed.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.husseinshaaban.rafiqquran.R
import com.example.tajweed.TajweedCategory
import com.example.tajweed.TajweedCurriculum
import com.example.tajweed.TajweedDifficulty
import com.example.tajweed.TajweedLesson
import com.example.tajweed.TajweedUiState
import com.example.ui.components.GoldCircularProgressRing
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.SoftGold
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

@Composable
fun TajweedHomeScreen(
    uiState: TajweedUiState,
    onSearchChange: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onJumpToLessons: () -> Unit,
    onJumpToPractice: () -> Unit,
    onJumpToReference: () -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val searchResults = if (uiState.searchQuery.isNotBlank()) uiState.filteredLessons else emptyList()

    LazyColumnWithReadingSidebars(
        sectionLabel = "التجويد",
        contentKey = "tajweed_home_${uiState.searchQuery.isNotBlank()}",
        modifier = Modifier.fillMaxSize(),
        listModifier = Modifier.testTag("tajweed_home_list"),
        topPadding = 16.dp,
        bottomPadding = 24.dp,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        testTagPrefix = "tajweed"
    ) {
        // 1. Hero Card with custom illustration + overall completion ring
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tajweed_hero_1797409240629),
                        contentDescription = "تعلم أحكام التجويد",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE80A362B),
                                        Color(0xD60C4738),
                                        Color(0xB80A362B)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "دليل أحكام التجويد",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = WarmIvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "اتقان تلاوة كتاب الله بتطبيق عملي وتدريب صوتي ومرجع ملوّن",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmIvoryText.copy(alpha = 0.86f)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            GoldCircularProgressRing(
                                progressPercent = uiState.completionPercent,
                                size = 76.dp
                            )
                        }

                        LinearProgressIndicator(
                            progress = { uiState.completionFraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = SoftGold,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أتممت ${ArabicTextUtils.toArabicDigits(uiState.progress.completedLessonIds.size)} من ${ArabicTextUtils.toArabicDigits(uiState.allLessons.size)} درساً",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftGold
                            )
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits(uiState.progress.unlockedBadgeIds.size)} شارة • ${ArabicTextUtils.toArabicDigits(uiState.progress.totalPoints)} نقطة",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmIvoryText.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Fast Search Bar
        item {
            TajweedSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                testTag = "tajweed_home_search"
            )
        }

        if (uiState.searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "نتائج البحث (${ArabicTextUtils.toArabicDigits(searchResults.size)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            if (searchResults.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("لم نجد حكماً مطابقاً لـ «${uiState.searchQuery}»")
                            OutlinedButton(onClick = { onSearchChange("") }) {
                                Text("عرض الدليل كاملاً")
                            }
                        }
                    }
                }
            } else {
                items(searchResults, key = { it.id }) { lesson ->
                    TajweedLessonCard(
                        lesson = lesson,
                        completed = lesson.id in uiState.progress.completedLessonIds,
                        bookmarked = lesson.id in uiState.progress.bookmarkedLessonIds,
                        onClick = { onOpenLesson(lesson.id) },
                        onToggleBookmark = { onToggleBookmark(lesson.id) }
                    )
                }
            }
        } else {
            // 3. Continue Learning Section
            item {
                val resumeLesson = uiState.lastVisitedLesson ?: uiState.allLessons.first()
                val hasPrevious = uiState.lastVisitedLesson != null
                Text(
                    text = "متابعة التعلم",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLesson(resumeLesson.id) }
                        .testTag("tajweed_continue_learning_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, resumeLesson.colorKey.color.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(resumeLesson.colorKey.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = resumeLesson.title,
                                tint = resumeLesson.colorKey.color
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (hasPrevious) "آخر درس تمت زيارته" else "ابدأ رحلتك في التجويد",
                                style = MaterialTheme.typography.labelMedium,
                                color = resumeLesson.colorKey.color,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = resumeLesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = resumeLesson.shortDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onOpenLesson(resumeLesson.id) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (hasPrevious) "متابعة" else "ابدأ")
                        }
                    }
                }
            }

            // Quick Actions Shortcuts Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "كل الأحكام",
                        subtitle = "${ArabicTextUtils.toArabicDigits(uiState.allLessons.size)} درساً",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        modifier = Modifier.weight(1f),
                        testTag = "tajweed_quick_lessons",
                        onClick = onJumpToLessons
                    )
                    QuickActionTile(
                        title = "التطبيق العملي",
                        subtitle = "تمارين واختبارات",
                        icon = Icons.Filled.Quiz,
                        modifier = Modifier.weight(1f),
                        testTag = "tajweed_quick_practice",
                        onClick = onJumpToPractice
                    )
                    QuickActionTile(
                        title = "المرجع السريع",
                        subtitle = "جدول الألوان",
                        icon = Icons.Filled.TableChart,
                        modifier = Modifier.weight(1f),
                        testTag = "tajweed_quick_reference",
                        onClick = onJumpToReference
                    )
                }
            }

            // 4. Most Studied Rules
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "الأحكام الأكثر دراسة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.mostStudiedLessons, key = { it.id }) { lesson ->
                        Surface(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onOpenLesson(lesson.id) }
                                .testTag("tajweed_popular_${lesson.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, lesson.colorKey.color.copy(alpha = 0.45f))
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
                                    DifficultyPill(lesson.difficulty)
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(lesson.colorKey.color)
                                    )
                                }
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = lesson.shortDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. Suggested Next Lessons
            item {
                Text(
                    text = "دروس مقترحة لتقدمك",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            items(uiState.suggestedLessons, key = { "sug_${it.id}" }) { lesson ->
                TajweedLessonCard(
                    lesson = lesson,
                    completed = lesson.id in uiState.progress.completedLessonIds,
                    bookmarked = lesson.id in uiState.progress.bookmarkedLessonIds,
                    onClick = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson.id) }
                )
            }

            // 6. Motivational Badges Strip
            item {
                Text(
                    text = "الشارات التحفيزية والإنجازات",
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
                    TajweedCurriculum.badges.forEach { badge ->
                        val unlocked = badge.id in uiState.progress.unlockedBadgeIds
                        Surface(
                            modifier = Modifier.width(172.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (unlocked) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Verified,
                                        contentDescription = badge.title,
                                        tint = if (unlocked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedLessonsListScreen(
    uiState: TajweedUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (TajweedCategory?) -> Unit,
    onSelectDifficulty: (TajweedDifficulty?) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onStartUnitExam: (TajweedCategory) -> Unit
) {
    LazyColumnWithReadingSidebars(
        sectionLabel = "الدروس",
        contentKey = "tajweed_lessons_${uiState.selectedCategory}_${uiState.selectedDifficulty}_${uiState.showBookmarkedOnly}",
        modifier = Modifier.fillMaxSize(),
        listModifier = Modifier.testTag("tajweed_lessons_list"),
        topPadding = 16.dp,
        bottomPadding = 24.dp,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        testTagPrefix = "tajweed"
    ) {
        item {
            TajweedSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                testTag = "tajweed_lessons_search"
            )
        }

        // Category Filter Row
        item {
            Text(
                text = "تصفية حسب الفئة",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("جميع الفئات") }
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

        // Difficulty & Bookmarked Filter Row
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedDifficulty == null,
                    onClick = { onSelectDifficulty(null) },
                    label = { Text("كل المستويات") }
                )
                TajweedDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = uiState.selectedDifficulty == diff,
                        onClick = {
                            onSelectDifficulty(if (uiState.selectedDifficulty == diff) null else diff)
                        },
                        label = { Text(diff.arabicLabel) },
                        modifier = Modifier.testTag("tajweed_diff_${diff.name.lowercase()}")
                    )
                }
                FilterChip(
                    selected = uiState.showBookmarkedOnly,
                    onClick = onToggleBookmarkedOnly,
                    leadingIcon = {
                        Icon(
                            imageVector = if (uiState.showBookmarkedOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("المفضلة") }
                )
            }
        }

        // If a category is selected, offer instant Comprehensive Unit Exam CTA
        uiState.selectedCategory?.let { cat ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.arabicTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val best = uiState.progress.quizBestScores["unit_${cat.name}"]
                            Text(
                                text = if (best != null) "أعلى نتيجة في الاختبار الشامل: ${ArabicTextUtils.toArabicDigits(best)}%"
                                else "اختبر فهمك لجميع دروس هذه الوحدة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onStartUnitExam(cat) }) {
                            Text("اختبار الوحدة")
                        }
                    }
                }
            }
        }

        if (uiState.filteredLessons.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("لا توجد دروس مطابقة للتصفية الحالية")
                        OutlinedButton(
                            onClick = {
                                onSearchChange("")
                                onSelectCategory(null)
                                onSelectDifficulty(null)
                            }
                        ) {
                            Text("إعادة ضبط التصفية")
                        }
                    }
                }
            }
        } else {
            items(uiState.filteredLessons, key = { it.id }) { lesson ->
                TajweedLessonCard(
                    lesson = lesson,
                    completed = lesson.id in uiState.progress.completedLessonIds,
                    bookmarked = lesson.id in uiState.progress.bookmarkedLessonIds,
                    onClick = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson.id) }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
internal fun TajweedLessonCard(
    lesson: TajweedLesson,
    completed: Boolean,
    bookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("tajweed_lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (completed) 1.2.dp else 0.9.dp,
            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(lesson.colorKey.color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(lesson.colorKey.color)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (completed) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "درس مكتمل",
                            tint = Color(0xFF2E9E6B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = lesson.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DifficultyPill(lesson.difficulty)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = lesson.category.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tajweed_bookmark_${lesson.id}")
            ) {
                Icon(
                    imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (bookmarked) "إزالة من المفضلة" else "حفظ في المفضلة",
                    tint = if (bookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun DifficultyPill(difficulty: TajweedDifficulty) {
    val (bg, fg) = when (difficulty) {
        TajweedDifficulty.BEGINNER -> Color(0xFF1F7A5A).copy(alpha = 0.16f) to Color(0xFF1F7A5A)
        TajweedDifficulty.INTERMEDIATE -> Color(0xFFD98A2B).copy(alpha = 0.16f) to Color(0xFFC27216)
        TajweedDifficulty.ADVANCED -> Color(0xFF8B5CF6).copy(alpha = 0.16f) to Color(0xFF7C4DFF)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = difficulty.arabicLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TajweedSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    testTag: String
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("ابحث عن أي حكم أو حرف أو مثال...") },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "بحث", tint = AntiqueGold)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AntiqueGold,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
