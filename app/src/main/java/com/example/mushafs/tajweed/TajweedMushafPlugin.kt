package com.example.mushafs.tajweed

import android.content.Context
import androidx.compose.runtime.Composable
import com.example.data.model.BookmarkColorTag
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafPageMap
import com.example.mushafs.core.MushafPlugin
import com.example.mushafs.core.MushafReadingPosition
import com.example.ui.QuranViewModel
import kotlinx.coroutines.flow.Flow

/**
 * Modular MushafPlugin entry point for the bundled 604-page Dar Al-Ma'rifah Tajweed Colored Mushaf.
 * Detaching this object from [com.example.mushafs.core.MushafsRegistry] removes it cleanly
 * without affecting any other Mushaf or database schema.
 */
object TajweedMushafPlugin : MushafPlugin {

    override val definition: MushafDefinition = TajweedMushafProfile.definition

    override val pageMap: MushafPageMap = TajweedMushafPageMap

    override fun observeLastPosition(context: Context): Flow<MushafReadingPosition?> =
        TajweedMushafDataStore(context.applicationContext).lastPosition

    override fun observeBookmarks(context: Context): Flow<List<MushafBookmarkEntry>> =
        TajweedMushafDataStore(context.applicationContext).bookmarks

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
    ): Boolean = TajweedMushafDataStore(context.applicationContext).saveOrUpdateBookmark(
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
        TajweedMushafDataStore(context.applicationContext).deleteBookmark(bookmarkId)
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
        TajweedMushafViewerScreen(
            viewModel = viewModel,
            initialPage = initialPage,
            initialSurah = initialSurah,
            initialAyah = initialAyah,
            onBackToMushafs = onBackToMushafs,
            onOpenBookmarks = onOpenBookmarks,
            onOpenAudioPlayer = onOpenAudioPlayer,
            onSearchVerses = onSearchVerses
        )
    }
}
