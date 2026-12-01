package com.gym.core.data.repository

import com.gym.core.database.dao.ExerciseDao
import com.gym.core.database.mapper.toDomain
import com.gym.core.database.mapper.toEntity
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// [START:TASK-024] Offline-first ExerciseRepository implementation isolating ExerciseDao and ExerciseEntity
class OfflineFirstExerciseRepository(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun getAllExercises(): Flow<List<Exercise>> =
        exerciseDao.getAllExercises().map { list -> list.map { it.toDomain() } }

    override fun getActiveExercises(): Flow<List<Exercise>> =
        exerciseDao.getActiveExercises().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllExercisesList(): List<Exercise> =
        exerciseDao.getAllExercisesList().map { it.toDomain() }

    override suspend fun getExerciseById(id: Long): Exercise? =
        exerciseDao.getExerciseById(id)?.toDomain()

    override fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>> =
        exerciseDao.getExercisesByMuscleGroup(muscleGroup).map { list -> list.map { it.toDomain() } }

    override fun searchExercises(query: String): Flow<List<Exercise>> =
        exerciseDao.searchExercises(query).map { list -> list.map { it.toDomain() } }

    override suspend fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?) {
        exerciseDao.updateExclusionStatus(id, isExcluded, reason)
    }

    // [AI-TASK:TASK-038] Update exercise max weight limit for machine stack
    override suspend fun updateExerciseMaxWeight(id: Long, maxWeight: Double?) {
        exerciseDao.updateExerciseMaxWeight(id, maxWeight)
    }

    override suspend fun insertExercise(exercise: Exercise): Long =
        exerciseDao.insertExercise(exercise.toEntity())

    override suspend fun deleteCustomExercise(id: Long) {
        exerciseDao.deleteCustomExercise(id)
    }
}
// [END:TASK-024]
