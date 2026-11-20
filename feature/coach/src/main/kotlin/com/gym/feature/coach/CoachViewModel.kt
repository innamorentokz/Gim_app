package com.gym.feature.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.CoachClient
import com.gym.core.model.SetVideoReview
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.model.repository.CoachRepository
import com.gym.core.model.repository.UserProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

// [START:TASK-024] Clean MVI CoachViewModel in :feature:coach replacing direct DAO injections in CoachReviewScreen
data class CoachUiState(
    val userProfile: UserProfile? = null,
    val clients: List<CoachClient> = emptyList(),
    val pendingReviews: List<SetVideoReview> = emptyList(),
    val selectedTab: Int = 0,
    val activeReview: SetVideoReview? = null,
    val feedbackText: String = "",
    val rating: Int = 5,
    val showAddClientDialog: Boolean = false,
    val newClientName: String = "",
    val newClientPhone: String = "",
    val newClientGoal: String = "",
    val newClientNotes: String = "",
    val newClientTotalSessions: Int = 10,
    val newClientProgram: String = "Фулбоди (Full Body)",
    val inviteCodeInput: String = "",
    val inviteFeedbackMessage: String? = null
) {
    val isCoach: Boolean
        get() = userProfile?.role == UserRole.COACH
}

sealed interface CoachIntent {
    data object ToggleRole : CoachIntent
    data class SelectTab(val tabIndex: Int) : CoachIntent
    data class SelectReview(val review: SetVideoReview?) : CoachIntent
    data class ChangeFeedbackText(val text: String) : CoachIntent
    data class ChangeRating(val rating: Int) : CoachIntent
    data object SubmitReviewFeedback : CoachIntent
    data class SetShowAddClientDialog(val show: Boolean) : CoachIntent
    data class ChangeNewClientName(val name: String) : CoachIntent
    data class ChangeNewClientPhone(val phone: String) : CoachIntent
    data class ChangeNewClientGoal(val goal: String) : CoachIntent
    data class ChangeNewClientNotes(val notes: String) : CoachIntent
    data class ChangeNewClientSessions(val count: Int) : CoachIntent
    data object ConfirmCreateClient : CoachIntent
    data class IncrementClientCompletedSession(val clientId: String) : CoachIntent
    data class ExtendClientSubscription(val client: CoachClient, val extraSessions: Int = 10) : CoachIntent
    data class ChangeInviteCodeInput(val code: String) : CoachIntent
    data object LinkCoachByCode : CoachIntent
    data object UnlinkCoach : CoachIntent
}

sealed interface CoachEffect {
    data class ReviewSubmitted(val reviewId: Long) : CoachEffect
}

