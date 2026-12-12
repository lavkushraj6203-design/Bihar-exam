package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ExamCategory(
    val title: String,
    val subtitle: String,
    val badgeText: String
) {
    BIHAR_POLICE("Bihar Police", "Constable & Prohibition Mock Series", "1000+ Qs Bank"),
    BIHAR_DAROGA("Bihar Daroga", "BPSSC SI Prelims & Mains", "1000+ Qs Bank"),
    BIHAR_SSC("Bihar SSC", "Inter Level & CGL Practice Sets", "1000+ Qs Bank"),
    BPSC("BPSC", "70th/71st CCE Prelims & Bihar Special", "1000+ Qs Bank"),
    RAILWAY("Railway", "RRB NTPC, Group D & ALP CBT", "1000+ Qs Bank")
}

val SUBJECT_TOPICS = listOf(
    "सामान्य ज्ञान",
    "इतिहास",
    "भूगोल",
    "राजव्यवस्था",
    "विज्ञान",
    "गणित",
    "हिंदी",
    "English",
    "Reasoning",
    "Current Affairs"
)

data class TestSeriesDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val examCategory: String,
    val subjectFilter: String?,
    val durationMinutes: Int,
    val questionCount: Int,
    val badge: String
)

data class QuizQuestion(
    val id: String,
    val examCategory: String,
    val subject: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val targetExam: String = ExamCategory.BPSC.title,
    val roleLabel: String = "Student",
    val testsCompleted: Long = 0L,
    val bestScorePercent: Long = 0L,
    val averageScorePercent: Long = 0L,
    val totalCorrect: Long = 0L,
    val totalAnswered: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val examCategory: String = "",
    val subject: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val skippedCount: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val targetExam: String = ExamCategory.BPSC.title,
    val testsCompleted: Long = 0L,
    val bestScorePercent: Long = 0L,
    val averageScorePercent: Long = 0L,
    val totalPoints: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examCategory: String = ExamCategory.BPSC.title,
    val subject: String = "सामान्य ज्ञान",
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Long = 0L,
    val explanation: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)
