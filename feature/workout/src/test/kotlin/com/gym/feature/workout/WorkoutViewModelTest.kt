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
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.WorkoutRepository
import com.gym.core.model.telemetry.TelemetryRecord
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
    private lateinit var fakeTelemetryRepo: FakeTelemetryRepository
    private lateinit var viewModel: WorkoutViewModel

    // [AI-TASK:TASK-045] In-memory TelemetryRepository fake for verifying telemetry payloads
    class FakeTelemetryRepository : TelemetryRepository {
        val events = mutableListOf<TelemetryRecord>()
        override fun recordEvent(event: TelemetryRecord) {
            events.add(event)
        }
        override suspend fun exportTelemetryJsonl(): String = ""
        override suspend fun clearTelemetryLogs() { events.clear() }
        override suspend fun getTelemetryEventCount(): Int = events.size
        override fun getSessionId(): String = "test-session"
    }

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
                templateId = template.id,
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

        // [AI-TASK:TASK-038] Update set type & add warmup sets
        override suspend fun updateSetType(setId: Long, setType: SetType) {
            val curr = activeWorkoutFlow.value ?: return
            val updated = curr.copy(
                exercises = curr.exercises.map { ex ->
                    ex.copy(sets = ex.sets.map { s ->
                        if (s.id == setId) s.copy(setType = setType) else s
                    })
                }
            )
            activeWorkoutFlow.value = updated
        }

        override suspend fun addWarmupSetsToExercise(workoutExerciseId: Long, warmupSets: List<WorkoutSet>) {
            val curr = activeWorkoutFlow.value ?: return
            val updated = curr.copy(
                exercises = curr.exercises.map { ex ->
                    if (ex.id == workoutExerciseId) {
                        val shiftedSets = ex.sets.map { it.copy(setNumber = it.setNumber + warmupSets.size) }
                        val preparedWarmup = warmupSets.mapIndexed { idx, ws ->
                            ws.copy(id = 3000L + idx, setNumber = idx + 1, setType = SetType.WARMUP)
                        }
                        ex.copy(sets = preparedWarmup + shiftedSets)
                    } else ex
                }
            )
            activeWorkoutFlow.value = updated
        }
    }

    class FakeTemplateRepository : TemplateRepository {
        var template: WorkoutTemplate? = null
        // [START:TASK-044] Track template sync calls
        var replacedTemplateId: Long? = null
        var replacedOldExId: Long? = null
        var replacedNewEx: Exercise? = null
        var syncedExercises: List<WorkoutExercise>? = null

        override suspend fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise) {
            replacedTemplateId = templateId
            replacedOldExId = oldExerciseId
            replacedNewEx = newExercise
        }

        override suspend fun syncWorkoutStructureToTemplate(templateId: Long, workoutExercises: List<WorkoutExercise>) {
            syncedExercises = workoutExercises
        }
        // [END:TASK-044]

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
        fakeTelemetryRepo = FakeTelemetryRepository()

        viewModel = WorkoutViewModel(
            workoutRepository = fakeWorkoutRepo,
            templateRepository = fakeTemplateRepo,
            coachRepository = fakeCoachRepo,
            restTimerController = fakeTimerController,
            telemetryRepository = fakeTelemetryRepo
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

    // [START:TASK-038] Unit tests for toggleSetType & addWarmupPyramid
    @Test
    fun testToggleSetType_cyclesThroughTypes() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val set1 = active.exercises.first().sets.first()
        assertEquals(SetType.NORMAL, set1.setType)

        // NORMAL -> WARMUP
        viewModel.handleIntent(WorkoutIntent.ToggleSetType(set1.id, SetType.NORMAL))
        testScheduler.runCurrent()

        val after1 = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
        assertEquals(SetType.WARMUP, after1.setType)

        // WARMUP -> DROP
        viewModel.handleIntent(WorkoutIntent.ToggleSetType(set1.id, SetType.WARMUP))
        testScheduler.runCurrent()

        val after2 = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
        assertEquals(SetType.DROP, after2.setType)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testAddWarmupPyramid_prependsWarmupSets() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val ex = active.exercises.first()
        assertEquals(3, ex.sets.size)

        // Добавляем пирамиду разминки для жима штанги 80 кг
        viewModel.handleIntent(WorkoutIntent.AddWarmupPyramid(ex.id))
        testScheduler.runCurrent()

        val updatedEx = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first()
        assertTrue(updatedEx.sets.size > 3)
        // Первый подход теперь разминочный W
        assertEquals(SetType.WARMUP, updatedEx.sets.first().setType)
        assertEquals(1, updatedEx.sets.first().setNumber)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }
    // [START:TASK-043] Unit tests for warmup isolation, pyramid retention, failure sync & Russian localization
    @Test
    fun testWarmupIsolation_editingWarmupSetDoesNotOverwriteWorkingSets() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val ex = active.exercises.first()

        // Configure custom sets: Set 1 (WARMUP: 20kg), Set 2 (WARMUP: 30kg), Set 3 (NORMAL: 60kg)
        fakeWorkoutRepo.updateSetType(ex.sets[0].id, SetType.WARMUP)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[0].id, 20.0, 10)
        fakeWorkoutRepo.updateSetType(ex.sets[1].id, SetType.WARMUP)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[1].id, 30.0, 8)
        fakeWorkoutRepo.updateSetType(ex.sets[2].id, SetType.NORMAL)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[2].id, 60.0, 6)
        testScheduler.runCurrent()

        // Edit Set 1 (WARMUP) to 25 kg
        viewModel.handleIntent(WorkoutIntent.UpdateSetWeightAndReps(ex.sets[0].id, 25.0, 10))
        testScheduler.runCurrent()

        val refreshedSets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
        // Set 2 (WARMUP) gets cascaded within WARMUP
        assertEquals(25.0, refreshedSets[1].weight, 0.01)
        // Set 3 (NORMAL) is isolated and MUST NOT be overwritten with 25 kg!
        assertEquals(60.0, refreshedSets[2].weight, 0.01)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testPyramidPreservation_aiProgressionDoesNotFlattenCustomPyramid() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val ex = active.exercises.first()

        // Setup progressive pyramid: Set 1 = 60 kg, Set 2 = 70 kg, Set 3 = 80 kg
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[0].id, 60.0, 8)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[1].id, 70.0, 8)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[2].id, 80.0, 8)
        testScheduler.runCurrent()

        // AI recommendation proposes +2.5 kg overload to 82.5 kg based on 80 kg reference
        val rec = com.gym.core.model.ProgressionRecommendation(
            suggestedWeight = 82.5,
            suggestedReps = "8-10",
            decision = com.gym.core.model.ProgressionDecision.INCREASE_WEIGHT,
            rationaleRu = "Отличная форма, увеличиваем нагрузку"
        )

        viewModel.handleIntent(WorkoutIntent.ApplyRecommendation(ex.id, rec))
        testScheduler.runCurrent()

        val refreshedSets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
        // Pyramid ramp preserved with +2.5 kg delta across sets, not flattened to 82.5, 82.5, 82.5!
        assertEquals(62.5, refreshedSets[0].weight, 0.01)
        assertEquals(72.5, refreshedSets[1].weight, 0.01)
        assertEquals(82.5, refreshedSets[2].weight, 0.01)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testWarmupCompletion_doesNotTriggerTargetWorkingSetsProgression() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val ex = active.exercises.first()

        fakeWorkoutRepo.updateSetType(ex.sets[0].id, SetType.WARMUP)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[0].id, 20.0, 10)
        fakeWorkoutRepo.updateSetType(ex.sets[1].id, SetType.NORMAL)
        fakeWorkoutRepo.updateSetWeightAndReps(ex.sets[1].id, 80.0, 8)
        testScheduler.runCurrent()

        try {
            viewModel.handleIntent(WorkoutIntent.ToggleAutoProgression)
            testScheduler.runCurrent()
            assertTrue(viewModel.isAutoProgressionEnabled.value)

            viewModel.handleIntent(WorkoutIntent.ToggleSetCompletion(ex.sets[0].id, false))
            testScheduler.runCurrent()

            val refreshedSets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
            assertTrue(refreshedSets[0].isCompleted)
            assertEquals(80.0, refreshedSets[1].weight, 0.01)
        } finally {
            viewModel.stopRestTimer()
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testSetTypeFailure_synchronizesWithPerceivedEffortFailure() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
        val set1 = active.exercises.first().sets.first()

        // Update set with SetType.FAILURE
        viewModel.handleIntent(WorkoutIntent.UpdateSet(set1.id, 85.0, 6, SetType.FAILURE))
        testScheduler.runCurrent()

        val refreshedSet = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
        assertEquals(SetType.FAILURE, refreshedSet.setType)
        // PerceivedEffort automatically synchronized to FAILURE!
        assertEquals(PerceivedEffort.FAILURE, refreshedSet.effort)

        fakeWorkoutRepo.activeWorkoutFlow.value = null
        testScheduler.runCurrent()
    }

    @Test
    fun testRussianSetTypeShortCodes_matchRussianAlphabet() {
        assertEquals("Р", SetType.WARMUP.shortCode)
        assertEquals("", SetType.NORMAL.shortCode)
        assertEquals("Д", SetType.DROP.shortCode)
        assertEquals("О", SetType.FAILURE.shortCode)
    }
    // [END:TASK-043]

    // [START:TASK-044] Unit tests for template sync on exercise replace and difference detection
    @Test
    fun testReplaceExerciseInActiveWorkout_withTemplateSync_updatesTemplate() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        try {
            val active = (viewModel.uiState.value as WorkoutUiState.Active).workout
            val targetExercise = active.exercises.first()
            val replacementExercise = Exercise(
                id = 99L,
                name = "Жим гантелей на наклонной скамье",
                primaryMuscleGroup = MuscleGroup.CHEST,
                equipment = Equipment.DUMBBELL
            )

            // Replace exercise with updateTemplate = true
            viewModel.handleIntent(
                WorkoutIntent.ReplaceExerciseInActive(
                    workoutExerciseId = targetExercise.id,
                    newExercise = replacementExercise,
                    updateTemplate = true
                )
            )
            testScheduler.runCurrent()

            assertEquals(1L, fakeTemplateRepo.replacedTemplateId)
            assertEquals(targetExercise.exercise.id, fakeTemplateRepo.replacedOldExId)
            assertEquals(99L, fakeTemplateRepo.replacedNewEx?.id)
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testHasTemplateDifferences_detectsMismatchCorrectly() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        try {
            val active = (viewModel.uiState.value as WorkoutUiState.Active).workout

            // Initially matching template
            val isDifferentInitial = viewModel.hasTemplateDifferences(active)
            assertFalse(isDifferentInitial)

            // Workout with different exercise
            val modifiedWorkout = active.copy(
                exercises = listOf(
                    active.exercises.first().copy(
                        exercise = Exercise(id = 888L, name = "Другое упражнение", primaryMuscleGroup = MuscleGroup.CHEST, equipment = Equipment.DUMBBELL)
                    )
                )
            )
            val isDifferentModified = viewModel.hasTemplateDifferences(modifiedWorkout)
            assertTrue(isDifferentModified)
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testSyncWorkoutToTemplate_delegatesToRepository() = runTest(testDispatcher) {
        val dummyExercises = listOf(
            WorkoutExercise(
                id = 10L,
                exercise = Exercise(id = 1L, name = "Жим", primaryMuscleGroup = MuscleGroup.CHEST, equipment = Equipment.BARBELL),
                orderIndex = 0,
                sets = emptyList()
            )
        )
        viewModel.syncWorkoutToTemplate(1L, dummyExercises)
        testScheduler.runCurrent()

        assertEquals(dummyExercises, fakeTemplateRepo.syncedExercises)
    }
    // [END:TASK-044]

    // [START:TASK-045] Unit tests for pyramid-safe cascade, final-set timer suppression, one-tap save&complete, and telemetry
    @Test
    fun testUpdateSetWeightAndReps_preservesWeightPyramid() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        val pyramidWorkout = Workout(
            id = 50L,
            templateId = 1L,
            title = "Pull Day",
            startTime = System.currentTimeMillis(),
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 500L,
                    exercise = benchPress,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(id = 5001L, setNumber = 1, weight = 30.0, reps = 12, isCompleted = false),
                        WorkoutSet(id = 5002L, setNumber = 2, weight = 50.0, reps = 10, isCompleted = false),
                        WorkoutSet(id = 5003L, setNumber = 3, weight = 60.0, reps = 8, isCompleted = false)
                    )
                )
            )
        )
        fakeWorkoutRepo.activeWorkoutFlow.value = pyramidWorkout
        testScheduler.runCurrent()

        try {
            viewModel.updateSetWeightAndReps(5001L, 35.0, 12)
            testScheduler.runCurrent()

            val updatedSets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
            assertEquals(35.0, updatedSets[0].weight, 0.01)
            assertEquals(50.0, updatedSets[1].weight, 0.01)
            assertEquals(60.0, updatedSets[2].weight, 0.01)
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testUpdateSetWeightAndReps_cascadesFlatWeights() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        try {
            val sets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
            // All sets start flat at 80.0 kg x 8
            viewModel.updateSetWeightAndReps(sets[0].id, 85.0, 8)
            testScheduler.runCurrent()

            val updatedSets = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets
            assertEquals(85.0, updatedSets[0].weight, 0.01)
            assertEquals(85.0, updatedSets[1].weight, 0.01)
            assertEquals(85.0, updatedSets[2].weight, 0.01)
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testToggleSetCompletion_suppressesRestTimerOnFinalSet() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        val twoSetWorkout = Workout(
            id = 51L,
            templateId = 1L,
            title = "Final Set Test",
            startTime = System.currentTimeMillis(),
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 510L,
                    exercise = benchPress,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(id = 5101L, setNumber = 1, weight = 60.0, reps = 10, isCompleted = true),
                        WorkoutSet(id = 5102L, setNumber = 2, weight = 60.0, reps = 10, isCompleted = false)
                    )
                )
            )
        )
        fakeWorkoutRepo.activeWorkoutFlow.value = twoSetWorkout
        testScheduler.runCurrent()

        try {
            viewModel.handleIntent(WorkoutIntent.ToggleSetCompletion(5102L, currentIsCompleted = false, defaultRestSeconds = 90))
            testScheduler.runCurrent()

            assertFalse(viewModel.restTimerState.value.isRunning)
            assertEquals(null, fakeTimerController.startedSeconds)
            assertFalse(fakeTelemetryRepo.events.any { it.eventType == "rest_timer" && it.payload["action"] == "start" })
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testSaveAndCompleteSet_updatesAndCompletesInOneStep() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        try {
            val firstSet = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
            viewModel.handleIntent(
                WorkoutIntent.SaveAndCompleteSet(
                    setId = firstSet.id,
                    weight = 92.5,
                    reps = 6,
                    setType = SetType.FAILURE,
                    defaultRestSeconds = 120
                )
            )
            testScheduler.runCurrent()

            val updatedFirst = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
            assertTrue(updatedFirst.isCompleted)
            assertEquals(92.5, updatedFirst.weight, 0.01)
            assertEquals(6, updatedFirst.reps)
            assertEquals(SetType.FAILURE, updatedFirst.setType)
            assertEquals(PerceivedEffort.FAILURE, updatedFirst.effort)
            assertTrue(viewModel.restTimerState.value.isRunning)
            assertEquals(120, fakeTimerController.startedSeconds)

            val completeEvents = fakeTelemetryRepo.events.filter {
                it.eventType == "set_interaction" && it.payload["action"] == "complete_checkbox"
            }
            assertEquals(1, completeEvents.size)
            assertEquals("FAILURE", completeEvents.first().payload["set_type"])
            assertEquals("live_workout", completeEvents.first().screen)
        } finally {
            viewModel.stopRestTimer(logSkip = false)
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testTelemetry_preservesIsCompletedOnPostCompleteEditAndLogsRestTimerEvents() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        viewModel.handleIntent(WorkoutIntent.StartFromTemplate(1L))
        testScheduler.runCurrent()

        try {
            val firstSet = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises.first().sets.first()
            viewModel.handleIntent(WorkoutIntent.ToggleSetCompletion(firstSet.id, currentIsCompleted = false, defaultRestSeconds = 90))
            testScheduler.runCurrent()

            // Post-complete edit should keep is_completed = true in telemetry
            viewModel.updateSetWeightAndReps(firstSet.id, 82.5, 9)
            testScheduler.runCurrent()

            val editEvent = fakeTelemetryRepo.events.last {
                it.eventType == "set_interaction" && it.payload["action"] == "edit_input"
            }
            assertEquals(true, editEvent.payload["is_completed"])

            // Adjust and skip rest timer should emit adjust & skip events
            viewModel.handleIntent(WorkoutIntent.AdjustRestTimer(15))
            viewModel.stopRestTimer(logSkip = true)
            testScheduler.runCurrent()

            val timerActions = fakeTelemetryRepo.events
                .filter { it.eventType == "rest_timer" }
                .map { it.payload["action"] }
            assertTrue(timerActions.contains("start"))
            assertTrue(timerActions.contains("adjust"))
            assertTrue(timerActions.contains("skip"))
        } finally {
            viewModel.stopRestTimer(logSkip = false)
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }
    // [END:TASK-045]

    // [START:TASK-046] Context-aware adaptive warmup pyramid tests in WorkoutViewModel
    @Test
    fun testAddWarmupPyramid_usesPreWarmedSingleFeederWhenSameMuscleAlreadyTrained() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val bench1 = Exercise(
            id = 101L,
            name = "Жим штанги лёжа",
            primaryMuscleGroup = MuscleGroup.CHEST,
            equipment = Equipment.BARBELL
        )
        val bench2 = Exercise(
            id = 102L,
            name = "Жим штанги на наклонной",
            primaryMuscleGroup = MuscleGroup.CHEST,
            equipment = Equipment.BARBELL
        )
        val workout = Workout(
            id = 70L,
            title = "Chest Session",
            startTime = System.currentTimeMillis(),
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 701L,
                    exercise = bench1,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(7001L, 1, SetType.NORMAL, 100.0, 8, isCompleted = true),
                        WorkoutSet(7002L, 2, SetType.NORMAL, 100.0, 8, isCompleted = true)
                    )
                ),
                WorkoutExercise(
                    id = 702L,
                    exercise = bench2,
                    orderIndex = 1,
                    sets = listOf(
                        WorkoutSet(7003L, 1, SetType.NORMAL, 100.0, 8, isCompleted = false)
                    )
                )
            )
        )
        fakeWorkoutRepo.activeWorkoutFlow.value = workout
        testScheduler.runCurrent()

        try {
            viewModel.handleIntent(WorkoutIntent.AddWarmupPyramid(702L))
            testScheduler.runCurrent()

            val updatedEx = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises[1]
            val warmups = updatedEx.sets.filter { it.setType == SetType.WARMUP }
            assertEquals(1, warmups.size)
            assertEquals(72.5, warmups.first().weight, 0.01)

            val event = fakeTelemetryRepo.events.last { it.eventType == "feature_use" && it.payload["feature_name"] == "warmup_pyramid" }
            assertEquals("PRE_WARMED_TARGET", event.payload["warmup_mode"])
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }

    @Test
    fun testAddWarmupPyramid_usesAntagonistPrimedWhenAntagonistTrained() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val row = Exercise(
            id = 103L,
            name = "Тяга штанги",
            primaryMuscleGroup = MuscleGroup.BACK,
            equipment = Equipment.BARBELL
        )
        val bench = Exercise(
            id = 104L,
            name = "Жим штанги лёжа",
            primaryMuscleGroup = MuscleGroup.CHEST,
            equipment = Equipment.BARBELL
        )
        val workout = Workout(
            id = 71L,
            title = "Upper Antagonist",
            startTime = System.currentTimeMillis(),
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 711L,
                    exercise = row,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(7101L, 1, SetType.NORMAL, 80.0, 8, isCompleted = true),
                        WorkoutSet(7102L, 2, SetType.NORMAL, 80.0, 8, isCompleted = true)
                    )
                ),
                WorkoutExercise(
                    id = 712L,
                    exercise = bench,
                    orderIndex = 1,
                    sets = listOf(
                        WorkoutSet(7103L, 1, SetType.NORMAL, 100.0, 6, isCompleted = false)
                    )
                )
            )
        )
        fakeWorkoutRepo.activeWorkoutFlow.value = workout
        testScheduler.runCurrent()

        try {
            viewModel.handleIntent(WorkoutIntent.AddWarmupPyramid(712L))
            testScheduler.runCurrent()

            val updatedEx = (viewModel.uiState.value as WorkoutUiState.Active).workout.exercises[1]
            val warmups = updatedEx.sets.filter { it.setType == SetType.WARMUP }
            assertEquals(2, warmups.size)
            assertEquals(60.0, warmups[0].weight, 0.01)
            assertEquals(80.0, warmups[1].weight, 0.01)

            val event = fakeTelemetryRepo.events.last { it.eventType == "feature_use" && it.payload["feature_name"] == "warmup_pyramid" }
            assertEquals("ANTAGONIST_PRIMED", event.payload["warmup_mode"])
        } finally {
            fakeWorkoutRepo.activeWorkoutFlow.value = null
            testScheduler.runCurrent()
        }
    }
    // [END:TASK-046]
}
// [END:TASK-025]
