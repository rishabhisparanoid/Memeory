package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.FollowRecord
import com.example.data.model.PublicProfile
import com.example.data.model.QuizAttemptRecord
import com.example.data.model.ReadAffairRecord
import com.example.data.model.StudySessionRecord
import com.example.data.model.UpscRanks
import com.example.data.model.currentUtcDateString
import com.example.data.model.defaultUsernameFor
import com.example.data.model.sanitizeUsername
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

class UpscPulseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserInitialized(
        userId: String,
        displayName: String?,
        email: String?,
    ): Result<Unit> {
        val userDocPath = "users/$userId"
        val profileDocPath = "publicProfiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val safeEmail = email?.take(200)
                val userPayload = buildMap<String, Any> {
                    put("userId", uid)
                    if (!safeEmail.isNullOrBlank()) put("email", safeEmail)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(userPayload).await()
            }

            val profileRef = db.collection("publicProfiles").document(uid)
            val profileSnap = profileRef.get().await()
            val today = currentUtcDateString()
            if (!profileSnap.exists()) {
                val cleanName = (displayName?.trim()?.take(40)).takeUnless { it.isNullOrBlank() } ?: "UPSC Aspirant"
                val avatarIdx = (uid.hashCode().let { if (it < 0) -it else it }) % 12
                val defaultHandle = defaultUsernameFor(cleanName, uid)
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "username" to defaultHandle,
                    "bio" to "Preparing for UPSC CSE with daily visual current affairs & quizzes.",
                    "examsPreparing" to listOf("UPSC CSE"),
                    "daysStudied" to 1L,
                    "currentlyStudying" to "Intermediate • Polity & Daily Affairs",
                    "studyMinutesToday" to 0L,
                    "totalStudyMinutes" to 0L,
                    "lastStudyDate" to today,
                    "lastStudyRecordedAt" to FieldValue.serverTimestamp(),
                    "points" to 0L,
                    "readCount" to 0L,
                    "quizzesAnswered" to 0L,
                    "streakDays" to 1L,
                    "rankTitle" to UpscRanks.forPoints(0L).title,
                    "completedAffairIds" to emptyList<String>(),
                    "completedAffairTitles" to emptyList<String>(),
                    "avatarIndex" to avatarIdx.toLong(),
                    "avatarBase64" to "",
                    "discoverable" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                profileRef.set(profilePayload).await()
            } else {
                val backfill = mutableMapOf<String, Any>()
                if (!profileSnap.contains("username") || profileSnap.getString("username").isNullOrBlank()) {
                    val existingName = profileSnap.getString("displayName") ?: displayName
                    backfill["username"] = defaultUsernameFor(existingName, uid)
                }
                if (!profileSnap.contains("avatarBase64")) {
                    backfill["avatarBase64"] = ""
                }
                if (!profileSnap.contains("totalStudyMinutes")) {
                    backfill["totalStudyMinutes"] = 0L
                }
                if (!profileSnap.contains("lastStudyDate") || profileSnap.getString("lastStudyDate").isNullOrBlank()) {
                    backfill["lastStudyDate"] = today
                }
                if (!profileSnap.contains("lastStudyRecordedAt")) {
                    backfill["lastStudyRecordedAt"] = FieldValue.serverTimestamp()
                }
                if (backfill.isNotEmpty()) {
                    backfill["updatedAt"] = FieldValue.serverTimestamp()
                    profileRef.update(backfill).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$userDocPath / $profileDocPath")
            Result.failure(e)
        }
    }

    fun observeMyProfile(userId: String): Flow<PublicProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "publicProfiles/$uid"
        emitAll(
            db.collection("publicProfiles").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.GET, path, error)
                    throw error
                }
        )
    }

    fun observeDiscoverableProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.points }
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.LIST, path, error)
                    throw error
                }
        )
    }

    fun observeFollowing(userId: String): Flow<List<FollowRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/following"
        emitAll(
            db.collection("users").document(uid).collection("following")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.LIST, path, error)
                    throw error
                }
        )
    }

    fun observeReadAffairs(userId: String): Flow<List<ReadAffairRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/readAffairs"
        emitAll(
            db.collection("users").document(uid).collection("readAffairs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReadAffairRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.LIST, path, error)
                    throw error
                }
        )
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttemptRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/quizAttempts"
        emitAll(
            db.collection("users").document(uid).collection("quizAttempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(QuizAttemptRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.LIST, path, error)
                    throw error
                }
        )
    }

    fun observeStudySessions(userId: String): Flow<List<StudySessionRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/studySessions"
        emitAll(
            db.collection("users").document(uid).collection("studySessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudySessionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(uid, OperationType.LIST, path, error)
                    throw error
                }
        )
    }

    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        username: String,
        bio: String,
        examsPreparing: List<String>,
        currentlyStudying: String,
        avatarBase64: String,
    ): Result<Unit> {
        val path = "publicProfiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeName = displayName.trim().take(40).ifBlank { "UPSC Aspirant" }
            val safeUsername = sanitizeUsername(username)
            require(safeUsername.length in 3..24) {
                "Username must be 3 to 24 characters (lowercase letters, numbers, _ or .)."
            }
            val safeBio = bio.trim().take(200)
            val safeExams = examsPreparing.map { it.trim().take(30) }.filter { it.isNotBlank() }.distinct().take(8)
            val safeCurrently = currentlyStudying.trim().take(120)
            val safeAvatar = avatarBase64.take(80_000)

            db.collection("publicProfiles").document(uid)
                .update(
                    mapOf(
                        "displayName" to safeName,
                        "username" to safeUsername,
                        "bio" to safeBio,
                        "examsPreparing" to safeExams,
                        "currentlyStudying" to safeCurrently,
                        "avatarBase64" to safeAvatar,
                        "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun recordVerifiedStudyTime(
        userId: String,
        minutesDelta: Long,
        topic: String,
    ): Result<Boolean> {
        val profilePath = "publicProfiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeDelta = minutesDelta.coerceIn(1L, 5L)
            val safeTopic = topic.trim().take(120).ifBlank { "Daily Current Affairs" }
            val today = currentUtcDateString()

            val profileRef = db.collection("publicProfiles").document(uid)
            val snap = profileRef.get().await()
            if (!snap.exists()) return Result.success(false)

            val recordedAt = snap.getTimestamp("lastStudyRecordedAt")
            if (recordedAt != null) {
                val elapsedMillis = System.currentTimeMillis() - recordedAt.toDate().time
                if (elapsedMillis + 15_000L < safeDelta * 60_000L) {
                    return Result.success(false)
                }
            }

            val existingTotal = (snap.getLong("totalStudyMinutes") ?: 0L).coerceAtLeast(0L)
            val existingToday = (snap.getLong("studyMinutesToday") ?: 0L).coerceAtLeast(0L)
            val existingDays = (snap.getLong("daysStudied") ?: 1L).coerceAtLeast(1L)
            val existingStreak = (snap.getLong("streakDays") ?: 1L).coerceAtLeast(1L)
            val existingDate = snap.getString("lastStudyDate").orEmpty().ifBlank { today }

            val sameDay = today <= existingDate
            val targetDate = if (sameDay) existingDate else today
            val newTotal = (existingTotal + safeDelta).coerceAtMost(600_000L)
            val newToday = if (sameDay) (existingToday + safeDelta).coerceAtMost(1440L) else safeDelta
            val newDays = if (sameDay) existingDays else (existingDays + 1L).coerceAtMost(10_000L)
            val newStreak = if (sameDay) existingStreak else (existingStreak + 1L).coerceAtMost(10_000L)

            val sessionId = "session_${System.currentTimeMillis()}"
            db.collection("users").document(uid).collection("studySessions").document(sessionId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "minutes" to safeDelta,
                        "studyDate" to targetDate,
                        "topic" to safeTopic,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

            profileRef.update(
                mapOf(
                    "totalStudyMinutes" to newTotal,
                    "studyMinutesToday" to newToday,
                    "daysStudied" to newDays,
                    "streakDays" to newStreak,
                    "lastStudyDate" to targetDate,
                    "lastStudyRecordedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun markAffairCompleted(
        userId: String,
        affairId: String,
        title: String,
        paper: String,
        xpReward: Long,
        currentProfile: PublicProfile?,
    ): Result<Unit> {
        val readPath = "users/$userId/readAffairs/$affairId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeId = affairId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
            val safeTitle = title.trim().take(140)
            val safePaper = paper.trim().take(20)
            val safeXp = xpReward.coerceIn(0L, 500L)

            val readRef = db.collection("users").document(uid).collection("readAffairs").document(safeId)
            val existingRead = readRef.get().await()
            if (!existingRead.exists()) {
                readRef.set(
                    mapOf(
                        "userId" to uid,
                        "affairId" to safeId,
                        "title" to safeTitle,
                        "paper" to safePaper,
                        "xpEarned" to safeXp,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

                val basePoints = currentProfile?.points ?: 0L
                val newPoints = (basePoints + safeXp).coerceAtMost(1000000L)
                val newReadCount = ((currentProfile?.readCount ?: 0L) + 1L).coerceAtMost(10000L)
                val newRank = UpscRanks.forPoints(newPoints).title
                val updatedIds = (listOf(safeId) + (currentProfile?.completedAffairIds ?: emptyList()))
                    .distinct().take(50)
                val updatedTitles = (listOf(safeTitle) + (currentProfile?.completedAffairTitles ?: emptyList()))
                    .distinct().take(50)

                db.collection("publicProfiles").document(uid).update(
                    mapOf(
                        "points" to newPoints,
                        "readCount" to newReadCount,
                        "rankTitle" to newRank,
                        "completedAffairIds" to updatedIds,
                        "completedAffairTitles" to updatedTitles,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, readPath)
            Result.failure(e)
        }
    }

    suspend fun recordQuizCompletion(
        userId: String,
        quizId: String,
        score: Int,
        totalQuestions: Int,
        xpEarned: Long,
        currentProfile: PublicProfile?,
    ): Result<Unit> {
        val attemptId = "${quizId}_${System.currentTimeMillis()}"
        val path = "users/$userId/quizAttempts/$attemptId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeScore = score.coerceIn(0, safeTotal)
            val safeXp = xpEarned.coerceIn(0L, 400L)
            val safeQuizId = quizId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)

            db.collection("users").document(uid).collection("quizAttempts").document(attemptId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "quizId" to safeQuizId,
                        "score" to safeScore.toLong(),
                        "totalQuestions" to safeTotal.toLong(),
                        "xpEarned" to safeXp,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()

            val newPoints = ((currentProfile?.points ?: 0L) + safeXp).coerceAtMost(1000000L)
            val newQuizzesAnswered = ((currentProfile?.quizzesAnswered ?: 0L) + safeTotal.toLong()).coerceAtMost(50000L)
            val newRank = UpscRanks.forPoints(newPoints).title

            db.collection("publicProfiles").document(uid).update(
                mapOf(
                    "points" to newPoints,
                    "quizzesAnswered" to newQuizzesAnswered,
                    "rankTitle" to newRank,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun followUser(
        userId: String,
        targetUserId: String,
        targetName: String,
    ): Result<Unit> {
        val path = "users/$userId/following/$targetUserId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(targetUserId.isNotBlank() && targetUserId != uid) { "Cannot follow blank or self ID" }
            val safeTargetId = targetUserId.trim().take(128)
            require(Regex("^[a-zA-Z0-9_\\-]+$").matches(safeTargetId)) { "Invalid Study Code format" }
            val safeName = targetName.trim().take(40).ifBlank { "UPSC Peer" }

            db.collection("users").document(uid).collection("following").document(safeTargetId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "targetUserId" to safeTargetId,
                        "targetName" to safeName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun followByStudyCode(
        userId: String,
        studyCodeOrUsername: String,
    ): Result<String> {
        val rawInput = studyCodeOrUsername.trim()
        val path = "publicProfiles/$rawInput"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            if (rawInput.isBlank()) {
                return Result.failure(IllegalArgumentException("Enter a @username or Study Code."))
            }

            // 1. Try direct UID Study Code match if input doesn't start with '@' and matches doc ID regex
            if (!rawInput.startsWith("@") && Regex("^[a-zA-Z0-9_\\-]+$").matches(rawInput)) {
                if (rawInput == uid) {
                    return Result.failure(IllegalArgumentException("That is your own Study Code!"))
                }
                val snap = db.collection("publicProfiles").document(rawInput).get().await()
                if (snap.exists()) {
                    val profile = snap.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val targetName = profile?.displayName ?: "UPSC Peer"
                    followUser(uid, rawInput, targetName).getOrThrow()
                    return Result.success(targetName)
                }
            }

            // 2. Fallback to @username lookup across discoverable profiles
            val handle = sanitizeUsername(rawInput)
            if (handle.length < 3) {
                return Result.failure(IllegalArgumentException("No aspirant found with '$rawInput'."))
            }
            val discoverableSnap = db.collection("publicProfiles")
                .whereEqualTo("discoverable", true)
                .get()
                .await()
            val matchedProfile = discoverableSnap
                .toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull { it.username.equals(handle, ignoreCase = true) }
                ?: return Result.failure(IllegalArgumentException("No aspirant found with @$handle."))

            if (matchedProfile.userId == uid) {
                return Result.failure(IllegalArgumentException("That is your own @username!"))
            }
            followUser(uid, matchedProfile.userId, matchedProfile.displayName).getOrThrow()
            Result.success("${matchedProfile.displayName} (@${matchedProfile.username})")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun unfollowUser(
        userId: String,
        targetUserId: String,
    ): Result<Unit> {
        val path = "users/$userId/following/$targetUserId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("following").document(targetUserId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        uid: String,
        operationType: OperationType,
        path: String,
        error: Throwable,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, operationType, path)
        }
    }
}
