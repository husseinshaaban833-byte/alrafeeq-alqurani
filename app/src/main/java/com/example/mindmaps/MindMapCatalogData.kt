package com.example.mindmaps

/**
 * Curated, source-attributed Quran Mind Maps grounded in trusted tafsir works:
 * - التفسير الميسر (مجمع الملك فهد لطباعة المصحف الشريف)
 * - تيسير الكريم الرحمن للسعدي
 * - تفسير القرآن العظيم لابن كثير
 *
 * Strictly NO AI-invented tafsir, NO visual depictions of prophets/angels/unseen,
 * and NO hardcoded Quranic verse strings (live verses are always fetched from QuranRepository).
 */
object MindMapCatalogData {

    private const val SRC_MUYASSAR = "التفسير الميسر (مجمع الملك فهد)"
    private const val SRC_SAADI = "تيسير الكريم الرحمن (السعدي)"
    private const val SRC_IBN_KATHIR = "تفسير ابن كثير"

    val authoredMaps: Map<Int, SurahMindMap> = listOf(
        buildAlFatihah(),
        buildAlKahf(),
        buildYaSin(),
        buildArRahman(),
        buildAlMulk(),
        buildAlAsr(),
        buildAlIkhlas(),
        buildAlFalaq(),
        buildAnNas()
    ).associateBy { it.surahNumber }

    val grandClusters: List<GrandQuranCluster> = listOf(
        GrandQuranCluster(
            id = "cluster_opening",
            title = "فاتحة الكتاب والسبع الطوال",
            description = "الأصول الكبرى للعقيدة والشريعة والعبادات وبناء المجتمع المسلم",
            category = MindMapThemeCategory.FAITH_CREED,
            surahNumbers = (1..7).toList()
        ),
        GrandQuranCluster(
            id = "cluster_legislation_jihad",
            title = "التشريع والجهاد والرسالات (٨–١٦)",
            description = "سنن النصر والثبات والوفاء بالعهود وحجج التوحيد في الكون والأنفس",
            category = MindMapThemeCategory.LEGISLATION,
            surahNumbers = (8..16).toList()
        ),
        GrandQuranCluster(
            id = "cluster_prophets_guidance",
            title = "القصص القرآني والهداية والثبات (١٧–٢٨)",
            description = "قصص الأنبياء والفتية والصبر على البلاء وإقامة العبودية والعدل",
            category = MindMapThemeCategory.STORIES,
            surahNumbers = (17..28).toList()
        ),
        GrandQuranCluster(
            id = "cluster_hawamim_tawhid",
            title = "آيات الآفاق والوحي والحواميم (٢٩–٤٦)",
            description = "دلائل الربوبية في الكون والبعث والتسليم لحكم الله ووحدة الوحي",
            category = MindMapThemeCategory.FAITH_CREED,
            surahNumbers = (29..46).toList()
        ),
        GrandQuranCluster(
            id = "cluster_ethics_society",
            title = "الآداب والمجتمع والإنفاق (٤٧–٦٦)",
            description = "الأخلاق الاجتماعية، التحذير من النفاق، أحكام الأسرة، والإنفاق في سبيل الله",
            category = MindMapThemeCategory.ETHICS,
            surahNumbers = (47..66).toList()
        ),
        GrandQuranCluster(
            id = "cluster_tabarak_hereunder",
            title = "جزء تبارك: الملك والآخرة والدعوة (٦٧–٧٧)",
            description = "عظمة الملكوت، أهوال القيامة، قيام الليل، وتهيئة النفس للبلاغ",
            category = MindMapThemeCategory.GUIDANCE,
            surahNumbers = (67..77).toList()
        ),
        GrandQuranCluster(
            id = "cluster_amma_tazkiyah",
            title = "جزء عمّ: التزكية والتذكير بالآخرة (٧٨–١١٤)",
            description = "النبأ العظيم، تزكية النفس، قصار السور اليومية، والتوحيد والاستعاذة",
            category = MindMapThemeCategory.GUIDANCE,
            surahNumbers = (78..114).toList()
        )
    )

