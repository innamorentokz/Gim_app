package com.gym.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.Exercise
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.ProgressionRecommendation
import com.gym.core.model.SetType
import com.gym.core.model.SmartProgressionEngine
import com.gym.core.model.UserProfile
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.repository.BackupRepository
import com.gym.core.model.repository.CoachRepository
import com.gym.core.model.repository.ExerciseRepository
import com.gym.core.model.repository.RestTimerController
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.UserProfileRepository
import com.gym.core.model.repository.WorkoutRepository
import com.gym.core.model.telemetry.TelemetryRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// [START:TASK-024] Pure MVI WorkoutViewModel decoupled from Room DAOs, Entities, and Android Context
data class RestTimerState(
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90
)

sealed interface WorkoutUiState {
    object Idle : WorkoutUiState
    data class Active(val workout: Workout) : WorkoutUiState
}

data class WorkoutScreenUiState(
    val workoutState: WorkoutUiState = WorkoutUiState.Idle,
    val completedWorkouts: List<Workout> = emptyList(),
    val elapsedSeconds: Long = 0L,
    val restTimer: RestTimerState = RestTimerState(),
    val recommendations: Map<Long, ProgressionRecommendation> = emptyMap(),
    val isAutoProgression: Boolean = false,
    val equipmentProfiles: Map<Equipment, EquipmentWeightProfile> =
        Equipment.entries.associateWith { EquipmentWeightProfile.defaultFor(it) },
    val allActiveExercises: List<Exercise> = emptyList()
)

sealed interface WorkoutIntent {
    data class StartFromTemplate(val templateId: Long) : WorkoutIntent
    data class StartEmptyWorkout(val title: String = "Свободная тренировка") : WorkoutIntent
    data class RepeatWorkout(val sourceWorkout: Workout) : WorkoutIntent
    data class FinishWorkout(val workoutId: Long) : WorkoutIntent
    data class DiscardWorkout(val workoutId: Long) : WorkoutIntent
    data class DeleteCompletedWorkout(val workoutId: Long) : WorkoutIntent
    data object ToggleAutoProgression : WorkoutIntent
    data class ApplyRecommendation(val workoutExerciseId: Long, val recommendation: ProgressionRecommendation) : WorkoutIntent
    data class AddExerciseToActive(val exercise: Exercise) : WorkoutIntent
    data class ReplaceExerciseInActive(val workoutExerciseId: Long, val newExercise: Exercise) : WorkoutIntent
    data class RemoveExerciseFromActive(val workoutExerciseId: Long) : WorkoutIntent
    data class AddSetToExercise(val workoutExerciseId: Long, val currentSetsCount: Int) : WorkoutIntent
    data class RemoveSet(val setId: Long) : WorkoutIntent
    data class ToggleSetCompletion(val setId: Long, val currentIsCompleted: Boolean, val defaultRestSeconds: Int = 90) : WorkoutIntent
    data class UpdateSetWeightAndReps(val setId: Long, val weight: Double, val reps: Int) : WorkoutIntent
    data class UpdateSetEffort(val setId: Long, val effort: PerceivedEffort) : WorkoutIntent
    data class AttachVideoToSet(val setId: Long, val uriString: String) : WorkoutIntent
    data class StartRestTimer(val seconds: Int = 90) : WorkoutIntent
    data class AdjustRestTimer(val deltaSeconds: Int) : WorkoutIntent
    data object StopRestTimer : WorkoutIntent
    data object ExportHistoryCsv : WorkoutIntent
    data object ExportFullBackupJson : WorkoutIntent
}

sealed interface WorkoutEffect {
    data class WorkoutFinished(val workoutId: Long) : WorkoutEffect
    data class ShareExport(val subject: String, val text: String, val chooserTitle: String) : WorkoutEffect
}

