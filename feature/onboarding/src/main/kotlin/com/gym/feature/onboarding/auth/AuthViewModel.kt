package com.gym.feature.onboarding.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.model.auth.PasswordHasher
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

// [START:TASK-024] Clean MVI AuthViewModel using UserProfileRepository
data class AuthUiState(
    val isLoginMode: Boolean = false,
    val email: String = "",
    val password: String = "",
    val selectedRole: UserRole = UserRole.ATHLETE,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isGuestMode: Boolean = false
)

sealed interface AuthIntent {
    data object ToggleMode : AuthIntent
    data class SetEmail(val email: String) : AuthIntent
    data class SetPassword(val password: String) : AuthIntent
    data class SelectRole(val role: UserRole) : AuthIntent
    data object Submit : AuthIntent
    data object ContinueAsGuest : AuthIntent
}

sealed interface AuthEffect {
    data object NavigateNext : AuthEffect
}

class AuthViewModel(
    private val userProfileRepository: UserProfileRepository,
    // [AI-TASK:TASK-025] Injectable dispatcher for deterministic unit testing
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects: Flow<AuthEffect> = _effects.receiveAsFlow()

    fun handleIntent(intent: AuthIntent) {
        when (intent) {
            AuthIntent.ToggleMode -> {
                _uiState.update { it.copy(isLoginMode = !it.isLoginMode, errorMessage = null) }
            }
            is AuthIntent.SetEmail -> {
                _uiState.update { it.copy(email = intent.email, errorMessage = null) }
            }
            is AuthIntent.SetPassword -> {
                _uiState.update { it.copy(password = intent.password, errorMessage = null) }
            }
            is AuthIntent.SelectRole -> {
                _uiState.update { it.copy(selectedRole = intent.role, errorMessage = null) }
            }
            AuthIntent.Submit -> submit()
            AuthIntent.ContinueAsGuest -> continueAsGuest()
        }
    }

    private fun submit() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password.trim()

        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(errorMessage = "Введите корректный адрес электронной почты") }
            return
        }

        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Пароль должен содержать не менее 6 символов") }
            return
        }

        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existing = userProfileRepository.getUserProfileSync()

            // [START:TASK-025] Salted password verification on login, hashing on registration
            if (state.isLoginMode) {
                if (existing?.email != null && !existing.email.equals(email, ignoreCase = true)) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Пользователь с такой почтой не найден") }
                    return@launch
                }
                if (existing?.passwordHash != null) {
                    val passwordMatches = PasswordHasher.verifyPassword(password, existing.passwordHash)
                    if (!passwordMatches) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Неверный пароль. Пожалуйста, проверьте правильность ввода"
                            )
                        }
                        return@launch
                    }
                }
            }

            val passwordHash = if (state.isLoginMode && existing?.passwordHash != null) {
                existing.passwordHash
            } else {
                PasswordHasher.hashPassword(password)
            }
            // [END:TASK-025]

            val coachCode = if (state.selectedRole == UserRole.COACH) {
                existing?.coachInviteCode ?: "APEX-COACH-${Random.nextInt(1000, 9999)}"
            } else {
                null
            }

            val updatedProfile = (existing ?: UserProfile(id = "default_user")).copy(
                email = email,
                role = if (state.isLoginMode) (existing?.role ?: state.selectedRole) else state.selectedRole,
                isGuest = false,
                coachInviteCode = coachCode,
                // [AI-TASK:TASK-025] Persist salted password hash
                passwordHash = passwordHash
            )

            userProfileRepository.saveUserProfile(updatedProfile)

            _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            _effects.send(AuthEffect.NavigateNext)
        }
    }

    private fun continueAsGuest() {
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existing = userProfileRepository.getUserProfileSync()

            val guestProfile = (existing ?: UserProfile(id = "default_user")).copy(
                email = null,
                role = UserRole.ATHLETE,
                isGuest = true
            )

            userProfileRepository.saveUserProfile(guestProfile)
            _uiState.update { it.copy(isLoading = false, isSuccess = true, isGuestMode = true) }
            _effects.send(AuthEffect.NavigateNext)
        }
    }
}
// [END:TASK-024]
