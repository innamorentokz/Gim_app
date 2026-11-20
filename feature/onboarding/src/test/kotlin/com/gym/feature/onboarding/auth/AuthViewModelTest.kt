package com.gym.feature.onboarding.auth

import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.model.auth.PasswordHasher
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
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

// [START:TASK-025] Unit tests for AuthViewModel verifying salted SHA-256 local auth & guest flows
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeUserProfileRepository
    private lateinit var viewModel: AuthViewModel

    class FakeUserProfileRepository : UserProfileRepository {
        var profile: UserProfile? = null

        override fun getUserProfile(id: String): Flow<UserProfile?> = flowOf(profile)
        override suspend fun getUserProfileSync(id: String): UserProfile? = profile
        override suspend fun saveUserProfile(profile: UserProfile) {
            this.profile = profile
        }
        override suspend fun updateWeight(newWeight: Float, id: String) {
            profile = profile?.copy(weightKg = newWeight)
        }
        override suspend fun hasCompletedProfile(): Boolean = profile?.isCompleted == true
        override suspend fun deleteUserProfile(id: String) {
            profile = null
        }
        override fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>> = flowOf(emptyMap())
        override suspend fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile =
            EquipmentWeightProfile.defaultFor(equipment)
        override suspend fun saveEquipmentSettings(profile: EquipmentWeightProfile) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeUserProfileRepository()
        viewModel = AuthViewModel(fakeRepo, testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testRegistration_hashesPasswordWithSalt() = runTest(testDispatcher) {
        viewModel.handleIntent(AuthIntent.SetEmail("iron.athlete@apex.ru"))
        viewModel.handleIntent(AuthIntent.SetPassword("ApexPass#2026"))
        viewModel.handleIntent(AuthIntent.SelectRole(UserRole.ATHLETE))
        viewModel.handleIntent(AuthIntent.Submit)

        advanceUntilIdle()

        val saved = fakeRepo.profile
        assertNotNull(saved)
        assertEquals("iron.athlete@apex.ru", saved?.email)
        assertNotNull(saved?.passwordHash)
        assertTrue(saved!!.passwordHash!!.contains('$'))
        assertTrue(PasswordHasher.verifyPassword("ApexPass#2026", saved.passwordHash))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", saved.passwordHash))
        assertTrue(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun testLogin_successfulWithCorrectPassword() = runTest(testDispatcher) {
        val initialHash = PasswordHasher.hashPassword("SecureCode42")
        fakeRepo.profile = UserProfile(
            id = "default_user",
            email = "user@apex.com",
            passwordHash = initialHash,
            role = UserRole.ATHLETE
        )

        viewModel.handleIntent(AuthIntent.ToggleMode) // switch to login mode
        viewModel.handleIntent(AuthIntent.SetEmail("user@apex.com"))
        viewModel.handleIntent(AuthIntent.SetPassword("SecureCode42"))
        viewModel.handleIntent(AuthIntent.Submit)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun testLogin_rejectsMismatchedPasswordWithClearRussianError() = runTest(testDispatcher) {
        fakeRepo.profile = UserProfile(
            id = "default_user",
            email = "user@apex.com",
            passwordHash = PasswordHasher.hashPassword("CorrectPassword1"),
            role = UserRole.ATHLETE
        )

        viewModel.handleIntent(AuthIntent.ToggleMode) // switch to login mode
        viewModel.handleIntent(AuthIntent.SetEmail("user@apex.com"))
        viewModel.handleIntent(AuthIntent.SetPassword("WrongPassword2"))
        viewModel.handleIntent(AuthIntent.Submit)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSuccess)
        assertEquals(
            "Неверный пароль. Пожалуйста, проверьте правильность ввода",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun testLogin_migratesLegacyProfileWithoutPasswordHash() = runTest(testDispatcher) {
        fakeRepo.profile = UserProfile(
            id = "default_user",
            email = "legacy@apex.com",
            passwordHash = null,
            role = UserRole.ATHLETE
        )

        viewModel.handleIntent(AuthIntent.ToggleMode) // switch to login mode
        viewModel.handleIntent(AuthIntent.SetEmail("legacy@apex.com"))
        viewModel.handleIntent(AuthIntent.SetPassword("NewSecurePassword"))
        viewModel.handleIntent(AuthIntent.Submit)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        val updated = fakeRepo.profile
        assertNotNull(updated?.passwordHash)
        assertTrue(PasswordHasher.verifyPassword("NewSecurePassword", updated?.passwordHash))
    }

    @Test
    fun testContinueAsGuest_setsGuestProfileSeamlessly() = runTest(testDispatcher) {
        viewModel.handleIntent(AuthIntent.ContinueAsGuest)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertTrue(state.isGuestMode)
        val profile = fakeRepo.profile
        assertNotNull(profile)
        assertTrue(profile!!.isGuest)
        assertEquals(UserRole.ATHLETE, profile.role)
    }
}
// [END:TASK-025]
