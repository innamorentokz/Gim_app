package com.gym.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.Exercise
import com.gym.core.model.FullHistorySnapshot
import com.gym.core.model.MuscleGroup
import com.gym.core.model.MuscleReadinessState
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.ProgressionRecommendation
import com.gym.core.model.SetType
import com.gym.core.model.SmartProgressionEngine
import com.gym.core.model.TrainingHistoryAnalyzer
import com.gym.core.model.UserProfile
import com.gym.core.model.WarmupCalculator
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
import kotlinx.coroutines.flow.flowOn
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
    val allActiveExercises: List<Exercise> = emptyList(),
    // [AI-TASK:TASK-046] Full-history muscle readiness map
    val muscleReadiness: Map<MuscleGroup, MuscleReadinessState> = emptyMap()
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
    // [AI-TASK:TASK-044] Added updateTemplate parameter to sync exercise replacement with parent template
    data class ReplaceExerciseInActive(
        val workoutExerciseId: Long,
        val newExercise: Exercise,
        val updateTemplate: Boolean = false
    ) : WorkoutIntent
    data class RemoveExerciseFromActive(val workoutExerciseId: Long) : WorkoutIntent
    data class AddSetToExercise(val workoutExerciseId: Long, val currentSetsCount: Int) : WorkoutIntent
    data class RemoveSet(val setId: Long) : WorkoutIntent
    data class ToggleSetCompletion(val setId: Long, val currentIsCompleted: Boolean, val defaultRestSeconds: Int = 90) : WorkoutIntent
    data class UpdateSetWeightAndReps(val setId: Long, val weight: Double, val reps: Int) : WorkoutIntent
    // [START:TASK-038] Intents for setType toggling, warmup pyramid generation & machine stack limit
    data class ToggleSetType(val setId: Long, val currentType: SetType) : WorkoutIntent
    data class UpdateSet(val setId: Long, val weight: Double, val reps: Int, val setType: SetType) : WorkoutIntent
    data class AddWarmupPyramid(val workoutExerciseId: Long) : WorkoutIntent
    data class SetExerciseMaxWeight(val exerciseId: Long, val maxWeight: Double?) : WorkoutIntent
    // [END:TASK-038]
    // [START:TASK-045] One-tap save & complete intent + plate calculator telemetry intent
    data class SaveAndCompleteSet(
        val setId: Long,
        val weight: Double,
        val reps: Int,
        val setType: SetType,
        val defaultRestSeconds: Int = 90
    ) : WorkoutIntent
    data class LogPlateCalculatorOpened(val setId: Long?, val weight: Double) : WorkoutIntent
    // [END:TASK-045]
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

    // [AI-TASK:TASK-046] Reactive full-history Fitness-Fatigue snapshot computed off main thread
    val historySnapshot: StateFlow<FullHistorySnapshot> = completedWorkouts
        .map { workouts -> TrainingHistoryAnalyzer.analyzeHistory(workouts) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FullHistorySnapshot(0L, 0, emptyMap())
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
        combine(_progressionRecommendations, _isAutoProgressionEnabled, equipmentProfiles, allActiveExercises, historySnapshot) { rec, auto, eq, ex, snap ->
            Tuple5(rec, auto, eq, ex, snap)
        }
    ) { base, extra ->
        base.copy(
            recommendations = extra.first,
            isAutoProgression = extra.second,
            equipmentProfiles = extra.third,
            allActiveExercises = extra.fourth,
            muscleReadiness = extra.fifth.muscleReadiness
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutScreenUiState()
    )
    // [END:TASK-027]

    private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)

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
                        stopRestTimer(logSkip = false)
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
            is WorkoutIntent.ReplaceExerciseInActive -> replaceExerciseInActiveWorkout(intent.workoutExerciseId, intent.newExercise, intent.updateTemplate)
            is WorkoutIntent.RemoveExerciseFromActive -> removeExerciseFromActiveWorkout(intent.workoutExerciseId)
            is WorkoutIntent.AddSetToExercise -> addSetToExercise(intent.workoutExerciseId, intent.currentSetsCount)
            is WorkoutIntent.RemoveSet -> removeSet(intent.setId)
            is WorkoutIntent.ToggleSetCompletion -> toggleSetCompletion(intent.setId, intent.currentIsCompleted, intent.defaultRestSeconds)
            is WorkoutIntent.UpdateSetWeightAndReps -> updateSetWeightAndReps(intent.setId, intent.weight, intent.reps)
            // [AI-TASK:TASK-038] Handle warmup pyramid, setType toggling and max weight intents
            is WorkoutIntent.ToggleSetType -> toggleSetType(intent.setId, intent.currentType)
            is WorkoutIntent.UpdateSet -> updateSet(intent.setId, intent.weight, intent.reps, intent.setType)
            is WorkoutIntent.AddWarmupPyramid -> addWarmupPyramid(intent.workoutExerciseId)
            is WorkoutIntent.SetExerciseMaxWeight -> setExerciseMaxWeight(intent.exerciseId, intent.maxWeight)
            // [START:TASK-045] Handle one-tap save & complete and plate calculator telemetry
            is WorkoutIntent.SaveAndCompleteSet -> saveAndCompleteSet(
                setId = intent.setId,
                weight = intent.weight,
                reps = intent.reps,
                setType = intent.setType,
                defaultRestSeconds = intent.defaultRestSeconds
            )
            is WorkoutIntent.LogPlateCalculatorOpened -> logPlateCalculatorOpened(intent.setId, intent.weight)
            // [END:TASK-045]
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
            // [AI-TASK:TASK-045] Log auto-progression feature toggle
            telemetryRepository?.recordEvent(
                TelemetryRecord.featureUse(
                    featureName = "auto_progression",
                    details = mapOf("enabled" to next)
                )
            )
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
                var completedTotalSec: Int? = null
                _restTimerState.update { current ->
                    if (current.remainingSeconds > 1) {
                        current.copy(remainingSeconds = current.remainingSeconds - 1)
                    } else {
                        if (current.isRunning) {
                            completedTotalSec = current.totalSeconds
                        }
                        current.copy(isRunning = false, remainingSeconds = 0)
                    }
                }
                // [AI-TASK:TASK-045] Log rest timer natural completion
                completedTotalSec?.let { total ->
                    telemetryRepository?.recordEvent(
                        TelemetryRecord.restTimer(
                            action = "complete",
                            targetSec = total,
                            actualRestSec = total
                        )
                    )
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        restTimerController?.adjust(deltaSeconds)
        var updatedTotal = _restTimerState.value.totalSeconds
        _restTimerState.update { current ->
            val newRemaining = (current.remainingSeconds + deltaSeconds).coerceAtLeast(0)
            val newTotal = (current.totalSeconds + deltaSeconds).coerceAtLeast(newRemaining)
            updatedTotal = newTotal
            current.copy(
                totalSeconds = newTotal,
                remainingSeconds = newRemaining,
                isRunning = newRemaining > 0
            )
        }
        // [AI-TASK:TASK-045] Log rest timer adjustment
        telemetryRepository?.recordEvent(
            TelemetryRecord.restTimer(
                action = "adjust",
                targetSec = updatedTotal,
                actualRestSec = deltaSeconds
            )
        )
        if (_restTimerState.value.isRunning && restTimerJob?.isActive != true) {
            startRestTimer(_restTimerState.value.remainingSeconds)
        }
    }

    fun setRestTimer(seconds: Int) {
        startRestTimer(seconds)
    }

    // [AI-TASK:TASK-045] Log user-initiated timer skip with actual elapsed rest seconds
    fun stopRestTimer(logSkip: Boolean = true) {
        val current = _restTimerState.value
        if (logSkip && current.isRunning) {
            val elapsed = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(0)
            telemetryRepository?.recordEvent(
                TelemetryRecord.restTimer(
                    action = "skip",
                    targetSec = current.totalSeconds,
                    actualRestSec = elapsed
                )
            )
        }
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
            experience = userProfile.experience,
            maxWeight = exercise.exercise.maxWeight,
            exerciseName = exercise.exercise.name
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

    // [START:TASK-043] Warmup isolation & pyramid-preserving AI progression
    fun applyProgressionRecommendation(workoutExerciseId: Long, recommendation: ProgressionRecommendation) {
        viewModelScope.launch {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val exercise = activeWorkout.exercises.find { it.id == workoutExerciseId } ?: return@launch
            // [AI-TASK:TASK-041] Enforce 0.0 kg for bodyweight and stretching exercises
            val isBodyweightOrStretch = exercise.exercise.equipment == Equipment.BODYWEIGHT ||
                SmartProgressionEngine.isStretchingExercise(exercise.exercise.name)
            val safeWeight = if (isBodyweightOrStretch) 0.0 else recommendation.suggestedWeight.coerceAtLeast(0.0)
            val parsedReps = recommendation.suggestedReps.split("-").firstOrNull()?.toIntOrNull() ?: 10

            val workingSets = exercise.sets.filter { it.setType != SetType.WARMUP }
            val uncompletedWorkingSets = workingSets.filter { !it.isCompleted }
            if (uncompletedWorkingSets.isEmpty()) return@launch

            val distinctWorkingWeights = workingSets.map { it.weight }.filter { it > 0.0 }.distinct()
            val maxExistingWeight = workingSets.maxOfOrNull { it.weight } ?: 0.0

            // [AI-TASK:TASK-043] Never overwrite established user weights with standard fallbacks (e.g. 80kg -> 20kg default)
            if (maxExistingWeight > 0.0 && safeWeight < maxExistingWeight) {
                return@launch
            }

            val hasCustomPyramid = distinctWorkingWeights.size > 1

            if (hasCustomPyramid && !isBodyweightOrStretch) {
                // Preserve progressive pyramid: apply delta relative to the reference working weight
                val refWeight = workingSets.lastOrNull { it.weight > 0.0 }?.weight ?: safeWeight
                val delta = (safeWeight - refWeight).coerceAtLeast(0.0)
                if (delta > 0.0) {
                    for (set in uncompletedWorkingSets) {
                        val targetSetWeight = (set.weight + delta).coerceAtLeast(0.0)
                        workoutRepository.updateSetWeightAndReps(
                            setId = set.id,
                            weight = targetSetWeight,
                            reps = parsedReps
                        )
                    }
                }
            } else {
                for (set in uncompletedWorkingSets) {
                    val finalWeight = if (set.weight > 0.0 && safeWeight <= set.weight) set.weight else safeWeight
                    workoutRepository.updateSetWeightAndReps(
                        setId = set.id,
                        weight = finalWeight,
                        reps = parsedReps
                    )
                }
            }
        }
    }
    // [END:TASK-043]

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
                    isCompleted = newCompleted,
                    setType = currentSet?.setType?.name
                )
            )
            // [AI-TASK:TASK-045] Suppress rest timer on completing the final remaining set of the workout
            if (newCompleted) {
                val hasRemainingUncompletedSets = active?.exercises
                    ?.flatMap { it.sets }
                    ?.any { it.id != setId && !it.isCompleted }
                    ?: true
                if (hasRemainingUncompletedSets) {
                    startRestTimer(defaultRestSeconds)
                } else {
                    stopRestTimer(logSkip = false)
                }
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
                // [AI-TASK:TASK-043] Warmup isolation: completing warmup sets does not auto-overwrite target working sets
                if (newCompleted && _isAutoProgressionEnabled.value && currentSet?.setType != SetType.WARMUP) {
                    applyProgressionRecommendation(currentExercise.id, updatedRec)
                }
            }
        }
    }

    fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {
        viewModelScope.launch {
            val safeWeight = weight.coerceAtLeast(0.0)
            val safeReps = reps.coerceAtLeast(0)
            applySetWeightAndRepsInternal(
                setId = setId,
                safeWeight = safeWeight,
                safeReps = safeReps,
                logEditInput = true
            )
        }
    }

    // [START:TASK-045] Shared internal helper preventing race conditions between edit and one-tap save&complete
    private suspend fun applySetWeightAndRepsInternal(
        setId: Long,
        safeWeight: Double,
        safeReps: Int,
        logEditInput: Boolean
    ) {
        workoutRepository.updateSetWeightAndReps(
            setId = setId,
            weight = safeWeight,
            reps = safeReps
        )

        // [AI-TASK:TASK-037] Populate accurate set and exercise metadata in telemetry
        val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout
        val currentExercise = activeWorkout?.exercises?.find { ex -> ex.sets.any { it.id == setId } }
        val currentSet = currentExercise?.sets?.find { it.id == setId }

        if (logEditInput) {
            telemetryRepository?.recordEvent(
                TelemetryRecord.setInteraction(
                    action = "edit_input",
                    workoutId = activeWorkout?.id ?: 0L,
                    exerciseId = currentExercise?.exercise?.id ?: 0L,
                    setNumber = currentSet?.setNumber ?: 0,
                    weight = safeWeight,
                    reps = safeReps,
                    isCompleted = currentSet?.isCompleted ?: false,
                    setType = currentSet?.setType?.name
                )
            )
        }

        if (activeWorkout == null) return
        for (exercise in activeWorkout.exercises) {
            val setIndex = exercise.sets.indexOfFirst { it.id == setId }
            if (setIndex != -1) {
                val changedSet = exercise.sets[setIndex]
                val originalWeight = changedSet.weight
                val subsequentSets = exercise.sets.drop(setIndex + 1)
                // [AI-TASK:TASK-043] Warmup isolation + [AI-TASK:TASK-045] Pyramid-safe cascade
                for (nextSet in subsequentSets) {
                    if (!nextSet.isCompleted) {
                        val isBothWarmup = changedSet.setType == SetType.WARMUP && nextSet.setType == SetType.WARMUP
                        val isBothWorking = changedSet.setType != SetType.WARMUP && nextSet.setType != SetType.WARMUP
                        val isFlatOrUnset = nextSet.weight == 0.0 || nextSet.weight == originalWeight
                        if (isBothWarmup || (isBothWorking && isFlatOrUnset)) {
                            workoutRepository.updateSetWeightAndReps(
                                setId = nextSet.id,
                                weight = safeWeight,
                                reps = safeReps
                            )
                        }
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

    fun saveAndCompleteSet(
        setId: Long,
        weight: Double,
        reps: Int,
        setType: SetType,
        defaultRestSeconds: Int = 90
    ) {
        viewModelScope.launch {
            val safeWeight = weight.coerceAtLeast(0.0)
            val safeReps = reps.coerceAtLeast(0)
            workoutRepository.updateSetType(setId, setType)
            if (setType == SetType.FAILURE) {
                workoutRepository.updateSetEffort(setId, PerceivedEffort.FAILURE)
            }
            applySetWeightAndRepsInternal(
                setId = setId,
                safeWeight = safeWeight,
                safeReps = safeReps,
                logEditInput = false
            )
            workoutRepository.updateSetCompletion(setId, true, System.currentTimeMillis())

            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            val currentExercise = active?.exercises?.find { ex -> ex.sets.any { it.id == setId } }
            val currentSet = currentExercise?.sets?.find { it.id == setId }

            telemetryRepository?.recordEvent(
                TelemetryRecord.setInteraction(
                    action = "complete_checkbox",
                    workoutId = active?.id ?: 0L,
                    exerciseId = currentExercise?.exercise?.id ?: 0L,
                    setNumber = currentSet?.setNumber ?: 0,
                    weight = safeWeight,
                    reps = safeReps,
                    isCompleted = true,
                    setType = setType.name
                )
            )

            val hasRemainingUncompletedSets = active?.exercises
                ?.flatMap { it.sets }
                ?.any { it.id != setId && !it.isCompleted }
                ?: true
            if (hasRemainingUncompletedSets) {
                startRestTimer(defaultRestSeconds)
            } else {
                stopRestTimer(logSkip = false)
            }

            if (currentExercise != null) {
                val updatedRec = computeRecommendationForExercise(
                    exercise = currentExercise,
                    overrideSetId = setId,
                    overrideIsCompleted = true,
                    overrideWeight = safeWeight,
                    overrideReps = safeReps
                )
                _progressionRecommendations.update { current ->
                    current + (currentExercise.id to updatedRec)
                }
                if (_isAutoProgressionEnabled.value && setType != SetType.WARMUP) {
                    applyProgressionRecommendation(currentExercise.id, updatedRec)
                }
            }
        }
    }

    fun logPlateCalculatorOpened(setId: Long?, weight: Double) {
        val active = (uiState.value as? WorkoutUiState.Active)?.workout
        val currentExercise = setId?.let { id -> active?.exercises?.find { ex -> ex.sets.any { it.id == id } } }
        val currentSet = setId?.let { id -> currentExercise?.sets?.find { it.id == id } }
        telemetryRepository?.recordEvent(
            TelemetryRecord.setInteraction(
                action = "open_plate_calc",
                workoutId = active?.id ?: 0L,
                exerciseId = currentExercise?.exercise?.id ?: 0L,
                setNumber = currentSet?.setNumber ?: 0,
                weight = weight,
                reps = currentSet?.reps ?: 0,
                isCompleted = currentSet?.isCompleted ?: false,
                openedPlateCalc = true,
                setType = currentSet?.setType?.name
            )
        )
    }
    // [END:TASK-045]

    // [START:TASK-038] SetType cycling, full set updating, warmup pyramid generation & machine stack limit
    fun toggleSetType(setId: Long, currentType: SetType) {
        val nextType = when (currentType) {
            SetType.NORMAL -> SetType.WARMUP
            SetType.WARMUP -> SetType.DROP
            SetType.DROP -> SetType.FAILURE
            SetType.FAILURE -> SetType.NORMAL
        }
        viewModelScope.launch {
            workoutRepository.updateSetType(setId, nextType)
            // [AI-TASK:TASK-043] Sync SetType.FAILURE with PerceivedEffort.FAILURE
            if (nextType == SetType.FAILURE) {
                workoutRepository.updateSetEffort(setId, PerceivedEffort.FAILURE)
            }
            // [AI-TASK:TASK-045] Log set type change
            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            val currentExercise = active?.exercises?.find { ex -> ex.sets.any { it.id == setId } }
            val currentSet = currentExercise?.sets?.find { it.id == setId }
            telemetryRepository?.recordEvent(
                TelemetryRecord.setInteraction(
                    action = "change_set_type",
                    workoutId = active?.id ?: 0L,
                    exerciseId = currentExercise?.exercise?.id ?: 0L,
                    setNumber = currentSet?.setNumber ?: 0,
                    weight = currentSet?.weight ?: 0.0,
                    reps = currentSet?.reps ?: 0,
                    isCompleted = currentSet?.isCompleted ?: false,
                    setType = nextType.name
                )
            )
        }
    }

    fun updateSet(setId: Long, weight: Double, reps: Int, setType: SetType) {
        viewModelScope.launch {
            workoutRepository.updateSetType(setId, setType)
            // [AI-TASK:TASK-043] Sync SetType.FAILURE with PerceivedEffort.FAILURE
            if (setType == SetType.FAILURE) {
                workoutRepository.updateSetEffort(setId, PerceivedEffort.FAILURE)
            }
            val safeWeight = weight.coerceAtLeast(0.0)
            val safeReps = reps.coerceAtLeast(0)
            applySetWeightAndRepsInternal(
                setId = setId,
                safeWeight = safeWeight,
                safeReps = safeReps,
                logEditInput = true
            )
        }
    }

    fun addWarmupPyramid(workoutExerciseId: Long) {
        viewModelScope.launch {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val workoutExercise = activeWorkout.exercises.find { it.id == workoutExerciseId } ?: return@launch

            // [AI-TASK:TASK-043] Prevent duplicate warmup stacking if warmups are already present
            val existingWarmups = workoutExercise.sets.filter { it.setType == SetType.WARMUP }
            if (existingWarmups.isNotEmpty()) {
                return@launch
            }

            val equipment = workoutExercise.exercise.equipment
            val profile = getEquipmentProfile(equipment)

            // Target working weight from first non-warmup set or recommendation or 20 kg
            val workingSets = workoutExercise.sets.filter { it.setType != SetType.WARMUP }
            val targetWeight = workingSets.firstOrNull { it.weight > 0.0 }?.weight
                ?: workoutExercise.sets.firstOrNull { it.weight > 0.0 }?.weight
                ?: _progressionRecommendations.value[workoutExerciseId]?.suggestedWeight
                ?: 20.0

            // [START:TASK-046] Context-aware adaptive warmup pyramid using intra-session & full-history context
            val snapshot = historySnapshot.value.takeIf { it.totalWorkoutsAnalyzed > 0 }
                ?: TrainingHistoryAnalyzer.analyzeHistory(completedWorkouts.value)
            val sessionContext = TrainingHistoryAnalyzer.buildSessionContext(
                activeWorkout = activeWorkout,
                targetWorkoutExerciseId = workoutExerciseId,
                historySnapshot = snapshot
            )
            val warmupPlan = WarmupCalculator.calculateAdaptiveWarmupPlan(
                targetWeight = targetWeight,
                equipment = equipment,
                profile = profile,
                sessionContext = sessionContext
            )
            val warmupSets = warmupPlan.sets
            if (warmupSets.isNotEmpty()) {
                workoutRepository.addWarmupSetsToExercise(workoutExerciseId, warmupSets)
                // [AI-TASK:TASK-045] Log warmup pyramid generation
                telemetryRepository?.recordEvent(
                    TelemetryRecord.featureUse(
                        featureName = "warmup_pyramid",
                        details = mapOf(
                            "exercise_id" to workoutExercise.exercise.id,
                            "warmup_count" to warmupSets.size,
                            "warmup_mode" to warmupPlan.mode.name
                        )
                    )
                )
            }
            // [END:TASK-046]
        }
    }

    fun setExerciseMaxWeight(exerciseId: Long, maxWeight: Double?) {
        viewModelScope.launch {
            exerciseRepository?.updateExerciseMaxWeight(exerciseId, maxWeight)
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            for (ex in activeWorkout.exercises) {
                if (ex.exercise.id == exerciseId) {
                    val updatedRec = computeRecommendationForExercise(ex)
                    _progressionRecommendations.update { current ->
                        current + (ex.id to updatedRec)
                    }
                }
            }
        }
    }
    // [END:TASK-038]

    fun updateSetEffort(setId: Long, effort: PerceivedEffort) {
        viewModelScope.launch {
            workoutRepository.updateSetEffort(setId, effort)
            val active = (uiState.value as? WorkoutUiState.Active)?.workout
            if (active != null) {
                val exercise = active.exercises.find { ex -> ex.sets.any { it.id == setId } }
                val currentSet = exercise?.sets?.find { it.id == setId }
                // [AI-TASK:TASK-045] Log RPE / PerceivedEffort selection
                telemetryRepository?.recordEvent(
                    TelemetryRecord.setInteraction(
                        action = "set_effort",
                        workoutId = active.id,
                        exerciseId = exercise?.exercise?.id ?: 0L,
                        setNumber = currentSet?.setNumber ?: 0,
                        weight = currentSet?.weight ?: 0.0,
                        reps = currentSet?.reps ?: 0,
                        isCompleted = currentSet?.isCompleted ?: false,
                        rpe = effort.approximateRpe.toDouble(),
                        setType = currentSet?.setType?.name
                    )
                )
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

    // [START:TASK-044] Replaces exercise in active workout and optionally updates parent template
    fun replaceExerciseInActiveWorkout(
        workoutExerciseId: Long,
        newExercise: Exercise,
        updateTemplate: Boolean = false
    ) {
        viewModelScope.launch {
            val activeWorkout = (uiState.value as? WorkoutUiState.Active)?.workout ?: return@launch
            val workoutExercise = activeWorkout.exercises.find { it.id == workoutExerciseId } ?: return@launch
            val oldExerciseId = workoutExercise.exercise.id

            workoutRepository.replaceExerciseInActiveWorkout(workoutExerciseId, newExercise.id)

            val parentTemplateId = activeWorkout.templateId
            if (updateTemplate && parentTemplateId != null) {
                templateRepository.replaceExerciseInTemplate(
                    templateId = parentTemplateId,
                    oldExerciseId = oldExerciseId,
                    newExercise = newExercise
                )
            }

            val currentUserId = getCurrentUserId()
            val prevSets = workoutRepository.getLatestCompletedSetsForExercise(newExercise.id, currentUserId)
            val profile = getEquipmentProfile(newExercise.equipment)
            val rec = SmartProgressionEngine.calculateGoalAwareLoad(
                previousSets = prevSets,
                equipmentProfile = profile,
                exerciseName = newExercise.name
            )

            // [AI-TASK:TASK-031] Use last working set weight from chronological previous session (guard 0.0 for bodyweight/stretch)
            val isBodyweightOrStretch = newExercise.equipment == Equipment.BODYWEIGHT ||
                SmartProgressionEngine.isStretchingExercise(newExercise.name)
            val defaultWeight = if (isBodyweightOrStretch) 0.0 else (if (prevSets.isNotEmpty()) prevSets.last().weight else rec.suggestedWeight)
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

    fun syncWorkoutToTemplate(templateId: Long, workoutExercises: List<WorkoutExercise>) {
        viewModelScope.launch {
            templateRepository.syncWorkoutStructureToTemplate(templateId, workoutExercises)
        }
    }

    suspend fun hasTemplateDifferences(workout: Workout): Boolean {
        val templateId = workout.templateId ?: return false
        val template = templateRepository.getTemplateWithExercises(templateId) ?: return false
        val templateExIds = template.exercises.map { it.exercise.id }
        val workoutExIds = workout.exercises.map { it.exercise.id }
        return templateExIds != workoutExIds
    }
    // [END:TASK-044]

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
            stopRestTimer(logSkip = false)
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
            stopRestTimer(logSkip = false)
            _progressionRecommendations.value = emptyMap()
            _effects.send(WorkoutEffect.WorkoutFinished(workoutId))
            onFinished(workoutId)
        }
    }
    // [END:TASK-037]
}
// [END:TASK-024]