class WorkoutViewModel(
    private val workoutRepository: WorkoutRepository,
    private val templateRepository: TemplateRepository,
    private val coachRepository: CoachRepository,
    private val userProfileRepository: UserProfileRepository? = null,
    private val exerciseRepository: ExerciseRepository? = null,
    private val backupRepository: BackupRepository? = null,
    private val restTimerController: RestTimerController? = null,
    private val telemetryRepository: TelemetryRepository? = null
) : ViewModel() {

    private val _effects = Channel<WorkoutEffect>(Channel.BUFFERED)
    val effects: Flow<WorkoutEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<WorkoutUiState> = workoutRepository.getActiveWorkout()
        .map { workout ->
            if (workout != null) WorkoutUiState.Active(workout) else WorkoutUiState.Idle
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WorkoutUiState.Idle
        )

    val completedWorkouts: StateFlow<List<Workout>> = workoutRepository.getCompletedWorkouts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _workoutDurationSeconds = MutableStateFlow(0L)
    val workoutDurationSeconds: StateFlow<Long> = _workoutDurationSeconds.asStateFlow()

    private val _restTimerState = MutableStateFlow(RestTimerState())
    val restTimerState: StateFlow<RestTimerState> = _restTimerState.asStateFlow()

    private val _progressionRecommendations = MutableStateFlow<Map<Long, ProgressionRecommendation>>(emptyMap())
    val progressionRecommendations: StateFlow<Map<Long, ProgressionRecommendation>> = _progressionRecommendations.asStateFlow()

    private val _isAutoProgressionEnabled = MutableStateFlow(false)
    val isAutoProgressionEnabled: StateFlow<Boolean> = _isAutoProgressionEnabled.asStateFlow()

    val equipmentProfiles: StateFlow<Map<Equipment, EquipmentWeightProfile>> =
        (userProfileRepository?.getAllEquipmentSettings()
            ?: flowOf(Equipment.entries.associateWith { EquipmentWeightProfile.defaultFor(it) }))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = Equipment.entries.associateWith { EquipmentWeightProfile.defaultFor(it) }
            )

    val allActiveExercises: StateFlow<List<Exercise>> =
        (exerciseRepository?.getActiveExercises() ?: flowOf(emptyList()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // [START:TASK-027] Decouple high-frequency duration ticker from screenState to prevent whole-screen recomposition
    val screenState: StateFlow<WorkoutScreenUiState> = combine(
        combine(uiState, completedWorkouts, _restTimerState) { u, c, r ->
            WorkoutScreenUiState(
                workoutState = u,
                completedWorkouts = c,
                restTimer = r
            )
        },
        combine(_progressionRecommendations, _isAutoProgressionEnabled, equipmentProfiles, allActiveExercises) { rec, auto, eq, ex ->
            ruple4(rec, auto, eq, ex)
        }
    ) { base, extra ->
        base.copy(
            recommendations = extra.first,
            isAutoProgression = extra.second,
            equipmentProfiles = extra.third,
            allActiveExercises = extra.fourth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutScreenUiState()
    )
    // [END:TASK-027]

    private data class ruple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private var durationTimerJob: Job? = null
    private var restTimerJob: Job? = null

    init {
        // [AI-TASK:TASK-037] Clean up orphan/stale in-progress workouts older than 12h on start
        viewModelScope.launch {
            workoutRepository.cleanupStaleWorkouts(maxAgeHours = 12)
        }
        if (restTimerController != null) {
            viewModelScope.launch {
                restTimerController.timerState.collect { domainTimer ->
                    _restTimerState.value = RestTimerState(
                        isRunning = domainTimer.isRunning,
                        totalSeconds = domainTimer.totalSeconds,
                        remainingSeconds = domainTimer.remainingSeconds
                    )
                }
            }
        }
        viewModelScope.launch {
            uiState.collectLatest { state ->
                when (state) {
                    is WorkoutUiState.Active -> {
                        startDurationTicker(state.workout.startTime)
                        loadProgressionRecommendations(state.workout)
                    }
                    is WorkoutUiState.Idle -> {
                        durationTimerJob?.cancel()
                        _workoutDurationSeconds.value = 0L
                        stopRestTimer()
                        _progressionRecommendations.value = emptyMap()
                    }
                }
            }
        }
    }

    fun handleIntent(intent: WorkoutIntent) {
        when (intent) {
            is WorkoutIntent.StartFromTemplate -> startWorkoutFromTemplate(intent.templateId)
            is WorkoutIntent.StartEmptyWorkout -> startEmptyWorkout(intent.title)
            is WorkoutIntent.RepeatWorkout -> repeatWorkout(intent.sourceWorkout)
            is WorkoutIntent.FinishWorkout -> finishWorkout(intent.workoutId)
            is WorkoutIntent.DiscardWorkout -> discardWorkout(intent.workoutId)
            is WorkoutIntent.DeleteCompletedWorkout -> deleteCompletedWorkout(intent.workoutId)
            WorkoutIntent.ToggleAutoProgression -> toggleAutoProgression()
            is WorkoutIntent.ApplyRecommendation -> applyProgressionRecommendation(intent.workoutExerciseId, intent.recommendation)
            is WorkoutIntent.AddExerciseToActive -> addExerciseToActiveWorkout(intent.exercise)
            is WorkoutIntent.ReplaceExerciseInActive -> replaceExerciseInActiveWorkout(intent.workoutExerciseId, intent.newExercise)
            is WorkoutIntent.RemoveExerciseFromActive -> removeExerciseFromActiveWorkout(intent.workoutExerciseId)
            is WorkoutIntent.AddSetToExercise -> addSetToExercise(intent.workoutExerciseId, intent.currentSetsCount)
            is WorkoutIntent.RemoveSet -> removeSet(intent.setId)
            is WorkoutIntent.ToggleSetCompletion -> toggleSetCompletion(intent.setId, intent.currentIsCompleted, intent.defaultRestSeconds)
            is WorkoutIntent.UpdateSetWeightAndReps -> updateSetWeightAndReps(intent.setId, intent.weight, intent.reps)
            is WorkoutIntent.UpdateSetEffort -> updateSetEffort(intent.setId, intent.effort)
            is WorkoutIntent.AttachVideoToSet -> attachVideoToSet(intent.setId, intent.uriString)
            is WorkoutIntent.StartRestTimer -> startRestTimer(intent.seconds)
            is WorkoutIntent.AdjustRestTimer -> adjustRestTimer(intent.deltaSeconds)
            WorkoutIntent.StopRestTimer -> stopRestTimer()
            WorkoutIntent.ExportHistoryCsv -> {
                viewModelScope.launch {
                    val csv = backupRepository?.exportWorkoutsCsv() ?: return@launch
                    _effects.send(
                        WorkoutEffect.ShareExport(
                            subject = "The_Iron_Apex_Workouts.csv",
                            text = csv,
                            chooserTitle = "Экспорт тренировок (CSV)"
                        )
                    )
                }
            }
            WorkoutIntent.ExportFullBackupJson -> {
                viewModelScope.launch {
                    val json = backupRepository?.exportBackupJson() ?: return@launch
                    _effects.send(
                        WorkoutEffect.ShareExport(
                            subject = "The_Iron_Apex_Backup.json",
                            text = json,
                            chooserTitle = "Полный бэкап (JSON)"
                        )
                    )
                }
            }
        }
    }

    fun toggleAutoProgression() {
        _isAutoProgressionEnabled.update { enabled ->
            val next = !enabled
            if (next) {
                val recs = _progressionRecommendations.value
                recs.forEach { (exerciseId, rec) ->
                    applyProgressionRecommendation(exerciseId, rec)
                }
            }
            next
        }
    }

    private fun startDurationTicker(startTime: Long) {
        durationTimerJob?.cancel()
        durationTimerJob = viewModelScope.launch {
            while (isActive) {
                val elapsed = (System.currentTimeMillis() - startTime) / 1000
                // [AI-TASK:TASK-037] Clamp duration ticker to realistic 4h ceiling to avoid runaway display
                _workoutDurationSeconds.value = elapsed.coerceIn(0L, 14400L)
                delay(1000)
            }
        }
    }

    fun startRestTimer(seconds: Int = 90) {
        val safeSeconds = seconds.coerceAtLeast(1)
        restTimerController?.start(safeSeconds)
        telemetryRepository?.recordEvent(TelemetryRecord.restTimer(action = "start", targetSec = safeSeconds))
        restTimerJob?.cancel()
        _restTimerState.value = RestTimerState(isRunning = true, totalSeconds = safeSeconds, remainingSeconds = safeSeconds)
        restTimerJob = viewModelScope.launch {
            while (isActive && _restTimerState.value.remainingSeconds > 0) {
                delay(1000)
                _restTimerState.update { current ->
                    if (current.remainingSeconds > 1) {
                        current.copy(remainingSeconds = current.remainingSeconds - 1)
                    } else {
                        current.copy(isRunning = false, remainingSeconds = 0)
                    }
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        restTimerController?.adjust(deltaSeconds)
        _restTimerState.update { current ->
            val newRemaining = (current.remainingSeconds + deltaSeconds).coerceAtLeast(0)
            val newTotal = (current.totalSeconds + deltaSeconds).coerceAtLeast(newRemaining)
            current.copy(
                totalSeconds = newTotal,
                remainingSeconds = newRemaining,
                isRunning = newRemaining > 0
            )
        }
        if (_restTimerState.value.isRunning && restTimerJob?.isActive != true) {
            startRestTimer(_restTimerState.value.remainingSeconds)
        }
    }

    fun setRestTimer(seconds: Int) {
        startRestTimer(seconds)
    }

    fun stopRestTimer() {
        restTimerController?.stop()
        restTimerJob?.cancel()
        _restTimerState.value = RestTimerState(isRunning = false, remainingSeconds = 0)
    }

    fun attachVideoToSet(setId: Long, uriString: String) {
        viewModelScope.launch {
            coachRepository.attachVideoToSet(setId = setId, localVideoUri = uriString, durationSeconds = 60)
        }
    }

    fun getEquipmentProfile(equipment: Equipment): EquipmentWeightProfile {
        return equipmentProfiles.value[equipment] ?: EquipmentWeightProfile.defaultFor(equipment)
    }

    // [AI-TASK:TASK-018] Instant override weights/reps support for 1RM live recalculation
    private suspend fun computeRecommendationForExercise(
        exercise: WorkoutExercise,
        overrideSetId: Long? = null,
        overrideIsCompleted: Boolean? = null,
        effort: PerceivedEffort? = null,
        overrideWeight: Double? = null,
        overrideReps: Int? = null
    ): ProgressionRecommendation {
        val userProfile = userProfileRepository?.getUserProfileSync() ?: UserProfile()
        val currentSets = exercise.sets.map { set ->
            var s = set
            if (set.id == overrideSetId) {
                if (overrideIsCompleted != null) s = s.copy(isCompleted = overrideIsCompleted)
                if (effort != null) s = s.copy(effort = effort)
                if (overrideWeight != null) s = s.copy(weight = overrideWeight)
                if (overrideReps != null) s = s.copy(reps = overrideReps)
            }
            s
        }
        val currentCompleted = currentSets.filter { it.isCompleted && it.setType != SetType.WARMUP }
        val setsToAnalyze = if (currentCompleted.isNotEmpty()) {
            currentCompleted
        } else {
            workoutRepository.getLatestCompletedSetsForExercise(exercise.exercise.id, userProfile.id)
        }

        val profile = getEquipmentProfile(exercise.exercise.equipment)
        return SmartProgressionEngine.calculateGoalAwareLoad(
            previousSets = setsToAnalyze,
            equipmentProfile = profile,
            goal = userProfile.primaryGoal,
            experience = userProfile.experience
        )
    }

    fun loadProgressionRecommendations(workout: Workout) {
        viewModelScope.launch(Dispatchers.IO) {
            val recs = mutableMapOf<Long, ProgressionRecommendation>()
            for (exercise in workout.exercises) {
                recs[exercise.id] = computeRecommendationForExercise(exercise)
            }
            _progressionRecommendations.value = recs
        }
    }

    fun applyProgressionRecommendation(workoutExerciseId: Long, recommendation: ProgressionRecommendation) {
        viewModelScope.launch(Dispatchers.IO) {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val exercise = activeWorkout.exercises.find { it.id == workoutExerciseId } ?: return@launch
            val safeWeight = recommendation.suggestedWeight.coerceAtLeast(0.0)
            val parsedReps = recommendation.suggestedReps.split("-").firstOrNull()?.toIntOrNull() ?: 10

            for (set in exercise.sets) {
                if (!set.isCompleted) {
                    workoutRepository.updateSetWeightAndReps(
                        setId = set.id,
                        weight = safeWeight,
                        reps = parsedReps
                    )
                }
            }
        }
    }

    fun submitCoachFeedback(reviewId: Long, setId: Long, uri: String, comment: String, rating: Int, coachName: String) {
        viewModelScope.launch {
            coachRepository.submitCoachReview(
                reviewId = reviewId,
                setId = setId,
                localVideoUri = uri,
                feedbackComment = comment,
                coachRating = rating,
                coachName = coachName
            )
        }
    }

    private suspend fun getCurrentUserId(): String {
        return withContext(Dispatchers.IO) {
            userProfileRepository?.getUserProfileSync()?.id ?: "default_user"
        }
    }

    fun startWorkoutFromTemplate(templateId: Long) {
        viewModelScope.launch {
            val template = templateRepository.getTemplateWithExercises(templateId) ?: return@launch
            val currentUserId = getCurrentUserId()
            val newWorkoutId = workoutRepository.startWorkoutFromTemplate(template, currentUserId)
            telemetryRepository?.recordEvent(
                TelemetryRecord.workoutLifecycle(
                    action = "start",
                    workoutId = newWorkoutId,
                    templateId = templateId
                )
            )
        }
    }

    fun toggleSetCompletion(setId: Long, currentIsCompleted: Boolean, defaultRestSeconds: Int = 90) {
        viewModelScope.launch {
            val newCompleted = !currentIsCompleted
            val completedTime = if (newCompleted) System.currentTimeMillis() else null
            workoutRepository.updateSetCompletion(setId, newCompleted, completedTime)

            // [AI-TASK:TASK-037] Populate accurate set and exercise metadata in telemetry
            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            val currentExercise = active?.exercises?.find { ex -> ex.sets.any { it.id == setId } }
            val currentSet = currentExercise?.sets?.find { it.id == setId }

            telemetryRepository?.recordEvent(
                TelemetryRecord.setInteraction(
                    action = if (newCompleted) "complete_checkbox" else "uncheck",
                    workoutId = active?.id ?: 0L,
                    exerciseId = currentExercise?.exercise?.id ?: 0L,
                    setNumber = currentSet?.setNumber ?: 0,
                    weight = currentSet?.weight ?: 0.0,
                    reps = currentSet?.reps ?: 0,
                    isCompleted = newCompleted
                )
            )
            if (newCompleted) {
                startRestTimer(defaultRestSeconds)
            }

            if (currentExercise != null) {
                val updatedRec = computeRecommendationForExercise(
                    exercise = currentExercise,
                    overrideSetId = setId,
                    overrideIsCompleted = newCompleted
                )
                _progressionRecommendations.update { current ->
                    current + (currentExercise.id to updatedRec)
                }
                if (newCompleted && _isAutoProgressionEnabled.value) {
                    applyProgressionRecommendation(currentExercise.id, updatedRec)
                }
            }
        }
    }

    fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {
        viewModelScope.launch {
            val safeWeight = weight.coerceAtLeast(0.0)
            val safeReps = reps.coerceAtLeast(0)
            workoutRepository.updateSetWeightAndReps(
                setId = setId,
                weight = safeWeight,
                reps = safeReps
            )

            // [AI-TASK:TASK-037] Populate accurate set and exercise metadata in telemetry
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout
            val currentExercise = activeWorkout?.exercises?.find { ex -> ex.sets.any { it.id == setId } }
            val currentSet = currentExercise?.sets?.find { it.id == setId }

            telemetryRepository?.recordEvent(
                TelemetryRecord.setInteraction(
                    action = "edit_input",
                    workoutId = activeWorkout?.id ?: 0L,
                    exerciseId = currentExercise?.exercise?.id ?: 0L,
                    setNumber = currentSet?.setNumber ?: 0,
                    weight = safeWeight,
                    reps = safeReps
                )
            )

            if (activeWorkout == null) return@launch
            for (exercise in activeWorkout.exercises) {
                val setIndex = exercise.sets.indexOfFirst { it.id == setId }
                if (setIndex != -1) {
                    val subsequentSets = exercise.sets.drop(setIndex + 1)
                    for (nextSet in subsequentSets) {
                        if (!nextSet.isCompleted) {
                            workoutRepository.updateSetWeightAndReps(
                                setId = nextSet.id,
                                weight = safeWeight,
                                reps = safeReps
                            )
                        }
                    }
                    val updatedRec = computeRecommendationForExercise(
                        exercise = exercise,
                        overrideSetId = setId,
                        overrideWeight = safeWeight,
                        overrideReps = safeReps
                    )
                    _progressionRecommendations.update { current ->
                        current + (exercise.id to updatedRec)
                    }
                    // [AI-TASK:TASK-022] Do NOT auto-overwrite user manual weight edits with AI recommendations
                    break
                }
            }
        }
    }

    fun updateSetEffort(setId: Long, effort: PerceivedEffort) {
        viewModelScope.launch {
            workoutRepository.updateSetEffort(setId, effort)
            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            if (active != null) {
                val exercise = active.exercises.find { ex -> ex.sets.any { it.id == setId } }
                if (exercise != null) {
                    val updatedRec = computeRecommendationForExercise(
                        exercise = exercise,
                        overrideSetId = setId,
                        effort = effort
                    )
                    _progressionRecommendations.update { current ->
                        current + (exercise.id to updatedRec)
                    }
                    if (_isAutoProgressionEnabled.value) {
                        applyProgressionRecommendation(exercise.id, updatedRec)
                    }
                }
            }
        }
    }

    fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExercise: Exercise) {
        viewModelScope.launch(Dispatchers.IO) {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val workoutExercise = activeWorkout.exercises.find { it.id == workoutExerciseId } ?: return@launch

            workoutRepository.replaceExerciseInActiveWorkout(workoutExerciseId, newExercise.id)

            val currentUserId = getCurrentUserId()
            val prevSets = workoutRepository.getLatestCompletedSetsForExercise(newExercise.id, currentUserId)
            val profile = getEquipmentProfile(newExercise.equipment)
            val rec = SmartProgressionEngine.calculateGoalAwareLoad(
                previousSets = prevSets,
                equipmentProfile = profile
            )

            // [AI-TASK:TASK-031] Use last working set weight from chronological previous session
            val defaultWeight = if (prevSets.isNotEmpty()) prevSets.last().weight else rec.suggestedWeight
            for (set in workoutExercise.sets) {
                if (!set.isCompleted) {
                    workoutRepository.updateSetWeightAndReps(set.id, defaultWeight, set.reps)
                }
            }

            _progressionRecommendations.update { current ->
                current + (workoutExerciseId to rec)
            }
            if (_isAutoProgressionEnabled.value) {
                applyProgressionRecommendation(workoutExerciseId, rec)
            }
        }
    }

    fun removeExerciseFromActiveWorkout(workoutExerciseId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutRepository.removeExerciseFromActiveWorkout(workoutExerciseId)
            _progressionRecommendations.update { current ->
                current - workoutExerciseId
            }
        }
    }

    fun addSetToExercise(workoutExerciseId: Long, currentSetsCount: Int) {
        viewModelScope.launch {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout
            val exercise = activeWorkout?.exercises?.find { it.id == workoutExerciseId }
            val lastSet = exercise?.sets?.lastOrNull()
            val defaultWeight = lastSet?.weight ?: 0.0
            val defaultReps = lastSet?.reps ?: 0

            workoutRepository.addSetToExercise(
                workoutExerciseId = workoutExerciseId,
                setNumber = currentSetsCount + 1,
                defaultWeight = defaultWeight,
                defaultReps = defaultReps
            )
        }
    }

    fun removeSet(setId: Long) {
        viewModelScope.launch {
            workoutRepository.removeSet(setId)
        }
    }

    fun addExerciseToActiveWorkout(exercise: Exercise) {
        viewModelScope.launch {
            val current = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val nextOrder = current.exercises.size
            workoutRepository.addExerciseToActiveWorkout(
                workoutId = current.id,
                userId = current.userId,
                nextOrder = nextOrder,
                exercise = exercise
            )
        }
    }

    fun startEmptyWorkout(title: String = "Свободная тренировка") {
        viewModelScope.launch {
            val currentUserId = getCurrentUserId()
            val newWorkoutId = workoutRepository.startEmptyWorkout(title = title, userId = currentUserId)
            telemetryRepository?.recordEvent(
                TelemetryRecord.workoutLifecycle(
                    action = "start",
                    workoutId = newWorkoutId
                )
            )
        }
    }

    fun discardWorkout(workoutId: Long) {
        viewModelScope.launch {
            // [AI-TASK:TASK-037] Clamp duration to realistic 4h ceiling to avoid runaway cancel metrics
            val elapsed = _workoutDurationSeconds.value.toInt().coerceIn(0, 14400)
            telemetryRepository?.recordEvent(
                TelemetryRecord.workoutLifecycle(
                    action = "cancel",
                    workoutId = workoutId,
                    durationSec = elapsed
                )
            )
            stopRestTimer()
            durationTimerJob?.cancel()
            _workoutDurationSeconds.value = 0L
            _progressionRecommendations.value = emptyMap()
            workoutRepository.deleteWorkout(workoutId)
        }
    }

    fun deleteCompletedWorkout(workoutId: Long) {
        viewModelScope.launch {
            workoutRepository.deleteWorkout(workoutId)
        }
    }

    fun repeatWorkout(sourceWorkout: Workout) {
        viewModelScope.launch {
            val currentUserId = getCurrentUserId()
            workoutRepository.repeatWorkout(sourceWorkout, currentUserId)
        }
    }

    suspend fun getWorkoutDetails(workoutId: Long): Workout? {
        return withContext(Dispatchers.IO) {
            workoutRepository.getWorkoutById(workoutId)
        }
    }

    // [START:TASK-037] Realistic duration calculation preventing multi-hour runaway skew in telemetry & summary
    fun finishWorkout(workoutId: Long, onFinished: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            val now = System.currentTimeMillis()
            val completedSets = active?.exercises?.flatMap { it.sets }?.filter { it.isCompleted } ?: emptyList()
            val totalTonnage = completedSets.sumOf { it.weight * it.reps }
            val setsCount = completedSets.size

            val rawElapsed = _workoutDurationSeconds.value.toInt()
            val completedTimes = completedSets.mapNotNull { it.completedAt }
            val effectiveDurationSec = if (completedTimes.isNotEmpty() && active != null) {
                val minSetTime = completedTimes.minOrNull() ?: active.startTime
                val maxSetTime = completedTimes.maxOrNull() ?: now
                val effectiveStart = if (minSetTime - active.startTime > 2 * 3600 * 1000L) {
                    (minSetTime - 5 * 60 * 1000L).coerceAtLeast(active.startTime)
                } else {
                    active.startTime
                }
                val effectiveEnd = if (now - maxSetTime > 3600 * 1000L) {
                    maxSetTime + 2 * 60 * 1000L
                } else {
                    now
                }
                ((effectiveEnd - effectiveStart) / 1000).toInt().coerceIn(60, 14400)
            } else {
                rawElapsed.coerceIn(0, 14400)
            }

            telemetryRepository?.recordEvent(
                TelemetryRecord.workoutLifecycle(
                    action = "finish",
                    workoutId = workoutId,
                    durationSec = effectiveDurationSec,
                    setsCount = setsCount,
                    tonnage = totalTonnage
                )
            )
            workoutRepository.finishWorkout(workoutId)
            stopRestTimer()
            _progressionRecommendations.value = emptyMap()
            _effects.send(WorkoutEffect.WorkoutFinished(workoutId))
            onFinished(workoutId)
        }
    }
    // [END:TASK-037]
}
// [END:TASK-024]
