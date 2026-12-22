package com.example.radio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class RawRadioDto(
    val id: String,
    val name: String,
    val url: String,
    val imageUrl: String?,
    val recentDate: String?,
    val fallbackUrl: String? = null
)

data class RadioBrowserStationDto(
    val id: String,
    val name: String,
    val streamUrl: String,
    val fallbackUrl: String? = null,
    val countryCode: String,
    val imageUrl: String? = null,
    val isLiveVerified: Boolean = false
)

class RadioApiService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build(),
    private val endpointUrls: List<String> = DEFAULT_ENDPOINTS,
    private val radioBrowserEndpoints: List<String> = DEFAULT_RADIO_BROWSER_ENDPOINTS
) {
    suspend fun fetchRadiosJson(): String = withContext(Dispatchers.IO) {
        var lastError: Exception? = null
        for (url in endpointUrls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code} from $url")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank() || !body.trimStart().startsWith("{")) {
                        throw IOException("Invalid JSON payload from $url")
                    }
                    // Validate structure eagerly before returning
                    val parsed = parseRadiosJson(body)
                    if (parsed.isEmpty()) {
                        throw IOException("Empty radios list from $url")
                    }
                    return@withContext body
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw IOException("تعذر الاتصال بخدمة الإذاعات القرآنية", lastError)
    }

    suspend fun fetchRadios(): List<RawRadioDto> = parseRadiosJson(fetchRadiosJson())

    /**
     * Fetches health-checked live Quran streams from Radio Browser directory.
     * Uses a tight timeout so it never stalls initial catalog loading.
     */
    suspend fun fetchRadioBrowserJson(): String = withContext(Dispatchers.IO) {
        val fastClient = client.newBuilder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
        var lastError: Exception? = null
        for (url in radioBrowserEndpoints) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .build()
                fastClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code} from $url")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank() || !body.trimStart().startsWith("[")) {
                        throw IOException("Invalid JSON array from $url")
                    }
                    return@withContext body
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw IOException("تعذر الوصول لدليل البث الاحتياطي", lastError)
    }

    companion object {
        private const val USER_AGENT = "QuranCompanionAndroid/1.0"

        val DEFAULT_ENDPOINTS = listOf(
            "https://mp3quran.net/api/v3/radios?language=ar",
            "https://www.mp3quran.net/api/_arabic/radios"
        )

        val DEFAULT_RADIO_BROWSER_ENDPOINTS = listOf(
            "https://de1.api.radio-browser.info/json/stations/search?tag=quran&hidebroken=true&order=clickcount&reverse=true&limit=80",
            "https://at1.api.radio-browser.info/json/stations/search?tag=quran&hidebroken=true&order=clickcount&reverse=true&limit=80",
            "https://nl1.api.radio-browser.info/json/stations/search?tag=quran&hidebroken=true&order=clickcount&reverse=true&limit=80"
        )

        private val ARAB_COUNTRY_CODE_SET = setOf(
            "EG", "SA", "KW", "AE", "OM", "JO", "DZ", "TN",
            "QA", "BH", "MA", "YE", "SD", "IQ", "PS", "LY", "LB", "SY", "MR"
        )

        fun parseRadiosJson(jsonString: String): List<RawRadioDto> {
            val root = JSONObject(jsonString)
            val radiosArray = root.optJSONArray("radios") ?: return emptyList()
            val out = ArrayList<RawRadioDto>(radiosArray.length())
            for (i in 0 until radiosArray.length()) {
                val obj = radiosArray.optJSONObject(i) ?: continue
                val id = obj.opt("id")?.toString()?.trim().orEmpty()
                val name = obj.optString("name", "").trim()
                val rawUrl = obj.optString("url", "").trim()
                if (id.isBlank() || name.isBlank() || rawUrl.isBlank()) continue
                val (primaryUrl, fallbackUrl) = if (rawUrl.startsWith("http://", ignoreCase = true)) {
                    val upgraded = "https://${rawUrl.substring(7)}"
                    upgraded to rawUrl
                } else {
                    rawUrl to null
                }
                val img = sequenceOf(
                    obj.optString("img", ""),
                    obj.optString("image", ""),
                    obj.optString("image_url", "")
                ).firstOrNull { it.isNotBlank() && it != "null" }
                val recentDate = obj.optString("recent_date", "").takeIf { it.isNotBlank() && it != "null" }
                out.add(
                    RawRadioDto(
                        id = id,
                        name = name,
                        url = primaryUrl,
                        imageUrl = img,
                        recentDate = recentDate,
                        fallbackUrl = fallbackUrl
                    )
                )
            }
            return out
        }

        fun parseRadioBrowserJson(jsonString: String): List<RadioBrowserStationDto> {
            val array = JSONArray(jsonString)
            val out = ArrayList<RadioBrowserStationDto>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val lastCheckOk = obj.optInt("lastcheckok", 0)
                if (lastCheckOk != 1) continue

                val countryCode = obj.optString("countrycode", "").trim().uppercase()
                if (countryCode !in ARAB_COUNTRY_CODE_SET) continue

                val resolved = obj.optString("url_resolved", "").trim()
                val rawUrl = obj.optString("url", "").trim()
                val bestUrl = resolved.ifBlank { rawUrl }
                if (!bestUrl.startsWith("https://", ignoreCase = true) &&
                    !bestUrl.startsWith("http://", ignoreCase = true)
                ) continue

                val alternate = rawUrl.takeIf {
                    it.isNotBlank() &&
                        !it.equals(bestUrl, ignoreCase = true) &&
                        (it.startsWith("https://", ignoreCase = true) ||
                            it.startsWith("http://", ignoreCase = true))
                }
                val name = obj.optString("name", "").trim()
                val uuid = obj.optString("stationuuid", "").trim().ifBlank { "rb_$i" }
                if (name.isBlank()) continue

                val favicon = obj.optString("favicon", "").trim()
                    .takeIf { it.startsWith("https://", ignoreCase = true) }

                out.add(
                    RadioBrowserStationDto(
                        id = uuid,
                        name = name,
                        streamUrl = bestUrl,
                        fallbackUrl = alternate,
                        countryCode = countryCode,
                        imageUrl = favicon,
                        isLiveVerified = true
                    )
                )
            }
            return out
        }
    }
}
