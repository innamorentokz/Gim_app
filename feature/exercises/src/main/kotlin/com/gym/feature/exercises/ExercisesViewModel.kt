package com.gym.feature.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleCategory
import com.gym.core.model.MuscleGroup
import com.gym.core.model.repository.ExerciseRepository
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.telemetry.TelemetryRecord
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// [START:TASK-024] Clean MVI contract for Exercises (UiState + Intent + Effect) using ExerciseRepository
data class ExercisesUiState(
    val searchQuery: String = "",
    val selectedRegion: MuscleCategory? = null,
    val selectedMuscleGroup: MuscleGroup? = null,
    val selectedEquipment: Equipment? = null,
    val showExcluded: Boolean = false,
    val exercises: List<Exercise> = emptyList(),
    val regionCounts: Map<MuscleCategory, Int> = emptyMap(),
    val equipmentCounts: Map<Equipment, Int> = emptyMap(),
    val isLoading: Boolean = false
)

sealed interface ExercisesIntent {
    data class SearchQueryChanged(val query: String) : ExercisesIntent
    data class SelectRegion(val region: MuscleCategory?) : ExercisesIntent
    data class SelectMuscleGroup(val group: MuscleGroup?) : ExercisesIntent
    data class SelectEquipment(val equipment: Equipment?) : ExercisesIntent
    data object ToggleShowExcluded : ExercisesIntent
    data class ExcludeExercise(val exerciseId: Long, val reason: String = "Нет в моем зале") : ExercisesIntent
    data class RestoreExercise(val exerciseId: Long) : ExercisesIntent
    data class CreateCustomExercise(
        val name: String,
        val muscleGroup: MuscleGroup,
        val equipment: Equipment,
        val defaultRestSeconds: Int = 90,
        val initialPosition: String? = null,
        val execution: String? = null,
        val commonMistakes: String? = null
    ) : ExercisesIntent
    data class DeleteCustomExercise(val exerciseId: Long) : ExercisesIntent
}

sealed interface ExercisesEffect {
    data class CustomExerciseCreated(val exerciseId: Long) : ExercisesEffect
}

