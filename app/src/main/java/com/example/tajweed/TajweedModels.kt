package com.example.tajweed

import androidx.compose.ui.graphics.Color

enum class TajweedDifficulty(val arabicLabel: String) {
    BEGINNER("مبتدئ"),
    INTERMEDIATE("متوسط"),
    ADVANCED("متقدم")
}

enum class TajweedCategory(
    val arabicTitle: String,
    val shortTitle: String,
    val subtitle: String
) {
    NOON_SAKINAH(
        arabicTitle = "أحكام النون الساكنة والتنوين",
        shortTitle = "النون الساكنة",
        subtitle = "الإظهار، الإدغام، الإقلاب، والإخفاء الحقيقي"
    ),
    MEEM_GHUNNAH(
        arabicTitle = "أحكام الميم الساكنة والمشددتان",
        shortTitle = "الميم والغنة",
        subtitle = "النون والميم المشددتان وأحكام الميم الساكنة"
    ),
    MADD(
        arabicTitle = "أحكام المدود",
        shortTitle = "المدود",
        subtitle = "المد الطبيعي والفرعي بسبب الهمز والسكون"
    ),
    QALQALAH_TAFKHIM(
        arabicTitle = "القلقلة والتفخيم والترقيق",
        shortTitle = "القلقلة والتفخيم",
        subtitle = "اهتزاز حروف قطب جد ومراتب الاستعلاء"
    ),
    RA_LAM_WAQF(
        arabicTitle = "أحكام الراء واللام والوقف",
        shortTitle = "الراء والوقف",
        subtitle = "تفخيم الراء ولام الجلالة وعلامات الوقف والابتداء"
    )
}

/**
 * Unified Tajweed color palette shared across Mushaf rendering (`ArabicTextUtils`),
 * the TopBar quick color legend modal, Quick Reference table, and Interactive Lessons.
 */
enum class TajweedColorKey(
    val arabicName: String,
    val shortDescription: String,
    val lettersSummary: String,
    val color: Color,
    val exampleVerse: String
) {
    IZHAR(
        arabicName = "الإظهار",
        shortDescription = "نطق النون أو الميم الساكنة بوضوح من مخرجها من غير غنة زائدة عند حروف الحلق أو الإظهار الشفوي.",
        lettersSummary = "أ، هـ، ع، ح، غ، خ",
        color = Color(0xFFE09F3E),
        exampleVerse = "﴿مَنْ آمَنَ﴾ • ﴿عَلِيمٌ حَكِيمٌ﴾"
    ),
    GHUNNAH_IDGHAM(
        arabicName = "الإدغام والغنة",
        shortDescription = "دمج النون الساكنة أو التنوين بالحرف التالي مع غنة خيشومية حركتين، وكذا النون والميم المشددتان.",
        lettersSummary = "ي، ر، م، ل، و، ن • نّ، مّ",
        color = Color(0xFF52B788),
        exampleVerse = "﴿مَن يَقُولُ﴾ • ﴿إِنَّ﴾ • ﴿ثُمَّ﴾"
    ),
    IKHFA(
        arabicName = "الإخفاء",
        shortDescription = "نطق النون الساكنة أو الميم بحالة بين الإظهار والإدغام مع بقاء الغنة بمقدار حركتين.",
        lettersSummary = "١٥ حرفاً (الحقيقي) • الباء (الشفوي)",
        color = Color(0xFF2EC4B6),
        exampleVerse = "﴿مِن قَبْلِ﴾ • ﴿تَرْمِيهِم بِحِجَارَةٍ﴾"
    ),
    IQLAB(
        arabicName = "الإقلاب",
        shortDescription = "قلب النون الساكنة أو التنوين ميماً مخفاة بغنة حركتين عند ملاقاتها لحرف الباء، ويُرمز لها بـ (ۢ).",
        lettersSummary = "حرف الباء (ب)",
        color = Color(0xFF9C7CE8),
        exampleVerse = "﴿مِنۢ بَعْدِ﴾ • ﴿سَمِيعٌۢ بَصِيرٌ﴾"
    ),
    MADD(
        arabicName = "المدود",
        shortDescription = "إطالة الصوت بحرف المد (ا، و، ي) أو الألف الخنجرية بمقدار حركتين أو ٤ أو ٦ حركات حسب نوع المد.",
        lettersSummary = "ا، و، ي، ٰ، ٓ",
        color = Color(0xFFD47B5B),
        exampleVerse = "﴿جَاءَ﴾ • ﴿الضَّالِّينَ﴾ • ﴿ذَٰلِكَ﴾"
    ),
    QALQALAH(
        arabicName = "القلقلة",
        shortDescription = "اضطراب واهتزاز خفيف في مخرج الحرف الساكن من حروف (قُطب جد) لبيان نطقه دون حركة.",
        lettersSummary = "ق، ط، ب، ج، د (ساكنة)",
        color = Color(0xFF56B4D3),
        exampleVerse = "﴿الْفَلَقِ﴾ • ﴿خَلَقْنَا﴾ • ﴿أَحَدٌ﴾"
    ),
    WAQF(
        arabicName = "علامات الوقف والآيات",
        shortDescription = "رموز مصحف المدينة المنورة لضبط مواضع الوقف اللازم والأولى والوصل وحفظ اكتمال المعنى.",
        lettersSummary = "مـ، قلى، صلى، ج، ۚ، ۛ",
        color = Color(0xFFC9A961),
        exampleVerse = "﴿لَا رَيْبَ ۛ فِيهِ ۛ﴾ • ﴿قَالَ ۖ﴾"
    )
}

