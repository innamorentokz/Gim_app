package com.gym.core.model.repository

import com.gym.core.model.CoachAssignment
import com.gym.core.model.CoachClient
import com.gym.core.model.SetVideoReview
import kotlinx.coroutines.flow.Flow

// [START:TASK-024] Clean domain repository contract for Coach CRM and Video Reviews
interface CoachRepository {
    fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>>
    fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?>
    suspend fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int = 60): Long
    suspend fun submitCoachReview(
        reviewId: Long,
        setId: Long,
        localVideoUri: String,
        feedbackComment: String,
        coachRating: Int,
        coachName: String
    )

    fun getClientsFlow(): Flow<List<CoachClient>>
    suspend fun getClientById(id: String): CoachClient?
    suspend fun saveClient(client: CoachClient)
    suspend fun deleteClient(id: String)
    suspend fun incrementCompletedSession(id: String, timestamp: Long = System.currentTimeMillis())
    suspend fun getClientCount(): Int

    fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>>
    fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>>
    suspend fun saveAssignment(assignment: CoachAssignment): Long
}
// [END:TASK-024]
