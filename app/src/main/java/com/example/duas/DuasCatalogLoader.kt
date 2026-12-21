package com.example.duas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object DuasCatalogLoader {

    const val SOURCE_MUNAJJID = "munajjid_100"
    const val SOURCE_TUWAIJRI = "jamie_tuwaijri"
    const val SOURCE_JAWAMI = "jawami_nabi"

    private val ASSET_FILES = listOf(
        "duas_100_munajjid.json",
        "duas_jamie_tuwaijri_part1a.json",
        "duas_jamie_tuwaijri_part1b.json",
        "duas_jamie_tuwaijri_part2.json",
        "duas_jamie_tuwaijri_part3a.json",
        "duas_jamie_tuwaijri_part3b.json",
        "duas_jamie_tuwaijri_part4a.json",
        "duas_jamie_tuwaijri_part5a.json",
        "duas_jamie_tuwaijri_part5b.json",
        "duas_jamie_tuwaijri_part5c.json",
        "duas_jamie_tuwaijri_part6a.json",
        "duas_jamie_tuwaijri_part6b.json",
        "duas_jamie_tuwaijri_part7a.json",
        "duas_jamie_tuwaijri_part7b.json",
        "duas_jamie_tuwaijri_part7c.json",
        "duas_jamie_tuwaijri_part7d.json",
        "duas_jamie_tuwaijri_part8a.json",
        "duas_jamie_tuwaijri_part8b.json",
        "duas_jawami_nabi_part1.json",
        "duas_jawami_nabi_part2.json",
        "duas_jawami_nabi_part3.json",
        "duas_jawami_nabi_part3b.json",
        "duas_jawami_nabi_part4a.json",
        "duas_jawami_nabi_part4b.json",
        "duas_jawami_nabi_part5a.json",
        "duas_jawami_nabi_part5b.json",
        "duas_jawami_nabi_part6a.json",
        "duas_jawami_nabi_part6b.json",
        "duas_jawami_nabi_part7a.json",
        "duas_jawami_nabi_part7b.json",
        "duas_jawami_nabi_part7c.json",
        "duas_jawami_nabi_part7d.json"
    )

    private data class CategoryMeta(
        val id: String,
        val title: String,
        val subtitle: String,
        val iconKey: String
    )

    private val CATEGORY_META = listOf(
        CategoryMeta("prophetic_jamia", "جوامع الدعاء النبوي", "أدعية جامعة مأثورة عن النبي ﷺ", "auto_awesome"),
        CategoryMeta("quran", "أدعية قرآنية", "أدعية مختارة من كتاب الله عز وجل", "menu_book"),
        CategoryMeta("forgiveness_mercy", "المغفرة والرحمة", "طلب العفو والمغفرة وسعة الرحمة", "favorite"),
        CategoryMeta("istighfar", "الاستغفار والتوبة", "صيغ الاستغفار وطلب التوبة النصوح", "autorenew"),
        CategoryMeta("guidance_steadfastness", "الهداية والثبات", "الثبات على الدين وصلاح القلوب", "explore"),
        CategoryMeta("distress_grief", "الهم والحزن والكرب", "تفريج الكروب وزوال الهموم والغموم", "healing"),
        CategoryMeta("protection", "الحفظ والاستعاذة", "الاستعاذة من الشرور والفتن والمصائب", "shield"),
        CategoryMeta("rizq_blessing", "الرزق والبركة", "طلب الرزق الحلال وقضاء الدين والغنى", "spa"),
        CategoryMeta("healing_wellness", "الشفاء والعافية", "سؤال العافية في الدين والدنيا والبدن", "medical_services"),
        CategoryMeta("deen_dunya_akhirah", "صلاح الدين والدنيا والآخرة", "سؤال الخير في الدارين وصلاح الشأن", "mosque"),
        CategoryMeta("paradise_hell", "الجنة والنجاة من النار", "سؤال الفردوس الأعلى والاستعاذة من النار", "brightness_3"),
        CategoryMeta("good_ending", "حسن الخاتمة", "الثبات عند الموت والنجاة يوم الحساب", "verified"),
        CategoryMeta("tawassul_praise", "الثناء والتوسل", "افتتاح الدعاء بحمد الله وأسمائه الحسنى", "stars"),
        CategoryMeta("salawat", "الصلاة على النبي ﷺ", "صيغ الصلاة والسلام على نبينا محمد ﷺ", "verified_user"),
        CategoryMeta("knowledge", "العلم النافع", "سؤال العلم النافع والفهم والحكمة", "school"),
        CategoryMeta("prayer_sujud", "الصلاة والسجود", "أدعية تقال في الصلاة والسجود والقيام", "accessibility"),
        CategoryMeta("parents_family", "الوالدان والأهل", "الدعاء للوالدين والأهل والمسلمين", "groups"),
        CategoryMeta("marriage_offspring", "الزواج والذرية الصالحة", "صلاح الأزواج والأبناء وقرة الأعين", "home"),
        CategoryMeta("prophets", "أدعية الأنبياء", "مناجاة الأنبياء والمرسلين عليهم السلام", "auto_stories"),
        CategoryMeta("needs", "قضاء الحوائج", "سؤال الله تيسير الأمور وكشف الضر", "handshake"),
        CategoryMeta("closings", "خواتيم الدعاء", "صيغ الختم المأثورة للدعاء", "check_circle"),
        CategoryMeta("misc", "أدعية متنوعة", "أدعية جامعة في أبواب شتى من الخير", "local_florist")
    )

    private val BOOK_DESCRIPTIONS = mapOf(
        SOURCE_MUNAJJID to "مختارات من أصح الأدعية الواردة في القرآن الكريم والسنة النبوية الصحيحة مرتبة ومضبوطة بالشكل.",
        SOURCE_TUWAIJRI to "موسوعة مرتبة في ثمانية أبواب تشمل المقدمات والثناء والصلاة على النبي ﷺ وأدعية الكتاب والسنة والخواتيم.",
        SOURCE_JAWAMI to "خمسون بطاقة مختارة من جوامع دعاء النبي ﷺ مع ذكر الراوي والمصدر والتخريج."
    )

    fun load(context: Context): DuasCatalog {
        val entries = ArrayList<DuaEntry>(300)
        val bookMeta = LinkedHashMap<String, Triple<String, String, String>>()
        val bookCounts = LinkedHashMap<String, Int>()
        val categoryCounts = LinkedHashMap<String, Int>()

        for (fileName in ASSET_FILES) {
            val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(raw)
            val sourceId = root.getString("sourceId")
            val bookTitle = root.optString("bookTitle", "")
            val author = root.optString("author", "")
            val edition = root.optString("edition", "")

            if (!bookMeta.containsKey(sourceId)) {
                bookMeta[sourceId] = Triple(bookTitle, author, edition)
            }

            val items = root.getJSONArray("items")
            for (i in 0 until items.length()) {
                val obj = items.getJSONObject(i)
                val cats = parseStringArray(obj.optJSONArray("categories"))
                val entry = DuaEntry(
                    id = obj.getString("id"),
                    sourceId = sourceId,
                    bookTitle = bookTitle,
                    author = author,
                    order = obj.optInt("order", i + 1),
                    originalNumber = obj.optString("originalNumber", ""),
                    title = obj.optString("title", ""),
                    text = obj.optString("text", ""),
                    sourceSection = obj.optString("sourceSection", ""),
                    narrator = obj.optString("narrator", ""),
                    sourceCitation = obj.optString("sourceCitation", ""),
                    pageNumber = obj.optInt("pageNumber", 0),
                    isQuranVerse = obj.optBoolean("isQuranVerse", false),
                    categories = cats,
                    explanationNote = obj.optString("explanationNote", ""),
                    reviewNote = obj.optString("reviewNote", "")
                )
                entries.add(entry)
                bookCounts[sourceId] = (bookCounts[sourceId] ?: 0) + 1
                cats.forEach { catId ->
                    categoryCounts[catId] = (categoryCounts[catId] ?: 0) + 1
                }
            }
        }

        val sortedEntries = entries.sortedWith(
            compareBy<DuaEntry>(
                {
                    when (it.sourceId) {
                        SOURCE_MUNAJJID -> 0
                        SOURCE_TUWAIJRI -> 1
                        SOURCE_JAWAMI -> 2
                        else -> 3
                    }
                },
                { it.order }
            )
        )

        val books = bookMeta.entries.map { (sourceId, meta) ->
            DuaBook(
                sourceId = sourceId,
                title = meta.first,
                author = meta.second,
                edition = meta.third,
                description = BOOK_DESCRIPTIONS[sourceId].orEmpty(),
                entryCount = bookCounts[sourceId] ?: 0
            )
        }

        val knownIds = CATEGORY_META.map { it.id }.toSet()
        val categories = buildList {
            CATEGORY_META.forEach { meta ->
                val count = categoryCounts[meta.id] ?: 0
                if (count > 0) {
                    add(
                        DuaCategory(
                            id = meta.id,
                            title = meta.title,
                            subtitle = meta.subtitle,
                            iconKey = meta.iconKey,
                            entryCount = count
                        )
                    )
                }
            }
            categoryCounts.keys.filter { it !in knownIds }.sorted().forEach { extraId ->
                val count = categoryCounts[extraId] ?: 0
                if (count > 0) {
                    add(
                        DuaCategory(
                            id = extraId,
                            title = extraId,
                            subtitle = "",
                            iconKey = "local_florist",
                            entryCount = count
                        )
                    )
                }
            }
        }

        return DuasCatalog(
            books = books,
            categories = categories,
            entries = sortedEntries
        )
    }

    fun categoryTitle(categoryId: String): String =
        CATEGORY_META.firstOrNull { it.id == categoryId }?.title ?: categoryId

    private fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null || arr.length() == 0) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i, "").trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
