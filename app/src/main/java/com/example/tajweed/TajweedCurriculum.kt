package com.example.tajweed

object TajweedCurriculum {

    val badges: List<TajweedBadge> = listOf(
        TajweedBadge(
            id = "badge_starter",
            title = "طالب التجويد",
            description = "بداية موفقة: إتمام أول درس تجويدي واكتساب ٢٥ نقطة",
            requiredPoints = 25,
            requiredCompletedLessons = 1
        ),
        TajweedBadge(
            id = "badge_ghunnah",
            title = "متقن الغنة",
            description = "إتمام ٤ دروس والوصول إلى ١٢٠ نقطة في التدريب",
            requiredPoints = 120,
            requiredCompletedLessons = 4
        ),
        TajweedBadge(
            id = "badge_madd",
            title = "حافظ المدود",
            description = "إتمام ٨ دروس تجويدية وتحقيق ٢٥٠ نقطة",
            requiredPoints = 250,
            requiredCompletedLessons = 8
        ),
        TajweedBadge(
            id = "badge_pro",
            title = "قارئ متمرس",
            description = "إتمام ١٢ درساً وتحقيق ٤٠٠ نقطة في الاختبارات",
            requiredPoints = 400,
            requiredCompletedLessons = 12
        ),
        TajweedBadge(
            id = "badge_master",
            title = "مُجاز التجويد",
            description = "إتمام جميع دروس دليل أحكام التجويد الشامل",
            requiredPoints = 550,
            requiredCompletedLessons = -1
        )
    )

