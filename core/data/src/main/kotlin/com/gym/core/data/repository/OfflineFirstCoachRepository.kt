package com.gym.core.data.repository

import com.gym.core.database.dao.CoachAndReviewDao
import com.gym.core.database.dao.CoachClientDao
import com.gym.core.database.entity.SetVideoReviewEntity
import com.gym.core.database.mapper.toDomain
import com.gym.core.database.mapper.toEntity
import com.gym.core.model.CoachAssignment
import com.gym.core.model.CoachClient
import com.gym.core.model.SetVideoReview
import com.gym.core.model.repository.CoachRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// [START:TASK-024] Offline-first CoachRepository implementation isolating CoachAndReviewDao and CoachClientDao
class OfflineFirstCoachRepository(
    private val coachAndReviewDao: CoachAndReviewDao,
    private val coachClientDao: CoachClientDao
) : CoachRepository {

    override fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>> =
        coachAndReviewDao.getPendingReviewsForCoach().map { list -> list.map { it.toDomain() } }

    override fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?> =
        coachAndReviewDao.getVideoReviewForSet(setId).map { it?.toDomain() }

    override suspend fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int): Long =
        coachAndReviewDao.attachVideoToSet(
            SetVideoReviewEntity(
                setId = setId,
                localVideoUri = localVideoUri,
                durationSeconds = durationSeconds
            )
        )

    override suspend fun submitCoachReview(
        reviewId: Long,
        setId: Long,
        localVideoUri: String,
        feedbackComment: String,
        coachRating: Int,
        coachName: String
    ) {
        coachAndReviewDao.submitCoachReview(
            SetVideoReviewEntity(
                id = reviewId,
                setId = setId,
                localVideoUri = localVideoUri,
                feedbackComment = feedbackComment,
                coachRating = coachRating,
                coachName = coachName,
                reviewedAt = System.currentTimeMillis()
            )
        )
    }

    override fun getClientsFlow(): Flow<List<CoachClient>> =
        coachClientDao.getClientsFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getClientById(id: String): CoachClient? =
        coachClientDao.getClientById(id)?.toDomain()

    override suspend fun saveClient(client: CoachClient) {
        coachClientDao.insertClient(client.toEntity())
    }

    override suspend fun deleteClient(id: String) {
        coachClientDao.deleteClient(id)
    }

    override suspend fun incrementCompletedSession(id: String, timestamp: Long) {
        coachClientDao.incrementCompletedSession(id, timestamp)
    }

    override suspend fun getClientCount(): Int =
        coachClientDao.getClientCount()

    override fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>> =
        coachAndReviewDao.getAssignmentsForAthlete(athleteId).map { list -> list.map { it.toDomain() } }

    override fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>> =
        coachAndReviewDao.getAssignmentsByCoach(coachId).map { list -> list.map { it.toDomain() } }

    override suspend fun saveAssignment(assignment: CoachAssignment): Long =
        coachAndReviewDao.createAssignment(assignment.toEntity())
}
// [END:TASK-024]
