package com.example.adhkar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AdhkarCatalogLoader {
    private val ASSET_FILES = listOf(
        "adhkar_hisn_part1.json",
        "adhkar_hisn_part2.json",
        "adhkar_hisn_part3.json",
        "adhkar_hisn_part4.json",
        "adhkar_hisn_part5.json"
    )

    private val KNOWN_SOURCE_KEYWORDS: List<Pair<String, List<String>>> = listOf(
        "القرآن الكريم" to listOf("سورة "),
        "البخاري" to listOf("البخاري", "الأدب المفرد"),
        "مسلم" to listOf("مسلم"),
        "أبو داود" to listOf("أبو داود", "أبي داود"),
        "الترمذي" to listOf("الترمذي"),
        "النسائي" to listOf("النسائي"),
        "ابن ماجه" to listOf("ابن ماجه"),
        "أحمد" to listOf("أحمد"),
        "مالك (الموطأ)" to listOf("مالك", "الموطأ"),
        "ابن السني" to listOf("ابن السني"),
        "الحاكم" to listOf("الحاكم"),
        "ابن حبان" to listOf("ابن حبان"),
        "ابن خزيمة" to listOf("ابن خزيمة"),
        "البيهقي" to listOf("البيهقي"),
        "الدارمي" to listOf("الدارمي"),
        "الدارقطني" to listOf("الدارقطني"),
        "الطبراني" to listOf("الطبراني"),
        "البغوي" to listOf("البغوي"),
        "أذكار النووي" to listOf("الأذكار للنووي"),
        "أصحاب السنن" to listOf("أهل السنن", "أصحاب السنن")
    )

    val CATEGORY_GROUPS: List<AdhkarCategoryGroup> = listOf(
        AdhkarCategoryGroup(
            id = "morning",
            title = "أذكار الصباح",
            subtitle = "أوراد الصباح مع ألفاظها الكاملة والعدد المأثور",
            iconKey = "wb_sunny",
            chapterNumbers = listOf(27)
        ),
        AdhkarCategoryGroup(
            id = "evening",
            title = "أذكار المساء",
            subtitle = "أوراد المساء مع الروايات الخاصة بالمساء من الحاشية",
            iconKey = "nights_stay",
            chapterNumbers = listOf(27)
        ),
        AdhkarCategoryGroup(
            id = "sleep",
            title = "أذكار النوم والرؤى",
            subtitle = "أذكار النوم والتقلب ليلاً والفزع وما يُفعل عند الرؤيا",
            iconKey = "bedtime",
            chapterNumbers = listOf(28, 29, 30, 31)
        ),
        AdhkarCategoryGroup(
            id = "waking",
            title = "أذكار الاستيقاظ",
            subtitle = "أذكار القيام من النوم وخواتيم سورة آل عمران كاملة",
            iconKey = "wb_twilight",
            chapterNumbers = listOf(1)
        ),
        AdhkarCategoryGroup(
            id = "prayer",
            title = "أذكار الصلاة والوتر",
            subtitle = "الاستفتاح والركوع والسجود والتشهد والقنوت والاستخارة",
            iconKey = "mosque",
            chapterNumbers = listOf(16, 17, 18, 19, 20, 21, 22, 23, 24, 26, 32)
        ),
        AdhkarCategoryGroup(
            id = "after_prayer",
            title = "أذكار بعد الصلاة",
            subtitle = "الأذكار عقب السلام من الفريضة وبعد الوتر",
            iconKey = "verified",
            chapterNumbers = listOf(25, 33)
        ),
        AdhkarCategoryGroup(
            id = "wudu",
            title = "أذكار الوضوء",
            subtitle = "الذكر قبل الوضوء وبعد الفراغ منه",
            iconKey = "water_drop",
            chapterNumbers = listOf(8, 9)
        ),
        AdhkarCategoryGroup(
            id = "adhan",
            title = "أذكار الأذان",
            subtitle = "متابعة المؤذن ودعاء الوسيلة والدعاء بين الأذان والإقامة",
            iconKey = "campaign",
            chapterNumbers = listOf(15)
        ),
        AdhkarCategoryGroup(
            id = "mosque",
            title = "أذكار المسجد",
            subtitle = "الذهاب إلى المسجد ودخوله والخروج منه",
            iconKey = "account_balance",
            chapterNumbers = listOf(12, 13, 14)
        ),
        AdhkarCategoryGroup(
            id = "home",
            title = "أذكار المنزل",
            subtitle = "دخول المنزل والخروج منه وآداب إقبال الليل",
            iconKey = "home",
            chapterNumbers = listOf(10, 11, 132)
        ),
        AdhkarCategoryGroup(
            id = "enter_exit",
            title = "الدخول والخروج",
            subtitle = "الخلاء والمنزل والمسجد والقرية والسوق",
            iconKey = "door_front",
            chapterNumbers = listOf(6, 7, 10, 11, 13, 14, 97, 98)
        ),
        AdhkarCategoryGroup(
            id = "clothing",
            title = "أذكار اللباس",
            subtitle = "لبس الثوب والثوب الجديد ووضعه والدعاء لصاحبه",
            iconKey = "checkroom",
            chapterNumbers = listOf(2, 3, 4, 5)
        ),
        AdhkarCategoryGroup(
            id = "food",
            title = "أذكار الطعام والشراب",
            subtitle = "قبل الطعام وبعده والضيف وباكورة الثمر",
            iconKey = "restaurant",
            chapterNumbers = listOf(69, 70, 71, 72, 73, 74, 76)
        ),
        AdhkarCategoryGroup(
            id = "fasting",
            title = "أذكار الصيام",
            subtitle = "إفطار الصائم ودعوته للطعام ومقابلة الإساءة",
            iconKey = "brightness_3",
            chapterNumbers = listOf(68, 73, 74, 75)
        ),
        AdhkarCategoryGroup(
            id = "travel",
            title = "أذكار السفر والركوب",
            subtitle = "الركوب والسفر والتوديع والنزول والرجوع من السفر",
            iconKey = "flight",
            chapterNumbers = listOf(95, 96, 97, 99, 100, 101, 102, 103, 104, 105)
        ),
        AdhkarCategoryGroup(
            id = "distress",
            title = "الكرب والهم والدين",
            subtitle = "أدعية الهم والحزن والكرب وقضاء الدين والخوف",
            iconKey = "healing",
            chapterNumbers = listOf(34, 35, 36, 37, 38, 39, 41, 43, 46)
        ),
        AdhkarCategoryGroup(
            id = "illness",
            title = "المرض وعيادة المريض",
            subtitle = "الدعاء للمريض وفضل عيادته وأدعية الاحتضار",
            iconKey = "medical_services",
            chapterNumbers = listOf(49, 50, 51)
        ),
        AdhkarCategoryGroup(
            id = "ruqyah",
            title = "الرقية والتحصين والأولاد",
            subtitle = "تعويذ الأولاد ورقية الوجع وخشية العين والمعوذات",
            iconKey = "shield",
            chapterNumbers = listOf(48, 124, 125, 128)
        ),
        AdhkarCategoryGroup(
            id = "protection",
            title = "أذكار الحفظ والتحصين",
            subtitle = "العصمة من الدجال والشرك والطيرة والفزع والشرور",
            iconKey = "verified_user",
            chapterNumbers = listOf(88, 92, 94, 126)
        ),
        AdhkarCategoryGroup(
            id = "satan_refuge",
            title = "الاستعاذة والوسوسة والغضب",
            subtitle = "طرد الشيطان ودفع الشك والوسوسة والغضب",
            iconKey = "security",
            chapterNumbers = listOf(40, 42, 45, 82, 128)
        ),
        AdhkarCategoryGroup(
            id = "funerals",
            title = "أدعية الجنائز والقبور",
            subtitle = "المحتضر والمصيبة والصلاة على الميت والدفن والقبور",
            iconKey = "local_florist",
            chapterNumbers = listOf(52, 53, 54, 55, 56, 57, 58, 59, 60)
        ),
        AdhkarCategoryGroup(
            id = "weather",
            title = "الجو والمطر والهلال",
            subtitle = "الريح والرعد والاستسقاء والمطر والاستصحاء والهلال",
            iconKey = "cloud",
            chapterNumbers = listOf(61, 62, 63, 64, 65, 66, 67)
        ),
        AdhkarCategoryGroup(
            id = "hajj",
            title = "أذكار الحج والعمرة",
            subtitle = "التلبية والطواف والصفا والمروة وعرفة والمشعر والجمار",
            iconKey = "explore",
            chapterNumbers = listOf(115, 116, 117, 118, 119, 120, 121)
        ),
        AdhkarCategoryGroup(
            id = "social_marriage",
            title = "المعاملات والنكاح والمولود",
            subtitle = "تهنئة المولود والزواج والعطاس والسلام وحسن الرد",
            iconKey = "groups",
            chapterNumbers = listOf(47, 77, 78, 79, 80, 81, 86, 87, 89, 90, 91, 93, 108, 109, 112, 113, 114)
        ),
        AdhkarCategoryGroup(
            id = "istighfar",
            title = "الاستغفار والتوبة",
            subtitle = "سيد الاستغفار وصيغ الاستغفار والتوبة والمجلس",
            iconKey = "autorenew",
            chapterNumbers = listOf(44, 84, 85, 129)
        ),
        AdhkarCategoryGroup(
            id = "tasbih",
            title = "التسبيح والتحميد والتهليل",
            subtitle = "الباقيات الصالحات وكيف كان النبي ﷺ يسبح",
            iconKey = "fingerprint",
            chapterNumbers = listOf(130, 131)
        ),
        AdhkarCategoryGroup(
            id = "salawat",
            title = "الصلاة على النبي ﷺ",
            subtitle = "فضل الصلاة على النبي ﷺ وألفاظها المأثورة",
            iconKey = "auto_awesome",
            chapterNumbers = listOf(23, 107)
        ),
        AdhkarCategoryGroup(
            id = "virtues_general",
            title = "فضل الذكر",
            subtitle = "الآيات والأحاديث الواردة في مقدمة حصن المسلم",
            iconKey = "menu_book",
            chapterNumbers = listOf(0)
        ),
        AdhkarCategoryGroup(
            id = "manners_general",
            title = "الآداب الجامعة",
            subtitle = "رؤية المبتلى والمجلس والأمر السار والذبح والآداب",
            iconKey = "spa",
            chapterNumbers = listOf(83, 84, 85, 106, 110, 111, 122, 123, 127, 132)
        )
    )

    @Volatile
    private var cachedCatalog: AdhkarCatalog? = null

    fun load(context: Context): AdhkarCatalog {
        cachedCatalog?.let { return it }
        synchronized(this) {
            cachedCatalog?.let { return it }
            val entries = mutableListOf<AdhkarEntry>()
            for (fileName in ASSET_FILES) {
                val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                entries.addAll(parseEntriesJson(raw))
            }
            val dedupedEntries = deduplicatePreservingOrder(entries)
            val chapters = buildChapters(dedupedEntries)
            val sourceCounts = linkedMapOf<String, Int>()
            dedupedEntries.forEach { entry ->
                entry.sourceTags.forEach { tag ->
                    sourceCounts[tag] = (sourceCounts[tag] ?: 0) + 1
                }
            }
            val orderedSourceTags = sourceCounts.entries
                .sortedByDescending { it.value }
                .map { it.key }

            val catalog = AdhkarCatalog(
                bookTitle = "حصن المسلم من أذكار الكتاب والسنة",
                author = "د. سعيد بن علي بن وهف القحطاني",
                editionInfo = "الطبعة الرابعة والثلاثون - رجب ١٤٢٧هـ",
                totalPages = 160,
                entries = dedupedEntries,
                chapters = chapters,
                groups = CATEGORY_GROUPS,
                availableSourceTags = orderedSourceTags
            )
            cachedCatalog = catalog
            return catalog
        }
    }

    internal fun parseEntriesJson(rawJson: String): List<AdhkarEntry> {
        val array = JSONArray(rawJson)
        val result = ArrayList<AdhkarEntry>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.getString("id")
            val itemNumber = if (obj.has("itemNumber") && !obj.isNull("itemNumber")) {
                obj.getInt("itemNumber")
            } else null
            val chapterNumber = obj.getInt("chapterNumber")
            val chapterTitle = obj.getString("chapterTitle")
            val groupId = obj.getString("groupId")
            val extraGroups = obj.optStringList("extraGroups")
            val title = obj.getString("title")
            val text = obj.getString("text")
            val pageNumber = obj.getInt("pageNumber")
            val takhrij = obj.optString("takhrij", "")
            val benefitNote = obj.optString("benefitNote", "")
            val variants = obj.optStringList("variants")
            val repeatCount = if (obj.has("repeatCount") && !obj.isNull("repeatCount")) {
                obj.getInt("repeatCount")
            } else null
            val repeatLabel = obj.optString("repeatLabel", "")
            val repeatParts = obj.optRepeatParts("repeatParts")
            val isQuranVerse = obj.optBoolean("isQuranVerse", false)
            val sourceTags = extractSourceTags(takhrij, isQuranVerse)

            result.add(
                AdhkarEntry(
                    id = id,
                    itemNumber = itemNumber,
                    chapterNumber = chapterNumber,
                    chapterTitle = chapterTitle,
                    groupId = groupId,
                    extraGroups = extraGroups,
                    title = title,
                    text = text,
                    sourceBook = "حصن المسلم",
                    pageNumber = pageNumber,
                    takhrij = takhrij,
                    benefitNote = benefitNote,
                    variants = variants,
                    repeatCount = repeatCount,
                    repeatLabel = repeatLabel,
                    repeatParts = repeatParts,
                    isQuranVerse = isQuranVerse,
                    sourceTags = sourceTags
                )
            )
        }
        return result
    }

    private fun extractSourceTags(takhrij: String, isQuranVerse: Boolean): List<String> {
        val tags = linkedSetOf("حصن المسلم")
        if (isQuranVerse) {
            tags.add("القرآن الكريم")
        }
        for ((label, keywords) in KNOWN_SOURCE_KEYWORDS) {
            if (keywords.any { takhrij.contains(it) }) {
                tags.add(label)
            }
        }
        return tags.toList()
    }

    private fun deduplicatePreservingOrder(entries: List<AdhkarEntry>): List<AdhkarEntry> {
        val byId = linkedMapOf<String, AdhkarEntry>()
        for (entry in entries) {
            if (!byId.containsKey(entry.id)) {
                byId[entry.id] = entry
            }
        }
        return byId.values.toList()
    }

    private fun buildChapters(entries: List<AdhkarEntry>): List<AdhkarChapter> {
        val grouped = entries.groupBy { it.chapterNumber }
        return grouped.keys.sorted().map { chapterNumber ->
            val items = grouped[chapterNumber].orEmpty()
            val first = items.first()
            AdhkarChapter(
                number = chapterNumber,
                title = first.chapterTitle,
                startPage = items.minOfOrNull { it.pageNumber } ?: first.pageNumber,
                groupId = first.groupId,
                entryCount = items.size
            )
        }
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val value = arr.optString(i, "")
            if (value.isNotBlank()) list.add(value)
        }
        return list
    }

    private fun JSONObject.optRepeatParts(key: String): List<AdhkarRepeatPart> {
        val arr = optJSONArray(key) ?: return emptyList()
        val list = ArrayList<AdhkarRepeatPart>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "part_$i")
            val label = obj.optString("label", "")
            val target = obj.optInt("targetCount", 0)
            if (target > 0) {
                list.add(AdhkarRepeatPart(id = id, label = label, targetCount = target))
            }
        }
        return list
    }
}
