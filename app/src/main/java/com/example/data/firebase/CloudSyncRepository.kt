package com.example.data.firebase

import com.example.data.model.AyahNote
import com.example.data.model.BookmarkType
import com.example.data.model.FavoriteAyah
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingProgress
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل المزامنة السحابية.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeReadingProgress(userId: String): Flow<ReadingProgress?> = flow {
        require(userId.isNotBlank())
        val path = "reading_progress/$userId"
        emitAll(
            db.collection("reading_progress").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(ReadingProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteAyah>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FavoriteAyah::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeNotes(userId: String): Flow<List<AyahNote>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AyahNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureUserInitialized(
        displayName: String,
        email: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val userPath = "users/${uid ?: "unauthenticated"}"
        val progressPath = "reading_progress/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val userRef = db.collection("users").document(activeUid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val profile = UserProfile(
                    userId = activeUid,
                    displayName = displayName.ifBlank { "قارئ القرآن" },
                    email = email,
                    khatmahTargetDays = 30L,
                    preferredReciterId = "ar.alafasy",
                    readerTheme = ReaderTheme.DARK_LUXURY.name,
                    fontSizeSp = 24L
                )
                userRef.set(profile.toCreateMap()).await()
            }

            val progressRef = db.collection("reading_progress").document(activeUid)
            val progressSnap = progressRef.get().await()
            if (!progressSnap.exists()) {
                val initial = ReadingProgress(
                    userId = activeUid,
                    lastSurahNumber = 2L,
                    lastSurahName = "البقرة",
                    lastAyahNumber = 286L,
                    lastPageNumber = 49L,
                    khatmahTargetDays = 30L,
                    khatmahProgressPercent = 8L,
                    pagesReadToday = 4L,
                    totalPagesRead = 49L,
                    streakCount = 1L
                )
                progressRef.set(initial.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$userPath / $progressPath")
            Result.failure(e)
        }
    }

    suspend fun updateReadingProgress(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        khatmahTargetDays: Int,
        pagesReadToday: Int,
        totalPagesRead: Int,
        streakCount: Int
    ): Result<Unit> {
        var docPath = "reading_progress/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("reading_progress").document(uid)
            docPath = ref.path
            val safePage = pageNumber.coerceIn(1, 604)
            val progressPercent = ((safePage / 604.0) * 100.0).toInt().coerceIn(0, 100)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val created = ReadingProgress(
                    userId = uid,
                    lastSurahNumber = surahNumber.toLong().coerceIn(1L, 114L),
                    lastSurahName = surahName.take(80),
                    lastAyahNumber = ayahNumber.toLong().coerceIn(1L, 286L),
                    lastPageNumber = safePage.toLong(),
                    khatmahTargetDays = khatmahTargetDays.toLong().coerceIn(1L, 365L),
                    khatmahProgressPercent = progressPercent.toLong(),
                    pagesReadToday = pagesReadToday.toLong().coerceIn(0L, 604L),
                    totalPagesRead = totalPagesRead.toLong().coerceIn(0L, 100_000L),
                    streakCount = streakCount.toLong().coerceIn(0L, 10_000L)
                )
                ref.set(created.toCreateMap()).await()
            } else {
                ref.update(
                    mapOf(
                        "lastSurahNumber" to surahNumber.toLong().coerceIn(1L, 114L),
                        "lastSurahName" to surahName.ifBlank { "الفاتحة" }.take(80),
                        "lastAyahNumber" to ayahNumber.toLong().coerceIn(1L, 286L),
                        "lastPageNumber" to safePage.toLong(),
                        "khatmahTargetDays" to khatmahTargetDays.toLong().coerceIn(1L, 365L),
                        "khatmahProgressPercent" to progressPercent.toLong(),
                        "pagesReadToday" to pagesReadToday.toLong().coerceIn(0L, 604L),
                        "totalPagesRead" to totalPagesRead.toLong().coerceIn(0L, 100_000L),
                        "streakCount" to streakCount.toLong().coerceIn(0L, 10_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        khatmahTargetDays: Int? = null,
        preferredReciterId: String? = null,
        readerTheme: ReaderTheme? = null,
        fontSizeSp: Int? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val updates = buildMap<String, Any> {
                khatmahTargetDays?.let { put("khatmahTargetDays", it.toLong().coerceIn(1L, 365L)) }
                preferredReciterId?.let { put("preferredReciterId", it.take(60)) }
                readerTheme?.let { put("readerTheme", it.toCloudThemeName()) }
                fontSizeSp?.let { put("fontSizeSp", it.toLong().coerceIn(14L, 38L)) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveFavorite(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        ayahText: String,
        bookmarkType: BookmarkType
    ): Result<Unit> {
        val docId = "${surahNumber}_$ayahNumber"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("favorites").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "bookmarkType" to bookmarkType.name,
                        "ayahText" to ayahText.ifBlank { "آية كريمة" }.take(4000),
                        "pageNumber" to pageNumber.toLong().coerceIn(1L, 604L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val fav = FavoriteAyah(
                    userId = uid,
                    surahNumber = surahNumber.toLong(),
                    surahName = surahName,
                    ayahNumber = ayahNumber.toLong(),
                    pageNumber = pageNumber.toLong(),
                    ayahText = ayahText,
                    bookmarkType = bookmarkType.name
                )
                ref.set(fav.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFavorite(favoriteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$favoriteId"
        return try {
            val uid = requireUserId()
            require(favoriteId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("favorites").document(favoriteId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveNote(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String,
        noteText: String,
        tag: String = "تدبر"
    ): Result<Unit> {
        val docId = "note_${surahNumber}_${ayahNumber}_${System.currentTimeMillis()}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$docId"
        return try {
            val uid = requireUserId()
            val trimmed = noteText.trim()
            require(trimmed.isNotEmpty() && trimmed.length <= 2000) { "يرجى كتابة خاطرة بين 1 و 2000 حرف" }
            val ref = db.collection("users").document(uid).collection("notes").document(docId)
            docPath = ref.path
            val note = AyahNote(
                userId = uid,
                surahNumber = surahNumber.toLong(),
                surahName = surahName,
                ayahNumber = ayahNumber.toLong(),
                ayahText = ayahText,
                noteText = trimmed,
                tag = tag.ifBlank { "تدبر" }.take(50)
            )
            ref.set(note.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("notes").document(noteId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
