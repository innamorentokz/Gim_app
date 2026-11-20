package com.gym.core.model.repository

import com.gym.core.model.TemplateExercise
import com.gym.core.model.WorkoutPlan
import com.gym.core.model.WorkoutTemplate
import kotlinx.coroutines.flow.Flow

// [START:TASK-024] Clean domain repository contract for templates and weekly workout plans
interface TemplateRepository {
    fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>>
    suspend fun getTemplateWithExercises(templateId: Long): WorkoutTemplate?
    suspend fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long
    suspend fun deleteTemplate(id: Long)
    suspend fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int = 1): Int

    fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?>
    fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>>
    suspend fun setActivePlan(planId: Long)
}
// [END:TASK-024]
