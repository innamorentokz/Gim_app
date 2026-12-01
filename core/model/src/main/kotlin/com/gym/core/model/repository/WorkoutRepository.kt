package com.gym.core.model.repository

import com.gym.core.model.Exercise
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutSet
import com.gym.core.model.WorkoutTemplate
import kotlinx.coroutines.flow.Flow

// [START:TASK-024] Clean domain repository contract for active and historical workouts
interface WorkoutRepository {
    fun getActiveWorkout(): Flow<Workout?>
    fun getCompletedWorkouts(): Flow<List<Workout>>
    fun getCompletedWorkoutsForUser(userId: String = "default_user"): Flow<List<Workout>>
    suspend fun getWorkoutById(workoutId: Long): Workout?
    suspend fun getLatestCompletedWorkout(): Workout?
    suspend fun getLatestCompletedSetsForExercise(
        exerciseId: Long,
        userId: String = "default_user",
        limit: Int = 10
    ): List<WorkoutSet>

    suspend fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String = "default_user"): Long
    suspend fun startEmptyWorkout(title: String = "Свободная тренировка", userId: String = "default_user"): Long
    suspend fun repeatWorkout(sourceWorkout: Workout, userId: String = "default_user"): Long
    suspend fun finishWorkout(workoutId: Long)
    suspend fun deleteWorkout(workoutId: Long)

    // [START:TASK-037] Lifecycle integrity and orphan session cleanup
    suspend fun cancelOtherActiveWorkouts(exceptWorkoutId: Long)
    suspend fun cleanupStaleWorkouts(maxAgeHours: Long = 12)
    // [END:TASK-037]

    suspend fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long
    suspend fun replaceExerciseInActiveWorkout(workoutExerciseId: Long, newExerciseId: Long)
    suspend fun removeExerciseFromActiveWorkout(workoutExerciseId: Long)

    suspend fun addSetToExercise(workoutExerciseId: Long, setNumber: Int, defaultWeight: Double, defaultReps: Int): Long
    suspend fun removeSet(setId: Long)
    suspend fun updateSetCompletion(setId: Long, isCompleted: Boolean, completedAt: Long?)
    suspend fun updateSetWeightAndReps(setId: Long, weight: Double, reps: Int)
    suspend fun updateSetEffort(setId: Long, effort: PerceivedEffort)

    // [AI-TASK:TASK-038] Update set type and prepend warmup pyramid sets
    suspend fun updateSetType(setId: Long, setType: com.gym.core.model.SetType)
    suspend fun addWarmupSetsToExercise(workoutExerciseId: Long, warmupSets: List<WorkoutSet>)
}
// [END:TASK-024]
