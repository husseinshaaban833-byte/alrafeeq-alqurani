package com.example.duas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DuasViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DuasRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(DuasUiState(isLoading = true))
    val uiState: StateFlow<DuasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    DuasCatalogLoader.load(getApplication())
                }
            }.onSuccess { catalog ->
                _uiState.update { it.copy(isLoading = false, catalog = catalog, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "تعذّر تحميل بيانات الأدعية"
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.prefsFlow.collect { prefs ->
                _uiState.update {
                    it.copy(
                        favoriteIds = prefs.favoriteIds,
                        recentReadIds = prefs.recentReadIds,
                        fontSizeOffsetSp = prefs.fontSizeOffsetSp,
                        autoScrollSpeed = prefs.autoScrollSpeed,
                        showReadingSidebars = prefs.showReadingSidebars
                    )
                }
            }
        }
    }

    fun selectTab(tab: DuasBrowseTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openDetail(selection: DuasDetailSelection) {
        _uiState.update { it.copy(activeDetail = selection) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(activeDetail = null) }
    }

    fun toggleFavorite(entryId: String) {
        _uiState.update { state ->
            val updated = state.favoriteIds.toMutableSet()
            if (!updated.add(entryId)) updated.remove(entryId)
            state.copy(favoriteIds = updated)
        }
        viewModelScope.launch {
            repository.toggleFavorite(entryId)
        }
    }

    fun markRead(entryId: String) {
        _uiState.update { state ->
            val updated = state.recentReadIds.toMutableList()
            updated.remove(entryId)
            updated.add(0, entryId)
            state.copy(recentReadIds = updated.take(50))
        }
        viewModelScope.launch {
            repository.recordRecent(entryId)
        }
    }

    fun adjustFontSize(delta: Int) {
        _uiState.update { state ->
            state.copy(fontSizeOffsetSp = (state.fontSizeOffsetSp + delta).coerceIn(-4, 12))
        }
        viewModelScope.launch {
            repository.adjustFontSizeOffset(delta)
        }
    }

    fun setAutoScrollSpeed(speed: Float) {
        val clamped = speed.coerceIn(
            com.example.util.ReadingScopeProgressCalculator.MIN_SCROLL_SPEED,
            com.example.util.ReadingScopeProgressCalculator.MAX_SCROLL_SPEED
        )
        _uiState.update { it.copy(autoScrollSpeed = clamped) }
        viewModelScope.launch {
            repository.setAutoScrollSpeed(clamped)
        }
    }

    fun toggleReadingSidebars() {
        val next = !_uiState.value.showReadingSidebars
        _uiState.update { it.copy(showReadingSidebars = next) }
        viewModelScope.launch {
            repository.setShowReadingSidebars(next)
        }
    }

    fun entriesForBook(sourceId: String): List<DuaEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        return catalog.entries.filter { it.sourceId == sourceId }
    }

    fun entriesForCategory(categoryId: String): List<DuaEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        return catalog.entries.filter { it.categories.contains(categoryId) }
    }

    fun entriesForDetail(selection: DuasDetailSelection): List<DuaEntry> {
        val state = _uiState.value
        val catalog = state.catalog ?: return emptyList()
        return when (selection) {
            is DuasDetailSelection.Book -> entriesForBook(selection.sourceId)
            is DuasDetailSelection.Category -> entriesForCategory(selection.categoryId)
            DuasDetailSelection.AllFavorites -> state.favoriteIds.mapNotNull { id ->
                catalog.entries.find { it.id == id }
            }
            DuasDetailSelection.AllRecent -> state.recentReadIds.mapNotNull { id ->
                catalog.entries.find { it.id == id }
            }
            DuasDetailSelection.AllDuas -> catalog.entries
        }
    }

    fun searchEntries(query: String): List<DuaEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        val normalized = ArabicTextUtils.normalizeForSearch(query)
        val rawTrimmed = query.trim()
        if (normalized.isBlank() && rawTrimmed.isBlank()) return emptyList()
        return catalog.entries.filter { entry ->
            matchesQuery(entry, normalized, rawTrimmed)
        }
    }

    fun searchCategories(query: String): List<DuaCategory> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        val normalized = ArabicTextUtils.normalizeForSearch(query)
        if (normalized.isBlank()) return catalog.categories
        return catalog.categories.filter { cat ->
            ArabicTextUtils.normalizeForSearch(cat.title).contains(normalized) ||
                ArabicTextUtils.normalizeForSearch(cat.subtitle).contains(normalized)
        }
    }

    companion object {
        fun matchesQuery(entry: DuaEntry, normalizedQuery: String, rawTrimmed: String): Boolean {
            if (normalizedQuery.isBlank() && rawTrimmed.isBlank()) return false
            if (entry.originalNumber.isNotBlank() && rawTrimmed.isNotBlank()) {
                val origNorm = entry.originalNumber.trim()
                val orderInt = origNorm.toIntOrNull()
                if (origNorm == rawTrimmed ||
                    (orderInt != null && ArabicTextUtils.toArabicDigits(orderInt) == rawTrimmed)
                ) {
                    return true
                }
            }
            if (normalizedQuery.isBlank()) return false
            return ArabicTextUtils.normalizeForSearch(entry.title).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.text).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.narrator).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.sourceCitation).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.sourceSection).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.bookTitle).contains(normalizedQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.explanationNote).contains(normalizedQuery)
        }

        fun buildShareText(entry: DuaEntry): String = buildString {
            if (entry.title.isNotBlank()) {
                appendLine(entry.title)
                appendLine()
            }
            appendLine(entry.text)
            if (entry.narrator.isNotBlank()) {
                appendLine()
                appendLine(entry.narrator)
            }
            if (entry.explanationNote.isNotBlank()) {
                appendLine()
                append("فائدة: ").appendLine(entry.explanationNote)
            }
            appendLine()
            append("المصدر: ").append(entry.bookTitle)
            if (entry.sourceSection.isNotBlank() && entry.sourceSection != entry.bookTitle) {
                append(" — ").append(entry.sourceSection)
            }
            if (entry.pageNumber > 0) {
                append(" (ص ").append(ArabicTextUtils.toArabicDigits(entry.pageNumber)).append(")")
            }
            if (entry.sourceCitation.isNotBlank()) {
                appendLine()
                append("التخريج: ").append(entry.sourceCitation)
            }
        }.trim()
    }
}
