package com.gym.feature.templates

import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.TemplateExercise
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutStatus
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// [START:TASK-029] Comprehensive unit tests for TemplatesViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class TemplatesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeTemplateRepository
    private lateinit var viewModel: TemplatesViewModel

    private val exerciseA = Exercise(
        id = 1L,
        name = "Жим штанги лежа",
        nameEn = "Barbell Bench Press",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = emptyList(),
        equipment = Equipment.BARBELL
    )

    private val exerciseB = Exercise(
        id = 2L,
        name = "Французский жим",
        nameEn = "Skullcrusher",
        primaryMuscleGroup = MuscleGroup.TRICEPS,
        secondaryMuscleGroups = emptyList(),
        equipment = Equipment.BARBELL
    )

    class FakeTemplateRepository : TemplateRepository {
        val templatesList = mutableListOf<WorkoutTemplate>()
        var savedTemplate: WorkoutTemplate? = null
        var savedExercises: List<TemplateExercise> = emptyList()

        override fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>> = flowOf(templatesList)
        override suspend fun getTemplateWithExercises(templateId: Long): WorkoutTemplate? =
            templatesList.find { it.id == templateId }

        override suspend fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long {
            savedTemplate = template
            savedExercises = exercises
            return 999L
        }

        override suspend fun deleteTemplate(id: Long) {
            templatesList.removeAll { it.id == id }
        }

        override suspend fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int = 0

        // [START:TASK-044] Fake implementation for template sync
        var lastReplacedTemplateId: Long? = null
        var lastReplacedOldExerciseId: Long? = null
        var lastReplacedNewExercise: Exercise? = null
        var syncedWorkoutExercises: List<com.gym.core.model.WorkoutExercise> = emptyList()

        override suspend fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise) {
            lastReplacedTemplateId = templateId
            lastReplacedOldExerciseId = oldExerciseId
            lastReplacedNewExercise = newExercise
        }

        override suspend fun syncWorkoutStructureToTemplate(
            templateId: Long,
            workoutExercises: List<com.gym.core.model.WorkoutExercise>
        ) {
            syncedWorkoutExercises = workoutExercises
        }
        // [END:TASK-044]

        override fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>> = flowOf(emptyList())
        override fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?> = flowOf(null)
        override suspend fun setActivePlan(planId: Long) {}
    }

    class FakeWorkoutRepository : WorkoutRepository {
        val completedList = mutableListOf<Workout>()
        override fun getActiveWorkout(): Flow<Workout?> = flowOf(null)
        override fun getCompletedWorkouts(): Flow<List<Workout>> = flowOf(completedList)
        override fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>> = flowOf(completedList)
        override suspend fun getWorkoutById(workoutId: Long): Workout? = completedList.find { it.id == workoutId }
        override suspend fun getLatestCompletedWorkout(): Workout? = completedList.lastOrNull()
        override suspend fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int) = emptyList<com.gym.core.model.WorkoutSet>()
        override suspend fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long = 1L
        override suspend fun startEmptyWorkout(title: String, userId: String): Long = 1L
        override suspend fun repeatWorkout(sourceWorkout: Workout, userId: String): Long = 1L
        override suspend fun finishWorkout(workoutId: Long) {}
        override suspend fun deleteWorkout(workoutId: Long) {}
        override suspend fun cancelOtherActiveWorkouts(exceptWorkoutId: Long) {}
        override suspend fun cleanupStaleWorkouts(maxAgeHours: Long) {}
        override suspend fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long = 1L
        override suspend fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExerciseId: Long) {}
        override suspend fun removeExerciseFromActiveWorkout(workoutExerciseId: Long) {}
        override suspend fun addSetToExercise(workoutExerciseId: Long, setNumber: Int, defaultWeight: Double, defaultReps: Int): Long = 1L
        override suspend fun removeSet(setId: Long) {}
        override suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAt: Long?) {}
        override suspend fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {}
        override suspend fun updateSetEffort(setId: Long, effort: com.gym.core.model.PerceivedEffort) {}
        override suspend fun updateSetType(setId: Long, setType: com.gym.core.model.SetType) {}
        override suspend fun addWarmupSetsToExercise(workoutExerciseId: Long, warmupSets: List<com.gym.core.model.WorkoutSet>) {}
    }

    private lateinit var fakeWorkoutRepo: FakeWorkoutRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeTemplateRepository()
        fakeWorkoutRepo = FakeWorkoutRepository()
        viewModel = TemplatesViewModel(fakeRepo, fakeWorkoutRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitEditorAndAddExercises() = runTest {
        viewModel.initEditor(templateId = 0L)
        advanceUntilIdle()

        viewModel.handleIntent(TemplateEditorIntent.ChangeTitle("Жим + Трицепс"))
        viewModel.handleIntent(TemplateEditorIntent.AddExercise(exerciseA))
        viewModel.handleIntent(TemplateEditorIntent.AddExercise(exerciseB))
        advanceUntilIdle()

        val state = viewModel.editorUiState.value
        assertEquals("Жим + Трицепс", state.title)
        assertEquals(2, state.exercises.size)
        assertEquals(exerciseA.id, state.exercises[0].exercise.id)
        assertEquals(exerciseB.id, state.exercises[1].exercise.id)
    }

    @Test
    fun testGroupAndUnlinkSuperset() = runTest {
        viewModel.initEditor(templateId = 0L)
        viewModel.handleIntent(TemplateEditorIntent.AddExercise(exerciseA))
        viewModel.handleIntent(TemplateEditorIntent.AddExercise(exerciseB))
        advanceUntilIdle()

        val firstTempId = viewModel.editorUiState.value.exercises[0].tempId
        val secondTempId = viewModel.editorUiState.value.exercises[1].tempId

        // Group into superset
        viewModel.handleIntent(TemplateEditorIntent.LinkAsSuperset(firstTempId, secondTempId))
        advanceUntilIdle()

        var state = viewModel.editorUiState.value
        val supersetId = state.exercises[0].supersetId
        assertNotNull(supersetId)
        assertEquals(supersetId, state.exercises[1].supersetId)

        // Unlink first exercise from superset
        viewModel.handleIntent(TemplateEditorIntent.UnlinkFromSuperset(firstTempId))
        advanceUntilIdle()

        state = viewModel.editorUiState.value
        assertNull(state.exercises[0].supersetId)
    }

    @Test
    fun testUpdateSetsCount() = runTest {
        viewModel.initEditor(templateId = 0L)
        viewModel.handleIntent(TemplateEditorIntent.AddExercise(exerciseA))
        advanceUntilIdle()

        val tempId = viewModel.editorUiState.value.exercises[0].tempId
        assertEquals(3, viewModel.editorUiState.value.exercises[0].targetSetsCount)

        viewModel.handleIntent(TemplateEditorIntent.UpdateSetsCount(tempId = tempId, count = 5))
        advanceUntilIdle()
        assertEquals(5, viewModel.editorUiState.value.exercises[0].targetSetsCount)
    }

    // [START:TASK-044] Test weekly plan completed workout detection and days of week indicators
    @Test
    fun testWeeklyPlan_completedWorkoutTracking() = runTest {
        val now = System.currentTimeMillis()
        val completedWorkout = Workout(
            id = 555L,
            userId = "default_user",
            templateId = 1L,
            title = "Push: Грудь",
            startTime = now - 3600 * 1000L,
            endTime = now,
            durationSeconds = 3600,
            status = WorkoutStatus.COMPLETED
        )
        fakeWorkoutRepo.completedList.add(completedWorkout)

        val vm = TemplatesViewModel(fakeRepo, fakeWorkoutRepo)
        val job = launch { vm.listUiState.collect {} }
        advanceUntilIdle()

        val state = vm.listUiState.value
        assertEquals(1, state.completedWorkoutsToday.size)
        assertEquals(555L, state.completedWorkoutsToday.first().id)
        assertTrue(state.completedDaysOfWeek.isNotEmpty())

        job.cancel()
    }
    // [END:TASK-044]
}
// [END:TASK-029]
