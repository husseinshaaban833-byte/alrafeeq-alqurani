package com.example.muezzin

import com.example.util.ArabicTextUtils

object MuezzinCitiesCatalog {

    val allCities: List<MuezzinCityEntry> = listOf(
        // مصر
        MuezzinCityEntry("القاهرة", "القاهرة الكبرى", "مصر", "cairo qahira", 30.0444, 31.2357, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الجيزة", "الجيزة", "مصر", "giza", 30.0131, 31.2089, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الإسكندرية", "الإسكندرية", "مصر", "alexandria iskandariya", 31.2001, 29.9187, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("المنصورة", "الدقهلية", "مصر", "mansoura dakahlia", 31.0409, 31.3785, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("طنطا", "الغربية", "مصر", "tanta gharbia", 30.7865, 31.0004, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الزقازيق", "الشرقية", "مصر", "zagazig sharqia", 30.5877, 31.5020, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("بورسعيد", "بورسعيد", "مصر", "port said", 31.2653, 32.3019, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الإسماعيلية", "الإسماعيلية", "مصر", "ismailia", 30.5965, 32.2715, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("السويس", "السويس", "مصر", "suez", 29.9668, 32.5498, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("المنيا", "المنيا", "مصر", "minya", 28.1099, 30.7503, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("أسيوط", "أسيوط", "مصر", "asyut assiut", 27.1809, 31.1837, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("سوهاج", "سوهاج", "مصر", "sohag", 26.5569, 31.6948, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الأقصر", "الأقصر", "مصر", "luxor", 25.6872, 32.6396, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("أسوان", "أسوان", "مصر", "aswan", 24.0889, 32.8998, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("الغردقة", "البحر الأحمر", "مصر", "hurghada red sea", 27.2579, 33.8116, 2.0, "Africa/Cairo"),
        MuezzinCityEntry("شرم الشيخ", "جنوب سيناء", "مصر", "sharm el sheikh sinai", 27.9158, 34.3299, 2.0, "Africa/Cairo"),

        // السعودية
        MuezzinCityEntry("مكة المكرمة", "منطقة مكة المكرمة", "السعودية", "makkah mecca", 21.4225, 39.8262, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("جدة", "منطقة مكة المكرمة", "السعودية", "jeddah", 21.4858, 39.1925, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("الطائف", "منطقة مكة المكرمة", "السعودية", "taif", 21.2703, 40.4158, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("المدينة المنورة", "منطقة المدينة المنورة", "السعودية", "madinah medina", 24.4672, 39.6111, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("ينبع", "منطقة المدينة المنورة", "السعودية", "yanbu", 24.0895, 38.0618, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("الرياض", "منطقة الرياض", "السعودية", "riyadh", 24.7136, 46.6753, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("الدمام", "المنطقة الشرقية", "السعودية", "dammam", 26.4207, 50.0888, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("الخبر", "المنطقة الشرقية", "السعودية", "khobar", 26.2172, 50.1971, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("أبها", "منطقة عسير", "السعودية", "abha asir", 18.2164, 42.5053, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("تبوك", "منطقة تبوك", "السعودية", "tabuk", 28.3838, 36.5550, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("بريدة", "منطقة القصيم", "السعودية", "buraidah qassim", 26.3260, 43.9750, 3.0, "Asia/Riyadh"),
        MuezzinCityEntry("حائل", "منطقة حائل", "السعودية", "hail", 27.5114, 41.7208, 3.0, "Asia/Riyadh"),

        // الإمارات
        MuezzinCityEntry("أبوظبي", "إمارة أبوظبي", "الإمارات", "abu dhabi", 24.4539, 54.3773, 4.0, "Asia/Dubai"),
        MuezzinCityEntry("العين", "إمارة أبوظبي", "الإمارات", "al ain", 24.2075, 55.7447, 4.0, "Asia/Dubai"),
        MuezzinCityEntry("دبي", "إمارة دبي", "الإمارات", "dubai", 25.2048, 55.2708, 4.0, "Asia/Dubai"),
        MuezzinCityEntry("الشارقة", "إمارة الشارقة", "الإمارات", "sharjah", 25.3463, 55.4209, 4.0, "Asia/Dubai"),
        MuezzinCityEntry("عجمان", "إمارة عجمان", "الإمارات", "ajman", 25.4052, 55.5136, 4.0, "Asia/Dubai"),

        // الخليج
        MuezzinCityEntry("الدوحة", "الدوحة", "قطر", "doha qatar", 25.2854, 51.5310, 3.0, "Asia/Qatar"),
        MuezzinCityEntry("الوكرة", "الوكرة", "قطر", "al wakrah", 25.1715, 51.6034, 3.0, "Asia/Qatar"),
        MuezzinCityEntry("مدينة الكويت", "العاصمة", "الكويت", "kuwait city", 29.3759, 47.9774, 3.0, "Asia/Kuwait"),
        MuezzinCityEntry("حولي", "حولي", "الكويت", "hawalli", 29.3328, 48.0286, 3.0, "Asia/Kuwait"),
        MuezzinCityEntry("المنامة", "العاصمة", "البحرين", "manama bahrain", 26.2285, 50.5860, 3.0, "Asia/Bahrain"),
        MuezzinCityEntry("مسقط", "مسقط", "عُمان", "muscat oman", 23.5880, 58.3829, 4.0, "Asia/Muscat"),
        MuezzinCityEntry("صلالة", "ظفار", "عُمان", "salalah dhofar", 17.0151, 54.0924, 4.0, "Asia/Muscat"),
        MuezzinCityEntry("صنعاء", "أمانة العاصمة", "اليمن", "sanaa yemen", 15.3694, 44.1910, 3.0, "Asia/Aden"),
        MuezzinCityEntry("عدن", "عدن", "اليمن", "aden yemen", 12.7855, 45.0187, 3.0, "Asia/Aden"),

        // بلاد الشام والعراق
        MuezzinCityEntry("عمّان", "العاصمة", "الأردن", "amman jordan", 31.9454, 35.9284, 3.0, "Asia/Amman"),
        MuezzinCityEntry("إربد", "إربد", "الأردن", "irbid jordan", 32.5556, 35.8500, 3.0, "Asia/Amman"),
        MuezzinCityEntry("الزرقاء", "الزرقاء", "الأردن", "zarqa", 32.0728, 36.0880, 3.0, "Asia/Amman"),
        MuezzinCityEntry("القدس", "القدس", "فلسطين", "jerusalem quds", 31.7683, 35.2137, 2.0, "Asia/Jerusalem"),
        MuezzinCityEntry("غزة", "قطاع غزة", "فلسطين", "gaza", 31.5017, 34.4668, 2.0, "Asia/Gaza"),
        MuezzinCityEntry("رام الله", "رام الله والبيرة", "فلسطين", "ramallah", 31.9038, 35.2034, 2.0, "Asia/Hebron"),
        MuezzinCityEntry("بيروت", "بيروت", "لبنان", "beirut lebanon", 33.8938, 35.5018, 2.0, "Asia/Beirut"),
        MuezzinCityEntry("طرابلس الشام", "الشمال", "لبنان", "tripoli lebanon", 34.4367, 35.8497, 2.0, "Asia/Beirut"),
        MuezzinCityEntry("دمشق", "دمشق", "سوريا", "damascus syria", 33.5138, 36.2765, 3.0, "Asia/Damascus"),
        MuezzinCityEntry("حلب", "حلب", "سوريا", "aleppo halab", 36.2021, 37.1343, 3.0, "Asia/Damascus"),
        MuezzinCityEntry("بغداد", "بغداد", "العراق", "baghdad iraq", 33.3152, 44.3661, 3.0, "Asia/Baghdad"),
        MuezzinCityEntry("البصرة", "البصرة", "العراق", "basra iraq", 30.5085, 47.7804, 3.0, "Asia/Baghdad"),
        MuezzinCityEntry("أربيل", "أربيل", "العراق", "erbil iraq", 36.1911, 44.0092, 3.0, "Asia/Baghdad"),
        MuezzinCityEntry("الموصل", "نينوى", "العراق", "mosul iraq", 36.3350, 43.1189, 3.0, "Asia/Baghdad"),

        // شمال أفريقيا والسودان
        MuezzinCityEntry("الخرطوم", "الخرطوم", "السودان", "khartoum sudan", 15.5007, 32.5599, 2.0, "Africa/Khartoum"),
        MuezzinCityEntry("طرابلس", "طرابلس", "ليبيا", "tripoli libya", 32.8872, 13.1913, 2.0, "Africa/Tripoli"),
        MuezzinCityEntry("بنغازي", "بنغازي", "ليبيا", "benghazi libya", 32.1167, 20.0667, 2.0, "Africa/Tripoli"),
        MuezzinCityEntry("تونس", "تونس", "تونس", "tunis tunisia", 36.8065, 10.1815, 1.0, "Africa/Tunis"),
        MuezzinCityEntry("صفاقس", "صفاقس", "تونس", "sfax tunisia", 34.7406, 10.7603, 1.0, "Africa/Tunis"),
        MuezzinCityEntry("الجزائر", "الجزائر", "الجزائر", "algiers algeria", 36.7538, 3.0588, 1.0, "Africa/Algiers"),
        MuezzinCityEntry("وهران", "وهران", "الجزائر", "oran algeria", 35.6971, -0.6308, 1.0, "Africa/Algiers"),
        MuezzinCityEntry("قسنطينة", "قسنطينة", "الجزائر", "constantine", 36.3650, 6.6147, 1.0, "Africa/Algiers"),
        MuezzinCityEntry("الرباط", "الرباط سلا القنيطرة", "المغرب", "rabat morocco", 34.0209, -6.8416, 1.0, "Africa/Casablanca"),
        MuezzinCityEntry("الدار البيضاء", "الدار البيضاء سطات", "المغرب", "casablanca morocco", 33.5731, -7.5898, 1.0, "Africa/Casablanca"),
        MuezzinCityEntry("فاس", "فاس مكناس", "المغرب", "fes fez morocco", 34.0181, -5.0078, 1.0, "Africa/Casablanca"),
        MuezzinCityEntry("مراكش", "مراكش آسفي", "المغرب", "marrakech morocco", 31.6295, -7.9811, 1.0, "Africa/Casablanca"),
        MuezzinCityEntry("نواكشوط", "نواكشوط", "موريتانيا", "nouakchott mauritania", 18.0735, -15.9582, 0.0, "Africa/Nouakchott"),

        // عالم إسلامي وعواصم عالمية
        MuezzinCityEntry("إسطنبول", "مرمرة", "تركيا", "istanbul turkey", 41.0082, 28.9784, 3.0, "Europe/Istanbul"),
        MuezzinCityEntry("أنقرة", "وسط الأناضول", "تركيا", "ankara turkey", 39.9334, 32.8597, 3.0, "Europe/Istanbul"),
        MuezzinCityEntry("كراتشي", "السند", "باكستان", "karachi pakistan", 24.8607, 67.0011, 5.0, "Asia/Karachi"),
        MuezzinCityEntry("لاهور", "البنجاب", "باكستان", "lahore pakistan", 31.5204, 74.3587, 5.0, "Asia/Karachi"),
        MuezzinCityEntry("كوالالمبور", "إقليم اتحادي", "ماليزيا", "kuala lumpur malaysia", 3.1390, 101.6869, 8.0, "Asia/Kuala_Lumpur"),
        MuezzinCityEntry("جاكرتا", "جاكرتا الكبرى", "إندونيسيا", "jakarta indonesia", -6.2088, 106.8456, 7.0, "Asia/Jakarta"),
        MuezzinCityEntry("سنغافورة", "سنغافورة", "سنغافورة", "singapore", 1.3521, 103.8198, 8.0, "Asia/Singapore"),
        MuezzinCityEntry("لندن", "إنجلترا", "المملكة المتحدة", "london uk britain", 51.5072, -0.1276, 0.0, "Europe/London"),
        MuezzinCityEntry("برمنغهام", "إنجلترا", "المملكة المتحدة", "birmingham uk", 52.4862, -1.8904, 0.0, "Europe/London"),
        MuezzinCityEntry("باريس", "إيل دو فرانس", "فرنسا", "paris france", 48.8566, 2.3522, 1.0, "Europe/Paris"),
        MuezzinCityEntry("برلين", "برلين", "ألمانيا", "berlin germany", 52.5200, 13.4050, 1.0, "Europe/Berlin"),
        MuezzinCityEntry("أمستردام", "شمال هولندا", "هولندا", "amsterdam netherlands", 52.3676, 4.9041, 1.0, "Europe/Amsterdam"),
        MuezzinCityEntry("ستوكهولم", "ستوكهولم", "السويد", "stockholm sweden", 59.3293, 18.0686, 1.0, "Europe/Stockholm"),
        MuezzinCityEntry("أوسلو", "أوسلو", "النرويج", "oslo norway", 59.9139, 10.7522, 1.0, "Europe/Oslo"),
        MuezzinCityEntry("نيويورك", "نيويورك", "الولايات المتحدة", "new york nyc usa", 40.7128, -74.0060, -5.0, "America/New_York"),
        MuezzinCityEntry("شيكاغو", "إلينوي", "الولايات المتحدة", "chicago usa", 41.8781, -87.6298, -6.0, "America/Chicago"),
        MuezzinCityEntry("لوس أنجلوس", "كاليفورنيا", "الولايات المتحدة", "los angeles la usa", 34.0522, -118.2437, -8.0, "America/Los_Angeles"),
        MuezzinCityEntry("تورونتو", "أونتاريو", "كندا", "toronto canada", 43.6532, -79.3832, -5.0, "America/Toronto"),
        MuezzinCityEntry("سيدني", "نيو ساوث ويلز", "أستراليا", "sydney australia", -33.8688, 151.2093, 10.0, "Australia/Sydney")
    )

    val countries: List<String> by lazy {
        allCities.map { it.countryArabic }.distinct()
    }

    fun governoratesForCountry(country: String?): List<String> {
        if (country.isNullOrBlank()) return emptyList()
        return allCities.filter { it.countryArabic == country }
            .map { it.governorateArabic }
            .distinct()
    }

    fun filterCities(
        query: String,
        country: String? = null,
        governorate: String? = null
    ): List<MuezzinCityEntry> {
        val base = allCities.asSequence()
            .filter { country.isNullOrBlank() || it.countryArabic == country }
            .filter { governorate.isNullOrBlank() || it.governorateArabic == governorate }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return base.toList()
        val normQuery = ArabicTextUtils.normalizeForSearch(trimmed)
        return base.filter { entry ->
            ArabicTextUtils.normalizeForSearch(entry.cityArabic).contains(normQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.governorateArabic).contains(normQuery) ||
                ArabicTextUtils.normalizeForSearch(entry.countryArabic).contains(normQuery) ||
                entry.searchAliases.contains(trimmed, ignoreCase = true)
        }.toList()
    }
}
