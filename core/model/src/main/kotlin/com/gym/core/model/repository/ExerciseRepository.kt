package com.gym.core.model.repository

import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import kotlinx.coroutines.flow.Flow

// [START:TASK-024] Clean domain repository contract for exercises
interface ExerciseRepository {
    fun getAllExercises(): Flow<List<Exercise>>
    fun getActiveExercises(): Flow<List<Exercise>>
    suspend fun getAllExercisesList(): List<Exercise>
    suspend fun getExerciseById(id: Long): Exercise?
    fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>
    fun searchExercises(query: String): Flow<List<Exercise>>
    suspend fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?)
    suspend fun insertExercise(exercise: Exercise): Long
    suspend fun deleteCustomExercise(id: Long)
}
// [END:TASK-024]
