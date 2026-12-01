package com.gym.core.data.repository

import com.gym.core.database.dao.WorkoutDao
import com.gym.core.database.dao.WorkoutInitialExerciseData
import com.gym.core.database.entity.WorkoutEntity
import com.gym.core.database.entity.WorkoutExerciseEntity
import com.gym.core.database.entity.WorkoutSetEntity
import com.gym.core.database.mapper.toDomain
import com.gym.core.model.Exercise
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.SetType
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutSet
import com.gym.core.model.WorkoutStatus
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// [START:TASK-024] Offline-first WorkoutRepository implementation isolating WorkoutDao and Workout Entities
class OfflineFirstWorkoutRepository(
    private val workoutDao: WorkoutDao
) : WorkoutRepository {

    override fun getActiveWorkout(): Flow<Workout?> =
        workoutDao.getActiveWorkout().map { it?.toDomain() }

    override fun getCompletedWorkouts(): Flow<List<Workout>> =
        workoutDao.getCompletedWorkouts().map { list -> list.map { it.toDomain() } }

    override fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>> =
        workoutDao.getCompletedWorkoutsForUser(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun getWorkoutById(workoutId: Long): Workout? =
        workoutDao.getWorkoutById(workoutId)?.toDomain()

    override suspend fun getLatestCompletedWorkout(): Workout? {
        val latest = workoutDao.getLatestCompletedWorkout() ?: return null
        return workoutDao.getWorkoutById(latest.id)?.toDomain()
    }

    // [START:TASK-031] Scope historical completed sets to latest session ordered chronologically (setNumber ASC)
    override suspend fun getLatestCompletedSetsForExercise(
        exerciseId: Long,
        userId: String,
        limit: Int
    ): List<WorkoutSet> {
        val rawSets = workoutDao.getLatestCompletedSetsForExercise(exerciseId, userId, limit)
        if (rawSets.isEmpty()) return emptyList()
        val latestWorkoutExerciseId = rawSets.first().workoutExerciseId
        return rawSets
            .filter { it.workoutExerciseId == latestWorkoutExerciseId }
            .sortedWith(compareBy({ it.setNumber }, { it.id }))
            .map { it.toDomain() }
    }
    // [END:TASK-031]

    // [START:TASK-026] Atomic transactional initialization of workout from template
    override suspend fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long {
        val exercisesData = template.exercises.mapIndexed { index, templateExercise ->
            // [AI-TASK:TASK-031] Use chronological latest session sets for pre-populating target sets
            val prevSets = getLatestCompletedSetsForExercise(templateExercise.exercise.id, userId)
            val sets = (1..templateExercise.targetSetsCount).map { setNumber ->
                val prevForSet = prevSets.getOrNull(setNumber - 1) ?: prevSets.lastOrNull()
                WorkoutSetEntity(
                    workoutExerciseId = 0L, // Handled transactionally in DAO
                    setNumber = setNumber,
                    setType = SetType.NORMAL,
                    weight = prevForSet?.weight ?: 0.0,
                    reps = prevForSet?.reps ?: 0,
                    isCompleted = false
                )
            }
            WorkoutInitialExerciseData(
                exerciseId = templateExercise.exercise.id,
                orderIndex = index,
                supersetId = templateExercise.supersetId,
                sets = sets
            )
        }

        val workoutId = workoutDao.insertWorkoutWithExercises(
            workout = WorkoutEntity(
                userId = userId,
                templateId = template.id,
                title = template.title,
                startTime = System.currentTimeMillis(),
                status = WorkoutStatus.IN_PROGRESS
            ),
            exercisesData = exercisesData
        )
        // [AI-TASK:TASK-037] Cancel any other in-progress workouts to eliminate zombie sessions
        workoutDao.cancelOtherActiveWorkouts(workoutId)
        return workoutId
    }
    // [END:TASK-026]

    override suspend fun startEmptyWorkout(title: String, userId: String): Long {
        val workoutId = workoutDao.insertWorkout(
            WorkoutEntity(
                userId = userId,
                templateId = null,
                title = title,
                startTime = System.currentTimeMillis(),
                status = WorkoutStatus.IN_PROGRESS
            )
        )
        // [AI-TASK:TASK-037] Cancel any other in-progress workouts
        workoutDao.cancelOtherActiveWorkouts(workoutId)
        return workoutId
    }

    // [START:TASK-026] Atomic transactional repeat workout initialization
    override suspend fun repeatWorkout(sourceWorkout: Workout, userId: String): Long {
        val exercisesData = sourceWorkout.exercises.mapIndexed { index, exercise ->
            val sets = exercise.sets.mapIndexed { setIdx, prevSet ->
                WorkoutSetEntity(
                    workoutExerciseId = 0L, // Handled transactionally in DAO
                    setNumber = setIdx + 1,
                    setType = prevSet.setType,
                    weight = prevSet.weight,
                    reps = prevSet.reps,
                    isCompleted = false
                )
            }
            WorkoutInitialExerciseData(
                exerciseId = exercise.exercise.id,
                orderIndex = index,
                supersetId = exercise.supersetId,
                sets = sets
            )
        }

        val workoutId = workoutDao.insertWorkoutWithExercises(
            workout = WorkoutEntity(
                userId = userId,
                templateId = sourceWorkout.templateId,
                title = sourceWorkout.title,
                startTime = System.currentTimeMillis(),
                status = WorkoutStatus.IN_PROGRESS
            ),
            exercisesData = exercisesData
        )
        // [AI-TASK:TASK-037] Cancel any other in-progress workouts
        workoutDao.cancelOtherActiveWorkouts(workoutId)
        return workoutId
    }
    // [END:TASK-026]

    // [START:TASK-037] Realistic session duration calculation preventing multi-hour skew
    override suspend fun finishWorkout(workoutId: Long) {
        val currentWorkout = workoutDao.getWorkoutById(workoutId) ?: return
        val now = System.currentTimeMillis()
        val completedTimes: List<Long> = currentWorkout.exercises.flatMap { it.sets }.mapNotNull { it.completedAt }
        val effectiveDuration = if (completedTimes.isNotEmpty()) {
            val minSetTime = completedTimes.minOrNull() ?: currentWorkout.workout.startTime
            val maxSetTime = completedTimes.maxOrNull() ?: now
            // If workout started > 2 hours before the first completed set, normalize start to (firstSet - 5min)
            val effectiveStart = if (minSetTime - currentWorkout.workout.startTime > 2 * 3600 * 1000L) {
                (minSetTime - 5 * 60 * 1000L).coerceAtLeast(currentWorkout.workout.startTime)
            } else {
                currentWorkout.workout.startTime
            }
            // If finished > 1 hour after the last completed set, normalize end to (lastSet + 2min)
            val effectiveEnd = if (now - maxSetTime > 3600 * 1000L) {
                maxSetTime + 2 * 60 * 1000L
            } else {
                now
            }
            ((effectiveEnd - effectiveStart) / 1000).coerceIn(60L, 14400L)
        } else {
            val rawDuration = (now - currentWorkout.workout.startTime) / 1000
            rawDuration.coerceIn(0L, 14400L)
        }

        workoutDao.updateWorkout(
            currentWorkout.workout.copy(
                endTime = now,
                durationSeconds = effectiveDuration,
                status = WorkoutStatus.COMPLETED
            )
        )
    }

    override suspend fun cancelOtherActiveWorkouts(exceptWorkoutId: Long) {
        workoutDao.cancelOtherActiveWorkouts(exceptWorkoutId)
    }

    override suspend fun cleanupStaleWorkouts(maxAgeHours: Long) {
        val cutoff = System.currentTimeMillis() - maxAgeHours * 3600 * 1000L
        workoutDao.cancelStaleActiveWorkouts(cutoff)
    }
    // [END:TASK-037]

    override suspend fun deleteWorkout(workoutId: Long) {
        workoutDao.deleteWorkout(workoutId)
    }

    override suspend fun addExerciseToActiveWorkout(
        workoutId: Long,
        userId: String,
        nextOrder: Int,
        exercise: Exercise
    ): Long {
        val workoutExerciseId = workoutDao.insertWorkoutExercise(
            WorkoutExerciseEntity(
                workoutId = workoutId,
                exerciseId = exercise.id,
                orderIndex = nextOrder,
                supersetId = null
            )
        )
        // [AI-TASK:TASK-031] Pre-populate sets in ascending order using latest session history
        val prevSets = getLatestCompletedSetsForExercise(exercise.id, userId)
        val initialSets = (1..3).map { setNumber ->
            val prevForSet = prevSets.getOrNull(setNumber - 1) ?: prevSets.lastOrNull()
            WorkoutSetEntity(
                workoutExerciseId = workoutExerciseId,
                setNumber = setNumber,
                setType = SetType.NORMAL,
                weight = prevForSet?.weight ?: 0.0,
                reps = prevForSet?.reps ?: 0,
                isCompleted = false
            )
        }
        workoutDao.insertWorkoutSets(initialSets)
        return workoutExerciseId
    }

    override suspend fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExerciseId: Long) {
        workoutDao.updateWorkoutExerciseExerciseId(workoutExerciseId, newExerciseId)
    }

    override suspend fun removeExerciseFromActiveWorkout(workoutExerciseId: Long) {
        workoutDao.removeWorkoutExercise(workoutExerciseId)
    }

    override suspend fun addSetToExercise(
        workoutExerciseId: Long,
        setNumber: Int,
        defaultWeight: Double,
        defaultReps: Int
    ): Long {
        return workoutDao.insertWorkoutSet(
            WorkoutSetEntity(
                workoutExerciseId = workoutExerciseId,
                setNumber = setNumber,
                setType = SetType.NORMAL,
                weight = defaultWeight,
                reps = defaultReps,
                isCompleted = false
            )
        )
    }

    override suspend fun removeSet(setId: Long) {
        workoutDao.deleteWorkoutSet(setId)
    }

    override suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAt: Long?) {
        workoutDao.updateSetCompletion(setId, isCompleted, completedAt)
    }

    override suspend fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int) {
        workoutDao.updateSetWeightAndReps(setId, weight, reps)
    }

    override suspend fun updateSetEffort(setId: Long, effort: PerceivedEffort) {
        workoutDao.updateSetEffort(setId, effort)
    }

    // [START:TASK-038] Update set type & prepend warmup pyramid sets
    override suspend fun updateSetType(setId: Long, setType: SetType) {
        workoutDao.updateSetType(setId, setType)
    }

    override suspend fun addWarmupSetsToExercise(workoutExerciseId: Long, warmupSets: List<WorkoutSet>) {
        if (warmupSets.isEmpty()) return
        val warmupCount = warmupSets.size
        workoutDao.shiftSetNumbers(workoutExerciseId, warmupCount)
        val entities = warmupSets.mapIndexed { index, set ->
            WorkoutSetEntity(
                workoutExerciseId = workoutExerciseId,
                setNumber = index + 1,
                setType = SetType.WARMUP,
                weight = set.weight,
                reps = set.reps,
                isCompleted = false
            )
        }
        workoutDao.insertWorkoutSets(entities)
    }
    // [END:TASK-038]
}
// [END:TASK-024]
