package com.example.radio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class RawRadioDto(
    val id: String,
    val name: String,
    val url: String,
    val imageUrl: String?,
    val recentDate: String?
)

class RadioApiService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build(),
    private val endpointUrls: List<String> = DEFAULT_ENDPOINTS
) {
    suspend fun fetchRadiosJson(): String = withContext(Dispatchers.IO) {
        var lastError: Exception? = null
        for (url in endpointUrls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "QuranCompanionAndroid/1.0")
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

    companion object {
        val DEFAULT_ENDPOINTS = listOf(
            "https://mp3quran.net/api/v3/radios?language=ar",
            "https://www.mp3quran.net/api/_arabic/radios"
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
                val normalizedUrl = if (rawUrl.startsWith("http://")) {
                    "https://${rawUrl.removePrefix("http://")}"
                } else rawUrl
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
                        url = normalizedUrl,
                        imageUrl = img,
                        recentDate = recentDate
                    )
                )
            }
            return out
        }
    }
}
