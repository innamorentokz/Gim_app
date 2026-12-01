package com.gym.core.model

import kotlin.math.exp
import kotlin.math.roundToInt

// [START:TASK-046] Full-history Banister Fitness-Fatigue analyzer and intra-session muscle context
enum class ReadinessStatus {
    FRESH,
    OPTIMAL,
    FATIGUED,
    OVERREACHED,
    DETRAINED
}

data class MuscleReadinessState(
    val muscleGroup: MuscleGroup,
    val fitnessScore: Double,
    val fatigueScore: Double,
    val readinessPercent: Int,
    val acwr: Double,
    val daysSinceLastTrained: Double?,
    val last7DaysEffectiveSets: Double,
    val allTimeBestE1Rm: Double,
    val sessionsCount: Int,
    val status: ReadinessStatus
)

data class SessionMuscleContext(
    val targetMuscle: MuscleGroup,
    val completedPrimarySetsToday: Int,
    val completedSynergistSetsToday: Double,
    val completedAntagonistSetsToday: Int,
    val completedWarmupSetsToday: Int,
    val isTargetWarmedUp: Boolean,
    val isJointWarmedByAntagonist: Boolean,
    val antagonistMuscleNamesRu: List<String>,
    val readiness: MuscleReadinessState?
)

data class FullHistorySnapshot(
    val computedAtMillis: Long,
    val totalWorkoutsAnalyzed: Int,
    val muscleReadiness: Map<MuscleGroup, MuscleReadinessState>
)

object TrainingHistoryAnalyzer {

    const val FITNESS_TAU_DAYS = 35.0
    const val FATIGUE_TAU_DAYS = 7.0
    private const val MILLIS_PER_DAY = 86_400_000.0
    const val DETRAINING_DAYS_THRESHOLD = 14.0

    private class MuscleAccumulator {
        var fitnessScore: Double = 0.0
        var fatigueScore: Double = 0.0
        var load7d: Double = 0.0
        var load28d: Double = 0.0
        var last7DaysEffectiveSets: Double = 0.0
        var allTimeBestE1Rm: Double = 0.0
        var minDaysSinceLastTrained: Double? = null
        var sessionsCount: Int = 0
    }

    fun analyzeHistory(
        completedWorkouts: List<Workout>,
        nowMillis: Long = System.currentTimeMillis()
    ): FullHistorySnapshot {
        val accumulators = MuscleGroup.entries.associateWith { MuscleAccumulator() }
        val validWorkouts = completedWorkouts.filter { it.status == WorkoutStatus.COMPLETED }

        for (workout in validWorkouts) {
            val workoutTimestamp = workout.endTime ?: workout.startTime
            val daysAgo = ((nowMillis - workoutTimestamp).coerceAtLeast(0L)) / MILLIS_PER_DAY
            val fitnessDecay = exp(-daysAgo / FITNESS_TAU_DAYS)
            val fatigueDecay = exp(-daysAgo / FATIGUE_TAU_DAYS)
            val touchedInWorkout = mutableSetOf<MuscleGroup>()

            for (workoutExercise in workout.exercises) {
                val exercise = workoutExercise.exercise
                val isStretch = SmartProgressionEngine.isStretchingExercise(exercise.name)
                val primary = exercise.primaryMuscleGroup
                val secondaryMuscles = MuscleAnatomy.effectiveSecondaryMuscles(exercise)

                val workingSets = workoutExercise.sets.filter {
                    it.isCompleted && it.setType != SetType.WARMUP
                }
                if (workingSets.isEmpty()) continue

                for (set in workingSets) {
                    val load = MuscleAnatomy.effortFatigueMultiplier(set.effort, set.setType)
                    val primaryWeight = if (primary == MuscleGroup.FULL_BODY) {
                        MuscleAnatomy.FULL_BODY_STIMULUS_WEIGHT
                    } else {
                        MuscleAnatomy.PRIMARY_STIMULUS_WEIGHT
                    }
                    val primaryLoad = load * primaryWeight
                    val primaryAcc = accumulators.getValue(primary)
                    primaryAcc.fitnessScore += primaryLoad * fitnessDecay
                    primaryAcc.fatigueScore += primaryLoad * fatigueDecay
                    if (daysAgo <= 7.0) {
                        primaryAcc.load7d += primaryLoad
                        primaryAcc.last7DaysEffectiveSets += primaryWeight
                    }
                    if (daysAgo <= 28.0) {
                        primaryAcc.load28d += primaryLoad
                    }
                    if (!isStretch && set.estimated1RM > primaryAcc.allTimeBestE1Rm) {
                        primaryAcc.allTimeBestE1Rm = set.estimated1RM
                    }
                    touchedInWorkout.add(primary)

                    for (sec in secondaryMuscles) {
                        val secLoad = load * MuscleAnatomy.SECONDARY_STIMULUS_WEIGHT
                        val secAcc = accumulators.getValue(sec)
                        secAcc.fitnessScore += secLoad * fitnessDecay
                        secAcc.fatigueScore += secLoad * fatigueDecay
                        if (daysAgo <= 7.0) {
                            secAcc.load7d += secLoad
                            secAcc.last7DaysEffectiveSets += MuscleAnatomy.SECONDARY_STIMULUS_WEIGHT
                        }
                        if (daysAgo <= 28.0) {
                            secAcc.load28d += secLoad
                        }
                        touchedInWorkout.add(sec)
                    }
                }
            }

            for (muscle in touchedInWorkout) {
                val acc = accumulators.getValue(muscle)
                acc.sessionsCount += 1
                val prevMin = acc.minDaysSinceLastTrained
                if (prevMin == null || daysAgo < prevMin) {
                    acc.minDaysSinceLastTrained = daysAgo
                }
            }
        }

        val readinessMap = MuscleGroup.entries.associateWith { group ->
            val acc = accumulators.getValue(group)
            if (acc.sessionsCount == 0) {
                MuscleReadinessState(
                    muscleGroup = group,
                    fitnessScore = 0.0,
                    fatigueScore = 0.0,
                    readinessPercent = 100,
                    acwr = 0.0,
                    daysSinceLastTrained = null,
                    last7DaysEffectiveSets = 0.0,
                    allTimeBestE1Rm = 0.0,
                    sessionsCount = 0,
                    status = ReadinessStatus.OPTIMAL
                )
            } else {
                val chronicWeeklyAvg = acc.load28d / 4.0
                val acwr = when {
                    chronicWeeklyAvg > 0.5 -> acc.load7d / chronicWeeklyAvg
                    acc.load7d > 0.0 -> 1.0
                    else -> 0.0
                }
                val fatigueRatio = acc.fatigueScore / maxOf(acc.fitnessScore, 5.0)
                val rawReadiness = (100.0 - fatigueRatio * 55.0).roundToInt().coerceIn(10, 100)
                val daysSince = acc.minDaysSinceLastTrained

                val status = when {
                    daysSince != null && daysSince >= DETRAINING_DAYS_THRESHOLD && acc.sessionsCount >= 3 ->
                        ReadinessStatus.DETRAINED
                    (acwr >= 1.6 && rawReadiness < 60) || rawReadiness < 40 ->
                        ReadinessStatus.OVERREACHED
                    rawReadiness < 65 ->
                        ReadinessStatus.FATIGUED
                    rawReadiness >= 85 ->
                        ReadinessStatus.FRESH
                    else ->
                        ReadinessStatus.OPTIMAL
                }

                MuscleReadinessState(
                    muscleGroup = group,
                    fitnessScore = acc.fitnessScore,
                    fatigueScore = acc.fatigueScore,
                    readinessPercent = rawReadiness,
                    acwr = acwr,
                    daysSinceLastTrained = daysSince,
                    last7DaysEffectiveSets = acc.last7DaysEffectiveSets,
                    allTimeBestE1Rm = acc.allTimeBestE1Rm,
                    sessionsCount = acc.sessionsCount,
                    status = status
                )
            }
        }

        return FullHistorySnapshot(
            computedAtMillis = nowMillis,
            totalWorkoutsAnalyzed = validWorkouts.size,
            muscleReadiness = readinessMap
        )
    }

