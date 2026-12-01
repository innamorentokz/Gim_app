package com.gym.feature.exercises

import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleCategory
import com.gym.core.model.MuscleGroup
import com.gym.core.model.repository.ExerciseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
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

// [START:TASK-025] Unit tests for ExercisesViewModel testing filtering, bilingual search, and custom exercise creation
@OptIn(ExperimentalCoroutinesApi::class)
class ExercisesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeExerciseRepository
    private lateinit var viewModel: ExercisesViewModel

    class FakeExerciseRepository : ExerciseRepository {
        private val list = mutableListOf<Exercise>()
        private val flow = MutableStateFlow<List<Exercise>>(emptyList())

        fun setInitial(exercises: List<Exercise>) {
            list.clear()
            list.addAll(exercises)
            flow.value = list.toList()
        }

        override fun getAllExercises(): Flow<List<Exercise>> = flow.asStateFlow()
        override fun getActiveExercises(): Flow<List<Exercise>> =
            flow.map { it.filter { ex -> !ex.isExcluded } }
        override suspend fun getAllExercisesList(): List<Exercise> = list.toList()
        override suspend fun getExerciseById(id: Long): Exercise? = list.find { it.id == id }
        override fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>> =
            flowOf(list.filter { it.primaryMuscleGroup == muscleGroup })
        override fun searchExercises(query: String): Flow<List<Exercise>> =
            flowOf(list.filter { it.name.contains(query, ignoreCase = true) || it.nameEn?.contains(query, ignoreCase = true) == true })
        override suspend fun insertExercise(exercise: Exercise): Long {
            val id = if (exercise.id == 0L) (list.size + 1).toLong() else exercise.id
            val saved = exercise.copy(id = id)
            list.add(saved)
            flow.value = list.toList()
            return id
        }
        override suspend fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?) {
            val idx = list.indexOfFirst { it.id == id }
            if (idx >= 0) {
                list[idx] = list[idx].copy(isExcluded = isExcluded, exclusionReason = reason)
                flow.value = list.toList()
            }
        }
        override suspend fun deleteCustomExercise(id: Long) {
            list.removeAll { it.id == id }
            flow.value = list.toList()
        }
        // [AI-TASK:TASK-038] Update exercise max weight
        override suspend fun updateExerciseMaxWeight(id: Long, maxWeight: Double?) {
            val idx = list.indexOfFirst { it.id == id }
            if (idx >= 0) {
                list[idx] = list[idx].copy(maxWeight = maxWeight)
                flow.value = list.toList()
            }
        }
    }

    private val benchPress = Exercise(
        id = 1L,
        name = "Жим штанги лежа",
        nameEn = "Barbell Bench Press",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
        equipment = Equipment.BARBELL,
        isCustom = false
    )

    private val pullUp = Exercise(
        id = 2L,
        name = "Подтягивания",
        nameEn = "Pull-ups",
        primaryMuscleGroup = MuscleGroup.BACK,
        secondaryMuscleGroups = listOf(MuscleGroup.BICEPS),
        equipment = Equipment.BODYWEIGHT,
        isCustom = false
    )

    private val squat = Exercise(
        id = 3L,
        name = "Приседания со штангой",
        nameEn = "Barbell Back Squat",
        primaryMuscleGroup = MuscleGroup.LEGS_QUADS,
        secondaryMuscleGroups = listOf(MuscleGroup.CALVES),
        equipment = Equipment.BARBELL,
        isCustom = false
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeExerciseRepository()
        fakeRepo.setInitial(listOf(benchPress, pullUp, squat))
        viewModel = ExercisesViewModel(fakeRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testFilteringByMuscleCategory_returnsOnlyMatchingExercises() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.exercises.size)

        // Filter by CHEST category
        viewModel.handleIntent(ExercisesIntent.SelectRegion(MuscleCategory.CHEST))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.exercises.size)
        assertEquals("Жим штанги лежа", state.exercises.first().name)
    }

    @Test
    fun testFilteringByEquipment_returnsOnlyMatchingEquipment() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        // Filter by BODYWEIGHT
        viewModel.handleIntent(ExercisesIntent.SelectEquipment(Equipment.BODYWEIGHT))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.exercises.size)
        assertEquals(Equipment.BODYWEIGHT, state.exercises.first().equipment)
        assertEquals("Подтягивания", state.exercises.first().name)
    }

    @Test
    fun testSearchQuery_matchesRussianAndEnglishNames() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        // Search by English "Bench"
        viewModel.handleIntent(ExercisesIntent.SearchQueryChanged("Bench"))
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.exercises.size)
        assertEquals(1L, viewModel.uiState.value.exercises.first().id)

        // Search by Russian "Присед"
        viewModel.handleIntent(ExercisesIntent.SearchQueryChanged("Присед"))
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.exercises.size)
        assertEquals(3L, viewModel.uiState.value.exercises.first().id)
    }

    @Test
    fun testCreateCustomExercise_formatsBiomechanicsInstructionsAndSendsEffect() = runTest(testDispatcher) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        val receivedEffects = mutableListOf<ExercisesEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { receivedEffects.add(it) }
        }

        viewModel.handleIntent(
            ExercisesIntent.CreateCustomExercise(
                name = "Жим гантелей на наклонной 30°",
                muscleGroup = MuscleGroup.CHEST,
                equipment = Equipment.DUMBBELL,
                defaultRestSeconds = 120,
                initialPosition = "Скамья 30 градусов, лопатки сведены и опущены",
                execution = "Плавное опускание на 3 счета, мощный жим по дуге вверх",
                commonMistakes = "Разведение локтей перпендикулярно корпусу, отрыв таза"
            )
        )
        advanceUntilIdle()

        assertEquals(1, receivedEffects.size)
        val effect = receivedEffects.first() as ExercisesEffect.CustomExerciseCreated
        assertTrue(effect.exerciseId > 0)

        val created = fakeRepo.getExerciseById(effect.exerciseId)
        assertNotNull(created)
        assertEquals("Жим гантелей на наклонной 30°", created?.name)
        assertEquals(MuscleGroup.CHEST, created?.primaryMuscleGroup)
        assertEquals(Equipment.DUMBBELL, created?.equipment)
        assertTrue(created!!.isCustom)
        assertEquals(120, created.defaultRestSeconds)

        val instructions = created.instructions.orEmpty()
        assertTrue(instructions.contains("📍 Исходное положение:\nСкамья 30 градусов"))
        assertTrue(instructions.contains("🔄 Выполнение движения:\nПлавное опускание"))
        assertTrue(instructions.contains("⚠️ Частые ошибки:\nРазведение локтей"))
    }
}
// [END:TASK-025]
