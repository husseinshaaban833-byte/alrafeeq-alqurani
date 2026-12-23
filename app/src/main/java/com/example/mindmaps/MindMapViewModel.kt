package com.example.mindmaps

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SurahDetail
import com.example.data.remote.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class MindMapsUiState(
    val activeTab: MindMapTab = MindMapTab.MAP,
    val selectedSurahNumber: Int = 1,
    val compareSurahLeft: Int = 1,
    val compareSurahRight: Int = 112,
    val searchQuery: String = "",
    val searchOnlyApproved: Boolean = false,
    val showSideBySideMushaf: Boolean = false,
    val useOutlineTreeView: Boolean = false,
    val expandedNodeIds: Set<String> = emptySet(),
    val selectedPassage: MindMapPassage? = null,
    val selectedAxis: MindMapAxis? = null,
    val hafizRevealedIds: Set<String> = emptySet(),
    val hafizOnlyNeedsReview: Boolean = false,
    val activeRole: EditorialRole = EditorialRole.EDITOR,
    val showDisclaimerDialog: Boolean = false,
    val isLoadingPreviewSurah: Boolean = false,
    val previewSurahDetail: SurahDetail? = null,
    val prefs: MindMapPreferencesState = MindMapPreferencesState(),
    val statusMessage: String? = null
)