class CoachViewModel(
    private val coachRepository: CoachRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private data class LocalFormState(
        val selectedTab: Int = 0,
        val activeReview: SetVideoReview? = null,
        val feedbackText: String = "",
        val rating: Int = 5,
        val showAddClientDialog: Boolean = false,
        val newClientName: String = "",
        val newClientPhone: String = "",
        val newClientGoal: String = "",
        val newClientNotes: String = "",
        val newClientTotalSessions: Int = 10,
        val newClientProgram: String = "Фулбоди (Full Body)",
        val inviteCodeInput: String = "",
        val inviteFeedbackMessage: String? = null
    )

    private val _formState = MutableStateFlow(LocalFormState())
    private val _effects = Channel<CoachEffect>(Channel.BUFFERED)
    val effects: Flow<CoachEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<CoachUiState> = combine(
        userProfileRepository.getUserProfile(),
        coachRepository.getClientsFlow(),
        coachRepository.getPendingReviewsForCoach(),
        _formState
    ) { profile, clients, reviews, form ->
        CoachUiState(
            userProfile = profile,
            clients = clients,
            pendingReviews = reviews,
            selectedTab = form.selectedTab,
            activeReview = form.activeReview,
            feedbackText = form.feedbackText,
            rating = form.rating,
            showAddClientDialog = form.showAddClientDialog,
            newClientName = form.newClientName,
            newClientPhone = form.newClientPhone,
            newClientGoal = form.newClientGoal,
            newClientNotes = form.newClientNotes,
            newClientTotalSessions = form.newClientTotalSessions,
            newClientProgram = form.newClientProgram,
            inviteCodeInput = form.inviteCodeInput,
            inviteFeedbackMessage = form.inviteFeedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoachUiState()
    )

    fun handleIntent(intent: CoachIntent) {
        when (intent) {
            CoachIntent.ToggleRole -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getUserProfileSync() ?: UserProfile()
                    val newRole = if (current.role == UserRole.COACH) UserRole.ATHLETE else UserRole.COACH
                    userProfileRepository.saveUserProfile(current.copy(role = newRole))
                }
            }
            is CoachIntent.SelectTab -> _formState.update { it.copy(selectedTab = intent.tabIndex) }
            is CoachIntent.SelectReview -> {
                val rev = intent.review
                _formState.update {
                    it.copy(
                        activeReview = rev,
                        feedbackText = rev?.feedbackComment.orEmpty(),
                        rating = rev?.coachRating ?: 5
                    )
                }
            }
            is CoachIntent.ChangeFeedbackText -> _formState.update { it.copy(feedbackText = intent.text) }
            is CoachIntent.ChangeRating -> _formState.update { it.copy(rating = intent.rating) }
            CoachIntent.SubmitReviewFeedback -> {
                val active = _formState.value.activeReview ?: return
                val comment = _formState.value.feedbackText
                val rating = _formState.value.rating
                viewModelScope.launch {
                    val coachName = userProfileRepository.getUserProfileSync()?.name?.takeIf { it.isNotBlank() } ?: "Тренер"
                    coachRepository.submitCoachReview(
                        reviewId = active.id,
                        setId = active.setId,
                        localVideoUri = active.localVideoUri,
                        feedbackComment = comment,
                        coachRating = rating,
                        coachName = coachName
                    )
                    _formState.update {
                        it.copy(activeReview = null, feedbackText = "", rating = 5)
                    }
                    _effects.send(CoachEffect.ReviewSubmitted(active.id))
                }
            }
            is CoachIntent.SetShowAddClientDialog -> _formState.update { it.copy(showAddClientDialog = intent.show) }
            is CoachIntent.ChangeNewClientName -> _formState.update { it.copy(newClientName = intent.name) }
            is CoachIntent.ChangeNewClientPhone -> _formState.update { it.copy(newClientPhone = intent.phone) }
            is CoachIntent.ChangeNewClientGoal -> _formState.update { it.copy(newClientGoal = intent.goal) }
            is CoachIntent.ChangeNewClientNotes -> _formState.update { it.copy(newClientNotes = intent.notes) }
            is CoachIntent.ChangeNewClientSessions -> _formState.update { it.copy(newClientTotalSessions = intent.count) }
            CoachIntent.ConfirmCreateClient -> {
                val f = _formState.value
                if (f.newClientName.isBlank()) return
                viewModelScope.launch {
                    val now = System.currentTimeMillis()
                    coachRepository.saveClient(
                        CoachClient(
                            id = UUID.randomUUID().toString(),
                            name = f.newClientName.trim(),
                            phone = f.newClientPhone.trim(),
                            goal = f.newClientGoal.trim(),
                            notes = f.newClientNotes.trim(),
                            totalSessions = f.newClientTotalSessions,
                            completedSessions = 0,
                            assignedProgramTitle = f.newClientProgram,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    _formState.update {
                        it.copy(
                            showAddClientDialog = false,
                            newClientName = "",
                            newClientPhone = "",
                            newClientGoal = "",
                            newClientNotes = ""
                        )
                    }
                }
            }
            is CoachIntent.IncrementClientCompletedSession -> {
                viewModelScope.launch {
                    coachRepository.incrementCompletedSession(intent.clientId)
                }
            }
            is CoachIntent.ExtendClientSubscription -> {
                viewModelScope.launch {
                    coachRepository.saveClient(
                        intent.client.copy(
                            totalSessions = intent.client.totalSessions + intent.extraSessions,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
            is CoachIntent.ChangeInviteCodeInput -> {
                _formState.update { it.copy(inviteCodeInput = intent.code.uppercase()) }
            }
            CoachIntent.LinkCoachByCode -> {
                val code = _formState.value.inviteCodeInput.trim()
                if (code.isBlank()) return
                viewModelScope.launch {
                    val cur = userProfileRepository.getUserProfileSync() ?: UserProfile()
                    userProfileRepository.saveUserProfile(cur.copy(linkedCoachCode = code))
                    _formState.update {
                        it.copy(inviteFeedbackMessage = "Тренер с кодом $code успешно подключен!")
                    }
                }
            }
            CoachIntent.UnlinkCoach -> {
                viewModelScope.launch {
                    val cur = userProfileRepository.getUserProfileSync() ?: return@launch
                    userProfileRepository.saveUserProfile(cur.copy(linkedCoachCode = null))
                }
            }
        }
    }
}
// [END:TASK-024]
