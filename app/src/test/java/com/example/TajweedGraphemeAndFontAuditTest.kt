package com.example

import androidx.compose.ui.graphics.Color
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
    fun `layered Tajweed and Search Highlight preserves Tajweed foreground without breaking cursive joining`() {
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
        // Must preserve unbroken text and NEVER inject mid-word fontWeight/fontSize/letterSpacing changes
        assertEquals(text, annotated.text)
        annotated.spanStyles.forEach { span ->
            assertEquals("Mid-word fontWeight must remain null to preserve cursive joining", null, span.item.fontWeight)
            assertEquals(androidx.compose.ui.unit.TextUnit.Unspecified, span.item.fontSize)
            assertEquals(androidx.compose.ui.unit.TextUnit.Unspecified, span.item.letterSpacing)
        }
        // Cluster "نَّ" inside "إِنَّ" must simultaneously carry ghunnahColor + highlightBg
        val clusters = ArabicTextUtils.graphemeClusterRanges(text)
        val noonShaddaRange = clusters[1]
        val matchingSpan = annotated.spanStyles.first {
            it.start <= noonShaddaRange.first && it.end >= noonShaddaRange.last + 1
        }
        assertEquals(ghunnahColor, matchingSpan.item.color)
        assertEquals(highlightBg, matchingSpan.item.background)
    }

    @Test
    fun `Cairo font applies QuranFontFamily fallback to standalone symbols and whole connected words without tofu`() {
        val verseWithWaqfAndSajdah = "قِفْ ۖ قَالُوٓا۟ وَاسْجُدْ ۩"
        val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
            text = verseWithWaqfAndSajdah,
            baseColor = Color.White,
            fontChoice = ArabicFontChoice.CAIRO,
            enableTajweed = false
        )
        val fallbackSpans = annotated.spanStyles.filter { it.item.fontFamily == QuranFontFamily }
        // Must cover standalone ۖ, the entire connected word "قَالُوٓا۟" (containing 0x06E4 & 0x06DF), and standalone ۩
        assertEquals("Expected 3 whole-word/symbol fallback spans", 3, fallbackSpans.size)
        val slices = fallbackSpans.map { verseWithWaqfAndSajdah.substring(it.start, it.end) }
        assertTrue("Expected fallback span containing Waqf mark 0x06D6, was $slices", slices.any { it.contains('\u06D6') })
        assertTrue("Whole word with Uthmanic mark must share one font span, was $slices", slices.any { it == "قَالُوٓا۟" })
        assertTrue("Expected fallback span containing Sajdah mark 0x06E9, was $slices", slices.any { it.contains('\u06E9') })
    }

    @Test
    fun `all bundled font binaries contain real Arabic glyphs, OpenType ccmp-mark-mkmk-rlig-liga, and bold weights`() {
        val fontDir = findFontDir()
        assertTrue("res/font directory must exist: ${fontDir.absolutePath}", fontDir.exists())

        val requiredQuranicCodePoints = listOf(
            0x0622, 0x0627, 0x0628, 0x0644, 0x0645, 0x0646, 0x0647, 0x0648, 0x0649, 0x064A, // core + madd letters
            0x064B, 0x064C, 0x064D, 0x064E, 0x064F, 0x0650, 0x0651, 0x0652, // harakat
            0x0653, 0x0670, 0x0671, // maddah above, dagger alef, alef wasla
            0x06DF, 0x06E1, 0x06E4, 0x06E5, 0x06E6, // uthmanic zero, quranic sukun, high madda, small waw/yeh
            0x06D6, 0x06D7, 0x06DA, 0x06DC, 0x06DD, 0x06DE, 0x06E9, // waqf, saktah, ayah, hizb, sajdah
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
            assertTrue("$fileName GSUB must include ccmp", "ccmp" in info.gsubFeatures)
            assertTrue("$fileName GSUB must include rlig", "rlig" in info.gsubFeatures)
            assertTrue("$fileName GSUB must include init/medi/fina", setOf("init", "medi", "fina").all { it in info.gsubFeatures })
            if (fileName != "amiri_quran.ttf") {
                assertTrue("$fileName GSUB must include liga", "liga" in info.gsubFeatures)
            }
            assertTrue("$fileName GPOS must include mark & mkmk", "mark" in info.gposFeatures && "mkmk" in info.gposFeatures)
            val missing = requiredQuranicCodePoints.filter { it !in info.codePoints }
            assertTrue("$fileName missing Quranic codePoints: ${missing.map { "0x%X".format(it) }}", missing.isEmpty())
            if (fileName.contains("_bold")) {
                assertTrue("$fileName OS/2 weight must be bold (>=700), was ${info.weightClass}", info.weightClass >= 700)
            }
        }

        // Cairo regular & bold must also contain Arabic alphabet, harakat, dagger alef & OpenType mark/ccmp tables
        listOf("cairo.ttf" to 400, "cairo_bold.ttf" to 700).forEach { (fileName, minWeight) ->
            val file = File(fontDir, fileName)
            assertTrue("Missing $fileName", file.exists())
            val info = inspectTtf(file.readBytes())
            assertTrue("$fileName must include Arabic letters & Dagger Alef", 0x0627 in info.codePoints && 0x0644 in info.codePoints && 0x0670 in info.codePoints)
            assertTrue("$fileName must include GPOS mark & mkmk", "mark" in info.gposFeatures && "mkmk" in info.gposFeatures)
            assertTrue("$fileName must include GSUB ccmp & rlig", "ccmp" in info.gsubFeatures && "rlig" in info.gsubFeatures)
            assertTrue("$fileName weight >= $minWeight", info.weightClass >= minWeight)
        }
    }

    @Test
    fun `prepareForQuranDisplay fixes medial small Yeh only between joinable letters and preserves final or post-Alef U+06E6`() {
        // Medial U+06E6 flanked by dual-joining left + right/dual-joining right must expand to Tatweel + High Yeh (ـۧ)
        assertEquals("إِبْرَٰهِـۧمَ", ArabicTextUtils.prepareForQuranDisplay("إِبْرَٰهِۦمَ"))
        assertEquals("إِبْرَٰهِـۧمُ", ArabicTextUtils.prepareForQuranDisplay("إِبْرَٰهِۦمُ"))
        assertEquals("إِبْرَٰهِـۧمِ", ArabicTextUtils.prepareForQuranDisplay("إِبْرَٰهِۦمِ"))
        assertEquals("وَإِبْرَٰهِـۧمَ", ArabicTextUtils.prepareForQuranDisplay("وَإِبْرَٰهِۦمَ"))
        assertEquals("ٱلنَّبِيِّـۧنَ", ArabicTextUtils.prepareForQuranDisplay("ٱلنَّبِيِّۦنَ"))
        assertEquals("وَٱلنَّبِيِّـۧنَ", ArabicTextUtils.prepareForQuranDisplay("وَٱلنَّبِيِّۦنَ"))
        assertEquals("رَبَّٰنِيِّـۧنَ", ArabicTextUtils.prepareForQuranDisplay("رَبَّٰنِيِّۦنَ"))
        assertEquals("ٱلْحَوَارِيِّـۧنَ", ArabicTextUtils.prepareForQuranDisplay("ٱلْحَوَارِيِّۦنَ"))
        assertEquals("ٱلْأُمِّيِّـۧنَ", ArabicTextUtils.prepareForQuranDisplay("ٱلْأُمِّيِّۦنَ"))

        // Word-final U+06E6 and post-Alef U+06E6 must remain untouched
        assertEquals("بِهِۦ", ArabicTextUtils.prepareForQuranDisplay("بِهِۦ"))
        assertEquals("يَسْتَحْىِۦٓ", ArabicTextUtils.prepareForQuranDisplay("يَسْتَحْىِۦٓ"))
        assertEquals("إِۦلَٰفِهِمْ", ArabicTextUtils.prepareForQuranDisplay("إِۦلَٰفِهِمْ"))
    }

    @Test
    fun `Tajweed and Search SpanStyles never insert boundaries between cursively joined Arabic letters`() {
        val baqarahSamples = listOf(
            "وَإِذِ ٱبْتَلَىٰٓ إِبْرَٰهِۦمَ رَبُّهُۥ بِكَلِمَٰتٍ فَأَتَمَّهُنَّ ۖ قَالَ إِنِّى جَاعِلُكَ لِلنَّاسِ إِمَامًا",
            "فَبَعَثَ ٱللَّهُ ٱلنَّبِيِّۦنَ مُبَشِّرِينَ وَمُنذِرِينَ",
            "وَعَلَىٰ ذَوِى ٱلْقُرْبَىٰ وَٱلْيَتَٰمَىٰ وَٱلْمَسَٰكِينِ وَٱبْنِ ٱلسَّبِيلِ وَأَقَامَ ٱلصَّلَوٰةَ"
        )
        val queries = listOf(null, "ابراهيم", "بكلمات", "النبيين", "الناس", "الصلاة")

        for (raw in baqarahSamples) {
            for (font in ArabicFontChoice.entries) {
                for (tajweed in listOf(true, false)) {
                    for (query in queries) {
                        val annotated = ArabicTextUtils.buildTajweedAnnotatedText(
                            text = raw,
                            baseColor = Color.White,
                            fontChoice = font,
                            searchQuery = query,
                            enableTajweed = tajweed
                        )
                        val display = annotated.text
                        for (span in annotated.spanStyles) {
                            listOf(span.start, span.end).forEach { boundary ->
                                if (boundary in 1 until display.length) {
                                    assertFalse(
                                        "Span boundary $boundary splits cursively joined Arabic letters in '$display' (font=$font, tajweed=$tajweed, query=$query)",
                                        splitsCursiveJoinAt(display, boundary)
                                    )
                                }
                            }
                        }

                        // Verify exact unbroken substrings stay within a single SpanStyle
                        val unbrokenRuns = listOf(
                            "بِكَلِمَٰتٍ",
                            "تَمَّهُنَّ",
                            "لِلنَّا",
                            "هِـۧمَ",
                            "لنَّبِيِّـۧنَ",
                            "عَلَىٰ",
                            "بْنِ",
                            "مَسَٰكِ"
                        )
                        for (run in unbrokenRuns) {
                            val idx = display.indexOf(run)
                            if (idx >= 0) {
                                val runEnd = idx + run.length
                                val covering = annotated.spanStyles.any { it.start <= idx && it.end >= runEnd }
                                assertTrue(
                                    "Connected cursive run '$run' [$idx..$runEnd) was split across spans in '$display' (spans=${annotated.spanStyles.map { "${it.start}..${it.end}" }})",
                                    covering
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `HarfBuzz shapes prepared Ibrahim and Nabiyyeen without isolated medial or final glyphs across all Quran fonts`() {
        System.setProperty("java.awt.headless", "true")
        val fontDir = findFontDir()
        val frc = java.awt.font.FontRenderContext(null, true, true)
        val quranFonts = listOf(
            "amiri_quran.ttf",
            "amiri.ttf",
            "scheherazade_new.ttf",
            "noto_naskh_arabic.ttf"
        )

        fun shapedGlyphs(font: java.awt.Font, text: String): List<Int> {
            val chars = text.toCharArray()
            val gv = font.layoutGlyphVector(frc, chars, 0, chars.size, java.awt.Font.LAYOUT_RIGHT_TO_LEFT)
            return (0 until gv.numGlyphs).map { gv.getGlyphCode(it) }
        }

        quranFonts.forEach { fileName ->
            val fontFile = File(fontDir, fileName)
            assertTrue("Missing $fileName", fontFile.exists())
            val awtFont = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, fontFile).deriveFont(48f)

            // Exclude shared ccmp mark/dot glyphs (e.g. Noto Naskh dot decomposition) so only true isolated base glyphs remain.
            val hehIsolBaseGlyphs = shapedGlyphs(awtFont, "\u0647").toSet() - shapedGlyphs(awtFont, "\u0647\u0640").toSet()
            val meemIsolBaseGlyphs = shapedGlyphs(awtFont, "\u0645").toSet() - shapedGlyphs(awtFont, "\u0640\u0645").toSet()
            val noonIsolBaseGlyphs = shapedGlyphs(awtFont, "\u0646").toSet() -
                shapedGlyphs(awtFont, "\u0640\u0646").toSet() -
                shapedGlyphs(awtFont, "\u0640\u0646\u0640").toSet()

            assertTrue("$fileName must distinguish isolated vs initial Heh", hehIsolBaseGlyphs.isNotEmpty())
            assertTrue("$fileName must distinguish isolated vs final Meem", meemIsolBaseGlyphs.isNotEmpty())
            assertTrue("$fileName must distinguish isolated vs connected Noon", noonIsolBaseGlyphs.isNotEmpty())

            // Confirm un-normalized raw "هِۦم" breaks into isolated base glyphs in OpenType
            val brokenCodes = shapedGlyphs(awtFont, "\u0647\u0650\u06E6\u0645")
            assertTrue(
                "$fileName sanity check: raw un-normalized 'هِۦم' expected isolated meem ($meemIsolBaseGlyphs), got $brokenCodes",
                brokenCodes.any { it in meemIsolBaseGlyphs }
            )

            // Fixed presentation form "إِبْرَٰهِـۧمَ" must never emit isolated heh/meem or .notdef glyph 0
            val fixedIbrahim = ArabicTextUtils.prepareForQuranDisplay("إِبْرَٰهِۦمَ")
            val ibrahimCodes = shapedGlyphs(awtFont, fixedIbrahim)
            assertFalse("$fileName emitted .notdef glyph 0 for fixed Ibrahim: $ibrahimCodes", 0 in ibrahimCodes)
            assertFalse(
                "$fileName emitted isolated Heh ($hehIsolBaseGlyphs) for fixed Ibrahim: $ibrahimCodes",
                ibrahimCodes.any { it in hehIsolBaseGlyphs }
            )
            assertFalse(
                "$fileName emitted isolated Meem ($meemIsolBaseGlyphs) for fixed Ibrahim: $ibrahimCodes",
                ibrahimCodes.any { it in meemIsolBaseGlyphs }
            )

            // Fixed presentation form "ٱلنَّبِيِّـۧنَ" must never emit isolated Noon or .notdef glyph 0
            val fixedNabiyyeen = ArabicTextUtils.prepareForQuranDisplay("ٱلنَّبِيِّۦنَ")
            val nabiyyeenCodes = shapedGlyphs(awtFont, fixedNabiyyeen)
            assertFalse("$fileName emitted .notdef glyph 0 for fixed Nabiyyeen: $nabiyyeenCodes", 0 in nabiyyeenCodes)
            assertFalse(
                "$fileName emitted isolated Noon ($noonIsolBaseGlyphs) for fixed Nabiyyeen: $nabiyyeenCodes",
                nabiyyeenCodes.any { it in noonIsolBaseGlyphs }
            )
        }
    }

    private fun splitsCursiveJoinAt(text: String, boundary: Int): Boolean {
        var leftIdx = boundary - 1
        while (leftIdx >= 0 && Character.getType(text[leftIdx]) == Character.NON_SPACING_MARK.toInt()) {
            leftIdx--
        }
        var rightIdx = boundary
        while (rightIdx < text.length && Character.getType(text[rightIdx]) == Character.NON_SPACING_MARK.toInt()) {
            rightIdx++
        }
        if (leftIdx < 0 || rightIdx >= text.length) return false
        val left = text[leftIdx]
        val right = text[rightIdx]
        val dualJoining = setOf(
            '\u0626', '\u0628', '\u062A', '\u062B', '\u062C', '\u062D', '\u062E',
            '\u0633', '\u0634', '\u0635', '\u0636', '\u0637', '\u0638', '\u0639', '\u063A',
            '\u0640', '\u0641', '\u0642', '\u0643', '\u0644', '\u0645', '\u0646', '\u0647',
            '\u0649', '\u064A', '\u06CC'
        )
        val rightJoining = setOf(
            '\u0622', '\u0623', '\u0624', '\u0625', '\u0627',
            '\u0629', '\u062F', '\u0630', '\u0631', '\u0632',
            '\u0648', '\u0671'
        )
        return left in dualJoining && (right in dualJoining || right in rightJoining)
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
        val gsubFeatures: Set<String>,
        val gposFeatures: Set<String>,
        val weightClass: Int
    )

    private fun readFeatureTags(bytes: ByteArray, tableOffset: Int): Set<String> {
        if (tableOffset < 0) return emptySet()
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val featureListRel = buf.getShort(tableOffset + 6).toInt() and 0xFFFF
        val featureListOff = tableOffset + featureListRel
        val count = buf.getShort(featureListOff).toInt() and 0xFFFF
        val tags = HashSet<String>(count)
        for (i in 0 until count) {
            val recOff = featureListOff + 2 + i * 6
            tags.add(String(bytes, recOff, 4, Charsets.ISO_8859_1))
        }
        return tags
    }

    private fun inspectTtf(bytes: ByteArray): TtfInfo {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val numTables = buf.getShort(4).toInt() and 0xFFFF
        var cmapOff = -1
        var os2Off = -1
        var gposOff = -1
        var gsubOff = -1

        for (i in 0 until numTables) {
            val entry = 12 + i * 16
            val tag = String(bytes, entry, 4, Charsets.ISO_8859_1)
            val offset = buf.getInt(entry + 8)
            when (tag) {
                "cmap" -> cmapOff = offset
                "OS/2" -> os2Off = offset
                "GPOS" -> gposOff = offset
                "GSUB" -> gsubOff = offset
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
        return TtfInfo(
            codePoints = cps,
            hasGpos = gposOff >= 0,
            hasGsub = gsubOff >= 0,
            gsubFeatures = readFeatureTags(bytes, gsubOff),
            gposFeatures = readFeatureTags(bytes, gposOff),
            weightClass = weight
        )
    }
}
