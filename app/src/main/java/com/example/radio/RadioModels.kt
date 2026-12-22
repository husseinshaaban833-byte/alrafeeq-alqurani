package com.example.radio

enum class RadioCategory(val title: String) {
    COUNTRIES("إذاعات الدول"),
    RECITERS("إذاعات القراء"),
    FAVORITES("المفضلة")
}

enum class RadioPlaybackStatus(val arabicLabel: String) {
    IDLE("متوقف"),
    LOADING("جاري التحميل..."),
    PLAYING("مباشر"),
    PAUSED("متوقف مؤقتاً"),
    ERROR("غير متاح حالياً")
}

data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val imageUrl: String? = null,
    val category: RadioCategory = RadioCategory.RECITERS,
    val countryName: String? = null,
    val riwayahOrStyle: String? = null,
    val recentDate: String? = null,
    val fallbackUrls: List<String> = emptyList()
) {
    /**
     * Ordered, de-duplicated candidate stream URLs starting with [streamUrl].
     */
    fun allStreamUrls(): List<String> {
        val seen = LinkedHashSet<String>()
        fun addNormalized(raw: String) {
            val cleaned = raw.trim()
            if (cleaned.isNotBlank() &&
                (cleaned.startsWith("https://", ignoreCase = true) ||
                    cleaned.startsWith("http://", ignoreCase = true))
            ) {
                seen.add(cleaned)
            }
        }
        addNormalized(streamUrl)
        fallbackUrls.forEach(::addNormalized)
        return seen.toList()
    }

    fun displaySubtitle(): String = buildList {
        countryName?.takeIf { it.isNotBlank() }?.let { add(it) }
        riwayahOrStyle?.takeIf { it.isNotBlank() }?.let { add(it) }
        if (isEmpty()) {
            add(
                if (category == RadioCategory.COUNTRIES) "إذاعة قرآنية مباشرة"
                else "تلاوة قرآنية متواصلة"
            )
        }
    }.joinToString(" • ")
}

data class RadioCatalogResult(
    val stations: List<RadioStation>,
    val apiErrorMessage: String? = null,
    val isFromRemoteApi: Boolean = false
)