    val lessons: List<TajweedLesson> = listOf(
        // ١. الإظهار الحلقي
        TajweedLesson(
            id = "izhar_halqi",
            title = "الإظهار الحلقي",
            category = TajweedCategory.NOON_SAKINAH,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.IZHAR,
            shortDescription = "نطق النون الساكنة أو التنوين بوضوح دون غنة زائدة عند حروف الحلق الستة.",
            definition = "الإظهار لغةً هو البيان والوضوح، واصطلاحاً هو إخراج النون الساكنة أو التنوين من مخرجها (طرف اللسان مع لثة الثنايا العليا) نطقاً ظاهراً واضحاً من غير سكت ولا غنة زائدة إذا أتى بعدها أحد حروف الحلق الستة.",
            letters = "ء ، هـ ، ع ، ح ، غ ، خ (أخي هاك علماً حازه غير خاسر)",
            durationHarakat = "لا توجد غنة زائدة (أصل النطق الطبيعي)",
            visualRuleFormula = "نْ / تنوين  +  (أ، هـ، ع، ح، غ، خ)  ⬅  نطق واضح صريح",
            pronunciationGuide = "اقرع بطرف لسانك مخرج النون برفق وأخرجها كاملة صافية، ثم انتقل مباشرة إلى الحرف الحلقي التالي دون وقفة أو تشديد.",
            examples = listOf(
                TajweedExample(
                    arabicText = "صِرَٰطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ",
                    highlightWord = "أَنْعَمْتَ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 7,
                    ruleNote = "نون ساكنة جاء بعدها حرف العين (ع) في كلمة واحدة.",
                    pronunciationTtsText = "أنعمت"
                ),
                TajweedExample(
                    arabicText = "مَنْ آمَنَ بِاللَّهِ وَالْيَوْمِ الْآخِرِ",
                    highlightWord = "مَنْ آمَنَ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 62,
                    ruleNote = "نون ساكنة جاء بعدها همزة القطع في كلمتين.",
                    pronunciationTtsText = "من آمن"
                ),
                TajweedExample(
                    arabicText = "وَاللَّهُ عَلِيمٌ حَكِيمٌ",
                    highlightWord = "عَلِيمٌ حَكِيمٌ",
                    surahName = "النساء",
                    surahNumber = 4,
                    ayahNumber = 26,
                    ruleNote = "تنوين ضم جاء بعده حرف الحاء (ح) من حروف الحلق.",
                    pronunciationTtsText = "عليم حكيم"
                )
            ),
            tips = listOf(
                "ستجد في مصحف المدينة أن النون المُظهَرة فوقها رأس خاء صغيرة (نْ)، والتنوين المظهر متراكب ومتوازٍ تماماً.",
                "اجمع أوائل كلمات البيت الشهير: «أخي هاك علماً حازه غير خاسر» لتتذكر حروفه الستة دائماً."
            ),
            commonMistakes = listOf(
                "إدخال سكتة قصيرة أو قلقلة على النون مثل (أَنَـ عَمْتَ) — الصواب وصلها بيسر.",
                "تطويل الغنة في النون أو التنوين كما لو كانت مُخفاة."
            ),
            didYouKnow = "سُمي إظهاراً حلقياً لأن حروفه الستة جميعها تخرج من الحلق، وبُعد مخرجها عن مخرج النون اللساني سهّل بيان النون ووضوحها.",
            quickReferenceSummary = "نْ أو تنوين + (أ هـ ع ح غ خ) = نطق واضح دون غنة زائدة.",
            basePopularity = 95,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_izhar_1",
                    lessonId = "izhar_halqi",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما الحكم التجويدي في قوله تعالى: ﴿سَلَامٌ هِيَ﴾؟",
                    ayahText = "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ",
                    surahNumber = 97,
                    ayahNumber = 5,
                    options = listOf("الإظهار الحلقي", "الإدغام بغنة", "الإقلاب", "الإخفاء الحقيقي"),
                    correctOptionIndex = 0,
                    explanation = "جاء بعد التنوين في (سَلَامٌ) حرف الهاء (هـ)، وهو من حروف الحلق الستة، فيكون الحكم إظهاراً حلقياً.",
                    colorKey = TajweedColorKey.IZHAR
                ),
                TajweedPracticeQuestion(
                    id = "q_izhar_2",
                    lessonId = "izhar_halqi",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "أيٌّ من الكلمات الآتية يُعدّ مثالاً للإظهار الحلقي في كلمة واحدة؟",
                    ayahText = "فَسَيُنْغِضُونَ إِلَيْكَ رُءُوسَهُمْ",
                    surahNumber = 17,
                    ayahNumber = 51,
                    options = listOf("يَنْهَوْنَ", "الْإِنسَانَ", "مِنۢ بَعْدِ", "أَن يَضْرِبَ"),
                    correctOptionIndex = 0,
                    explanation = "كلمة (يَنْهَوْنَ) جمعت النون الساكنة وبعدها حرف الهاء مباشرة في كلمة واحدة.",
                    colorKey = TajweedColorKey.IZHAR
                )
            )
        ),

        // ٢. الإدغام بغنة
        TajweedLesson(
            id = "idgham_ghunnah",
            title = "الإدغام بغنة",
            category = TajweedCategory.NOON_SAKINAH,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM,
            shortDescription = "دمج النون الساكنة أو التنوين في حروف (ينمو) مع غنة خيشومية بمقدار حركتين.",
            definition = "هو إدخال حرف النون الساكنة أو التنوين في حرف متحرك من حروف كلمة (يَنْمُو) بحيث يصيران حرفاً واحداً مشدداً في النطق، مصحوباً بغنة تخرج من الخيشوم بمقدار حركتين.",
            letters = "ي ، ن ، م ، و (مجموعة في كلمة: يَنْمُو)",
            durationHarakat = "حركتان كاملتان من الخيشوم",
            visualRuleFormula = "نْ / تنوين  +  (ي، ن، م، و) في كلمتين  ⬅  تشديد + غنة حركتين",
            pronunciationGuide = "لا يُنطق طرف اللسان بالنون الساكنة، بل يذهب الصوت إلى الخيشوم بمقدار حركتين ممتداً بسلاسة نحو الحرف التالي.",
            examples = listOf(
                TajweedExample(
                    arabicText = "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ",
                    highlightWord = "فَمَن يَعْمَلْ",
                    surahName = "الزلزلة",
                    surahNumber = 99,
                    ayahNumber = 7,
                    ruleNote = "نون ساكنة جاء بعدها حرف الياء في كلمة (يعمل) مع غنة حركتين.",
                    pronunciationTtsText = "فمن يعمل"
                ),
                TajweedExample(
                    arabicText = "وَمِن مَّاءٍ مَّهِينٍ",
                    highlightWord = "مِن مَّاءٍ",
                    surahName = "السجدة",
                    surahNumber = 32,
                    ayahNumber = 8,
                    ruleNote = "إدغام النون الساكنة في الميم بغنة كاملة.",
                    pronunciationTtsText = "من ماء مهين"
                )
            ),
            tips = listOf(
                "يُشترط في الإدغام أن يكون في كلمتين؛ أما إذا جاءت النون مع الياء أو الواو في كلمة واحدة مثل (الدُّنْيَا، بُنْيَانٌ، صِنْوَانٌ، قِنْوَانٌ) فيجب الإظهار المطلق.",
                "عند الواو والياء يكون الإدغام ناقصاً لبقاء صفة الغنة، وعند النون والميم يكون تاماً."
            ),
            commonMistakes = listOf(
                "ترك الغنة تماماً عند الياء والواو مثل نطق (مَـيَّعْمَلْ) دون غنة خيشومية.",
                "إدغام النون في كلمة (الدنيا) والصواب إظهارها التزاماً بالإظهار المطلق."
            ),
            didYouKnow = "سُمي الإدغام عند الياء والواو «إدغاماً ناقصاً» لأن ذات النون تذهب وتبقى صفتها وهي الغنة، وعند النون والميم «إدغاماً كاملاً».",
            quickReferenceSummary = "نْ أو تنوين + (ي ن م و) في كلمتين = دمج الحرف مع غنة حركتين.",
            basePopularity = 90,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_idgham_g_1",
                    lessonId = "idgham_ghunnah",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "كم مقدار الغنة عند نطق ﴿مَن يَقُولُ﴾؟",
                    ayahText = "وَمِنَ النَّاسِ مَن يَقُولُ آمَنَّا بِاللَّهِ",
                    surahNumber = 2,
                    ayahNumber = 8,
                    options = listOf("حركتان", "أربع حركات", "ست حركات", "بلا غنة"),
                    correctOptionIndex = 0,
                    explanation = "الياء من حروف (ينمو)، فيدغم إدغاماً بغنة مقدارها حركتان.",
                    colorKey = TajweedColorKey.GHUNNAH_IDGHAM
                ),
                TajweedPracticeQuestion(
                    id = "q_idgham_g_2",
                    lessonId = "idgham_ghunnah",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "لماذا نُظهر النون في كلمة ﴿الدُّنْيَا﴾ رغم مجيء الياء بعدها؟",
                    ayahText = "إِنَّا زَيَّنَّا السَّمَاءَ الدُّنْيَا بِزِينَةٍ الْكَوَاكِبِ",
                    surahNumber = 37,
                    ayahNumber = 6,
                    options = listOf("لأنها في كلمة واحدة (إظهار مطلق)", "لأنها ساكنة للوقف", "لأنها قبل همزة وصل", "لأن الياء مشددة"),
                    correctOptionIndex = 0,
                    explanation = "يُمنع الإدغام في كلمة واحدة حفاظاً على معنى الكلمة وعدم التباسها.",
                    colorKey = TajweedColorKey.GHUNNAH_IDGHAM
                )
            )
        ),

        // ٣. الإدغام بغير غنة
        TajweedLesson(
            id = "idgham_no_ghunnah",
            title = "الإدغام بغير غنة",
            category = TajweedCategory.NOON_SAKINAH,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM,
            shortDescription = "دمج النون الساكنة أو التنوين في اللام والراء دمجا كاملاً بلا غنة.",
            definition = "إدخال النون الساكنة أو التنوين في حرف اللام (ل) أو الراء (ر) إدغاماً كاملاً فتزول النون ذاتاً وغنةً، وينطق القارئ لاماً أو راءً مشددة صافية.",
            letters = "ل ، ر (باقي حروف كلمة: يَرْمَلُون)",
            durationHarakat = "بلا غنة (زمن التشديد الطبيعي فقط)",
            visualRuleFormula = "نْ / تنوين  +  (ل، ر)  ⬅  لام أو راء مشددة صافية بلا غنة",
            pronunciationGuide = "اقلب النون في ذهنك مباشرة إلى الحرف التالي المشدد، وانتقل من الحرف الذي يسبقها إلى اللام أو الراء المشددة دون صوت أنفي.",
            examples = listOf(
                TajweedExample(
                    arabicText = "هُدًى لِّلْمُتَّقِينَ",
                    highlightWord = "هُدًى لِّلْمُتَّقِينَ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 2,
                    ruleNote = "تنوين فتح تلاه لام مكسورة مشددة فأدغم إدغاماً كاملاً بغير غنة.",
                    pronunciationTtsText = "هدى للمتقين"
                ),
                TajweedExample(
                    arabicText = "غَفُورٌ رَّحِيمٌ",
                    highlightWord = "غَفُورٌ رَّحِيمٌ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 173,
                    ruleNote = "تنوين ضم بعده راء مفتوحة مشددة بغير غنة.",
                    pronunciationTtsText = "غفور رحيم"
                )
            ),
            tips = listOf(
                "علامته في المصحف تعرية النون تماماً من السكون ووضع شدة فوق اللام أو الراء مباشرة.",
                "استثناء السكت: في سورة القيامة ﴿وَقِيلَ مَنْ ۜ رَاقٍ﴾ يمنع السكت اللطيف الإدغام."
            ),
            commonMistakes = listOf(
                "تطويل الغنة قبل اللام أو الراء خطأً.",
                "تكرير الراء المشددة تكريراً مبالغاً فيه؛ بل تُنطق بارتعادة واحدة لطيفة."
            ),
            didYouKnow = "حُذفت الغنة عند اللام والراء تخفيفاً لأن النطق بالغنة معهما فيه ثقل، ولشدة تقارب مخرجهما من مخرج النون.",
            quickReferenceSummary = "نْ أو تنوين + (ل ، ر) = إدغام كامل مشدد بلا غنة.",
            basePopularity = 72,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_idgham_ng_1",
                    lessonId = "idgham_no_ghunnah",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما الحرفان المختصان بالإدغام بغير غنة؟",
                    ayahText = "مِن رَّبِّهِمْ وَأُولَٰئِكَ هُمُ الْمُفْلِحُونَ",
                    surahNumber = 2,
                    ayahNumber = 5,
                    options = listOf("اللام والراء (ل، ر)", "الياء والواو (ي، و)", "النون والميم (ن، م)", "الهمزة والهاء (ء، هـ)"),
                    correctOptionIndex = 0,
                    explanation = "اللام والراء هما حرفا الإدغام الكامل بغير غنة في أحكام النون الساكنة والتنوين.",
                    colorKey = TajweedColorKey.GHUNNAH_IDGHAM
                )
            )
        ),

        // ٤. الإقلاب
        TajweedLesson(
            id = "iqlab",
            title = "الإقلاب (القلب)",
            category = TajweedCategory.NOON_SAKINAH,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.IQLAB,
            shortDescription = "قلب النون الساكنة أو التنوين ميماً مخفاة بغنة حركتين قبل الباء.",
            definition = "تحويل النون الساكنة أو التنوين عند ملاقاتها لحرف الباء (ب) إلى ميم ساكنة خالصة مخفاة في اللفظ لا في الخط مع بقاء الغنة بمقدار حركتين.",
            letters = "حرف الباء فقط (ب)",
            durationHarakat = "حركتان من الخيشوم مع تلامس لطيف للشفتين",
            visualRuleFormula = "نْ / تنوين  +  ب  ⬅  ميم خفيفة مخفاة بغنة حركتين",
            pronunciationGuide = "أطبق الشفتين برفق وتلامس خفيف جداً دون كزٍّ أو ضغط شديد، مع إخراج غنة حركتين قبل فتح الشفتين بنطق الباء.",
            examples = listOf(
                TajweedExample(
                    arabicText = "مِنۢ بَعْدِ مَا جَاءَتْهُمُ الْبَيِّنَاتُ",
                    highlightWord = "مِنۢ بَعْدِ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 213,
                    ruleNote = "علامة الإقلاب واضحة: ميم قائمة صغيرة (ۢ) فوق النون قبل الباء.",
                    pronunciationTtsText = "من بعد"
                ),
                TajweedExample(
                    arabicText = "وَاللَّهُ سَمِيعٌۢ بَصِيرٌ",
                    highlightWord = "سَمِيعٌۢ بَصِيرٌ",
                    surahName = "الحج",
                    surahNumber = 22,
                    ayahNumber = 61,
                    ruleNote = "تنوين مضموم انقلبت نونه إلى ميم مخفاة بغنة قبل الباء.",
                    pronunciationTtsText = "سميع بصير"
                )
            ),
            tips = listOf(
                "علامته في رسم المصحف الشريف سهلة التمييز: ميم صغيرة مستقيمة (ۢ) بدل السكون أو الحركة الثانية للتنوين.",
                "تجنّب ضغط الشفتين بقوة ولا تترك فرجة مبالغاً فيها؛ بل تلامس هادئ كالممسك بورقة رقيقة."
            ),
            commonMistakes = listOf(
                "إظهار النون قبل الباء مثل (مِنْ بَعْد) — وهو عسير ومخالف للتجويد.",
                "كزّ الشفتين بعنف فيتحول إلى إظهار للميم مع سكت أو قلقلة."
            ),
            didYouKnow = "يحدث الإقلاب في كلمة واحدة مثل ﴿أَنۢبِئْهُم﴾ وفي كلمتين مثل ﴿مِنۢ بَعْدِ﴾؛ واختيرت الميم لأنها تشترك مع الباء في المخرج الشفوي ومع النون في الغنة.",
            quickReferenceSummary = "نْ أو تنوين + (ب) = ميم مخفاة بغنة حركتين (وعلامتها ۢ).",
            basePopularity = 84,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_iqlab_1",
                    lessonId = "iqlab",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما الحرف الوحيد الذي يقع بعد النون الساكنة فيُسبب حكماً للإقلاب؟",
                    ayahText = "كَلَّا لَيُنۢبَذَنَّ فِي الْحُطَمَةِ",
                    surahNumber = 104,
                    ayahNumber = 4,
                    options = listOf("الباء (ب)", "الميم (م)", "الفاء (ف)", "القاف (ق)"),
                    correctOptionIndex = 0,
                    explanation = "حرف الباء هو الحرف الوحيد الذي تُقلب قبله النون الساكنة والتنوين ميماً مخفاة بغنة.",
                    colorKey = TajweedColorKey.IQLAB
                )
            )
        ),

        // ٥. الإخفاء الحقيقي
        TajweedLesson(
            id = "ikhfa_haqiqi",
            title = "الإخفاء الحقيقي",
            category = TajweedCategory.NOON_SAKINAH,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.IKHFA,
            shortDescription = "نطق النون الساكنة بحالة متوسطة بين الإظهار والإدغام عند ١٥ حرفاً مع غنة.",
            definition = "نطق النون الساكنة أو التنوين بصفة بين الإظهار والإدغام عارياً عن التشديد، مع بقاء الغنة مقدار حركتين، وتفخّم الغنة إذا تلاها حرف استعلاء وترقق إذا تلاها حرف مرقق.",
            letters = "ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ (١٥ حرفاً: صف ذا ثنا كم جاد شخص قد سما دم طيبا زد في تقى ضع ظالما)",
            durationHarakat = "حركتان مع تهيئة اللسان لمخرج الحرف التالي",
            visualRuleFormula = "نْ / تنوين  +  (أحد الـ١٥ حرفاً)  ⬅  غنة متوسطة حركتين مفخمة أو مرققة",
            pronunciationGuide = "لا تلصق طرف لسانك بمخرج النون عند النطق؛ بل قرّب اللسان من مخرج الحرف القادم وأخرج غنة صافية مقدار حركتين.",
            examples = listOf(
                TajweedExample(
                    arabicText = "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                    highlightWord = "مِن شَرِّ",
                    surahName = "الفلق",
                    surahNumber = 113,
                    ayahNumber = 3,
                    ruleNote = "إخفاء حقيقي بغنة مرققة لأن الشين حرف مرقق.",
                    pronunciationTtsText = "من شر"
                ),
                TajweedExample(
                    arabicText = "مِن قَبْلِ أَن يَأْتِيَ يَوْمٌ",
                    highlightWord = "مِن قَبْلِ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 254,
                    ruleNote = "إخفاء حقيقي بغنة مفخمة لأن القاف حرف استعلاء مفخم.",
                    pronunciationTtsText = "من قبل"
                ),
                TajweedExample(
                    arabicText = "وَأَنتُمْ تَنظُرُونَ",
                    highlightWord = "تَنظُرُونَ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 50,
                    ruleNote = "جاءت النون الساكنة قبل التاء وقبل الظاء في نفس الآية.",
                    pronunciationTtsText = "وأنتم تنظرون"
                )
            ),
            tips = listOf(
                "تفخم غنة الإخفاء فقط عند خمسة أحرف: (ص، ض، ط، ظ، ق)؛ وترقق عند الحروف العشرة الباقية.",
                "في المصحف تأتي النون عارية من السكون والحرف التالي خالياً من الشدة، والتنوين متتابعاً (ـً)."
            ),
            commonMistakes = listOf(
                "إلصاق طرف اللسان باللثة فيتحول الإخفاء إلى نون مظهرة.",
                "إشباع حركة الحرف الذي يسبق النون فيتولد حرف مد مثل: (مِينْ شَرّ)."
            ),
            didYouKnow = "سمي إخفاءً «حقيقياً» لأن النون الساكنة والتنوين يتحقق إخفاؤهما أكثر من إخفاء الميم الشفوي.",
            quickReferenceSummary = "نْ أو تنوين + ١٥ حرفاً = غنة حركتين بتهيئة مخرج الحرف التالي (تفخم مع ص ض ط ظ ق).",
            basePopularity = 88,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_ikhfa_1",
                    lessonId = "ikhfa_haqiqi",
                    category = TajweedCategory.NOON_SAKINAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما صفة غنة الإخفاء في قوله تعالى: ﴿مِن طَيِّبَاتِ﴾؟",
                    ayahText = "كُلُوا مِن طَيِّبَاتِ مَا رَزَقْنَاكُمْ",
                    surahNumber = 2,
                    ayahNumber = 57,
                    options = listOf("غنة مفخمة حركتين", "غنة مرققة حركتين", "إظهار بلا غنة", "إدغام بغير غنة"),
                    correctOptionIndex = 0,
                    explanation = "حرف الطاء (ط) من حروف الاستعلاء المفخمة، فتُفخّم غنة الإخفاء قبله.",
                    colorKey = TajweedColorKey.IKHFA
                )
            )
        ),

        // ٦. النون والميم المشددتان
        TajweedLesson(
            id = "mushaddad_noon_meem",
            title = "النون والميم المشددتان",
            category = TajweedCategory.MEEM_GHUNNAH,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM,
            shortDescription = "وجوب إظهار الغنة بمقدار حركتين في كل نون مشددة وميم مشددة وصلاً ووقفاً.",
            definition = "كل حرف نون مشددة (نّ) أو ميم مشددة (مّ) في وسط الكلمة أو آخرها يجب فيهما إظهار الغنة الأكمل من الخيشوم بمقدار حركتين وصلاً ووقفاً، ويُسمّى كل منهما حرف غنة مشدداً.",
            letters = "نّ ، مّ",
            durationHarakat = "حركتان كاملتان (أكمل مراتب الغنة)",
            visualRuleFormula = "نّ / مّ (وسط أو آخر الكلمة)  ⬅  غنة كاملة حركتين وصلاً ووقفاً",
            pronunciationGuide = "عند الوصول إلى النون أو الميم المشددة ثبّت الصوت في الخيشوم زمن حركتين واضحين ثم أطلق الحركة التالية بسلاسة.",
            examples = listOf(
                TajweedExample(
                    arabicText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                    highlightWord = "النَّاسِ",
                    surahName = "الناس",
                    surahNumber = 114,
                    ayahNumber = 1,
                    ruleNote = "النون المشددة في (الناس) تستحق غنة أكمل حركتين.",
                    pronunciationTtsText = "قل أعوذ برب الناس"
                ),
                TajweedExample(
                    arabicText = "عَمَّ يَتَسَاءَلُونَ",
                    highlightWord = "عَمَّ",
                    surahName = "النبأ",
                    surahNumber = 78,
                    ayahNumber = 1,
                    ruleNote = "ميم مشددة ظاهرة الغنة حركتين في أول السورة.",
                    pronunciationTtsText = "عم يتساءلون"
                )
            ),
            tips = listOf(
                "هذه القاعدة من أيسر قواعد القرآن وأكثرها دوراناً في التلاوة؛ تطبيقها يضفي جمالاً وخشوعاً فورياً على قراءتك.",
                "لا تنس الغنة إذا وقفت على نون أو ميم مشددة مثل ﴿هُنَّ﴾ أو ﴿أَمّْ﴾."
            ),
            commonMistakes = listOf(
                "اختلاس زمن النون والميم المشددتين وعدم إعطائهما حركتي الغنة عند القراءة السريعة.",
                "المبالغة في التطويل لأكثر من حركتين فتختلّ الموازين."
            ),
            didYouKnow = "مقدار الحركة يُقدّر تقريباً بزمن بسط الإصبع أو قبضه بصورة متوسطة غير بطيئة ولا متعجلة.",
            quickReferenceSummary = "كل (نّ) أو (مّ) في القرآن = غنة أكمل حركتين.",
            basePopularity = 92,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_mushaddad_1",
                    lessonId = "mushaddad_noon_meem",
                    category = TajweedCategory.MEEM_GHUNNAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "أيّ الكلمات التالية تحوي حرف غنة مشدداً بمقدار حركتين؟",
                    ayahText = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                    surahNumber = 108,
                    ayahNumber = 1,
                    options = listOf("إِنَّا", "أَعْطَيْنَاكَ", "الْكَوْثَرَ", "وَانْحَرْ"),
                    correctOptionIndex = 0,
                    explanation = "في كلمة (إِنَّا) نون مشددة وجبت فيها الغنة بمقدار حركتين.",
                    colorKey = TajweedColorKey.GHUNNAH_IDGHAM
                )
            )
        ),

        // ٧. الإخفاء الشفوي
        TajweedLesson(
            id = "ikhfa_shafawi",
            title = "الإخفاء الشفوي",
            category = TajweedCategory.MEEM_GHUNNAH,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.IKHFA,
            shortDescription = "إخفاء الميم الساكنة عند ملاقاتها للباء مع غنة حركتين في كلمتين.",
            definition = "إذا جاءت الميم الساكنة في نهاية كلمة وتلتها الباء (ب) في أول الكلمة الثانية، تُخفى الميم الساكنة مع إبقاء الغنة مقدار حركتين ويُسمى إخفاءً شفوياً لخروجهما من الشفتين.",
            letters = "حرف الباء بعد الميم الساكنة (مْ + ب)",
            durationHarakat = "حركتان من الخيشوم",
            visualRuleFormula = "مْ (آخر كلمة)  +  ب (أول كلمة)  ⬅  إخفاء شفوي بغنة حركتين",
            pronunciationGuide = "الميم في المصحف تكون عارية تماماً من السكون؛ تلامَس الشفتان تلامساً لطيفاً مع الغنة ثم تُنطق الباء.",
            examples = listOf(
                TajweedExample(
                    arabicText = "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ",
                    highlightWord = "تَرْمِيهِم بِحِجَارَةٍ",
                    surahName = "الفيل",
                    surahNumber = 105,
                    ayahNumber = 4,
                    ruleNote = "ميم ساكنة في آخر (ترميهم) بعدها باء مكسورة (بحجارة).",
                    pronunciationTtsText = "ترميهم بحجارة"
                ),
                TajweedExample(
                    arabicText = "إِنَّ رَبَّهُم بِهِمْ يَوْمَئِذٍ لَّخَبِيرٌ",
                    highlightWord = "رَبَّهُم بِهِمْ",
                    surahName = "العاديات",
                    surahNumber = 100,
                    ayahNumber = 11,
                    ruleNote = "إخفاء الميم الساكنة عند الباء بغنة لطيفة.",
                    pronunciationTtsText = "ربهم بهم"
                )
            ),
            tips = listOf(
                "علامته في المصحف خلو الميم من علامة السكون وعدم تشديد الباء بعدها.",
                "لا يقع الإخفاء الشفوي في كلمة واحدة أبداً، بل في كلمتين دائماً."
            ),
            commonMistakes = listOf(
                "إظهار الميم الساكنة صريحة قبل الباء أو كزّ الشفتين بعنف."
            ),
            didYouKnow = "تشترك الميم والباء في المخرج الواحد (الشفتان)؛ ولذا سهّل التجويد نطقهما معاً بالإخفاء اللطيف المصحوب بالغنة.",
            quickReferenceSummary = "مْ + ب (في كلمتين) = إخفاء شفوي بغنة حركتين.",
            basePopularity = 74,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_ikhfa_shafawi_1",
                    lessonId = "ikhfa_shafawi",
                    category = TajweedCategory.MEEM_GHUNNAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما الحكم في قوله تعالى: ﴿وَمَا هُم بِمُؤْمِنِينَ﴾؟",
                    ayahText = "وَمَا هُم بِمُؤْمِنِينَ",
                    surahNumber = 2,
                    ayahNumber = 8,
                    options = listOf("إخفاء شفوي", "إظهار شفوي", "إدغام مثلين صغير", "إقلاب"),
                    correctOptionIndex = 0,
                    explanation = "أتت الباء مباشرة بعد الميم الساكنة في كلمتين فحُكمه الإخفاء الشفوي بغنة حركتين.",
                    colorKey = TajweedColorKey.IKHFA
                )
            )
        ),

        // ٨. الإدغام الشفوي والإظهار الشفوي
        TajweedLesson(
            id = "idgham_izhar_shafawi",
            title = "الإدغام والإظهار الشفوي",
            category = TajweedCategory.MEEM_GHUNNAH,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.GHUNNAH_IDGHAM,
            shortDescription = "إدغام الميم الساكنة في مثلها بغنة، وإظهارها واضحة عند بقية الحروف.",
            definition = "للميم الساكنة حُكمان آخران إلى جانب الإخفاء الشفوي: (١) الإدغام الشفوي (المثلين الصغير): إذا وقع بعد الميم الساكنة ميم متحركة فتُدغمان ميماً مشددة بغنة حركتين. (٢) الإظهار الشفوي: إظهار الميم الساكنة بلا غنة زائدة عند باقي الـ٢٦ حرفاً، ويشتد الحذر من إخفائها عند الواو والفاء.",
            letters = "م للمثلين الصغير • باقي الحروف عدا (م، ب) للإظهار الشفوي",
            durationHarakat = "حركتان للإدغام الشفوي • بلا غنة زائدة للإظهار الشفوي",
            visualRuleFormula = "مْ + مّ ⬅ إدغام بغنة حركتين  |  مْ + باقي الحروف (عدا م، ب) ⬅ إظهار شفوي",
            pronunciationGuide = "عند الميم+الميم اطوِهما ميماً واحدة مشددة مع الغنة؛ وعند (و، ف) مثل ﴿عَلَيْهِمْ وَلَا﴾ انطبق الشفتين للميم واضحاً قبل استدارة الواو أو الفاء.",
            examples = listOf(
                TajweedExample(
                    arabicText = "أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ",
                    highlightWord = "أَطْعَمَهُم مِّن",
                    surahName = "قريش",
                    surahNumber = 106,
                    ayahNumber = 4,
                    ruleNote = "إدغام شفوي (مثلين صغير): ميم ساكنة أُدغمت في ميم مكسورة بغنة حركتين.",
                    pronunciationTtsText = "أطعمهم من جوع"
                ),
                TajweedExample(
                    arabicText = "غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    highlightWord = "عَلَيْهِمْ وَلَا",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 7,
                    ruleNote = "إظهار شفوي واضح للميم الساكنة قبل حرف الواو.",
                    pronunciationTtsText = "عليهم ولا الضالين"
                )
            ),
            tips = listOf(
                "قال الناظم: «واحذر لدى واوٍ وفا أن تختفي» لأن الميم تشارك الفاء والواو في المخرج الشفوي فتسارع اللسان لإخفائها قد يضيع الإظهار!"
            ),
            commonMistakes = listOf(
                "إطالة الغنة عند الميم المظهرة في مثل ﴿هُمْ فِيهَا﴾.",
                "اختلاس الميم قبل الواو في ﴿عَلَيْهِمْ وَلَا﴾ أو غنّها غنة طويلة."
            ),
            didYouKnow = "علامة الإظهار الشفوي في المصحف وجود رأس خاء صغيرة فوق الميم (مْ)، وعلامة الإدغام الشفوي تعرية الأولى وتشديد الثانية (م مّ).",
            quickReferenceSummary = "مْ + مّ = إدغام شفوي بغنة | مْ + غير (م، ب) = إظهار شفوي.",
            basePopularity = 70,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_meem_2",
                    lessonId = "idgham_izhar_shafawi",
                    category = TajweedCategory.MEEM_GHUNNAH,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "لماذا نبّه علماء التجويد على الحذر من إخفاء الميم الساكنة قبل الفاء والواو؟",
                    ayahText = "هُمْ فِيهَا خَالِدُونَ",
                    surahNumber = 2,
                    ayahNumber = 39,
                    options = listOf("لاتحادهما أو تقاربهما في المخرج الشفوي", "لأن الفاء من حروف الحلق", "لأن الواو حرف مد دائماً", "لأنه إدغام بغنة"),
                    correctOptionIndex = 0,
                    explanation = "لاتحاد مخرج الميم والواو وقرب مخرج الفاء، قد يسبق اللسان إلى الإخفاء إذا لم يعتن القارئ بإظهار الميم.",
                    colorKey = TajweedColorKey.GHUNNAH_IDGHAM
                )
            )
        ),

        // ٩. المد الطبيعي والألف الخنجرية
        TajweedLesson(
            id = "madd_tabii",
            title = "المد الطبيعي والألف الخنجرية",
            category = TajweedCategory.MADD,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.MADD,
            shortDescription = "إطالة الصوت بحروف المد الثلاثة (ا و ي) أو الألف الخنجرية بمقدار حركتين فقط.",
            definition = "المد الأصلي (الطبيعي) هو الذي لا تقوم ذات الحرف إلا به ولا يتوقف على سبب من همز أو سكون؛ وتلحقه الألف الصغيرة الخنجرية (ٰ) والواو والياء الصغيرتان في الصلة الصغرى، ويمد بمقدار حركتين بلا زيادة ولا نقصان.",
            letters = "الألف الساكنة بعد فتح • الواو الساكنة بعد ضم • الياء الساكنة بعد كسر • الألف الخنجرية (ٰ)",
            durationHarakat = "حركتان بالضبط",
            visualRuleFormula = "ا (بعد فتح) / و (بعد ضم) / ي (بعد كسر) / ٰ  (دون همز أو سكون بعدها)  ⬅  حركتان",
            pronunciationGuide = "اجعل الصوت يجري بانسيابية مدة حركتين متساويتين، وانتبه ألا تحذف الألف الخنجرية القصيرة مثل الموجودة في ﴿الرَّحْمَٰنِ﴾ و﴿ذَٰلِكَ﴾.",
            examples = listOf(
                TajweedExample(
                    arabicText = "مَٰلِكِ يَوْمِ الدِّينِ",
                    highlightWord = "مَٰلِكِ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 4,
                    ruleNote = "الألف الخنجرية فوق الميم تمد حركتين طبيعيتين.",
                    pronunciationTtsText = "مالك يوم الدين"
                ),
                TajweedExample(
                    arabicText = "قَالُوا يَا مُوسَىٰ",
                    highlightWord = "قَالُوا",
                    surahName = "المائدة",
                    surahNumber = 5,
                    ayahNumber = 22,
                    ruleNote = "حروف المد الثلاثة في آية واحدة: الألف والواو والألف المقصورة.",
                    pronunciationTtsText = "قالوا يا موسى"
                )
            ),
            tips = listOf(
                "اجمع كلمة شروط المد الطبيعي في: «نُوحِيهَا» (ضمة قبل الواو، كسرة قبل الياء، فتحة قبل الألف).",
                "في الصلة الصغرى ﴿رَبُّهُۥ بِكَلِمَٰتٍ﴾ تأتي هاء الضمير بين متحركين فتمد حركتين."
            ),
            commonMistakes = listOf(
                "قصر المد الطبيعي وحذفه ليصبح فتحة عادية مثل قراءة (قَالُوا) كأنها (قَلُوا).",
                "تمطيطه لأكثر من حركتين في غير موضع الوقف أو الهمز."
            ),
            didYouKnow = "الألف الخنجرية تكتب صغيرة فوق الحرف في الرسم العثماني (مثل إِبْرَٰهِـۧمَ و السَّمَٰوَٰتِ) وتؤدي وظيفة الألف الممدودة تماماً.",
            quickReferenceSummary = "المد الأصلي وحروف الصلة الصغرى والألف الخنجرية = حركتان دائماً.",
            basePopularity = 94,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_madd_tabii_1",
                    lessonId = "madd_tabii",
                    category = TajweedCategory.MADD,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما المقدار الصحيح للمد الطبيعي في كلمة ﴿مَٰلِكِ﴾؟",
                    ayahText = "مَٰلِكِ يَوْمِ الدِّينِ",
                    surahNumber = 1,
                    ayahNumber = 4,
                    options = listOf("حركتان", "أربع حركات", "ست حركات", "حركة واحدة"),
                    correctOptionIndex = 0,
                    explanation = "الألف الخنجرية غير المتبوعة بهمزة أو سكون تمثل مداً طبيعياً مقداره حركتان.",
                    colorKey = TajweedColorKey.MADD
                )
            )
        ),

        // ١٠. المد المتصل والمنفصل
        TajweedLesson(
            id = "madd_muttasil_munfasil",
            title = "المد المتصل والمنفصل",
            category = TajweedCategory.MADD,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.MADD,
            shortDescription = "المد بسبب الهمز: ٤-٥ حركات في المتصل الواجب وفي المنفصل الجائز.",
            definition = "المد الواجب المتصل هو أن يأتي حرف المد وبعده همزة في كلمة واحدة (مثل ﴿جَاءَ﴾)، وحكمه الوجوب بـ ٤ أو ٥ حركات. أما المد الجائز المنفصل فأن يأتي حرف المد آخر الكلمة والهمزة أول الكلمة التي تليها (مثل ﴿يَا أَيُّهَا﴾)، ويمد لحفص ٤ أو ٥ حركات (توسط).",
            letters = "حرف مد + علامة المد (ٓ) + همزة (ء)",
            durationHarakat = "٤ أو ٥ حركات في رواية حفص من طريق الشاطبية",
            visualRuleFormula = "مدٌّ + ء (كلمة واحدة) = واجب متصل ٤–٥ | مدٌّ (آخر كلمة) + ء (أول كلمة) = جائز منفصل ٤–٥",
            pronunciationGuide = "عند رؤية علامة المدة (ٓ) قبل الهمزة احسب زمن أربع إلى خمس حركات متزنة وبنفس التناسب طوال تلاوتك.",
            examples = listOf(
                TajweedExample(
                    arabicText = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ",
                    highlightWord = "جَاءَ",
                    surahName = "النصر",
                    surahNumber = 110,
                    ayahNumber = 1,
                    ruleNote = "مد واجب متصل لاجتماع الألف والهمزة في كلمة (جَاءَ).",
                    pronunciationTtsText = "إذا جاء نصر الله"
                ),
                TajweedExample(
                    arabicText = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                    highlightWord = "إِنَّا أَعْطَيْنَاكَ",
                    surahName = "الكوثر",
                    surahNumber = 108,
                    ayahNumber = 1,
                    ruleNote = "مد جائز منفصل: حرف المد آخر (إِنَّا) والهمزة أول (أَعْطَيْنَاكَ).",
                    pronunciationTtsText = "إنا أعطيناك الكوثر"
                )
            ),
            tips = listOf(
                "نداءات القرآن مثل ﴿يَا أَيُّهَا﴾ و﴿يَا مُوسَىٰ إِنَّهُ﴾ موصولة رسماً لكنها منفصلة حكماً لأن (يا) كلمة و(أيها) كلمة.",
                "الصلة الكبرى (هاء الضمير بين متحركين وبعدها همزة) مثل ﴿مَالَهُۥ أَخْلَدَهُۥ﴾ تُلحق بالمنفصل فيُمد ٤ أو ٥ حركات."
            ),
            commonMistakes = listOf(
                "تفاوت مقدار المد في التلاوة الواحدة (مدّ أربعاً تارة واثنتين تارة).",
                "ترقيق الألف أو همسها بهواء زائد قبل الهمزة."
            ),
            didYouKnow = "في رواية حفص عن عاصم لا يجوز قصر المد الواجب المتصل لحركتين عند جميع القراء العشرة؛ ولذا سُمي «واجباً».",
            quickReferenceSummary = "المتصل (في كلمة) والمنفصل (كلمتين) = ٤ إلى ٥ حركات عند حفص.",
            basePopularity = 86,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_muttasil_1",
                    lessonId = "madd_muttasil_munfasil",
                    category = TajweedCategory.MADD,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما نوع المد في قوله تعالى: ﴿السَّمَاءِ﴾؟",
                    ayahText = "وَالسَّمَاءِ وَالطَّارِقِ",
                    surahNumber = 86,
                    ayahNumber = 1,
                    options = listOf("مد واجب متصل", "مد جائز منفصل", "مد لازم كلمي", "مد طبيعي"),
                    correctOptionIndex = 0,
                    explanation = "الألف الممدودة والهمزة اجتمعتا في كلمة واحدة (السماء)، فهو مد واجب متصل.",
                    colorKey = TajweedColorKey.MADD
                )
            )
        ),

        // ١١. المد العارض للسكون ومد اللين
        TajweedLesson(
            id = "madd_arid_leen",
            title = "المد العارض للسكون ومد اللين",
            category = TajweedCategory.MADD,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.MADD,
            shortDescription = "تطويل حرف المد أو اللين عند الوقف على آخر الكلمة بمقدار ٢ أو ٤ أو ٦ حركات.",
            definition = "المد العارض للسكون هو أن يأتي بعد حرف المد حرف أخير متحرك نسكّنه بسبب الوقف عليه (مثل ﴿الْعَالَمِينَ﴾). ومثله مد اللين العارض للسكون حين يكون الحرف قبل الأخير واواً أو ياءً ساكنتين بعد فتح (مثل ﴿خَوْفٍ﴾ و﴿الْبَيْتِ﴾). ويجوز فيهما القصر (٢) والتوسط (٤) والإشباع (٦).",
            letters = "حرف مد أو لين (وْ/يْ بعد فتح) قبل الحرف الموقوف عليه",
            durationHarakat = "٢ أو ٤ أو ٦ حركات وقفاً (التوسط ٤ أشهرها)",
            visualRuleFormula = "حرف مد / لين + حرف موقوف عليه بالسكون  ⬅  مد ٢ أو ٤ أو ٦ حركات",
            pronunciationGuide = "عند الوقف على رؤوس الآيات اختر وتيرة واحدة (٤ حركات مثلاً) والتزم بها؛ وإذا وصلت الآية بما بعدها عاد المد طبيعياً حركتين واللين بدون مد.",
            examples = listOf(
                TajweedExample(
                    arabicText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    highlightWord = "الْعَالَمِينَ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 2,
                    ruleNote = "مد عارض للسكون عند الوقف على النون (٢ أو ٤ أو ٦ حركات).",
                    pronunciationTtsText = "رب العالمين"
                ),
                TajweedExample(
                    arabicText = "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ",
                    highlightWord = "خَوْفٍ",
                    surahName = "قريش",
                    surahNumber = 106,
                    ayahNumber = 4,
                    ruleNote = "الواو الساكنة بعد خاء مفتوحة مد لين عارض للسكون عند الوقف.",
                    pronunciationTtsText = "وآمنهم من خوف"
                )
            ),
            tips = listOf(
                "حافظ على مبدأ «اللفظ في نظيره كمثله»: إذا اخترت ٤ حركات عند الوقف فداوم على ٤ حركات في جميع رؤوس الآيات."
            ),
            commonMistakes = listOf(
                "تمطيط مد اللين في الوصل — تذكر أنه لا يُمد إلا عند الوقف عليه.",
                "خلط زمن العارض بالسكت أو تحريك الحرف الأخير الموقوف عليه."
            ),
            didYouKnow = "إذا كنت تمد المنفصل ٤ حركات فيستحب ألا ينقص العارض للسكون عن ٤ حركات للحفاظ على تناسق الإيقاع.",
            quickReferenceSummary = "العارض للسكون واللين: ٢ أو ٤ أو ٦ حركات عند الوقف فقط.",
            basePopularity = 76,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_arid_1",
                    lessonId = "madd_arid_leen",
                    category = TajweedCategory.MADD,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ماذا يصبح حكم مد اللين في ﴿قُرَيْشٍ﴾ عند وصلها بالآية التالية؟",
                    ayahText = "لِإِيلَافِ قُرَيْشٍ إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ",
                    surahNumber = 106,
                    ayahNumber = 1,
                    options = listOf("يسقط المد ويُقرأ بدون تطويل", "يُمد ٦ حركات لزوماً", "يُمد ٤ حركات", "يُقلب غنة"),
                    correctOptionIndex = 0,
                    explanation = "مد اللين يُمد فقط عند الوقف على آخر الكلمة؛ فإذا وُصلت زال السكون العارض وزال المد.",
                    colorKey = TajweedColorKey.MADD
                )
            )
        ),

        // ١٢. المد اللازم
        TajweedLesson(
            id = "madd_lazim",
            title = "المد اللازم (الكلمي والحرفي)",
            category = TajweedCategory.MADD,
            difficulty = TajweedDifficulty.ADVANCED,
            colorKey = TajweedColorKey.MADD,
            shortDescription = "مدّ ٦ حركات لزوماً عند اجتماع حرف المد بسكون أصلي لازم في كلمة أو حرف مقطع.",
            definition = "أن يأتي بعد حرف المد سكون أصلي ثابت وصلاً ووقفاً في كلمة أو في حرف من فواتح السور؛ ويجب مدّه لدى جميع القراء ست حركات كاملة تلافياً لالتقاء الساكنين.",
            letters = "حرف مدّ + حرف مشدد أو ساكن سكوناً أصلياً، وحروف (نقص عسلكم) في فواتح السور",
            durationHarakat = "٦ حركات كاملة وجوباً عند جميع القراء",
            visualRuleFormula = "مدٌّ + شدة / سكون أصلي (مثل الضَّالِّينَ، المٓ)  ⬅  ٦ حركات لزوماً",
            pronunciationGuide = "أشبع الصوت ست حركات متساوية دون اهتزاز ثم اضبط الحرف المشدد التالي بدقة، خصوصاً عند مثل ﴿وَلَا الضَّالِّينَ﴾ أو ﴿المٓ﴾.",
            examples = listOf(
                TajweedExample(
                    arabicText = "غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    highlightWord = "الضَّالِّينَ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 7,
                    ruleNote = "مد لازم كلمي مثقل: ألف مد بعدها لام مشددة، يمد ٦ حركات.",
                    pronunciationTtsText = "ولا الضالين"
                ),
                TajweedExample(
                    arabicText = "الم",
                    highlightWord = "الم",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 1,
                    ruleNote = "مد لازم حرفي مثقل في اللام ومخفف في الميم (٦ حركات لكل منهما).",
                    pronunciationTtsText = "ألف لام ميم"
                )
            ),
            tips = listOf(
                "فواتح السور تقسم في المد إلى: (حي طهر) وتمد حركتين، و(نقص عسلكم) وتمد ٦ حركات، و(الألف) لا مد فيها.",
                "المد اللازم أقوى المدود كلها، يليه المتصل فالعارض فالمتصل/المنفصل فالبدل."
            ),
            commonMistakes = listOf(
                "تقصير المد اللازم عن ست حركات أو قلقلة الحرف المشدد بعده.",
                "نسيان الغنة بين لام وميم في ﴿المٓ﴾ (تدغم ميم لام في ميم بغنة حركتين!)."
            ),
            didYouKnow = "الكلمة الوحيدة في القرآن للمد اللازم الكلمي المخفف هي ﴿آلْآنَ﴾ في سورة يونس في موضعين.",
            quickReferenceSummary = "حرف مد + سكون أصلي / شدة أو فواتح (نقص عسلكم) = ٦ حركات لزوماً.",
            basePopularity = 68,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_lazim_1",
                    lessonId = "madd_lazim",
                    category = TajweedCategory.MADD,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "كم حركة يُمدّ المد اللازم الكلمي المثقل في ﴿الْحَاقَّةُ﴾؟",
                    ayahText = "الْحَاقَّةُ مَا الْحَاقَّةُ",
                    surahNumber = 69,
                    ayahNumber = 1,
                    options = listOf("٦ حركات لزوماً", "٤ حركات فقط", "حركتان", "٣ حركات"),
                    correctOptionIndex = 0,
                    explanation = "لأن الألف الممدودة تلتها قاف مشددة (سكون أصلي مدغم) فإنه يُمد ست حركات باتفاق القراء.",
                    colorKey = TajweedColorKey.MADD
                )
            )
        ),

        // ١٣. القلقلة
        TajweedLesson(
            id = "qalqalah",
            title = "القلقلة (الصغرى والكبرى)",
            category = TajweedCategory.QALQALAH_TAFKHIM,
            difficulty = TajweedDifficulty.BEGINNER,
            colorKey = TajweedColorKey.QALQALAH,
            shortDescription = "اضطراب المخرج عند النطق بأحد حروف (قطب جد) الساكنة حتى يُسمع له نبرة واضحة.",
            definition = "هي تذبذب صوت الحرف الساكن في مخرجه عند النطق به دون تحريكه بفتحة أو ضمة أو كسرة؛ وتنحصر في خمسة أحرف يجمعها قول: «قُطْبُ جَدّ». وتكون صغرى في وسط الكلمة أو الكلام، وكبرى عند الوقف على الحرف المقلقل.",
            letters = "ق ، ط ، ب ، ج ، د (مجموعة في: قُطْبُ جَدّ)",
            durationHarakat = "نبرة خاطفة واضحة دون تحريك أو همز",
            visualRuleFormula = "(ق، ط، ب، ج، د) ساكنة في الوسط ⬅ صغرى  |  موْقوف عليها آخر الكلمة ⬅ كبرى",
            pronunciationGuide = "تباعد بطرفي عضو النطق برفق وسرعة ليخرج الصوت قويّاً نقياً دون أن يميل إلى فتحة (بَ) أو كسرة (بِ) أو ضمة (بُ).",
            examples = listOf(
                TajweedExample(
                    arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    highlightWord = "أَحَدٌ",
                    surahName = "الإخلاص",
                    surahNumber = 112,
                    ayahNumber = 1,
                    ruleNote = "قلقلة كبرى عند الوقف على الدال في آخر الآية.",
                    pronunciationTtsText = "قل هو الله أحد"
                ),
                TajweedExample(
                    arabicText = "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ",
                    highlightWord = "صَدْرَكَ",
                    surahName = "الشرح",
                    surahNumber = 94,
                    ayahNumber = 1,
                    ruleNote = "قلقلة صغرى على الدال الساكنة في وسط الكلمة.",
                    pronunciationTtsText = "ألم نشرح لك صدرك"
                ),
                TajweedExample(
                    arabicText = "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ",
                    highlightWord = "وَتَبَّ",
                    surahName = "المسد",
                    surahNumber = 111,
                    ayahNumber = 1,
                    ruleNote = "قلقلة كبرى على الباء المشددة الموقوف عليها.",
                    pronunciationTtsText = "تبت يدا أبي لهب وتب"
                )
            ),
            tips = listOf(
                "تُفخم القلقلة عند القاف والطاء (أقْرب، مطْلع) وتُرقق عند الباء والجيم والدال (أبْواب، أجْر، قَدْ).",
                "لا قلقلة في الحرف المتحرك أثناء الوصل؛ لا تقلقِل الدال في ﴿أَحَدٌ اللَّهُ﴾ عند وصلها!"
            ),
            commonMistakes = listOf(
                "خلط صوت القلقلة بفتحة أو كسرة أو إلحاق همزة في آخرها مثل (أَحَدْء).",
                "إهمال القلقلة في وسط الكلمة مثل (يَدْخُلُونَ)."
            ),
            didYouKnow = "حروف (قطب جد) هي الحروف الشديدة المجهورة التي ينحبس فيها الصوت والنفس معاً، فلولا القلقلة لانكتم صوتها تماماً عند السكون!",
            quickReferenceSummary = "(ق ط ب ج د) الساكنة: صغرى في الوسط، كبرى في الوقف.",
            basePopularity = 89,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_qalqalah_1",
                    lessonId = "qalqalah",
                    category = TajweedCategory.QALQALAH_TAFKHIM,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "أيّ هذه الكلمات تتضمن قلقلة كبرى عند الوقف عليها؟",
                    ayahText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                    surahNumber = 113,
                    ayahNumber = 1,
                    options = listOf("الْفَلَقِ", "قُلْ", "أَعُوذُ", "بِرَبِّ"),
                    correctOptionIndex = 0,
                    explanation = "عند الوقف على (الْفَلَقِ) تسكن القاف الأخيرة فتُقلقل قلقلة كبرى.",
                    colorKey = TajweedColorKey.QALQALAH
                )
            )
        ),

        // ١٤. التفخيم والترقيق
        TajweedLesson(
            id = "tafkhim_tarqiq",
            title = "التفخيم والترقيق",
            category = TajweedCategory.QALQALAH_TAFKHIM,
            difficulty = TajweedDifficulty.ADVANCED,
            colorKey = TajweedColorKey.IZHAR,
            shortDescription = "تمييز حروف الاستعلاء المفخمة دائماً (خص ضغط قظ) عن الحروف المرققة.",
            definition = "التفخيم سِمَنٌ يدخل على صوت الحرف فيمتلئ الفم بصداه، والترقيق نحولٌ يعتري الحرف فلا يمتلئ الفم بصداه. حروف الاستعلاء السبعة تفخّم دائماً بمراتب مختلفة، وحروف الاستفال ترقق دائماً عدا الألف واللام في لفظ الجلالة والراء أحياناً.",
            letters = "حروف التفخيم دائماً: خ ص ض غ ط ق ظ (خُصَّ ضَغْطٍ قِظْ)",
            durationHarakat = "صفة ملازمة لأداء الحرف دون تغيير زمنه",
            visualRuleFormula = "خُصَّ ضَغْطٍ قِظْ ⬅ تفخيم دائماً  |  الألف تتبع ما قبلها  |  باقي الحروف مرققة",
            pronunciationGuide = "ارفع أقصى لسانك إلى الحنك الأعلى في حروف الاستعلاء دون ضم الشفتين! وخفّض اللسان ليبقى الصوت مستفلاً لطيفاً عند الحروف المرققة ولو جاورت مفخماً.",
            examples = listOf(
                TajweedExample(
                    arabicText = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    highlightWord = "الصِّرَاطَ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 6,
                    ruleNote = "تتبع الألفُ الصادَ أو الراءَ تفخيماً بينما تبقى همزة الوصل وتاء المستقيم مرققتين.",
                    pronunciationTtsText = "اهدنا الصراط المستقيم"
                ),
                TajweedExample(
                    arabicText = "وَلَيَتَلَطَّفْ وَلَا يُشْعِرَنَّ",
                    highlightWord = "وَلَيَتَلَطَّفْ",
                    surahName = "الكهف",
                    surahNumber = 18,
                    ayahNumber = 19,
                    ruleNote = "احذر من تفخيم اللام والتاء بسبب مجاورة الطاء المفخمة.",
                    pronunciationTtsText = "وليتلطف"
                )
            ),
            tips = listOf(
                "الألف اللينة لا توصف بتفخيم ولا ترقيق لذاتها بل تتبع الحرف الذي قبلها: تفخم بعد الصاد ﴿صَابِرِينَ﴾ وترقق بعد السين ﴿السَّمَاءِ﴾.",
                "ترتيب مراتب التفخيم الخمس: المفتوح بعده ألف (قَالَ)، المفتوح (قَدْ)، المضموم (يَقُولُ)، الساكن (اقْرَأْ)، ثم المكسور (قِيلَ)."
            ),
            commonMistakes = listOf(
                "ترقيق المفخم أو تفخيم المرقق إذا تجاورا مثل (مَخْمَصَةٍ) فتُفخّم الميم أو (بَطَلَ) فتُفخم الباء.",
                "استخدام الشفتين وضمّهما لتضخيم صوت القاف أو الصاد بدلاً من تقعير اللسان الداخلي."
            ),
            didYouKnow = "الغنة أيضاً تتبع الحرف الذي بعدها في الإخفاء الحقيقي تفخيماً وترقيقاً مثل الألف التي تتبع ما قبلها!",
            quickReferenceSummary = "(خص ضغط قظ) تفخم دائماً، والألف تتبع ما قبلها، وباقي الحروف ترقق.",
            basePopularity = 64,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_tafkhim_1",
                    lessonId = "tafkhim_tarqiq",
                    category = TajweedCategory.QALQALAH_TAFKHIM,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ماذا يجمع حروف التفخيم الدائمة في علم التجويد؟",
                    ayahText = "غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ",
                    surahNumber = 1,
                    ayahNumber = 7,
                    options = listOf("خُصَّ ضَغْطٍ قِظْ", "يَرْمَلُون", "قُطْبُ جَدّ", "نَقَصَ عَسَلُكُمْ"),
                    correctOptionIndex = 0,
                    explanation = "حروف الاستعلاء السبعة مجموعة في عبارة: (خُصَّ ضَغْطٍ قِظْ) وتُفخّم دائماً.",
                    colorKey = TajweedColorKey.IZHAR
                )
            )
        ),

        // ١٥. أحكام الراء ولام لفظ الجلالة
        TajweedLesson(
            id = "ra_and_lafz_jalalah",
            title = "أحكام الراء ولام لفظ الجلالة",
            category = TajweedCategory.RA_LAM_WAQF,
            difficulty = TajweedDifficulty.ADVANCED,
            colorKey = TajweedColorKey.WAQF,
            shortDescription = "متى تُفخّم الراء أو ترقّق ومتى تغلظ لام اسم الله العظيم (اللَّه).",
            definition = "تُغلظ لام لفظ الجلالة (اللَّهُ / اللَّهُمَّ) إذا سبقها فتح أو ضم أو ابتُدئ بها، وتُرقق إذا سبقها كسر أصلي أو عارض. أما الراء فتفخم إذا كانت مفتوحة أو مضمومة أو ساكنة بعد فتح/ضم، وترقق إذا كانت مكسورة أو ساكنة بعد كسر أصلي ولم يتلها حرف استعلاء في نفس الكلمة.",
            letters = "اللام في (اللَّهُ) • الراء (ر)",
            durationHarakat = "تعديل مخرج وتفخيم بدون تطويل زمني",
            visualRuleFormula = "فتح/ضم + اللَّه ⬅ تغليظ (اللَّه)  |  كسر + اللَّه ⬅ ترقيق  |  رَ رُ ⬅ تفخيم، رِ ⬅ ترقيق",
            pronunciationGuide = "اربط سمعك بموضع الحركة السابقة للفظ الجلالة مباشرة: ﴿قَالَ اللَّهُ﴾ غليظة، و﴿بِسْمِ اللَّهِ﴾ رقيقة لطيفة.",
            examples = listOf(
                TajweedExample(
                    arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    highlightWord = "بِسْمِ اللَّهِ",
                    surahName = "الفاتحة",
                    surahNumber = 1,
                    ayahNumber = 1,
                    ruleNote = "لام لفظ الجلالة مرققة لأنها مسبوقة بميم مكسورة، والراء في (الرَّحْمَٰنِ) مفخمة لأنها مفتوحة.",
                    pronunciationTtsText = "بسم الله الرحمن الرحيم"
                ),
                TajweedExample(
                    arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    highlightWord = "هُوَ اللَّهُ",
                    surahName = "الإخلاص",
                    surahNumber = 112,
                    ayahNumber = 1,
                    ruleNote = "لام لفظ الجلالة مغلظة مفخمة لأنها مسبوقة بالواو المفتوحة في (هو).",
                    pronunciationTtsText = "قل هو الله أحد"
                )
            ),
            tips = listOf(
                "تُرقق الراء عند الوقف أيضاً إذا سبقتها ياء ساكنة مثل ﴿خَبِيرٌ﴾، ﴿قَدِيرٌ﴾، ﴿بَصِيرٌ﴾.",
                "تُفخم الراء الساكنة بعد كسر في خمس كلمات فقط لأن بعدها حرف استعلاء مفتوحاً في الكلمة نفسها مثل ﴿فِرْقَةٍ﴾ و﴿مِرْصَاداً﴾."
            ),
            commonMistakes = listOf(
                "تفخيم لفظ الجلالة في ﴿بِسْمِ اللَّهِ﴾ رغم سبقه بالكسرة.",
                "تكرار الراء المشددة بعدة طرقات باللسان، والمطلوب إخفاء التكرير برفق."
            ),
            didYouKnow = "كلمة ﴿بِسْمِ اللَّهِ﴾ تجمع الترقق في لام الجلالة والتفخيم في راء ﴿الرَّحْمَٰنِ﴾ والراء الثانية في ﴿الرَّحِيمِ﴾ مع مد عارض للسكون في أول آية من المصحف!",
            quickReferenceSummary = "لفظ الجلالة بعد فتح/ضم مغلّظ وبعد كسر مرقّق؛ الراء مفتوحة/مضمومة مفخمة ومكسورة مرققة.",
            basePopularity = 75,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_ra_lam_1",
                    lessonId = "ra_and_lafz_jalalah",
                    category = TajweedCategory.RA_LAM_WAQF,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ما حكم لام لفظ الجلالة في قوله تعالى: ﴿فِي دِينِ اللَّهِ﴾؟",
                    ayahText = "يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا",
                    surahNumber = 110,
                    ayahNumber = 2,
                    options = listOf("الترقيق لسبقها بكسر", "التغليظ دائماً", "القلقلة", "الإقلاب"),
                    correctOptionIndex = 0,
                    explanation = "النون المكسورة في (دِينِ) سبقت لام الجلالة فترقق اللام.",
                    colorKey = TajweedColorKey.WAQF
                )
            )
        ),

        // ١٦. علامات الوقف والابتداء
        TajweedLesson(
            id = "waqf_and_ibtida",
            title = "علامات الوقف والابتداء",
            category = TajweedCategory.RA_LAM_WAQF,
            difficulty = TajweedDifficulty.INTERMEDIATE,
            colorKey = TajweedColorKey.WAQF,
            shortDescription = "دلالة رموز الوقف في مصحف المدينة المنورة للمحافظة على تمام المعنى القرآني.",
            definition = "الوقف هو قطع الصوت على كلمة قرآنية زمناً يتنفس فيه القارئ بنية استئناف القراءة، ولحفظ تمام المعنى وضع العلماء في مصحف المدينة رموزاً دقيقة: (مـ) وقف لازم، (لا) لا تقف، (قلى) الوقف أولى، (صلى) الوصل أولى، (ج) جائز مستوى الطرفين، و(ۛ ۛ) تعانق الوقف.",
            letters = "مـ • لا • قلى (ۖ) • صلى (ۗ) • ج (ۚ) • تعانق الوقف (ۛ ۛ)",
            durationHarakat = "سكتة نفس مع تسكين آخر الكلمة الموقوف عليها",
            visualRuleFormula = "مـ = قف وجوباً  |  قلى = الوقف أولى  |  صلى = الوصل أولى  |  ج = جواز الطرفين  |  ۛ ۛ = قف على أحدهما فقط",
            pronunciationGuide = "تنبّه عند الوقف على (مـ) كـ ﴿إِنَّمَا يَسْتَجِيبُ الَّذِينَ يَسْمَعُونَ ۘ وَالْمَوْتَىٰ يَبْعَثُهُمُ اللَّهُ﴾ حتى لا يلتبس المعنى بأن الموتى يستجيبون!",
            examples = listOf(
                TajweedExample(
                    arabicText = "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
                    highlightWord = "لَا رَيْبَ ۛ فِيهِ ۛ",
                    surahName = "البقرة",
                    surahNumber = 2,
                    ayahNumber = 2,
                    ruleNote = "علامتا التعانق (ۛ ۛ): إذا وقفت على (ريبَ) فلا تقف على (فيهِ)، وإن وقفت على (فيهِ) فصِل (ريبَ).",
                    pronunciationTtsText = "ذلك الكتاب لا ريب فيه هدى للمتقين"
                ),
                TajweedExample(
                    arabicText = "قُل رَّبِّي أَعْلَمُ بِعِدَّتِهِم مَّا يَعْلَمُهُمْ إِلَّا قَلِيلٌ ۗ",
                    highlightWord = "قَلِيلٌ ۗ",
                    surahName = "الكهف",
                    surahNumber = 18,
                    ayahNumber = 22,
                    ruleNote = "علامة (ۗ) تعني جواز الوقف مع كون الوصل أولى.",
                    pronunciationTtsText = "ما يعلمهم إلا قليل"
                )
            ),
            tips = listOf(
                "سجود التلاوة يُرمز له بمحراب صغير (۩) في نهاية الموضع مع خط أسفل كلمة السجود.",
                "إذا انقطع نفسك اضطراراً فقف على كلمة صحيحة ثم ارجع كلمة أو كلمتين لوصل المعنى."
            ),
            commonMistakes = listOf(
                "الوقف على الموضعين في علامة التعانق (ۛ ۛ) أو وصل الوقف اللازم (مـ) بما يفسد المعنى."
            ),
            didYouKnow = "علامات الوقف الواردة في مصحف المدينة ليست وحياً منزلاً وإنما اجتهاد جليل لعلماء التفسير والقراءات لتيسير الفهم والتدبر.",
            quickReferenceSummary = "(مـ) لازم، (قلى ۖ) وقف أولى، (صلى ۗ) وصل أولى، (ج ۚ) جائز، (ۛ ۛ) قف بأحدهما.",
            basePopularity = 82,
            shortQuiz = listOf(
                TajweedPracticeQuestion(
                    id = "q_waqf_1",
                    lessonId = "waqf_and_ibtida",
                    category = TajweedCategory.RA_LAM_WAQF,
                    type = TajweedPracticeType.MULTIPLE_CHOICE,
                    prompt = "ماذا تعني علامة (ۖ) أو «قلى» في مصحف المدينة المنورة؟",
                    ayahText = "وَاعْبُدُوا اللَّهَ وَلَا تُشْرِكُوا بِهِ شَيْئًا ۖ",
                    surahNumber = 4,
                    ayahNumber = 36,
                    options = listOf("جواز الوقف مع كون الوقف أولى", "جواز الوصل مع كون الوصل أولى", "الوقف اللازم وجوباً", "النهي عن الوقف"),
                    correctOptionIndex = 0,
                    explanation = "رمز (ۖ) اختصار كلمة (قلى): قيل الوقف أو الوصل جائز لكن الوقف أولى.",
                    colorKey = TajweedColorKey.WAQF
                )
            )
        )
    )

    fun findLesson(id: String?): TajweedLesson? = lessons.firstOrNull { it.id == id }

    fun lessonsForCategory(category: TajweedCategory): List<TajweedLesson> =
        lessons.filter { it.category == category }

    fun mostStudiedLessons(studyCounts: Map<String, Int>, limit: Int = 5): List<TajweedLesson> =
        lessons.sortedByDescending { (studyCounts[it.id] ?: 0) * 15 + it.basePopularity }.take(limit)

    fun suggestedNextLessons(completedIds: Set<String>, limit: Int = 3): List<TajweedLesson> {
        val uncompleted = lessons.filter { it.id !in completedIds }
        return if (uncompleted.isNotEmpty()) uncompleted.take(limit) else lessons.take(limit)
    }

    fun filterLessons(
        query: String,
        category: TajweedCategory?,
        difficulty: TajweedDifficulty?,
        bookmarkedOnly: Boolean,
        bookmarkedIds: Set<String>
    ): List<TajweedLesson> {
        val cleanQuery = query.trim()
        return lessons.filter { lesson ->
            val matchesCat = category == null || lesson.category == category
            val matchesDiff = difficulty == null || lesson.difficulty == difficulty
            val matchesBookmark = !bookmarkedOnly || lesson.id in bookmarkedIds
            val matchesQuery = cleanQuery.isEmpty() ||
                lesson.title.contains(cleanQuery, ignoreCase = true) ||
                lesson.shortDescription.contains(cleanQuery, ignoreCase = true) ||
                lesson.letters.contains(cleanQuery, ignoreCase = true) ||
                lesson.category.arabicTitle.contains(cleanQuery, ignoreCase = true) ||
                lesson.examples.any { it.highlightWord.contains(cleanQuery, ignoreCase = true) }
            matchesCat && matchesDiff && matchesBookmark && matchesQuery
        }
    }
}