class ExercisesViewModel(
    private val exerciseRepository: ExerciseRepository,
    private val telemetryRepository: TelemetryRepository? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedRegion = MutableStateFlow<MuscleCategory?>(null)
    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    private val _selectedEquipment = MutableStateFlow<Equipment?>(null)
    private val _showExcluded = MutableStateFlow(false)

    private val _effects = Channel<ExercisesEffect>(Channel.BUFFERED)
    val effects: Flow<ExercisesEffect> = _effects.receiveAsFlow()

    private data class FilterState(
        val query: String,
        val region: MuscleCategory?,
        val muscleGroup: MuscleGroup?,
        val equipment: Equipment?,
        val showExcluded: Boolean
    )

    private val filterState = combine(
        _searchQuery,
        _selectedRegion,
        _selectedMuscleGroup,
        _selectedEquipment,
        _showExcluded
    ) { query, region, muscleGroup, equipment, showExcluded ->
        FilterState(query, region, muscleGroup, equipment, showExcluded)
    }

    val uiState: StateFlow<ExercisesUiState> = combine(
        exerciseRepository.getAllExercises(),
        filterState
    ) { allDomain, filter ->
        val counts = MuscleCategory.values().associateWith { c ->
            allDomain.count { it.category == c && (!it.isExcluded || filter.showExcluded) }
        }

        val domainForEquipment = if (filter.region != null) {
            allDomain.filter { it.category == filter.region && (!it.isExcluded || filter.showExcluded) }
        } else {
            allDomain.filter { !it.isExcluded || filter.showExcluded }
        }
        val equipmentCounts = Equipment.values().associateWith { eq ->
            domainForEquipment.count { it.equipment == eq }
        }

        val filtered = allDomain.filter { exercise ->
            val matchesExcluded = filter.showExcluded || !exercise.isExcluded
            val matchesQuery = filter.query.isBlank() ||
                exercise.name.contains(filter.query, ignoreCase = true) ||
                (exercise.nameEn?.contains(filter.query, ignoreCase = true) == true)
            val matchesRegion = filter.region == null || exercise.category == filter.region
            val matchesMuscleGroup = filter.muscleGroup == null || exercise.primaryMuscleGroup == filter.muscleGroup
            val matchesEquipment = filter.equipment == null || exercise.equipment == filter.equipment

            matchesExcluded && matchesQuery && matchesRegion && matchesMuscleGroup && matchesEquipment
        }

        if (filter.query.isNotBlank()) {
            telemetryRepository?.recordEvent(
                TelemetryRecord.exerciseSearch(
                    query = filter.query,
                    resultsCount = filtered.size
                )
            )
        }

        ExercisesUiState(
            searchQuery = filter.query,
            selectedRegion = filter.region,
            selectedMuscleGroup = filter.muscleGroup,
            selectedEquipment = filter.equipment,
            showExcluded = filter.showExcluded,
            exercises = filtered,
            regionCounts = counts,
            equipmentCounts = equipmentCounts,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExercisesUiState(isLoading = true)
    )

    fun handleIntent(intent: ExercisesIntent) {
        when (intent) {
            is ExercisesIntent.SearchQueryChanged -> _searchQuery.value = intent.query
            is ExercisesIntent.SelectRegion -> {
                _selectedRegion.value = intent.region
                _selectedMuscleGroup.value = null
                _selectedEquipment.value = null
            }
            is ExercisesIntent.SelectMuscleGroup -> _selectedMuscleGroup.value = intent.group
            is ExercisesIntent.SelectEquipment -> _selectedEquipment.value = intent.equipment
            ExercisesIntent.ToggleShowExcluded -> _showExcluded.value = !_showExcluded.value
            is ExercisesIntent.ExcludeExercise -> {
                viewModelScope.launch {
                    exerciseRepository.updateExclusionStatus(intent.exerciseId, isExcluded = true, reason = intent.reason)
                }
            }
            is ExercisesIntent.RestoreExercise -> {
                viewModelScope.launch {
                    exerciseRepository.updateExclusionStatus(intent.exerciseId, isExcluded = false, reason = null)
                }
            }
            is ExercisesIntent.CreateCustomExercise -> {
                createCustomExerciseInternal(
                    name = intent.name,
                    muscleGroup = intent.muscleGroup,
                    equipment = intent.equipment,
                    defaultRestSeconds = intent.defaultRestSeconds,
                    initialPosition = intent.initialPosition,
                    execution = intent.execution,
                    commonMistakes = intent.commonMistakes
                )
            }
            is ExercisesIntent.DeleteCustomExercise -> {
                viewModelScope.launch {
                    exerciseRepository.deleteCustomExercise(intent.exerciseId)
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) = handleIntent(ExercisesIntent.SearchQueryChanged(query))
    fun onRegionSelected(region: MuscleCategory?) = handleIntent(ExercisesIntent.SelectRegion(region))
    fun onEquipmentSelected(equipment: Equipment?) = handleIntent(ExercisesIntent.SelectEquipment(equipment))
    fun onMuscleGroupSelected(group: MuscleGroup?) = handleIntent(ExercisesIntent.SelectMuscleGroup(group))
    fun toggleShowExcluded() = handleIntent(ExercisesIntent.ToggleShowExcluded)
    fun excludeExercise(exerciseId: Long, reason: String = "Нет в моем зале") =
        handleIntent(ExercisesIntent.ExcludeExercise(exerciseId, reason))
    fun restoreExercise(exerciseId: Long) = handleIntent(ExercisesIntent.RestoreExercise(exerciseId))
    fun deleteCustomExercise(exerciseId: Long) = handleIntent(ExercisesIntent.DeleteCustomExercise(exerciseId))

    fun createCustomExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        defaultRestSeconds: Int = 90,
        initialPosition: String? = null,
        execution: String? = null,
        commonMistakes: String? = null,
        onSuccess: (Long) -> Unit = {}
    ) {
        createCustomExerciseInternal(
            name = name,
            muscleGroup = muscleGroup,
            equipment = equipment,
            defaultRestSeconds = defaultRestSeconds,
            initialPosition = initialPosition,
            execution = execution,
            commonMistakes = commonMistakes,
            onSuccess = onSuccess
        )
    }

    private fun createCustomExerciseInternal(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        defaultRestSeconds: Int = 90,
        initialPosition: String? = null,
        execution: String? = null,
        commonMistakes: String? = null,
        onSuccess: (Long) -> Unit = {}
    ) {
        if (name.isBlank()) return

        val instructionsBuilder = StringBuilder()
        if (!initialPosition.isNullOrBlank()) {
            instructionsBuilder.append("📍 Исходное положение:\n").append(initialPosition.trim()).append("\n\n")
        }
        if (!execution.isNullOrBlank()) {
            instructionsBuilder.append("🔄 Выполнение движения:\n").append(execution.trim()).append("\n\n")
        }
        if (!commonMistakes.isNullOrBlank()) {
            instructionsBuilder.append("⚠️ Частые ошибки:\n").append(commonMistakes.trim())
        }

        val fullInstructions = instructionsBuilder.toString().trim().ifEmpty { null }

        viewModelScope.launch {
            val domainExercise = Exercise(
                name = name.trim(),
                primaryMuscleGroup = muscleGroup,
                secondaryMuscleGroups = emptyList(),
                equipment = equipment,
                isCustom = true,
                defaultRestSeconds = defaultRestSeconds,
                instructions = fullInstructions,
                isExcluded = false,
                exclusionReason = null
            )
            val newId = exerciseRepository.insertExercise(domainExercise)
            _effects.send(ExercisesEffect.CustomExerciseCreated(newId))
            onSuccess(newId)
        }
    }
}
// [END:TASK-024]
