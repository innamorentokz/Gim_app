package com.gym.core.model

// [START:TASK-024] Clean domain models for Coach CRM, Video Reviews, and Backup Summary
data class SetVideoReview(
    val id: Long = 0,
    val setId: Long,
    val localVideoUri: String,
    val thumbnailUri: String? = null,
    val durationSeconds: Int = 0,
    val feedbackComment: String? = null,
    val coachRating: Int? = null, // Оценка техники 1..5
    val coachName: String? = null,
    val reviewedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isReviewed: Boolean
        get() = !feedbackComment.isNullOrBlank() || coachRating != null
}

data class CoachAssignment(
    val id: Long = 0,
    val coachId: String,
    val coachName: String,
    val athleteId: String,
    val athleteName: String,
    val templateId: Long,
    val targetRpe: Float? = null,
    val coachNotes: String? = null,
    val assignedDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

data class CoachClient(
    val id: String,
    val coachId: String = "default_user",
    val name: String,
    val phone: String = "",
    val goal: String = "",
    val notes: String = "",
    val totalSessions: Int = 10,
    val completedSessions: Int = 0,
    val assignedProgramTitle: String = "Фулбоди (Full Body)",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val remainingSessions: Int
        get() = (totalSessions - completedSessions).coerceAtLeast(0)
}

data class BackupImportSummary(
    val templatesRestored: Int,
    val workoutsRestored: Int,
    val profileRestored: Boolean
)
// [END:TASK-024]
