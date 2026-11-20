package com.gym.feature.onboarding.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.model.repository.BackupRepository
import com.gym.core.model.repository.TelemetryRepository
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

// [START:TASK-024] Clean MVI SettingsViewModel replacing direct DAO/BackupManager calls in EquipmentSettingsScreen
data class SettingsUiState(
    val userProfile: UserProfile? = null,
    val dumbbellThreshold: Double = 10.0,
    val dumbbellSmallStep: Double = 1.0,
    val dumbbellHeavyStep: Double = 2.0,
    val cableStep: Double = 2.5,
    val barWeight: Double = 20.0,
    val minPlatesPair: Double = 2.5,
    val showRestoreDialog: Boolean = false,
    val restoreJsonInput: String = "",
    val importStatusMessage: String? = null,
    val showPrivacyDialog: Boolean = false,
    val showTermsDialog: Boolean = false
)

sealed interface SettingsIntent {
    data class SetDumbbellThreshold(val value: Double) : SettingsIntent
    data class SetCableStep(val value: Double) : SettingsIntent
    data class SetBarWeight(val value: Double) : SettingsIntent
    data class SetMinPlatesPair(val value: Double) : SettingsIntent
    data class SwitchRole(val role: UserRole) : SettingsIntent
    data object SignOutToGuest : SettingsIntent
    data object ExportBackupJson : SettingsIntent
    data object ExportWorkoutsCsv : SettingsIntent
    // [AI-TASK:TASK-034] Export & Clear diagnostic test telemetry
    data object ExportTelemetryLogs : SettingsIntent
    data object ClearTelemetryLogs : SettingsIntent
    data class SetShowRestoreDialog(val show: Boolean) : SettingsIntent
    data class SetRestoreJsonInput(val input: String) : SettingsIntent
    data object ConfirmRestoreJson : SettingsIntent
    data class SetShowPrivacyDialog(val show: Boolean) : SettingsIntent
    data class SetShowTermsDialog(val show: Boolean) : SettingsIntent
}

sealed interface SettingsEffect {
    data class ShareContent(val subject: String, val text: String, val chooserTitle: String) : SettingsEffect
}

