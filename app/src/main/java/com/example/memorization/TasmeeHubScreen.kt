package com.example.memorization

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranCatalog
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

@Composable
fun TasmeeHubScreen(
    tasmeeViewModel: TasmeeViewModel,
    onBack: () -> Unit,
    onStartTasmeeScope: (scope: TasmeeScope, mode: TasmeeSessionMode) -> Unit,
    onResumeActiveSession: () -> Unit
) {
    val uiState by tasmeeViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tasmee_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tasmee_hub_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "رجوع",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "التسميع (الحفظ والمراجعة)",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.size(48.dp))
            }

            val tabs = listOf("بدء التسميع", "سجل الجلسات", "الإعدادات")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("tasmee_hub_tab_$idx"),
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> TasmeeStartTab(
                    uiState = uiState,
                    onStartTasmeeScope = onStartTasmeeScope,
                    onResumeActiveSession = onResumeActiveSession
                )

                1 -> TasmeeHistoryTab(
                    history = uiState.history,
                    onClearHistory = { tasmeeViewModel.clearHistory() }
                )

                2 -> TasmeeSettingsTab(
                    preferences = uiState.preferences,
                    onSelectDefaultMode = { tasmeeViewModel.setDefaultMode(it) },
                    onToggleAutoScroll = { tasmeeViewModel.setAutoScrollNextPage(it) },
                    onToggleStrictOrder = { tasmeeViewModel.setStrictWordOrder(it) },
                    onToggleSkipBasmala = { tasmeeViewModel.setAllowSkipBasmala(it) },
                    onToggleVibrate = { tasmeeViewModel.setVibrateOnMistake(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasmeeStartTab(
    uiState: TasmeeUiState,
    onStartTasmeeScope: (scope: TasmeeScope, mode: TasmeeSessionMode) -> Unit,
    onResumeActiveSession: () -> Unit
) {
    var selectedMode by remember(uiState.preferences.defaultMode) {
        mutableStateOf(uiState.preferences.defaultMode)
    }
    var scopeType by remember { mutableStateOf(TasmeeScopeType.SURAH) }
    var selectedSurahNum by remember { mutableIntStateOf(uiState.currentSurahNumber.coerceIn(1, 114)) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var startAyah by remember { mutableIntStateOf(1) }
    var endAyah by remember { mutableIntStateOf(QuranCatalog.getSurah(selectedSurahNum).ayahCount) }
    var selectedPage by remember { mutableIntStateOf(uiState.currentPageNumber.coerceIn(1, 604)) }
    var selectedJuz by remember { mutableIntStateOf(1) }

    val selectedSurah = remember(selectedSurahNum) { QuranCatalog.getSurah(selectedSurahNum) }
    val filteredSurahs = remember(surahSearchQuery) { QuranCatalog.filterSurahs(surahSearchQuery) }

    val activeScope = remember(scopeType, selectedSurahNum, startAyah, endAyah, selectedPage, selectedJuz, selectedSurah) {
        when (scopeType) {
            TasmeeScopeType.SURAH,
            TasmeeScopeType.CURRENT_PAGE -> TasmeeScope(
                type = TasmeeScopeType.SURAH,
                surahNumber = selectedSurahNum,
                startAyah = 1,
                endAyah = selectedSurah.ayahCount,
                pageNumber = selectedSurah.startPage,
                juzNumber = selectedSurah.juzNumber
            )
            TasmeeScopeType.AYAH_RANGE -> TasmeeScope(
                type = TasmeeScopeType.AYAH_RANGE,
                surahNumber = selectedSurahNum,
                startAyah = startAyah.coerceIn(1, selectedSurah.ayahCount),
                endAyah = endAyah.coerceIn(startAyah.coerceIn(1, selectedSurah.ayahCount), selectedSurah.ayahCount),
                pageNumber = selectedSurah.startPage,
                juzNumber = selectedSurah.juzNumber
            )
            TasmeeScopeType.PAGE -> {
                val pageSurah = QuranCatalog.getSurahForPage(selectedPage)
                TasmeeScope(
                    type = TasmeeScopeType.PAGE,
                    surahNumber = pageSurah.number,
                    startAyah = 1,
                    endAyah = pageSurah.ayahCount,
                    pageNumber = selectedPage.coerceIn(1, 604),
                    juzNumber = pageSurah.juzNumber
                )
            }
            TasmeeScopeType.JUZ -> {
                val juzInfo = QuranCatalog.ajza.firstOrNull { it.number == selectedJuz } ?: QuranCatalog.ajza.first()
                TasmeeScope(
                    type = TasmeeScopeType.JUZ,
                    surahNumber = juzInfo.startSurahNumber,
                    startAyah = juzInfo.startAyah,
                    endAyah = QuranCatalog.getSurah(juzInfo.startSurahNumber).ayahCount,
                    pageNumber = juzInfo.startPage,
                    juzNumber = juzInfo.number
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LuxuryHeroGradientCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "التسميع الصوتي المباشر",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )
                        Text(
                            text = "اتلُ غيباً وكشف الآيات كلمة بكلمة",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvoryText
                        )
                        Text(
                            text = "تُخفى الآيات كسطور أفقية وتنكشف فور قراءتها مع احتساب الوقت والأخطاء.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSandText
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }

        if (uiState.isSessionActive) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, AntiqueGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "جلسة تسميع نشطة الآن",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${uiState.scope.displayTitle()} • ${TasmeeAnnotatedTextBuilder.formatTimerMmSs(uiState.elapsedSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = onResumeActiveSession) {
                            Text("متابعة")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "طريقة التسميع:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TasmeeSessionMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode.arabicLabel) },
                                modifier = Modifier.testTag("tasmee_hub_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = selectedMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "اختر نطاق التسميع:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val scopeTypes = listOf(
                        TasmeeScopeType.SURAH,
                        TasmeeScopeType.PAGE,
                        TasmeeScopeType.JUZ,
                        TasmeeScopeType.AYAH_RANGE
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scopeTypes.forEach { type ->
                            FilterChip(
                                selected = scopeType == type,
                                onClick = { scopeType = type },
                                label = { Text(type.arabicLabel) },
                                modifier = Modifier.testTag("tasmee_scope_chip_${type.name.lowercase()}")
                            )
                        }
                    }

                    HorizontalDivider()

                    when (scopeType) {
                        TasmeeScopeType.SURAH, TasmeeScopeType.AYAH_RANGE, TasmeeScopeType.CURRENT_PAGE -> {
                            OutlinedTextField(
                                value = surahSearchQuery,
                                onValueChange = { surahSearchQuery = it },
                                placeholder = { Text("ابحث عن أي سورة (١ - ١١٤)...") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, contentDescription = null, tint = AntiqueGold)
                                },
                                trailingIcon = {
                                    if (surahSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { surahSearchQuery = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tasmee_surah_search_field")
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.4f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .testTag("tasmee_surah_picker_list"),
                                    contentPadding = PaddingValues(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(filteredSurahs, key = { it.number }) { surah ->
                                        val isSel = surah.number == selectedSurahNum
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clickable {
                                                    selectedSurahNum = surah.number
                                                    startAyah = 1
                                                    endAyah = surah.ayahCount
                                                }
                                                .testTag("tasmee_surah_item_${surah.number}"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSel) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                if (isSel) 1.dp else 0.6.dp,
                                                if (isSel) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${ArabicTextUtils.toArabicDigits(surah.number)}. سورة ${surah.arabicName}",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                )
                                                Text(
                                                    text = "${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (scopeType == TasmeeScopeType.AYAH_RANGE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AyahStepper(
                                        label = "من الآية",
                                        value = startAyah,
                                        onDecrement = {
                                            if (startAyah > 1) startAyah--
                                        },
                                        onIncrement = {
                                            if (startAyah < endAyah) startAyah++
                                        }
                                    )
                                    AyahStepper(
                                        label = "إلى الآية",
                                        value = endAyah,
                                        onDecrement = {
                                            if (endAyah > startAyah) endAyah--
                                        },
                                        onIncrement = {
                                            if (endAyah < selectedSurah.ayahCount) endAyah++
                                        }
                                    )
                                }
                            }
                        }

                        TasmeeScopeType.PAGE -> {
                            val pageSurah = QuranCatalog.getSurahForPage(selectedPage)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "صفحة ${ArabicTextUtils.toArabicDigits(selectedPage)} من ٦٠٤",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "سورة ${pageSurah.arabicName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { if (selectedPage > 1) selectedPage-- }) {
                                        Icon(Icons.Filled.Remove, contentDescription = "الصفحة السابقة")
                                    }
                                    IconButton(onClick = { if (selectedPage < 604) selectedPage++ }) {
                                        Icon(Icons.Filled.Add, contentDescription = "الصفحة التالية")
                                    }
                                }
                            }
                        }

                        TasmeeScopeType.JUZ -> {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                QuranCatalog.ajza.forEach { juz ->
                                    FilterChip(
                                        selected = selectedJuz == juz.number,
                                        onClick = { selectedJuz = juz.number },
                                        label = { Text("ج ${ArabicTextUtils.toArabicDigits(juz.number)}") }
                                    )
                                }
                            }
                            val selectedJuzInfo = QuranCatalog.ajza.firstOrNull { it.number == selectedJuz }
                            if (selectedJuzInfo != null) {
                                Text(
                                    text = "${selectedJuzInfo.arabicTitle} — يبدأ من سورة ${selectedJuzInfo.startSurahName} (الآية ${ArabicTextUtils.toArabicDigits(selectedJuzInfo.startAyah)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onStartTasmeeScope(activeScope, selectedMode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = DarkGoldText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tasmee_hub_start_btn")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "بدء التسميع: ${activeScope.displayTitle()}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(64.dp)) }
    }
}

@Composable
private fun AyahStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Filled.Remove, contentDescription = "إنقاص $label")
            }
            Text(
                text = ArabicTextUtils.toArabicDigits(value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Filled.Add, contentDescription = "زيادة $label")
            }
        }
    }
}

@Composable
private fun TasmeeHistoryTab(
    history: List<TasmeeSessionRecord>,
    onClearHistory: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (history.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "لا توجد جلسات تسميع مسجلة بعد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ابدأ أي جلسة تسميع صوتي من المصحف أو من تبويب بدء التسميع وسيتم حفظ المدة وعدد الأخطاء هنا تلقائياً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إجمالي الجلسات: ${ArabicTextUtils.toArabicDigits(history.size)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(onClick = onClearHistory) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مسح السجل")
                    }
                }
            }

            items(history, key = { it.id }) { rec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rec.scopeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = ArabicTextUtils.formatGregorianArabicDate(rec.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "المدة: ${TasmeeAnnotatedTextBuilder.formatTimerMmSs(rec.durationSeconds.toInt())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "الأخطاء: ${ArabicTextUtils.toArabicDigits(rec.mistakesCount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (rec.mistakesCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "الكلمات: ${ArabicTextUtils.toArabicDigits(rec.revealedWordsCount)} / ${ArabicTextUtils.toArabicDigits(rec.totalWordsCount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = rec.modeName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(64.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasmeeSettingsTab(
    preferences: TasmeePreferences,
    onSelectDefaultMode: (TasmeeSessionMode) -> Unit,
    onToggleAutoScroll: (Boolean) -> Unit,
    onToggleStrictOrder: (Boolean) -> Unit,
    onToggleSkipBasmala: (Boolean) -> Unit,
    onToggleVibrate: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "الوضع الافتراضي للتسميع",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TasmeeSessionMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.defaultMode == mode,
                                onClick = { onSelectDefaultMode(mode) },
                                label = { Text(mode.arabicLabel) }
                            )
                        }
                    }

                    HorizontalDivider()

                    TasmeeSwitchRow(
                        title = "الانتقال التلقائي للصفحة التالية",
                        subtitle = "عند إتمام آخر آية في الصفحة، ينتقل المصحف تلقائياً للصفحة التالية مع بقائها مخفية.",
                        checked = preferences.autoScrollNextPage,
                        onCheckedChange = onToggleAutoScroll
                    )

                    TasmeeSwitchRow(
                        title = "التدقيق الصارم لترتيب الكلمات",
                        subtitle = "تقليل التسامح مع تقارب النطق أو تخطي الحروف القصيرة.",
                        checked = preferences.strictWordOrder,
                        onCheckedChange = onToggleStrictOrder
                    )

                    TasmeeSwitchRow(
                        title = "التغاضي عن البسملة عند البدء",
                        subtitle = "إمكانية البدء مباشرة من الآية الأولى إذا لم تُقرأ البسملة في بداية السورة.",
                        checked = preferences.allowSkipBasmala,
                        onCheckedChange = onToggleSkipBasmala
                    )

                    TasmeeSwitchRow(
                        title = "تنبيه بالاهتزاز عند الخطأ",
                        subtitle = "اهتزاز خفيف عند تسجيل خطأ في الكلمة المتلوة.",
                        checked = preferences.vibrateOnMistake,
                        onCheckedChange = onToggleVibrate
                    )
                }
            }
        }
        item { Spacer(Modifier.height(64.dp)) }
    }
}

@Composable
private fun TasmeeSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
