package com.example.duas

import androidx.compose.runtime.Immutable

@Immutable
data class DuaEntry(
    val id: String,
    val sourceId: String,
    val bookTitle: String,
    val author: String,
    val order: Int,
    val originalNumber: String = "",
    val title: String,
    val text: String,
    val sourceSection: String = "",
    val narrator: String = "",
    val sourceCitation: String = "",
    val pageNumber: Int = 0,
    val isQuranVerse: Boolean = false,
    val categories: List<String> = emptyList(),
    val explanationNote: String = "",
    val reviewNote: String = ""
)

@Immutable
data class DuaBook(
    val sourceId: String,
    val title: String,
    val author: String,
    val edition: String,
    val description: String,
    val entryCount: Int
)

@Immutable
data class DuaCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val entryCount: Int
)

@Immutable
data class DuasCatalog(
    val books: List<DuaBook>,
    val categories: List<DuaCategory>,
    val entries: List<DuaEntry>
)

enum class DuasBrowseTab(val label: String) {
    BOOKS("المصادر"),
    CATEGORIES("التصنيفات"),
    FAVORITES("المفضلة"),
    RECENT("آخر قراءة"),
    ALL("الكل")
}

sealed interface DuasDetailSelection {
    data class Book(val sourceId: String, val title: String, val subtitle: String = "") : DuasDetailSelection
    data class Category(val categoryId: String, val title: String, val subtitle: String = "") : DuasDetailSelection
    data object AllFavorites : DuasDetailSelection
    data object AllRecent : DuasDetailSelection
    data object AllDuas : DuasDetailSelection
}

@Immutable
data class DuasUserPrefs(
    val favoriteIds: Set<String> = emptySet(),
    val recentReadIds: List<String> = emptyList(),
    val fontSizeOffsetSp: Int = 0,
    val autoScrollSpeed: Float = 1.0f,
    val showReadingSidebars: Boolean = true
)

@Immutable
data class DuasUiState(
    val isLoading: Boolean = true,
    val catalog: DuasCatalog? = null,
    val selectedTab: DuasBrowseTab = DuasBrowseTab.BOOKS,
    val searchQuery: String = "",
    val activeDetail: DuasDetailSelection? = null,
    val favoriteIds: Set<String> = emptySet(),
    val recentReadIds: List<String> = emptyList(),
    val fontSizeOffsetSp: Int = 0,
    val autoScrollSpeed: Float = 1.0f,
    val showReadingSidebars: Boolean = true,
    val errorMessage: String? = null
)