class SettingsViewModel(
    private val userProfileRepository: UserProfileRepository,
    private val backupRepository: BackupRepository,
    private val telemetryRepository: TelemetryRepository? = null
) : ViewModel() {

    private data class DialogState(
        val showRestoreDialog: Boolean = false,
        val restoreJsonInput: String = "",
        val importStatusMessage: String? = null,
        val showPrivacyDialog: Boolean = false,
        val showTermsDialog: Boolean = false
    )

    private val _dialogState = MutableStateFlow(DialogState())
    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        userProfileRepository.getUserProfile(),
        userProfileRepository.getAllEquipmentSettings(),
        _dialogState
    ) { profile, equipmentMap, dialogs ->
        val dumbbell = equipmentMap[Equipment.DUMBBELL] ?: EquipmentWeightProfile.defaultFor(Equipment.DUMBBELL)
        val cable = equipmentMap[Equipment.CABLE] ?: EquipmentWeightProfile.defaultFor(Equipment.CABLE)
        val barbell = equipmentMap[Equipment.BARBELL] ?: EquipmentWeightProfile.defaultFor(Equipment.BARBELL)

        SettingsUiState(
            userProfile = profile,
            dumbbellThreshold = dumbbell.smallWeightThreshold,
            dumbbellSmallStep = dumbbell.smallWeightStep,
            dumbbellHeavyStep = dumbbell.defaultStep,
            cableStep = cable.defaultStep,
            barWeight = barbell.barWeight,
            minPlatesPair = barbell.minPlatesPairWeight,
            showRestoreDialog = dialogs.showRestoreDialog,
            restoreJsonInput = dialogs.restoreJsonInput,
            importStatusMessage = dialogs.importStatusMessage,
            showPrivacyDialog = dialogs.showPrivacyDialog,
            showTermsDialog = dialogs.showTermsDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun handleIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetDumbbellThreshold -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getSettingsForEquipment(Equipment.DUMBBELL)
                    userProfileRepository.saveEquipmentSettings(current.copy(smallWeightThreshold = intent.value))
                }
            }
            is SettingsIntent.SetCableStep -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getSettingsForEquipment(Equipment.CABLE)
                    userProfileRepository.saveEquipmentSettings(current.copy(defaultStep = intent.value))
                }
            }
            is SettingsIntent.SetBarWeight -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getSettingsForEquipment(Equipment.BARBELL)
                    userProfileRepository.saveEquipmentSettings(current.copy(barWeight = intent.value))
                }
            }
            is SettingsIntent.SetMinPlatesPair -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getSettingsForEquipment(Equipment.BARBELL)
                    userProfileRepository.saveEquipmentSettings(current.copy(minPlatesPairWeight = intent.value))
                }
            }
            is SettingsIntent.SwitchRole -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getUserProfileSync() ?: UserProfile()
                    userProfileRepository.saveUserProfile(current.copy(role = intent.role))
                }
            }
            SettingsIntent.SignOutToGuest -> {
                viewModelScope.launch {
                    val current = userProfileRepository.getUserProfileSync() ?: return@launch
                    userProfileRepository.saveUserProfile(current.copy(isGuest = true, email = null))
                }
            }
            SettingsIntent.ExportBackupJson -> {
                viewModelScope.launch {
                    val json = backupRepository.exportBackupJson()
                    _effects.send(
                        SettingsEffect.ShareContent(
                            subject = "The_Iron_Apex_Backup.json",
                            text = json,
                            chooserTitle = "Сохранить бэкап (JSON)"
                        )
                    )
                }
            }
            SettingsIntent.ExportWorkoutsCsv -> {
                viewModelScope.launch {
                    val csv = backupRepository.exportWorkoutsCsv()
                    _effects.send(
                        SettingsEffect.ShareContent(
                            subject = "The_Iron_Apex_Workouts.csv",
                            text = csv,
                            chooserTitle = "Экспорт тренировок (CSV)"
                        )
                    )
                }
            }
            SettingsIntent.ExportTelemetryLogs -> {
                viewModelScope.launch {
                    val logs = telemetryRepository?.exportTelemetryJsonl() ?: ""
                    if (logs.isNotBlank()) {
                        _effects.send(
                            SettingsEffect.ShareContent(
                                subject = "apex_telemetry_${System.currentTimeMillis()}.jsonl",
                                text = logs,
                                chooserTitle = "Экспорт журнала телеметрии (JSONL)"
                            )
                        )
                    } else {
                        _dialogState.update { it.copy(importStatusMessage = "Журнал телеметрии пуст") }
                    }
                }
            }
            SettingsIntent.ClearTelemetryLogs -> {
                viewModelScope.launch {
                    telemetryRepository?.clearTelemetryLogs()
                    _dialogState.update { it.copy(importStatusMessage = "Журнал телеметрии успешно очищен") }
                }
            }
            is SettingsIntent.SetShowRestoreDialog -> {
                _dialogState.update {
                    it.copy(
                        showRestoreDialog = intent.show,
                        importStatusMessage = if (!intent.show) null else it.importStatusMessage
                    )
                }
            }
            is SettingsIntent.SetRestoreJsonInput -> {
                _dialogState.update { it.copy(restoreJsonInput = intent.input) }
            }
            SettingsIntent.ConfirmRestoreJson -> {
                val input = _dialogState.value.restoreJsonInput.trim()
                if (input.isBlank()) return
                viewModelScope.launch {
                    val result = backupRepository.importBackupJson(input)
                    result.onSuccess { summary ->
                        _dialogState.update {
                            it.copy(
                                importStatusMessage = "Успешно: шаблонов: ${summary.templatesRestored}, тренировок: ${summary.workoutsRestored}",
                                restoreJsonInput = ""
                            )
                        }
                    }.onFailure { err ->
                        _dialogState.update {
                            it.copy(importStatusMessage = "Ошибка импорта: ${err.message}")
                        }
                    }
                }
            }
            is SettingsIntent.SetShowPrivacyDialog -> {
                _dialogState.update { it.copy(showPrivacyDialog = intent.show) }
            }
            is SettingsIntent.SetShowTermsDialog -> {
                _dialogState.update { it.copy(showTermsDialog = intent.show) }
            }
        }
    }
}
// [END:TASK-024]
