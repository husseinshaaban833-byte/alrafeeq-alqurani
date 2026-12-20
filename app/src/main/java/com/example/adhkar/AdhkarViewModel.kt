package com.example.adhkar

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

class AdhkarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AdhkarRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AdhkarUiState(isLoading = true))
    val uiState: StateFlow<AdhkarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    AdhkarCatalogLoader.load(getApplication())
                }
            }.onSuccess { catalog ->
                _uiState.update { it.copy(isLoading = false, catalog = catalog, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "تعذّر تحميل بيانات الأذكار"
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
                        repeatProgress = prefs.repeatProgress,
                        fontSizeOffsetSp = prefs.fontSizeOffsetSp
                    )
                }
            }
        }
    }

    fun selectTab(tab: AdhkarBrowseTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openDetail(selection: AdhkarDetailSelection) {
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

    fun incrementRepeatPart(entry: AdhkarEntry, part: AdhkarRepeatPart) {
        if (!entry.hasPrescribedCount) return
        val key = AdhkarRepository.progressKey(entry.id, part.id)
        val current = _uiState.value.repeatProgress[key] ?: 0
        if (current >= part.targetCount) return
        val next = (current + 1).coerceAtMost(part.targetCount)
        _uiState.update { state ->
            val updatedProgress = state.repeatProgress.toMutableMap().apply { put(key, next) }
            val updatedRecent = state.recentReadIds.toMutableList().apply {
                remove(entry.id)
                add(0, entry.id)
            }.take(50)
            state.copy(repeatProgress = updatedProgress, recentReadIds = updatedRecent)
        }
        viewModelScope.launch {
            repository.setRepeatProgress(key, next)
            repository.recordRecent(entry.id)
        }
    }

    fun resetEntryCounter(entry: AdhkarEntry) {
        if (!entry.hasPrescribedCount) return
        _uiState.update { state ->
            val updatedProgress = state.repeatProgress.toMutableMap()
            entry.effectiveRepeatParts.forEach { part ->
                updatedProgress.remove(AdhkarRepository.progressKey(entry.id, part.id))
            }
            state.copy(repeatProgress = updatedProgress)
        }
        viewModelScope.launch {
            repository.resetEntryProgress(entry)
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

    fun entriesForGroup(groupId: String): List<AdhkarEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        return catalog.entries.filter { entry ->
            entry.allGroupIds.contains(groupId)
        }
    }

    fun entriesForChapter(chapterNumber: Int): List<AdhkarEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        return catalog.entries.filter { it.chapterNumber == chapterNumber }
    }

    fun entriesForSource(sourceTag: String): List<AdhkarEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        return catalog.entries.filter { it.sourceTags.contains(sourceTag) }
    }

    fun entriesForDetail(selection: AdhkarDetailSelection): List<AdhkarEntry> {
        val state = _uiState.value
        val catalog = state.catalog ?: return emptyList()
        return when (selection) {
            is AdhkarDetailSelection.Group -> entriesForGroup(selection.groupId)
            is AdhkarDetailSelection.Chapter -> entriesForChapter(selection.chapterNumber)
            is AdhkarDetailSelection.Source -> entriesForSource(selection.sourceTag)
            AdhkarDetailSelection.AllFavorites -> state.favoriteIds.mapNotNull { id ->
                catalog.entries.find { it.id == id }
            }
            AdhkarDetailSelection.AllRecent -> state.recentReadIds.mapNotNull { id ->
                catalog.entries.find { it.id == id }
            }
            is AdhkarDetailSelection.AllBook -> catalog.entries
        }
    }

    fun searchEntries(query: String): List<AdhkarEntry> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        val normalized = ArabicTextUtils.normalizeForSearch(query)
        if (normalized.isBlank()) return emptyList()
        return catalog.entries.filter { entry ->
            ArabicTextUtils.normalizeForSearch(entry.title).contains(normalized) ||
                ArabicTextUtils.normalizeForSearch(entry.text).contains(normalized) ||
                ArabicTextUtils.normalizeForSearch(entry.chapterTitle).contains(normalized) ||
                ArabicTextUtils.normalizeForSearch(entry.takhrij).contains(normalized) ||
                ArabicTextUtils.normalizeForSearch(entry.benefitNote).contains(normalized) ||
                (entry.itemNumber != null && (
                    entry.itemNumber.toString() == query.trim() ||
                        ArabicTextUtils.toArabicDigits(entry.itemNumber) == query.trim()
                    ))
        }
    }

    fun searchChapters(query: String): List<AdhkarChapter> {
        val catalog = _uiState.value.catalog ?: return emptyList()
        val normalized = ArabicTextUtils.normalizeForSearch(query)
        if (normalized.isBlank()) return catalog.chapters
        return catalog.chapters.filter { ch ->
            ArabicTextUtils.normalizeForSearch(ch.title).contains(normalized) ||
                ch.number.toString() == query.trim() ||
                ArabicTextUtils.toArabicDigits(ch.number) == query.trim()
        }
    }

    fun isEntryCompleted(entry: AdhkarEntry, progress: Map<String, Int>): Boolean {
        if (!entry.hasPrescribedCount) return false
        return entry.effectiveRepeatParts.all { part ->
            (progress[AdhkarRepository.progressKey(entry.id, part.id)] ?: 0) >= part.targetCount
        }
    }

    companion object {
        fun buildShareText(entry: AdhkarEntry): String = buildString {
            appendLine(entry.chapterTitle)
            if (entry.itemNumber != null) {
                append("الذكر رقم ").append(ArabicTextUtils.toArabicDigits(entry.itemNumber)).appendLine()
            }
            appendLine()
            appendLine(entry.text)
            if (entry.hasPrescribedCount && entry.repeatLabel.isNotBlank()) {
                appendLine()
                append("التكرار: ").appendLine(entry.repeatLabel)
            }
            if (entry.variants.isNotEmpty()) {
                appendLine()
                appendLine("روايات وألفاظ:")
                entry.variants.forEach { append("• ").appendLine(it) }
            }
            if (entry.benefitNote.isNotBlank()) {
                appendLine()
                append("الفضل والفائدة: ").appendLine(entry.benefitNote)
            }
            appendLine()
            append("المصدر: ").append(entry.sourceBook)
                .append(" (ص ")
                .append(ArabicTextUtils.toArabicDigits(entry.pageNumber))
                .append(")")
            if (entry.takhrij.isNotBlank()) {
                appendLine()
                append("التخريج: ").append(entry.takhrij)
            }
        }.trim()
    }
}
