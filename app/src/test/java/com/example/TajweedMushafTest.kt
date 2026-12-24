package com.example

import com.example.mushafs.core.MushafSourceType
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.tajweed.TajweedColorLegend
import com.example.mushafs.tajweed.TajweedExtraPage
import com.example.mushafs.tajweed.TajweedMushafPageMap
import com.example.mushafs.tajweed.TajweedMushafProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TajweedMushafTest {

    @Test
    fun registry_exposesTajweedMushafPluginCleanly() {
        val plugin = MushafsRegistry.findPlugin(TajweedMushafProfile.MUSHAF_ID)
        assertNotNull(plugin)
        assertEquals(MushafSourceType.MODULAR_IMAGES, plugin?.definition?.sourceType)
        assertEquals(604, plugin?.pageMap?.totalPages)
        assertEquals("مصحف التجويد الملوّن", plugin?.definition?.arabicTitle)
        assertTrue(MushafsRegistry.allDefinitions.any { it.id == TajweedMushafProfile.MUSHAF_ID })
    }

    @Test
    fun profile_pageFileName_formatsAndClamps() {
        assertEquals("page_001.jpg", TajweedMushafProfile.pageFileName(1))
        assertEquals("page_300.jpg", TajweedMushafProfile.pageFileName(300))
        assertEquals("page_604.jpg", TajweedMushafProfile.pageFileName(604))
        assertEquals("page_001.jpg", TajweedMushafProfile.pageFileName(0))
        assertEquals("page_604.jpg", TajweedMushafProfile.pageFileName(999))
    }

    @Test
    fun pageMap_matchesVerifiedTajweedPages() {
        val p1 = TajweedMushafPageMap.getPageHeaderInfo(1)
        assertEquals(1, p1.primarySurah.number)
        assertEquals(1, p1.juzInfo.number)

        val p2 = TajweedMushafPageMap.getPageHeaderInfo(2)
        assertEquals(2, p2.primarySurah.number)

        val p100 = TajweedMushafPageMap.getPageHeaderInfo(100)
        assertEquals(4, p100.primarySurah.number)

        val p300 = TajweedMushafPageMap.getPageHeaderInfo(300)
        assertEquals(18, p300.primarySurah.number)

        val p411 = TajweedMushafPageMap.getPageHeaderInfo(411)
        assertEquals(31, p411.primarySurah.number)

        val p500 = TajweedMushafPageMap.getPageHeaderInfo(500)
        assertEquals(45, p500.primarySurah.number)

        val p604 = TajweedMushafPageMap.getSurahsOnPage(604)
        assertEquals(listOf(112, 113, 114), p604)
        assertEquals(30, TajweedMushafPageMap.getJuzForPage(604))
    }

    @Test
    fun bundledAssets_all604PagesAndExtrasAreValidJpegs() {
        val pagesDir = resolveAssetsDir(TajweedMushafProfile.ASSET_DIR)
        assertTrue("tajweed_pages dir must exist at ${pagesDir.absolutePath}", pagesDir.isDirectory)

        for (page in 1..TajweedMushafProfile.TOTAL_PAGES) {
            val file = File(pagesDir, TajweedMushafProfile.pageFileName(page))
            assertTrue("Missing page $page: ${file.absolutePath}", file.isFile)
            assertTrue("Empty or tiny page $page: ${file.length()} bytes", file.length() > 1024L)
            file.inputStream().use { input ->
                val b0 = input.read()
                val b1 = input.read()
                val b2 = input.read()
                assertTrue(
                    "Invalid JPEG magic header for page $page",
                    b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF
                )
            }
        }

        val extrasDir = resolveAssetsDir(TajweedMushafProfile.EXTRAS_ASSET_DIR)
        assertTrue("tajweed_extras dir must exist at ${extrasDir.absolutePath}", extrasDir.isDirectory)
        TajweedExtraPage.entries.forEach { extra ->
            val file = File(extrasDir, extra.fileName)
            assertTrue("Missing extra ${extra.name}: ${file.absolutePath}", file.isFile)
            assertTrue("Empty extra ${extra.name}", file.length() > 1024L)
        }
    }

    @Test
    fun colorLegend_containsDarAlMarifahRules() {
        assertTrue(TajweedColorLegend.size >= 8)
        assertTrue(TajweedColorLegend.all { it.title.isNotBlank() && it.detail.isNotBlank() })
    }

    private fun resolveAssetsDir(relativeAssetPath: String): File {
        val direct = File("src/main/assets/$relativeAssetPath")
        if (direct.exists()) return direct
        return File("app/src/main/assets/$relativeAssetPath")
    }
}
