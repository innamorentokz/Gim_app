package com.gym.core.data.repository

import com.gym.core.database.dao.WorkoutDao
import com.gym.core.database.dao.WorkoutInitialExerciseData
import com.gym.core.database.entity.ExerciseEntity
import com.gym.core.database.entity.WorkoutEntity
import com.gym.core.database.entity.WorkoutExerciseEntity
import com.gym.core.database.entity.WorkoutSetEntity
import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.TemplateExercise
import com.gym.core.model.WorkoutStatus
import com.gym.core.model.WorkoutTemplate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

// [START:TASK-029] Unit test suite for OfflineFirstWorkoutRepository verifying atomic transactions
class OfflineFirstWorkoutRepositoryTest {

    private val benchPress = Exercise(
        id = 10L,
        name = "Жим штанги лежа",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = emptyList(),
        equipment = Equipment.BARBELL
    )

    private val sampleTemplate = WorkoutTemplate(
        id = 1L,
        title = "Грудь (День жима)",
        exercises = listOf(
            TemplateExercise(
                id = 101L,
                exercise = benchPress,
                orderIndex = 0,
                targetSetsCount = 3
            )
        )
    )

    @Test
    fun testStartWorkoutFromTemplateCallsTransactionalInsertion() = runTest {
        var insertedWorkout: WorkoutEntity? = null
        var insertedExercisesData: List<WorkoutInitialExerciseData>? = null

        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "getLatestCompletedSetsForExercise" -> emptyList<WorkoutSetEntity>()
                "insertWorkoutWithExercises" -> {
                    insertedWorkout = args[0] as WorkoutEntity
                    @Suppress("UNCHECKED_CAST")
                    insertedExercisesData = args[1] as List<WorkoutInitialExerciseData>
                    777L
                }
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        val newWorkoutId = repository.startWorkoutFromTemplate(sampleTemplate, "user_abc")

        assertEquals(777L, newWorkoutId)
        assertNotNull(insertedWorkout)
        assertEquals("user_abc", insertedWorkout!!.userId)
        assertEquals(WorkoutStatus.IN_PROGRESS, insertedWorkout!!.status)
        assertEquals("Грудь (День жима)", insertedWorkout!!.title)

        assertNotNull(insertedExercisesData)
        assertEquals(1, insertedExercisesData!!.size)
        assertEquals(10L, insertedExercisesData!![0].exerciseId)
        assertEquals(3, insertedExercisesData!![0].sets.size)
    }

