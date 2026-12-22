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
}