class MindMapViewModel(
    private val repository: MindMapRepository,
    private val quranRepository: QuranRepository? = null
) : ViewModel() {

    constructor(context: Context, quranRepository: QuranRepository? = null) : this(
        repository = MindMapRepository(context.applicationContext),
        quranRepository = quranRepository
    )

    private val _uiState = MutableStateFlow(
        MindMapsUiState(
            expandedNodeIds = defaultExpandedIds(repository.getSurahMap(1))
        )
    )
    val uiState: StateFlow<MindMapsUiState> = _uiState.asStateFlow()

    private var previewLoadedSurah: Int = -1

    init {
        repository.preferencesFlow?.let { flow ->
            viewModelScope.launch {
                flow.collect { prefs ->
                    val current = _uiState.value
                    _uiState.update { it.copy(prefs = prefs) }
                    if (current.prefs.lastStudiedAtMillis == 0L && prefs.lastSurahNumber != current.selectedSurahNumber && prefs.lastStudiedAtMillis > 0L) {
                        selectSurah(prefs.lastSurahNumber, save = false)
                    }
                }
            }
        }
        loadPreviewSurahIfNeeded(1)
    }

    fun getCurrentMap(): SurahMindMap =
        repository.getSurahMap(_uiState.value.selectedSurahNumber, _uiState.value.prefs)

    fun getAllMaps(): List<SurahMindMap> =
        repository.getAllSurahMaps(_uiState.value.prefs)

    fun getFilteredMaps(): List<SurahMindMap> =
        repository.searchContent(
            query = _uiState.value.searchQuery,
            onlyApproved = _uiState.value.searchOnlyApproved,
            prefs = _uiState.value.prefs
        )

    fun getGrandClusters(): List<GrandQuranCluster> =
        repository.getGrandQuranClusters()

    fun getComparisonResult(): SurahComparisonResult =
        repository.compareSurahs(
            leftNumber = _uiState.value.compareSurahLeft,
            rightNumber = _uiState.value.compareSurahRight,
            prefs = _uiState.value.prefs
        )

    fun getHafizQuiz(): List<MindMapQuizQuestion> =
        repository.buildHafizQuiz(getCurrentMap())

    fun selectTab(tab: MindMapTab) {
        _uiState.update { it.copy(activeTab = tab) }
        if (tab == MindMapTab.MAP && _uiState.value.showSideBySideMushaf) {
            loadPreviewSurahIfNeeded(_uiState.value.selectedSurahNumber)
        }
    }

    fun selectSurah(surahNumber: Int, switchToMap: Boolean = false, save: Boolean = true) {
        val safeNum = surahNumber.coerceIn(1, 114)
        val map = repository.getSurahMap(safeNum, _uiState.value.prefs)
        _uiState.update {
            it.copy(
                selectedSurahNumber = safeNum,
                activeTab = if (switchToMap) MindMapTab.MAP else it.activeTab,
                expandedNodeIds = defaultExpandedIds(map),
                selectedPassage = null,
                selectedAxis = null,
                hafizRevealedIds = emptySet()
            )
        }
        loadPreviewSurahIfNeeded(safeNum)
        if (save) {
            viewModelScope.launch { repository.saveStudyPosition(safeNum, map.axes.firstOrNull()?.id) }
        }
    }

    fun toggleNodeExpanded(nodeId: String) {
        _uiState.update { st ->
            val next = if (nodeId in st.expandedNodeIds) {
                st.expandedNodeIds - nodeId
            } else {
                st.expandedNodeIds + nodeId
            }
            st.copy(expandedNodeIds = next)
        }
    }

    fun expandAllNodes() {
        val map = getCurrentMap()
        val ids = buildSet {
            map.axes.forEach { axis ->
                add(axis.id)
                axis.subTopics.forEach { sub -> add(sub.id) }
            }
        }
        _uiState.update { it.copy(expandedNodeIds = ids) }
    }

    fun collapseAllNodes() {
        _uiState.update { it.copy(expandedNodeIds = emptySet()) }
    }

    fun openPassageDetails(axis: MindMapAxis, passage: MindMapPassage) {
        _uiState.update { it.copy(selectedAxis = axis, selectedPassage = passage) }
        viewModelScope.launch {
            repository.saveStudyPosition(_uiState.value.selectedSurahNumber, axis.id)
        }
    }

    fun dismissPassageDetails() {
        _uiState.update { it.copy(selectedPassage = null, selectedAxis = null) }
    }

    fun setShowMaps(show: Boolean) {
        _uiState.update { it.copy(prefs = it.prefs.copy(showMaps = show)) }
        viewModelScope.launch { repository.setShowMaps(show) }
    }

    fun setTier(tier: MindMapTier) {
        _uiState.update { it.copy(prefs = it.prefs.copy(preferredTier = tier)) }
        viewModelScope.launch { repository.setPreferredTier(tier) }
    }

    fun toggleSideBySideMushaf() {
        val next = !_uiState.value.showSideBySideMushaf
        _uiState.update { it.copy(showSideBySideMushaf = next) }
        if (next) loadPreviewSurahIfNeeded(_uiState.value.selectedSurahNumber)
    }

    fun setUseOutlineTreeView(useTree: Boolean) {
        _uiState.update { it.copy(useOutlineTreeView = useTree) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSearchOnlyApproved(onlyApproved: Boolean) {
        _uiState.update { it.copy(searchOnlyApproved = onlyApproved) }
    }

    fun toggleHafizReveal(passageId: String) {
        _uiState.update { st ->
            val next = if (passageId in st.hafizRevealedIds) {
                st.hafizRevealedIds - passageId
            } else {
                st.hafizRevealedIds + passageId
            }
            st.copy(hafizRevealedIds = next)
        }
    }

    fun setHafizOnlyNeedsReview(onlyNeedsReview: Boolean) {
        _uiState.update { it.copy(hafizOnlyNeedsReview = onlyNeedsReview) }
    }

    fun setPassageMastery(passageId: String, level: MasteryLevel) {
        _uiState.update { st ->
            val updatedMap = st.prefs.masteryByPassageId.toMutableMap()
            if (level == MasteryLevel.UNRATED) updatedMap.remove(passageId) else updatedMap[passageId] = level
            st.copy(
                prefs = st.prefs.copy(
                    masteryByPassageId = updatedMap,
                    reviewSessionsCompleted = st.prefs.reviewSessionsCompleted + 1,
                    lastStudiedAtMillis = System.currentTimeMillis()
                ),
                statusMessage = "تم حفظ تقييم المقطع: ${level.arabicLabel}"
            )
        }
        viewModelScope.launch { repository.setPassageMastery(passageId, level) }
    }

    fun setCompareSurahs(left: Int, right: Int) {
        _uiState.update {
            it.copy(
                compareSurahLeft = left.coerceIn(1, 114),
                compareSurahRight = right.coerceIn(1, 114)
            )
        }
    }

    fun setEditorialRole(role: EditorialRole) {
        _uiState.update { it.copy(activeRole = role) }
    }

    fun updateReviewStatus(surahNumber: Int, status: MindMapReviewStatus) {
        val role = _uiState.value.activeRole
        if (status == MindMapReviewStatus.APPROVED && role == EditorialRole.EDITOR) {
            _uiState.update {
                it.copy(statusMessage = "اعتماد الخريطة يتطلب صلاحية «مراجع علمي» أو «مشرف» بعد التحقق من المصادر.")
            }
            return
        }
        _uiState.update { st ->
            val overrides = st.prefs.reviewStatusOverrides.toMutableMap().apply {
                put(surahNumber, status)
            }
            st.copy(
                prefs = st.prefs.copy(reviewStatusOverrides = overrides),
                statusMessage = "تم تحديث حالة سورة ${repository.getSurahMap(surahNumber, st.prefs).arabicName} إلى: ${status.arabicLabel}"
            )
        }
        viewModelScope.launch { repository.updateReviewStatus(surahNumber, status) }
    }

    fun updateAxisMetadata(axisId: String, newTitle: String, newSource: String) {
        if (newSource.isBlank()) {
            _uiState.update { it.copy(statusMessage = "يجب ذكر مصدر التفسير الموثوق قبل الحفظ.") }
            return
        }
        _uiState.update { st ->
            val titles = st.prefs.axisTitleOverrides.toMutableMap()
            val sources = st.prefs.axisSourceOverrides.toMutableMap()
            if (newTitle.isNotBlank()) titles[axisId] = newTitle.trim()
            sources[axisId] = newSource.trim()
            st.copy(
                prefs = st.prefs.copy(axisTitleOverrides = titles, axisSourceOverrides = sources),
                statusMessage = "تم تحديث بيانات المحور وتوثيق المصدر."
            )
        }
        viewModelScope.launch { repository.updateAxisMetadata(axisId, newTitle, newSource) }
    }

    fun setShowDisclaimerDialog(show: Boolean) {
        _uiState.update { it.copy(showDisclaimerDialog = show) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun loadPreviewSurahIfNeeded(surahNumber: Int) {
        val repo = quranRepository ?: return
        if (previewLoadedSurah == surahNumber && _uiState.value.previewSurahDetail != null) return
        previewLoadedSurah = surahNumber
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPreviewSurah = true) }
            val detail = runCatching { repo.getSurah(surahNumber) }.getOrNull()
            _uiState.update {
                it.copy(
                    isLoadingPreviewSurah = false,
                    previewSurahDetail = detail
                )
            }
        }
    }

    private fun defaultExpandedIds(map: SurahMindMap): Set<String> = buildSet {
        map.axes.forEach { axis ->
            add(axis.id)
            axis.subTopics.forEach { sub -> add(sub.id) }
        }
    }
}
