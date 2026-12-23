package com.example.mindmaps

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.QuranCatalog
import com.example.data.model.SurahInfo
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.mindMapsDataStore by preferencesDataStore(name = "quran_mind_maps_prefs")

class MindMapRepository(private val context: Context? = null) {

    private object Keys {
        val SHOW_MAPS = booleanPreferencesKey("show_maps")
        val LAST_SURAH = intPreferencesKey("last_surah_number")
        val LAST_AXIS = stringPreferencesKey("last_axis_id")
        val PREFERRED_TIER = stringPreferencesKey("preferred_tier")
        val MASTERY_JSON = stringPreferencesKey("mastery_json")
        val REVIEW_STATUS_JSON = stringPreferencesKey("review_status_json")
        val AXIS_TITLES_JSON = stringPreferencesKey("axis_titles_json")
        val AXIS_SOURCES_JSON = stringPreferencesKey("axis_sources_json")
        val REVIEW_SESSIONS = intPreferencesKey("review_sessions_completed")
        val LAST_STUDIED_AT = longPreferencesKey("last_studied_at_millis")
    }

    val preferencesFlow: Flow<MindMapPreferencesState>? = context?.mindMapsDataStore?.data?.map { prefs ->
        val tier = runCatching {
            MindMapTier.valueOf(prefs[Keys.PREFERRED_TIER] ?: MindMapTier.DETAILED.name)
        }.getOrDefault(MindMapTier.DETAILED)

        MindMapPreferencesState(
            showMaps = prefs[Keys.SHOW_MAPS] ?: true,
            lastSurahNumber = (prefs[Keys.LAST_SURAH] ?: 1).coerceIn(1, 114),
            lastAxisId = prefs[Keys.LAST_AXIS],
            preferredTier = tier,
            masteryByPassageId = decodeMasteryMap(prefs[Keys.MASTERY_JSON]),
            reviewStatusOverrides = decodeStatusOverrides(prefs[Keys.REVIEW_STATUS_JSON]),
            axisTitleOverrides = decodeStringMap(prefs[Keys.AXIS_TITLES_JSON]),
            axisSourceOverrides = decodeStringMap(prefs[Keys.AXIS_SOURCES_JSON]),
            reviewSessionsCompleted = prefs[Keys.REVIEW_SESSIONS] ?: 0,
            lastStudiedAtMillis = prefs[Keys.LAST_STUDIED_AT] ?: 0L
        )
    }

    suspend fun setShowMaps(show: Boolean) {
        context?.mindMapsDataStore?.edit { it[Keys.SHOW_MAPS] = show }
    }

    suspend fun setPreferredTier(tier: MindMapTier) {
        context?.mindMapsDataStore?.edit { it[Keys.PREFERRED_TIER] = tier.name }
    }

