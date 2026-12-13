package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.data.model.ArabicFontChoice
import com.example.ui.theme.QuranFontFamily
import com.example.util.ArabicTextUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TajweedGraphemeAndFontAuditTest {

    private val stackedAndUthmanicSamples = listOf(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۖ مُحَمَّدٌ رَّسُولُ اللَّهِ",
        "كَلَّا بَلْ ۜ رَانَ عَلَىٰ قُلُوبِهِم مَّا كَانُوا يَكْسِبُونَ ۞ وَاسْجُدْ وَاقْتَرِب ۩ ۝",
        "وَأَنَّهُ إِلَىٰ رَبِّكَ الْمُنتَهَىٰ ۖ فَأَغْنَىٰ وَأَقْنَىٰ",
        "يَا أَيُّهَا الَّذِينَ آمَنُوا قُوا أَنفُسَكُمْ وَأَهْلِيكُمْ نَارًا",
        "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ"
    )

    @Test
    fun `every Tajweed and Search SpanStyle boundary aligns strictly with ICU Grapheme Cluster boundaries`() {
        val queries = listOf(null, "الله", "الرحمن", "إنا", "قلوبهم", "الصراط")
        for (sample in stackedAndUthmanicSamples) {
            val clusters = ArabicTextUtils.graphemeClusterRanges(sample)
            val validBoundaries = HashSet<Int>(clusters.size + 1).apply {
                add(0)
                clusters.forEach { add(it.last + 1) }
            }

            for (font in ArabicFontChoice.entries) {
                for (q in queries) {
                    val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                        text = sample,
                        baseColor = Color.White,
                        fontChoice = font,
                        searchQuery = q,
                        enableTajweed = true
                    )
                    assertEquals(sample, annotated.text)
                    annotated.spanStyles.forEach { span ->
                        assertTrue(
                            "Span start ${span.start} splits grapheme cluster in '$sample' (font=$font, query=$q)",
                            span.start in validBoundaries
                        )
                        assertTrue(
                            "Span end ${span.end} splits grapheme cluster in '$sample' (font=$font, query=$q)",
                            span.end in validBoundaries
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `adjacent non-Tajweed clusters coalesce to preserve Arabic shaping and avoid per-char spans`() {
        val plainSample = "الحمد لله رب العالمين"
        val plainAnnotated = ArabicTextUtils.buildTajweedAnnotatedText(
            text = plainSample,
            baseColor = Color.Black,
            fontChoice = ArabicFontChoice.AMIRI_QURAN,
            enableTajweed = false
        )
        assertEquals("Uncolored Arabic text must emit a single continuous span", 1, plainAnnotated.spanStyles.size)
        assertEquals(0, plainAnnotated.spanStyles.first().start)
        assertEquals(plainSample.length, plainAnnotated.spanStyles.first().end)
    }

    @Test
    fun `stacked Shaddah plus Tanween on Noon or Meem keeps entire cluster in Ghunnah span`() {
        val word = "جَنٍّ مُّبِينٍ"
        val ghunnahColor = Color(0xFF52B788)
        val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
            text = word,
            baseColor = Color.White,
            ghunnahColor = ghunnahColor
        )
        // First cluster of 'جَنٍّ' is 'جَ', second cluster is 'نٍّ' (ن + shaddah + kasratan)
        val clusters = ArabicTextUtils.graphemeClusterRanges(word)
        val noonCluster = clusters[1]
        assertEquals("ن\u0651\u064D", word.substring(noonCluster.first, noonCluster.last + 1))

        val coveringSpan = annotated.spanStyles.firstOrNull {
            it.start <= noonCluster.first && it.end >= noonCluster.last + 1
        }
        assertTrue("Noon+Shaddah+Kasratan must stay intact in one span", coveringSpan != null)
        assertEquals(ghunnahColor, coveringSpan!!.item.color)
    }

    @Test
    fun `layered Tajweed and Search Highlight preserves Tajweed foreground while adding Bold and highlight background`() {
        val text = "إِنَّ اللَّهَ غَفُورٌ رَّحِيمٌ"
        val ghunnahColor = Color(0xFF52B788)
        val highlightBg = Color(0x55C9A961)
        val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
            text = text,
            baseColor = Color.White,
            ghunnahColor = ghunnahColor,
            searchQuery = "ان",
            searchHighlightBg = highlightBg,
            enableTajweed = true
        )
        // Cluster "نَّ" inside "إِنَّ" must simultaneously carry ghunnahColor + highlightBg + Bold
        val clusters = ArabicTextUtils.graphemeClusterRanges(text)
        val noonShaddaRange = clusters[1]
        val matchingSpan = annotated.spanStyles.first {
            it.start <= noonShaddaRange.first && it.end >= noonShaddaRange.last + 1
        }
        assertEquals(ghunnahColor, matchingSpan.item.color)
        assertEquals(highlightBg, matchingSpan.item.background)
        assertEquals(FontWeight.Bold, matchingSpan.item.fontWeight)
    }

    @Test
    fun `Cairo font applies QuranFontFamily fallback to entire Uthmanic cluster without tofu`() {
        val verseWithWaqfAndSajdah = "قِفْ ۖ وَاسْجُدْ ۩"
        val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
            text = verseWithWaqfAndSajdah,
            baseColor = Color.White,
            fontChoice = ArabicFontChoice.CAIRO,
            enableTajweed = true
        )
        val fallbackSpans = annotated.spanStyles.filter { it.item.fontFamily == QuranFontFamily }
        assertEquals("Expected fallback spans for ۖ and ۩", 2, fallbackSpans.size)
        fallbackSpans.forEach { span ->
            val slice = verseWithWaqfAndSajdah.substring(span.start, span.end)
            assertTrue(slice.contains('\u06D6') || slice.contains('\u06E9'))
        }
    }

    @Test
    fun `all bundled font binaries contain real Arabic glyphs, GPOS, GSUB, and bold weights`() {
        val fontDir = findFontDir()
        assertTrue("res/font directory must exist: ${fontDir.absolutePath}", fontDir.exists())

        val requiredQuranicCodePoints = listOf(
            0x0627, 0x0628, 0x0644, 0x0645, 0x0646, 0x0647, 0x064A, // core letters
            0x064B, 0x064C, 0x064D, 0x064E, 0x064F, 0x0650, 0x0651, 0x0652, // harakat
            0x0653, 0x0670, 0x0671, // maddah, dagger alef, alef wasla
            0x06D6, 0x06D7, 0x06DC, 0x06DD, 0x06DE, 0x06E9, // waqf, saktah, ayah, hizb, sajdah
            0x0660, 0x0661, 0x0669, 0xFD3E, 0xFD3F // Arabic digits + ornate parens
        )

        val quranFonts = listOf(
            "amiri_quran.ttf",
            "amiri.ttf",
            "amiri_bold.ttf",
            "scheherazade_new.ttf",
            "scheherazade_new_bold.ttf",
            "noto_naskh_arabic.ttf",
            "noto_naskh_arabic_bold.ttf"
        )
        quranFonts.forEach { fileName ->
            val file = File(fontDir, fileName)
            assertTrue("Missing font file $fileName", file.exists())
            val info = inspectTtf(file.readBytes())
            assertTrue("$fileName must include GPOS", info.hasGpos)
            assertTrue("$fileName must include GSUB", info.hasGsub)
            val missing = requiredQuranicCodePoints.filter { it !in info.codePoints }
            assertTrue("$fileName missing Quranic codePoints: ${missing.map { "0x%X".format(it) }}", missing.isEmpty())
            if (fileName.contains("_bold")) {
                assertTrue("$fileName OS/2 weight must be bold (>=700), was ${info.weightClass}", info.weightClass >= 700)
            }
        }

        // Cairo regular & bold must also contain Arabic alphabet & harakat (while Uthmanic marks fallback via ArabicTextUtils)
        listOf("cairo.ttf" to 400, "cairo_bold.ttf" to 700).forEach { (fileName, minWeight) ->
            val file = File(fontDir, fileName)
            assertTrue("Missing $fileName", file.exists())
            val info = inspectTtf(file.readBytes())
            assertTrue("$fileName must include Arabic letters", 0x0627 in info.codePoints && 0x0644 in info.codePoints)
            assertTrue("$fileName must include GPOS", info.hasGpos)
            assertTrue("$fileName weight >= $minWeight", info.weightClass >= minWeight)
        }
    }

    private fun findFontDir(): File {
        val candidates = listOf(
            File("src/main/res/font"),
            File("app/src/main/res/font")
        )
        return candidates.firstOrNull { it.exists() } ?: candidates.first()
    }

    private data class TtfInfo(
        val codePoints: Set<Int>,
        val hasGpos: Boolean,
        val hasGsub: Boolean,
        val weightClass: Int
    )

    private fun inspectTtf(bytes: ByteArray): TtfInfo {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val numTables = buf.getShort(4).toInt() and 0xFFFF
        var cmapOff = -1
        var os2Off = -1
        var hasGpos = false
        var hasGsub = false

        for (i in 0 until numTables) {
            val entry = 12 + i * 16
            val tag = String(bytes, entry, 4, Charsets.ISO_8859_1)
            val offset = buf.getInt(entry + 8)
            when (tag) {
                "cmap" -> cmapOff = offset
                "OS/2" -> os2Off = offset
                "GPOS" -> hasGpos = true
                "GSUB" -> hasGsub = true
            }
        }

        val weight = if (os2Off >= 0) (buf.getShort(os2Off + 4).toInt() and 0xFFFF) else 400
        val cps = HashSet<Int>(2048)
        if (cmapOff >= 0) {
            val numSub = buf.getShort(cmapOff + 2).toInt() and 0xFFFF
            for (i in 0 until numSub) {
                val relOff = buf.getInt(cmapOff + 4 + i * 8 + 4)
                val sub = cmapOff + relOff
                when (buf.getShort(sub).toInt() and 0xFFFF) {
                    4 -> {
                        val segCount = (buf.getShort(sub + 6).toInt() and 0xFFFF) / 2
                        val endBase = sub + 14
                        val startBase = endBase + 2 * segCount + 2
                        for (s in 0 until segCount) {
                            val startCode = buf.getShort(startBase + s * 2).toInt() and 0xFFFF
                            val endCode = buf.getShort(endBase + s * 2).toInt() and 0xFFFF
                            if (startCode == 0xFFFF && endCode == 0xFFFF) continue
                            for (cp in startCode..endCode) cps.add(cp)
                        }
                    }
                    12 -> {
                        val nGroups = buf.getInt(sub + 12)
                        for (g in 0 until nGroups) {
                            val gOff = sub + 16 + g * 12
                            val sc = buf.getInt(gOff)
                            val ec = buf.getInt(gOff + 4)
                            for (cp in sc..ec) cps.add(cp)
                        }
                    }
                }
            }
        }
        return TtfInfo(cps, hasGpos, hasGsub, weight)
    }
}
