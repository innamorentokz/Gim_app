package com.gym.core.data.repository

import com.gym.core.database.dao.TemplateDao
import com.gym.core.database.dao.WorkoutPlanDao
import com.gym.core.database.entity.TemplateExerciseEntity
import com.gym.core.database.entity.WorkoutTemplateEntity
import com.gym.core.database.mapper.toDomain
import com.gym.core.model.Exercise
import com.gym.core.model.TemplateExercise
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutTemplate
import com.gym.core.model.repository.TemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// [START:TASK-024] Offline-first TemplateRepository implementation isolating TemplateDao and WorkoutPlanDao
class OfflineFirstTemplateRepository(
    private val templateDao: TemplateDao,
    private val workoutPlanDao: WorkoutPlanDao
) : TemplateRepository {

    override fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>> =
        templateDao.getAllTemplatesWithExercises().map { list -> list.map { it.toDomain() } }

    override suspend fun getTemplateWithExercises(templateId: Long): WorkoutTemplate? =
        templateDao.getTemplateWithExercises(templateId)?.toDomain()

    // [START:TASK-044] Direct exercise replacement and full workout structure sync to template
    override suspend fun replaceExerciseInTemplate(
        templateId: Long,
        oldExerciseId: Long,
        newExercise: Exercise
    ) {
        templateDao.replaceExerciseInTemplate(
            templateId = templateId,
            oldExerciseId = oldExerciseId,
            newExerciseId = newExercise.id
        )
    }

    override suspend fun syncWorkoutStructureToTemplate(
        templateId: Long,
        workoutExercises: List<WorkoutExercise>
    ) {
        val existingTemplate = getTemplateWithExercises(templateId) ?: return
        val newExercises = workoutExercises.mapIndexed { index, we ->
            val targetSets = we.sets.filter { it.setType != com.gym.core.model.SetType.WARMUP }.size.coerceAtLeast(1)
            TemplateExercise(
                id = 0L,
                exercise = we.exercise,
                orderIndex = index,
                supersetId = we.supersetId,
                targetSetsCount = targetSets,
                defaultRestSeconds = we.exercise.defaultRestSeconds
            )
        }
        saveTemplateWithExercises(existingTemplate, newExercises)
    }
    // [END:TASK-044]

    override suspend fun saveTemplateWithExercises(
        template: WorkoutTemplate,
        exercises: List<TemplateExercise>
    ): Long {
        val templateEntity = WorkoutTemplateEntity(
            id = template.id,
            title = template.title,
            description = template.description,
            experienceLevel = template.experienceLevel,
            createdAt = template.createdAt,
            lastUsedAt = template.lastUsedAt
        )
        val exerciseEntities = exercises.mapIndexed { index, ex ->
            TemplateExerciseEntity(
                id = ex.id,
                templateId = template.id,
                exerciseId = ex.exercise.id,
                orderIndex = index,
                supersetId = ex.supersetId,
                targetSetsCount = ex.targetSetsCount,
                defaultRestSeconds = ex.defaultRestSeconds
            )
        }
        return templateDao.saveTemplateWithExercises(templateEntity, exerciseEntities)
    }

    override suspend fun deleteTemplate(id: Long) {
        templateDao.deleteTemplate(id)
    }

    override suspend fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int =
        templateDao.incrementSetsForExercises(exerciseIds, delta)

    override fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?> = combine(
        workoutPlanDao.getActivePlanWithDaysFlow(),
        templateDao.getAllTemplatesWithExercises()
    ) { activePlan, templates ->
        val titlesById = templates.associate { it.template.id to it.template.title }
        activePlan?.toDomain(titlesById)
    }

    override fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>> = combine(
        workoutPlanDao.getAllPlansWithDaysFlow(),
        templateDao.getAllTemplatesWithExercises()
    ) { plans, templates ->
        val titlesById = templates.associate { it.template.id to it.template.title }
        plans.map { it.toDomain(titlesById) }
    }

    override suspend fun setActivePlan(planId: Long) {
        workoutPlanDao.setActivePlan(planId)
    }
}
// [END:TASK-024]
