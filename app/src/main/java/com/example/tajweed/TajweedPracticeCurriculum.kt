package com.example.tajweed

object TajweedPracticeCurriculum {

    /**
     * Practical interactive exercises covering all 3 required formats:
     * 1. MULTIPLE_CHOICE: اختيار نوع الحكم
     * 2. TAP_POSITION: تحديد موضع الحكم داخل الآية (Interactive word-level touch target)
     * 3. AUDIO_DISCRIMINATION: تمييز الحكم بالاستماع لتلاوة الآية الحقيقية
     */
    val practiceQuestions: List<TajweedPracticeQuestion> = listOf(
        // 1. Tap position inside Ayah
        TajweedPracticeQuestion(
            id = "p_tap_izhar_1",
            lessonId = "izhar_halqi",
            category = TajweedCategory.NOON_SAKINAH,
            type = TajweedPracticeType.TAP_POSITION,
            prompt = "اضغط على الكلمة التي تحتوي على حكم الإظهار الحلقي في الآية الكريمة:",
            ayahText = "صِرَٰطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ",
            surahNumber = 1,
            ayahNumber = 7,
            wordSegments = listOf(
                TajweedWordSegment("صِرَٰطَ", isTarget = false, explanation = "مد طبيعي بالألف الخنجرية وتفخيم الصاد والراء."),
                TajweedWordSegment("الَّذِينَ", isTarget = false, explanation = "مد طبيعي بالياء الساكنة."),
                TajweedWordSegment("أَنْعَمْتَ", isTarget = true, explanation = "أحسنت! نون ساكنة جاء بعدها حرف العين (ع) في كلمة واحدة، وهو إظهار حلقي."),
                TajweedWordSegment("عَلَيْهِمْ", isTarget = false, explanation = "تنتهي بميم ساكنة مظهرة شفوياً.")
            ),
            explanation = "النون الساكنة في (أَنْعَمْتَ) يليها حرف العين من حروف الحلق الستة.",
            colorKey = TajweedColorKey.IZHAR
        ),
        TajweedPracticeQuestion(
            id = "p_tap_iqlab_1",
            lessonId = "iqlab",
            category = TajweedCategory.NOON_SAKINAH,
            type = TajweedPracticeType.TAP_POSITION,
            prompt = "حدّد الكلمة التي وقع فيها الإقلاب داخل الآية التالية:",
            ayahText = "وَاللَّهُ عَلِيمٌ بِذَاتِ الصُّدُورِ",
            surahNumber = 3,
            ayahNumber = 119,
            wordSegments = listOf(
                TajweedWordSegment("وَاللَّهُ", isTarget = false, explanation = "تغليظ لام لفظ الجلالة بعد الواو المفتوحة."),
                TajweedWordSegment("عَلِيمٌ", isTarget = true, explanation = "إجابة موفقة! تنوين الضم في (عَلِيمٌ) جاء بعده حرف الباء في (بِذَاتِ) فانقلب ميماً مخفاة بغنة."),
                TajweedWordSegment("بِذَاتِ", isTarget = false, explanation = "تبدأ بحرف الباء الذي تسبب في الإقلاب مع التنوين قبلها."),
                TajweedWordSegment("الصُّدُورِ", isTarget = false, explanation = "مد عارض للسكون عند الوقف وتفخيم الصاد.")
            ),
            explanation = "الجمع بين التنوين في (عَلِيمٌ) وحرف الباء أول (بِذَاتِ) يُحدث حكماً للإقلاب بمقدار حركتين.",
            colorKey = TajweedColorKey.IQLAB
        ),
        TajweedPracticeQuestion(
            id = "p_tap_madd_1",
            lessonId = "madd_muttasil_munfasil",
            category = TajweedCategory.MADD,
            type = TajweedPracticeType.TAP_POSITION,
            prompt = "اضغط على الكلمة التي تحتوي على مد واجب متصل (٤–٥ حركات):",
            ayahText = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
            surahNumber = 110,
            ayahNumber = 1,
            wordSegments = listOf(
                TajweedWordSegment("إِذَا", isTarget = false, explanation = "مد طبيعي بالألف حركتين."),
                TajweedWordSegment("جَاءَ", isTarget = true, explanation = "ممتاز! اجتمع حرف المد والهمزة في كلمة واحدة فهي مد واجب متصل."),
                TajweedWordSegment("نَصْرُ", isTarget = false, explanation = "صاد ساكنة مفخمة وراء مضمومة مفخمة."),
                TajweedWordSegment("اللَّهِ", isTarget = false, explanation = "لام لفظ الجلالة مغلظة بعد ضم."),
                TajweedWordSegment("وَالْفَتْحُ", isTarget = false, explanation = "همزة وصل وتاء ساكنة عند الوقف.")
            ),
            explanation = "كلمة (جَاءَ) فيها ألف مدية قبل الهمزة داخل الكلمة نفسها.",
            colorKey = TajweedColorKey.MADD
        ),
        TajweedPracticeQuestion(
            id = "p_tap_qalqalah_1",
            lessonId = "qalqalah",
            category = TajweedCategory.QALQALAH_TAFKHIM,
            type = TajweedPracticeType.TAP_POSITION,
            prompt = "اختر الكلمة التي تظهر فيها القلقلة الصغرى في وسط الآية:",
            ayahText = "وَلَقَدْ خَلَقْنَا الْإِنسَانَ مِن سُلَالَةٍ",
            surahNumber = 23,
            ayahNumber = 12,
            wordSegments = listOf(
                TajweedWordSegment("وَلَقَدْ", isTarget = true, explanation = "صحيح! الدال الساكنة في (وَلَقَدْ) وفي (خَلَقْنَا) من حروف قطب جد الساكنة وتقلقل صغرى."),
                TajweedWordSegment("خَلَقْنَا", isTarget = true, explanation = "أحسنت! القاف الساكنة وسط كلمة (خَلَقْنَا) تُقلقل قلقلة صغرى واضحة."),
                TajweedWordSegment("الْإِنسَانَ", isTarget = false, explanation = "تحتوي على إخفاء حقيقي للنون الساكنة عند السين."),
                TajweedWordSegment("مِن", isTarget = false, explanation = "نون ساكنة تلاها سين في (سلالة) فالحكم إخفاء حقيقي."),
                TajweedWordSegment("سُلَالَةٍ", isTarget = false, explanation = "تحوي مدّاً طبيعياً بالألف.")
            ),
            explanation = "تقع القلقلة الصغرى في كلٍ من (وَلَقَدْ) على الدال الساكنة وفي (خَلَقْنَا) على القاف الساكنة.",
            colorKey = TajweedColorKey.QALQALAH
        ),

        // 2. Multiple choice exercises
        TajweedPracticeQuestion(
            id = "p_mcq_idgham_1",
            lessonId = "idgham_ghunnah",
            category = TajweedCategory.NOON_SAKINAH,
            type = TajweedPracticeType.MULTIPLE_CHOICE,
            prompt = "ما نوع الحكم في قوله تعالى: ﴿عَذَابٌ مُّقِيمٌ﴾؟",
            ayahText = "لَهُمْ عَذَابٌ مُّقِيمٌ",
            surahNumber = 5,
            ayahNumber = 37,
            options = listOf("إدغام كامل بغنة", "إظهار حلقي", "إدغام بغير غنة", "إخفاء شفوي"),
            correctOptionIndex = 0,
            explanation = "التنوين متبوع بحرف الميم المشددة من حروف (ينمو)، فيُدغم إدغاماً كاملاً بغنة حركتين.",
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM
        ),
        TajweedPracticeQuestion(
            id = "p_mcq_shafawi_1",
            lessonId = "ikhfa_shafawi",
            category = TajweedCategory.MEEM_GHUNNAH,
            type = TajweedPracticeType.MULTIPLE_CHOICE,
            prompt = "في قوله تعالى: ﴿تَرْمِيهِم بِحِجَارَةٍ﴾ ما حكم الميم الساكنة؟",
            ayahText = "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ",
            surahNumber = 105,
            ayahNumber = 4,
            options = listOf("إخفاء شفوي بغنة حركتين", "إظهار شفوي", "إدغام مثلين صغير", "إظهار حلقي"),
            correctOptionIndex = 0,
            explanation = "الميم الساكنة في (ترميهم) جاء بعدها حرف الباء في (بحجارة) فحُكمها الإخفاء الشفوي.",
            colorKey = TajweedColorKey.IKHFA
        ),
        TajweedPracticeQuestion(
            id = "p_mcq_lazim_1",
            lessonId = "madd_lazim",
            category = TajweedCategory.MADD,
            type = TajweedPracticeType.MULTIPLE_CHOICE,
            prompt = "ما عدد الحركات اللازمة للمد في الحروف المقطعة ﴿يسٓ﴾ عند السين؟",
            ayahText = "يس",
            surahNumber = 36,
            ayahNumber = 1,
            options = listOf("٦ حركات (مد لازم حرفي)", "حركتان فقط", "٤ حركات", "لا مد فيها"),
            correctOptionIndex = 0,
            explanation = "حرف الياء يمد حركتين (حي طهر)، أما حرف السين فمن (نقص عسلكم) فيُمد ٦ حركات مدّاً لازماً حرفياً.",
            colorKey = TajweedColorKey.MADD
        ),

        // 3. Audio discrimination exercises (play real Surah/Ayah audio!)
        TajweedPracticeQuestion(
            id = "p_audio_1",
            lessonId = "qalqalah",
            category = TajweedCategory.QALQALAH_TAFKHIM,
            type = TajweedPracticeType.AUDIO_DISCRIMINATION,
            prompt = "استمع إلى التلاوة: ما الظاهرة التجويدية البارزة في أواخر آيات سورة الإخلاص ﴿أَحَدٌ﴾، ﴿الصَّمَدُ﴾؟",
            ayahText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            surahNumber = 112,
            ayahNumber = 1,
            options = listOf("القلقلة الكبرى عند الوقف", "الإقلاب قبل الباء", "الإدغام الشفوي", "المد اللازم"),
            correctOptionIndex = 0,
            explanation = "تنتهي الآية بالدال الموقوف عليها بالسكون، وهي من حروف (قطب جد) فتظهر نبرة القلقلة الكبرى واضحة في التلاوة.",
            colorKey = TajweedColorKey.QALQALAH
        ),
        TajweedPracticeQuestion(
            id = "p_audio_2",
            lessonId = "madd_muttasil_munfasil",
            category = TajweedCategory.MADD,
            type = TajweedPracticeType.AUDIO_DISCRIMINATION,
            prompt = "استمع إلى تلاوة أول سورة الكوثر: ما نوع المد الممتد في ﴿إِنَّا أَعْطَيْنَاكَ﴾؟",
            ayahText = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
            surahNumber = 108,
            ayahNumber = 1,
            options = listOf("مد جائز منفصل (٤–٥ حركات) مع غنة النون المشددة", "إظهار حلقي فقط", "مد لازم كلمي مثقل", "قلقلة صغرى"),
            correctOptionIndex = 0,
            explanation = "يسمع المستمع غنة النون المشددة ثم مدّ الألف ٤ أو ٥ حركات عند ملاقاة الهمزة في الكلمة التالية (أعطيناك).",
            colorKey = TajweedColorKey.MADD
        ),
        TajweedPracticeQuestion(
            id = "p_audio_3",
            lessonId = "mushaddad_noon_meem",
            category = TajweedCategory.MEEM_GHUNNAH,
            type = TajweedPracticeType.AUDIO_DISCRIMINATION,
            prompt = "استمع إلى أول سورة النبأ: بماذا يبدأ القارئ في كلمة ﴿عَمَّ﴾؟",
            ayahText = "عَمَّ يَتَسَاءَلُونَ",
            surahNumber = 78,
            ayahNumber = 1,
            options = listOf("غنة أكمل بمقدار حركتين في الميم المشددة", "إظهار حلقي", "إقلاب", "قلقلة كبرى"),
            correctOptionIndex = 0,
            explanation = "الميم المشددة في (عَمَّ) تُظهر غنة خيشومية كاملة حركتين بوضوح عند الاستماع.",
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM
        ),
        TajweedPracticeQuestion(
            id = "p_audio_4",
            lessonId = "ra_and_lafz_jalalah",
            category = TajweedCategory.RA_LAM_WAQF,
            type = TajweedPracticeType.AUDIO_DISCRIMINATION,
            prompt = "استمع إلى سورة النصر (آية ١): كيف نُطقت اللام في لفظ الجلالة ﴿نَصْرُ اللَّهِ﴾؟",
            ayahText = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
            surahNumber = 110,
            ayahNumber = 1,
            options = listOf("تغليظ وتفخيم اللام لأنها مسبوقة بالضم", "ترقيق اللام لأنها مسبوقة بكسر", "إخفاء شفوي", "إدغام بغير غنة"),
            correctOptionIndex = 0,
            explanation = "بما أن الراء في (نَصْرُ) مضمومة قبل لفظ الجلالة فتُفخّم اللام تفخيماً جلياً في السمع.",
            colorKey = TajweedColorKey.WAQF
        )
    )

    /**
     * Generates a comprehensive unit exam of 4-5 curated questions per TajweedCategory.
     */
    fun comprehensiveExamForUnit(category: TajweedCategory): List<TajweedPracticeQuestion> {
        val fromLessons = TajweedCurriculum.lessonsForCategory(category).flatMap { it.shortQuiz }
        val fromPractice = practiceQuestions.filter {
            it.category == category && it.type != TajweedPracticeType.TAP_POSITION
        }
        return (fromLessons + fromPractice).distinctBy { it.id }.take(6)
    }
}
