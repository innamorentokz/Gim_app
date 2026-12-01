package com.gym.feature.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.TemplateExercise
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.UUID

// [START:TASK-024] Clean MVI TemplatesViewModel using TemplateRepository (zero :core:database dependency)
sealed interface TemplatesEffect {
    data class TemplateSaved(val templateId: Long) : TemplatesEffect
}

class TemplatesViewModel(
    private val templateRepository: TemplateRepository,
    private val workoutRepository: WorkoutRepository? = null
) : ViewModel() {

    private val _effects = Channel<TemplatesEffect>(Channel.BUFFERED)
    val effects: Flow<TemplatesEffect> = _effects.receiveAsFlow()

    // [START:TASK-044] Combined template catalog with reactive weekly completion status
    val listUiState: StateFlow<TemplatesListUiState> = combine(
        templateRepository.getAllTemplatesWithExercises(),
        templateRepository.getActivePlanWithDaysFlow(),
        templateRepository.getAllPlansWithDaysFlow(),
        workoutRepository?.getCompletedWorkouts() ?: flowOf(emptyList())
    ) { templatesList, activePlan, allPlans, completedWorkouts ->
        val now = try {
            LocalDate.now()
        } catch (e: Exception) {
            LocalDate.of(2026, 11, 23)
        }
        val zone = try {
            ZoneId.systemDefault()
        } catch (e: Exception) {
            ZoneId.of("UTC")
        }

        val startOfToday = now.atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfToday = now.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val monday = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val startOfWeek = monday.atStartOfDay(zone).toInstant().toEpochMilli()
        val endOfWeek = monday.plusDays(7).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val workoutsToday = completedWorkouts.filter { w ->
            val timestamp = w.endTime ?: w.startTime
            timestamp in startOfToday..endOfToday
        }

        val completedDaysOfWeek = completedWorkouts
            .filter { w ->
                val timestamp = w.endTime ?: w.startTime
                timestamp in startOfWeek..endOfWeek
            }
            .map { w ->
                val timestamp = w.endTime ?: w.startTime
                Instant.ofEpochMilli(timestamp).atZone(zone).dayOfWeek.value
            }
            .toSet()

        TemplatesListUiState(
            isLoading = false,
            templates = templatesList,
            activePlan = activePlan,
            allPlans = allPlans,
            completedWorkoutsToday = workoutsToday,
            completedDaysOfWeek = completedDaysOfWeek
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TemplatesListUiState(isLoading = true)
    )
    // [END:TASK-044]

    fun selectActivePlan(planId: Long) {
        viewModelScope.launch {
            templateRepository.setActivePlan(planId)
        }
    }

    private val _editorUiState = MutableStateFlow(TemplateEditorUiState())
    val editorUiState: StateFlow<TemplateEditorUiState> = _editorUiState.asStateFlow()

    private var activeEditorSessionId: String? = null
    private var currentEditingTemplateId: Long? = null

    fun initEditor(templateId: Long = 0, forceReset: Boolean = false) {
        if (!forceReset && currentEditingTemplateId == templateId && activeEditorSessionId != null) {
            return
        }
        currentEditingTemplateId = templateId
        activeEditorSessionId = UUID.randomUUID().toString()

        if (templateId == 0L) {
            _editorUiState.value = TemplateEditorUiState(templateId = 0L)
        } else {
            viewModelScope.launch {
                val existing = templateRepository.getTemplateWithExercises(templateId)
                if (existing != null) {
                    _editorUiState.value = TemplateEditorUiState(
                        templateId = existing.id,
                        title = existing.title,
                        description = existing.description.orEmpty(),
                        exercises = existing.exercises.map {
                            TemplateExerciseDraft(
                                exercise = it.exercise,
                                supersetId = it.supersetId,
                                targetSetsCount = it.targetSetsCount,
                                defaultRestSeconds = it.defaultRestSeconds
                            )
                        }
                    )
                }
            }
        }
    }

    fun clearEditorSession() {
        activeEditorSessionId = null
        currentEditingTemplateId = null
        _editorUiState.value = TemplateEditorUiState()
    }

    fun handleIntent(intent: TemplateEditorIntent) {
        when (intent) {
            is TemplateEditorIntent.ChangeTitle -> {
                _editorUiState.update { it.copy(title = intent.title) }
            }
            is TemplateEditorIntent.ChangeDescription -> {
                _editorUiState.update { it.copy(description = intent.description) }
            }
            is TemplateEditorIntent.AddExercise -> {
                _editorUiState.update { state ->
                    state.copy(
                        exercises = state.exercises + TemplateExerciseDraft(
                            exercise = intent.exercise,
                            defaultRestSeconds = intent.exercise.defaultRestSeconds
                        )
                    )
                }
            }
            is TemplateEditorIntent.RemoveExercise -> {
                _editorUiState.update { state ->
                    state.copy(exercises = state.exercises.filterNot { it.tempId == intent.tempId })
                }
            }
            is TemplateEditorIntent.UpdateSetsCount -> {
                _editorUiState.update { state ->
                    state.copy(
                        exercises = state.exercises.map {
                            if (it.tempId == intent.tempId) it.copy(targetSetsCount = intent.count) else it
                        }
                    )
                }
            }
            is TemplateEditorIntent.UpdateRestSeconds -> {
                _editorUiState.update { state ->
                    state.copy(
                        exercises = state.exercises.map {
                            if (it.tempId == intent.tempId) it.copy(defaultRestSeconds = intent.seconds) else it
                        }
                    )
                }
            }
            is TemplateEditorIntent.LinkAsSuperset -> {
                val groupSupersetId = UUID.randomUUID().toString()
                _editorUiState.update { state ->
                    state.copy(
                        exercises = state.exercises.map { item ->
                            if (item.tempId == intent.firstTempId || item.tempId == intent.secondTempId) {
                                item.copy(supersetId = groupSupersetId)
                            } else {
                                item
                            }
                        }
                    )
                }
            }
            is TemplateEditorIntent.UnlinkFromSuperset -> {
                _editorUiState.update { state ->
                    state.copy(
                        exercises = state.exercises.map {
                            if (it.tempId == intent.tempId) it.copy(supersetId = null) else it
                        }
                    )
                }
            }
            is TemplateEditorIntent.SaveTemplate -> {
                saveTemplate()
            }
        }
    }

    fun saveTemplate(onSaved: ((Long) -> Unit)? = null) {
        val state = _editorUiState.value
        if (state.title.isBlank() || state.exercises.isEmpty()) return

        viewModelScope.launch {
            _editorUiState.update { it.copy(isSaving = true) }

            val template = WorkoutTemplate(
                id = state.templateId,
                title = state.title.trim(),
                description = state.description.trim().ifBlank { null }
            )

            val exercises = state.exercises.mapIndexed { index, draft ->
                TemplateExercise(
                    exercise = draft.exercise,
                    orderIndex = index,
                    supersetId = draft.supersetId,
                    targetSetsCount = draft.targetSetsCount,
                    defaultRestSeconds = draft.defaultRestSeconds
                )
            }

            val savedId = templateRepository.saveTemplateWithExercises(template, exercises)
            clearEditorSession()
            _editorUiState.update { it.copy(isSaving = false, isSaved = true) }
            _effects.send(TemplatesEffect.TemplateSaved(savedId))
            onSaved?.invoke(savedId)
        }
    }

    fun deleteTemplate(id: Long) {
        viewModelScope.launch {
            templateRepository.deleteTemplate(id)
        }
    }
}
// [END:TASK-024]
