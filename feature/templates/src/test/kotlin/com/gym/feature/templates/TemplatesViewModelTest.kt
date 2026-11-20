package com.gym.feature.templates

import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.TemplateExercise
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.TemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

        override fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>> = flowOf(emptyList())
        override fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?> = flowOf(null)
        override suspend fun setActivePlan(planId: Long) {}
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeTemplateRepository()
        viewModel = TemplatesViewModel(fakeRepo)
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
}
// [END:TASK-029]
