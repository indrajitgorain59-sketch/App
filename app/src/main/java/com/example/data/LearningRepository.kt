package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Course
import com.example.model.CourseBookmark
import com.example.model.CourseEnrollment
import com.example.model.Lesson
import com.example.model.StudyNote
import com.example.model.UserProfile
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

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeEnrollments(userId: String): Flow<List<CourseEnrollment>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/enrollments"
        emitAll(
            db.collection("users").document(userId).collection("enrollments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CourseEnrollment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeBookmarks(userId: String): Flow<List<CourseBookmark>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CourseBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamError(
        error: Throwable,
        opType: OperationType,
        path: String,
        expectedUserId: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUserId) {
            handleFirestoreError(exceptionToLog, opType, path)
        }
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "Learner" }.take(80)
                val safeEmail = email.trim().take(120)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "dailyGoalMinutes" to 25L,
                    "streakDays" to 1L,
                    "totalMinutesLearned" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeEmail.isNotEmpty()) {
                    payload["email"] = safeEmail
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(userId: String, dailyGoalMinutes: Int): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val boundedGoal = dailyGoalMinutes.coerceIn(5, 240).toLong()
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "dailyGoalMinutes" to boundedGoal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun enrollInCourse(userId: String, course: Course): Result<Unit> {
        val path = "users/$userId/enrollments/${course.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("enrollments").document(course.id)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val firstLessonId = course.allLessons.firstOrNull()?.id ?: ""
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to course.id.take(64),
                    "courseTitle" to course.title.take(140),
                    "completedLessonIds" to emptyList<String>(),
                    "lastLessonId" to firstLessonId.take(64),
                    "quizBestScore" to 0L,
                    "quizAttempts" to 0L,
                    "progressPercent" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonCompletion(
        userId: String,
        course: Course,
        lesson: Lesson,
        currentEnrollment: CourseEnrollment?
    ): Result<Boolean> {
        val path = "users/$userId/enrollments/${course.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("enrollments").document(course.id)

            val existingIds = currentEnrollment?.completedLessonIds ?: emptyList()
            val wasCompleted = lesson.id in existingIds
            val updatedIds = if (wasCompleted) {
                existingIds.filterNot { it == lesson.id }
            } else {
                (existingIds + lesson.id).distinct().take(100)
            }
            val totalCount = course.totalLessonsCount.coerceAtLeast(1)
            val progress = ((updatedIds.size * 100) / totalCount).coerceIn(0, 100).toLong()

            if (currentEnrollment == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to course.id.take(64),
                    "courseTitle" to course.title.take(140),
                    "completedLessonIds" to updatedIds,
                    "lastLessonId" to lesson.id.take(64),
                    "quizBestScore" to 0L,
                    "quizAttempts" to 0L,
                    "progressPercent" to progress,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedLessonIds" to updatedIds,
                        "lastLessonId" to lesson.id.take(64),
                        "progressPercent" to progress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!wasCompleted) {
                // Increment totalMinutesLearned on user profile safely
                val userRef = db.collection("users").document(uid)
                val userSnap = userRef.get().await()
                if (userSnap.exists()) {
                    val currentMinutes = userSnap.getLong("totalMinutesLearned") ?: 0L
                    val newMinutes = (currentMinutes + lesson.durationMinutes.toLong()).coerceAtMost(1_000_000L)
                    userRef.update(
                        mapOf(
                            "totalMinutesLearned" to newMinutes,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(!wasCompleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLastOpenedLesson(
        userId: String,
        course: Course,
        lessonId: String
    ): Result<Unit> {
        val path = "users/$userId/enrollments/${course.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
                .collection("enrollments").document(course.id)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "lastLessonId" to lessonId.take(64),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizScore(
        userId: String,
        course: Course,
        scorePercent: Int,
        currentEnrollment: CourseEnrollment?
    ): Result<Unit> {
        val path = "users/$userId/enrollments/${course.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val boundedScore = scorePercent.coerceIn(0, 100).toLong()
            val docRef = db.collection("users").document(uid)
                .collection("enrollments").document(course.id)

            if (currentEnrollment == null) {
                val firstLessonId = course.allLessons.firstOrNull()?.id ?: ""
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to course.id.take(64),
                    "courseTitle" to course.title.take(140),
                    "completedLessonIds" to emptyList<String>(),
                    "lastLessonId" to firstLessonId.take(64),
                    "quizBestScore" to boundedScore,
                    "quizAttempts" to 1L,
                    "progressPercent" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val best = maxOf(currentEnrollment.quizBestScore, boundedScore).coerceIn(0L, 100L)
                val attempts = (currentEnrollment.quizAttempts + 1L).coerceAtMost(1000L)
                docRef.update(
                    mapOf(
                        "quizBestScore" to best,
                        "quizAttempts" to attempts,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        userId: String,
        courseId: String,
        currentlyBookmarked: Boolean
    ): Result<Boolean> {
        val path = "users/$userId/bookmarks/$courseId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(courseId.isNotBlank()) { "Course ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("bookmarks").document(courseId)
            if (currentlyBookmarked) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(64),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudyNote(
        userId: String,
        course: Course,
        lesson: Lesson,
        content: String,
        existingNoteId: String? = null
    ): Result<Unit> {
        val trimmed = content.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 1000) {
            "Study note must be between 1 and 1000 characters."
        }
        val path = "users/$userId/notes/${existingNoteId ?: "new"}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val notesCol = db.collection("users").document(uid).collection("notes")
            if (existingNoteId.isNullOrBlank()) {
                val docRef = notesCol.document()
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to course.id.take(64),
                    "courseTitle" to course.title.take(140),
                    "lessonId" to lesson.id.take(64),
                    "lessonTitle" to lesson.title.take(140),
                    "content" to trimmed,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                notesCol.document(existingNoteId).update(
                    mapOf(
                        "content" to trimmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(noteId.isNotBlank()) { "Note ID must not be blank" }
            db.collection("users").document(uid)
                .collection("notes").document(noteId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
