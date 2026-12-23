package com.example.mindmaps

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Six organizational theme categories for Quran Mind Maps.
 * NOTE: Colors are strictly organizational visual aids and do NOT represent
 * definitive Shariah or legal classifications.
 */
enum class MindMapThemeCategory(
    val arabicLabel: String,
    val shortLabel: String,
    val lightColorHex: Long,
    val darkColorHex: Long,
    val description: String
) {
    FAITH_CREED(
        arabicLabel = "الإيمان والعقيدة",
        shortLabel = "العقيدة",
        lightColorHex = 0xFF2E7D32,
        darkColorHex = 0xFF66BB6A,
        description = "محاور التوحيد وأسماء الله الحسنى واليوم الآخر والإيمان بالغيب"
    ),
    LEGISLATION(
        arabicLabel = "التشريعات والأحكام",
        shortLabel = "الأحكام",
        lightColorHex = 0xFF1565C0,
        darkColorHex = 0xFF64B5F6,
        description = "العبادات والمعاملات والأوامر والنواهي الشرعية"
    ),
    STORIES(
        arabicLabel = "القصص القرآني",
        shortLabel = "القصص",
        lightColorHex = 0xFFB8860B,
        darkColorHex = 0xFFE0B85C,
        description = "قصص الأنبياء والأمم السابقة للعظة والاعتبار دون تصوير"
    ),
    ETHICS(
        arabicLabel = "القيم والأخلاق",
        shortLabel = "الأخلاق",
        lightColorHex = 0xFF6A1B9A,
        darkColorHex = 0xFFCE93D8,
        description = "الأخلاق الفاضلة وحقوق العباد وتزكية النفس"
    ),
    GUIDANCE(
        arabicLabel = "الهدايات والتدبر",
        shortLabel = "الهدايات",
        lightColorHex = 0xFF00796B,
        darkColorHex = 0xFF4DB6AC,
        description = "الدروس التربوية والفوائد المستنبطة من مصادر معتمدة"
    ),
    INTRO(
        arabicLabel = "المعلومات التمهيدية",
        shortLabel = "تمهيدي",
        lightColorHex = 0xFF546E7A,
        darkColorHex = 0xFF90A4AE,
        description = "البيانات التعريفية للسورة ومقصدها العام ومطلعها"
    );

    fun colorForTheme(isDark: Boolean): Color =
        Color(if (isDark) darkColorHex else lightColorHex)
}

enum class MindMapReviewStatus(val arabicLabel: String) {
    DRAFT("مسودة"),
    IN_REVIEW("قيد المراجعة"),
    APPROVED("معتمد")
}

enum class MindMapTier(val arabicLabel: String, val shortLabel: String) {
    CONCISE("خريطة مختصرة للمبتدئ", "مختصرة"),
    DETAILED("خريطة تفصيلية للمتقدم", "تفصيلية")
}

enum class MasteryLevel(val arabicLabel: String) {
    UNRATED("غير مقيّم"),
    MASTERED("أتقنت"),
    AVERAGE("متوسط"),
    NEEDS_REVIEW("يحتاج مراجعة")
}

enum class EditorialRole(val arabicLabel: String) {
    EDITOR("محرر"),
    REVIEWER("مراجع علمي"),
    ADMIN("مشرف")
}

enum class MindMapTab(val arabicLabel: String, val shortLabel: String) {
    MAP("الخريطة التفاعلية", "الخريطة"),
    INDEX("فهرس السور والموضوعات", "الفهرس"),
    GRAND_MAP("خريطة القرآن الكبرى", "الخريطة الكبرى"),
    HAFIZ("وضع الحافظ", "الحافظ"),
    COMPARE("المقارنة بين السور", "المقارنة"),
    REVIEW_CMS("المراجعة العلمية", "المراجعة")
}

@Immutable
data class MindMapPassage(
    val id: String,
    val title: String,
    val startAyah: Int,
    val endAyah: Int,
    val category: MindMapThemeCategory,
    val tafsirSummary: String,
    val tafsirSource: String,
    val educationalSummary: String = "",
    val benefits: List<String> = emptyList()
) {
    val ayahRangeLabel: String
        get() = if (startAyah == endAyah) "$startAyah" else "$startAyah–$endAyah"
}

