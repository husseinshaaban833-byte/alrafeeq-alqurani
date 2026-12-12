package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.AiUiState
import com.example.data.local.QuranCatalog
import com.example.ui.QuranViewModel
import com.example.ui.components.AyahRosetteBadge
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalArabicDesignConfig
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun SearchAndIndexScreen(
    viewModel: QuranViewModel,
    initialTab: Int = 0,
    focusSearchNonce: Int = 0,
    onSelectSurahAyah: (surahNumber: Int, ayahNumber: Int?) -> Unit,
    onOpenReadingLog: () -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onOpenHifzQuiz: () -> Unit = {},
    onOpenKhatmah: () -> Unit = {},
    onOpenOfflineLibrary: () -> Unit = {},
    onOpenArabicDesign: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val designConfig = LocalArabicDesignConfig.current
    val activeQuranFont = designConfig.fontChoice.toFontFamily()
    val activeQuranWeight = designConfig.fontWeight.toComposeWeight()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val semanticState by viewModel.semanticSearchState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var pageInput by remember { mutableStateOf("") }
    var showIndexMenu by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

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
                    color = SoftGold,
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
                            tint = SoftGold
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
                            tint = SoftGold
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("ابحث عن سورة، آية (بدون تشكيل)، أو معنى...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AntiqueGold) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.clearSemanticSearch()
                        }) {
                            Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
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

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = SoftGold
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
                                Text("لم يُعثر على تطابق نصي مباشر", color = MutedSandText)
                                Button(
                                    onClick = {
                                        selectedTab = 2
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
                                    .clickable { onSelectSurahAyah(res.surahNumber, res.ayahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianSurface,
                                border = BorderStroke(0.8.dp, BorderHairline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "سورة ${res.surahName} • آية ${ArabicTextUtils.toArabicDigits(res.ayahNumber)} (ص ${ArabicTextUtils.toArabicDigits(res.pageNumber)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = res.ayahText,
                                        fontFamily = activeQuranFont,
                                        fontWeight = activeQuranWeight,
                                        fontSize = 18.sp,
                                        lineHeight = 30.sp,
                                        color = WarmIvoryText
                                    )
                                    if (res.tafsirSnippet.isNotBlank()) {
                                        Text(
                                            text = res.tafsirSnippet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSandText,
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
                                        label = { Text("انتقال برقم الصفحة (1..604)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val p = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: return@Button
                                            val surah = QuranCatalog.getSurahForPage(p)
                                            onSelectSurahAyah(surah.number, 1)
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
                                    shape = RoundedCornerShape(14.dp),
                                    color = ObsidianSurface,
                                    border = BorderStroke(0.7.dp, BorderHairline)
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
                                            AyahRosetteBadge(number = surah.number)
                                            Column {
                                                Text(
                                                    text = "سورة ${surah.arabicName}",
                                                    fontFamily = CalligraphyFontFamily,
                                                    fontSize = 20.sp,
                                                    color = WarmIvoryText
                                                )
                                                Text(
                                                    text = "${surah.revelationType} • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية • الجزء ${ArabicTextUtils.toArabicDigits(surah.juzNumber)}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MutedSandText
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "ص ${ArabicTextUtils.toArabicDigits(surah.startPage)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SoftGold
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                contentDescription = null,
                                                tint = MutedSandText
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
                                    shape = RoundedCornerShape(14.dp),
                                    color = ObsidianSurface,
                                    border = BorderStroke(0.7.dp, BorderHairline)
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
                                            AyahRosetteBadge(number = juz.number)
                                            Column {
                                                Text(
                                                    text = juz.arabicTitle,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = WarmIvoryText
                                                )
                                                Text(
                                                    text = "يبدأ من سورة ${juz.startSurahName} - آية ${ArabicTextUtils.toArabicDigits(juz.startAyah)}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MutedSandText
                                                )
                                            }
                                        }
                                        Text(
                                            text = "ص ${ArabicTextUtils.toArabicDigits(juz.startPage)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftGold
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
                                    shape = RoundedCornerShape(16.dp),
                                    color = ObsidianSurfaceVariant,
                                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SoftGold)
                                            Text(
                                                text = "البحث الدلالي الموضوعي بالذكاء الاصطناعي",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SoftGold
                                            )
                                        }
                                        Text(
                                            text = "ابحث بالمعنى أو السؤال مثل: (آيات عن بر الوالدين) أو (كيف أتعامل مع الحزن والقلق؟)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSandText
                                        )
                                        Button(
                                            onClick = {
                                                val q = searchQuery.ifBlank { "آيات عن السكينة والرضا بقضاء الله" }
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
                                                CircularProgressIndicator(color = AntiqueGold)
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
                                                shape = RoundedCornerShape(14.dp),
                                                color = ObsidianSurface,
                                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f))
                                            ) {
                                                Text(
                                                    text = st.data.guidanceSummary,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = SoftGold,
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
                                            shape = RoundedCornerShape(16.dp),
                                            color = ObsidianSurface,
                                            border = BorderStroke(1.dp, BorderHairline)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "سورة ${v.surahName} • آية ${ArabicTextUtils.toArabicDigits(v.ayahNumber)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SoftGold
                                                )
                                                Text(
                                                    text = "﴿${v.ayahText}﴾",
                                                    fontFamily = activeQuranFont,
                                                    fontWeight = activeQuranWeight,
                                                    fontSize = 19.sp,
                                                    lineHeight = 32.sp,
                                                    color = WarmIvoryText
                                                )
                                                Text(
                                                    text = v.reflection,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MutedSandText
                                                )
                                                if (v.practicalAction.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = ObsidianSurfaceVariant
                                                    ) {
                                                        Text(
                                                            text = "تطبيق عملي: ${v.practicalAction}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = SoftGold,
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
