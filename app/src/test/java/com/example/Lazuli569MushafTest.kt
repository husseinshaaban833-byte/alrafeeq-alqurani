package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.BookmarkColorTag
import com.example.mushafs.core.MushafSourceType
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.lazuli569.Lazuli569DataStore
import com.example.mushafs.lazuli569.Lazuli569MushafPageMap
import com.example.mushafs.lazuli569.Lazuli569MushafPlugin
import com.example.mushafs.lazuli569.Lazuli569MushafProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Lazuli569MushafTest {

    @Test
    fun `profile metadata and modular registry expose 569-page pdf mushaf alongside builtin`() {
        assertEquals(569, Lazuli569MushafProfile.TOTAL_PAGES)
        assertEquals("lazuli_569_pdf", Lazuli569MushafProfile.MUSHAF_ID)
        assertEquals(MushafSourceType.MODULAR_PDF, Lazuli569MushafProfile.definition.sourceType)
        assertTrue(Lazuli569MushafProfile.definition.isRemovable)

        val definitions = MushafsRegistry.allDefinitions
        assertTrue(definitions.any { it.id == MushafsRegistry.BUILTIN_MADINAH_ID && it.totalPages == 604 })
        assertTrue(definitions.any { it.id == Lazuli569MushafProfile.MUSHAF_ID && it.totalPages == 569 })
        assertNotNull(MushafsRegistry.findPlugin(Lazuli569MushafProfile.MUSHAF_ID))
    }

    @Test
    fun `bundled 569-page pdf asset exists and is readable`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bytesCount = context.assets.open(Lazuli569MushafProfile.ASSET_PATH).use { stream ->
            val header = ByteArray(5)
            val read = stream.read(header)
            assertEquals(5, read)
            assertEquals("%PDF-", String(header, Charsets.US_ASCII))
            stream.available()
        }
        assertTrue(bytesCount > 0)
    }

    @Test
    fun `independent 569 page map covers all 114 surahs and 30 ajza monotonically`() {
        assertEquals(569, Lazuli569MushafPageMap.totalPages)
        assertEquals(114, Lazuli569MushafPageMap.surahs.size)
        assertEquals(30, Lazuli569MushafPageMap.ajza.size)

        // Exact PDF page mappings verified from Holy-Quran-Mushaf_073981fc.pdf
        assertEquals(1, Lazuli569MushafPageMap.getPageForAyah(1, 1))
        assertEquals(1, Lazuli569MushafPageMap.getPageForAyah(1, 7))
        assertEquals(2, Lazuli569MushafPageMap.getPageForAyah(2, 1))
        assertEquals(2, Lazuli569MushafPageMap.getPageForAyah(2, 4))
        assertEquals(3, Lazuli569MushafPageMap.getPageForAyah(2, 5))
        assertEquals(3, Lazuli569MushafPageMap.getPageForAyah(2, 16))
        assertEquals(45, Lazuli569MushafPageMap.getSurahStartPage(3))
        assertEquals(95, Lazuli569MushafPageMap.getSurahStartPage(5))
        assertEquals(96, Lazuli569MushafPageMap.getPageForAyah(5, 1))
        assertEquals(569, Lazuli569MushafPageMap.getPageForAyah(112, 1))
        assertEquals(569, Lazuli569MushafPageMap.getPageForAyah(114, 6))

        // Monotonicity across all 6236 ayahs
        var prevPage = 1
        Lazuli569MushafPageMap.surahs.forEach { surah ->
            for (ayah in 1..surah.ayahCount) {
                val p = Lazuli569MushafPageMap.getPageForAyah(surah.number, ayah)
                assertTrue("Page $p out of bounds for ${surah.number}:$ayah", p in 1..569)
                assertTrue("Non-monotonic page $p < $prevPage at ${surah.number}:$ayah", p >= prevPage)
                prevPage = p
            }
        }
        assertEquals(569, prevPage)

        // Reverse lookup consistency for every page 1..569
        for (page in 1..569) {
            val segments = Lazuli569MushafPageMap.getSurahAyahSegmentsOnPage(page)
            assertTrue("Missing segments on page $page", segments.isNotEmpty())
            val juz = Lazuli569MushafPageMap.getJuzForPage(page)
            assertTrue("Invalid juz $juz on page $page", juz in 1..30)
            val primary = Lazuli569MushafPageMap.getPrimarySurahForPage(page)
            assertTrue("Invalid primary surah $primary on page $page", primary in 1..114)
        }

        val page569Surahs = Lazuli569MushafPageMap.getSurahsOnPage(569)
        assertTrue(page569Surahs.containsAll(listOf(112, 113, 114)))
    }

    @Test
    fun `isolated datastore persists last position bookmarks and active mushaf selection`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = Lazuli569DataStore(context)

        MushafsRegistry.setActiveMushafId(context, Lazuli569MushafProfile.MUSHAF_ID)
        assertEquals(Lazuli569MushafProfile.MUSHAF_ID, MushafsRegistry.observeActiveMushafId(context).first())

        store.saveLastPosition(
            pageNumber = 266,
            surahNumber = 18,
            ayahNumber = 10,
            timestampMillis = 1_765_600_000_000L
        )
        val lastPos = store.getLastPositionSnapshot()
        assertNotNull(lastPos)
        assertEquals(266, lastPos?.pageNumber)
        assertEquals(18, lastPos?.surahNumber)
        assertEquals("الكهف", lastPos?.surahName)
        assertEquals(10, lastPos?.ayahNumber)
        assertEquals(15, lastPos?.juzNumber)

        val savedPageBookmark = Lazuli569MushafPlugin.saveOrUpdateBookmark(
            context = context,
            pageNumber = 569,
            surahNumber = 114,
            surahName = "الناس",
            ayahNumber = 1,
            colorTag = BookmarkColorTag.GREEN,
            note = "ختم المصحف",
            pageLevel = true
        )
        assertTrue(savedPageBookmark)

        val bookmarks = Lazuli569MushafPlugin.observeBookmarks(context).first()
        assertEquals(1, bookmarks.size)
        val created = bookmarks.first()
        assertEquals(569, created.pageNumber)
        assertEquals("ختم المصحف", created.note)

        val updated = Lazuli569MushafPlugin.saveOrUpdateBookmark(
            context = context,
            pageNumber = 569,
            surahNumber = 114,
            surahName = "الناس",
            ayahNumber = 3,
            colorTag = BookmarkColorTag.BLUE,
            note = "ملاحظة محدثة",
            pageLevel = false,
            existingId = created.id
        )
        assertTrue(updated)

        val afterUpdate = Lazuli569MushafPlugin.observeBookmarks(context).first()
        assertEquals(1, afterUpdate.size)
        assertEquals("ملاحظة محدثة", afterUpdate.first().note)
        assertEquals(BookmarkColorTag.BLUE, afterUpdate.first().colorTag)

        Lazuli569MushafPlugin.deleteBookmark(context, created.id)
        assertTrue(Lazuli569MushafPlugin.observeBookmarks(context).first().isEmpty())

        // Restore default active mushaf cleanly
        MushafsRegistry.setActiveMushafId(context, MushafsRegistry.BUILTIN_MADINAH_ID)
        assertEquals(MushafsRegistry.BUILTIN_MADINAH_ID, MushafsRegistry.observeActiveMushafId(context).first())
    }
}