    // [START:TASK-031] Unit tests verifying chronological ascending order and latest session scoping
    @Test
    fun testGetLatestCompletedSetsForExerciseScopesToLatestSessionInAscendingOrder() = runTest {
        val rawDescSets = listOf(
            // Most recent session (workoutExerciseId = 200), returned in DESC order by DAO
            WorkoutSetEntity(id = 6, workoutExerciseId = 200, setNumber = 3, weight = 100.0, reps = 6, isCompleted = true, completedAt = 3000),
            WorkoutSetEntity(id = 5, workoutExerciseId = 200, setNumber = 2, weight = 90.0, reps = 8, isCompleted = true, completedAt = 2000),
            WorkoutSetEntity(id = 4, workoutExerciseId = 200, setNumber = 1, weight = 80.0, reps = 10, isCompleted = true, completedAt = 1000),
            // Older session (workoutExerciseId = 100)
            WorkoutSetEntity(id = 3, workoutExerciseId = 100, setNumber = 3, weight = 70.0, reps = 10, isCompleted = true, completedAt = 500),
            WorkoutSetEntity(id = 2, workoutExerciseId = 100, setNumber = 2, weight = 60.0, reps = 10, isCompleted = true, completedAt = 400),
            WorkoutSetEntity(id = 1, workoutExerciseId = 100, setNumber = 1, weight = 50.0, reps = 10, isCompleted = true, completedAt = 300)
        )

        val fakeDao = createFakeDao<WorkoutDao> { method, _ ->
            when (method.name) {
                "getLatestCompletedSetsForExercise" -> rawDescSets
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        val result = repository.getLatestCompletedSetsForExercise(exerciseId = 10L, userId = "user_abc")

        assertEquals(3, result.size)
        // Verify chronological ascending order (Set 1, Set 2, Set 3)
        assertEquals(1, result[0].setNumber)
        assertEquals(80.0, result[0].weight, 0.01)
        assertEquals(10, result[0].reps)

        assertEquals(2, result[1].setNumber)
        assertEquals(90.0, result[1].weight, 0.01)
        assertEquals(8, result[1].reps)

        assertEquals(3, result[2].setNumber)
        assertEquals(100.0, result[2].weight, 0.01)
        assertEquals(6, result[2].reps)
    }

    @Test
    fun testStartWorkoutFromTemplatePrePopulatesSetsInAscendingOrderWithFallbackToLastWorkingSet() = runTest {
        val rawDescSets = listOf(
            WorkoutSetEntity(id = 6, workoutExerciseId = 200, setNumber = 3, weight = 100.0, reps = 6, isCompleted = true, completedAt = 3000),
            WorkoutSetEntity(id = 5, workoutExerciseId = 200, setNumber = 2, weight = 90.0, reps = 8, isCompleted = true, completedAt = 2000),
            WorkoutSetEntity(id = 4, workoutExerciseId = 200, setNumber = 1, weight = 80.0, reps = 10, isCompleted = true, completedAt = 1000)
        )

        var insertedExercisesData: List<WorkoutInitialExerciseData>? = null

        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "getLatestCompletedSetsForExercise" -> rawDescSets
                "insertWorkoutWithExercises" -> {
                    @Suppress("UNCHECKED_CAST")
                    insertedExercisesData = args[1] as List<WorkoutInitialExerciseData>
                    888L
                }
                else -> null
            }
        }

        val templateWith4Sets = WorkoutTemplate(
            id = 1L,
            title = "Грудь (День жима)",
            exercises = listOf(
                TemplateExercise(id = 101L, exercise = benchPress, orderIndex = 0, targetSetsCount = 4)
            )
        )

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        repository.startWorkoutFromTemplate(templateWith4Sets, "user_abc")

        assertNotNull(insertedExercisesData)
        val sets = insertedExercisesData!![0].sets
        assertEquals(4, sets.size)

        // Set 1: 80 kg, 10 reps
        assertEquals(1, sets[0].setNumber)
        assertEquals(80.0, sets[0].weight, 0.01)
        assertEquals(10, sets[0].reps)

        // Set 2: 90 kg, 8 reps
        assertEquals(2, sets[1].setNumber)
        assertEquals(90.0, sets[1].weight, 0.01)
        assertEquals(8, sets[1].reps)

        // Set 3: 100 kg, 6 reps
        assertEquals(3, sets[2].setNumber)
        assertEquals(100.0, sets[2].weight, 0.01)
        assertEquals(6, sets[2].reps)

        // Set 4 (target count > previous sets count): falls back to last working set (100 kg, 6 reps)
        assertEquals(4, sets[3].setNumber)
        assertEquals(100.0, sets[3].weight, 0.01)
        assertEquals(6, sets[3].reps)
    }
    // [END:TASK-031]

    // [START:TASK-037] Unit tests for orphan cancellation and realistic duration calculation
    @Test
    fun testStartWorkoutFromTemplateCancelsOtherActiveWorkouts() = runTest {
        var cancelledExceptId: Long? = null
        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "getLatestCompletedSetsForExercise" -> emptyList<WorkoutSetEntity>()
                "insertWorkoutWithExercises" -> 555L
                "cancelOtherActiveWorkouts" -> {
                    cancelledExceptId = args[0] as Long
                    1
                }
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        val id = repository.startWorkoutFromTemplate(sampleTemplate, "user_abc")

        assertEquals(555L, id)
        assertEquals(555L, cancelledExceptId)
    }

