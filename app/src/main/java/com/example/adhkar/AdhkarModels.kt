package com.example.adhkar

import androidx.compose.runtime.Immutable

@Immutable
data class AdhkarRepeatPart(
    val id: String,
    val label: String,
    val targetCount: Int
)

@Immutable
data class AdhkarEntry(
    val id: String,
    val itemNumber: Int?,
    val chapterNumber: Int,
    val chapterTitle: String,
    val groupId: String,
    val extraGroups: List<String> = emptyList(),
    val title: String,
    val text: String,
    val sourceBook: String = "حصن المسلم",
    val pageNumber: Int,
    val takhrij: String = "",
    val benefitNote: String = "",
    val variants: List<String> = emptyList(),
    val repeatCount: Int? = null,
    val repeatLabel: String = "",
    val repeatParts: List<AdhkarRepeatPart> = emptyList(),
    val isQuranVerse: Boolean = false,
    val sourceTags: List<String> = emptyList()
) {
    /**
     * Returns true ONLY when the authentic source explicitly specifies a repetition count.
     * Uncounted adhkar MUST NOT show an invented interactive counter.
     */
    val hasPrescribedCount: Boolean
        get() = (repeatCount != null && repeatCount > 0) || repeatParts.isNotEmpty()

    val effectiveRepeatParts: List<AdhkarRepeatPart>
        get() = when {
            repeatParts.isNotEmpty() -> repeatParts
            repeatCount != null && repeatCount > 0 -> listOf(
                AdhkarRepeatPart(
                    id = "main",
                    label = if (repeatLabel.isNotBlank()) repeatLabel else "التكرار",
                    targetCount = repeatCount
                )
            )
            else -> emptyList()
        }

    val allGroupIds: List<String>
        get() = buildList {
            add(groupId)
            extraGroups.forEach { if (it != groupId && !contains(it)) add(it) }
        }
}

@Immutable
data class AdhkarChapter(
    val number: Int,
    val title: String,
    val startPage: Int,
    val groupId: String,
    val entryCount: Int
)

@Immutable
data class AdhkarCategoryGroup(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val chapterNumbers: List<Int>
)

@Immutable
data class AdhkarCatalog(
    val bookTitle: String,
    val author: String,
    val editionInfo: String,
    val totalPages: Int,
    val entries: List<AdhkarEntry>,
    val chapters: List<AdhkarChapter>,
    val groups: List<AdhkarCategoryGroup>,
    val availableSourceTags: List<String>
)

enum class AdhkarBrowseTab(val label: String) {
    GROUPS("الأقسام"),
    CHAPTERS("الأبواب"),
    FAVORITES("المفضلة"),
    RECENT("آخر قراءة"),
    SOURCES("المصادر")
}

sealed interface AdhkarDetailSelection {
    data class Group(val groupId: String, val title: String, val subtitle: String = "") : AdhkarDetailSelection
    data class Chapter(val chapterNumber: Int, val title: String) : AdhkarDetailSelection
    data class Source(val sourceTag: String) : AdhkarDetailSelection
    data object AllFavorites : AdhkarDetailSelection
    data object AllRecent : AdhkarDetailSelection
    data class AllBook(val title: String = "جميع أذكار حصن المسلم") : AdhkarDetailSelection
}

@Immutable
data class AdhkarUserPrefs(
    val favoriteIds: Set<String> = emptySet(),
    val recentReadIds: List<String> = emptyList(),
    val repeatProgress: Map<String, Int> = emptyMap(),
    val fontSizeOffsetSp: Int = 0
)

@Immutable
data class AdhkarUiState(
    val isLoading: Boolean = true,
    val catalog: AdhkarCatalog? = null,
    val selectedTab: AdhkarBrowseTab = AdhkarBrowseTab.GROUPS,
    val searchQuery: String = "",
    val activeDetail: AdhkarDetailSelection? = null,
    val favoriteIds: Set<String> = emptySet(),
    val recentReadIds: List<String> = emptyList(),
    val repeatProgress: Map<String, Int> = emptyMap(),
    val fontSizeOffsetSp: Int = 0,
    val errorMessage: String? = null
)
