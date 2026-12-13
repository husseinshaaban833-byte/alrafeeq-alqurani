package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.AiUiState
import com.example.data.local.QuranCatalog
import com.example.mushafs.core.MushafsRegistry
import com.example.ui.QuranViewModel
import com.example.ui.components.AyahRosetteBadge
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun SearchAndIndexScreen(
    viewModel: QuranViewModel,
    initialTab: Int = 0,
    focusSearchNonce: Int = 0,
    activeMushafId: String = MushafsRegistry.BUILTIN_MADINAH_ID,
    onOpenMushafs: () -> Unit = {},
    onSelectSurahAyah: (surahNumber: Int, ayahNumber: Int?) -> Unit,
    onOpenReadingLog: () -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onOpenHifzQuiz: () -> Unit = {},
    onOpenKhatmah: () -> Unit = {},
    onOpenOfflineLibrary: () -> Unit = {},
    onOpenArabicDesign: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val activePlugin = remember(activeMushafId) { MushafsRegistry.findPlugin(activeMushafId) }
    val activePageMap = activePlugin?.pageMap
    val activeMushafDef = remember(activeMushafId) { MushafsRegistry.findDefinition(activeMushafId) }
    val pluginPositions by MushafsRegistry.observeAllPluginPositions(context)
        .collectAsStateWithLifecycle(initialValue = emptyMap())
    val activePluginPos = pluginPositions[activeMushafId]
    val totalMushafPages = activePageMap?.totalPages ?: 604
    val settings = LocalAppSettings.current
    val activeQuranFont = settings.arabicFont.toFontFamily()
    val activeQuranWeight = if (settings.isQuranTextBold) {
        settings.arabicFontWeight.toComposeWeight()
    } else {
        FontWeight.Normal
    }
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val semanticState by viewModel.semanticSearchState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var pageInput by remember { mutableStateOf("") }
    var showIndexMenu by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                viewModel.updateSearchQuery(spoken)
                viewModel.recordSearchQuery(spoken)
            }
        }
    }

    LaunchedEffect(focusSearchNonce) {
        if (focusSearchNonce > 0) {
            searchFocusRequester.requestFocus()
        }
    }

    if (showIndexMenu) {
        IndexOptionsMenuDialog(
            viewModel = viewModel,
            onDismiss = { showIndexMenu = false },
            onOpenMushafPosition = { surah, ayah -> onSelectSurahAyah(surah, ayah) },
            onOpenReadingLog = onOpenReadingLog,
            onOpenBookmarks = onOpenBookmarks,
            onFocusSearch = {
                selectedTab = 0
                searchFocusRequester.requestFocus()
            },
            onOpenHifzQuiz = onOpenHifzQuiz,
            onOpenKhatmah = onOpenKhatmah,
            onOpenOfflineLibrary = onOpenOfflineLibrary,
            onOpenArabicDesign = onOpenArabicDesign,
            onOpenMushafs = onOpenMushafs,
            activeMushafLabel = activeMushafDef.arabicTitle,
            activePluginLastSurahName = activePluginPos?.surahName,
            activePluginLastPage = activePluginPos?.pageNumber,
            onOpenSettings = onOpenSettings
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            // Top Header with title on right and vertical 3-dots menu + history icon on top-left (in RTL)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "الفهرس والبحث الذكي",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenReadingLog,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("index_reading_log_quick_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "سجل القراءة",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showIndexMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("index_overflow_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "قائمة الفهرس والأدوات",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Search bar with Voice Search button
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("ابحث عن سورة، آية (بدون تشكيل)، أو تفسير...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث للبحث في القرآن أو التفسير")
                                }
                                runCatching { voiceSearchLauncher.launch(intent) }
                            },
                            modifier = Modifier.testTag("index_voice_search_btn")
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "بحث صوتي", tint = MaterialTheme.colorScheme.primary)
                        }
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = {
                                viewModel.updateSearchQuery("")
                                viewModel.clearSemanticSearch()
                            }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .focusRequester(searchFocusRequester)
                    .testTag("quran_search_input")
            )

            // Search History quick chips when search query is blank
            if (searchQuery.isBlank() && settings.searchHistory.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(settings.searchHistory) { historyTerm ->
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.updateSearchQuery(historyTerm) },
                            label = { Text(historyTerm) },
                            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }
            }

            if (activePlugin != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onOpenMushafs() }
                        .testTag("index_active_mushaf_pill"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المصحف النشط: ${activeMushafDef.shortArabicTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "تبديل المصحف",
                            style = MaterialTheme.typography.labelMedium,
                            color = AntiqueGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("السور") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الأجزاء") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("البحث الدلالي") })
            }

            if (searchQuery.isNotBlank() && selectedTab != 2) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (searchResults.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("لم يُعثر على تطابق نصي مباشر", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(
                                    onClick = {
                                        selectedTab = 2
                                        viewModel.recordSearchQuery(searchQuery)
                                        viewModel.runSemanticSearch(searchQuery)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("جرب البحث الدلالي بالمعنى")
                                }
                            }
                        }
                    } else {
                        items(searchResults) { res ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.recordSearchQuery(searchQuery)
                                        onSelectSurahAyah(res.surahNumber, res.ayahNumber)
                                    },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val displayPage = activePageMap?.getPageForAyah(res.surahNumber, res.ayahNumber)
                                        ?: res.pageNumber
                                    Text(
                                        text = "سورة ${res.surahName} • آية ${ArabicTextUtils.toArabicDigits(res.ayahNumber)} (ص ${ArabicTextUtils.toArabicDigits(displayPage)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    val shownResultAyah = if (settings.showTashkeel) res.ayahText else ArabicTextUtils.stripTashkeel(res.ayahText)
                                    Text(
                                        text = ArabicTextUtils.buildTajweedAnnotatedText(
                                            text = shownResultAyah,
                                            baseColor = MaterialTheme.colorScheme.onSurface,
                                            fontChoice = settings.arabicFont,
                                            searchQuery = searchQuery,
                                            searchHighlightBg = AntiqueGold.copy(alpha = 0.28f),
                                            searchHighlightFg = MaterialTheme.colorScheme.primary,
                                            enableTajweed = settings.showTajweed
                                        ),
                                        style = com.example.ui.theme.quranTextStyle(
                                            fontFamily = activeQuranFont,
                                            fontWeight = activeQuranWeight,
                                            fontSize = 18.sp,
                                            lineHeight = 35.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    if (res.tafsirSnippet.isNotBlank()) {
                                        Text(
                                            text = res.tafsirSnippet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Quick Jump by Page
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = pageInput,
                                        onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) pageInput = it },
                                        label = { Text("انتقال برقم الصفحة (${ArabicTextUtils.toArabicDigits(1)}..${ArabicTextUtils.toArabicDigits(totalMushafPages)})") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val p = pageInput.toIntOrNull()?.coerceIn(1, totalMushafPages) ?: return@Button
                                            if (activePageMap != null) {
                                                val range = activePageMap.getAyahRangeForPage(p)
                                                onSelectSurahAyah(range.first.surahNumber, range.first.ayahNumber)
                                            } else {
                                                val surah = QuranCatalog.getSurahForPage(p)
                                                onSelectSurahAyah(surah.number, 1)
                                            }
                                        },
                                        enabled = pageInput.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Text("انتقال")
                                    }
                                }
                            }

                            items(QuranCatalog.surahs, key = { it.number }) { surah ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectSurahAyah(surah.number, 1) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AyahRosetteBadge(
                                                number = surah.number,
                                                accentColor = MaterialTheme.colorScheme.primary,
                                                textColor = MaterialTheme.colorScheme.onSurface
                                            )
                                            Column {
                                                Text(
                                                    text = "سورة ${surah.arabicName}",
                                                    fontFamily = CalligraphyFontFamily,
                                                    fontSize = 20.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${surah.revelationType} • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية • الجزء ${ArabicTextUtils.toArabicDigits(surah.juzNumber)}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            val displayStartPage = activePageMap?.getSurahStartPage(surah.number) ?: surah.startPage
                                            Text(
                                                text = "ص ${ArabicTextUtils.toArabicDigits(displayStartPage)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                    1 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(QuranCatalog.ajza, key = { it.number }) { juz ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectSurahAyah(juz.startSurahNumber, juz.startAyah) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AyahRosetteBadge(
                                                number = juz.number,
                                                accentColor = MaterialTheme.colorScheme.primary,
                                                textColor = MaterialTheme.colorScheme.onSurface
                                            )
                                            Column {
                                                Text(
                                                    text = juz.arabicTitle,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "يبدأ من سورة ${juz.startSurahName} - آية ${ArabicTextUtils.toArabicDigits(juz.startAyah)}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        val displayJuzPage = activePageMap?.getJuzStartPage(juz.number) ?: juz.startPage
                                        Text(
                                            text = "ص ${ArabicTextUtils.toArabicDigits(displayJuzPage)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                    2 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = "البحث الدلالي الموضوعي بالذكاء الاصطناعي",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "ابحث بالمعنى أو السؤال مثل: (آيات عن بر الوالدين) أو (كيف أتعامل مع الحزن والقلق؟)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = {
                                                val q = searchQuery.ifBlank { "آيات عن السكينة والرضا بقضاء الله" }
                                                viewModel.recordSearchQuery(q)
                                                viewModel.runSemanticSearch(q)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AntiqueGold,
                                                contentColor = DarkGoldText
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("semantic_search_button")
                                        ) {
                                            Text("استخراج الآيات ذات الصلة", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            when (val st = semanticState) {
                                AiUiState.Idle -> Unit
                                AiUiState.Loading, is AiUiState.Streaming -> {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.height(10.dp))
                                                Text("جاري البحث الدلالي في معاني القرآن الكريم...")
                                            }
                                        }
                                    }
                                }
                                is AiUiState.Error -> {
                                    item {
                                        Text(
                                            text = st.message,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                                is AiUiState.Success -> {
                                    if (st.data.guidanceSummary.isNotBlank()) {
                                        item {
                                            Surface(
                                                shape = MaterialTheme.shapes.medium,
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                            ) {
                                                Text(
                                                    text = st.data.guidanceSummary,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(14.dp)
                                                )
                                            }
                                        }
                                    }
                                    items(st.data.verses) { v ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSelectSurahAyah(v.surahNumber, v.ayahNumber) },
                                            shape = MaterialTheme.shapes.medium,
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "سورة ${v.surahName} • آية ${ArabicTextUtils.toArabicDigits(v.ayahNumber)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = ArabicTextUtils.buildTajweedAnnotatedText(
                                                        text = "﴿${v.ayahText}﴾",
                                                        baseColor = MaterialTheme.colorScheme.onSurface,
                                                        fontChoice = settings.arabicFont,
                                                        enableTajweed = false
                                                    ),
                                                    style = com.example.ui.theme.quranTextStyle(
                                                        fontFamily = activeQuranFont,
                                                        fontWeight = activeQuranWeight,
                                                        fontSize = 19.sp,
                                                        lineHeight = 37.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                                Text(
                                                    text = v.reflection,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (v.practicalAction.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = MaterialTheme.colorScheme.surfaceVariant
                                                    ) {
                                                        Text(
                                                            text = "تطبيق عملي: ${v.practicalAction}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }
}
