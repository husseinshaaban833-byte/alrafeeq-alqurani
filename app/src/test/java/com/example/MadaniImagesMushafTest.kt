package com.example

import com.example.mushafs.core.MushafSourceType
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.madaniimages.MadaniImagesMushafProfile
import com.example.mushafs.madaniimages.MadaniImagesPageMap
import com.example.mushafs.madaniimages.MadaniPageImageRepository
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
class MadaniImagesMushafTest {

    @Test
    fun profile_pageFileName_formatsZeroPaddedPng() {
        assertEquals("page_001.png", MadaniImagesMushafProfile.pageFileName(1))
        assertEquals("page_440.png", MadaniImagesMushafProfile.pageFileName(440))
        assertEquals("page_604.png", MadaniImagesMushafProfile.pageFileName(604))
        assertEquals("page_001.png", MadaniImagesMushafProfile.pageFileName(-5))
        assertEquals("page_604.png", MadaniImagesMushafProfile.pageFileName(999))
    }

    @Test
    fun profile_remoteUrls_containsVerifiedHttpsMirrors() {
        val urls = MadaniImagesMushafProfile.remoteUrlsForPage(440)
        assertTrue(urls.isNotEmpty())
        assertTrue(urls.all { it.startsWith("https://") })
        assertTrue(urls.any { it.endsWith("page440.png") })
    }

    @Test
    fun pageMap_accurateSurahAndJuzForKeyPages() {
        val page1 = MadaniImagesPageMap.getPageHeaderInfo(1)
        assertEquals(1, page1.primarySurah.number)
        assertEquals("الفاتحة", page1.primarySurah.arabicName)
        assertEquals(1, page1.juzInfo.number)

        val page440 = MadaniImagesPageMap.getPageHeaderInfo(440)
        assertEquals(36, page440.primarySurah.number)
        assertEquals("يس", page440.primarySurah.arabicName)
        assertEquals(22, page440.juzInfo.number)
        assertEquals(422..441, MadaniImagesPageMap.getPageRangeForJuz(22))

        val page604 = MadaniImagesPageMap.getSurahsOnPage(604)
        assertEquals(listOf(112, 113, 114), page604)
        assertEquals(30, MadaniImagesPageMap.getJuzForPage(604))
    }

    @Test
    fun registry_exposesMadaniImagesPluginCleanly() {
        val plugin = MushafsRegistry.findPlugin(MadaniImagesMushafProfile.MUSHAF_ID)
        assertNotNull(plugin)
        assertEquals(MushafSourceType.MODULAR_IMAGES, plugin?.definition?.sourceType)
        assertEquals(604, plugin?.pageMap?.totalPages)
        assertTrue(MushafsRegistry.allDefinitions.any { it.id == MadaniImagesMushafProfile.MUSHAF_ID })
    }

    @Test
    fun imageValidator_acceptsPngJpegWebpAndRejectsHtml() {
        val png = ByteArray(3000)
        png[0] = 0x89.toByte()
        png[1] = 0x50
        png[2] = 0x4E
        png[3] = 0x47
        assertTrue(MadaniPageImageRepository.isValidImageBytes(png))

        val jpg = ByteArray(3000)
        jpg[0] = 0xFF.toByte()
        jpg[1] = 0xD8.toByte()
        jpg[2] = 0xFF.toByte()
        assertTrue(MadaniPageImageRepository.isValidImageBytes(jpg))

        val html = "<html><body>404 Not Found</body></html>".padEnd(3000, ' ').toByteArray()
        assertFalse(MadaniPageImageRepository.isValidImageBytes(html))
        assertFalse(MadaniPageImageRepository.isValidImageBytes(ByteArray(100)))
    }