    fun buildSessionContext(
        activeWorkout: Workout,
        targetWorkoutExerciseId: Long,
        historySnapshot: FullHistorySnapshot? = null
    ): SessionMuscleContext? {
        val targetEx = activeWorkout.exercises.find { it.id == targetWorkoutExerciseId } ?: return null
        val targetMuscle = targetEx.exercise.primaryMuscleGroup
        val antagonists = MuscleAnatomy.antagonistsOf(targetMuscle)

        var completedPrimarySetsToday = 0
        var completedSynergistSetsToday = 0.0
        var completedAntagonistSetsToday = 0
        var completedWarmupSetsToday = 0
        val antagonistNames = linkedSetOf<String>()

        for (other in activeWorkout.exercises) {
            if (other.id == targetWorkoutExerciseId) continue
            val workingCount = other.sets.count { it.isCompleted && it.setType != SetType.WARMUP }
            val warmupCount = other.sets.count { it.isCompleted && it.setType == SetType.WARMUP }
            if (workingCount == 0 && warmupCount == 0) continue

            val otherPrimary = other.exercise.primaryMuscleGroup
            val otherSecondaries = MuscleAnatomy.effectiveSecondaryMuscles(other.exercise)

            when {
                otherPrimary == targetMuscle -> {
                    completedPrimarySetsToday += workingCount
                    completedSynergistSetsToday += workingCount * MuscleAnatomy.PRIMARY_STIMULUS_WEIGHT
                    completedWarmupSetsToday += warmupCount
                }
                targetMuscle in otherSecondaries -> {
                    completedSynergistSetsToday += workingCount * MuscleAnatomy.SECONDARY_STIMULUS_WEIGHT
                    completedWarmupSetsToday += warmupCount
                }
                otherPrimary in antagonists -> {
                    completedAntagonistSetsToday += workingCount
                    completedWarmupSetsToday += warmupCount
                    if (workingCount > 0) {
                        antagonistNames.add(otherPrimary.displayNameRu)
                    }
                }
            }
        }

        val isTargetWarmedUp = completedPrimarySetsToday >= 2 || completedSynergistSetsToday >= 2.5
        val isJointWarmedByAntagonist = !isTargetWarmedUp && completedAntagonistSetsToday >= 2

        return SessionMuscleContext(
            targetMuscle = targetMuscle,
            completedPrimarySetsToday = completedPrimarySetsToday,
            completedSynergistSetsToday = completedSynergistSetsToday,
            completedAntagonistSetsToday = completedAntagonistSetsToday,
            completedWarmupSetsToday = completedWarmupSetsToday,
            isTargetWarmedUp = isTargetWarmedUp,
            isJointWarmedByAntagonist = isJointWarmedByAntagonist,
            antagonistMuscleNamesRu = antagonistNames.toList(),
            readiness = historySnapshot?.muscleReadiness?.get(targetMuscle)
        )
    }
}
// [END:TASK-046]
