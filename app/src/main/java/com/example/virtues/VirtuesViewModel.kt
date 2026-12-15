package com.example.virtues

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VirtuesSubRoute {
    HOME,
    GROUP_DETAIL,
    DETAIL,
    SEARCH,
    FAVORITES
}

data class VirtuesUiState(
    val isLoading: Boolean = true,
    val showOnboarding: Boolean = false,
    val currentRoute: VirtuesSubRoute = VirtuesSubRoute.HOME,
    val allItems: List<VirtueItem> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val recentSearches: List<String> = emptyList(),
    val readCounts: Map<String, Int> = emptyMap(),
    val reminders: List<VirtueReminderItem> = emptyList(),
    val selectedTab: VirtueTab = VirtueTab.ALL,
    val selectedSmartGroup: VirtueSmartGroup? = null,
    val selectedQuickSection: VirtueQuickSection? = null,
    val selectedVirtueId: String? = null,
    val searchQuery: String = "",
    val filterState: VirtueFilterState = VirtueFilterState(),
    val visiblePageCount: Int = 1,
    val dailyRotationOffset: Int = 0,
    val feedbackMessage: String? = null
) {
    val itemsWithFavorites: List<VirtueItem>
        get() = allItems.map { it.copy(favorite = it.id in favoriteIds) }

    val dailyVirtue: VirtueItem?
        get() = VirtuesRepository.pickDailyVirtue(
            items = itemsWithFavorites,
            offset = dailyRotationOffset
        )

    val quickSectionCounts: Map<VirtueQuickSection, Int>
        get() = VirtueQuickSection.entries.associateWith { section ->
            VirtuesRepository.filterByQuickSection(itemsWithFavorites, section).size
        }

    val homeFilteredItems: List<VirtueItem>
        get() {
            val base = when {
                selectedQuickSection != null -> VirtuesRepository.filterByQuickSection(
                    itemsWithFavorites,
                    selectedQuickSection
                )
                else -> VirtuesRepository.filterByTab(itemsWithFavorites, selectedTab)
            }
            return VirtuesRepository.searchAndFilter(base, searchQuery, filterState)
        }

    val homePagedItems: List<VirtueItem>
        get() = homeFilteredItems.take(visiblePageCount * PAGE_SIZE)

    val hasMoreHomeItems: Boolean
        get() = homePagedItems.size < homeFilteredItems.size

    val smartGroupItems: List<VirtueItem>
        get() = selectedSmartGroup?.let { group ->
            VirtuesRepository.filterBySmartGroup(itemsWithFavorites, group)
        }.orEmpty()

    val searchResults: List<VirtueItem>
        get() = VirtuesRepository.searchAndFilter(itemsWithFavorites, searchQuery, filterState)

    val groupedSearchResults: Map<VirtueSearchBucket, List<VirtueItem>>
        get() = searchResults.groupBy { it.searchBucket }

    val mostReadItems: List<VirtueItem>
        get() = VirtuesRepository.mostReadVirtues(itemsWithFavorites, readCounts)

    val favoriteItems: List<VirtueItem>
        get() = itemsWithFavorites.filter { it.favorite }

    val selectedVirtue: VirtueItem?
        get() = selectedVirtueId?.let { id -> itemsWithFavorites.firstOrNull { it.id == id } }

    val relatedVirtues: List<VirtueItem>
        get() = selectedVirtue?.let { item ->
            VirtuesRepository.relatedVirtues(item, itemsWithFavorites)
        }.orEmpty()

    companion object {
        const val PAGE_SIZE = 16
    }
}

