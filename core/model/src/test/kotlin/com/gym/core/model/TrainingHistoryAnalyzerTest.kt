package com.gym.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// [START:TASK-046] Unit tests for full-history Banister Fitness-Fatigue analyzer and session context
class TrainingHistoryAnalyzerTest {

    private val dayMs = 86_400_000L
    private val now = 1_700_000_000_000L

    private val benchPress = Exercise(
        id = 1L,
        name = "Жим штанги лёжа",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
        equipment = Equipment.BARBELL
    )

    private val inclineDumbbell = Exercise(
        id = 2L,
        name = "Жим гантелей на наклонной",
        primaryMuscleGroup = MuscleGroup.CHEST,
        secondaryMuscleGroups = listOf(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
        equipment = Equipment.DUMBBELL
    )

    private val barbellRow = Exercise(
        id = 3L,
        name = "Тяга штанги в наклоне",
        primaryMuscleGroup = MuscleGroup.BACK,
        secondaryMuscleGroups = listOf(MuscleGroup.BICEPS),
        equipment = Equipment.BARBELL
    )

    private fun makeCompletedWorkout(
        id: Long,
        daysAgo: Double,
        exercise: Exercise,
        sets: List<WorkoutSet>
    ): Workout {
        val ts = now - (daysAgo * dayMs).toLong()
        return Workout(
            id = id,
            title = "Workout $id",
            startTime = ts - 3600_000L,
            endTime = ts,
            status = WorkoutStatus.COMPLETED,
            exercises = listOf(
                WorkoutExercise(
                    id = id * 10,
                    exercise = exercise,
                    orderIndex = 0,
                    sets = sets
                )
            )
        )
    }

    @Test
    fun testColdStartEmptyHistoryReturns100PercentOptimal() {
        val snapshot = TrainingHistoryAnalyzer.analyzeHistory(emptyList(), nowMillis = now)
        assertEquals(0, snapshot.totalWorkoutsAnalyzed)
        val chest = snapshot.muscleReadiness.getValue(MuscleGroup.CHEST)
        assertEquals(100, chest.readinessPercent)
        assertEquals(0, chest.sessionsCount)
        assertNull(chest.daysSinceLastTrained)
        assertEquals(ReadinessStatus.OPTIMAL, chest.status)
    }

    @Test
    fun testMultiMonthBanisterDecayAndSynergistPropagation() {
        val workouts = listOf(
            makeCompletedWorkout(
                id = 1L,
                daysAgo = 90.0,
                exercise = benchPress,
                sets = List(4) { i ->
                    WorkoutSet(id = i.toLong(), setNumber = i + 1, weight = 100.0, reps = 6, effort = PerceivedEffort.HARD, isCompleted = true)
                }
            ),
            makeCompletedWorkout(
                id = 2L,
                daysAgo = 30.0,
                exercise = benchPress,
                sets = List(4) { i ->
                    WorkoutSet(id = 10L + i, setNumber = i + 1, weight = 90.0, reps = 8, effort = PerceivedEffort.OPTIMAL, isCompleted = true)
                }
            ),
            makeCompletedWorkout(
                id = 3L,
                daysAgo = 1.0,
                exercise = benchPress,
                sets = List(6) { i ->
                    WorkoutSet(id = 20L + i, setNumber = i + 1, weight = 85.0, reps = 8, effort = PerceivedEffort.FAILURE, isCompleted = true)
                }
            )
        )

        val snapshot = TrainingHistoryAnalyzer.analyzeHistory(workouts, nowMillis = now)
        assertEquals(3, snapshot.totalWorkoutsAnalyzed)

        val chest = snapshot.muscleReadiness.getValue(MuscleGroup.CHEST)
        assertEquals(3, chest.sessionsCount)
        assertTrue(chest.fitnessScore > 0.0)
        assertTrue(chest.fatigueScore > 0.0)
        // Old 90d workout had 100kg x 6 => e1RM = 120.0
        assertEquals(120.0, chest.allTimeBestE1Rm, 0.1)
        // Recent failure session lowers readiness below fresh
        assertTrue(chest.readinessPercent < 85)

        // Synergists received 0.5x load
        val triceps = snapshot.muscleReadiness.getValue(MuscleGroup.TRICEPS)
        assertEquals(3, triceps.sessionsCount)
        assertEquals(3.0, triceps.last7DaysEffectiveSets, 0.01) // 6 sets * 0.5
        assertTrue(triceps.fatigueScore < chest.fatigueScore)
    }

    @Test
    fun testDetrainedStatusAfter14DaysGapWithEstablishedHistory() {
        val workouts = listOf(
            makeCompletedWorkout(1L, 40.0, benchPress, listOf(WorkoutSet(1L, 1, weight = 80.0, reps = 8, isCompleted = true))),
            makeCompletedWorkout(2L, 30.0, benchPress, listOf(WorkoutSet(2L, 1, weight = 80.0, reps = 8, isCompleted = true))),
            makeCompletedWorkout(3L, 16.0, benchPress, listOf(WorkoutSet(3L, 1, weight = 80.0, reps = 8, isCompleted = true)))
        )
        val snapshot = TrainingHistoryAnalyzer.analyzeHistory(workouts, nowMillis = now)
        val chest = snapshot.muscleReadiness.getValue(MuscleGroup.CHEST)
        assertEquals(ReadinessStatus.DETRAINED, chest.status)
        assertTrue((chest.daysSinceLastTrained ?: 0.0) >= 14.0)
    }

    @Test
    fun testOverreachedStatusAfterBackToBackFailureSessions() {
        val workouts = listOf(
            makeCompletedWorkout(
                1L,
                daysAgo = 2.0,
                exercise = benchPress,
                sets = List(6) { WorkoutSet(it.toLong(), it + 1, weight = 80.0, reps = 8, setType = SetType.FAILURE, effort = PerceivedEffort.FAILURE, isCompleted = true) }
            ),
            makeCompletedWorkout(
                2L,
                daysAgo = 0.5,
                exercise = benchPress,
                sets = List(6) { WorkoutSet(10L + it, it + 1, weight = 80.0, reps = 8, setType = SetType.FAILURE, effort = PerceivedEffort.FAILURE, isCompleted = true) }
            )
        )
        val snapshot = TrainingHistoryAnalyzer.analyzeHistory(workouts, nowMillis = now)
        val chest = snapshot.muscleReadiness.getValue(MuscleGroup.CHEST)
        assertEquals(ReadinessStatus.OVERREACHED, chest.status)
        assertTrue(chest.readinessPercent < 60)
    }

    @Test
    fun testBuildSessionContextDetectsPreWarmedTargetAndExcludesOwnSets() {
        val activeWorkout = Workout(
            id = 100L,
            title = "Push Day",
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 1001L,
                    exercise = benchPress,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(1L, 1, SetType.WARMUP, 20.0, 10, isCompleted = true),
                        WorkoutSet(2L, 2, SetType.NORMAL, 80.0, 8, isCompleted = true),
                        WorkoutSet(3L, 3, SetType.NORMAL, 80.0, 8, isCompleted = true)
                    )
                ),
                WorkoutExercise(
                    id = 1002L,
                    exercise = inclineDumbbell,
                    orderIndex = 1,
                    sets = listOf(
                        WorkoutSet(4L, 1, SetType.NORMAL, 28.0, 10, isCompleted = true),
                        WorkoutSet(5L, 2, SetType.NORMAL, 28.0, 10, isCompleted = false)
                    )
                )
            )
        )

        val ctxForIncline = TrainingHistoryAnalyzer.buildSessionContext(activeWorkout, 1002L)
        assertNotNull(ctxForIncline)
        assertEquals(2, ctxForIncline!!.completedPrimarySetsToday)
        assertEquals(1, ctxForIncline.completedWarmupSetsToday)
        assertTrue(ctxForIncline.isTargetWarmedUp)

        // For benchPress (1001L), inclineDumbbell only has 1 completed set -> NOT warmed up
        val ctxForBench = TrainingHistoryAnalyzer.buildSessionContext(activeWorkout, 1001L)
        assertNotNull(ctxForBench)
        assertEquals(1, ctxForBench!!.completedPrimarySetsToday)
        assertEquals(false, ctxForBench.isTargetWarmedUp)
    }

    @Test
    fun testBuildSessionContextDetectsAntagonistPrimed() {
        val activeWorkout = Workout(
            id = 101L,
            title = "Antagonist Upper",
            status = WorkoutStatus.IN_PROGRESS,
            exercises = listOf(
                WorkoutExercise(
                    id = 2001L,
                    exercise = barbellRow,
                    orderIndex = 0,
                    sets = listOf(
                        WorkoutSet(1L, 1, SetType.NORMAL, 70.0, 8, isCompleted = true),
                        WorkoutSet(2L, 2, SetType.NORMAL, 70.0, 8, isCompleted = true)
                    )
                ),
                WorkoutExercise(
                    id = 2002L,
                    exercise = benchPress,
                    orderIndex = 1,
                    sets = listOf(
                        WorkoutSet(3L, 1, SetType.NORMAL, 100.0, 6, isCompleted = false)
                    )
                )
            )
        )

        val ctx = TrainingHistoryAnalyzer.buildSessionContext(activeWorkout, 2002L)
        assertNotNull(ctx)
        assertEquals(0, ctx!!.completedPrimarySetsToday)
        assertEquals(2, ctx.completedAntagonistSetsToday)
        assertEquals(false, ctx.isTargetWarmedUp)
        assertTrue(ctx.isJointWarmedByAntagonist)
        assertEquals(listOf("Спина"), ctx.antagonistMuscleNamesRu)
    }
}
// [END:TASK-046]
