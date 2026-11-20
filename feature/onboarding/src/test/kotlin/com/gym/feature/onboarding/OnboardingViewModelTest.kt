package com.gym.feature.onboarding

import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.FitnessGoal
import com.gym.core.model.Gender
import com.gym.core.model.TrainingExperience
import com.gym.core.model.UserProfile
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// [START:TASK-024] Pure domain OnboardingViewModelTest using FakeUserProfileRepository (zero :core:database dependency)
class OnboardingViewModelTest {

    private lateinit var fakeRepo: FakeUserProfileRepository
    private lateinit var viewModel: OnboardingViewModel

    class FakeUserProfileRepository : UserProfileRepository {
        var savedProfile: UserProfile? = null

        override fun getUserProfile(id: String): Flow<UserProfile?> = flowOf(savedProfile)

        override suspend fun getUserProfileSync(id: String): UserProfile? = savedProfile

        override suspend fun saveUserProfile(profile: UserProfile) {
            savedProfile = profile
        }

        override suspend fun updateWeight(newWeight: Float, id: String) {
            savedProfile = savedProfile?.copy(weightKg = newWeight)
        }

        override suspend fun hasCompletedProfile(): Boolean = savedProfile?.isCompleted == true

        override suspend fun deleteUserProfile(id: String) {
            savedProfile = null
        }

        override fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>> =
            flowOf(emptyMap())

        override suspend fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile =
            EquipmentWeightProfile.defaultFor(equipment)

        override suspend fun saveEquipmentSettings(profile: EquipmentWeightProfile) {}
    }

    @Before
    fun setUp() {
        fakeRepo = FakeUserProfileRepository()
        viewModel = OnboardingViewModel(fakeRepo)
    }

    @Test
    fun testInitialState() {
        val state = viewModel.uiState.value
        assertEquals(0, state.currentStep)
        assertEquals("", state.name)
        assertEquals(Gender.MALE, state.gender)
        assertEquals(25, state.age)
        assertEquals(175f, state.heightCm, 0.01f)
        assertEquals(75f, state.weightKg, 0.01f)
        assertEquals(TrainingExperience.BEGINNER, state.experience)
        assertEquals(FitnessGoal.HYPERTROPHY, state.primaryGoal)
        assertEquals(3, state.workoutsPerWeek)
        assertTrue(state.bmi > 0f)
        assertTrue(state.recommendedProgram.isNotBlank())
        assertFalse(state.isCompleted)
    }

    @Test
    fun testStep0ValidationNameCannotBeBlank() {
        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(0, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.SetName("   "))
        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(0, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.SetName("Михаил"))
        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(1, viewModel.uiState.value.currentStep)
    }

    @Test
    fun testAnthropometryUpdatesRecalculateBmi() {
        viewModel.handleIntent(OnboardingIntent.SetHeight(180f))
        viewModel.handleIntent(OnboardingIntent.SetWeight(81f))

        val state = viewModel.uiState.value
        assertEquals(25.0f, state.bmi, 0.05f)
    }

    @Test
    fun testStepNavigationLimits() {
        viewModel.handleIntent(OnboardingIntent.PreviousStep)
        assertEquals(0, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.SetName("Алексей"))
        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(1, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(2, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.NextStep)
        assertEquals(2, viewModel.uiState.value.currentStep)

        viewModel.handleIntent(OnboardingIntent.PreviousStep)
        assertEquals(1, viewModel.uiState.value.currentStep)
    }

    @Test
    fun testRecommendProgramHelper() {
        assertEquals("Full Body 3×/нед", OnboardingViewModel.recommendProgram(TrainingExperience.BEGINNER, FitnessGoal.HYPERTROPHY))
        assertEquals("Starting Strength", OnboardingViewModel.recommendProgram(TrainingExperience.BEGINNER, FitnessGoal.STRENGTH))
        assertEquals("Push / Pull / Legs", OnboardingViewModel.recommendProgram(TrainingExperience.INTERMEDIATE, FitnessGoal.HYPERTROPHY))
        assertEquals("5/3/1 Wendler", OnboardingViewModel.recommendProgram(TrainingExperience.INTERMEDIATE, FitnessGoal.STRENGTH))
        assertEquals("PPL 6×/нед", OnboardingViewModel.recommendProgram(TrainingExperience.ADVANCED, FitnessGoal.HYPERTROPHY))
    }

    @Test
    fun testBmiCalculationHelper() {
        assertEquals(0f, OnboardingViewModel.calculateBmi(0f, 75f), 0.001f)
        assertEquals(24.69f, OnboardingViewModel.calculateBmi(180f, 80f), 0.05f)
    }
}
// [END:TASK-024]
