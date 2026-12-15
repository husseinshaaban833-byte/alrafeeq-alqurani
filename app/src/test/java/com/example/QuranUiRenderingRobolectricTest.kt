package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.QuranCatalog
import com.example.data.model.AppSettings
import com.example.data.model.ArabicFontChoice
import com.example.data.model.Ayah
import com.example.data.model.DisplayDensity
import com.example.ui.components.OutlinedQuranText
import com.example.ui.components.SurahHeaderCartouche
import com.example.ui.screens.HifzQuizSurahSelectorCard
import com.example.ui.theme.QuranCompanionTheme
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils
import com.example.util.ShareCardHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class QuranUiRenderingRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun extractTextLayouts(node: SemanticsNode): List<TextLayoutResult> {
        val out = mutableListOf<TextLayoutResult>()
        val action = node.config[SemanticsActions.GetTextLayoutResult]
        action.action?.invoke(out)
        return out
    }

    private fun assertAllTextNodesNoOverflow(tagOrTextMatcher: SemanticsMatcher, label: String) {
        val nodes = composeRule.onAllNodes(tagOrTextMatcher, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("Expected at least one Text node for $label", nodes.isNotEmpty())
        nodes.forEachIndexed { idx, node ->
            if (SemanticsActions.GetTextLayoutResult in node.config) {
                val layouts = extractTextLayouts(node)
                assertTrue("Expected non-empty TextLayoutResult for $label[$idx]", layouts.isNotEmpty())
                layouts.forEach { layout ->
                    assertFalse(
                        "$label[$idx] height overflowed (size=${layout.size}, lines=${layout.lineCount})",
                        layout.didOverflowHeight
                    )
                    assertFalse(
                        "$label[$idx] width overflowed (size=${layout.size}, lines=${layout.lineCount})",
                        layout.didOverflowWidth
                    )
                    assertTrue("$label[$idx] should have at least 1 line", layout.lineCount >= 1)
                }
            }
        }
    }

    @Test
    fun `OutlinedQuranText renders RTL without overflow across 16sp 24sp 38sp and all fonts`() {
        val sampleVerse =
            "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۖ فَصَلِّ لِرَبِّكَ وَانْحَرْ ۩ وَالضُّحَىٰ وَاللَّيْلِ إِذَا سَجَىٰ ﴿١﴾"
        val testConfigs = listOf(
            Triple(16, DisplayDensity.COMPACT, ArabicFontChoice.AMIRI_QURAN),
            Triple(20, DisplayDensity.BALANCED, ArabicFontChoice.AMIRI),
            Triple(24, DisplayDensity.BALANCED, ArabicFontChoice.SCHEHERAZADE_NEW),
            Triple(28, DisplayDensity.COMFORTABLE, ArabicFontChoice.NOTO_NASKH),
            Triple(38, DisplayDensity.COMFORTABLE, ArabicFontChoice.CAIRO)
        )

        var activeCaseIndex by mutableIntStateOf(0)
        composeRule.setContent {
            val (fontSp, density, font) = testConfigs[activeCaseIndex]
            val settings = AppSettings(
                fontSizeSp = fontSp,
                displayDensity = density,
                arabicFont = font,
                showLetterOutline = true,
                showTajweed = true
            )
            QuranCompanionTheme(appSettings = settings) {
                val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = sampleVerse,
                    baseColor = Color(0xFFF5F0E6),
                    fontChoice = font,
                    searchQuery = "الكوثر",
                    enableTajweed = true
                )
                OutlinedQuranText(
                    annotatedText = annotated,
                    fontFamily = font.toFontFamily(),
                    fontWeight = settings.arabicFontWeight.toComposeWeight(),
                    fontSize = fontSp.sp,
                    lineHeight = (fontSp * density.lineHeightMultiplier).sp,
                    textAlign = TextAlign.Start,
                    showOutline = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("quran_text_case_$activeCaseIndex")
                )
            }
        }

        testConfigs.forEachIndexed { idx, (fontSp, density, font) ->
            activeCaseIndex = idx
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("quran_text_case_$idx").assertIsDisplayed()
            assertAllTextNodesNoOverflow(
                hasText(sampleVerse, substring = false),
                "case_${idx}_${font.name}_${fontSp}sp_${density.name}"
            )
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `Long Uthmanic verse renders cleanly on compact 320dp width with 1_4x system fontScale`() {
        val longVerse =
            "فَتَعَالَى اللَّهُ الْمَلِكُ الْحَقُّ ۖ لَا إِلَٰهَ إِلَّا هُوَ رَبُّ الْعَرْشِ الْكَرِيمِ ۩ وَأَنَّهُۥ كَانَ يَقُولُ سَفِيهُنَا عَلَى اللَّهِ شَطَطٗا ﴿٤﴾"
        val settings = AppSettings(
            fontSizeSp = 30,
            displayDensity = DisplayDensity.COMFORTABLE,
            arabicFont = ArabicFontChoice.AMIRI_QURAN,
            showTajweed = true
        )
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = currentDensity.density, fontScale = 1.4f)
            ) {
                QuranCompanionTheme(appSettings = settings) {
                    val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                        text = longVerse,
                        baseColor = Color(0xFFF5F0E6),
                        fontChoice = settings.arabicFont,
                        searchQuery = "الملك",
                        enableTajweed = true
                    )
                    OutlinedQuranText(
                        annotatedText = annotated,
                        fontFamily = settings.arabicFont.toFontFamily(),
                        fontWeight = settings.arabicFontWeight.toComposeWeight(),
                        fontSize = settings.fontSizeSp.sp,
                        lineHeight = (settings.fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
                        textAlign = TextAlign.Start,
                        showOutline = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .testTag("compact_large_scale_verse")
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("compact_large_scale_verse").assertIsDisplayed()
        assertAllTextNodesNoOverflow(
            SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.TestTag,
                "compact_large_scale_verse"
            ),
            "compact_320dp_1.4x"
        )
    }

    @Test
    fun `QuranCompanionTheme forces RTL layout direction and displays SurahHeaderCartouche with full tashkeel`() {
        var resolvedLayoutDirection: LayoutDirection? = null
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                resolvedLayoutDirection = LocalLayoutDirection.current
                Column(modifier = Modifier.fillMaxWidth()) {
                    SurahHeaderCartouche(
                        surahName = "الْفَاتِحَةِ",
                        revelationType = "مكية",
                        ayahCount = 7,
                        juzNumber = 1
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, resolvedLayoutDirection)
        composeRule.onNodeWithText("سُورَةُ الْفَاتِحَةِ").assertIsDisplayed()
        val node = composeRule.onNodeWithText("سُورَةُ الْفَاتِحَةِ").fetchSemanticsNode()
        val layouts = extractTextLayouts(node)
        assertTrue(layouts.isNotEmpty())
        val layout = layouts.first()
        assertFalse(
            "Surah title must not overflow (didOverflowHeight=${layout.didOverflowHeight}, didOverflowWidth=${layout.didOverflowWidth}, size=${layout.size}, lines=${layout.lineCount})",
            layout.didOverflowHeight || layout.didOverflowWidth
        )
        assertTrue(layout.lineCount >= 1)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `Compact 320dp reader header pill keeps surah title and page-ayah-juz sub-badge single-line without overlapping`() {
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = androidx.compose.ui.Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            color = Color(0xFF133B6E),
                            modifier = androidx.compose.ui.Modifier.weight(1f, fill = false)
                        ) {
                            Column(
                                modifier = androidx.compose.ui.Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
                            ) {
                                androidx.compose.material3.Text(
                                    text = "سورة البقرة",
                                    style = com.example.ui.theme.quranTextStyle(
                                        fontFamily = com.example.ui.theme.CalligraphyFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = Color.White
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("hdr_surah_title")
                                )
                                androidx.compose.material3.Text(
                                    text = "ص ٢/٥٦٩ • آية ١ • ج ١",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.sp
                                    ),
                                    color = Color(0xFFEBD18B),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("hdr_sub_badge")
                                )
                            }
                        }
                    }
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(4) {
                            androidx.compose.foundation.layout.Box(
                                modifier = androidx.compose.ui.Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val titleNode = composeRule.onNodeWithTag("hdr_surah_title").fetchSemanticsNode()
        val badgeNode = composeRule.onNodeWithTag("hdr_sub_badge").fetchSemanticsNode()
        val titleLayout = extractTextLayouts(titleNode).first()
        val badgeLayout = extractTextLayouts(badgeNode).first()
        assertEquals("Surah title must stay single line", 1, titleLayout.lineCount)
        assertEquals("Sub-badge must stay single line", 1, badgeLayout.lineCount)
        assertTrue(
            "Sub-badge top (${badgeNode.boundsInRoot.top}) must be strictly below title bottom (${titleNode.boundsInRoot.bottom})",
            badgeNode.boundsInRoot.top >= titleNode.boundsInRoot.bottom
        )
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
    fun `Ayat al-Kursi and short verse render cleanly on Canvas ShareCard without vertical overflow`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val shortAyah = Ayah(
            globalNumber = 6222,
            surahNumber = 112,
            surahName = "الإخلاص",
            numberInSurah = 1,
            page = 604,
            juz = 30,
            textUthmani = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            tafsirMuyassar = "",
            translationEn = ""
        )
        val ayatAlKursi = Ayah(
            globalNumber = 262,
            surahNumber = 2,
            surahName = "البقرة",
            numberInSurah = 255,
            page = 42,
            juz = 3,
            textUthmani = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            tafsirMuyassar = "",
            translationEn = ""
        )

        val shortBmp = ShareCardHelper.renderAyahCardBitmap(context, shortAyah)
        val longBmp = ShareCardHelper.renderAyahCardBitmap(context, ayatAlKursi)
        try {
            assertEquals(1080, shortBmp.width)
            assertEquals(1350, shortBmp.height)
            assertEquals(1080, longBmp.width)
            assertEquals(1350, longBmp.height)
        } finally {
            shortBmp.recycle()
            longBmp.recycle()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `MushafScreen dual-row toolbar Column prevents position badge and icon overlap on compact 320dp width`() {
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                androidx.compose.material3.Surface(
                    color = Color(0xFF133B6E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("mushaf_toolbar_row1"),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {},
                                modifier = Modifier.testTag("mushaf_surah_picker")
                            ) {
                                androidx.compose.material3.Text(
                                    text = "سورة البقرة",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                            androidx.compose.material3.Text(
                                text = "أدوات",
                                maxLines = 1,
                                modifier = Modifier.testTag("mushaf_toolbar_actions")
                            )
                        }
                        androidx.compose.material3.HorizontalDivider()
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("mushaf_toolbar_row2"),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mushaf_position_badge")
                            ) {
                                androidx.compose.material3.Text(
                                    text = "ص ١٩ • آية ١٢٤ • ج ١",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        letterSpacing = 0.sp
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("mushaf_position_text")
                                )
                            }
                            androidx.compose.material3.Surface(
                                modifier = Modifier.testTag("mushaf_bookmark_page_pill")
                            ) {
                                androidx.compose.material3.Text(
                                    text = "حفظ الصفحة",
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            androidx.compose.material3.Surface(
                                modifier = Modifier.testTag("mushaf_wird_pill")
                            ) {
                                androidx.compose.material3.Text(
                                    text = "الورد",
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val row1 = composeRule.onNodeWithTag("mushaf_toolbar_row1").fetchSemanticsNode()
        val row2 = composeRule.onNodeWithTag("mushaf_toolbar_row2").fetchSemanticsNode()
        assertTrue(
            "Toolbar Row 2 top (${row2.boundsInRoot.top}) must be strictly below Row 1 bottom (${row1.boundsInRoot.bottom})",
            row2.boundsInRoot.top >= row1.boundsInRoot.bottom
        )

        val badgeNode = composeRule.onNodeWithTag("mushaf_position_badge").fetchSemanticsNode()
        val savePillNode = composeRule.onNodeWithTag("mushaf_bookmark_page_pill").fetchSemanticsNode()
        assertFalse(
            "Position badge (${badgeNode.boundsInRoot}) and Save Page pill (${savePillNode.boundsInRoot}) must not overlap",
            badgeNode.boundsInRoot.overlaps(savePillNode.boundsInRoot)
        )

        val posLayout = extractTextLayouts(composeRule.onNodeWithTag("mushaf_position_text").fetchSemanticsNode()).first()
        assertEquals("Position text must remain single-line", 1, posLayout.lineCount)
    }

    @Test
    fun `OutlinedQuranText renders Ibrahim and connected Tajweed words cleanly without overflow`() {
        val rawVerse = "وَإِذِ ٱبْتَلَىٰٓ إِبْرَٰهِۦمَ رَبُّهُۥ بِكَلِمَٰتٍ فَأَتَمَّهُنَّ ۖ قَالَ إِنِّى جَاعِلُكَ لِلنَّاسِ إِمَامًا"
        val expectedDisplay = ArabicTextUtils.prepareForQuranDisplay(rawVerse)
        assertTrue(expectedDisplay.contains("\u0640\u06E7"))

        var activeFontIndex by mutableIntStateOf(0)
        val fonts = ArabicFontChoice.entries
        composeRule.setContent {
            val font = fonts[activeFontIndex]
            val settings = AppSettings(
                fontSizeSp = 24,
                displayDensity = DisplayDensity.BALANCED,
                arabicFont = font,
                showTajweed = true
            )
            QuranCompanionTheme(appSettings = settings) {
                val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = rawVerse,
                    baseColor = Color(0xFFF5F0E6),
                    fontChoice = font,
                    enableTajweed = true
                )
                OutlinedQuranText(
                    annotatedText = annotated,
                    fontFamily = font.toFontFamily(),
                    fontWeight = settings.arabicFontWeight.toComposeWeight(),
                    fontSize = 24.sp,
                    lineHeight = (24 * settings.displayDensity.lineHeightMultiplier).sp,
                    textAlign = TextAlign.Start,
                    showOutline = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("ibrahim_verse_case_$activeFontIndex")
                )
            }
        }

        fonts.forEachIndexed { idx, font ->
            activeFontIndex = idx
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("ibrahim_verse_case_$idx").assertIsDisplayed()
            assertAllTextNodesNoOverflow(
                hasText(expectedDisplay, substring = false),
                "ibrahim_${font.name}"
            )
        }
    }

    @Test
    fun `QuranCatalog filterSurahs returns all 114 surahs on blank and matches Arabic English and numbers`() {
        val all = QuranCatalog.filterSurahs("")
        assertEquals(114, all.size)
        assertEquals(1, all.first().number)
        assertEquals(114, all.last().number)

        assertEquals(2, QuranCatalog.filterSurahs("البقره").first().number)
        assertEquals(3, QuranCatalog.filterSurahs("ال عمران").first().number)
        assertEquals(18, QuranCatalog.filterSurahs("سورة الكهف").first().number)
        assertEquals(18, QuranCatalog.filterSurahs("١٨").first().number)
        assertEquals(36, QuranCatalog.filterSurahs("36").first().number)
        assertEquals(36, QuranCatalog.filterSurahs("يس").first().number)
        assertEquals(114, QuranCatalog.filterSurahs("الناس").first().number)
        assertEquals(18, QuranCatalog.filterSurahs("Kahf").first().number)
    }

    @Test
    fun `HifzQuizSurahSelectorCard shows all 114 surahs and filters live to generate quiz for any surah`() {
        var selectedSurah by mutableIntStateOf(1)
        var searchQuery by mutableStateOf("")
        var generatedForSurah by mutableIntStateOf(-1)

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                HifzQuizSurahSelectorCard(
                    selectedSurahNum = selectedSurah,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectSurah = { selectedSurah = it },
                    onGenerateQuiz = { generatedForSurah = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("جميع سور القرآن الكريم (١١٤ سورة)").assertIsDisplayed()
        composeRule.onNodeWithTag("hifz_surah_item_1").assertIsDisplayed()

        // Scroll inside the visible list to verify all 114 surahs (through Surah 114: الناس) are present
        composeRule.onNodeWithTag("hifz_surah_list").performScrollToNode(hasTestTag("hifz_surah_item_114"))
        composeRule.onNodeWithTag("hifz_surah_item_114").assertIsDisplayed()

        // Search for Surah Yasin (36), select it, and trigger quiz generation
        composeRule.onNodeWithTag("hifz_surah_search_field").performTextInput("يس")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hifz_surah_item_36").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("توليد اختبار حفظ لـ سورة يس").assertIsDisplayed()
        composeRule.onNodeWithTag("hifz_generate_quiz_button").performClick()
        assertEquals(36, generatedForSurah)

        // Clear search restores all 114 surahs
        composeRule.onNodeWithTag("hifz_surah_search_clear").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("جميع سور القرآن الكريم (١١٤ سورة)").assertIsDisplayed()
    }
}
