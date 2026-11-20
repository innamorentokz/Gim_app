package com.gym.feature.workout

import com.gym.core.model.CoachAssignment
import com.gym.core.model.CoachClient
import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.SetType
import com.gym.core.model.SetVideoReview
import com.gym.core.model.TemplateExercise
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutSet
import com.gym.core.model.WorkoutStatus
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.CoachRepository
import com.gym.core.model.repository.RestTimerController
import com.gym.core.model.repository.RestTimerDomainState
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// [START:TASK-025] Comprehensive unit test suite for WorkoutViewModel verifying MVI intents, cascading and rest timer
@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeWorkoutRepo: FakeWorkoutRepository
    private lateinit var fakeTemplateRepo: FakeTemplateRepository
    private lateinit var fakeCoachRepo: FakeCoachRepository
    private lateinit var fakeTimerController: FakeRestTimerController
    private lateinit var viewModel: WorkoutViewModel

    class FakeRestTimerController : RestTimerController {
        private val _state = MutableStateFlow(RestTimerDomainState())
        override val timerState: StateFlow<RestTimerDomainState> = _state.asStateFlow()

        var startedSeconds: Int? = null
        var stopped: Boolean = false

        override fun start(seconds: Int) {
            startedSeconds = seconds
            stopped = false
            _state.value = RestTimerDomainState(isRunning = true, totalSeconds = seconds, remainingSeconds = seconds)
        }

        override fun adjust(deltaSeconds: Int) {
            val curr = _state.value
            val next = (curr.remainingSeconds + deltaSeconds).coerceAtLeast(0)
            _state.value = curr.copy(remainingSeconds = next)
        }

        override fun stop() {
            stopped = true
            _state.value = RestTimerDomainState(isRunning = false, remainingSeconds = 0)
        }
    }

    class FakeWorkoutRepository : WorkoutRepository {
        val activeWorkoutFlow = MutableStateFlow<Workout?>(null)
        val completedList = mutableListOf<Workout>()

        override fun getActiveWorkout(): Flow<Workout?> = activeWorkoutFlow.asStateFlow()
        override fun getCompletedWorkouts(): Flow<List<Workout>> = flowOf(completedList)
        override fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>> = flowOf(completedList)
        override suspend fun getWorkoutById(workoutId: Long): Workout? =
            if (activeWorkoutFlow.value?.id == workoutId) activeWorkoutFlow.value else completedList.find { it.id == workoutId }
        override suspend fun getLatestCompletedWorkout(): Workout? = completedList.lastOrNull()
        override suspend fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int): List<WorkoutSet> = emptyList()

        override suspend fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long {
            val workoutId = 100L
            val workoutExercises = template.exercises.mapIndexed { exIdx, tEx ->
                WorkoutExercise(
                    id = 1000L + exIdx,
                    exercise = tEx.exercise,
                    orderIndex = tEx.orderIndex,
                    sets = (1..tEx.targetSetsCount).map { setNum ->
                        WorkoutSet(
                            id = 2000L + exIdx * 10 + setNum,
                            setNumber = setNum,
                            weight = 80.0,
                            reps = 8,
                            isCompleted = false
                        )
                    }
                )
            }
            val active = Workout(
                id = workoutId,
                title = template.title,
                startTime = System.currentTimeMillis(),
                status = WorkoutStatus.IN_PROGRESS,
                exercises = workoutExercises
            )
            activeWorkoutFlow.value = active
            return workoutId
        }

        override suspend fun startEmptyWorkout(title: String, userId: String): Long = 0L
        override suspend fun repeatWorkout(sourceWorkout: Workout, userId: String): Long = 0L
        override suspend fun finishWorkout(workoutId: Long) {
            val curr = activeWorkoutFlow.value
            if (curr != null && curr.id == workoutId) {
                completedList.add(curr.copy(status = WorkoutStatus.COMPLETED, endTime = System.currentTimeMillis()))
                activeWorkoutFlow.value = null
            }
        }
        override suspend fun deleteWorkout(workoutId: Long) {}
        override suspend fun cancelOtherActiveWorkouts(exceptWorkoutId: Long) {}
        override suspend fun cleanupStaleWorkouts(maxAgeHours: Long) {}
        override suspend fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long = 0L
        override suspend fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExerciseId: Long) {}
        override suspend fun removeExerciseFromActiveWorkout(workoutExerciseId: Long) {}
        override suspend fun addSetToExercise(workoutExerciseId: Long, setNumber: Int, defaultWeight: Double, defaultReps: Int): Long = 0L
        override suspend fun removeSet(setId: Long) {}

        override suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAt: Long?) {
            val curr = activeWorkoutFlow.value ?: return
            val updated = curr.copy(
                exercises = curr.exercises.map { ex ->
                    ex.copy(sets = ex.sets.map { s ->
                        if (s.id == setId) s.copy(isCompleted = isCompleted, completedAt = completedAt) else s
                    })
                }
            )
            activeWorkoutFlow.value = updated
        }

        override suspend fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {
            val curr = activeWorkoutFlow.value ?: return
            val updated = curr.copy(
                exercises = curr.exercises.map { ex ->
                    ex.copy(sets = ex.sets.map { s ->
                        if (s.id == setId) s.copy(weight = weight, reps = reps) else s
                    })
                }
            )
            activeWorkoutFlow.value = updated
        }

        override suspend fun updateSetEffort(setId: Long, effort: PerceivedEffort) {
            val curr = activeWorkoutFlow.value ?: return
            val updated = curr.copy(
                exercises = curr.exercises.map { ex ->
                    ex.copy(sets = ex.sets.map { s ->
                        if (s.id == setId) s.copy(effort = effort) else s
                    })
                }
            )
            activeWorkoutFlow.value = updated
        }
    }

    class FakeTemplateRepository : TemplateRepository {
        var template: WorkoutTemplate? = null
        override fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>> = flowOf(listOfNotNull(template))
        override suspend fun getTemplateWithExercises(templateId: Long): WorkoutTemplate? = template
        override suspend fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long = 1L
        override suspend fun deleteTemplate(id: Long) {}
        override suspend fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int = 0
        override fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?> = flowOf(null)
        override fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>> = flowOf(emptyList())
        override suspend fun setActivePlan(planId: Long) {}
    }

    class FakeCoachRepository : CoachRepository {
        override fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>> = flowOf(emptyList())
        override fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?> = flowOf(null)
        override suspend fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int): Long = 1L
        override suspend fun submitCoachReview(reviewId: Long, setId: Long, localVideoUri: String, feedbackComment: String, coachRating: Int, coachName: String) {}
        override fun getClientsFlow(): Flow<List<CoachClient>> = flowOf(emptyList())
        override suspend fun getClientById(id: String): CoachClient? = null
        override suspend fun saveClient(client: CoachClient) {}
        override suspend fun deleteClient(id: String) {}
        override suspend fun incrementCompletedSession(id: String, timestamp: Long) {}
        override suspend fun getClientCount(): Int = 0
        override fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>> = flowOf(emptyList())
        override fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>> = flowOf(emptyList())
        override suspend fun saveAssignment(assignment: CoachAssignment): Long = 1L
    }

    private val benchPress = Exercise(
        id = 10L,
        name = "Жим штанги лежа",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = listOf(MuscleGroup.TRICEPS),
        equipment = Equipment.BARBELL
    )

    private val sampleTemplate = WorkoutTemplate(
        id = 1L,
        title = "Грудь и Трицепс Сила",
        exercises = listOf(
            TemplateExercise(
                id = 11L,
                exercise = benchPress,
                orderIndex = 0,
                targetSetsCount = 3,
                defaultRestSeconds = 90
            )
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeWorkoutRepo = FakeWorkoutRepository()
        fakeTemplateRepo = FakeTemplateRepository().apply { template = sampleTemplate }
        fakeCoachRepo = FakeCoachRepository()
        fakeTimerController = FakeRestTimerController()

        viewModel = WorkoutViewModel(
            workoutRepository = fakeWorkoutRepo,
            templateRepository = fakeTemplateRepo,
            coachRepository = fakeCoachRepo,
            restTimerController = fakeTimerController
        )
    }

    @After
    fun tearDown() {
        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testDispatcher.scheduler.runCurrent()
        viewModel.stopRestTimer()
        Dispatchers.resetMain()
    }

    @Test
    fun testStartFromTemplate_initializesActiveWorkoutState() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val state = viewModel.uiState.value
        assertTrue(state is WorkoutUiState.Active)
        val active = (state as WorkoutUiState.Active).workout
        assertEquals("Грудь и Трицепс Сила", active.title)
        assertEquals(1, active.exercises.size)
        assertEquals(3, active.exercises.first().sets.size)
        assertEquals(80.0, active.exercises.first().sets[0].weight, 0.001)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testToggleSetCompletion_marksSetCompletedAndTriggersRestTimer() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val firstSet = active.exercises.first().sets.first()
        assertFalse(firstSet.isCompleted)

        // Complete the first set with 90s rest timer
        viewModel.handleIntent(
            WorkoutIntent.ToggleSetCompletion(
                setId = firstSet.id,
                currentIsCompleted = false,
                defaultRestSeconds = 90
            )
        )
        testScheduler.runCurrent()

        val updatedActive = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val updatedSet = updatedActive.exercises.first().sets.first()
        assertTrue(updatedSet.isCompleted)
        assertNotNull(updatedSet.completedAt)

        // Verify FakeRestTimerController received start(90)
        assertEquals(90, fakeTimerController.startedSeconds)
        assertFalse(fakeTimerController.stopped)

        viewModel.stopRestTimer()
        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testSmartSetWeightAndReps_cascadesToSubsequentUncompletedSets() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val sets = active.exercises.first().sets
        val set1 = sets[0]
        val set3 = sets[2]

        // Mark set 3 as already completed with 85kg x 6 to verify it won't be overwritten
        fakeWorkoutRepo.updateSetCompletion(set3.id, isCompleted = true, completedAt = System.currentTimeMillis())
        fakeWorkoutRepo.updateSetWeightAndReps(set3.id, weight = 85.0, reps = 6)
        testScheduler.runCurrent()

        // User edits set 1 to 90.0kg x 8 reps
        viewModel.handleIntent(
            WorkoutIntent.UpdateSetWeightAndReps(
                setId = set1.id,
                weight = 90.0,
                reps = 8
            )
        )
        testScheduler.runCurrent()

        val refreshed = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val refSets = refreshed.exercises.first().sets

        // Set 1 updated
        assertEquals(90.0, refSets[0].weight, 0.001)
        assertEquals(8, refSets[0].reps)

        // Set 2 uncompleted -> cascaded to 90.0kg x 8
        assertEquals(90.0, refSets[1].weight, 0.001)
        assertEquals(8, refSets[1].reps)

        // Set 3 completed -> preserved at 85.0kg x 6
        assertEquals(85.0, refSets[2].weight, 0.001)
        assertEquals(6, refSets[2].reps)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testUpdateSetEffort_updatesRpeAndGeneratesProgressionRecommendation() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val set1 = active.exercises.first().sets.first()

        // Update set 1 effort to HARD
        viewModel.handleIntent(WorkoutIntent.UpdateSetEffort(set1.id, PerceivedEffort.HARD))
        testScheduler.runCurrent()

        val refreshed = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val updatedSet1 = refreshed.exercises.first().sets.first()
        assertEquals(PerceivedEffort.HARD, updatedSet1.effort)

        val recs = viewModel.progressionRecommendations.value
        assertNotNull(recs[active.exercises.first().id])

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }
}
// [END:TASK-025]
