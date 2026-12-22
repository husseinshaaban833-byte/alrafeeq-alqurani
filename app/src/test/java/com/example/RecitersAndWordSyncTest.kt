package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.audio.QuranWordSyncEngine
import com.example.data.local.QuranCatalog
import com.example.data.model.ArabicFontChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RecitersAndWordSyncTest {

    @Test
    fun `QuranCatalog contains diverse Arab and Islamic world reciters including Mushaf Al-Muallim and Warsh`() {
        val reciters = QuranCatalog.reciters
        assertTrue("Expected at least 25 reciters, found ${reciters.size}", reciters.size >= 25)
        assertEquals("Reciter IDs must be unique", reciters.size, reciters.map { it.id }.toSet().size)

        // Includes Mushaf Al-Muallim reciters
        val muallim = reciters.filter { it.isMuallim }
        assertTrue(muallim.any { it.id == "ar.husarymuallim" })
        assertTrue(muallim.any { it.id == "ea.khalifaaltunaiji" })

        // Includes diverse Arab & Islamic world countries
        val countries = reciters.map { it.country }.toSet()
        assertTrue(countries.containsAll(listOf("مصر", "السعودية", "الكويت", "الإمارات", "اليمن", "سوريا", "الجزائر", "إيران")))

        // Includes Warsh narration
        assertTrue(reciters.any { it.style.contains("ورش") })

        // Every reciter produces valid HTTPS candidate audio URLs
        reciters.forEach { r ->
            val candidates = r.audioCandidateUrls(surahNumber = 1, ayahNumber = 1, globalAyah = 1)
            assertTrue("No candidate URLs for ${r.id}", candidates.isNotEmpty())
            assertTrue("Invalid URL for ${r.id}: $candidates", candidates.all { it.startsWith("https://") })
        }

        // EveryAyah folders pad surah/ayah to 3 digits each
        val husaryMuallim = reciters.first { it.id == "ar.husarymuallim" }
        assertEquals(
            "https://everyayah.com/data/Husary_Muallim_128kbps/002255.mp3",
            husaryMuallim.primaryAudioUrl(surahNumber = 2, ayahNumber = 255, globalAyah = 262)
        )
    }

    @Test
    fun `QuranWordSyncEngine extracts spoken words ignoring standalone Quranic marks`() {
        val text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۖ"
        val tokens = QuranWordSyncEngine.extractWordTokens(text)
        assertEquals(4, tokens.size)
        assertEquals(0, tokens[0].wordIndex)
        assertEquals("بِسْمِ", tokens[0].tokenText)
        assertEquals(3, tokens[3].wordIndex)
        assertEquals("ٱلرَّحِيمِ", tokens[3].tokenText)
    }

    @Test
    fun `QuranWordSyncEngine weighted timings are ordered and reflect Madd duration`() {
        val text = "وَلَا ٱلضَّآلِّينَ"
        val tokens = QuranWordSyncEngine.extractWordTokens(text)
        val timings = QuranWordSyncEngine.computeWeightedWordTimings(tokens, isMuallim = false)
        assertEquals(2, timings.size)
        assertTrue(timings[0].startFraction >= 0f)
        assertTrue(timings[0].endFraction > timings[0].startFraction)
        assertEquals(timings[0].endFraction, timings[1].startFraction, 0.0001f)
        assertTrue(timings[1].endFraction <= 1f)
        // Word containing Maddah + Shaddah takes longer than "وَلَا"
        val dur0 = timings[0].endFraction - timings[0].startFraction
        val dur1 = timings[1].endFraction - timings[1].startFraction
        assertTrue("Expected Madd word duration ($dur1) > short word ($dur0)", dur1 > dur0)
    }

    @Test
    fun `QuranWordSyncEngine parses Quran com v4 word segments accurately`() {
        val json = """
            {
              "audio_file": {
                "timestamps": [
                  {
                    "verse_key": "1:1",
                    "timestamp_from": 0,
                    "timestamp_to": 6000,
                    "segments": [
                      [1, 0, 1000],
                      [2, 1000, 2500],
                      [3, 2500, 4200],
                      [4, 4200, 6000]
                    ]
                  }
                ]
              }
            }
        """.trimIndent()
        val parsed = QuranWordSyncEngine.parseQuranComSegmentsJson(json)
        val verse1 = parsed[1]
        assertNotNull(verse1)
        assertEquals(4, verse1!!.size)
        assertEquals(0, QuranWordSyncEngine.activeWordIndexFor(0.10f, verse1))
        assertEquals(1, QuranWordSyncEngine.activeWordIndexFor(0.30f, verse1))
        assertEquals(2, QuranWordSyncEngine.activeWordIndexFor(0.55f, verse1))
        assertEquals(3, QuranWordSyncEngine.activeWordIndexFor(0.90f, verse1))
    }

    @Test
    fun `buildRecitedAyahAnnotatedText highlights exact whole word without breaking text`() {
        val raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        val activeBg = Color(0x55C9A961)
        val activeFg = Color(0xFF1A140B)
        val annotated = QuranWordSyncEngine.buildRecitedAyahAnnotatedText(
            rawText = raw,
            showTashkeel = true,
            baseColor = Color.Black,
            fontChoice = ArabicFontChoice.AMIRI_QURAN,
            enableTajweed = true,
            progressFraction = 0.05f,
            remoteSegments = null,
            isMuallim = false,
            ayahHighlightBg = Color(0x22C9A961),
            activeWordBg = activeBg,
            activeWordFg = activeFg,
            applyAyahBg = true
        )
        assertEquals(raw, annotated.text)
        val activeWordSpans = annotated.spanStyles.filter { it.item.background == activeBg }
        assertEquals(1, activeWordSpans.size)
        val span = activeWordSpans.first()
        val highlightedWord = annotated.text.substring(span.start, span.end)
        assertFalse("Highlighted span must not contain whitespace", highlightedWord.contains(' '))
        assertEquals("بِسْمِ", highlightedWord)
    }
}
