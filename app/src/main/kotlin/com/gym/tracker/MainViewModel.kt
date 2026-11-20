package com.gym.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.UserRole
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.repository.UserProfileRepository
import com.gym.core.model.telemetry.TelemetryRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// [START:TASK-024] Clean MainViewModel in :app replacing direct UserProfileDao injections in GymNavHost
data class MainUiState(
    val isCheckingProfile: Boolean = true,
    val hasCompletedProfile: Boolean = false,
    val isCoach: Boolean = false
)

class MainViewModel(
    userProfileRepository: UserProfileRepository,
    private val telemetryRepository: TelemetryRepository? = null
) : ViewModel() {

    fun recordScreenView(screen: String) {
        telemetryRepository?.recordEvent(TelemetryRecord.screenView(screen))
    }

    fun recordFriction(type: String, targetElement: String, screen: String, detail: String = "") {
        telemetryRepository?.recordEvent(TelemetryRecord.friction(type, targetElement, screen, detail))
    }

    val uiState: StateFlow<MainUiState> = userProfileRepository.getUserProfile()
        .map { profile ->
            MainUiState(
                isCheckingProfile = false,
                hasCompletedProfile = profile?.isCompleted == true,
                isCoach = profile?.role == UserRole.COACH
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MainUiState(isCheckingProfile = true)
        )
}
// [END:TASK-024]
