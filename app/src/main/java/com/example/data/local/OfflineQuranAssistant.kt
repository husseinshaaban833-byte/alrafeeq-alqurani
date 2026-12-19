package com.example.data.local

import com.example.data.firebase.HifzQuizQuestion
import com.example.data.firebase.HifzQuizResponse
import com.example.data.firebase.SemanticVerseResponse
import com.example.data.firebase.SemanticVerseSuggestion
import com.example.data.local.db.CachedAyahEntity
import com.example.data.local.db.QuranLocalDao
import com.example.data.model.Ayah
import com.example.util.ArabicTextUtils

/**
 * Provides genuine offline Quranic thematic search, Tafsir-based Tadabbur,
 * and verse-grounded Hifz quizzes from Room SQLite + [OfflineQuranData] + [QuranCatalog]
 * whenever cloud AI is unavailable (offline mode or builds without Firebase config).
 */
object OfflineQuranAssistant {

    private data class ThematicVerseEntry(
        val ayah: Ayah,
        val keywords: List<String>,
        val practicalAction: String
    )

    private val thematicEntries: List<ThematicVerseEntry> by lazy {
        listOf(
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 1780,
                    surahNumber = 13,
                    surahName = "الرعد",
                    numberInSurah = 28,
                    page = 252,
                    juz = 13,
                    textUthmani = "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                    tafsirMuyassar = "الذين آمنوا بالله ورسوله تسكن قلوبهم وتستأنس بذكر الله وتلاوة كتابه؛ فبذكر الله وحده تزول الوحشة والقلق وتحل السكينة والطمأنينة في القلوب.",
                    translationEn = "Those who have believed and whose hearts are assured by the remembrance of Allah.",
                    wordMeaning = "تَطْمَئِنُّ: تسكن وتستقر وتزول عنها الحيرة والقلق."
                ),
                keywords = listOf("قلق", "توتر", "سكينة", "طمانينة", "حزن", "خوف", "ضيق", "قلب", "ذكر", "هم", "راحة"),
                practicalAction = "خصّص ٥ دقائق الآن لذكر الله والاستغفار وتلاوة ما تيسر من القرآن بقلب حاضر."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 293,
                    surahNumber = 2,
                    surahName = "البقرة",
                    numberInSurah = 286,
                    page = 49,
                    juz = 3,
                    textUthmani = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا",
                    tafsirMuyassar = "من رحمة الله بعباده أنه لا يكلّف نفساً إلا ما تطيقه وتستطيعه، فإذا اشتدت عليك الأمور فاعلم أن الله يعلم طاقتك ويعينك على حملها.",
                    translationEn = "Allah does not charge a soul except [with that within] its capacity.",
                    wordMeaning = "وُسْعَهَا: طاقتها وقدرتها دون مشقة خارجة عن المعتاد."
                ),
                keywords = listOf("قلق", "توتر", "ضغط", "تعب", "طاقة", "سكينة", "طمانينة", "صبر", "دعاء", "عجز"),
                practicalAction = "ردّد دعاء ختام سورة البقرة وتوكّل على الله في حدود استطاعتك اليومية دون إرهاق لنفسك."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 6095,
                    surahNumber = 94,
                    surahName = "الشرح",
                    numberInSurah = 5,
                    page = 596,
                    juz = 30,
                    textUthmani = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
                    tafsirMuyassar = "إن مع الضيق والشدة فرجاً وسعة وتيسيراً من الله؛ فالفرج مصاحب للشدة وليس بعيداً عنها.",
                    translationEn = "For indeed, with hardship [will be] ease.",
                    wordMeaning = "الْعُسْرِ: الضيق والشدة؛ والْيُسْرِ: السعة والفرج."
                ),
                keywords = listOf("صبر", "فرج", "شدة", "عسر", "يسر", "قلق", "توتر", "حزن", "ضيق", "امل"),
                practicalAction = "استحضر حسن الظن بالله عند كل عقبة، وابحث عن اليسر واللطف الخفي في يومك."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 160,
                    surahNumber = 2,
                    surahName = "البقرة",
                    numberInSurah = 153,
                    page = 23,
                    juz = 2,
                    textUthmani = "يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
                    tafsirMuyassar = "استعينوا على أموركم كلها بالصبر الجميل وبالصلاة بخشوع، فإن الله مع الصابرين بالعون والتأييد والتثبيت.",
                    translationEn = "O you who have believed, seek help through patience and prayer. Indeed, Allah is with the patient.",
                    wordMeaning = "اسْتَعِينُوا: اطلبوا العون والقوة بالصبر والصلاة."
                ),
                keywords = listOf("صبر", "فرج", "شدة", "صلاة", "حزن", "ثبات", "عون", "ابتلاء"),
                practicalAction = "قم وتوضأ وصلِّ ركعتين بخشوع بنية تفريج الهم وطلب العون من الله."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 5220,
                    surahNumber = 65,
                    surahName = "الطلاق",
                    numberInSurah = 3,
                    page = 558,
                    juz = 28,
                    textUthmani = "وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ ۚ وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ ۚ قَدْ جَعَلَ اللَّهُ لِكُلِّ شَيْءٍ قَدْرًا",
                    tafsirMuyassar = "من اتقى الله وتوكل عليه بصدق يسوق الله إليه الرزق من طرق لا تخطر بباله، ويكفيه ما أهمّه في دينه ودنياه.",
                    translationEn = "And will provide for him from where he does not expect. And whoever relies upon Allah - then He is sufficient for him.",
                    wordMeaning = "حَسْبُهُ: كافيه ومغنيه عن كل أحد."
                ),
                keywords = listOf("رزق", "توكل", "بركة", "ضيق", "مال", "عمل", "كفاية", "تقوى", "قلق"),
                practicalAction = "أدِّ أسبابك بإتقان اليوم وفوّض النتائج لله بيقين أن الله هو الرزاق ذو القوة المتين."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 1757,
                    surahNumber = 14,
                    surahName = "إبراهيم",
                    numberInSurah = 7,
                    page = 256,
                    juz = 13,
                    textUthmani = "وَإِذْ تَأَذَّنَ رَبُّكُمْ لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ ۖ وَلَئِن كَفَرْتُمْ إِنَّ عَذَابِي لَشَدِيدٌ",
                    tafsirMuyassar = "وعد الله الصادق أنه كلما شكر العباد نعمه بالقلب واللسان والعمل زادهم من فضله وبركته.",
                    translationEn = "If you are grateful, I will surely increase you [in favor].",
                    wordMeaning = "تَأَذَّنَ: أعلم إعلاماً مؤكداً قاطعاً."
                ),
                keywords = listOf("شكر", "حمد", "نعمة", "بركة", "رزق", "زيادة", "فضل"),
                practicalAction = "عدّد ثلاث نعم ظاهرة في يومك الآن واحمد الله عليها بقلبك ولسانك."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 2,
                    surahNumber = 1,
                    surahName = "الفاتحة",
                    numberInSurah = 2,
                    page = 1,
                    juz = 1,
                    textUthmani = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    tafsirMuyassar = "الثناء الكامل على الله بصفاته الحسنى ونعمه الظاهرة والباطنة، فهو مالك جميع المخلوقات ومربيها بنعمه.",
                    translationEn = "[All] praise is [due] to Allah, Lord of the worlds.",
                    wordMeaning = "الْعَالَمِينَ: كل ما سوى الله من الخلق."
                ),
                keywords = listOf("حمد", "شكر", "نعم", "ثناء", "فضل"),
                practicalAction = "اجعل الحمد مفتاح صباحك ومسائك وعند كل خبر تسمعه."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 6,
                    surahNumber = 1,
                    surahName = "الفاتحة",
                    numberInSurah = 6,
                    page = 1,
                    juz = 1,
                    textUthmani = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    tafsirMuyassar = "دُلَّنا وأرشدنا وثبتنا على الطريق الواضح المستقيم الموصل إلى مرضاتك وجنتك.",
                    translationEn = "Guide us to the straight path.",
                    wordMeaning = "الصِّرَاطَ الْمُسْتَقِيمَ: الطريق القويم الواضح الذي لا اعوجاج فيه."
                ),
                keywords = listOf("هداية", "ثبات", "صلاح", "قلب", "توفيق", "صراط", "طريق", "حق"),
                practicalAction = "استحضر معنى هذه الآية في كل ركعة من صلاتك واسأل الله الهداية في قراراتك."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 2150,
                    surahNumber = 18,
                    surahName = "الكهف",
                    numberInSurah = 10,
                    page = 294,
                    juz = 15,
                    textUthmani = "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
                    tafsirMuyassar = "دعاء مبارك لطلب الرحمة الخاصة من الله والتوفيق إلى الرشد والصواب في كل أمر.",
                    translationEn = "Our Lord, grant us from Yourself mercy and prepare for us from our affair right guidance.",
                    wordMeaning = "رَشَدًا: هداية وصواباً ومخرجاً إلى الحق."
                ),
                keywords = listOf("هداية", "رشد", "رحمة", "ثبات", "دعاء", "فتن", "حيرة", "قرار"),
                practicalAction = "ادعُ بهذا الدعاء النبوي القرآني قبل الشروع في أي خطوة أو قرار مهم."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 2052,
                    surahNumber = 17,
                    surahName = "الإسراء",
                    numberInSurah = 23,
                    page = 284,
                    juz = 15,
                    textUthmani = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا ۚ إِمَّا يَبْلُغَنَّ عِندَكَ الْكِبَرَ أَحَدُهُمَا أَوْ كِلَاهُمَا فَلَا تَقُل لَّهُمَا أُفٍّ وَلَا تَنْهَرْهُمَا وَقُل لَّهُمَا قَوْلًا كَرِيمًا",
                    tafsirMuyassar = "قرن الله الأمر بعبادته بالإحسان إلى الوالدين ولين القول لهما واللطف في معاملتهما لا سيما عند الكبر.",
                    translationEn = "And your Lord has decreed that you not worship except Him, and to parents, good treatment.",
                    wordMeaning = "قَوْلًا كَرِيمًا: كلاماً ليناً لطيفاً مفعماً بالتوقير."
                ),
                keywords = listOf("والدين", "بر", "ام", "اب", "احسان", "عائلة", "اسرة"),
                practicalAction = "بادر الآن بالتواصل مع والديك أو الدعاء لهما بكلمة طيبة تُدخل السرور على قلبيهما."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 193,
                    surahNumber = 2,
                    surahName = "البقرة",
                    numberInSurah = 186,
                    page = 28,
                    juz = 2,
                    textUthmani = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ ۖ فَلْيَسْتَجِيبُوا لِي وَلْيُؤْمِنُوا بِي لَعَلَّهُمْ يَرْشُدُونَ",
                    tafsirMuyassar = "الله قريب من عباده يسمع دعاءهم ويجيب رجاءهم متى دعوه بإخلاص وتضرع.",
                    translationEn = "And when My servants ask you concerning Me - indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.",
                    wordMeaning = "قَرِيبٌ: قريب بعلمه وإجابته ونصرته لعباده."
                ),
                keywords = listOf("دعاء", "قريب", "اجابة", "تضرع", "حاجة", "قلق", "حزن", "مغفرة"),
                practicalAction = "ارفع يديك بدعاء صادق في لحظة خلوة مع يقينك بقرب الله وإجابته."
            ),
            ThematicVerseEntry(
                ayah = Ayah(
                    globalNumber = 4111,
                    surahNumber = 39,
                    surahName = "الزمر",
                    numberInSurah = 53,
                    page = 464,
                    juz = 24,
                    textUthmani = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ",
                    tafsirMuyassar = "أرجى آية في كتاب الله للتائبين: لا تيأسوا من رحمة الله مهما عظمت الذنوب، فالله يغفرها جميعاً لمن تاب وأناب.",
                    translationEn = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins.'",
                    wordMeaning = "لَا تَقْنَطُوا: لا تيأسوا من رحمة الله ومغفرته."
                ),
                keywords = listOf("توبة", "مغفرة", "ذنب", "رحمة", "امل", "استغفار", "حزن"),
                practicalAction = "جدّد التوبة الصادقة الآن واستغفر الله بقلب مطمئن بسعة رحمته."
            )
        )
    }

    private val synonymExpansions: Map<String, List<String>> = mapOf(
        "قلق" to listOf("توتر", "سكينة", "طمانينة", "خوف", "حزن", "ذكر", "ضيق", "عسر"),
        "توتر" to listOf("قلق", "سكينة", "طمانينة", "قلب", "ذكر", "عسر", "يسر"),
        "حزن" to listOf("فرج", "صبر", "رحمة", "سكينة", "دعاء", "عسر", "يسر"),
        "صبر" to listOf("فرج", "شدة", "عسر", "يسر", "صلاة", "ثبات"),
        "رزق" to listOf("توكل", "بركة", "شكر", "ضيق", "كفاية", "مخرج"),
        "شكر" to listOf("حمد", "نعمة", "فضل", "بركة", "زيادة"),
        "هداية" to listOf("صراط", "رشد", "ثبات", "صلاح", "قلب"),
        "والدين" to listOf("بر", "ام", "اب", "احسان"),
        "توبة" to listOf("مغفرة", "رحمة", "استغفار", "ذنب", "دعاء")
    )

    suspend fun searchSemanticOffline(
        query: String,
        localDao: QuranLocalDao?
    ): SemanticVerseResponse {
        val normQuery = ArabicTextUtils.normalizeForSearch(query)
        val rawTokens = normQuery.split(Regex("\\s+")).filter { it.length >= 2 }
        val expandedTokens = buildSet {
            addAll(rawTokens)
            rawTokens.forEach { token ->
                synonymExpansions[token]?.let { addAll(it) }
                synonymExpansions.forEach { (key, values) ->
                    if (token.contains(key) || key.contains(token) || values.any { token.contains(it) }) {
                        add(key)
                        addAll(values)
                    }
                }
            }
        }

        val scored = mutableListOf<Pair<Int, SemanticVerseSuggestion>>()
        val seenKeys = HashSet<String>()

        // 1. Score curated thematic entries
        thematicEntries.forEach { entry ->
            var score = 0
            val ayahNorm = ArabicTextUtils.normalizeForSearch(entry.ayah.textUthmani)
            val tafsirNorm = ArabicTextUtils.normalizeForSearch(entry.ayah.tafsirMuyassar)
            expandedTokens.forEach { tok ->
                if (entry.keywords.any { it.contains(tok) || tok.contains(it) }) score += 12
                if (ayahNorm.contains(tok)) score += 8
                if (tafsirNorm.contains(tok)) score += 6
            }
            if (score > 0) {
                val key = "${entry.ayah.surahNumber}_${entry.ayah.numberInSurah}"
                if (seenKeys.add(key)) {
                    scored.add(
                        score to SemanticVerseSuggestion(
                            surahNumber = entry.ayah.surahNumber,
                            surahName = entry.ayah.surahName,
                            ayahNumber = entry.ayah.numberInSurah,
                            ayahText = entry.ayah.textUthmani,
                            reflection = entry.ayah.tafsirMuyassar,
                            practicalAction = entry.practicalAction
                        )
                    )
                }
            }
        }

        // 2. Score cached Room Ayahs + OfflineQuranData
        val cachedPool: List<Ayah> = try {
            localDao?.getAllCachedAyahs().orEmpty().map { it.toAyah() } + OfflineQuranData.getAllOfflineAyahs()
        } catch (_: Exception) {
            OfflineQuranData.getAllOfflineAyahs()
        }

        cachedPool.forEach { ayah ->
            val key = "${ayah.surahNumber}_${ayah.numberInSurah}"
            if (seenKeys.contains(key)) return@forEach
            var score = 0
            val ayahNorm = ArabicTextUtils.normalizeForSearch(ayah.textUthmani)
            val tafsirNorm = ArabicTextUtils.normalizeForSearch(ayah.tafsirMuyassar)
            val surahThemeNorm = ArabicTextUtils.normalizeForSearch(
                QuranCatalog.getSurah(ayah.surahNumber).themeSummary
            )
            expandedTokens.forEach { tok ->
                if (ayahNorm.contains(tok)) score += 10
                if (tafsirNorm.contains(tok)) score += 7
                if (surahThemeNorm.contains(tok)) score += 4
            }
            if (score > 0 && seenKeys.add(key)) {
                scored.add(
                    score to SemanticVerseSuggestion(
                        surahNumber = ayah.surahNumber,
                        surahName = ayah.surahName,
                        ayahNumber = ayah.numberInSurah,
                        ayahText = ayah.textUthmani,
                        reflection = ayah.tafsirMuyassar.ifBlank {
                            "محور سورة ${ayah.surahName}: ${QuranCatalog.getSurah(ayah.surahNumber).themeSummary}"
                        },
                        practicalAction = ayah.wordMeaning.ifBlank {
                            "تأمّل معنى الآية الكريمة وطبّق هدايتها في يومك."
                        }
                    )
                )
            }
        }

        val topVerses = if (scored.isNotEmpty()) {
            scored.sortedByDescending { it.first }.take(3).map { it.second }
        } else {
            thematicEntries.take(3).map { entry ->
                SemanticVerseSuggestion(
                    surahNumber = entry.ayah.surahNumber,
                    surahName = entry.ayah.surahName,
                    ayahNumber = entry.ayah.numberInSurah,
                    ayahText = entry.ayah.textUthmani,
                    reflection = entry.ayah.tafsirMuyassar,
                    practicalAction = entry.practicalAction
                )
            }
        }

        return SemanticVerseResponse(
            guidanceSummary = "نتائج من الفهرس الموضوعي المحلي والتفسير الميسر (العمل أوفلاين بدون إنترنت)",
            verses = topVerses
        )
    }

    fun buildOfflineTadabbur(ayah: Ayah): String {
        val surahInfo = QuranCatalog.getSurah(ayah.surahNumber)
        return buildString {
            appendLine("١. التفسير الميسر والهداية:")
            appendLine(
                ayah.tafsirMuyassar.ifBlank {
                    "آية كريمة من سورة ${ayah.surahName} تدعو إلى التأمل والعمل بهدي القرآن الكريم."
                }
            )
            appendLine()
            appendLine("٢. السياق والمحور الموضوعي للسورة:")
            appendLine("سورة ${surahInfo.arabicName} (${surahInfo.revelationType}): ${surahInfo.themeSummary}.")
            if (ayah.wordMeaning.isNotBlank()) {
                appendLine()
                appendLine("٣. معاني الكلمات واللطائف اللغوية:")
                appendLine(ayah.wordMeaning)
            }
            if (ayah.translationEn.isNotBlank()) {
                appendLine()
                appendLine("٤. الترجمة المعتمدة:")
                appendLine(ayah.translationEn)
            }
        }.trim()
    }

    suspend fun buildOfflineHifzQuiz(
        surahName: String,
        surahNumber: Int,
        localDao: QuranLocalDao?
    ): HifzQuizResponse? {
        val fromRoom = try {
            localDao?.getSurahAyahs(surahNumber).orEmpty()
                .map { it.toAyah() }
                .sortedBy { it.numberInSurah }
        } catch (_: Exception) {
            emptyList()
        }
        val bundled = OfflineQuranData.getOfflineSurahAyahs(surahNumber)
        val surahAyahs = if (fromRoom.size >= bundled.size && fromRoom.size >= 2) {
            fromRoom
        } else {
            bundled
        }
        if (surahAyahs.size < 2) return null

        val surahInfo = QuranCatalog.getSurah(surahNumber)
        val fallbackDistractors = OfflineQuranData.getAllOfflineAyahs()
            .filter { it.surahNumber != surahNumber }
            .map { it.textUthmani }

        val questions = mutableListOf<HifzQuizQuestion>()

        // Question 1: Next Ayah in sequence (prefer consecutive verse pairs)
        val consecutiveIndices = (0 until surahAyahs.lastIndex).filter { idx ->
            surahAyahs[idx + 1].numberInSurah == surahAyahs[idx].numberInSurah + 1
        }
        val anchorIdx = if (consecutiveIndices.isNotEmpty()) consecutiveIndices.random() else 0
        if (surahAyahs.size >= 2) {
            val anchor = surahAyahs[anchorIdx]
            val next = surahAyahs[anchorIdx + 1]
            val pool = (surahAyahs.filter { it.numberInSurah != next.numberInSurah && it.numberInSurah != anchor.numberInSurah }
                .shuffled()
                .map { it.textUthmani } + fallbackDistractors.shuffled())
                .filter { it != next.textUthmani }
                .distinct()
                .take(3)
            if (pool.size >= 2) {
                val options = (listOf(next.textUthmani) + pool).shuffled()
                questions.add(
                    HifzQuizQuestion(
                        questionType = "الآية التالية",
                        prompt = "ما الآية التي تلي قوله تعالى: ﴿${anchor.textUthmani}﴾؟",
                        options = options,
                        correctIndex = options.indexOf(next.textUthmani).coerceAtLeast(0),
                        explanation = "هذه الآية رقم ${ArabicTextUtils.toArabicDigits(next.numberInSurah)} من سورة $surahName: ${next.tafsirMuyassar}"
                    )
                )
            }
        }

        // Question 2: Ayah completion from another verse in the Surah
        val whitespaceSplit = Regex("\\s+")
        val completionTarget = surahAyahs
            .filter { it.textUthmani.trim().split(whitespaceSplit).size >= 4 }
            .ifEmpty { surahAyahs.filter { it.textUthmani.trim().split(whitespaceSplit).size >= 3 } }
            .randomOrNull()
        if (completionTarget != null) {
            val words = completionTarget.textUthmani.trim().split(whitespaceSplit)
            val splitPoint = (words.size / 2).coerceIn(1, (words.size - 1).coerceAtLeast(1))
            val prefix = words.take(splitPoint).joinToString(" ")
            val suffix = words.drop(splitPoint).joinToString(" ")
            val otherSuffixes = (surahAyahs + OfflineQuranData.getAllOfflineAyahs().shuffled())
                .filter { it.globalNumber != completionTarget.globalNumber }
                .mapNotNull { candidate ->
                    val w = candidate.textUthmani.trim().split(whitespaceSplit)
                    if (w.size >= 3) w.drop(w.size / 2).joinToString(" ") else null
                }
                .filter { it != suffix }
                .distinct()
                .take(3)
            if (otherSuffixes.size >= 2) {
                val options = (listOf(suffix) + otherSuffixes).shuffled()
                questions.add(
                    HifzQuizQuestion(
                        questionType = "إكمال الآية",
                        prompt = "أكمل قوله تعالى في سورة $surahName: ﴿$prefix ...﴾",
                        options = options,
                        correctIndex = options.indexOf(suffix).coerceAtLeast(0),
                        explanation = "الآية الكاملة (${ArabicTextUtils.toArabicDigits(completionTarget.numberInSurah)}): ﴿${completionTarget.textUthmani}﴾"
                    )
                )
            }
        }

        // Question 3: Verse number identification (within valid surah ayah bounds)
        val numberedTarget = surahAyahs.random()
        val correctNum = numberedTarget.numberInSurah
        val correctLabel = "الآية ${ArabicTextUtils.toArabicDigits(correctNum)}"
        val maxAyah = surahInfo.ayahCount.coerceAtLeast(4)
        val distractorNums = (1..maxAyah)
            .filter { it != correctNum }
            .sortedBy { kotlin.math.abs(it - correctNum) }
            .take(5)
            .shuffled()
            .take(3)
        val candidateNums = (listOf(correctNum) + distractorNums)
            .distinct()
            .map { "الآية ${ArabicTextUtils.toArabicDigits(it)}" }

        if (candidateNums.size >= 3) {
            val options = candidateNums.shuffled()
            questions.add(
                HifzQuizQuestion(
                    questionType = "تحديد رقم الآية",
                    prompt = "ما رقم هذه الآية في سورة $surahName: ﴿${numberedTarget.textUthmani}﴾؟",
                    options = options,
                    correctIndex = options.indexOf(correctLabel).coerceAtLeast(0),
                    explanation = "تقع في سورة $surahName بالرقم ${ArabicTextUtils.toArabicDigits(correctNum)}."
                )
            )
        }

        if (questions.isEmpty()) return null
        return HifzQuizResponse(surahName = surahName, questions = questions)
    }

    private fun CachedAyahEntity.toAyah(): Ayah = Ayah(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        page = page,
        juz = juz,
        textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(surahNumber, numberInSurah, textUthmani),
        tafsirMuyassar = tafsirMuyassar,
        translationEn = translationEn,
        wordMeaning = wordMeaning
    )
}
