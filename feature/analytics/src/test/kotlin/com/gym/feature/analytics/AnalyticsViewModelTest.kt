package com.gym.feature.analytics

import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.TemplateExercise
import com.gym.core.model.UserProfile
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutSet
import com.gym.core.model.WorkoutStatus
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.ExerciseRepository
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.UserProfileRepository
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// [START:TASK-029] Comprehensive unit tests for AnalyticsViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeWorkoutRepo: FakeWorkoutRepository
    private lateinit var fakeExerciseRepo: FakeExerciseRepository
    private lateinit var fakeTemplateRepo: FakeTemplateRepository
    private lateinit var fakeUserProfileRepo: FakeUserProfileRepository
    private lateinit var viewModel: AnalyticsViewModel

    private val benchPress = Exercise(
        id = 1L,
        name = "Жим штанги лежа",
        nameEn = "Barbell Bench Press",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = listOf(MuscleGroup.TRICEPS),
        equipment = Equipment.BARBELL
    )

    private val squat = Exercise(
        id = 2L,
        name = "Приседания со штангой",
        nameEn = "Barbell Squat",
        primaryMuscleGroup = MuscleGroup.LEGS_QUADS,
        secondaryMuscleGroups = listOf(),
        equipment = Equipment.BARBELL
    )

    private val sampleWorkout = Workout(
        id = 10L,
        userId = "user_test",
        title = "Грудь и Ноги",
        startTime = System.currentTimeMillis() - 86400000L, // 1 day ago
        endTime = System.currentTimeMillis() - 82800000L,
        status = WorkoutStatus.COMPLETED,
        exercises = listOf(
            WorkoutExercise(
                id = 100L,
                exercise = benchPress,
                orderIndex = 0,
                sets = listOf(
                    WorkoutSet(id = 1001L, setNumber = 1, weight = 100.0, reps = 10, isCompleted = true),
                    WorkoutSet(id = 1002L, setNumber = 2, weight = 100.0, reps = 8, isCompleted = true)
                )
            ),
            WorkoutExercise(
                id = 200L,
                exercise = squat,
                orderIndex = 1,
                sets = listOf(
                    WorkoutSet(id = 2001L, setNumber = 1, weight = 120.0, reps = 5, isCompleted = true)
                )
            )
        )
    )

    class FakeWorkoutRepository : WorkoutRepository {
        val completedFlow = MutableStateFlow<List<Workout>>(emptyList())
        override fun getActiveWorkout(): Flow<Workout?> = flowOf(null)
        override fun getCompletedWorkouts(): Flow<List<Workout>> = completedFlow.asStateFlow()
        override fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>> = completedFlow.asStateFlow()
        override suspend fun getWorkoutById(workoutId: Long): Workout? = completedFlow.value.find { it.id == workoutId }
        override suspend fun getLatestCompletedWorkout(): Workout? = completedFlow.value.lastOrNull()
        override suspend fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int): List<WorkoutSet> = emptyList()
        override suspend fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long = 0L
        override suspend fun startEmptyWorkout(title: String, userId: String): Long = 0L
        override suspend fun repeatWorkout(sourceWorkout: Workout, userId: String): Long = 0L
        override suspend fun finishWorkout(workoutId: Long) {}
        override suspend fun deleteWorkout(workoutId: Long) {}
        override suspend fun cancelOtherActiveWorkouts(exceptWorkoutId: Long) {}
        override suspend fun cleanupStaleWorkouts(maxAgeHours: Long) {}
        override suspend fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long = 0L
        override suspend fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExerciseId: Long) {}
        override suspend fun removeExerciseFromActiveWorkout(workoutExerciseId: Long) {}
        override suspend fun addSetToExercise(workoutExerciseId: Long, setNumber: Int, defaultWeight: Double, defaultReps: Int): Long = 0L
        override suspend fun removeSet(setId: Long) {}
        override suspend fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {}
        override suspend fun updateSetEffort(setId: Long, effort: com.gym.core.model.PerceivedEffort) {}
        override suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAt: Long?) {}
        // [AI-TASK:TASK-038] Stubs for warmup sets and setType
        override suspend fun updateSetType(setId: Long, setType: com.gym.core.model.SetType) {}
        override suspend fun addWarmupSetsToExercise(workoutExerciseId: Long, warmupSets: List<WorkoutSet>) {}
    }

    class FakeExerciseRepository : ExerciseRepository {
        val flow = MutableStateFlow<List<Exercise>>(emptyList())
        override fun getAllExercises(): Flow<List<Exercise>> = flow.asStateFlow()
        override suspend fun getAllExercisesList(): List<Exercise> = flow.value
        override fun getActiveExercises(): Flow<List<Exercise>> = flow.asStateFlow()
        override fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>> =
            flowOf(flow.value.filter { it.primaryMuscleGroup == muscleGroup })
        override fun searchExercises(query: String): Flow<List<Exercise>> = flowOf(emptyList())
        override suspend fun getExerciseById(id: Long): Exercise? = flow.value.find { it.id == id }
        override suspend fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?) {}
        override suspend fun insertExercise(exercise: Exercise): Long = 0L
        override suspend fun deleteCustomExercise(id: Long) {}
        override suspend fun updateExerciseMaxWeight(id: Long, maxWeight: Double?) {}
    }

    class FakeTemplateRepository : TemplateRepository {
        override fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>> = flowOf(emptyList())
        override suspend fun getTemplateWithExercises(templateId: Long): WorkoutTemplate? = null
        override suspend fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long = 0L
        override suspend fun deleteTemplate(id: Long) {}
        override suspend fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int = 1
        override suspend fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise) {}
        override suspend fun syncWorkoutStructureToTemplate(templateId: Long, workoutExercises: List<com.gym.core.model.WorkoutExercise>) {}
        override fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>> = flowOf(emptyList())
        override fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?> = flowOf(null)
        override suspend fun setActivePlan(planId: Long) {}
    }

    class FakeUserProfileRepository : UserProfileRepository {
        val profileFlow = MutableStateFlow<UserProfile?>(UserProfile(id = "user_test", name = "Test"))
        override fun getUserProfile(id: String): Flow<UserProfile?> = profileFlow.asStateFlow()
        override suspend fun getUserProfileSync(id: String): UserProfile? = profileFlow.value
        override suspend fun saveUserProfile(profile: UserProfile) { profileFlow.value = profile }
        override suspend fun updateWeight(newWeight: Float, id: String) {}
        override suspend fun hasCompletedProfile(): Boolean = true
        override suspend fun deleteUserProfile(id: String) {}
        override fun getAllEquipmentSettings(): Flow<Map<Equipment, com.gym.core.model.EquipmentWeightProfile>> = flowOf(emptyMap())
        override suspend fun getSettingsForEquipment(equipment: Equipment): com.gym.core.model.EquipmentWeightProfile =
            com.gym.core.model.EquipmentWeightProfile.defaultFor(equipment)
        override suspend fun saveEquipmentSettings(profile: com.gym.core.model.EquipmentWeightProfile) {}
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeWorkoutRepo = FakeWorkoutRepository()
        fakeExerciseRepo = FakeExerciseRepository()
        fakeTemplateRepo = FakeTemplateRepository()
        fakeUserProfileRepo = FakeUserProfileRepository()

        fakeWorkoutRepo.completedFlow.value = listOf(sampleWorkout)
        fakeExerciseRepo.flow.value = listOf(benchPress, squat)

        viewModel = AnalyticsViewModel(
            workoutRepository = fakeWorkoutRepo,
            exerciseRepository = fakeExerciseRepo,
            templateRepository = fakeTemplateRepo,
            userProfileRepository = fakeUserProfileRepo
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testTotalVolumeAndCompletedSetsCalculatedCorrectly() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()
        val state = viewModel.uiState.value

        // Bench: 100*10 + 100*8 = 1800 kg; Squat: 120*5 = 600 kg. Total: 2400 kg
        assertEquals(2400.0, state.totalVolumeKg, 0.01)
        assertEquals(3, state.totalCompletedSets)
        assertEquals(1, state.totalWorkoutsCount)
    }

    @Test
    fun testSelectExerciseCalculatesEpleyOneRm() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()
        viewModel.handleIntent(AnalyticsIntent.SelectExercise(1L)) // Bench Press
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.selectedExercisePr)
        // 100 kg for 10 reps -> Epley 1RM = 100 * (1 + 10/30) = 133.33 kg
        assertEquals(133.33, state.selectedExercisePr!!.best1Rm, 0.5)
        assertEquals(100.0, state.selectedExercisePr!!.bestWeight, 0.01)
        assertEquals(10, state.selectedExercisePr!!.bestReps)
    }

    @Test
    fun testSelectTimeRangeFiltering() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()
        viewModel.handleIntent(AnalyticsIntent.SelectTimeRange(AnalyticsTimeRange.WEEK))
        advanceUntilIdle()

        assertEquals(AnalyticsTimeRange.WEEK, viewModel.uiState.value.selectedTimeRange)
        assertTrue(viewModel.uiState.value.totalVolumeKg > 0.0)
    }
}
// [END:TASK-029]
