package com.gym.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.AnalyticsCalculator
import com.gym.core.model.AnthropometryCalculator
import com.gym.core.model.BalanceStatus
import com.gym.core.model.BodyMeasurement
import com.gym.core.model.BodyMeasurementDeltas
import com.gym.core.model.CompoundPrTrophy
import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.Gender
import com.gym.core.model.MuscleCategory
import com.gym.core.model.MuscleGroup
import com.gym.core.model.MuscleGroupBalance
import com.gym.core.model.OneRmTrendPoint
import com.gym.core.model.SetType
import com.gym.core.model.WeeklyVolumePoint
import com.gym.core.model.Workout
import com.gym.core.model.repository.BodyMeasurementRepository
import com.gym.core.model.repository.ExerciseRepository
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.UserProfileRepository
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// [START:TASK-024] Clean MVI AnalyticsViewModel in :feature:analytics using domain repositories
enum class AnalyticsTimeRange(val titleRu: String) {
    WEEK("7 дней"),
    MONTH("30 дней"),
    ALL_TIME("Всё время")
}

data class MuscleCategoryVolume(
    val category: MuscleCategory,
    val volumeKg: Double,
    val setsCount: Int,
    val percentage: Float
)

data class OneRmRecord(
    val workoutDate: Long,
    val weight: Double,
    val reps: Int,
    val estimated1Rm: Double,
    val isPr: Boolean = false
)

data class ExercisePrSummary(
    val exerciseId: Long,
    val exerciseName: String,
    val best1Rm: Double,
    val bestWeight: Double,
    val bestReps: Int,
    val records: List<OneRmRecord>,
    val trendPoints: List<OneRmTrendPoint> = emptyList(),
    // [AI-TASK:TASK-041] Explicit separation for bodyweight and stretching
    val isBodyweight: Boolean = false,
    val isStretching: Boolean = false,
    val maxBodyweightReps: Int = 0
)

data class QuickCompoundChip(
    val displayName: String,
    val exerciseId: Long?
)

data class AnalyticsUiState(
    val selectedTimeRange: AnalyticsTimeRange = AnalyticsTimeRange.MONTH,
    val totalVolumeKg: Double = 0.0,
    val totalWorkoutsCount: Int = 0,
    val totalCompletedSets: Int = 0,
    val muscleBreakdown: List<MuscleCategoryVolume> = emptyList(),
    val muscleBalance: MuscleGroupBalance? = null,
    val weeklyVolumeHistory: List<WeeklyVolumePoint> = emptyList(),
    val compoundTrophies: List<CompoundPrTrophy> = emptyList(),
    val quickCompoundChips: List<QuickCompoundChip> = emptyList(),
    val availableExercises: List<Exercise> = emptyList(),
    val selectedExerciseId: Long? = null,
    val selectedExercisePr: ExercisePrSummary? = null,
    val isLoading: Boolean = false,
    val balanceActionMessage: String? = null,
    // [AI-TASK:TASK-042] Anthropometry and body recomposition metrics
    val bodyMeasurements: List<BodyMeasurement> = emptyList(),
    val latestMeasurement: BodyMeasurement? = null,
    val measurementDeltas: BodyMeasurementDeltas? = null,
    val bodyFatPercentage: Double? = null,
    val leanBodyMassKg: Double? = null,
    val waistToHipRatio: Double? = null,
    val isLogMeasurementDialogOpen: Boolean = false
)

sealed interface AnalyticsIntent {
    data class SelectTimeRange(val range: AnalyticsTimeRange) : AnalyticsIntent
    data class SelectExercise(val exerciseId: Long) : AnalyticsIntent
    data class AutoBalanceLaggingMuscles(val status: BalanceStatus) : AnalyticsIntent
    data object DismissBalanceMessage : AnalyticsIntent
    // [AI-TASK:TASK-042] Anthropometry intents
    data class LogMeasurement(val measurement: BodyMeasurement) : AnalyticsIntent
    data class DeleteMeasurement(val id: Long) : AnalyticsIntent
    data class SetLogMeasurementDialog(val isOpen: Boolean) : AnalyticsIntent
}