    suspend fun saveStudyPosition(surahNumber: Int, axisId: String? = null) {
        context?.mindMapsDataStore?.edit {
            it[Keys.LAST_SURAH] = surahNumber.coerceIn(1, 114)
            if (axisId != null) {
                it[Keys.LAST_AXIS] = axisId
            }
            it[Keys.LAST_STUDIED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun setPassageMastery(passageId: String, level: MasteryLevel) {
        context?.mindMapsDataStore?.edit { prefs ->
            val map = decodeMasteryMap(prefs[Keys.MASTERY_JSON]).toMutableMap()
            if (level == MasteryLevel.UNRATED) {
                map.remove(passageId)
            } else {
                map[passageId] = level
            }
            prefs[Keys.MASTERY_JSON] = encodeMasteryMap(map)
            prefs[Keys.REVIEW_SESSIONS] = (prefs[Keys.REVIEW_SESSIONS] ?: 0) + 1
            prefs[Keys.LAST_STUDIED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateReviewStatus(surahNumber: Int, status: MindMapReviewStatus) {
        context?.mindMapsDataStore?.edit { prefs ->
            val map = decodeStatusOverrides(prefs[Keys.REVIEW_STATUS_JSON]).toMutableMap()
            map[surahNumber] = status
            prefs[Keys.REVIEW_STATUS_JSON] = encodeStatusOverrides(map)
        }
    }

    suspend fun updateAxisMetadata(axisId: String, newTitle: String, newSource: String) {
        context?.mindMapsDataStore?.edit { prefs ->
            val titles = decodeStringMap(prefs[Keys.AXIS_TITLES_JSON]).toMutableMap()
            val sources = decodeStringMap(prefs[Keys.AXIS_SOURCES_JSON]).toMutableMap()
            if (newTitle.isNotBlank()) titles[axisId] = newTitle.trim()
            if (newSource.isNotBlank()) sources[axisId] = newSource.trim()
            prefs[Keys.AXIS_TITLES_JSON] = encodeStringMap(titles)
            prefs[Keys.AXIS_SOURCES_JSON] = encodeStringMap(sources)
        }
    }

    fun getAllSurahMaps(prefs: MindMapPreferencesState = MindMapPreferencesState()): List<SurahMindMap> =
        QuranCatalog.surahs.map { info -> buildMapForSurah(info, prefs) }

    fun getSurahMap(surahNumber: Int, prefs: MindMapPreferencesState = MindMapPreferencesState()): SurahMindMap {
        val info = QuranCatalog.getSurah(surahNumber.coerceIn(1, 114))
        return buildMapForSurah(info, prefs)
    }

    fun getGrandQuranClusters(): List<GrandQuranCluster> = MindMapCatalogData.grandClusters

    /**
     * Strictly separates approved authored maps from unreviewed catalog-derived draft outlines.
     * Drafts NEVER invent tafsir — they surface ONLY QuranCatalog metadata and clearly warn the user.
     */
    private fun buildMapForSurah(info: SurahInfo, prefs: MindMapPreferencesState): SurahMindMap {
        val base = MindMapCatalogData.authoredMaps[info.number] ?: buildDraftOutline(info)
        val overriddenStatus = prefs.reviewStatusOverrides[info.number] ?: base.reviewStatus
        val updatedAxes = base.axes.map { axis ->
            val title = prefs.axisTitleOverrides[axis.id] ?: axis.title
            val source = prefs.axisSourceOverrides[axis.id] ?: axis.tafsirSource
            axis.copy(title = title, tafsirSource = source)
        }
        return base.copy(
            reviewStatus = overriddenStatus,
            axes = updatedAxes
        )
    }

    private fun buildDraftOutline(info: SurahInfo): SurahMindMap {
        val outlineAxisId = "draft_${info.number}_axis_1"
        val outlineSubId = "draft_${info.number}_sub_1"
        val outlinePassageId = "draft_${info.number}_p_1"
        return SurahMindMap(
            surahNumber = info.number,
            arabicName = info.arabicName,
            englishName = info.englishName,
            revelationType = info.revelationType,
            ayahCount = info.ayahCount,
            juzNumber = info.juzNumber,
            startPage = info.startPage,
            objective = info.themeSummary,
            objectiveSource = "بطاقة فهرس السور داخل التطبيق (ملخص تعريفي أولي)",
            reviewStatus = MindMapReviewStatus.DRAFT,
            isDetailedSeed = false,
            reviewerNote = MindMapDisclaimers.DRAFT_OUTLINE_NOTICE,
            axes = listOf(
                MindMapAxis(
                    id = outlineAxisId,
                    title = "نظرة تعريفية أولية لسورة ${info.arabicName}",
                    description = info.themeSummary,
                    category = MindMapThemeCategory.INTRO,
                    tafsirSource = "فهرس السور (بانتظار مراجعة علمية موثقة)",
                    subTopics = listOf(
                        MindMapSubTopic(
                            id = outlineSubId,
                            title = "نطاق السورة والبطاقة الأساسية",
                            category = MindMapThemeCategory.INTRO,
                            passages = listOf(
                                MindMapPassage(
                                    id = outlinePassageId,
                                    title = "سورة ${info.arabicName} كاملة",
                                    startAyah = 1,
                                    endAyah = info.ayahCount,
                                    category = MindMapThemeCategory.INTRO,
                                    tafsirSummary = MindMapDisclaimers.DRAFT_OUTLINE_NOTICE,
                                    tafsirSource = "بانتظار الإسناد إلى تفسير معتمد",
                                    educationalSummary = "السورة ${info.revelationType} وعدد آياتها ${info.ayahCount} وتبدأ في الجزء ${info.juzNumber} صفحة ${info.startPage}.",
                                    benefits = listOf(
                                        "يمكنك قراءة النص القرآني الصحيح ومقارنته مباشرة عبر وضع المصحف + الخريطة."
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    }

    fun compareSurahs(
        leftNumber: Int,
        rightNumber: Int,
        prefs: MindMapPreferencesState = MindMapPreferencesState()
    ): SurahComparisonResult {
        val left = getSurahMap(leftNumber, prefs)
        val right = getSurahMap(rightNumber, prefs)
        val leftCats = left.primaryCategories.toSet()
        val rightCats = right.primaryCategories.toSet()
        val directLinks = (
            left.relatedSurahs.filter { it.targetSurahNumber == right.surahNumber } +
                right.relatedSurahs.filter { it.targetSurahNumber == left.surahNumber }
            ).distinctBy { it.linkSummary }

        return SurahComparisonResult(
            left = left,
            right = right,
            sharedCategories = leftCats.intersect(rightCats).toList(),
            uniqueLeftCategories = leftCats.subtract(rightCats).toList(),
            uniqueRightCategories = rightCats.subtract(leftCats).toList(),
            directLinks = directLinks
        )
    }

    fun searchContent(
        query: String,
        onlyApproved: Boolean,
        prefs: MindMapPreferencesState = MindMapPreferencesState()
    ): List<SurahMindMap> {
        val all = getAllSurahMaps(prefs).let { list ->
            if (onlyApproved) list.filter { it.isApproved } else list
        }
        val normalized = ArabicTextUtils.normalizeForSearch(query).lowercase()
        if (normalized.isBlank()) return all
        return all.filter { map ->
            val fields = buildList {
                add(map.surahNumber.toString())
                add(map.arabicName)
                add(map.englishName)
                add(map.objective)
                add(map.revelationType)
                map.axes.forEach { axis ->
                    add(axis.title)
                    add(axis.description)
                    axis.subTopics.forEach { sub ->
                        add(sub.title)
                        sub.passages.forEach { p ->
                            add(p.title)
                            add(p.tafsirSource)
                        }
                    }
                }
            }
            fields.any { ArabicTextUtils.normalizeForSearch(it).lowercase().contains(normalized) }
        }
    }

    /**
     * Generates simple recall questions strictly from approved map structure (titles, ayah ranges, categories).
     * Never invents tafsir.
     */
    fun buildHafizQuiz(map: SurahMindMap): List<MindMapQuizQuestion> {
        if (!map.isApproved) return emptyList()
        val allPassages = map.allPassages
        if (allPassages.isEmpty()) return emptyList()
        val questions = mutableListOf<MindMapQuizQuestion>()

        val otherCategories = MindMapThemeCategory.entries
        allPassages.take(3).forEach { passage ->
            val distractors = otherCategories
                .filter { it != passage.category }
                .take(3)
                .map { it.arabicLabel }
            val options = (distractors + passage.category.arabicLabel).sorted()
            questions.add(
                MindMapQuizQuestion(
                    id = "q_cat_${passage.id}",
                    prompt = "ما التصنيف التنظيمي الأقرب لمقطع «${passage.title}» (الآيات ${passage.ayahRangeLabel}) في سورة ${map.arabicName}؟",
                    options = options,
                    correctIndex = options.indexOf(passage.category.arabicLabel),
                    reference = "سورة ${map.arabicName} • الآيات ${passage.ayahRangeLabel} • ${passage.tafsirSource}"
                )
            )
        }

        if (map.axes.size >= 2) {
            val firstAxis = map.axes.first()
            val otherAxisTitles = map.axes.map { it.title }.distinct()
            val extra = listOf("قصص الأنبياء في المدينة", "أحكام المواريث والوصية")
            val options = (otherAxisTitles + extra).distinct().take(4).let { base ->
                if (base.contains(firstAxis.title)) base else base.drop(1) + firstAxis.title
            }.sorted()
            questions.add(
                MindMapQuizQuestion(
                    id = "q_axis_${firstAxis.id}",
                    prompt = "أي محور مما يلي هو المحور الافتتاحي المعتمد في خريطة سورة ${map.arabicName}؟",
                    options = options,
                    correctIndex = options.indexOf(firstAxis.title),
                    reference = firstAxis.tafsirSource
                )
            )
        }
        return questions
    }

    private fun decodeMasteryMap(raw: String?): Map<String, MasteryLevel> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val level = runCatching { MasteryLevel.valueOf(json.getString(key)) }.getOrNull()
                    if (level != null) put(key, level)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeMasteryMap(map: Map<String, MasteryLevel>): String {
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v.name) }
        return json.toString()
    }

    private fun decodeStatusOverrides(raw: String?): Map<Int, MindMapReviewStatus> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val num = key.toIntOrNull() ?: continue
                    val status = runCatching { MindMapReviewStatus.valueOf(json.getString(key)) }.getOrNull()
                    if (status != null) put(num, status)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeStatusOverrides(map: Map<Int, MindMapReviewStatus>): String {
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k.toString(), v.name) }
        return json.toString()
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, json.getString(key))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        return json.toString()
    }
}
