package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CustomQuestion
import com.example.data.model.ExamCategory
import com.example.data.model.LeaderboardEntry
import com.example.data.model.TestAttempt
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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

class BiharExamRepository(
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
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/attempts"
        emitAll(
            db.collection("users").document(uid).collection("attempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomQuestions(userId: String): Flow<List<CustomQuestion>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/custom_questions"
        emitAll(
            db.collection("users").document(uid).collection("custom_questions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CustomQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "public")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.totalPoints }
                                .thenByDescending { it.averageScorePercent }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(displayNameInput: String): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            val sanitizedName = displayNameInput.trim().ifBlank { "Bihar Aspirant" }.take(60)
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to sanitizedName,
                        "targetExam" to ExamCategory.BPSC.title,
                        "roleLabel" to "Student",
                        "testsCompleted" to 0L,
                        "bestScorePercent" to 0L,
                        "averageScorePercent" to 0L,
                        "totalCorrect" to 0L,
                        "totalAnswered" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val lbRef = db.collection("leaderboard").document(uid)
            docPath = lbRef.path
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to sanitizedName,
                        "targetExam" to ExamCategory.BPSC.title,
                        "testsCompleted" to 0L,
                        "bestScorePercent" to 0L,
                        "averageScorePercent" to 0L,
                        "totalPoints" to 0L,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String,
        targetExam: String,
        roleLabel: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            require(ExamCategory.entries.any { it.title == targetExam }) { "Invalid exam category" }
            require(roleLabel == "Student" || roleLabel == "Educator") { "Invalid role" }

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "targetExam" to targetExam,
                    "roleLabel" to roleLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            docPath = lbRef.path
            val lbSnap = lbRef.get().await()
            if (lbSnap.exists()) {
                lbRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "targetExam" to targetExam,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "targetExam" to targetExam,
                        "testsCompleted" to 0L,
                        "bestScorePercent" to 0L,
                        "averageScorePercent" to 0L,
                        "totalPoints" to 0L,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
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

    suspend fun recordTestAttempt(
        userId: String,
        testId: String,
        testTitle: String,
        examCategory: String,
        subject: String,
        totalQuestions: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        scorePercent: Int,
        durationSeconds: Int
    ): Result<Unit> {
        var docPath = "users/$userId/attempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(totalQuestions in 1..200)
            require(correctCount + wrongCount + skippedCount == totalQuestions)
            require(scorePercent in 0..100)

            val attemptRef = db.collection("users").document(uid).collection("attempts").document()
            docPath = attemptRef.path
            val attemptPayload = mapOf(
                "userId" to uid,
                "testId" to testId.take(80),
                "testTitle" to testTitle.take(100),
                "examCategory" to examCategory.take(50),
                "subject" to subject.take(50),
                "totalQuestions" to totalQuestions.toLong(),
                "correctCount" to correctCount.toLong(),
                "wrongCount" to wrongCount.toLong(),
                "skippedCount" to skippedCount.toLong(),
                "scorePercent" to scorePercent.toLong(),
                "durationSeconds" to durationSeconds.coerceIn(0, 14400).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            attemptRef.set(attemptPayload).await()

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val existingUserSnap = userRef.get().await()
            val prevTests = existingUserSnap.getLong("testsCompleted") ?: 0L
            val prevBest = existingUserSnap.getLong("bestScorePercent") ?: 0L
            val prevAvg = existingUserSnap.getLong("averageScorePercent") ?: 0L
            val prevCorrect = existingUserSnap.getLong("totalCorrect") ?: 0L
            val prevAnswered = existingUserSnap.getLong("totalAnswered") ?: 0L
            val displayName = existingUserSnap.getString("displayName")?.ifBlank { null } ?: "Bihar Aspirant"
            val targetExam = existingUserSnap.getString("targetExam")?.ifBlank { null } ?: ExamCategory.BPSC.title

            val newTests = prevTests + 1L
            val newBest = maxOf(prevBest, scorePercent.toLong())
            val newAvg = ((prevAvg * prevTests) + scorePercent.toLong()) / newTests
            val newCorrect = prevCorrect + correctCount.toLong()
            val newAnswered = prevAnswered + (correctCount + wrongCount).toLong()

            if (existingUserSnap.exists()) {
                userRef.update(
                    mapOf(
                        "testsCompleted" to newTests,
                        "bestScorePercent" to newBest,
                        "averageScorePercent" to newAvg,
                        "totalCorrect" to newCorrect,
                        "totalAnswered" to newAnswered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "targetExam" to targetExam,
                        "roleLabel" to "Student",
                        "testsCompleted" to newTests,
                        "bestScorePercent" to newBest,
                        "averageScorePercent" to newAvg,
                        "totalCorrect" to newCorrect,
                        "totalAnswered" to newAnswered,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val lbRef = db.collection("leaderboard").document(uid)
            docPath = lbRef.path
            val lbSnap = lbRef.get().await()
            val prevPoints = lbSnap.getLong("totalPoints") ?: 0L
            val earnedPoints = (correctCount * 10L) + scorePercent.toLong()
            val newPoints = prevPoints + earnedPoints

            if (lbSnap.exists()) {
                lbRef.update(
                    mapOf(
                        "displayName" to displayName,
                        "targetExam" to targetExam,
                        "testsCompleted" to newTests,
                        "bestScorePercent" to newBest,
                        "averageScorePercent" to newAvg,
                        "totalPoints" to newPoints,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "targetExam" to targetExam,
                        "testsCompleted" to newTests,
                        "bestScorePercent" to newBest,
                        "averageScorePercent" to newAvg,
                        "totalPoints" to newPoints,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomQuestion(
        userId: String,
        examCategory: String,
        subject: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String?
    ): Result<Unit> {
        var docPath = "users/$userId/custom_questions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanQuestion = questionText.trim().take(500)
            require(cleanQuestion.length >= 5) { "Question must be at least 5 characters." }
            require(options.size == 4 && options.all { it.trim().isNotEmpty() }) { "Provide 4 valid options." }
            require(correctIndex in 0..3) { "Select the correct option." }
            require(ExamCategory.entries.any { it.title == examCategory }) { "Invalid exam category" }

            val qRef = db.collection("users").document(uid).collection("custom_questions").document()
            docPath = qRef.path
            val cleanExplanation = explanation?.trim()?.take(500)?.ifBlank { null }
            val payload = mapOf(
                "userId" to uid,
                "examCategory" to examCategory,
                "subject" to subject.trim().take(50),
                "questionText" to cleanQuestion,
                "options" to options.map { it.trim().take(160) },
                "correctIndex" to correctIndex.toLong(),
                "explanation" to cleanExplanation,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            qRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomQuestion(userId: String, questionId: String): Result<Unit> {
        var docPath = "users/$userId/custom_questions/$questionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(questionId.isNotBlank())
            val qRef = db.collection("users").document(uid).collection("custom_questions").document(questionId)
            docPath = qRef.path
            qRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
