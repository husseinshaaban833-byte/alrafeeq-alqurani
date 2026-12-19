package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.QuranAiRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.CachedAyahEntity
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.AppSettings
import com.example.data.model.AudioStorageMode
import com.example.data.model.Ayah
import com.example.data.model.BrowseMode
import com.example.data.remote.QuranRepository
import com.example.memorization.TasmeeWordMatcher
import com.example.ui.QuranViewModel
import com.example.ui.screens.MushafScreen
import com.example.ui.theme.QuranCompanionTheme
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.runBlocking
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
class DuplicateBasmalaFixTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `stripLeadingBasmalaIfPresent handles all variants and preserves special cases`() {
        // Surah 3 (آل عمران) with Uthmanic Wasla and BOM — matches exact API payload
        val surah3Raw = "\uFEFFبِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ"
        assertEquals("الٓمٓ", ArabicTextUtils.stripLeadingBasmalaIfPresent(3, 1, surah3Raw))

        // Variant with tatweel + dagger alef + small high khah sukun
        val surah2Raw = "بِسۡمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ الٓمٓ"
        assertEquals("الٓمٓ", ArabicTextUtils.stripLeadingBasmalaIfPresent(2, 1, surah2Raw))

        // Variant without Uthmanic Wasla
        val surah112Raw = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ قُلْ هُوَ اللَّهُ أَحَدٌ"
        assertEquals(
            "قُلْ هُوَ اللَّهُ أَحَدٌ",
            ArabicTextUtils.stripLeadingBasmalaIfPresent(112, 1, surah112Raw)
        )

        // Already clean Ayah 1 remains byte-for-byte identical
        assertEquals("الٓمٓ", ArabicTextUtils.stripLeadingBasmalaIfPresent(3, 1, "الٓمٓ"))

        // Surah 1 (الفاتحة) Ayah 1 MUST remain untouched
        val fatihah1 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        assertEquals(fatihah1, ArabicTextUtils.stripLeadingBasmalaIfPresent(1, 1, fatihah1))

        // Surah 9 (التوبة) Ayah 1 MUST remain untouched
        val tawbah1 = "بَرَآءَةٞ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ"
        assertEquals(tawbah1, ArabicTextUtils.stripLeadingBasmalaIfPresent(9, 1, tawbah1))

        // Surah 27 (النمل) Ayah 30 MUST remain untouched (internal Basmala)
        val naml30 = "إِنَّهُۥ مِن سُلَيْمَٰنَ وَإِنَّهُۥ بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        assertEquals(naml30, ArabicTextUtils.stripLeadingBasmalaIfPresent(27, 30, naml30))