    @Test
    fun testFinishWorkoutCalculatesRealisticEffectiveDurationWhenStartedHoursAgo() = runTest {
        val now = System.currentTimeMillis()
        val yesterdayStart = now - 12 * 3600 * 1000L // Started 12 hours ago
        val firstSetTime = now - 25 * 60 * 1000L     // First set 25 min ago
        val lastSetTime = now - 2 * 60 * 1000L       // Last set 2 min ago

        val dummyWorkout = WorkoutEntity(
            id = 77L,
            userId = "user_abc",
            templateId = 1L,
            title = "Тренировка",
            startTime = yesterdayStart,
            status = WorkoutStatus.IN_PROGRESS
        )
        val dummyExercise = ExerciseEntity(
            id = 10L,
            name = "Жим",
            primaryMuscleGroup = MuscleGroup.CHEST,
            secondaryMuscleGroups = "",
            equipment = Equipment.BARBELL
        )
        val dummySets = listOf(
            WorkoutSetEntity(id = 1, workoutExerciseId = 1, setNumber = 1, weight = 60.0, reps = 10, isCompleted = true, completedAt = firstSetTime),
            WorkoutSetEntity(id = 2, workoutExerciseId = 1, setNumber = 2, weight = 70.0, reps = 8, isCompleted = true, completedAt = lastSetTime)
        )
        val dummyWorkoutWithDetails = com.gym.core.database.dao.WorkoutWithDetails(
            workout = dummyWorkout,
            exercises = listOf(
                com.gym.core.database.dao.WorkoutExerciseWithSets(
                    workoutExercise = WorkoutExerciseEntity(id = 1, workoutId = 77L, exerciseId = 10L, orderIndex = 0),
                    exercise = dummyExercise,
                    sets = dummySets
                )
            )
        )

        var updatedWorkout: WorkoutEntity? = null
        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "getWorkoutById" -> dummyWorkoutWithDetails
                "updateWorkout" -> {
                    updatedWorkout = args[0] as WorkoutEntity
                    null
                }
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        repository.finishWorkout(77L)

        assertNotNull(updatedWorkout)
        assertEquals(WorkoutStatus.COMPLETED, updatedWorkout!!.status)
        // Duration should be bounded to around 20-30 minutes (~1200-1800s), NOT 12 hours (43200s)!
        val duration = updatedWorkout!!.durationSeconds
        assertTrue("Duration was $duration s, expected < 3600s", duration < 3600L)
        assertTrue("Duration was $duration s, expected > 1200s", duration >= 1200L)
    }
    // [END:TASK-037]

    // [START:TASK-038] Tests for updateSetType and addWarmupSetsToExercise
    @Test
    fun testUpdateSetTypeInvokesDao() = runTest {
        var updatedSetId: Long? = null
        var updatedSetType: com.gym.core.model.SetType? = null

        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "updateSetType" -> {
                    updatedSetId = args[0] as Long
                    updatedSetType = args[1] as com.gym.core.model.SetType
                    1
                }
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        repository.updateSetType(42L, com.gym.core.model.SetType.WARMUP)

        assertEquals(42L, updatedSetId)
        assertEquals(com.gym.core.model.SetType.WARMUP, updatedSetType)
    }

    @Test
    fun testAddWarmupSetsShiftsSetNumbersAndInsertsWarmupSets() = runTest {
        var shiftedExerciseId: Long? = null
        var shiftedOffset: Int? = null
        var insertedSets: List<WorkoutSetEntity>? = null

        val fakeDao = createFakeDao<WorkoutDao> { method, args ->
            when (method.name) {
                "shiftSetNumbers" -> {
                    shiftedExerciseId = args[0] as Long
                    shiftedOffset = args[1] as Int
                    1
                }
                "insertWorkoutSets" -> {
                    @Suppress("UNCHECKED_CAST")
                    insertedSets = args[0] as List<WorkoutSetEntity>
                    null
                }
                else -> null
            }
        }

        val repository = OfflineFirstWorkoutRepository(fakeDao)
        val warmupSets = listOf(
            com.gym.core.model.WorkoutSet(setNumber = 1, setType = com.gym.core.model.SetType.WARMUP, weight = 20.0, reps = 10),
            com.gym.core.model.WorkoutSet(setNumber = 2, setType = com.gym.core.model.SetType.WARMUP, weight = 50.0, reps = 5)
        )

        repository.addWarmupSetsToExercise(101L, warmupSets)

        assertEquals(101L, shiftedExerciseId)
        assertEquals(2, shiftedOffset)
        assertNotNull(insertedSets)
        assertEquals(2, insertedSets!!.size)
        assertEquals(com.gym.core.model.SetType.WARMUP, insertedSets!![0].setType)
        assertEquals(20.0, insertedSets!![0].weight, 0.01)
        assertEquals(10, insertedSets!![0].reps)
        assertEquals(1, insertedSets!![0].setNumber)
        assertEquals(2, insertedSets!![1].setNumber)
    }
    // [END:TASK-038]

    @Suppress("UNCHECKED_CAST")
    private inline fun <reified T> createFakeDao(
        crossinline handler: (java.lang.reflect.Method, Array<out Any?>) -> Any?
    ): T {
        return Proxy.newProxyInstance(
            T::class.java.classLoader,
            arrayOf(T::class.java)
        ) { _, method, args ->
            val safeArgs = args ?: emptyArray()
            val result = handler(method, safeArgs)
            if (result != null) return@newProxyInstance result

            when (method.returnType) {
                Long::class.javaPrimitiveType -> 0L
                Int::class.javaPrimitiveType -> 0
                Boolean::class.javaPrimitiveType -> false
                List::class.java -> emptyList<Any>()
                Flow::class.java -> flowOf(null)
                else -> null
            }
        } as T
    }
}
// [END:TASK-029]
