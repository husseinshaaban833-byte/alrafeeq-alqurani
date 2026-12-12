package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.AiUiState
import com.example.data.local.QuranCatalog
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.Ayah
import com.example.data.model.BookmarkType
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingDisplayMode
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.AyahRosetteBadge
import com.example.ui.components.IslamicOrnamentalFrame
import com.example.ui.components.SurahHeaderCartouche
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TafsirFontFamily
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.toPalette
import com.example.util.ArabicTextUtils
import com.example.util.PrayerTimesCalculator
import com.example.util.ShareCardHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MushafScreen(
    viewModel: QuranViewModel,
    onOpenIndex: () -> Unit,
    onOpenAudioPlayer: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val surahDetail by viewModel.currentSurahDetail.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingSurah.collectAsStateWithLifecycle()
    val targetAyah by viewModel.targetAyahHighlight.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val readerTheme by viewModel.readerTheme.collectAsStateWithLifecycle()
    val customBgColorArgb by viewModel.customBgColorArgb.collectAsStateWithLifecycle()
    val arabicFont by viewModel.arabicFont.collectAsStateWithLifecycle()
    val arabicFontWeight by viewModel.arabicFontWeight.collectAsStateWithLifecycle()
    val frameStyle by viewModel.frameStyle.collectAsStateWithLifecycle()
    val displayMode by viewModel.displayMode.collectAsStateWithLifecycle()
    val fontSizeSp by viewModel.fontSizeSp.collectAsStateWithLifecycle()
    val showTajweed by viewModel.showTajweed.collectAsStateWithLifecycle()
    val showTranslation by viewModel.showTranslation.collectAsStateWithLifecycle()
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()
    val zenMode by viewModel.zenMode.collectAsStateWithLifecycle()
    val tadabburState by viewModel.tadabburState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeReadingSession.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()

    val bookmarkedTypesByAyah = remember(favoritesState) {
        val list = (favoritesState as? CloudUiState.Success)?.data.orEmpty()
        list.associate { "${it.surahNumber}_${it.ayahNumber}" to it.typeEnum() }
    }

    val palette = readerTheme.toPalette(customBgColorArgb)
    val activeFontFamily = arabicFont.toFontFamily()
    val activeFontWeight = arabicFontWeight.toComposeWeight()

    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.saveActiveReadingSession(minDurationSeconds = 5L, showToast = false)
        }
    }

    var selectedAyah by remember { mutableStateOf<Ayah?>(null) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var showTajweedLegend by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(surahDetail?.info?.number, targetAyah) {
        val ayahs = surahDetail?.ayahs.orEmpty()
        if (ayahs.isNotEmpty()) {
            val anchor = targetAyah?.let { t -> ayahs.firstOrNull { it.numberInSurah == t } } ?: ayahs.first()
            viewModel.startReadingSession(anchor)
        }
        if (targetAyah != null && ayahs.isNotEmpty()) {
            val idx = ayahs.indexOfFirst { it.numberInSurah == targetAyah }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    LaunchedEffect(listState.firstVisibleItemIndex, surahDetail?.ayahs, displayMode) {
        val ayahs = surahDetail?.ayahs.orEmpty()
        if (ayahs.isEmpty()) return@LaunchedEffect
        val itemIdx = listState.firstVisibleItemIndex
        val currentAyah = if (displayMode == ReadingDisplayMode.FLOW_LIST) {
            ayahs.getOrNull((itemIdx - 1).coerceIn(0, ayahs.lastIndex))
        } else {
            val pageList = ayahs.groupBy { it.page }.toSortedMap().values.toList()
            val pageIdx = (itemIdx - 1).coerceIn(0, (pageList.size - 1).coerceAtLeast(0))
            pageList.getOrNull(pageIdx)?.lastOrNull()
        }
        if (currentAyah != null) {
            viewModel.updateReadingSessionAyah(currentAyah)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Collapsible Reader Toolbar (Hidden in Zen Mode)
            AnimatedVisibility(visible = !zenMode) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(0.5.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenIndex,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("mushaf_surah_picker")
                            ) {
                                Text(
                                    text = "سورة ${surahDetail?.info?.arabicName ?: "الفاتحة"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accent
                                )
                            }

                            IconButton(
                                onClick = {
                                    val nextMode = if (displayMode == ReadingDisplayMode.FLOW_LIST) {
                                        ReadingDisplayMode.MUSHAF_PAGE
                                    } else {
                                        ReadingDisplayMode.FLOW_LIST
                                    }
                                    viewModel.setDisplayMode(nextMode)
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (displayMode == ReadingDisplayMode.MUSHAF_PAGE) {
                                        Icons.AutoMirrored.Filled.ListAlt
                                    } else {
                                        Icons.AutoMirrored.Filled.MenuBook
                                    },
                                    contentDescription = "تبديل نمط العرض",
                                    tint = palette.accent
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val surahNum = surahDetail?.info?.number ?: 1
                                    viewModel.playSurahAyah(surahNum, 1)
                                    onOpenAudioPlayer()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mushaf_play_surah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "تشغيل السورة",
                                    tint = palette.accent
                                )
                            }
                            IconButton(
                                onClick = { showTajweedLegend = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "دليل ألوان التجويد",
                                    tint = palette.textSecondary
                                )
                            }
                            IconButton(
                                onClick = { showReaderSettings = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mushaf_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "إعدادات القراءة والخط",
                                    tint = palette.accent
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleZenMode() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CenterFocusStrong,
                                    contentDescription = "وضع التركيز الكامل",
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    }

                    // Daily Wird Bookmark & Live Reading Session Strip
                    HorizontalDivider(color = palette.border.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = PrayerTimesCalculator.formatDurationHms(activeSession?.elapsedSeconds ?: 0L),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                modifier = Modifier
                                    .clickable {
                                        viewModel.saveActiveReadingSession(
                                            minDurationSeconds = 1L,
                                            showToast = true,
                                            restartAfter = true
                                        )
                                    }
                                    .testTag("mushaf_save_session_btn"),
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accent.copy(alpha = 0.16f),
                                border = BorderStroke(0.7.dp, palette.accent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "حفظ الجلسة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val wirdLabel = activeWird?.let {
                            "الورد: ${it.surahName} (${ArabicTextUtils.toArabicDigits(it.ayahNumber.toInt())})"
                        } ?: "تعيين علامة الورد"
                        Surface(
                            modifier = Modifier
                                .clickable {
                                    val currentWird = activeWird
                                    if (currentWird != null) {
                                        viewModel.loadSurah(
                                            currentWird.surahNumber.toInt(),
                                            currentWird.ayahNumber.toInt()
                                        )
                                    } else {
                                        val anchor = activeSession?.lastAyah ?: surahDetail?.ayahs?.firstOrNull()
                                        if (anchor != null) {
                                            viewModel.markDailyWirdBookmark(anchor)
                                        }
                                    }
                                }
                                .testTag("mushaf_wird_pill"),
                            shape = RoundedCornerShape(10.dp),
                            color = palette.background.copy(alpha = 0.55f),
                            border = BorderStroke(0.7.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = "علامة الورد اليومي",
                                    tint = palette.accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = wirdLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Zen Mode floating exit pill
            if (zenMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        modifier = Modifier.clickable { viewModel.toggleZenMode() },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "إظهار الأدوات",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.accent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "جاري تحميل المصحف الشريف...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                val detail = surahDetail
                if (detail == null || detail.ayahs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "سورة ${detail?.info?.arabicName ?: ""}",
                                fontFamily = CalligraphyFontFamily,
                                fontSize = 28.sp,
                                color = palette.accent
                            )
                            Text(
                                text = detail?.info?.themeSummary.orEmpty(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "هذه السورة لم تُحفظ في مكتبة الأوفلاين بعد. يمكنك تحميل المصحف كاملاً للعمل بدون إنترنت من تبويب المزيد > مكتبة العمل أوفلاين.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.loadSurah(detail?.info?.number ?: 1) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = DarkGoldText
                                )
                            ) {
                                Text("إعادة التحميل")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Surah Header Cartouche + Theme Summary + Bismillah
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SurahHeaderCartouche(
                                    surahName = detail.info.arabicName,
                                    revelationType = detail.info.revelationType,
                                    ayahCount = detail.info.ayahCount,
                                    juzNumber = detail.info.juzNumber,
                                    accentColor = palette.accent,
                                    textColor = palette.textPrimary,
                                    surfaceColor = palette.surface,
                                    frameStyle = frameStyle,
                                    headerFontFamily = activeFontFamily
                                )

                                // Thematic Mind-map summary banner
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.surface.copy(alpha = 0.7f),
                                    border = BorderStroke(0.8.dp, palette.border)
                                ) {
                                    Text(
                                        text = "محور السورة: ${detail.info.themeSummary}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }

                                if (detail.info.number != 1 && detail.info.number != 9) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = activeFontFamily,
                                        fontWeight = activeFontWeight,
                                        fontSize = (fontSizeSp + 2).sp,
                                        color = palette.accent,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (displayMode == ReadingDisplayMode.MUSHAF_PAGE) {
                            // Traditional Connected Mushaf Page Layout grouped by page
                            val pages = detail.ayahs.groupBy { it.page }.toSortedMap()
                            pages.forEach { (pageNum, pageAyahs) ->
                                item(key = "page_$pageNum") {
                                    IslamicOrnamentalFrame(
                                        frameStyle = frameStyle,
                                        palette = palette,
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val fullPageText = buildAnnotatedString {
                                                pageAyahs.forEach { ayah ->
                                                    val isPlayingThis = audioState.isPlaying &&
                                                        audioState.surahNumber == ayah.surahNumber &&
                                                        audioState.currentAyahNumber == ayah.numberInSurah
                                                    val textSpan = if (showTajweed) {
                                                        ArabicTextUtils.buildTajweedAnnotatedText(
                                                            ayah.textUthmani,
                                                            baseColor = if (isPlayingThis) palette.accent else palette.textPrimary
                                                        )
                                                    } else {
                                                        buildAnnotatedString {
                                                            withStyle(
                                                                SpanStyle(
                                                                    color = if (isPlayingThis) palette.accent else palette.textPrimary
                                                                )
                                                            ) {
                                                                append(ayah.textUthmani)
                                                            }
                                                        }
                                                    }
                                                    append(textSpan)
                                                    withStyle(SpanStyle(color = palette.accent, fontWeight = FontWeight.Bold)) {
                                                        append(" ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾ ")
                                                    }
                                                }
                                            }
                                            Text(
                                                text = fullPageText,
                                                fontFamily = activeFontFamily,
                                                fontWeight = activeFontWeight,
                                                fontSize = fontSizeSp.sp,
                                                lineHeight = (fontSizeSp * 1.85f).sp,
                                                textAlign = TextAlign.Justify
                                            )
                                            // Interactive Ayah quick chips at bottom of Mushaf page
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                pageAyahs.forEach { ayah ->
                                                    Surface(
                                                        modifier = Modifier.clickable { selectedAyah = ayah },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = palette.background.copy(alpha = 0.6f),
                                                        border = BorderStroke(0.7.dp, palette.border)
                                                    ) {
                                                        Text(
                                                            text = "آية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = palette.accent,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "— صفحة ${ArabicTextUtils.toArabicDigits(pageNum)} —",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Flowing List Mode with Audio Sync Highlighting
                            items(
                                items = detail.ayahs,
                                key = { "${it.surahNumber}_${it.numberInSurah}" }
                            ) { ayah ->
                                val isPlayingThis = audioState.isPlaying &&
                                    audioState.surahNumber == ayah.surahNumber &&
                                    audioState.currentAyahNumber == ayah.numberInSurah
                                val isFocused = targetAyah == ayah.numberInSurah
                                val bookmarkType = bookmarkedTypesByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"]

                                IslamicOrnamentalFrame(
                                    frameStyle = frameStyle,
                                    palette = palette,
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = if (isPlayingThis || isFocused) palette.highlightAyahBg else palette.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.updateReadingSessionAyah(ayah)
                                            selectedAyah = ayah
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                AyahRosetteBadge(
                                                    number = ayah.numberInSurah,
                                                    accentColor = palette.accent,
                                                    textColor = palette.textPrimary
                                                )
                                                bookmarkType?.let { bType ->
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = palette.accent.copy(alpha = 0.18f),
                                                        border = BorderStroke(0.6.dp, palette.accent.copy(alpha = 0.55f))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Bookmark,
                                                                contentDescription = bType.arabicLabel,
                                                                tint = palette.accent,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Text(
                                                                text = bType.arabicLabel,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = palette.accent
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "ص ${ArabicTextUtils.toArabicDigits(ayah.page)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah)
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = "تشغيل الآية",
                                                        tint = palette.accent
                                                    )
                                                }
                                            }
                                        }

                                        val rendered = if (showTajweed) {
                                            ArabicTextUtils.buildTajweedAnnotatedText(
                                                ayah.textUthmani,
                                                baseColor = palette.textPrimary
                                            )
                                        } else {
                                            buildAnnotatedString {
                                                withStyle(SpanStyle(color = palette.textPrimary)) {
                                                    append(ayah.textUthmani)
                                                }
                                            }
                                        }
                                        Text(
                                            text = rendered,
                                            fontFamily = activeFontFamily,
                                            fontWeight = activeFontWeight,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp * 1.85f).sp
                                        )

                                        if (showTranslation && ayah.translationEn.isNotBlank()) {
                                            Text(
                                                text = ayah.translationEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Next/Prev Surah navigation footer
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (detail.info.number > 1) {
                                    OutlinedButton(
                                        onClick = { viewModel.loadSurah(detail.info.number - 1) },
                                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
                                    ) {
                                        Text("السورة السابقة", color = palette.accent)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                if (detail.info.number < 114) {
                                    Button(
                                        onClick = { viewModel.loadSurah(detail.info.number + 1) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = DarkGoldText
                                        )
                                    ) {
                                        Text("السورة التالية")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Ayah Action Bottom Sheet
    selectedAyah?.let { ayah ->
        AyahDetailBottomSheet(
            ayah = ayah,
            viewModel = viewModel,
            tadabburState = tadabburState,
            onDismiss = {
                viewModel.clearTadabbur()
                selectedAyah = null
            },
            onPlayFromHere = {
                viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah)
                onOpenAudioPlayer()
                selectedAyah = null
            },
            onCopy = {
                ShareCardHelper.copyAyahText(context, ayah)
            },
            onShareCard = {
                ShareCardHelper.shareAyahAsImageCard(context, ayah)
            }
        )
    }

    // Reader Settings Sheet
    if (showReaderSettings) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showReaderSettings = false },
            sheetState = settingsSheetState,
            containerColor = ObsidianSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "التصميم العربي وإعدادات المصحف",
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftGold
                )

                Text(
                    text = "الخط العربي",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArabicFontChoice.entries.forEach { font ->
                        FilterChip(
                            selected = arabicFont == font,
                            onClick = { viewModel.setArabicFont(font) },
                            modifier = Modifier.testTag("mushaf_font_${font.name.lowercase()}"),
                            label = {
                                Text(
                                    text = font.arabicLabel,
                                    fontFamily = font.toFontFamily()
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.25f),
                                selectedLabelColor = SoftGold
                            )
                        )
                    }
                }

                Text(
                    text = "وزن الخط",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArabicFontWeightChoice.entries.forEach { weight ->
                        FilterChip(
                            selected = arabicFontWeight == weight,
                            onClick = { viewModel.setArabicFontWeight(weight) },
                            modifier = Modifier.testTag("mushaf_weight_${weight.name.lowercase()}"),
                            label = {
                                Text(
                                    text = weight.arabicLabel,
                                    fontWeight = weight.toComposeWeight()
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.25f),
                                selectedLabelColor = SoftGold
                            )
                        )
                    }
                }

                Column {
                    Text(
                        text = "حجم الخط: ${ArabicTextUtils.toArabicDigits(fontSizeSp)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold
                    )
                    Slider(
                        value = fontSizeSp.toFloat(),
                        onValueChange = { viewModel.setFontSizeSp(it.toInt()) },
                        valueRange = 16f..38f,
                        colors = SliderDefaults.colors(
                            thumbColor = AntiqueGold,
                            activeTrackColor = AntiqueGold
                        )
                    )
                }

                Text(
                    text = "الخلفية وألوان القراءة",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = readerTheme == theme,
                            onClick = { viewModel.setReaderTheme(theme) },
                            modifier = Modifier.testTag("mushaf_theme_${theme.name.lowercase()}"),
                            label = { Text(theme.arabicLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.25f),
                                selectedLabelColor = SoftGold
                            )
                        )
                    }
                }

                if (readerTheme == ReaderTheme.CUSTOM_COLOR) {
                    CustomBackgroundColorPicker(
                        currentColorArgb = customBgColorArgb,
                        onColorSelected = { viewModel.setCustomBgColor(it) }
                    )
                }

                Text(
                    text = "الزخرفة والإطار",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IslamicFrameStyle.entries.forEach { style ->
                        FilterChip(
                            selected = frameStyle == style,
                            onClick = { viewModel.setFrameStyle(style) },
                            modifier = Modifier.testTag("mushaf_frame_${style.name.lowercase()}"),
                            label = { Text(style.arabicLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.25f),
                                selectedLabelColor = SoftGold
                            )
                        )
                    }
                }

                HorizontalDivider()

                SettingSwitchRow(
                    title = "تلوين أحكام التجويد",
                    checked = showTajweed,
                    onCheckedChange = viewModel::setShowTajweed
                )
                SettingSwitchRow(
                    title = "إظهار الترجمة الإنجليزية",
                    checked = showTranslation,
                    onCheckedChange = viewModel::setShowTranslation
                )
                SettingSwitchRow(
                    title = "إبقاء الشاشة مضاءة أثناء القراءة",
                    checked = keepScreenOn,
                    onCheckedChange = viewModel::setKeepScreenOn
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showTajweedLegend) {
        AlertDialog(
            onDismissRequest = { showTajweedLegend = false },
            containerColor = ObsidianSurface,
            title = { Text("دليل ألوان التجويد", color = SoftGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TajweedLegendRow(Color(0xFFD47B5B), "المدود", "إطالة الصوت بحرف المد عند وجود علامة المد أو الألف الخنجرية.")
                    TajweedLegendRow(Color(0xFF52B788), "الغنة والإخفاء والتنوين", "صوت رخيم يخرج من الخيشوم عند النون والميم المشددتين والتنوين.")
                    TajweedLegendRow(Color(0xFF56B4D3), "القلقلة", "اضطراب المخرج عند النطق بحروف (ق ط ب ج د) الساكنة.")
                    TajweedLegendRow(AntiqueGold, "علامات الوقف", "رموز الوقف والوصل في رسم مصحف المدينة المنورة.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showTajweedLegend = false }) {
                    Text("حسناً", color = SoftGold)
                }
            }
        )
    }
}

@Composable
private fun TajweedLegendRow(color: Color, title: String, desc: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(14.dp),
            shape = CircleShape,
            color = color
        ) {}
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = color)
            Text(desc, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AyahDetailBottomSheet(
    ayah: Ayah,
    viewModel: QuranViewModel,
    tadabburState: AiUiState<String>,
    onDismiss: () -> Unit,
    onPlayFromHere: () -> Unit,
    onCopy: () -> Unit,
    onShareCard: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var noteInput by remember { mutableStateOf("") }
    var noteTag by remember { mutableStateOf("تدبر") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "سورة ${ayah.surahName} • الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
                style = MaterialTheme.typography.titleLarge,
                color = SoftGold
            )

            val designConfig = com.example.ui.theme.LocalArabicDesignConfig.current
            Text(
                text = "﴿${ayah.textUthmani}﴾",
                fontFamily = designConfig.fontChoice.toFontFamily(),
                fontWeight = designConfig.fontWeight.toComposeWeight(),
                fontSize = 20.sp,
                lineHeight = 34.sp
            )

            // Quick Actions
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPlayFromHere,
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استماع")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.playAyahRange(ayah.surahNumber, ayah.numberInSurah, ayah.numberInSurah, 5)
                        onDismiss()
                    },
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تكرار 5×")
                }
                OutlinedButton(
                    onClick = { viewModel.markDailyWirdBookmark(ayah) },
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("sheet_mark_wird_btn")
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("علامة الورد اليومي")
                }
                OutlinedButton(
                    onClick = onShareCard,
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بطاقة مشاركة")
                }
                OutlinedButton(
                    onClick = onCopy,
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("نسخ")
                }
            }

            // Categorized Bookmarks
            Text(
                text = "حفظ علامة مرجعية:",
                style = MaterialTheme.typography.labelLarge,
                color = SoftGold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookmarkType.entries.forEach { type ->
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.saveBookmark(ayah, type) },
                        label = { Text(type.arabicLabel) },
                        leadingIcon = {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }

            HorizontalDivider()

            val tabs = listOf("التفسير", "المعاني والترجمة", "التدبر الذكي", "خاطرة")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = SoftGold
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = {
                            selectedTab = idx
                            if (idx == 2 && tadabburState is AiUiState.Idle) {
                                viewModel.requestAyahTadabbur(ayah)
                            }
                        },
                        text = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    Text(
                        text = ayah.tafsirMuyassar.ifBlank { "التفسير الميسر — مجمع الملك فهد لطباعة المصحف الشريف." },
                        fontFamily = TafsirFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 28.sp
                    )
                    Text(
                        text = "المصدر: التفسير الميسر - مجمع الملك فهد",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                1 -> {
                    if (ayah.wordMeaning.isNotBlank()) {
                        Text(
                            text = "معاني الكلمات: ${ayah.wordMeaning}",
                            fontFamily = TafsirFontFamily,
                            fontSize = 15.sp,
                            color = SoftGold
                        )
                    }
                    Text(
                        text = ayah.translationEn.ifBlank { "Sahih International English Translation" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                2 -> {
                    when (tadabburState) {
                        AiUiState.Idle, AiUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AntiqueGold)
                                Text("جاري استحضار لطائف التدبر وأسباب النزول...")
                            }
                        }
                        is AiUiState.Streaming -> {
                            Text(
                                text = tadabburState.partialText,
                                fontFamily = TafsirFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 28.sp
                            )
                        }
                        is AiUiState.Success -> {
                            Text(
                                text = tadabburState.data,
                                fontFamily = TafsirFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 28.sp
                            )
                        }
                        is AiUiState.Error -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tadabburState.message, color = MaterialTheme.colorScheme.error)
                                OutlinedButton(onClick = { viewModel.requestAyahTadabbur(ayah) }) {
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }
                }
                3 -> {
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("اكتب خاطرتك أو تأملك في الآية") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("تدبر", "حفظ", "دعاء", "عمل بالآية").forEach { tag ->
                            FilterChip(
                                selected = noteTag == tag,
                                onClick = { noteTag = tag },
                                label = { Text(tag) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (noteInput.isNotBlank()) {
                                viewModel.saveAyahNote(ayah, noteInput, noteTag)
                                noteInput = ""
                            }
                        },
                        enabled = noteInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("حفظ في دفتر التدبر")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
