package com.gym.feature.coach

import com.gym.core.model.CoachAssignment
import com.gym.core.model.CoachClient
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.SetVideoReview
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.model.repository.CoachRepository
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// [START:TASK-025] Unit tests for CoachViewModel verifying CRM client lifecycle and video review audit
@OptIn(ExperimentalCoroutinesApi::class)
class CoachViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeCoachRepo: FakeCoachRepository
    private lateinit var fakeUserRepo: FakeUserProfileRepository
    private lateinit var viewModel: CoachViewModel

    class FakeCoachRepository : CoachRepository {
        val clientsFlow = MutableStateFlow<List<CoachClient>>(emptyList())
        val pendingReviewsFlow = MutableStateFlow<List<SetVideoReview>>(emptyList())
        val submittedReviews = mutableListOf<SubmittedReview>()

        data class SubmittedReview(
            val reviewId: Long,
            val setId: Long,
            val feedbackComment: String,
            val coachRating: Int,
            val coachName: String
        )

        override fun getClientsFlow(): Flow<List<CoachClient>> = clientsFlow.asStateFlow()
        override suspend fun getClientById(id: String): CoachClient? = clientsFlow.value.find { it.id == id }
        override suspend fun saveClient(client: CoachClient) {
            val curr = clientsFlow.value.toMutableList()
            val idx = curr.indexOfFirst { it.id == client.id }
            if (idx >= 0) {
                curr[idx] = client
            } else {
                curr.add(client)
            }
            clientsFlow.value = curr
        }

        override suspend fun deleteClient(id: String) {
            clientsFlow.value = clientsFlow.value.filter { it.id != id }
        }

        override suspend fun incrementCompletedSession(id: String, timestamp: Long) {
            val curr = clientsFlow.value.toMutableList()
            val idx = curr.indexOfFirst { it.id == id }
            if (idx >= 0) {
                val c = curr[idx]
                curr[idx] = c.copy(
                    completedSessions = c.completedSessions + 1,
                    updatedAt = timestamp
                )
                clientsFlow.value = curr
            }
        }

        override suspend fun getClientCount(): Int = clientsFlow.value.size

        override fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>> = pendingReviewsFlow.asStateFlow()
        override fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?> =
            flowOf(pendingReviewsFlow.value.find { it.setId == setId })

        override suspend fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int): Long = 1L

        override suspend fun submitCoachReview(
            reviewId: Long,
            setId: Long,
            localVideoUri: String,
            feedbackComment: String,
            coachRating: Int,
            coachName: String
        ) {
            submittedReviews.add(
                SubmittedReview(
                    reviewId = reviewId,
                    setId = setId,
                    feedbackComment = feedbackComment,
                    coachRating = coachRating,
                    coachName = coachName
                )
            )
            // Remove from pending
            pendingReviewsFlow.value = pendingReviewsFlow.value.filter { it.id != reviewId }
        }

        override fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>> = flowOf(emptyList())
        override fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>> = flowOf(emptyList())
        override suspend fun saveAssignment(assignment: CoachAssignment): Long = 1L
    }

    class FakeUserProfileRepository : UserProfileRepository {
        var profile: UserProfile? = UserProfile(
            id = "coach_user_1",
            name = "Виктор Силовой",
            role = UserRole.COACH
        )

        override fun getUserProfile(id: String): Flow<UserProfile?> = flowOf(profile)
        override suspend fun getUserProfileSync(id: String): UserProfile? = profile
        override suspend fun saveUserProfile(profile: UserProfile) {
            this.profile = profile
        }
        override suspend fun updateWeight(newWeight: Float, id: String) {}
        override suspend fun hasCompletedProfile(): Boolean = true
        override suspend fun deleteUserProfile(id: String) { profile = null }
        override fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>> = flowOf(emptyMap())
        override suspend fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile =
            EquipmentWeightProfile.defaultFor(equipment)
        override suspend fun saveEquipmentSettings(profile: EquipmentWeightProfile) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeCoachRepo = FakeCoachRepository()
        fakeUserRepo = FakeUserProfileRepository()
        viewModel = CoachViewModel(fakeCoachRepo, fakeUserRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testConfirmCreateClient_savesClientAndClosesDialog() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.handleIntent(CoachIntent.SetShowAddClientDialog(true))
        viewModel.handleIntent(CoachIntent.ChangeNewClientName("Алексей Смирнов"))
        viewModel.handleIntent(CoachIntent.ChangeNewClientPhone("+79991234567"))
        viewModel.handleIntent(CoachIntent.ChangeNewClientGoal("Набор сухой массы"))
        viewModel.handleIntent(CoachIntent.ChangeNewClientNotes("Травма левого плеча в прошлом"))
        viewModel.handleIntent(CoachIntent.ChangeNewClientSessions(12))
        viewModel.handleIntent(CoachIntent.ConfirmCreateClient)

        advanceUntilIdle()

        val clients = fakeCoachRepo.clientsFlow.value
        assertEquals(1, clients.size)
        val created = clients.first()
        assertEquals("Алексей Смирнов", created.name)
        assertEquals("+79991234567", created.phone)
        assertEquals("Набор сухой массы", created.goal)
        assertEquals("Травма левого плеча в прошлом", created.notes)
        assertEquals(12, created.totalSessions)
        assertEquals(0, created.completedSessions)
        assertFalse(viewModel.uiState.value.showAddClientDialog)
    }

    @Test
    fun testIncrementClientCompletedSession_deductsOneSession() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val initialClient = CoachClient(
            id = "client_77",
            name = "Михаил Петров",
            phone = "+79110001122",
            totalSessions = 10,
            completedSessions = 3
        )
        fakeCoachRepo.saveClient(initialClient)
        advanceUntilIdle()

        viewModel.handleIntent(CoachIntent.IncrementClientCompletedSession("client_77"))
        advanceUntilIdle()

        val updated = fakeCoachRepo.getClientById("client_77")
        assertNotNull(updated)
        assertEquals(4, updated?.completedSessions)
        assertEquals(6, updated?.remainingSessions)
    }

    @Test
    fun testExtendClientSubscription_addsExtraSessions() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val client = CoachClient(
            id = "client_88",
            name = "Елена Кузнецова",
            totalSessions = 8,
            completedSessions = 8
        )
        fakeCoachRepo.saveClient(client)
        advanceUntilIdle()

        viewModel.handleIntent(CoachIntent.ExtendClientSubscription(client, extraSessions = 10))
        advanceUntilIdle()

        val updated = fakeCoachRepo.getClientById("client_88")
        assertNotNull(updated)
        assertEquals(18, updated?.totalSessions)
        assertEquals(8, updated?.completedSessions)
        assertEquals(10, updated?.remainingSessions)
    }

    @Test
    fun testSubmitReviewFeedback_savesReviewAndEmitsEffect() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        val receivedEffects = mutableListOf<CoachEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { receivedEffects.add(it) }
        }

        val review = SetVideoReview(
            id = 501L,
            setId = 205L,
            localVideoUri = "content://media/video/501",
            durationSeconds = 45,
            createdAt = System.currentTimeMillis()
        )
        fakeCoachRepo.pendingReviewsFlow.value = listOf(review)
        advanceUntilIdle()

        viewModel.handleIntent(CoachIntent.SelectReview(review))
        viewModel.handleIntent(CoachIntent.ChangeFeedbackText("Отличный контроль в негативной фазе! Следи за коленями в нижней точке."))
        viewModel.handleIntent(CoachIntent.ChangeRating(4))
        viewModel.handleIntent(CoachIntent.SubmitReviewFeedback)
        advanceUntilIdle()

        assertEquals(1, fakeCoachRepo.submittedReviews.size)
        val submitted = fakeCoachRepo.submittedReviews.first()
        assertEquals(501L, submitted.reviewId)
        assertEquals(205L, submitted.setId)
        assertEquals("Отличный контроль в негативной фазе! Следи за коленями в нижней точке.", submitted.feedbackComment)
        assertEquals(4, submitted.coachRating)
        assertEquals("Виктор Силовой", submitted.coachName)

        assertEquals(1, receivedEffects.size)
        assertEquals(CoachEffect.ReviewSubmitted(501L), receivedEffects.first())
        assertNull(viewModel.uiState.value.activeReview)
    }
}
// [END:TASK-025]