        // Surah 27 Ayah 1 opening Basmala MUST be stripped
        val naml1Raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ طسٓ ۚ تِلْكَ ءَايَٰتُ ٱلْقُرْءَانِ وَكِتَابٍ مُّبِينٍ"
        assertEquals(
            "طسٓ ۚ تِلْكَ ءَايَٰتُ ٱلْقُرْءَانِ وَكِتَابٍ مُّبِينٍ",
            ArabicTextUtils.stripLeadingBasmalaIfPresent(27, 1, naml1Raw)
        )
    }

    @Test
    fun `repository repairs dirty cached basmala in room and preserves naml 30`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = QuranAppDatabase.getInstance(app)
        val dao = db.quranLocalDao()
        val repo = QuranRepository(app, dao)

        val surah3Entities = (1..200).map { num ->
            CachedAyahEntity(
                globalNumber = 293 + num,
                surahNumber = 3,
                surahName = "آل عمران",
                numberInSurah = num,
                page = 50,
                juz = 3,
                textUthmani = when (num) {
                    1 -> "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ"
                    2 -> "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ"
                    else -> "آية $num"
                },
                tafsirMuyassar = "",
                translationEn = "",
                wordMeaning = ""
            )
        }
        val naml30Entity = CachedAyahEntity(
            globalNumber = 3189,
            surahNumber = 27,
            surahName = "النمل",
            numberInSurah = 30,
            page = 379,
            juz = 19,
            textUthmani = "إِنَّهُۥ مِن سُلَيْمَٰنَ وَإِنَّهُۥ بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            tafsirMuyassar = "",
            translationEn = "",
            wordMeaning = ""
        )
        dao.upsertAyahs(surah3Entities + naml30Entity)

        repo.seedBundledOfflineIfNeeded()

        val repairedSurah3 = dao.getSurahAyahs(3)
        assertEquals("الٓمٓ", repairedSurah3.first { it.numberInSurah == 1 }.textUthmani)
        assertEquals(
            "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ",
            repairedSurah3.first { it.numberInSurah == 2 }.textUthmani
        )

        val fetchedSurah3 = repo.getSurah(3)
        assertEquals(200, fetchedSurah3.ayahs.size)
        assertEquals("الٓمٓ", fetchedSurah3.ayahs.first().textUthmani)

        val naml30After = dao.getSurahAyahs(27).first { it.numberInSurah == 30 }
        assertTrue(naml30After.textUthmani.contains("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"))

        // Tasmee matcher must never produce duplicate Basmala tokens even from raw API Ayah
        val rawAyah = Ayah(
            globalNumber = 294,
            surahNumber = 3,
            surahName = "آل عمران",
            numberInSurah = 1,
            page = 50,
            juz = 3,
            textUthmani = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ",
            tafsirMuyassar = "",
            translationEn = "",
            wordMeaning = ""
        )
        val built = TasmeeWordMatcher.buildTokensForAyahs(listOf(rawAyah), includeOpeningBasmalaHeader = true)
        assertEquals(4, built.tokens.count { it.isBasmalaToken })
        assertEquals(1, built.tokens.count { !it.isBasmalaToken })
        assertEquals("الٓمٓ", built.tokens.first { !it.isBasmalaToken }.rawWord)
    }

    @Test
    fun `mushaf screen renders exactly one basmala for surah 3 with dirty cached ayah 1`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = QuranAppDatabase.getInstance(app)
        val dao = db.quranLocalDao()
        runBlocking {
            val settingsRepo = SettingsRepository(app)
            settingsRepo.resetAllSettings()
            settingsRepo.setBrowseMode(BrowseMode.PAGE_BY_PAGE)
            settingsRepo.setShowTashkeel(true)

            val surah3Entities = (1..200).map { num ->
                CachedAyahEntity(
                    globalNumber = 293 + num,
                    surahNumber = 3,
                    surahName = "آل عمران",
                    numberInSurah = num,
                    page = 50,
                    juz = 3,
                    textUthmani = when (num) {
                        1 -> "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ"
                        2 -> "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ"
                        else -> "آية $num"
                    },
                    tafsirMuyassar = "",
                    translationEn = "",
                    wordMeaning = ""
                )
            }
            dao.upsertAyahs(surah3Entities)
        }

        val quranRepo = QuranRepository(app, dao)
        val settingsRepo = SettingsRepository(app)
        val audioDlManager = AudioDownloadManager(app)
        val player = QuranAudioPlayer { reciterId, globalAyah ->
            audioDlManager.resolveLocalAudioFile(reciterId, globalAyah, AudioStorageMode.INTERNAL_APP)
        }
        val viewModel = QuranViewModel(
            localStore = LocalQuranStoreRepository(dao),
            cloudSync = null,
            quranRepository = quranRepo,
            prefs = UserPreferencesDataStore(app),
            settingsRepository = settingsRepo,
            audioDownloadManager = audioDlManager,
            audioPlayer = player,
            aiRepository = QuranAiRepository(context = app, localDao = dao, quranRepository = quranRepo),
            initialAuthUser = null,
            appContext = app.applicationContext
        )
        viewModel.loadSurah(3, 1)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings(browseMode = BrowseMode.PAGE_BY_PAGE)) {
                    MushafScreen(
                        viewModel = viewModel,
                        onOpenIndex = {},
                        onOpenAudioPlayer = {}
                    )
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("الٓمٓ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Only the single centered opening Basmala should exist
        assertEquals(1, composeRule.onAllNodes(hasTestTag("mushaf_page_basmala")).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("mushaf_page_basmala").assertIsDisplayed()

        // No duplicate inline Uthmanic Basmala inside the Ayah body
        assertFalse(
            composeRule.onAllNodesWithText("بِسْمِ ٱللَّهِ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }
}
