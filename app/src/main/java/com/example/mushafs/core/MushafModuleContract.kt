package com.example.mushafs.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.example.data.model.BookmarkColorTag
import com.example.data.model.SearchResultItem
import com.example.ui.QuranViewModel
import kotlinx.coroutines.flow.Flow

enum class MushafSourceType {
    BUILTIN_TEXT,
    MODULAR_PDF,
    MODULAR_IMAGES
}

@Immutable
data class MushafDefinition(
    val id: String,
    val arabicTitle: String,
    val shortArabicTitle: String,
    val englishTitle: String,
    val description: String,
    val totalPages: Int,
    val riwayah: String,
    val scriptLabel: String,
    val sourceType: MushafSourceType,
    val isRemovable: Boolean,
    val accentColorHex: Long,
    val secondaryColorHex: Long,
    val badgeText: String,
    val supportsSearch: Boolean = true,
    val supportsAudio: Boolean = true,
    val supportsBookmarks: Boolean = true,
    val supportsLastPosition: Boolean = true
)

@Immutable
data class MushafAyahRef(
    val surahNumber: Int,
    val ayahNumber: Int
)

@Immutable
data class MushafPageSurahSegment(
    val surahNumber: Int,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int
)

@Immutable
data class MushafReadingPosition(
    val mushafId: String,
    val pageNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val juzNumber: Int,
    val updatedAtMillis: Long
)

@Immutable
data class MushafBookmarkEntry(
    val id: String,
    val mushafId: String,
    val pageNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val note: String,
    val colorTag: BookmarkColorTag,
    val pageLevel: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long = createdAtMillis
)

/**
 * Independent page-mapping contract so each Mushaf defines its own page boundaries
 * without altering the 604-page Madinah catalog.
 */
interface MushafPageMap {
    val totalPages: Int
    fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int
    fun getSurahStartPage(surahNumber: Int): Int
    fun getJuzStartPage(juzNumber: Int): Int
    fun getJuzForPage(pageNumber: Int): Int
    fun getPrimarySurahForPage(pageNumber: Int): Int
    fun getSurahsOnPage(pageNumber: Int): List<Int>
    fun getSurahAyahSegmentsOnPage(pageNumber: Int): List<MushafPageSurahSegment>
    fun getAyahRangeForPage(pageNumber: Int): Pair<MushafAyahRef, MushafAyahRef>
}

/**
 * Modular Mushaf plugin contract. Removing a registered plugin from [MushafsRegistry]
 * detaches the Mushaf cleanly without modifying any other Mushaf or database schema.
 */
interface MushafPlugin {
    val definition: MushafDefinition
    val pageMap: MushafPageMap

    fun observeLastPosition(context: android.content.Context): Flow<MushafReadingPosition?>
    fun observeBookmarks(context: android.content.Context): Flow<List<MushafBookmarkEntry>>

    suspend fun saveOrUpdateBookmark(
        context: android.content.Context,
        pageNumber: Int,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        colorTag: BookmarkColorTag,
        note: String,
        pageLevel: Boolean,
        existingId: String? = null
    ): Boolean

    suspend fun deleteBookmark(context: android.content.Context, bookmarkId: String)

    @Composable
    fun ViewerScreen(
        viewModel: QuranViewModel,
        initialPage: Int?,
        initialSurah: Int?,
        initialAyah: Int?,
        onBackToMushafs: () -> Unit,
        onOpenBookmarks: () -> Unit,
        onOpenAudioPlayer: () -> Unit,
        onSearchVerses: suspend (String) -> List<SearchResultItem>
    )
}
