package com.example.tajweed.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.husseinshaaban.rafiqquran.R
import com.example.data.model.ArabicFontChoice
import com.example.tajweed.TajweedGuideTab
import com.example.tajweed.TajweedViewModel
import com.example.ui.components.ProvideSectionSidebarSettings
import com.example.ui.components.SectionSidebarsToggleButton
import com.example.ui.components.rememberSectionSidebarSettings
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun TajweedGuideScaffoldScreen(
    tajweedViewModel: TajweedViewModel,
    arabicFont: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    onBack: () -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val uiState by tajweedViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val sidebarSettings = rememberSectionSidebarSettings()

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            tajweedViewModel.clearStatusBanner()
        }
    }

    ProvideSectionSidebarSettings(sidebarSettings) {
    when {
        uiState.activeQuizKey != null -> {
            BackHandler { tajweedViewModel.closeQuiz() }
            TajweedQuizScreen(
                title = uiState.activeQuizTitle ?: "اختبار التجويد",
                questions = uiState.activeQuizQuestions,
                arabicFont = arabicFont,
                onBack = { tajweedViewModel.closeQuiz() },
                onPlaySurahAyah = onPlaySurahAyah,
                onSubmitScore = { correct, total ->
                    tajweedViewModel.submitQuizResult(correct, total)
                }
            )
            return@ProvideSectionSidebarSettings
        }

        uiState.openedLessonId != null -> {
            BackHandler { tajweedViewModel.closeLesson() }
            TajweedLessonDetailScreen(
                uiState = uiState,
                arabicFont = arabicFont,
                onBack = { tajweedViewModel.closeLesson() },
                onSelectLesson = { tajweedViewModel.openLesson(it) },
                onToggleCompleted = { tajweedViewModel.toggleLessonCompleted(it) },
                onToggleBookmark = { tajweedViewModel.toggleBookmark(it) },
                onSpeakPronunciation = { text, fallback ->
                    tajweedViewModel.speakPronunciation(text, fallback)
                },
                onPlaySurahAyah = onPlaySurahAyah,
                onOpenSurahAyah = onOpenSurahAyah,
                onStartLessonQuiz = { lesson -> tajweedViewModel.openShortLessonQuiz(lesson) }
            )
            return@ProvideSectionSidebarSettings
        }
    }

    BackHandler {
        if (uiState.activeTab != TajweedGuideTab.HOME) {
            tajweedViewModel.selectTab(TajweedGuideTab.HOME)
        } else {
            onBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("tajweed_guide_root"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // Header Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("tajweed_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "العودة لقائمة المزيد",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Image(
                                    painter = painterResource(id = R.drawable.ic_tajweed_guide),
                                    contentDescription = "أيقونة دليل أحكام التجويد",
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "دليل أحكام التجويد",
                                    fontFamily = CalligraphyFontFamily,
                                    fontSize = 23.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                SectionSidebarsToggleButton(
                                    testTag = "tajweed_sidebars_toggle_btn"
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = "النقاط",
                                            tint = AntiqueGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${ArabicTextUtils.toArabicDigits(uiState.progress.totalPoints)} نقطة",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        val selectedTabIdx = uiState.activeTab.ordinal
                        TabRow(
                            selectedTabIndex = selectedTabIdx,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIdx]),
                                    height = 3.dp,
                                    color = AntiqueGold
                                )
                            }
                        ) {
                            TajweedGuideTab.entries.forEach { tab ->
                                Tab(
                                    selected = uiState.activeTab == tab,
                                    onClick = { tajweedViewModel.selectTab(tab) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("tajweed_tab_${tab.name.lowercase()}"),
                                    text = {
                                        Text(
                                            text = tab.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (uiState.activeTab == tab) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.activeTab) {
                        TajweedGuideTab.HOME -> TajweedHomeScreen(
                            uiState = uiState,
                            onSearchChange = tajweedViewModel::updateSearchQuery,
                            onOpenLesson = tajweedViewModel::openLesson,
                            onJumpToLessons = { tajweedViewModel.selectTab(TajweedGuideTab.LESSONS) },
                            onJumpToPractice = { tajweedViewModel.selectTab(TajweedGuideTab.PRACTICE) },
                            onJumpToReference = { tajweedViewModel.selectTab(TajweedGuideTab.REFERENCE) },
                            onToggleBookmark = tajweedViewModel::toggleBookmark
                        )

                        TajweedGuideTab.LESSONS -> TajweedLessonsListScreen(
                            uiState = uiState,
                            onSearchChange = tajweedViewModel::updateSearchQuery,
                            onSelectCategory = tajweedViewModel::selectCategory,
                            onSelectDifficulty = tajweedViewModel::selectDifficulty,
                            onToggleBookmarkedOnly = tajweedViewModel::toggleBookmarkedOnly,
                            onOpenLesson = tajweedViewModel::openLesson,
                            onToggleBookmark = tajweedViewModel::toggleBookmark,
                            onStartUnitExam = tajweedViewModel::openUnitComprehensiveExam
                        )

                        TajweedGuideTab.PRACTICE -> TajweedPracticeScreen(
                            uiState = uiState,
                            arabicFont = arabicFont,
                            onSelectCategory = tajweedViewModel::selectCategory,
                            onSelectPracticeType = tajweedViewModel::selectPracticeType,
                            onRecordPracticeSuccess = tajweedViewModel::recordPracticeSuccess,
                            onStartUnitExam = tajweedViewModel::openUnitComprehensiveExam,
                            onPlaySurahAyah = onPlaySurahAyah
                        )

                        TajweedGuideTab.REFERENCE -> TajweedQuickReferenceScreen(
                            uiState = uiState,
                            arabicFont = arabicFont,
                            onOpenLesson = tajweedViewModel::openLesson,
                            onToggleBookmark = tajweedViewModel::toggleBookmark
                        )
                    }
                }
            }
        }
    }
    }
}
