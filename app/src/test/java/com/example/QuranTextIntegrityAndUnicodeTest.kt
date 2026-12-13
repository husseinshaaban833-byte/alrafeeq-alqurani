package com.example

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflineQuranData
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.ArabicFontChoice
import com.example.data.model.Ayah
import com.example.data.remote.QuranRepository
import com.example.util.ArabicTextUtils
import com.example.util.ShareCardHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.text.Normalizer

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuranTextIntegrityAndUnicodeTest {

    // All 7 mandatory stress test verse categories from audit spec
    private val shortVerse = "قُلْ هُوَ اللَّهُ أَحَدٌ"
    private val longMaddTanweenVerse =
        "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا تَدَايَنتُم بِدَيْنٍ إِلَىٰ أَجَلٍ مُّسَمًّى فَاكْتُبُوهُ ۚ وَلْيَكْتُب بَّيْنَكُمْ كَاتِبٌ بِالْعَدْلِ"
    private val waqfSajdahSaktahVerse =
        "كَلَّا بَلْ ۜ رَانَ عَلَىٰ قُلُوبِهِم مَّا كَانُوا يَكْسِبُونَ ۞ وَاسْجُدْ وَاقْتَرِب ۩ ۝"
    private val repeatedHarakatVerse =
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ مَلِكِ يَوْمِ الدِّينِ"
    private val stackedShaddahTanweenVerse =
        "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۖ مُحَمَّدٌ رَّسُولُ اللَّهِ ۖ جَنٍّ مُّبِينٍ"
    private val longWordWrapBoundaryVerse =
        "فَسَيَكْفِيكَهُمُ اللَّهُ ۚ وَهُوَ السَّمِيعُ الْعَلِيمُ أَنُلْزِمُكُمُوهَا وَأَنتُمْ لَهَا كَارِهُونَ"
    private val layeredTajweedAndSearchVerse =
        "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ مَٰلِكِ يَوْمِ ٱلدِّينِ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"

    private val stressVerses = listOf(
        shortVerse,
        longMaddTanweenVerse,
        waqfSajdahSaktahVerse,
        repeatedHarakatVerse,
        stackedShaddahTanweenVerse,
        longWordWrapBoundaryVerse,
        layeredTajweedAndSearchVerse
    )

    @Test
    fun `codePoints count and raw UTF-16 equality remain 100 percent identical across all non-destructive pipelines`() {
        stressVerses.forEach { raw ->
            val rawCodePoints = raw.codePoints().count()

            val tajweed = ArabicTextUtils.buildTajweedAnnotatedText(
                text = raw,
                baseColor = Color.White,
                fontChoice = ArabicFontChoice.AMIRI_QURAN,
                enableTajweed = true
            )
            assertEquals("CodePoint mismatch in Tajweed mode for: $raw", rawCodePoints, tajweed.text.codePoints().count())
            assertEquals("Text mutation in Tajweed mode", raw, tajweed.text)

            val plainCairo = ArabicTextUtils.buildTajweedAnnotatedText(
                text = raw,
                baseColor = Color.White,
                fontChoice = ArabicFontChoice.CAIRO,
                searchQuery = "الله",
                enableTajweed = false
            )
            assertEquals("CodePoint mismatch in Cairo+Search mode", rawCodePoints, plainCairo.text.codePoints().count())
            assertEquals("Text mutation in Cairo+Search mode", raw, plainCairo.text)

            val layered = ArabicTextUtils.buildTajweedAnnotatedText(
                text = raw,
                baseColor = Color.White,
                fontChoice = ArabicFontChoice.CAIRO,
                searchQuery = "الرحمن",
                enableTajweed = true
            )
            assertEquals("CodePoint mismatch in Layered Tajweed+Search mode", rawCodePoints, layered.text.codePoints().count())
            assertEquals("Text mutation in Layered Tajweed+Search mode", raw, layered.text)
        }
    }

    @Test
    fun `all bundled offline quran ayahs preserve exact codePoints after Tajweed annotation`() {
        val all = OfflineQuranData.getAllOfflineAyahs()
        assertTrue(all.isNotEmpty())
        all.forEach { ayah ->
            val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                text = ayah.textUthmani,
                baseColor = Color.Black,
                fontChoice = ArabicFontChoice.AMIRI_QURAN
            )
            assertEquals(ayah.textUthmani.codePoints().count(), annotated.text.codePoints().count())
            assertEquals(ayah.textUthmani, annotated.text)
        }
    }

    @Test
    fun `stripTashkeel removes optional harakat while preserving Uthmanic structural symbols`() {
        val stripped = ArabicTextUtils.stripTashkeel(waqfSajdahSaktahVerse)
        // Must preserve Waqf/Saktah (ۜ), Hizb (۞), Sajdah (۩), End of Ayah (۝)
        assertTrue("Missing Saktah mark", stripped.contains('\u06DC'))
        assertTrue("Missing Rub El Hizb", stripped.contains('\u06DE'))
        assertTrue("Missing Sajdah mark", stripped.contains('\u06E9'))
        assertTrue("Missing End of Ayah", stripped.contains('\u06DD'))
        // Must strip basic harakat (fatha/kasra/damma/shaddah/sukun)
        assertFalse(stripped.contains('\u064E'))
        assertFalse(stripped.contains('\u0650'))
        assertFalse(stripped.contains('\u0651'))

        // Structural Tatweel and Maddah/Hamza above must also survive display tashkeel toggle
        val waqfTatweel = "قِيلَ ۖ مَنْ ۜ رَاقٍ ـ ءَامَنَ"
        val strippedWaqf = ArabicTextUtils.stripTashkeel(waqfTatweel)
        assertTrue(strippedWaqf.contains('\u06D6'))
        assertTrue(strippedWaqf.contains('\u06DC'))
        assertTrue(strippedWaqf.contains('\u0640'))
    }

    @Test
    fun `normalizeForSearch handles diacritics, Uthmanic Alef Wasla, NFD decomposed text, BiDi marks, and Persian forms`() {
        val decomposed = Normalizer.normalize("أَعُوذُ بِاللَّهِ", Normalizer.Form.NFD)
        val withControls = "\u200F\u202Bأَعُوذُ\u200B بِٱللَّهِ\u06DC \uFEFF"
        assertEquals("اعوذ بالله", ArabicTextUtils.normalizeForSearch(decomposed))
        assertEquals("اعوذ بالله", ArabicTextUtils.normalizeForSearch(withControls))
        assertEquals("الرحمن الرحيم", ArabicTextUtils.normalizeForSearch("ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۞"))
        assertEquals("موسى عيسى".let { ArabicTextUtils.normalizeForSearch(it) }, "موسي عيسي")
        assertEquals("رحمه", ArabicTextUtils.normalizeForSearch("رَحْمَةً"))
    }

    @Test
    fun `Room persistence and UTF-8 JSON cache round-trip preserve exact Quranic codePoints`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val store = LocalQuranStoreRepository(db.quranLocalDao())
            val ayah = Ayah(
                globalNumber = 6236,
                surahNumber = 96,
                surahName = "العلق",
                numberInSurah = 19,
                page = 597,
                juz = 30,
                textUthmani = waqfSajdahSaktahVerse,
                tafsirMuyassar = "تفسير الاختبار",
                translationEn = "Test translation"
            )
            store.saveBookmark(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.page,
                ayahText = ayah.textUthmani,
                colorTag = com.example.data.model.BookmarkColorTag.GREEN,
                note = "علامة سجدة وسكتة",
                pageLevel = false
            )
            val savedFav = store.getFavoritesSnapshot().first()
            assertEquals(waqfSajdahSaktahVerse.codePoints().count(), savedFav.ayahText.codePoints().count())
            assertEquals(waqfSajdahSaktahVerse, savedFav.ayahText)

            // Verify QuranRepository UTF-8 JSON edition round-trip
            val cacheDir = File(context.filesDir, "quran_cache").apply { mkdirs() }
            val editionFile = File(cacheDir, "edition_test_utf8.json")
            try {
                editionFile.writeText("""{"96_19":"$waqfSajdahSaktahVerse"}""", Charsets.UTF_8)
                val quranRepo = QuranRepository(context, db.quranLocalDao())
                val loaded = quranRepo.loadDownloadedEditionMap("test.utf8")
                assertEquals(waqfSajdahSaktahVerse, loaded["96_19"])
                assertEquals(
                    waqfSajdahSaktahVerse.codePoints().count(),
                    loaded["96_19"]!!.codePoints().count()
                )
            } finally {
                editionFile.delete()
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun `clipboard copy preserves raw Uthmanic codePoints without loss`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ayah = Ayah(
            globalNumber = 1,
            surahNumber = 83,
            surahName = "المطففين",
            numberInSurah = 14,
            page = 588,
            juz = 30,
            textUthmani = waqfSajdahSaktahVerse,
            tafsirMuyassar = "",
            translationEn = ""
        )
        ShareCardHelper.copyAyahText(context, ayah)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(copied.contains(waqfSajdahSaktahVerse))
        assertTrue(copied.contains('\u06DC'))
        assertTrue(copied.contains('\u06E9'))
        assertTrue(copied.contains("١٤"))
    }
}
