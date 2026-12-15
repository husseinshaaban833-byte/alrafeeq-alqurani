package com.example.radio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.radioDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_radio_prefs")

class RadioRepository(
    private val context: Context,
    private val apiService: RadioApiService = RadioApiService()
) {
    private val dataStore = context.radioDataStore

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_radio_ids")
        val CACHED_RADIOS_JSON = stringPreferencesKey("cached_radios_json")
        val LAST_STATION_ID = stringPreferencesKey("last_played_radio_id")
    }

    val favoriteIdsFlow: Flow<Set<String>> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs -> prefs[Keys.FAVORITE_IDS] ?: emptySet() }

    suspend fun toggleFavorite(stationId: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(stationId)) {
                current.remove(stationId)
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun saveLastPlayedStationId(stationId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_STATION_ID] = stationId
        }
    }

    suspend fun getLastPlayedStationId(): String? =
        dataStore.data.map { it[Keys.LAST_STATION_ID] }.first()

    suspend fun loadStations(forceRefresh: Boolean = false): RadioCatalogResult {
        return try {
            val rawJson = apiService.fetchRadiosJson()
            dataStore.edit { prefs ->
                prefs[Keys.CACHED_RADIOS_JSON] = rawJson
            }
            val remoteStations = RadioApiService.parseRadiosJson(rawJson)
                .map { dto -> classifyRawStation(dto) }
            RadioCatalogResult(
                stations = mergeCuratedAndRemote(remoteStations),
                apiErrorMessage = null,
                isFromRemoteApi = true
            )
        } catch (e: Exception) {
            val cachedJson = dataStore.data.map { it[Keys.CACHED_RADIOS_JSON] }.first()
            val cachedStations = if (!forceRefresh && !cachedJson.isNullOrBlank()) {
                runCatching {
                    RadioApiService.parseRadiosJson(cachedJson).map { classifyRawStation(it) }
                }.getOrDefault(emptyList())
            } else emptyList()

            val merged = mergeCuratedAndRemote(
                if (cachedStations.isNotEmpty()) cachedStations else fallbackReciterStations
            )
            RadioCatalogResult(
                stations = merged,
                apiErrorMessage = "تعذر تحديث قائمة الإذاعات من الإنترنت (${e.localizedMessage ?: "خطأ في الاتصال"})، يُرجى التحقق من الشبكة والمحاولة مجدداً.",
                isFromRemoteApi = false
            )
        }
    }

    companion object {
        private val COUNTRY_RULES: List<Pair<List<String>, String>> = listOf(
            listOf("مصر", "القاهرة") to "مصر",
            listOf("السعودية", "مكة", "المدينة") to "السعودية",
            listOf("الإمارات", "الشارقة", "أبوظبي", "دبي") to "الإمارات",
            listOf("الكويت") to "الكويت",
            listOf("قطر", "الدوحة") to "قطر",
            listOf("عُمان", "عمان", "مسقط") to "سلطنة عُمان",
            listOf("البحرين") to "البحرين",
            listOf("الأردن") to "الأردن",
            listOf("الجزائر") to "الجزائر",
            listOf("تونس", "الزيتونة") to "تونس",
            listOf("المغرب", "السادسة") to "المغرب",
            listOf("اليمن", "صنعاء") to "اليمن",
            listOf("فلسطين", "القدس") to "فلسطين",
            listOf("السودان") to "السودان",
            listOf("العراق") to "العراق",
            listOf("ليبيا") to "ليبيا"
        )

        private val GENERAL_NON_RECITER_KEYWORDS = listOf(
            "إذاعة القرآن",
            "اذاعة القران",
            "العامة",
            "تفسير",
            "الفتاوى",
            "الرقية",
            "ترجمة",
            "صحيح مسلم",
            "صحيح البخاري",
            "رياض الصالحين",
            "الشمائل",
            "قصص الأنبياء",
            "فضل شهر",
            "تلاوات خاشعة",
            "سورة "
        )

        private val KNOWN_RIWAYAT = listOf(
            "حفص عن عاصم",
            "ورش عن نافع",
            "قالون عن نافع",
            "شعبة عن عاصم",
            "الدوري عن أبي عمرو",
            "السوسي عن أبي عمرو",
            "خلف عن حمزة",
            "البزي وقنبل",
            "المصحف المجود",
            "المجود",
            "المرتل",
            "المعلم"
        )

        /**
         * Verified live HTTPS official Arab Country Quran Radio streams.
         */
        val curatedArabCountryStations: List<RadioStation> = listOf(
            RadioStation(
                id = "country_eg_cairo",
                name = "إذاعة القرآن الكريم من القاهرة",
                streamUrl = "https://stream.radiojar.com/8s5u5tpdtwzuv",
                category = RadioCategory.COUNTRIES,
                countryName = "مصر",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_sa_official",
                name = "إذاعة القرآن الكريم - المملكة العربية السعودية",
                streamUrl = "https://stream.radiojar.com/0tpy1h0kxtzuv",
                category = RadioCategory.COUNTRIES,
                countryName = "السعودية",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_sa_makkah",
                name = "إذاعة القرآن الكريم - مكة المكرمة",
                streamUrl = "https://stream.radiojar.com/4wqre23fytzuv",
                category = RadioCategory.COUNTRIES,
                countryName = "السعودية",
                riwayahOrStyle = "الحرم المكي الشريف"
            ),
            RadioStation(
                id = "country_ae_sharjah",
                name = "إذاعة القرآن الكريم من الشارقة",
                streamUrl = "https://l3.itworkscdn.net/smcquranlive/quranradiolive/icecast.audio",
                category = RadioCategory.COUNTRIES,
                countryName = "الإمارات",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_kw_official",
                name = "إذاعة القرآن الكريم - دولة الكويت",
                streamUrl = "https://radio.mp3islam.com/listen/quran_radio/radio.mp3",
                category = RadioCategory.COUNTRIES,
                countryName = "الكويت",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_om_official",
                name = "إذاعة القرآن الكريم - سلطنة عُمان",
                streamUrl = "https://partwota.cdn.mgmlcdn.com/quranrdoorg/quranrdo.stream_aac/chunklist.m3u8",
                category = RadioCategory.COUNTRIES,
                countryName = "سلطنة عُمان",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_jo_official",
                name = "إذاعة القرآن الكريم - الأردن",
                streamUrl = "https://jrtv-live.ercdn.net/jrradio/quranradio.m3u8",
                category = RadioCategory.COUNTRIES,
                countryName = "الأردن",
                riwayahOrStyle = "البث الرسمي المباشر"
            ),
            RadioStation(
                id = "country_dz_official",
                name = "إذاعة القرآن الكريم - الجزائر",
                streamUrl = "https://webradio1.tda.dz:8001/Coran_64K.mp3",
                category = RadioCategory.COUNTRIES,
                countryName = "الجزائر",
                riwayahOrStyle = "الإذاعة الوطنية الرسمية"
            ),
            RadioStation(
                id = "country_tn_zitouna",
                name = "إذاعة الزيتونة للقرآن الكريم - تونس",
                streamUrl = "https://radio.radiotunisienne.tn/radiozaitouna",
                category = RadioCategory.COUNTRIES,
                countryName = "تونس",
                riwayahOrStyle = "الإذاعة الوطنية التونسية"
            ),
            RadioStation(
                id = "country_ye_sanaa",
                name = "إذاعة القرآن الكريم - صنعاء",
                streamUrl = "https://halo.streamerr.co/listen/quran_kareem/radio.mp3",
                category = RadioCategory.COUNTRIES,
                countryName = "اليمن",
                riwayahOrStyle = "بث مباشر"
            )
        )

        /**
         * Fallback reciter streams when remote API is unavailable offline.
         */
        val fallbackReciterStations: List<RadioStation> = listOf(
            RadioStation(
                id = "reciter_minshawi",
                name = "محمد صديق المنشاوي",
                streamUrl = "https://radio.mp3islam.com/listen/minshawi/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "المرتل • حفص عن عاصم"
            ),
            RadioStation(
                id = "reciter_abdulbasit",
                name = "عبد الباسط عبد الصمد",
                streamUrl = "https://radio.mp3islam.com/listen/abdulbasit/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "المجود والمرتل"
            ),
            RadioStation(
                id = "reciter_alafasy",
                name = "مشاري راشد العفاسي",
                streamUrl = "https://radio.mp3islam.com/listen/mishary/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "المرتل • حفص عن عاصم"
            ),
            RadioStation(
                id = "reciter_sudais",
                name = "عبد الرحمن السديس",
                streamUrl = "https://radio.mp3islam.com/listen/sudais/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "إمام الحرم المكي"
            ),
            RadioStation(
                id = "reciter_shuraim",
                name = "سعود الشريم",
                streamUrl = "https://radio.mp3islam.com/listen/alshuraim/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "تلاوات خاشعة"
            ),
            RadioStation(
                id = "reciter_maher",
                name = "ماهر المعيقلي",
                streamUrl = "https://radio.mp3islam.com/listen/maher/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "إمام الحرم المكي"
            ),
            RadioStation(
                id = "reciter_dosari",
                name = "ياسر الدوسري",
                streamUrl = "https://radio.mp3islam.com/listen/yaser/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "إمام الحرم المكي"
            ),
            RadioStation(
                id = "reciter_huthaifi",
                name = "علي بن عبد الرحمن الحذيفي",
                streamUrl = "https://radio.mp3islam.com/listen/alhuthaifi/radio.mp3",
                category = RadioCategory.RECITERS,
                riwayahOrStyle = "إمام المسجد النبوي"
            )
        )

        fun classifyRawStation(dto: RawRadioDto): RadioStation {
            val cleanName = dto.name.replace("***", "").trim()
            val normName = ArabicTextUtils.normalizeForSearch(cleanName)

            val matchedCountry = COUNTRY_RULES.firstOrNull { (keywords, _) ->
                keywords.any { kw -> normName.contains(ArabicTextUtils.normalizeForSearch(kw)) }
            }?.second

            val isGeneralOrCountry = matchedCountry != null ||
                GENERAL_NON_RECITER_KEYWORDS.any { kw ->
                    normName.contains(ArabicTextUtils.normalizeForSearch(kw))
                }

            val detectedRiwayah = KNOWN_RIWAYAT.firstOrNull { r ->
                normName.contains(ArabicTextUtils.normalizeForSearch(r))
            }

            val category = if (isGeneralOrCountry) RadioCategory.COUNTRIES else RadioCategory.RECITERS
            val fallbackLabel = when {
                matchedCountry != null -> "بث رسمي مباشر"
                category == RadioCategory.COUNTRIES -> "إذاعة قرآنية عامة"
                detectedRiwayah != null -> detectedRiwayah
                else -> "تلاوة متواصلة على مدار الساعة"
            }

            return RadioStation(
                id = "mp3q_${dto.id}",
                name = cleanName,
                streamUrl = dto.url,
                imageUrl = dto.imageUrl,
                category = category,
                countryName = matchedCountry ?: if (category == RadioCategory.COUNTRIES) "إذاعات عامة" else null,
                riwayahOrStyle = detectedRiwayah ?: if (category == RadioCategory.RECITERS) fallbackLabel else fallbackLabel,
                recentDate = dto.recentDate
            )
        }

        fun mergeCuratedAndRemote(remote: List<RadioStation>): List<RadioStation> {
            val result = ArrayList<RadioStation>(curatedArabCountryStations.size + remote.size)
            val seenUrls = HashSet<String>()
            val seenNames = HashSet<String>()

            fun addIfUnique(station: RadioStation) {
                val urlKey = station.streamUrl.trim().trimEnd('/').lowercase()
                val nameKey = ArabicTextUtils.normalizeForSearch(station.name)
                if (urlKey !in seenUrls && nameKey !in seenNames) {
                    seenUrls.add(urlKey)
                    seenNames.add(nameKey)
                    result.add(station)
                }
            }

            curatedArabCountryStations.forEach(::addIfUnique)
            remote.forEach(::addIfUnique)
            return result
        }

        fun filterStations(
            stations: List<RadioStation>,
            category: RadioCategory,
            favoriteIds: Set<String>,
            query: String,
            selectedCountry: String? = null
        ): List<RadioStation> {
            val baseList = when (category) {
                RadioCategory.COUNTRIES -> stations.filter {
                    it.category == RadioCategory.COUNTRIES &&
                        (selectedCountry == null || it.countryName == selectedCountry)
                }
                RadioCategory.RECITERS -> stations.filter { it.category == RadioCategory.RECITERS }
                RadioCategory.FAVORITES -> stations.filter { it.id in favoriteIds }
            }

            val normQuery = ArabicTextUtils.normalizeForSearch(query)
            if (normQuery.isBlank()) return baseList

            return baseList.filter { station ->
                ArabicTextUtils.normalizeForSearch(station.name).contains(normQuery) ||
                    (station.countryName?.let { ArabicTextUtils.normalizeForSearch(it).contains(normQuery) } == true) ||
                    (station.riwayahOrStyle?.let { ArabicTextUtils.normalizeForSearch(it).contains(normQuery) } == true)
            }
        }
    }
}