    private fun buildAlFatihah(): SurahMindMap = SurahMindMap(
        surahNumber = 1,
        arabicName = "الفاتحة",
        englishName = "Al-Fatihah",
        revelationType = "مكية",
        ayahCount = 7,
        juzNumber = 1,
        startPage = 1,
        objective = "تقرير أصول التوحيد الثلاثة، وتعريف العبد بربه، وطلب أعظم مطلوب وهو الهداية إلى الصراط المستقيم.",
        objectiveSource = SRC_SAADI,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        reviewerNote = "نموذج مرجعي موثق كامل بخمسة مستويات يغطي جميع آيات السورة (١–٧).",
        axes = listOf(
            MindMapAxis(
                id = "fatihah_axis_1",
                title = "الثناء على الله والتعريف بربوبيته ورحمته",
                description = "افتتاح السورة بذكر الله وتعظيمه وحمده وإثبات ربوبيته ورحمته وملكه ليوم الجزاء.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "fatihah_sub_1_1",
                        title = "الاستعانة باسم الله والحمد التام",
                        category = MindMapThemeCategory.INTRO,
                        passages = listOf(
                            MindMapPassage(
                                id = "fatihah_p_1",
                                title = "الافتتاح بالبسملة",
                                startAyah = 1,
                                endAyah = 1,
                                category = MindMapThemeCategory.INTRO,
                                tafsirSummary = "ابتداء التلاوة والعمل باسم الله مستعيناً به؛ والرحمن الرحيم اسمان دالان على سعة رحمته تعالى وشمولها.",
                                tafsirSource = SRC_MUYASSAR,
                                educationalSummary = "تعليم العبد أدب الابتداء بذكر الله والتبرك باسمه.",
                                benefits = listOf(
                                    "الاستعانة بالله في مطلع كل أمر ذي بال",
                                    "استحضار سعة رحمة الله قبل الشروع في القراءة"
                                )
                            ),
                            MindMapPassage(
                                id = "fatihah_p_2",
                                title = "الحمد والربوبية",
                                startAyah = 2,
                                endAyah = 2,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "الثناء الكامل على الله تعالى بصفاته وأفعاله ونعمه، فهو المربي لجميع الخلق بنعمه الظاهرة والباطنة.",
                                tafsirSource = SRC_SAADI,
                                educationalSummary = "ربط القلب بالمنعم وحده لا بالمخلوقات.",
                                benefits = listOf(
                                    "دوام شكر النعم بالقلب واللسان والجوارح",
                                    "الرضا بتدبير الرب الحكيم للعالمين"
                                )
                            )
                        )
                    ),
                    MindMapSubTopic(
                        id = "fatihah_sub_1_2",
                        title = "الرحمة والجزاء يوم القيامة",
                        category = MindMapThemeCategory.FAITH_CREED,
                        passages = listOf(
                            MindMapPassage(
                                id = "fatihah_p_3",
                                title = "الرحمة الواسعة والخاصة",
                                startAyah = 3,
                                endAyah = 3,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "إعادة وصفه تعالى بالرحمن الرحيم لبيان أن ربوبيته قائمة على الرحمة والإحسان لا على الظلم.",
                                tafsirSource = SRC_IBN_KATHIR,
                                educationalSummary = "الموازنة بين تعظيم الله ورجاء رحمته.",
                                benefits = listOf(
                                    "حسن الظن بالله عند الدعاء والتوبة",
                                    "الرحمة بالخلق تأسياً بما يحبه الله"
                                )
                            ),
                            MindMapPassage(
                                id = "fatihah_p_4",
                                title = "الملك التام ليوم الجزاء",
                                startAyah = 4,
                                endAyah = 4,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "إثبات تفرد الله تعالى بالملك والحكم في يوم الحساب والجزاء حيث تنقطع جميع الأسباب الدنيوية.",
                                tafsirSource = SRC_MUYASSAR,
                                educationalSummary = "استحضار يوم الحساب يوقظ الضمير ويضبط السلوك.",
                                benefits = listOf(
                                    "الاستعداد للآخرة بالعمل الصالح",
                                    "الجمع بين الخوف من الحساب والرجاء في الرحمة"
                                )
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "fatihah_axis_2",
                title = "إفراد الله بالعبادة والاستعانة",
                description = "إعلان العبودية الخالصة والتبرؤ من الحول والقوة إلا بالله.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_IBN_KATHIR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "fatihah_sub_2_1",
                        title = "إخلاص التوحيد والتوكل",
                        category = MindMapThemeCategory.LEGISLATION,
                        passages = listOf(
                            MindMapPassage(
                                id = "fatihah_p_5",
                                title = "عهد العبد مع ربه",
                                startAyah = 5,
                                endAyah = 5,
                                category = MindMapThemeCategory.LEGISLATION,
                                tafsirSummary = "تخصيص الله وحده بالعبادة الشرعية، والاستعانة به وحده في كل الأمور؛ وتقديم العبادة على الاستعانة لأن الغاية تُقدّم على الوسيلة.",
                                tafsirSource = SRC_SAADI,
                                educationalSummary = "آية جامعة توازن بين السعي والإخلاص والافتقار إلى الله.",
                                benefits = listOf(
                                    "التبرؤ من الرياء والعجب في الأعمال",
                                    "الاعتماد على الله مع الأخذ بالأسباب المشروعة"
                                )
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "fatihah_axis_3",
                title = "دعاء الهداية ومعرفة طريق الناجين",
                description = "أعظم دعاء يكرره المسلم في صلاته لطلب الثبات على الحق ومجانبة طريق الانحراف.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "fatihah_sub_3_1",
                        title = "طلب الهداية للعلم والعمل",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "fatihah_p_6",
                                title = "السؤال الجامع للهداية",
                                startAyah = 6,
                                endAyah = 6,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "طلب الإرشاد والتوفيق والثبات على الطريق الواضح الموصل إلى مرضاة الله وجنته.",
                                tafsirSource = SRC_MUYASSAR,
                                educationalSummary = "حاجة المسلم المتجددة إلى الهداية في كل ركعة.",
                                benefits = listOf(
                                    "دوام افتقار المؤمن إلى توفيق الله وهدايته",
                                    "الهداية تشمل معرفة الحق والعمل به والثبات عليه"
                                )
                            )
                        )
                    ),
                    MindMapSubTopic(
                        id = "fatihah_sub_3_2",
                        title = "أصناف الناس تجاه الهداية",
                        category = MindMapThemeCategory.ETHICS,
                        passages = listOf(
                            MindMapPassage(
                                id = "fatihah_p_7",
                                title = "القدوة الحسنة والتحذير من الزلل",
                                startAyah = 7,
                                endAyah = 7,
                                category = MindMapThemeCategory.ETHICS,
                                tafsirSummary = "تحديد الطريق المستقيم بأنه طريق المنعم عليهم ممن عرف الحق وعمل به، والاستعاذة من طريق من عرف الحق فخالفه أو عمل بغير علم.",
                                tafsirSource = SRC_IBN_KATHIR,
                                educationalSummary = "منهج التوازن بين العلم الصحيح والعمل الصالح.",
                                benefits = listOf(
                                    "الاقتداء بأهل الصدق والصلاح والعلم النافع",
                                    "مجانبة اتباع الهوى والعمل بلا بصيرة"
                                )
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(2, "البقرة", "الفاتحة فيها دعاء الهداية، وتفتتح البقرة ببيان الكتاب الذي هو جواب الهداية.", SRC_IBN_KATHIR),
            RelatedSurahLink(112, "الإخلاص", "اشتراكهما في تقرير التوحيد الخالص وتنزيه الله وتعظيمه.", SRC_SAADI)
        )
    )

    private fun buildAlKahf(): SurahMindMap = SurahMindMap(
        surahNumber = 18,
        arabicName = "الكهف",
        englishName = "Al-Kahf",
        revelationType = "مكية",
        ayahCount = 110,
        juzNumber = 15,
        startPage = 293,
        objective = "العصمة من الفتن الكبرى (فتنة الدين، والمال، والعلم، والسلطة) باللجوء إلى الله والاعتصام بالوحي.",
        objectiveSource = SRC_SAADI,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        reviewerNote = "خريطة معتمدة تلخص المحاور والقصص الأربع دون تصوير للأنبياء أو الغيبيات.",
        axes = listOf(
            MindMapAxis(
                id = "kahf_axis_1",
                title = "التمهيد: حمد الله على إنزال القرآن",
                description = "إثبات استقامة الوحي وبشارة المؤمنين ونذارة المنكرين.",
                category = MindMapThemeCategory.INTRO,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "kahf_sub_1_1",
                        title = "منهج الكتاب وتسلية النبي ﷺ",
                        category = MindMapThemeCategory.INTRO,
                        passages = listOf(
                            MindMapPassage(
                                id = "kahf_p_1",
                                title = "الثناء والوحي وزينة الأرض",
                                startAyah = 1,
                                endAyah = 8,
                                category = MindMapThemeCategory.INTRO,
                                tafsirSummary = "حمد الله على إنزال القرآن مستقيماً لا عوج فيه، وبيان أن ما على الأرض زينة للاختبار والابتلاء.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("اعتبار الدنيا دار اختبار لا دار قرار", "الاستمساك بوضوح القرآن واستقامته")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "kahf_axis_2",
                title = "فتنة الدين: قصة أصحاب الكهف",
                description = "ثبات الفتية على التوحيد ولجوؤهم إلى رحمة الله وتدبيره.",
                category = MindMapThemeCategory.STORIES,
                tafsirSource = SRC_IBN_KATHIR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "kahf_sub_2_1",
                        title = "الاعتصام بالصحبة الصالحة",
                        category = MindMapThemeCategory.STORIES,
                        passages = listOf(
                            MindMapPassage(
                                id = "kahf_p_2",
                                title = "ثبات الفتية وآية الإحياء",
                                startAyah = 9,
                                endAyah = 26,
                                category = MindMapThemeCategory.STORIES,
                                tafsirSummary = "فتية آمنوا بربهم فزادهم الله هدى، وربط على قلوبهم عند فراق قومهم حماية لدينهم.",
                                tafsirSource = SRC_IBN_KATHIR,
                                benefits = listOf("الدعاء بالرحمة والرشد عند الشدائد", "قيمة الصحبة الصالحة في الثبات على الإيمان")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "kahf_axis_3",
                title = "فتنة المال: صاحب الجنتين",
                description = "الفرق بين شكر النعمة والغرور بها، وحقيقة فناء المتاع الدنيوي.",
                category = MindMapThemeCategory.ETHICS,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "kahf_sub_3_1",
                        title = "التواضع ونسب النعم لله",
                        category = MindMapThemeCategory.ETHICS,
                        passages = listOf(
                            MindMapPassage(
                                id = "kahf_p_3",
                                title = "حوار الصاحبين ومآل الغرور",
                                startAyah = 32,
                                endAyah = 44,
                                category = MindMapThemeCategory.ETHICS,
                                tafsirSummary = "التحذير من الاغترار بالمال والأولاد، وتعليم المؤمن رد النعمة إلى الله بقول: ما شاء الله لا قوة إلا بالله.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("الولاية الحقة لله تعالى", "المال والبنون زينة لا ضمانة للنجاة")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "kahf_axis_4",
                title = "فتنة العلم والسلطة والحصاد الإيماني",
                description = "قصة موسى والخضر ثم ذي القرنين والخاتمة بالعمل الصالح والإخلاص.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "kahf_sub_4_1",
                        title = "التواضع في طلب العلم والعدل في التمكين",
                        category = MindMapThemeCategory.STORIES,
                        passages = listOf(
                            MindMapPassage(
                                id = "kahf_p_4",
                                title = "حكمة الأقدار الخفية",
                                startAyah = 60,
                                endAyah = 82,
                                category = MindMapThemeCategory.STORIES,
                                tafsirSummary = "بيان أن علم الإنسان محدود وأن لله حكمة بالغة قد تخفى ظاهرها ثم يتجلى خيرها.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("التأدب والتواضع مع العلم", "التسليم لحكمة الله فيما يقدر")
                            ),
                            MindMapPassage(
                                id = "kahf_p_5",
                                title = "ذي القرنين وشروط قبول العمل",
                                startAyah = 83,
                                endAyah = 110,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "تسخير التمكين والقوة في نصرة المظلومين وإرجاع الفضل لله، وختم السورة بقاعدتي الإخلاص والعمل الصالح.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("شكر التمكين بالعدل والإصلاح", "قبول العمل بشرطي الإخلاص والمتابعة")
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(36, "يس", "اشتراكهما في تثبيت الإيمان بالوحي والبعث والاعتبار بمآل المكذبين.", SRC_IBN_KATHIR)
        )
    )

    private fun buildYaSin(): SurahMindMap = SurahMindMap(
        surahNumber = 36,
        arabicName = "يس",
        englishName = "Ya-Sin",
        revelationType = "مكية",
        ayahCount = 83,
        juzNumber = 22,
        startPage = 440,
        objective = "تثبيت أصول العقيدة الكبرى: صدق الرسالة، ووحدانية الله في الكون، وحتمية البعث والجزاء.",
        objectiveSource = SRC_MUYASSAR,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "yasin_axis_1",
                title = "القسم بالقرآن وإثبات الرسالة",
                description = "تأكيد نبوة محمد ﷺ وأن الوحي على صراط مستقيم.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "yasin_sub_1_1",
                        title = "وظيفة الإنذار والبشارة",
                        category = MindMapThemeCategory.INTRO,
                        passages = listOf(
                            MindMapPassage(
                                id = "yasin_p_1",
                                title = "تثبيت الوحي وحصاد الأعمال",
                                startAyah = 1,
                                endAyah = 12,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "إثبات صدق الرسالة وأن الله يحيي الموتى ويكتب أعمال العباد وآثارهم في كتاب مبين.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("استحضار بقاء آثار الأعمال بعد الموت", "الانتفاع بالإنذار علامة حياة القلب")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "yasin_axis_2",
                title = "قصة أصحاب القرية والنصح المخلص",
                description = "موقف المؤمن الناصح لقومه وعاقبة التكذيب بالرسل.",
                category = MindMapThemeCategory.STORIES,
                tafsirSource = SRC_IBN_KATHIR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "yasin_sub_2_1",
                        title = "الثبات على النصيحة",
                        category = MindMapThemeCategory.STORIES,
                        passages = listOf(
                            MindMapPassage(
                                id = "yasin_p_2",
                                title = "دعوة الرسل وشهادة الناصح",
                                startAyah = 13,
                                endAyah = 32,
                                category = MindMapThemeCategory.STORIES,
                                tafsirSummary = "الصدق في الدعوة وبذل النصيحة دون طلب أجر، وبيان سرعة هلاك المعاندين بقدرة الله.",
                                tafsirSource = SRC_IBN_KATHIR,
                                benefits = listOf("الإخلاص في الدعوة والنصح", "تمني الخير حتى للخصوم في الهداية")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "yasin_axis_3",
                title = "آيات القدرة الكونية وحقيقة البعث",
                description = "إحياء الأرض، تعاقب الليل والنهار، الفلك، والختام بقدرة الخالق سبحانه.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "yasin_sub_3_1",
                        title = "التفكر في الكون والرد على منكري البعث",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "yasin_p_3",
                                title = "دلائل الإحياء والنظام الكوني",
                                startAyah = 33,
                                endAyah = 50,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "استدلال بإخراج الزرع من الأرض الميتة ونظام الشمس والقمر على كمال قدرة الله وحتمية البعث.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("التفكر في آيات الكون طريق لزيادة الإيمان", "شكر النعم التي سخرها الله للإنسان")
                            ),
                            MindMapPassage(
                                id = "yasin_p_4",
                                title = "الجزاء والبرهان العقلي للبعث",
                                startAyah = 51,
                                endAyah = 83,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "بيان عدل الله يوم القيامة وإثبات أن من أنشأ الخلق أول مرة قادر على إحيائه بيسر.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("الاستعداد للمعاد بالعمل الصالح", "تعظيم الله وتنزيهه عن العجز")
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(18, "الكهف", "كلاهما يعزز البصيرة الإيمانية واليقين بحقيقة الدنيا والآخرة.", SRC_IBN_KATHIR)
        )
    )

    private fun buildArRahman(): SurahMindMap = SurahMindMap(
        surahNumber = 55,
        arabicName = "الرحمن",
        englishName = "Ar-Rahman",
        revelationType = "مدنية",
        ayahCount = 78,
        juzNumber = 27,
        startPage = 531,
        objective = "تعداد نعم الله الظاهرة والباطنة وفي الدنيا والآخرة ودعوة الثقلين إلى الاعتراف بها وشكرها.",
        objectiveSource = SRC_SAADI,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "rahman_axis_1",
                title = "نعم الوحي والخلق والميزان",
                description = "البدء باسم الرحمن وبأعظم نعمة وهي تعليم القرآن.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "rahman_sub_1_1",
                        title = "إقامة العدل والنظام الكوني",
                        category = MindMapThemeCategory.ETHICS,
                        passages = listOf(
                            MindMapPassage(
                                id = "rahman_p_1",
                                title = "القرآن والبيان والميزان",
                                startAyah = 1,
                                endAyah = 25,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "بيان منة تعليم القرآن وإحكام الكون، والأمر بإقامة القسط وعدم التطفيف في الميزان.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("تقديم نعمة الهداية والقرآن على كل نعمة", "إقامة العدل في المعاملات اليومية")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "rahman_axis_2",
                title = "الفناء والجزاء ونعيم المتقين",
                description = "دوام وجه الله تعالى وعاقبة المكذبين وبشارة أهل الخوف والخشية بجنتين.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "rahman_sub_2_1",
                        title = "جزاء الإحسان ومقام الخائفين",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "rahman_p_2",
                                title = "الموازنة بين الفناء والبقاء",
                                startAyah = 26,
                                endAyah = 45,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "كل ما على الأرض فانٍ ويبقى وجه ربك ذي الجلال والإكرام، وتقرير محاسبة الإنس والجن.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("عدم التعلق الفاني بالدنيا", "إكرام الله واستشعار هيبته")
                            ),
                            MindMapPassage(
                                id = "rahman_p_3",
                                title = "بشارة أهل التقوى والإحسان",
                                startAyah = 46,
                                endAyah = 78,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "ثواب من خاف مقام ربه بجنتين وقاعدة العدل الإلهي: هل جزاء الإحسان إلا الإحسان.",
                                tafsirSource = SRC_IBN_KATHIR,
                                benefits = listOf("المسارعة إلى الإحسان في العبادة ومع الخلق", "تبارك اسم الله ذي الجلال والإكرام")
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildAlMulk(): SurahMindMap = SurahMindMap(
        surahNumber = 67,
        arabicName = "الملك",
        englishName = "Al-Mulk",
        revelationType = "مكية",
        ayahCount = 30,
        juzNumber = 29,
        startPage = 562,
        objective = "تعظيم ملكوت الله المطلق وحكمته في خلق الموت والحياة لابتلاء العباد بأحسن العمل.",
        objectiveSource = SRC_MUYASSAR,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "mulk_axis_1",
                title = "كمال الملك والإتقان الكوني",
                description = "إثبات الغاية من الخلق ودعوة البصر للتأمل في السماوات.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "mulk_sub_1_1",
                        title = "المنافسة في أحسن العمل",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "mulk_p_1",
                                title = "غاية الحياة وإتقان السماوات",
                                startAyah = 1,
                                endAyah = 14,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "اختبار العباد بأحسن العمل (أخلصه وأصوبه)، وكمال علم الله بما في الصدور.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("الجودة والإخلاص أهم من كثرة العمل", "مراقبة الله في السر والعلن")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "mulk_axis_2",
                title = "تذكير الإنسان بنعمه ومصيره",
                description = "الرزق والسمع والأبصار والأفئدة، وإقامة الحجة على الغافلين.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_IBN_KATHIR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "mulk_sub_2_1",
                        title = "شكر الحواس والتوكل في الرزق",
                        category = MindMapThemeCategory.ETHICS,
                        passages = listOf(
                            MindMapPassage(
                                id = "mulk_p_2",
                                title = "الأمن والرزق والتأمل في الطير",
                                startAyah = 15,
                                endAyah = 30,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "السعي في مناكب الأرض مع التوكل على الله وشكر نعمة السمع والبصر والماء المعين.",
                                tafsirSource = SRC_IBN_KATHIR,
                                benefits = listOf("الجمع بين السعي والتوكل", "شكر نعم الحواس بتوظيفها فيما يرضي الله")
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildAlAsr(): SurahMindMap = SurahMindMap(
        surahNumber = 103,
        arabicName = "العصر",
        englishName = "Al-Asr",
        revelationType = "مكية",
        ayahCount = 3,
        juzNumber = 30,
        startPage = 601,
        objective = "بيان قاعدة النجاة الجامعة في أربع صفات: الإيمان، والعمل الصالح، والتواصي بالحق، والتواصي بالصبر.",
        objectiveSource = SRC_SAADI,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "asr_axis_1",
                title = "القسم بالزمان وحقيقة الخسران",
                description = "أهمية الوقت وأن الأصل في الإنسان الخسارة إلا من استُثني.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "asr_sub_1_1",
                        title = "الوقت رأس مال العبد",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "asr_p_1",
                                title = "القسم بالعصر",
                                startAyah = 1,
                                endAyah = 2,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "أقسم الله بالدهر وما فيه من أحداث، مؤكداً أن جنس الإنسان في نقصان وخسران ما لم يُصلح نفسه.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("حفظ الأوقات واغتنام العمر في الطاعة")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "asr_axis_2",
                title = "مقومات النجاة الأربع",
                description = "تكميل النفس بالعلم والعمل وتكميل الغير بالنصح والتصابر.",
                category = MindMapThemeCategory.ETHICS,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "asr_sub_2_1",
                        title = "البناء الفردي والمجتمعي",
                        category = MindMapThemeCategory.ETHICS,
                        passages = listOf(
                            MindMapPassage(
                                id = "asr_p_2",
                                title = "الاستثناء بأربع صفات",
                                startAyah = 3,
                                endAyah = 3,
                                category = MindMapThemeCategory.ETHICS,
                                tafsirSummary = "لا ينجو من الخسران إلا من آمن بالحق، وعمل صالحاً، وتواصى مع غيره بالحق والصبر.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("تكامل الإصلاح الفردي والإصلاح المجتمعي", "اقتران الدعوة إلى الحق بالصبر")
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildAlIkhlas(): SurahMindMap = SurahMindMap(
        surahNumber = 112,
        arabicName = "الإخلاص",
        englishName = "Al-Ikhlas",
        revelationType = "مكية",
        ayahCount = 4,
        juzNumber = 30,
        startPage = 604,
        objective = "تخليص التوحيد وتنزيه الله تعالى عن الشبيه والشريك والولد والوالد.",
        objectiveSource = SRC_IBN_KATHIR,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "ikhlas_axis_1",
                title = "إثبات الكمال: الأحدية والصمدية",
                description = "إثبات تفرد الله بالألوهية والكمال وافتقار جميع الخلائق إليه.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "ikhlas_sub_1_1",
                        title = "التفرد والغنى التام",
                        category = MindMapThemeCategory.FAITH_CREED,
                        passages = listOf(
                            MindMapPassage(
                                id = "ikhlas_p_1",
                                title = "الله أحد صمد",
                                startAyah = 1,
                                endAyah = 2,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "الله وحده لا شريك له، المقصود في جميع الحوائج لكمال غناه وصفات جلاله.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("إنزال الحوائج بالله وحده", "تطهير القلب من التعلق بغير الله")
                            )
                        )
                    )
                )
            ),
            MindMapAxis(
                id = "ikhlas_axis_2",
                title = "تنزيه الله عن النقص والمثيل",
                description = "نفي الولد والوالد والكفؤ والمماثل عن الله تعالى.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "ikhlas_sub_2_1",
                        title = "التنزيه التام",
                        category = MindMapThemeCategory.FAITH_CREED,
                        passages = listOf(
                            MindMapPassage(
                                id = "ikhlas_p_2",
                                title = "ليس كمثله شيء",
                                startAyah = 3,
                                endAyah = 4,
                                category = MindMapThemeCategory.FAITH_CREED,
                                tafsirSummary = "كمال غناه يمنع أن يكون له والد أو ولد أو مكافئ أو نظير في ذاته أو صفاته.",
                                tafsirSource = SRC_SAADI,
                                benefits = listOf("تعظيم الله وتنزيهه عما لا يليق بجلاله")
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(1, "الفاتحة", "اشتراكهما في تقرير التوحيد وإخلاص القصد لله.", SRC_SAADI),
            RelatedSurahLink(113, "الفلق", "تُقرأ المعوذات مع الإخلاص في الأذكار اليومية للتحصين.", SRC_IBN_KATHIR)
        )
    )

    private fun buildAlFalaq(): SurahMindMap = SurahMindMap(
        surahNumber = 113,
        arabicName = "الفلق",
        englishName = "Al-Falaq",
        revelationType = "مكية",
        ayahCount = 5,
        juzNumber = 30,
        startPage = 604,
        objective = "الاعتصام برب الفلق وحده من جميع الشرور الظاهرة والخفية.",
        objectiveSource = SRC_MUYASSAR,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "falaq_axis_1",
                title = "الاستعاذة بالله من الشرور الخارجية",
                description = "إظهار افتقار العبد لحفظ الله في الليل والنهار.",
                category = MindMapThemeCategory.GUIDANCE,
                tafsirSource = SRC_MUYASSAR,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "falaq_sub_1_1",
                        title = "أنواع الشرور المستعاذ منها",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "falaq_p_1",
                                title = "الالتجاء إلى رب الفلق",
                                startAyah = 1,
                                endAyah = 5,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "الاستعاذة بالله خالق الصبح من شر عموم المخلوقات، وشر ظلمة الليل، وشر السحر، وشر الحسد.",
                                tafsirSource = SRC_MUYASSAR,
                                benefits = listOf("المواظبة على أذكار الصباح والمساء والنوم", "ترك التعلق بالخرافات والاعتماد على حفظ الله")
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(114, "الناس", "الفلق تستعيذ من الشرور الخارجية، والناس تستعيذ من شر الوسواس الخفي في الصدور.", SRC_SAADI)
        )
    )

    private fun buildAnNas(): SurahMindMap = SurahMindMap(
        surahNumber = 114,
        arabicName = "الناس",
        englishName = "An-Nas",
        revelationType = "مكية",
        ayahCount = 6,
        juzNumber = 30,
        startPage = 604,
        objective = "الاعتصام برب الناس وملكهم وإلههم من شر الوسوسة الخفية في القلوب.",
        objectiveSource = SRC_SAADI,
        reviewStatus = MindMapReviewStatus.APPROVED,
        isDetailedSeed = true,
        axes = listOf(
            MindMapAxis(
                id = "nas_axis_1",
                title = "التوسل بصفات الربوبية والملك والألوهية",
                description = "إظهار عظمة من يستعيذ به العبد لدفع أخطر شر باطني.",
                category = MindMapThemeCategory.FAITH_CREED,
                tafsirSource = SRC_SAADI,
                subTopics = listOf(
                    MindMapSubTopic(
                        id = "nas_sub_1_1",
                        title = "التحصن من الوسواس الخناس",
                        category = MindMapThemeCategory.GUIDANCE,
                        passages = listOf(
                            MindMapPassage(
                                id = "nas_p_1",
                                title = "الحصن الإيماني للقلب",
                                startAyah = 1,
                                endAyah = 6,
                                category = MindMapThemeCategory.GUIDANCE,
                                tafsirSummary = "الاستعاذة بالله من شر الوسوسة التي تُلقى في الصدور، من شياطين الجن والإنس، فإنها تخنس عند ذكر الله.",
                                tafsirSource = SRC_IBN_KATHIR,
                                benefits = listOf("كثرة ذكر الله تدفع الوسواس", "الوعي بمصادر الفتنة القولية من الجن والإنس")
                            )
                        )
                    )
                )
            )
        ),
        relatedSurahs = listOf(
            RelatedSurahLink(113, "الفلق", "تتكاملان كالمعوذتين لتحصين ظاهر الإنسان وباطنه.", SRC_SAADI),
            RelatedSurahLink(1, "الفاتحة", "ختم المصحف بالاستعاذة بالرب كما افتُتح بالاستعانة به في الفاتحة.", SRC_IBN_KATHIR)
        )
    )
}
