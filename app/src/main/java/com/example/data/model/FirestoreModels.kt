package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "UPSC Aspirant",
    val username: String = "aspirant",
    val bio: String = "",
    val examsPreparing: List<String> = listOf("UPSC CSE"),
    val daysStudied: Long = 1L,
    val currentlyStudying: String = "Daily Current Affairs",
    val studyMinutesToday: Long = 0L,
    val totalStudyMinutes: Long = 0L,
    val lastStudyDate: String = "",
    @ServerTimestamp val lastStudyRecordedAt: Timestamp? = null,
    val points: Long = 0L,
    val readCount: Long = 0L,
    val quizzesAnswered: Long = 0L,
    val streakDays: Long = 1L,
    val rankTitle: String = "Prelims Rookie",
    val completedAffairIds: List<String> = emptyList(),
    val completedAffairTitles: List<String> = emptyList(),
    val avatarIndex: Long = 0L,
    val avatarBase64: String = "",
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

fun sanitizeUsername(raw: String): String {
    return raw.trim()
        .lowercase()
        .removePrefix("@")
        .replace(Regex("[^a-z0-9_.]"), "")
        .take(24)
}

fun defaultUsernameFor(displayName: String?, uid: String): String {
    val base = sanitizeUsername(displayName ?: "aspirant").ifBlank { "aspirant" }
    val suffix = uid.lowercase().replace(Regex("[^a-z0-9]"), "").take(4).ifBlank { "01" }
    val combined = if (base.length <= 18) "${base}_$suffix" else base.take(19) + "_" + suffix.take(3)
    return combined.padEnd(3, '0').take(24)
}

@Keep
@IgnoreExtraProperties
data class FollowRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReadAffairRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val affairId: String = "",
    val title: String = "",
    val paper: String = "Easy",
    val xpEarned: Long = 25L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizAttemptRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 5L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudySessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val minutes: Long = 1L,
    val studyDate: String = "",
    val topic: String = "Daily Current Affairs",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

fun currentUtcDateString(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date())
}

fun formatStudyDuration(totalMinutes: Long): String {
    val safe = totalMinutes.coerceAtLeast(0L)
    val hours = safe / 60L
    val mins = safe % 60L
    return when {
        hours == 0L -> "${mins}m"
        mins == 0L -> "${hours}h"
        else -> "${hours}h ${mins}m"
    }
}

data class UpscRankTier(
    val title: String,
    val minXp: Long,
    val nextRankXp: Long?,
    val badgeTag: String,
)

object UpscRanks {
    val tiers = listOf(
        UpscRankTier("Prelims Rookie", 0L, 100L, "LVL 1"),
        UpscRankTier("GS Explorer", 100L, 300L, "LVL 2"),
        UpscRankTier("Mains Contender", 300L, 600L, "LVL 3"),
        UpscRankTier("Interview Finalist", 600L, 1000L, "LVL 4"),
        UpscRankTier("LBSNAA Bound", 1000L, null, "LVL 5"),
    )

    fun forPoints(points: Long): UpscRankTier {
        return tiers.lastOrNull { points >= it.minXp } ?: tiers.first()
    }

    fun progressFraction(points: Long): Float {
        val current = forPoints(points)
        val next = current.nextRankXp ?: return 1f
        val span = (next - current.minXp).coerceAtLeast(1L)
        return ((points - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}
