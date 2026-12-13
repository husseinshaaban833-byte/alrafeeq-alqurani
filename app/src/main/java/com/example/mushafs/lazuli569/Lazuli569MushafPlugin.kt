package com.example.mushafs.lazuli569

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
 * Modular MushafPlugin entry point for the 569-page Lazuli PDF Mushaf.
 * Detaching this object from MushafsRegistry removes this Mushaf cleanly.
 */
object Lazuli569MushafPlugin : MushafPlugin {

    override val definition: MushafDefinition = Lazuli569MushafProfile.definition

    override val pageMap: MushafPageMap = Lazuli569MushafPageMap

    override fun observeLastPosition(context: Context): Flow<MushafReadingPosition?> =
        Lazuli569DataStore(context.applicationContext).lastPosition

    override fun observeBookmarks(context: Context): Flow<List<MushafBookmarkEntry>> =
        Lazuli569DataStore(context.applicationContext).bookmarks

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
    ): Boolean = Lazuli569DataStore(context.applicationContext).saveOrUpdateBookmark(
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
        Lazuli569DataStore(context.applicationContext).deleteBookmark(bookmarkId)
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
        Lazuli569MushafViewerScreen(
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
