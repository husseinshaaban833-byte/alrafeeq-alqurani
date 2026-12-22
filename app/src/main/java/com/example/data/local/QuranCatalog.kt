package com.example.data.local

import com.example.data.model.CityLocation
import com.example.data.model.JuzInfo
import com.example.data.model.Reciter
import com.example.data.model.SurahInfo

object QuranCatalog {

    val reciters: List<Reciter> = listOf(
        // --- المصحف المعلم والتعليمي ---
        Reciter(
            id = "ar.husarymuallim",
            arabicName = "محمود خليل الحصري - المصحف المعلم",
            style = "معلم",
            bitrate = 128,
            country = "مصر",
            everyAyahFolder = "Husary_Muallim_128kbps",
            quranComRecitationId = 12
        ),
        Reciter(
            id = "ea.khalifaaltunaiji",
            arabicName = "خليفة الطنيجي - المصحف المعلم",
            style = "معلم",
            bitrate = 64,
            country = "الإمارات",
            everyAyahFolder = "khalefa_al_tunaiji_64kbps"
        ),
        Reciter(
            id = "ar.aymanswoaid",
            arabicName = "أيمن رشدي سويد",
            style = "معلم • تجويد",
            bitrate = 64,
            country = "سوريا"
        ),
        // --- الكويت ---
        Reciter(
            id = "ar.alafasy",
            arabicName = "مشاري راشد العفاسي",
            style = "مرتل",
            bitrate = 128,
            country = "الكويت",
            quranComRecitationId = 7
        ),
        // --- مصر (كبار القراء) ---
        Reciter(
            id = "ar.abdulbasitmurattal",
            arabicName = "عبد الباسط عبد الصمد",
            style = "مرتل",
            bitrate = 128,
            country = "مصر",
            quranComRecitationId = 2
        ),
        Reciter(
            id = "ar.abdulsamad",
            arabicName = "عبد الباسط عبد الصمد - مجود",
            style = "مجود",
            bitrate = 64,
            country = "مصر",
            quranComRecitationId = 1
        ),
        Reciter(
            id = "ar.husary",
            arabicName = "محمود خليل الحصري",
            style = "مرتل",
            bitrate = 128,
            country = "مصر",
            quranComRecitationId = 6
        ),
        Reciter(
            id = "ar.husarymujawwad",
            arabicName = "محمود خليل الحصري - مجود",
            style = "مجود",
            bitrate = 128,
            country = "مصر"
        ),
        Reciter(
            id = "ar.minshawi",
            arabicName = "محمد صديق المنشاوي",
            style = "مرتل",
            bitrate = 128,
            country = "مصر",
            everyAyahFolder = "Minshawy_Murattal_128kbps",
            quranComRecitationId = 9
        ),
        Reciter(
            id = "ar.minshawimujawwad",
            arabicName = "محمد صديق المنشاوي - مجود",
            style = "مجود",
            bitrate = 64,
            country = "مصر",
            everyAyahFolder = "Minshawy_Mujawwad_192kbps",
            quranComRecitationId = 8
        ),
        Reciter(
            id = "ea.mustafaismail",
            arabicName = "مصطفى إسماعيل",
            style = "مجود",
            bitrate = 48,
            country = "مصر",
            everyAyahFolder = "Mustafa_Ismail_48kbps"
        ),
        Reciter(
            id = "ea.mahmoudalibanna",
            arabicName = "محمود علي البنا",
            style = "مرتل",
            bitrate = 32,
            country = "مصر",
            everyAyahFolder = "mahmoud_ali_al_banna_32kbps"
        ),
        Reciter(
            id = "ar.muhammadjibreel",
            arabicName = "محمد جبريل",
            style = "مرتل",
            bitrate = 128,
            country = "مصر"
        ),
        // --- المملكة العربية السعودية والحرمين الشريفين ---
        Reciter(
            id = "ar.mahermuaiqly",
            arabicName = "ماهر المعيقلي",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية"
        ),
        Reciter(
            id = "ar.abdurrahmaansudais",
            arabicName = "عبد الرحمن السديس",
            style = "مرتل",
            bitrate = 192,
            country = "السعودية",
            quranComRecitationId = 3
        ),
        Reciter(
            id = "ar.saoodshuraym",
            arabicName = "سعود الشريم",
            style = "مرتل",
            bitrate = 64,
            country = "السعودية",
            quranComRecitationId = 10
        ),
        Reciter(
            id = "ea.yasserdosari",
            arabicName = "ياسر الدوسري",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية",
            everyAyahFolder = "Dussary_128kbps"
        ),
        Reciter(
            id = "ea.nasseralqatami",
            arabicName = "ناصر القطامي",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية",
            everyAyahFolder = "Nasser_Alqatami_128kbps"
        ),
        Reciter(
            id = "ea.saadalghamdi",
            arabicName = "سعد الغامدي",
            style = "مرتل",
            bitrate = 40,
            country = "السعودية",
            everyAyahFolder = "Ghamadi_40kbps"
        ),
        Reciter(
            id = "ar.hudhaify",
            arabicName = "علي عبد الرحمن الحذيفي",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية"
        ),
        Reciter(
            id = "ar.shaatree",
            arabicName = "أبو بكر الشاطري",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية",
            quranComRecitationId = 4
        ),
        Reciter(
            id = "ar.ahmedajamy",
            arabicName = "أحمد بن علي العجمي",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية"
        ),
        Reciter(
            id = "ar.hanirifai",
            arabicName = "هاني الرفاعي",
            style = "مرتل",
            bitrate = 192,
            country = "السعودية",
            quranComRecitationId = 5
        ),
        Reciter(
            id = "ar.muhammadayyoub",
            arabicName = "محمد أيوب",
            style = "مرتل",
            bitrate = 128,
            country = "السعودية"
        ),
        Reciter(
            id = "ar.abdullahbasfar",
            arabicName = "عبد الله بصفر",
            style = "مرتل",
            bitrate = 192,
            country = "السعودية"
        ),
        Reciter(
            id = "ar.ibrahimakhbar",
            arabicName = "إبراهيم الأخضر",
            style = "مرتل",
            bitrate = 32,
            country = "السعودية"
        ),
        Reciter(
            id = "ea.alijaber",
            arabicName = "علي جابر",
            style = "مرتل",
            bitrate = 64,
            country = "السعودية",
            everyAyahFolder = "Ali_Jaber_64kbps"
        ),
        // --- الإمارات واليمن والجزائر والعالم الإسلامي ---
        Reciter(
            id = "ea.salaahbukhatir",
            arabicName = "صلاح بوخاطر",
            style = "مرتل",
            bitrate = 128,
            country = "الإمارات",
            everyAyahFolder = "Salaah_AbdulRahman_Bukhatir_128kbps"
        ),
        Reciter(
            id = "ea.faresabbad",
            arabicName = "فارس عباد",
            style = "مرتل",
            bitrate = 64,
            country = "اليمن",
            everyAyahFolder = "Fares_Abbad_64kbps"
        ),
        Reciter(
            id = "ea.yassinaljazaery",
            arabicName = "ياسين الجزائري",
            style = "ورش عن نافع",
            bitrate = 64,
            country = "الجزائر",
            everyAyahFolder = "warsh/warsh_yassin_al_jazaery_64kbps"
        ),
        Reciter(
            id = "ar.parhizgar",
            arabicName = "شهريار برهيزكار",
            style = "مرتل",
            bitrate = 48,
            country = "إيران"
        )
    )