@Immutable
data class MindMapSubTopic(
    val id: String,
    val title: String,
    val category: MindMapThemeCategory,
    val passages: List<MindMapPassage>
)

@Immutable
data class MindMapAxis(
    val id: String,
    val title: String,
    val description: String,
    val category: MindMapThemeCategory,
    val tafsirSource: String,
    val subTopics: List<MindMapSubTopic>
) {
    val totalPassages: Int
        get() = subTopics.sumOf { it.passages.size }
}

@Immutable
data class RelatedSurahLink(
    val targetSurahNumber: Int,
    val targetSurahName: String,
    val linkSummary: String,
    val source: String
)

@Immutable
data class SurahMindMap(
    val surahNumber: Int,
    val arabicName: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int,
    val juzNumber: Int,
    val startPage: Int,
    val objective: String,
    val objectiveSource: String,
    val reviewStatus: MindMapReviewStatus,
    val isDetailedSeed: Boolean,
    val axes: List<MindMapAxis>,
    val relatedSurahs: List<RelatedSurahLink> = emptyList(),
    val reviewerNote: String = ""
) {
    val allPassages: List<MindMapPassage>
        get() = axes.flatMap { axis -> axis.subTopics.flatMap { it.passages } }

    val primaryCategories: List<MindMapThemeCategory>
        get() = axes.map { it.category }.distinct()

    val isApproved: Boolean
        get() = reviewStatus == MindMapReviewStatus.APPROVED
}

@Immutable
data class GrandQuranCluster(
    val id: String,
    val title: String,
    val description: String,
    val category: MindMapThemeCategory,
    val surahNumbers: List<Int>
)

@Immutable
data class SurahComparisonResult(
    val left: SurahMindMap,
    val right: SurahMindMap,
    val sharedCategories: List<MindMapThemeCategory>,
    val uniqueLeftCategories: List<MindMapThemeCategory>,
    val uniqueRightCategories: List<MindMapThemeCategory>,
    val directLinks: List<RelatedSurahLink>
)

@Immutable
data class MindMapQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val reference: String
)

@Immutable
data class MindMapPreferencesState(
    val showMaps: Boolean = true,
    val lastSurahNumber: Int = 1,
    val lastAxisId: String? = null,
    val preferredTier: MindMapTier = MindMapTier.DETAILED,
    val masteryByPassageId: Map<String, MasteryLevel> = emptyMap(),
    val reviewStatusOverrides: Map<Int, MindMapReviewStatus> = emptyMap(),
    val axisTitleOverrides: Map<String, String> = emptyMap(),
    val axisSourceOverrides: Map<String, String> = emptyMap(),
    val reviewSessionsCompleted: Int = 0,
    val lastStudiedAtMillis: Long = 0L
)

object MindMapDisclaimers {
    const val APP_TITLE = "خرائط القرآن | تدبر وفهم"
    const val NOT_SUBSTITUTE =
        "هذه الخرائط وسيلة تعليمية مساعدة للتدبر والفهم، وليست بديلاً عن تلاوة المصحف الشريف أو الاستماع إليه."
    const val COLOR_DISCLAIMER =
        "الألوان تنظيمية موضوعية فقط لتيسير القراءة، ولا تعني تصنيفاً شرعياً أو فقهياً قطعياً."
    const val NO_AI_TAFSIR =
        "جميع الملخصات التفسيرية مستندة إلى مصادر معتمدة مع ذكر المصدر، ولا يُنشأ تفسير جديد بالذكاء الاصطناعي."
    const val HAFIZ_REMINDER =
        "الحفظ يعتمد أساساً على التلاوة المتقنة والتكرار والتسميع على شيخ متقن، والخريطة أداة مساندة لربط المعاني."
    const val DRAFT_OUTLINE_NOTICE =
        "هيكل تمهيدي مأخوذ من فهرس السور فقط — بانتظار الإعداد والمراجعة العلمية التفصيلية ولا يُعتمد كتفسير."
}
