package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "قارئ القرآن",
    val email: String = "",
    val khatmahTargetDays: Long = 30L,
    val preferredReciterId: String = "ar.alafasy",
    val readerTheme: String = ReaderTheme.DARK_LUXURY.name,
    val fontSizeSp: Long = 24L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun themeEnum(): ReaderTheme = ReaderTheme.fromRaw(readerTheme)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("displayName", displayName.ifBlank { "قارئ القرآن" }.take(100))
        if (email.isNotBlank()) put("email", email.take(160))
        put("khatmahTargetDays", khatmahTargetDays.coerceIn(1L, 365L))
        put("preferredReciterId", preferredReciterId.ifBlank { "ar.alafasy" }.take(60))
        put("readerTheme", ReaderTheme.fromRaw(readerTheme).toCloudThemeName())
        put("fontSizeSp", fontSizeSp.coerceIn(14L, 38L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class ReadingProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lastSurahNumber: Long = 1L,
    val lastSurahName: String = "الفاتحة",
    val lastAyahNumber: Long = 1L,
    val lastPageNumber: Long = 1L,
    val khatmahTargetDays: Long = 30L,
    val khatmahProgressPercent: Long = 1L,
    val surahProgressPercent: Long = 0L,
    val pagesReadToday: Long = 0L,
    val totalPagesRead: Long = 0L,
    val streakCount: Long = 1L,
    val lastReadTimeMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveSurahProgressPercent(surahAyahCount: Int): Int {
        if (surahProgressPercent > 0L) return surahProgressPercent.toInt().coerceIn(0, 100)
        val total = surahAyahCount.coerceAtLeast(1)
        return ((lastAyahNumber.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(1, 100)
    }

    fun effectiveLastReadTimeMillis(): Long =
        lastReadTimeMillis.takeIf { it > 0L }
            ?: updatedAt?.toDate()?.time
            ?: createdAt?.toDate()?.time
            ?: 0L

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "lastSurahNumber" to lastSurahNumber.coerceIn(1L, 114L),
        "lastSurahName" to lastSurahName.ifBlank { "الفاتحة" }.take(80),
        "lastAyahNumber" to lastAyahNumber.coerceIn(1L, 286L),
        "lastPageNumber" to lastPageNumber.coerceIn(1L, 604L),
        "khatmahTargetDays" to khatmahTargetDays.coerceIn(1L, 365L),
        "khatmahProgressPercent" to khatmahProgressPercent.coerceIn(0L, 100L),
        "surahProgressPercent" to surahProgressPercent.coerceIn(0L, 100L),
        "pagesReadToday" to pagesReadToday.coerceIn(0L, 604L),
        "totalPagesRead" to totalPagesRead.coerceIn(0L, 100_000L),
        "streakCount" to streakCount.coerceIn(0L, 10_000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FavoriteAyah(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "الفاتحة",
    val ayahNumber: Long = 1L,
    val pageNumber: Long = 1L,
    val ayahText: String = "",
    val bookmarkType: String = BookmarkType.FAVORITE.name,
    val note: String = "",
    val colorTag: String = "",
    val pageLevel: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): BookmarkType = BookmarkType.fromRaw(bookmarkType)

    fun colorTagEnum(): BookmarkColorTag =
        BookmarkColorTag.fromRaw(colorTag.ifBlank { null }, typeEnum())

    fun effectiveCreatedAtMillis(): Long =
        createdAtMillis.takeIf { it > 0L }
            ?: createdAt?.toDate()?.time
            ?: updatedAtMillis.takeIf { it > 0L }
            ?: updatedAt?.toDate()?.time
            ?: 0L

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("surahNumber", surahNumber.coerceIn(1L, 114L))
        put("surahName", surahName.ifBlank { "الفاتحة" }.take(80))
        put("ayahNumber", ayahNumber.coerceIn(1L, 286L))
        put("pageNumber", pageNumber.coerceIn(1L, 604L))
        put("ayahText", ayahText.ifBlank { "آية كريمة" }.take(4000))
        put("bookmarkType", BookmarkType.fromRaw(bookmarkType).name)
        val trimmedNote = note.trim().take(500)
        if (trimmedNote.isNotEmpty()) put("note", trimmedNote)
        put("colorTag", colorTagEnum().name)
        put("pageLevel", pageLevel)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AyahNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "الفاتحة",
    val ayahNumber: Long = 1L,
    val ayahText: String = "",
    val noteText: String = "",
    val tag: String = "تدبر",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "surahNumber" to surahNumber.coerceIn(1L, 114L),
        "surahName" to surahName.ifBlank { "الفاتحة" }.take(80),
        "ayahNumber" to ayahNumber.coerceIn(1L, 286L),
        "ayahText" to ayahText.ifBlank { "آية كريمة" }.take(4000),
        "noteText" to noteText.trim().take(2000),
        "tag" to tag.ifBlank { "تدبر" }.take(50),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
