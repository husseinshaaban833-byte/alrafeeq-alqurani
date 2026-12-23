package com.example.mushafs.qatar

import android.content.Context
import androidx.compose.runtime.Composable
import com.example.data.local.QuranCatalog
import com.example.data.model.BookmarkColorTag
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.MushafAyahRef
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafPageMap
import com.example.mushafs.core.MushafPageSurahSegment
import com.example.mushafs.core.MushafPlugin
import com.example.mushafs.core.MushafReadingPosition
import com.example.ui.QuranViewModel
import kotlinx.coroutines.flow.Flow

/**
 * Dynamic, edition-accurate page map for مصحف قطر المصوّر.
 * NEVER assumes 604 pages — reads exclusively from the verified index data
 * of the uploaded Qatar Mushaf edition.
 */
object QatarMushafPageMap : MushafPageMap {

    private val currentMeta: QatarMushafMetadata
        get() = QatarMushafRuntimeState.metadata.value

    override val totalPages: Int
        get() = when {
            currentMeta.expectedPageCount > 0 -> currentMeta.expectedPageCount
            currentMeta.pages.isNotEmpty() -> currentMeta.pages.maxOf { it.pageNumber }
            else -> 0
        }

    override fun getSurahStartPage(surahNumber: Int): Int {
        val entry = currentMeta.indexData.surahs.firstOrNull { it.surahNumber == surahNumber }
        val maxP = totalPages.coerceAtLeast(1)
        return (entry?.startPage ?: 0).takeIf { it in 1..maxP } ?: 1
    }

    override fun getJuzStartPage(juzNumber: Int): Int {
        val entry = currentMeta.indexData.ajza.firstOrNull { it.juzNumber == juzNumber }
        val maxP = totalPages.coerceAtLeast(1)
        return (entry?.startPage ?: 0).takeIf { it in 1..maxP } ?: 1
    }

    override fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int =
        getSurahStartPage(surahNumber)

    override fun getJuzForPage(pageNumber: Int): Int {
        val indexed = currentMeta.indexData.ajza.filter { it.startPage > 0 }.sortedBy { it.startPage }
        if (indexed.isEmpty()) return 1
        return indexed.lastOrNull { it.startPage <= pageNumber }?.juzNumber ?: indexed.first().juzNumber
    }

    override fun getPrimarySurahForPage(pageNumber: Int): Int {
        val indexed = currentMeta.indexData.surahs.filter { it.startPage > 0 }.sortedBy { it.startPage }
        if (indexed.isEmpty()) return 1
        return indexed.lastOrNull { it.startPage <= pageNumber }?.surahNumber ?: indexed.first().surahNumber
    }

    override fun getSurahsOnPage(pageNumber: Int): List<Int> {
        val primary = getPrimarySurahForPage(pageNumber)
        val startingHere = currentMeta.indexData.surahs
            .filter { it.startPage == pageNumber }
            .map { it.surahNumber }
        return (listOf(primary) + startingHere).distinct().sorted()
    }

    override fun getSurahAyahSegmentsOnPage(pageNumber: Int): List<MushafPageSurahSegment> =
        getSurahsOnPage(pageNumber).map { sNum ->
            val info = QuranCatalog.getSurah(sNum)
            MushafPageSurahSegment(
                surahNumber = sNum,
                surahName = info.arabicName,
                startAyah = 1,
                endAyah = info.ayahCount
            )
        }

    override fun getAyahRangeForPage(pageNumber: Int): Pair<MushafAyahRef, MushafAyahRef> {
        val sNum = getPrimarySurahForPage(pageNumber)
        val info = QuranCatalog.getSurah(sNum)
        return MushafAyahRef(sNum, 1) to MushafAyahRef(sNum, info.ayahCount)
    }
}

/**
 * Standalone, removable MushafPlugin entry point for مصحف قطر المصوّر.
 * Registering it in [com.example.mushafs.core.MushafsRegistry] adds Qatar Mushaf
 * without modifying any existing Mushaf or database schema.
 */
object QatarMushafPlugin : MushafPlugin {

    override val definition: MushafDefinition
        get() = QatarMushafProfile.buildDefinition(QatarMushafRuntimeState.metadata.value)

    override val pageMap: MushafPageMap = QatarMushafPageMap

    override fun observeLastPosition(context: Context): Flow<MushafReadingPosition?> =
        QatarMushafRepository(context).lastPosition

    override fun observeBookmarks(context: Context): Flow<List<MushafBookmarkEntry>> =
        QatarMushafRepository(context).bookmarks

    override suspend fun saveOrUpdateBookmark(
        context: Context,
        pageNumber: Int,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        colorTag: BookmarkColorTag,
        note: String,
        pageLevel: Boolean,
        existingId: String?
    ): Boolean = QatarMushafRepository(context).saveOrUpdateBookmark(
        pageNumber = pageNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        ayahNumber = ayahNumber,
        colorTag = colorTag,
        note = note,
        pageLevel = pageLevel,
        existingId = existingId
    )

    override suspend fun deleteBookmark(context: Context, bookmarkId: String) {
        QatarMushafRepository(context).deleteBookmark(bookmarkId)
    }

    @Composable
    override fun ViewerScreen(
        viewModel: QuranViewModel,
        initialPage: Int?,
        initialSurah: Int?,
        initialAyah: Int?,
        onBackToMushafs: () -> Unit,
        onOpenBookmarks: () -> Unit,
        onOpenAudioPlayer: () -> Unit,
        onSearchVerses: suspend (String) -> List<SearchResultItem>
    ) {
        QatarMushafViewerScreen(
            initialPage = initialPage,
            initialSurah = initialSurah,
            onBackToMushafs = onBackToMushafs
        )
    }
}
