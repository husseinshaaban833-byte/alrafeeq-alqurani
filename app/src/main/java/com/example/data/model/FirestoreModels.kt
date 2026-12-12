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
    val lastSurahNumber: Long = 2L,
    val lastSurahName: String = "البقرة",
    val lastAyahNumber: Long = 286L,
    val lastPageNumber: Long = 49L,
    val khatmahTargetDays: Long = 30L,
    val khatmahProgressPercent: Long = 8L,
    val pagesReadToday: Long = 4L,
    val totalPagesRead: Long = 49L,
    val streakCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "lastSurahNumber" to lastSurahNumber.coerceIn(1L, 114L),
        "lastSurahName" to lastSurahName.ifBlank { "الفاتحة" }.take(80),
        "lastAyahNumber" to lastAyahNumber.coerceIn(1L, 286L),
        "lastPageNumber" to lastPageNumber.coerceIn(1L, 604L),
        "khatmahTargetDays" to khatmahTargetDays.coerceIn(1L, 365L),
        "khatmahProgressPercent" to khatmahProgressPercent.coerceIn(0L, 100L),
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): BookmarkType = BookmarkType.fromRaw(bookmarkType)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "surahNumber" to surahNumber.coerceIn(1L, 114L),
        "surahName" to surahName.ifBlank { "الفاتحة" }.take(80),
        "ayahNumber" to ayahNumber.coerceIn(1L, 286L),
        "pageNumber" to pageNumber.coerceIn(1L, 604L),
        "ayahText" to ayahText.ifBlank { "آية كريمة" }.take(4000),
        "bookmarkType" to BookmarkType.fromRaw(bookmarkType).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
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