    @Test
    fun tapZone_matchesArabicRtlMushafErgonomics() {
        val width = 1000f
        // Left edge -> NEXT page (التالي)
        assertEquals(
            com.example.mushafs.madaniimages.TapZoneAction.NEXT_PAGE,
            com.example.mushafs.madaniimages.resolvePageTapZone(tapX = 120f, widthPx = width, zoomScale = 1f)
        )
        // Right edge -> PREVIOUS page (السابق)
        assertEquals(
            com.example.mushafs.madaniimages.TapZoneAction.PREVIOUS_PAGE,
            com.example.mushafs.madaniimages.resolvePageTapZone(tapX = 880f, widthPx = width, zoomScale = 1f)
        )
        // Center -> TOGGLE bars / full screen
        assertEquals(
            com.example.mushafs.madaniimages.TapZoneAction.TOGGLE_BARS,
            com.example.mushafs.madaniimages.resolvePageTapZone(tapX = 500f, widthPx = width, zoomScale = 1f)
        )
        // While zoomed in -> edge taps only toggle bars to avoid accidental page turns
        assertEquals(
            com.example.mushafs.madaniimages.TapZoneAction.TOGGLE_BARS,
            com.example.mushafs.madaniimages.resolvePageTapZone(tapX = 80f, widthPx = width, zoomScale = 1.8f)
        )
        assertEquals(
            com.example.mushafs.madaniimages.TapZoneAction.TOGGLE_BARS,
            com.example.mushafs.madaniimages.resolvePageTapZone(tapX = 920f, widthPx = width, zoomScale = 1.8f)
        )
    }

    @Test
    fun exactPageParser_alQuranCloud_parsesSingleAndMultiSurahPages() {
        val multiSurahJson = """
            {
              "code": 200,
              "status": "OK",
              "data": {
                "number": 440,
                "ayahs": [
                  { "numberInSurah": 45, "surah": { "number": 35 } },
                  { "numberInSurah": 1, "surah": { "number": 36 } },
                  { "numberInSurah": 2, "surah": { "number": 36 } },
                  { "numberInSurah": 12, "surah": { "number": 36 } }
                ]
              }
            }
        """.trimIndent()

        val segs = com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
            .parseAlQuranCloudPageSegments(multiSurahJson)
        assertEquals(2, segs.size)
        assertEquals(35, segs[0].surahNumber)
        assertEquals(45, segs[0].startAyah)
        assertEquals(45, segs[0].endAyah)
        assertEquals(36, segs[1].surahNumber)
        assertEquals(1, segs[1].startAyah)
        assertEquals(12, segs[1].endAyah)

        val singleSurahJson = """
            {
              "data": {
                "ayahs": [
                  { "numberInSurah": 13, "surah": { "number": 36 } },
                  { "numberInSurah": 14, "surah": { "number": 36 } },
                  { "numberInSurah": 27, "surah": { "number": 36 } }
                ]
              }
            }
        """.trimIndent()
        val singleSegs = com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
            .parseAlQuranCloudPageSegments(singleSurahJson)
        assertEquals(1, singleSegs.size)
        assertEquals(36, singleSegs[0].surahNumber)
        assertEquals(13, singleSegs[0].startAyah)
        assertEquals(27, singleSegs[0].endAyah)
    }

    @Test
    fun exactPageParser_quranCom_parsesMultiSurahVerseKeys() {
        val json = """
            {
              "verses": [
                { "verse_key": "35:45" },
                { "verse_key": "36:1" },
                { "verse_key": "36:12" }
              ]
            }
        """.trimIndent()
        val segs = com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
            .parseQuranComPageSegments(json)
        assertEquals(2, segs.size)
        assertEquals(35, segs[0].surahNumber)
        assertEquals(45, segs[0].startAyah)
        assertEquals(45, segs[0].endAyah)
        assertEquals(36, segs[1].surahNumber)
        assertEquals(1, segs[1].startAyah)
        assertEquals(12, segs[1].endAyah)
    }

    @Test
    fun exactPageParser_groupAyahRefsToSegments_handlesEmptyAndMalformedInputs() {
        assertTrue(
            com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
                .groupAyahRefsToSegments(emptyList()).isEmpty()
        )
        assertTrue(
            com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
                .parseAlQuranCloudPageSegments("not-json").isEmpty()
        )
        assertTrue(
            com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
                .parseQuranComPageSegments("{}").isEmpty()
        )
        val segs = com.example.mushafs.madaniimages.MadaniExactPageMetadataResolver
            .groupAyahRefsToSegments(listOf(112 to 1, 112 to 4, 113 to 1, 113 to 5, 114 to 1, 114 to 6))
        assertEquals(3, segs.size)
        assertEquals(listOf(112, 113, 114), segs.map { it.surahNumber })
        assertEquals(1..4, segs[0].startAyah..segs[0].endAyah)
        assertEquals(1..5, segs[1].startAyah..segs[1].endAyah)
        assertEquals(1..6, segs[2].startAyah..segs[2].endAyah)
    }
}