data class TajweedExample(
    val arabicText: String,
    val highlightWord: String,
    val surahName: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val ruleNote: String,
    val pronunciationTtsText: String
)

data class TajweedWordSegment(
    val word: String,
    val isTarget: Boolean,
    val explanation: String = ""
)

enum class TajweedPracticeType(val arabicLabel: String) {
    MULTIPLE_CHOICE("اختيار نوع الحكم"),
    TAP_POSITION("تحديد موضع الحكم داخل الآية"),
    AUDIO_DISCRIMINATION("تمييز الحكم بالاستماع")
}

data class TajweedPracticeQuestion(
    val id: String,
    val lessonId: String,
    val category: TajweedCategory,
    val type: TajweedPracticeType,
    val prompt: String,
    val ayahText: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val wordSegments: List<TajweedWordSegment> = emptyList(),
    val explanation: String,
    val colorKey: TajweedColorKey
)

data class TajweedLesson(
    val id: String,
    val title: String,
    val category: TajweedCategory,
    val difficulty: TajweedDifficulty,
    val colorKey: TajweedColorKey,
    val shortDescription: String,
    val definition: String,
    val letters: String,
    val durationHarakat: String,
    val visualRuleFormula: String,
    val pronunciationGuide: String,
    val examples: List<TajweedExample>,
    val tips: List<String>,
    val commonMistakes: List<String>,
    val didYouKnow: String,
    val quickReferenceSummary: String,
    val shortQuiz: List<TajweedPracticeQuestion>,
    val basePopularity: Int = 10
)

data class TajweedBadge(
    val id: String,
    val title: String,
    val description: String,
    val requiredPoints: Int,
    val requiredCompletedLessons: Int
)

data class TajweedProgressState(
    val completedLessonIds: Set<String> = emptySet(),
    val bookmarkedLessonIds: Set<String> = emptySet(),
    val completedPracticeIds: Set<String> = emptySet(),
    val lastVisitedLessonId: String? = null,
    val lessonStudyCounts: Map<String, Int> = emptyMap(),
    val quizBestScores: Map<String, Int> = emptyMap(),
    val totalPoints: Int = 0,
    val unlockedBadgeIds: Set<String> = emptySet()
)

enum class TajweedGuideTab(val title: String) {
    HOME("الرئيسية"),
    LESSONS("الأحكام"),
    PRACTICE("التدريب"),
    REFERENCE("المرجع")
}