    val cities: List<CityLocation> = listOf(
        CityLocation("القاهرة", "مصر", 30.0444, 31.2357, 2.0, "Africa/Cairo"),
        CityLocation("الإسكندرية", "مصر", 31.2001, 29.9187, 2.0, "Africa/Cairo"),
        CityLocation("مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0, "Asia/Riyadh"),
        CityLocation("المدينة المنورة", "السعودية", 24.4672, 39.6111, 3.0, "Asia/Riyadh"),
        CityLocation("الرياض", "السعودية", 24.7136, 46.6753, 3.0, "Asia/Riyadh"),
        CityLocation("جدة", "السعودية", 21.4858, 39.1925, 3.0, "Asia/Riyadh"),
        CityLocation("الدمام", "السعودية", 26.4207, 50.0888, 3.0, "Asia/Riyadh"),
        CityLocation("دبي", "الإمارات", 25.2048, 55.2708, 4.0, "Asia/Dubai"),
        CityLocation("أبوظبي", "الإمارات", 24.4539, 54.3773, 4.0, "Asia/Dubai"),
        CityLocation("الدوحة", "قطر", 25.2854, 51.5310, 3.0, "Asia/Qatar"),
        CityLocation("الكويت", "الكويت", 29.3759, 47.9774, 3.0, "Asia/Kuwait"),
        CityLocation("المنامة", "البحرين", 26.2285, 50.5860, 3.0, "Asia/Bahrain"),
        CityLocation("مسقط", "عُمان", 23.5880, 58.3829, 4.0, "Asia/Muscat"),
        CityLocation("عمّان", "الأردن", 31.9454, 35.9284, 3.0, "Asia/Amman"),
        CityLocation("القدس", "فلسطين", 31.7683, 35.2137, 2.0, "Asia/Jerusalem"),
        CityLocation("بيروت", "لبنان", 33.8938, 35.5018, 2.0, "Asia/Beirut"),
        CityLocation("دمشق", "سوريا", 33.5138, 36.2765, 3.0, "Asia/Damascus"),
        CityLocation("بغداد", "العراق", 33.3152, 44.3661, 3.0, "Asia/Baghdad"),
        CityLocation("تونس", "تونس", 36.8065, 10.1815, 1.0, "Africa/Tunis"),
        CityLocation("الجزائر", "الجزائر", 36.7538, 3.0588, 1.0, "Africa/Algiers"),
        CityLocation("الرباط", "المغرب", 34.0209, -6.8416, 1.0, "Africa/Casablanca"),
        CityLocation("الخرطوم", "السودان", 15.5007, 32.5599, 2.0, "Africa/Khartoum"),
        CityLocation("إسطنبول", "تركيا", 41.0082, 28.9784, 3.0, "Europe/Istanbul"),
        CityLocation("كراتشي", "باكستان", 24.8607, 67.0011, 5.0, "Asia/Karachi"),
        CityLocation("كوالالمبور", "ماليزيا", 3.1390, 101.6869, 8.0, "Asia/Kuala_Lumpur"),
        CityLocation("جاكرتا", "إندونيسيا", -6.2088, 106.8456, 7.0, "Asia/Jakarta"),
        CityLocation("سنغافورة", "سنغافورة", 1.3521, 103.8198, 8.0, "Asia/Singapore"),
        CityLocation("لندن", "المملكة المتحدة", 51.5072, -0.1276, 0.0, "Europe/London"),
        CityLocation("باريس", "فرنسا", 48.8566, 2.3522, 1.0, "Europe/Paris"),
        CityLocation("نيويورك", "الولايات المتحدة", 40.7128, -74.0060, -5.0, "America/New_York")
    )

    // Complete 114 Surahs catalog with accurate Ayah counts, Mushaf start pages (Madinah 604-page Mushaf), Juz & themes
    val surahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", "مكية", 7, 1, 1, "أم الكتاب: الثناء على الله والدعاء بالهداية إلى الصراط المستقيم"),
        SurahInfo(2, "البقرة", "Al-Baqarah", "مدنية", 286, 2, 1, "منهج الاستخلاف في الأرض والتشريعات الكبرى وقصص بني إسرائيل"),
        SurahInfo(3, "آل عمران", "Aal-E-Imran", "مدنية", 200, 50, 3, "الثبات على الحق ومواجهة الشبهات والاعتبار بغزوة أحد"),
        SurahInfo(4, "النساء", "An-Nisa", "مدنية", 176, 77, 4, "العدل الاجتماعي وحقوق الأسرة والمرأة والمواريث"),
        SurahInfo(5, "المائدة", "Al-Ma'idah", "مدنية", 120, 106, 6, "الوفاء بالعقود والعهود وتحليل الطيبات وتثبيت التوحيد"),
        SurahInfo(6, "الأنعام", "Al-An'am", "مكية", 165, 128, 7, "إثبات التوحيد الخالص والحجج العقلية على البعث والنبوة"),
        SurahInfo(7, "الأعراف", "Al-A'raf", "مكية", 206, 151, 8, "الصراع بين الحق والباطل في قصص الأنبياء ومواقف القيامة"),
        SurahInfo(8, "الأنفال", "Al-Anfal", "مدنية", 75, 177, 9, "أسباب النصر والتمكين وأدب الجهاد في غزوة بدر"),
        SurahInfo(9, "التوبة", "At-Tawbah", "مدنية", 129, 187, 10, "البراءة من الشرك وفضح المنافقين وقبول توبة الصادقين"),
        SurahInfo(10, "يونس", "Yunus", "مكية", 109, 208, 11, "الإيمان بالقضاء والقدر وصدق الوحي الإلهي"),
        SurahInfo(11, "هود", "Hud", "مكية", 123, 221, 11, "الثبات والاستقامة عند الشدائد وعاقبة المكذبين للرسل"),
        SurahInfo(12, "يوسف", "Yusuf", "مكية", 111, 235, 12, "أحسن القصص: الصبر والعفة وحسن العاقبة وتدبير الله اللطيف"),
        SurahInfo(13, "الرعد", "Ar-Ra'd", "مدنية", 43, 249, 13, "تجلي قدرة الله في الكون وقوة الحق وبقاء ما ينفع الناس"),
        SurahInfo(14, "إبراهيم", "Ibrahim", "مكية", 52, 255, 13, "نعمة الشكر وإخراج الناس من الظلمات إلى النور ودعوة الخليل"),
        SurahInfo(15, "الحجر", "Al-Hijr", "مكية", 99, 262, 14, "حفظ الله لكتابه وتسلية النبي ﷺ أمام استهزاء المكذبين"),
        SurahInfo(16, "النحل", "An-Nahl", "مكية", 128, 267, 14, "سورة النعم: شواهد العظمة الإلهية وآداب الدعوة بالحكمة"),
        SurahInfo(17, "الإسراء", "Al-Isra", "مكية", 111, 282, 15, "توجيهات القرآن الأخلاقية وبر الوالدين ومعجزة الإسراء"),
        SurahInfo(18, "الكهف", "Al-Kahf", "مكية", 110, 293, 15, "العصمة من الفتن الأربع: الدين والمال والعلم والسلطان"),
        SurahInfo(19, "مريم", "Maryam", "مكية", 98, 305, 16, "تجلي الرحمة الإلهية في قصص زكريا ومريم وإبراهيم"),
        SurahInfo(20, "طه", "Taha", "مكية", 135, 312, 16, "القرآن تذكرة للسعادة ومناجاة موسى لربه عند الطور"),
        SurahInfo(21, "الأنبياء", "Al-Anbiya", "مكية", 112, 322, 17, "وحدة رسالة الأنبياء واستجابة الدعاء للمضطرين"),
        SurahInfo(22, "الحج", "Al-Hajj", "مدنية", 78, 332, 17, "تعظيم شعائر الله ومقاصد الحج والاستعداد للساعة"),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", "مكية", 118, 342, 18, "صفات المؤمنين المفلحين ومراحل خلق الإنسان"),
        SurahInfo(24, "النور", "An-Nur", "مدنية", 64, 350, 18, "الآداب الاجتماعية والعفة ونور الله في السماوات والأرض"),
        SurahInfo(25, "الفرقان", "Al-Furqan", "مكية", 77, 359, 18, "القرآن فرقان بين الحق والباطل وصفات عباد الرحمن"),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", "مكية", 227, 367, 19, "توالي البراهين على صدق الرسل وتفصيل دعوة الأنبياء"),
        SurahInfo(27, "النمل", "An-Naml", "مكية", 93, 377, 19, "تسخير المخلوقات لسليمان وشكر النعم وبصائر التوحيد"),
        SurahInfo(28, "القصص", "Al-Qasas", "مكية", 88, 385, 20, "نصر المستضعفين وهلاك المتكبرين في قصة موسى وقارون"),
        SurahInfo(29, "العنكبوت", "Al-Ankabut", "مكية", 69, 396, 20, "سنة الابتلاء لتمحيص الصادقين وضعف بيوت الشرك"),
        SurahInfo(30, "الروم", "Ar-Rum", "مكية", 60, 404, 21, "آيات الله في الأنفس والآفاق ووعد الله بنصر المؤمنين"),
        SurahInfo(31, "لقمان", "Luqman", "مكية", 34, 411, 21, "الحكمة والتربية الإيمانية في وصايا لقمان لابنه"),
        SurahInfo(32, "السجدة", "As-Sajdah", "مكية", 30, 415, 21, "الخضوع لله وتنزيل الكتاب والحشر والجزاء"),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", "مدنية", 73, 418, 21, "تثبيت المؤمنين في غزوة الأحزاب ومكانة بيت النبوة"),
        SurahInfo(34, "سبأ", "Saba", "مكية", 54, 428, 22, "عاقبة شكر النعم وكفرها في قصة داود وسليمان وسبأ"),
        SurahInfo(35, "فاطر", "Fatir", "مكية", 45, 434, 22, "بديع خلق الله للملائكة والكون وافتقار الخلق إلى الله"),
        SurahInfo(36, "يس", "Ya-Sin", "مكية", 83, 440, 22, "قلب القرآن: صدق الرسالة ودلائل الإحياء والبعث"),
        SurahInfo(37, "الصافات", "As-Saffat", "مكية", 182, 446, 23, "تزكية الملائكة وتسبيحهم وابتلاء إبراهيم وإسماعيل"),
        SurahInfo(38, "ص", "Sad", "مكية", 88, 453, 23, "الأوبة إلى الله والاستغفار في قصص داود وسليمان وأيوب"),
        SurahInfo(39, "الزمر", "Az-Zumar", "مكية", 75, 458, 23, "إخلاص الدين لله وبشرى التائبين بسعة رحمة الله"),
        SurahInfo(40, "غافر", "Ghafir", "مكية", 85, 467, 24, "دعاء مؤمن آل فرعون ومغفرة الله وقبول التوبة"),
        SurahInfo(41, "فصلت", "Fussilat", "مكية", 54, 477, 24, "تفصيل آيات القرآن والاستقامة والدفع بالتي هي أحسن"),
        SurahInfo(42, "الشورى", "Ash-Shura", "مكية", 53, 483, 25, "وحدة الوحي والشورى والرضا بقضاء الله وتدبيره"),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", "مكية", 89, 489, 25, "زينة الدنيا الفانية في مقابل نعيم الآخرة الباقي"),
        SurahInfo(44, "الدخان", "Ad-Dukhan", "مكية", 59, 496, 25, "ليلة القدر المباركة وإنذار الطغاة بمصير فرعون"),
        SurahInfo(45, "الجاثية", "Al-Jathiyah", "مكية", 37, 499, 25, "آيات التسخير في الكون ومشهد جثو الأمم يوم الحساب"),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", "مكية", 35, 502, 26, "البر بالوالدين واستماع الجن للقرآن وصبر أولي العزم"),
        SurahInfo(47, "محمد", "Muhammad", "مدنية", 38, 507, 26, "نصرة الله للمؤمنين وتدبر القرآن والتحذير من النفاق"),
        SurahInfo(48, "الفتح", "Al-Fath", "مدنية", 29, 511, 26, "بشارة الفتح المبين والسكينة في قلوب المؤمنين"),
        SurahInfo(49, "الحجرات", "Al-Hujurat", "مدنية", 18, 515, 26, "آداب التعامل مع النبي ﷺ والأخوة الإيمانية وبناء المجتمع"),
        SurahInfo(50, "ق", "Qaf", "مكية", 45, 518, 26, "مراقبة الله للإنسان وحقيقة الموت والبعث والإنذار بالقرآن"),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", "مكية", 60, 520, 26, "حقيقة الرزق والغاية من خلق الجن والإنس للعبادة"),
        SurahInfo(52, "الطور", "At-Tur", "مكية", 49, 523, 27, "القسم بوقوع العذاب ونعيم المتقين في جنات النعيم"),
        SurahInfo(53, "النجم", "An-Najm", "مكية", 62, 526, 27, "صدق الوحي ورؤية النبي ﷺ لآيات ربه الكبرى"),
        SurahInfo(54, "القمر", "Al-Qamar", "مكية", 55, 528, 27, "انشقاق القمر وتيسير القرآن للذكر والاعتبار بالأمم السابقة"),
        SurahInfo(55, "الرحمن", "Ar-Rahman", "مدنية", 78, 531, 27, "عروس القرآن: تعداد آلاء الله ونعمه في الدنيا والآخرة"),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", "مكية", 96, 534, 27, "انقسام الناس يوم القيامة إلى ثلاثة أصناف ومصير كل صنف"),
        SurahInfo(57, "الحديد", "Al-Hadid", "مدنية", 29, 537, 27, "التسبيح الكوني والإنفاق في سبيل الله ولين القلوب لذكر الله"),
        SurahInfo(58, "المجادلة", "Al-Mujadila", "مدنية", 22, 542, 28, "سماع الله للشكوى وعلمه بكل نجوى وآداب المجالس"),
        SurahInfo(59, "الحشر", "Al-Hashr", "مدنية", 24, 545, 28, "تقوى الله وخشوع القرآن وأسماء الله الحسنى"),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", "مدنية", 13, 549, 28, "ضوابط الولاء والبراء والعدل مع المسالمين"),
        SurahInfo(61, "الصف", "As-Saff", "مدنية", 14, 551, 28, "مطابقة القول للعمل والتجارة المنجية مع الله"),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", "مدنية", 11, 553, 28, "بعثة النبي الأمي وأحكام صلاة الجمعة والسعي لذكر الله"),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", "مدنية", 11, 554, 28, "كشف صفات المنافقين والحث على الإنفاق قبل الأجل"),
        SurahInfo(64, "التغابن", "At-Taghabun", "مدنية", 18, 556, 28, "الفرق بين الربح والخسارة الحقيقية يوم التغابن"),
        SurahInfo(65, "الطلاق", "At-Talaq", "مدنية", 12, 558, 28, "أحكام الأسرة والعدة وثمرة التقوى والتوكل على الله"),
        SurahInfo(66, "التحريم", "At-Tahrim", "مدنية", 12, 560, 28, "التوبة النصوح ونماذج النساء الصالحات والمؤمنات"),
        SurahInfo(67, "الملك", "Al-Mulk", "مكية", 30, 562, 29, "المنجية: ملكوت الله المطلق وإحكام خلق السماوات والأرض"),
        SurahInfo(68, "القلم", "Al-Qalam", "مكية", 52, 564, 29, "شهادة الله لنبيه بالخلق العظيم وقصة أصحاب الجنة"),
        SurahInfo(69, "الحاقة", "Al-Haqqah", "مكية", 52, 566, 29, "أهوال القيامة وأخذ الكتاب باليمين وحفظ الوحي"),
        SurahInfo(70, "المعارج", "Al-Ma'arij", "مكية", 44, 568, 29, "الصبر الجميل وعلاج هلع الإنسان بالصلاة والإنفاق"),
        SurahInfo(71, "نوح", "Nuh", "مكية", 28, 570, 29, "دعوة نوح عليه السلام لقومه وفضل الاستغفار في الرزق"),
        SurahInfo(72, "الجن", "Al-Jinn", "مكية", 28, 572, 29, "شهادة الجن بعظمة القرآن وإفراد الله بالعبادة"),
        SurahInfo(73, "المزمل", "Al-Muzzammil", "مكية", 20, 574, 29, "قيام الليل وترتيل القرآن لتهيئة القلب للقول الثقيل"),
        SurahInfo(74, "المدثر", "Al-Muddaththir", "مكية", 56, 575, 29, "التكليف بالدعوة وتطهير الباطن والظاهر"),
        SurahInfo(75, "القيامة", "Al-Qiyamah", "مكية", 40, 577, 29, "القسم بيوم القيامة والنفس اللوامة وسكرات الموت"),
        SurahInfo(76, "الإنسان", "Al-Insan", "مدنية", 31, 578, 29, "الإطعام لوجه الله ونعيم الأبرار في الجنة"),
        SurahInfo(77, "المرسلات", "Al-Mursalat", "مكية", 50, 580, 29, "تحقيق وقوع يوم الفصل وتكرار الوعيد للمكذبين"),
        SurahInfo(78, "النبأ", "An-Naba", "مكية", 40, 582, 30, "النبأ العظيم ودلائل قدرة الله في الكون ويوم الفصل"),
        SurahInfo(79, "النازعات", "An-Nazi'at", "مكية", 46, 583, 30, "مواقف القيامة ونهي النفس عن الهوى"),
        SurahInfo(80, "عبس", "Abasa", "مكية", 42, 585, 30, "ميزان التفاضل الحقيقي بالإيمان والطهارة"),
        SurahInfo(81, "التكوير", "At-Takwir", "مكية", 29, 586, 30, "تغير نظام الكون وصدق القرآن ومكانة جبريل"),
        SurahInfo(82, "الانفطار", "Al-Infitar", "مكية", 19, 587, 30, "الاغترار بحلم الله والكرام الكاتبون"),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", "مكية", 36, 587, 30, "الويل للمطففين ومنافسة الأبرار في الخيرات"),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", "مكية", 25, 589, 30, "كدح الإنسان إلى ربه وتدرج أحوال الآخرة"),
        SurahInfo(85, "البروج", "Al-Buruj", "مكية", 22, 590, 30, "ثبات أصحاب الأخدود وحفظ اللوح المحفوظ"),
        SurahInfo(86, "الطارق", "At-Tariq", "مكية", 17, 591, 30, "إحاطة حفظة الله بالإنسان ويوم تُبلى السرائر"),
        SurahInfo(87, "الأعلى", "Al-A'la", "مكية", 19, 591, 30, "تسبيح الله وتيسير حفظ القرآن وتزكية النفس"),
        SurahInfo(88, "الغاشية", "Al-Ghashiyah", "مكية", 26, 592, 30, "وجوه الخاشعة في الجنة والتفكر في مخلوقات الله"),
        SurahInfo(89, "الفجر", "Al-Fajr", "مكية", 30, 593, 30, "الابتلاء بالغنى والفقر ورجوع النفس المطمئنة"),
        SurahInfo(90, "البلد", "Al-Balad", "مكية", 20, 594, 30, "اقتحام العقبة بالعتق والإطعام والتواصي بالصبر والمرحمة"),
        SurahInfo(91, "الشمس", "Ash-Shams", "مكية", 15, 595, 30, "فلاح من زكى نفسه وخيبة من دسّاها"),
        SurahInfo(92, "الليل", "Al-Layl", "مكية", 21, 595, 30, "التيسير لليسرى لمن أعطى واتقى وصدق بالحسنى"),
        SurahInfo(93, "الضحى", "Ad-Duhaa", "مكية", 11, 596, 30, "جبر خاطر النبي ﷺ والتحدث بنعم الله"),
        SurahInfo(94, "الشرح", "Ash-Sharh", "مكية", 8, 596, 30, "انشراح الصدر وبشارة أن مع العسر يسراً"),
        SurahInfo(95, "التين", "At-Tin", "مكية", 8, 597, 30, "تكريم الإنسان في أحسن تقويم"),
        SurahInfo(96, "العلق", "Al-Alaq", "مكية", 19, 597, 30, "أول ما نزل: اقرأ، وشرف العلم والسجود"),
        SurahInfo(97, "القدر", "Al-Qadr", "مكية", 5, 598, 30, "فضل ليلة القدر خير من ألف شهر"),
        SurahInfo(98, "البينة", "Al-Bayyinah", "مدنية", 8, 598, 30, "إخلاص العبادة وإقام الصلاة وإيتاء الزكاة"),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", "مدنية", 8, 599, 30, "دقة الحساب على مثقال الذرة من الخير والشر"),
        SurahInfo(100, "العاديات", "Al-Adiyat", "مكية", 11, 599, 30, "جحود الإنسان للنعمة وحبه الشديد للمال"),
        SurahInfo(101, "القارعة", "Al-Qari'ah", "مكية", 11, 600, 30, "ثقل الموازين وخفتها يوم القيامة"),
        SurahInfo(102, "التكاثر", "At-Takathur", "مكية", 8, 600, 30, "التحذير من التلهي بالدنيا والسؤال عن النعيم"),
        SurahInfo(103, "العصر", "Al-Asr", "مكية", 3, 601, 30, "قاعدة النجاة: الإيمان والعمل الصالح والتواصي بالحق والصبر"),
        SurahInfo(104, "الهمزة", "Al-Humazah", "مكية", 9, 601, 30, "النهي عن الغيبة واللمز وفتنة جمع المال"),
        SurahInfo(105, "الفيل", "Al-Fil", "مكية", 5, 601, 30, "حفظ الله لبيته الحرام من كيد أبرهة"),
        SurahInfo(106, "قريش", "Quraysh", "مكية", 4, 602, 30, "شكر نعمة الأمن والرزق بعبادة رب البيت"),
        SurahInfo(107, "الماعون", "Al-Ma'un", "مكية", 7, 602, 30, "إكرام اليتيم وإطعام المسكين والخشوع في الصلاة"),
        SurahInfo(108, "الكوثر", "Al-Kawthar", "مكية", 3, 602, 30, "بشارة نهر الكوثر والأمر بالصلاة والنحر"),
        SurahInfo(109, "الكافرون", "Al-Kafirun", "مكية", 6, 603, 30, "المفاصلة التامة في العقيدة وإخلاص التوحيد"),
        SurahInfo(110, "النصر", "An-Nasr", "مدنية", 3, 603, 30, "إتمام النصر والأمر بالتسبيح والاستغفار"),
        SurahInfo(111, "المسد", "Al-Masad", "مكية", 5, 603, 30, "خسران من عادى دعوة الحق"),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", "مكية", 4, 604, 30, "تعديل ثلث القرآن: صفة الأحدية والصمدية"),
        SurahInfo(113, "الفلق", "Al-Falaq", "مكية", 5, 604, 30, "الاستعاذة برب الفلق من الشرور الظاهرة والخفية"),
        SurahInfo(114, "الناس", "An-Nas", "مكية", 6, 604, 30, "الاستعاذة برب الناس وملكهم وإلههم من وسوسة الشيطان")
    )

    val ajza: List<JuzInfo> = listOf(
        JuzInfo(1, "الجزء الأول", 1, "الفاتحة", 1, 1),
        JuzInfo(2, "الجزء الثاني", 2, "البقرة", 142, 22),
        JuzInfo(3, "الجزء الثالث", 2, "البقرة", 253, 42),
        JuzInfo(4, "الجزء الرابع", 3, "آل عمران", 93, 62),
        JuzInfo(5, "الجزء الخامس", 4, "النساء", 24, 82),
        JuzInfo(6, "الجزء السادس", 4, "النساء", 148, 102),
        JuzInfo(7, "الجزء السابع", 5, "المائدة", 82, 121),
        JuzInfo(8, "الجزء الثامن", 6, "الأنعام", 111, 142),
        JuzInfo(9, "الجزء التاسع", 7, "الأعراف", 88, 162),
        JuzInfo(10, "الجزء العاشر", 8, "الأنفال", 41, 182),
        JuzInfo(11, "الجزء الحادي عشر", 9, "التوبة", 93, 201),
        JuzInfo(12, "الجزء الثاني عشر", 11, "هود", 6, 222),
        JuzInfo(13, "الجزء الثالث عشر", 12, "يوسف", 53, 242),
        JuzInfo(14, "الجزء الرابع عشر", 15, "الحجر", 1, 262),
        JuzInfo(15, "الجزء الخامس عشر", 17, "الإسراء", 1, 282),
        JuzInfo(16, "الجزء السادس عشر", 18, "الكهف", 75, 302),
        JuzInfo(17, "الجزء السابع عشر", 21, "الأنبياء", 1, 322),
        JuzInfo(18, "الجزء الثامن عشر", 23, "المؤمنون", 1, 342),
        JuzInfo(19, "الجزء التاسع عشر", 25, "الفرقان", 21, 362),
        JuzInfo(20, "الجزء العشرون", 27, "النمل", 56, 382),
        JuzInfo(21, "الجزء الحادي والعشرون", 29, "العنكبوت", 46, 402),
        JuzInfo(22, "الجزء الثاني والعشرون", 33, "الأحزاب", 31, 422),
        JuzInfo(23, "الجزء الثالث والعشرون", 36, "يس", 28, 442),
        JuzInfo(24, "الجزء الرابع والعشرون", 39, "الزمر", 32, 462),
        JuzInfo(25, "الجزء الخامس والعشرون", 41, "فصلت", 47, 482),
        JuzInfo(26, "الجزء السادس والعشرون", 46, "الأحقاف", 1, 502),
        JuzInfo(27, "الجزء السابع والعشرون", 51, "الذاريات", 31, 522),
        JuzInfo(28, "الجزء الثامن والعشرون", 58, "المجادلة", 1, 542),
        JuzInfo(29, "الجزء التاسع والعشرون", 67, "الملك", 1, 562),
        JuzInfo(30, "الجزء الثلاثون", 78, "النبأ", 1, 582)
    )

    // Cumulative ayah offset before each surah (1-indexed) to compute global Ayah number for audio CDN
    private val surahStartGlobalAyah: IntArray by lazy {
        val offsets = IntArray(115)
        var running = 0
        for (i in 1..114) {
            offsets[i] = running
            running += surahs[i - 1].ayahCount
        }
        offsets
    }

    fun getGlobalAyahNumber(surahNumber: Int, ayahNumber: Int): Int {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val maxAyah = surahs[safeSurah - 1].ayahCount
        return surahStartGlobalAyah[safeSurah] + ayahNumber.coerceIn(1, maxAyah)
    }

    fun getSurah(surahNumber: Int): SurahInfo =
        surahs.getOrElse(surahNumber - 1) { surahs.first() }

    fun getSurahForPage(page: Int): SurahInfo {
        val clamped = page.coerceIn(1, 604)
        return surahs.lastOrNull { it.startPage <= clamped } ?: surahs.first()
    }

    fun filterSurahs(query: String): List<SurahInfo> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return surahs

        val asciiDigits = buildString(trimmed.length) {
            for (ch in trimmed) {
                when (ch) {
                    in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - 0x0660)).toChar())
                    in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - 0x06F0)).toChar())
                    else -> append(ch)
                }
            }
        }.trim()
        val isNumericQuery = asciiDigits.isNotEmpty() && asciiDigits.all(Char::isDigit)

        val norm = com.example.util.ArabicTextUtils.normalizeForSearch(trimmed)
        val cleanArabic = norm
            .removePrefix("سوره ")
            .removePrefix("سورة ")
            .trim()
        val effectiveQuery = cleanArabic.ifEmpty { norm }

        val matches = surahs.filter { surah ->
            val normName = com.example.util.ArabicTextUtils.normalizeForSearch(surah.arabicName)
            val normType = com.example.util.ArabicTextUtils.normalizeForSearch(surah.revelationType)
            (effectiveQuery.isNotEmpty() && (
                normName.contains(effectiveQuery) ||
                    normType.contains(effectiveQuery)
                )) ||
                surah.englishName.contains(trimmed, ignoreCase = true) ||
                (isNumericQuery && surah.number.toString().contains(asciiDigits))
        }

        if (isNumericQuery) {
            val targetNum = asciiDigits.toIntOrNull()
            return matches.sortedWith(
                compareByDescending<SurahInfo> { it.number == targetNum }
                    .thenByDescending { it.number.toString().startsWith(asciiDigits) }
                    .thenBy { it.number }
            )
        }
        return matches.sortedWith(
            compareByDescending<SurahInfo> {
                effectiveQuery.isNotEmpty() &&
                    com.example.util.ArabicTextUtils.normalizeForSearch(it.arabicName) == effectiveQuery
            }.thenByDescending {
                effectiveQuery.isNotEmpty() &&
                    com.example.util.ArabicTextUtils.normalizeForSearch(it.arabicName).startsWith(effectiveQuery)
            }.thenBy { it.number }
        )
    }
}