sealed interface AnalyticsEffect {
    data class BalanceAdjusted(val updatedCount: Int) : AnalyticsEffect
}

private data class AnthropometryState(
    val measurements: List<BodyMeasurement> = emptyList(),
    val latest: BodyMeasurement? = null,
    val deltas: BodyMeasurementDeltas? = null,
    val bodyFatPercentage: Double? = null,
    val leanBodyMassKg: Double? = null,
    val waistToHipRatio: Double? = null,
    val isDialogOpen: Boolean = false
)

class AnalyticsViewModel(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val templateRepository: TemplateRepository,
    // [AI-TASK:TASK-025] Observe active UserProfile reactively instead of hardcoded default_user
    private val userProfileRepository: UserProfileRepository? = null,
    // [AI-TASK:TASK-042] Body measurement repository for athlete anthropometry
    private val bodyMeasurementRepository: BodyMeasurementRepository? = null
) : ViewModel() {

    private val _selectedTimeRange = MutableStateFlow(AnalyticsTimeRange.MONTH)
    private val _selectedExerciseId = MutableStateFlow<Long?>(null)
    private val _balanceActionMessage = MutableStateFlow<String?>(null)
    private val _isLogMeasurementDialogOpen = MutableStateFlow(false)

    private val _effects = Channel<AnalyticsEffect>(Channel.BUFFERED)
    val effects: Flow<AnalyticsEffect> = _effects.receiveAsFlow()

    // [START:TASK-025] Reactive completed workouts stream bound to active user profile
    @OptIn(ExperimentalCoroutinesApi::class)
    private val userProfileFlow = userProfileRepository?.getUserProfile() ?: flowOf(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val completedWorkoutsFlow: Flow<List<Workout>> = userProfileFlow
        .flatMapLatest { profile ->
            val userId = profile?.id ?: "default_user"
            workoutRepository.getCompletedWorkoutsForUser(userId)
        }
    // [END:TASK-025]

    // [START:TASK-042] Reactive anthropometry stream calculating body fat, deltas and LBM
    @OptIn(ExperimentalCoroutinesApi::class)
    private val bodyMeasurementsFlow: Flow<List<BodyMeasurement>> = userProfileFlow
        .flatMapLatest { profile ->
            val userId = profile?.id ?: "default_user"
            bodyMeasurementRepository?.getAllMeasurementsFlow(userId) ?: flowOf(emptyList())
        }

    private val anthropometryFlow: Flow<AnthropometryState> = combine(
        userProfileFlow,
        bodyMeasurementsFlow,
        _isLogMeasurementDialogOpen
    ) { profile, measurements, isDialogOpen ->
        val latest = measurements.firstOrNull()
        val previous = measurements.getOrNull(1)
        val deltas = if (latest != null && previous != null) {
            AnthropometryCalculator.calculateDeltas(latest, previous)
        } else {
            null
        }

        val height = profile?.heightCm?.toDouble() ?: 178.0
        val isFemale = profile?.gender == Gender.FEMALE
        val bf = AnthropometryCalculator.calculateBodyFatPercentage(
            waistCm = latest?.waistCm,
            neckCm = latest?.neckCm,
            heightCm = height,
            hipsCm = latest?.hipsCm,
            isFemale = isFemale
        )
        val lbm = AnthropometryCalculator.calculateLeanBodyMass(latest?.weightKg, bf)
        val whr = AnthropometryCalculator.calculateWaistToHipRatio(latest?.waistCm, latest?.hipsCm)

        AnthropometryState(
            measurements = measurements,
            latest = latest,
            deltas = deltas,
            bodyFatPercentage = bf,
            leanBodyMassKg = lbm,
            waistToHipRatio = whr,
            isDialogOpen = isDialogOpen
        )
    }
    // [END:TASK-042]

    val uiState: StateFlow<AnalyticsUiState> = combine(
        completedWorkoutsFlow,
        exerciseRepository.getAllExercises(),
        _selectedTimeRange,
        _selectedExerciseId,
        combine(_balanceActionMessage, anthropometryFlow) { msg, anthro -> msg to anthro }
    ) { completedWorkouts, allExercises, timeRange, selectedExId, (balanceMsg, anthro) ->
        val now = System.currentTimeMillis()
        val rangeCutoff = when (timeRange) {
            AnalyticsTimeRange.WEEK -> now - 7L * 24 * 3600 * 1000
            AnalyticsTimeRange.MONTH -> now - 30L * 24 * 3600 * 1000
            AnalyticsTimeRange.ALL_TIME -> 0L
        }

        val filteredWorkouts = completedWorkouts.filter { it.startTime >= rangeCutoff }

        val totalVolume = filteredWorkouts.sumOf { it.totalVolume }
        val totalWorkouts = filteredWorkouts.size
        val totalSets = filteredWorkouts.sumOf { it.totalCompletedSets }

        val muscleVolumeMap = mutableMapOf<MuscleCategory, Double>()
        val muscleSetsMap = mutableMapOf<MuscleCategory, Int>()

        for (workout in filteredWorkouts) {
            for (exercise in workout.exercises) {
                val category = MuscleCategory.categoryFor(exercise.exercise.primaryMuscleGroup)
                val workingSets = exercise.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }
                val exVolume = workingSets.sumOf { it.volume }
                val exSetsCount = workingSets.size

                muscleVolumeMap[category] = (muscleVolumeMap[category] ?: 0.0) + exVolume
                muscleSetsMap[category] = (muscleSetsMap[category] ?: 0) + exSetsCount
            }
        }

        val muscleBreakdown = muscleVolumeMap.map { (cat, vol) ->
            val percentage = if (totalVolume > 0.0) ((vol / totalVolume) * 100).toFloat() else 0f
            MuscleCategoryVolume(
                category = cat,
                volumeKg = (vol * 10.0).roundToInt() / 10.0,
                setsCount = muscleSetsMap[cat] ?: 0,
                percentage = (percentage * 10).roundToInt() / 10f
            )
        }.sortedByDescending { it.volumeKg }

        val muscleBalance = AnalyticsCalculator.calculateMuscleBalance(completedWorkouts)
        val weeklyVolumeHistory = AnalyticsCalculator.calculateWeeklyVolume(completedWorkouts, numberOfWeeks = 4)
        val compoundTrophies = AnalyticsCalculator.findCompoundTrophies(completedWorkouts)

        val performedExerciseIds = completedWorkouts
            .flatMap { it.exercises }
            .map { it.exercise.id }
            .distinct()

        val availableExercises = allExercises.filter { it.id in performedExerciseIds }
            .sortedWith(compareBy({ AnalyticsCalculator.isStretchingExercise(it.name) }, { it.equipment == Equipment.BODYWEIGHT }, { it.name }))
            .ifEmpty {
                allExercises.take(10)
            }

        val baseExercisesTerms = listOf(
            "Жим лежа" to listOf("жим лежа", "жим штанги лежа", "bench press"),
            "Приседания" to listOf("приседания", "присед", "squat"),
            "Становая тяга" to listOf("становая тяга", "тяга становая", "deadlift"),
            "Армейский жим" to listOf("армейский жим", "жим стоя", "overhead")
        )

        val quickChips = baseExercisesTerms.map { (label, searchTerms) ->
            val foundEx = allExercises.find { ex ->
                searchTerms.any { term -> ex.name.lowercase().contains(term) }
            }
            QuickCompoundChip(
                displayName = label,
                exerciseId = foundEx?.id
            )
        }

        val effectiveExerciseId = selectedExId ?: availableExercises.firstOrNull()?.id

        val selectedPrSummary = if (effectiveExerciseId != null) {
            calculateExercisePrSummary(effectiveExerciseId, completedWorkouts, allExercises)
        } else {
            null
        }

        AnalyticsUiState(
            selectedTimeRange = timeRange,
            totalVolumeKg = (totalVolume * 10.0).roundToInt() / 10.0,
            totalWorkoutsCount = totalWorkouts,
            totalCompletedSets = totalSets,
            muscleBreakdown = muscleBreakdown,
            muscleBalance = muscleBalance,
            weeklyVolumeHistory = weeklyVolumeHistory,
            compoundTrophies = compoundTrophies,
            quickCompoundChips = quickChips,
            availableExercises = availableExercises,
            selectedExerciseId = effectiveExerciseId,
            selectedExercisePr = selectedPrSummary,
            isLoading = false,
            balanceActionMessage = balanceMsg,
            // [AI-TASK:TASK-042] Anthropometry bindings
            bodyMeasurements = anthro.measurements,
            latestMeasurement = anthro.latest,
            measurementDeltas = anthro.deltas,
            bodyFatPercentage = anthro.bodyFatPercentage,
            leanBodyMassKg = anthro.leanBodyMassKg,
            waistToHipRatio = anthro.waistToHipRatio,
            isLogMeasurementDialogOpen = anthro.isDialogOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsUiState(isLoading = true)
    )

    fun handleIntent(intent: AnalyticsIntent) {
        when (intent) {
            is AnalyticsIntent.SelectTimeRange -> _selectedTimeRange.value = intent.range
            is AnalyticsIntent.SelectExercise -> _selectedExerciseId.value = intent.exerciseId
            is AnalyticsIntent.AutoBalanceLaggingMuscles -> autoBalanceTemplatesForLaggingMuscles(intent.status)
            AnalyticsIntent.DismissBalanceMessage -> _balanceActionMessage.value = null
            // [START:TASK-042] Anthropometry intent handlers
            is AnalyticsIntent.LogMeasurement -> {
                viewModelScope.launch(Dispatchers.IO) {
                    val profile = userProfileRepository?.getUserProfileSync()
                    val userId = profile?.id ?: "default_user"
                    bodyMeasurementRepository?.insertMeasurement(intent.measurement.copy(userId = userId))
                    // Synchronize user profile body weight if updated
                    intent.measurement.weightKg?.let { weight ->
                        userProfileRepository?.updateWeight(weight.toFloat(), userId)
                    }
                    _isLogMeasurementDialogOpen.value = false
                }
            }
            is AnalyticsIntent.DeleteMeasurement -> {
                viewModelScope.launch(Dispatchers.IO) {
                    bodyMeasurementRepository?.deleteMeasurement(intent.id)
                }
            }
            is AnalyticsIntent.SetLogMeasurementDialog -> {
                _isLogMeasurementDialogOpen.value = intent.isOpen
            }
            // [END:TASK-042]
        }
    }

    // [AI-TASK:TASK-042] Anthropometry helper methods
    fun openLogMeasurementDialog() = handleIntent(AnalyticsIntent.SetLogMeasurementDialog(true))
    fun closeLogMeasurementDialog() = handleIntent(AnalyticsIntent.SetLogMeasurementDialog(false))
    fun saveMeasurement(measurement: BodyMeasurement) = handleIntent(AnalyticsIntent.LogMeasurement(measurement))
    fun deleteMeasurement(id: Long) = handleIntent(AnalyticsIntent.DeleteMeasurement(id))

    // [AI-TASK:TASK-019] Rebalance templates (+1 set) for lagging muscle groups
    fun autoBalanceTemplatesForLaggingMuscles(status: BalanceStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            val targetMuscleGroups = when (status) {
                BalanceStatus.LEGS_DEFICIT -> listOf(
                    MuscleGroup.LEGS_QUADS,
                    MuscleGroup.LEGS_HAMSTRINGS,
                    MuscleGroup.CALVES
                )
                BalanceStatus.PULL_DEFICIT -> listOf(
                    MuscleGroup.BACK,
                    MuscleGroup.BICEPS
                )
                BalanceStatus.PUSH_DOMINANT -> listOf(
                    MuscleGroup.BACK,
                    MuscleGroup.BICEPS,
                    MuscleGroup.LEGS_QUADS,
                    MuscleGroup.LEGS_HAMSTRINGS,
                    MuscleGroup.CALVES
                )
                else -> emptyList()
            }

            if (targetMuscleGroups.isEmpty()) return@launch

            val allExercises = exerciseRepository.getAllExercisesList()
            val targetExerciseIds = allExercises
                .filter { it.primaryMuscleGroup in targetMuscleGroups }
                .map { it.id }

            if (targetExerciseIds.isNotEmpty()) {
                val updatedCount = templateRepository.incrementSetsForExercises(targetExerciseIds, delta = 1)
                val groupName = when (status) {
                    BalanceStatus.LEGS_DEFICIT -> "на ноги"
                    BalanceStatus.PULL_DEFICIT -> "на спину и тягу"
                    BalanceStatus.PUSH_DOMINANT -> "на спину и ноги"
                    else -> "на отстающие группы"
                }
                _balanceActionMessage.value = if (updatedCount > 0) {
                    "План тренировок скорректирован: добавлен +1 подход к $updatedCount упражнениям $groupName для устранения дисбаланса!"
                } else {
                    "В шаблонах уже установлен максимальный целевой объем подходов (6)."
                }
                _effects.send(AnalyticsEffect.BalanceAdjusted(updatedCount))
            } else {
                _balanceActionMessage.value = "Упражнения для компенсации дисбаланса не найдены в базе."
            }
        }
    }

    fun dismissBalanceActionMessage() = handleIntent(AnalyticsIntent.DismissBalanceMessage)
    fun selectTimeRange(range: AnalyticsTimeRange) = handleIntent(AnalyticsIntent.SelectTimeRange(range))
    fun selectExercise(exerciseId: Long) = handleIntent(AnalyticsIntent.SelectExercise(exerciseId))

    private fun calculateExercisePrSummary(
        exerciseId: Long,
        allCompletedWorkouts: List<Workout>,
        allExercises: List<Exercise>
    ): ExercisePrSummary? {
        val exercise = allExercises.find { it.id == exerciseId } ?: return null
        val isStretching = AnalyticsCalculator.isStretchingExercise(exercise.name)
        val isBodyweight = exercise.equipment == Equipment.BODYWEIGHT

        // [START:TASK-041] Sanitize stretching and pure bodyweight movements from 1RM kg rankings
        if (isStretching) {
            return ExercisePrSummary(
                exerciseId = exerciseId,
                exerciseName = exercise.name,
                best1Rm = 0.0,
                bestWeight = 0.0,
                bestReps = 0,
                records = emptyList(),
                trendPoints = emptyList(),
                isBodyweight = true,
                isStretching = true,
                maxBodyweightReps = 0
            )
        }

        if (isBodyweight) {
            var maxReps = 0
            for (w in allCompletedWorkouts) {
                for (we in w.exercises.filter { it.exercise.id == exerciseId }) {
                    for (set in we.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }) {
                        if (set.reps > maxReps) {
                            maxReps = set.reps
                        }
                    }
                }
            }
            return ExercisePrSummary(
                exerciseId = exerciseId,
                exerciseName = exercise.name,
                best1Rm = 0.0,
                bestWeight = 0.0,
                bestReps = maxReps,
                records = emptyList(),
                trendPoints = emptyList(),
                isBodyweight = true,
                isStretching = false,
                maxBodyweightReps = maxReps
            )
        }
        // [END:TASK-041]

        val trendPoints = AnalyticsCalculator.calculate1RmTrend(exerciseId, allCompletedWorkouts, exercise)

        var best1Rm = 0.0
        var bestWeight = 0.0
        var bestReps = 0

        val records = trendPoints.map { p ->
            if (p.estimated1Rm > best1Rm) {
                best1Rm = p.estimated1Rm
                bestWeight = p.weight
                bestReps = p.reps
            }
            OneRmRecord(
                workoutDate = p.workoutDateMillis,
                weight = p.weight,
                reps = p.reps,
                estimated1Rm = p.estimated1Rm,
                isPr = p.isPersonalRecord
            )
        }

        return ExercisePrSummary(
            exerciseId = exerciseId,
            exerciseName = exercise.name,
            best1Rm = (best1Rm * 10.0).roundToInt() / 10.0,
            bestWeight = bestWeight,
            bestReps = bestReps,
            records = records,
            trendPoints = trendPoints,
            isBodyweight = false,
            isStretching = false,
            maxBodyweightReps = 0
        )
    }
}
// [END:TASK-024]