class VirtuesViewModel(
    application: Application,
    private val repository: VirtuesRepository = VirtuesRepository(application.applicationContext)
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = VirtuesRepository(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(VirtuesUiState())
    val uiState: StateFlow<VirtuesUiState> = _uiState.asStateFlow()

    private val routeBackStack = ArrayDeque<VirtuesSubRoute>()

    init {
        viewModelScope.launch {
            repository.onboardingCompletedFlow.collect { done ->
                _uiState.update { it.copy(showOnboarding = !done) }
            }
        }
        viewModelScope.launch {
            repository.favoriteIdsFlow.collect { favs ->
                _uiState.update { it.copy(favoriteIds = favs) }
            }
        }
        viewModelScope.launch {
            repository.recentSearchesFlow.collect { searches ->
                _uiState.update { it.copy(recentSearches = searches) }
            }
        }
        viewModelScope.launch {
            repository.readCountsFlow.collect { counts ->
                _uiState.update { it.copy(readCounts = counts) }
            }
        }
        viewModelScope.launch {
            repository.remindersFlow.collect { reminders ->
                _uiState.update { it.copy(reminders = reminders) }
            }
        }
        loadCatalog(forceRefresh = false)
    }

    fun loadCatalog(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val items = repository.loadCatalog(forceRefresh = forceRefresh)
            if (forceRefresh) delay(180L)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    allItems = items,
                    dailyRotationOffset = if (forceRefresh) it.dailyRotationOffset + 1 else it.dailyRotationOffset,
                    feedbackMessage = if (forceRefresh) "تم تحديث محتوى فضائل القرآن الكريم" else null
                )
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.markOnboardingCompleted()
            _uiState.update { it.copy(showOnboarding = false) }
        }
    }

    fun selectTab(tab: VirtueTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                selectedQuickSection = null,
                visiblePageCount = 1
            )
        }
    }

    fun selectQuickSection(section: VirtueQuickSection) {
        _uiState.update {
            it.copy(
                selectedQuickSection = if (it.selectedQuickSection == section) null else section,
                selectedTab = section.correspondingTab ?: VirtueTab.ALL,
                visiblePageCount = 1
            )
        }
    }

    fun clearQuickSection() {
        _uiState.update { it.copy(selectedQuickSection = null, visiblePageCount = 1) }
    }

    fun loadMoreHomeItems() {
        _uiState.update { state ->
            if (state.hasMoreHomeItems) state.copy(visiblePageCount = state.visiblePageCount + 1) else state
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, visiblePageCount = 1) }
    }

    fun submitSearchQuery(query: String) {
        val trimmed = query.trim()
        _uiState.update { it.copy(searchQuery = trimmed) }
        if (trimmed.length >= 2) {
            viewModelScope.launch { repository.recordSearchQuery(trimmed) }
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    fun updateFilters(filters: VirtueFilterState) {
        _uiState.update { it.copy(filterState = filters, visiblePageCount = 1) }
    }

    fun resetFilters() {
        _uiState.update { it.copy(filterState = VirtueFilterState(), visiblePageCount = 1) }
    }

    fun openSmartGroup(group: VirtueSmartGroup) {
        pushRoute(VirtuesSubRoute.GROUP_DETAIL)
        _uiState.update {
            it.copy(
                currentRoute = VirtuesSubRoute.GROUP_DETAIL,
                selectedSmartGroup = group
            )
        }
    }

    fun openDetail(virtueId: String) {
        pushRoute(VirtuesSubRoute.DETAIL)
        _uiState.update {
            it.copy(
                currentRoute = VirtuesSubRoute.DETAIL,
                selectedVirtueId = virtueId
            )
        }
        viewModelScope.launch { repository.recordVirtueRead(virtueId) }
    }

    fun openSearch() {
        pushRoute(VirtuesSubRoute.SEARCH)
        _uiState.update { it.copy(currentRoute = VirtuesSubRoute.SEARCH) }
    }

    fun openFavorites() {
        pushRoute(VirtuesSubRoute.FAVORITES)
        _uiState.update { it.copy(currentRoute = VirtuesSubRoute.FAVORITES) }
    }

    fun navigateBack(): Boolean {
        val previous = routeBackStack.removeLastOrNull()
        return if (previous != null) {
            _uiState.update { it.copy(currentRoute = previous) }
            true
        } else if (_uiState.value.currentRoute != VirtuesSubRoute.HOME) {
            _uiState.update { it.copy(currentRoute = VirtuesSubRoute.HOME) }
            true
        } else {
            false
        }
    }

    fun resetToHome() {
        routeBackStack.clear()
        _uiState.update { it.copy(currentRoute = VirtuesSubRoute.HOME) }
    }

    fun toggleFavorite(virtueId: String, showSnackbar: Boolean = true) {
        viewModelScope.launch {
            val added = repository.toggleFavorite(virtueId)
            if (showSnackbar) {
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (added) "تمت الإضافة إلى المفضلة" else "تمت الإزالة من المفضلة"
                    )
                }
            }
        }
    }

    fun addFavoriteIfMissing(virtueId: String) {
        viewModelScope.launch {
            repository.setFavorite(virtueId, true)
            _uiState.update { it.copy(feedbackMessage = "تمت الإضافة إلى المفضلة") }
        }
    }

    fun createReminder(
        virtue: VirtueItem,
        schedule: VirtueReminderSchedule,
        hour: Int,
        minute: Int
    ) {
        viewModelScope.launch {
            val reminder = VirtueReminderItem(
                id = "${virtue.id}_${schedule.name}",
                virtueId = virtue.id,
                virtueTitle = virtue.title,
                schedule = schedule,
                hour = hour,
                minute = minute,
                enabled = true
            )
            repository.saveReminder(reminder)
            _uiState.update {
                it.copy(feedbackMessage = "تم جدولة تذكير (${schedule.label}) بنجاح")
            }
        }
    }

    fun toggleReminder(id: String) {
        viewModelScope.launch { repository.toggleReminderEnabled(id) }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            repository.deleteReminder(id)
            _uiState.update { it.copy(feedbackMessage = "تم حذف التذكير") }
        }
    }

    fun notifyMessage(msg: String) {
        _uiState.update { it.copy(feedbackMessage = msg) }
    }

    fun clearFeedbackMessage() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun pushRoute(target: VirtuesSubRoute) {
        val current = _uiState.value.currentRoute
        if (current != target) {
            routeBackStack.addLast(current)
        }
    }
}
