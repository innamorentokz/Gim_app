package com.gym.core.database.mapper

import com.gym.core.database.dao.TemplateExerciseWithDetails
import com.gym.core.database.dao.WorkoutExerciseWithSets
import com.gym.core.database.dao.WorkoutTemplateWithExercises
import com.gym.core.database.dao.WorkoutWithDetails
import com.gym.core.database.entity.ExerciseEntity
import com.gym.core.database.entity.TemplateExerciseEntity
import com.gym.core.database.entity.WorkoutEntity
import com.gym.core.database.entity.WorkoutExerciseEntity
import com.gym.core.database.entity.WorkoutSetEntity
import com.gym.core.database.entity.WorkoutTemplateEntity
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.TemplateExercise
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutSet
import com.gym.core.model.WorkoutTemplate

fun ExerciseEntity.toDomain(): Exercise {
    val secondary = if (secondaryMuscleGroups.isBlank()) {
        emptyList()
    } else {
        secondaryMuscleGroups.split(",").mapNotNull { name ->
            try {
                MuscleGroup.valueOf(name.trim())
            } catch (e: Exception) {
                null
            }
        }
    }
    return Exercise(
        id = id,
        name = name,
        nameEn = nameEn,
        primaryMuscleGroup = primaryMuscleGroup,
        secondaryMuscleGroups = secondary,
        equipment = equipment,
        isCustom = isCustom,
        defaultRestSeconds = defaultRestSeconds,
        instructions = instructions,
        gifUrl = gifUrl,
        thumbnailUrl = thumbnailUrl,
        isExcluded = isExcluded,
        exclusionReason = exclusionReason,
        // [AI-TASK:TASK-038] Machine stack max weight mapping
        maxWeight = maxWeight
    )
}

fun Exercise.toEntity(): ExerciseEntity {
    return ExerciseEntity(
        id = id,
        name = name,
        nameEn = nameEn,
        primaryMuscleGroup = primaryMuscleGroup,
        secondaryMuscleGroups = secondaryMuscleGroups.joinToString(",") { it.name },
        equipment = equipment,
        isCustom = isCustom,
        defaultRestSeconds = defaultRestSeconds,
        instructions = instructions,
        gifUrl = gifUrl,
        thumbnailUrl = thumbnailUrl,
        isExcluded = isExcluded,
        exclusionReason = exclusionReason,
        // [AI-TASK:TASK-038] Machine stack max weight mapping
        maxWeight = maxWeight
    )
}

fun TemplateExerciseWithDetails.toDomain(): TemplateExercise {
    return TemplateExercise(
        id = templateExercise.id,
        exercise = exercise.toDomain(),
        orderIndex = templateExercise.orderIndex,
        supersetId = templateExercise.supersetId,
        targetSetsCount = templateExercise.targetSetsCount,
        defaultRestSeconds = templateExercise.defaultRestSeconds
    )
}

fun WorkoutTemplateWithExercises.toDomain(): WorkoutTemplate {
    return WorkoutTemplate(
        id = template.id,
        title = template.title,
        description = template.description,
        experienceLevel = template.experienceLevel,
        exercises = exercises.map { it.toDomain() }.sortedBy { it.orderIndex },
        createdAt = template.createdAt,
        lastUsedAt = template.lastUsedAt
    )
}

fun WorkoutSetEntity.toDomain(): WorkoutSet {
    return WorkoutSet(
        id = id,
        setNumber = setNumber,
        setType = setType,
        weight = weight,
        reps = reps,
        rpe = rpe,
        effort = effort,
        isCompleted = isCompleted,
        completedAt = completedAt,
        restTimeSeconds = restTimeSeconds
    )
}

fun WorkoutSet.toEntity(workoutExerciseId: Long): WorkoutSetEntity {
    return WorkoutSetEntity(
        id = id,
        workoutExerciseId = workoutExerciseId,
        setNumber = setNumber,
        setType = setType,
        weight = weight,
        reps = reps,
        rpe = rpe,
        effort = effort,
        isCompleted = isCompleted,
        completedAt = completedAt,
        restTimeSeconds = restTimeSeconds
    )
}

fun WorkoutExerciseWithSets.toDomain(): WorkoutExercise {
    return WorkoutExercise(
        id = workoutExercise.id,
        exercise = exercise.toDomain(),
        orderIndex = workoutExercise.orderIndex,
        supersetId = workoutExercise.supersetId,
        sets = sets.map { it.toDomain() }.sortedBy { it.setNumber },
        notes = workoutExercise.notes
    )
}

fun WorkoutWithDetails.toDomain(): Workout {
    return Workout(
        id = workout.id,
        userId = workout.userId,
        templateId = workout.templateId,
        title = workout.title,
        startTime = workout.startTime,
        endTime = workout.endTime,
        durationSeconds = workout.durationSeconds,
        exercises = exercises.map { it.toDomain() }.sortedBy { it.orderIndex },
        status = workout.status,
        notes = workout.notes
    )
}


fun com.gym.core.database.entity.UserProfileEntity.toDomain(): com.gym.core.model.UserProfile {
    return com.gym.core.model.UserProfile(
        id = id,
        name = name,
        gender = gender,
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        experience = experience,
        primaryGoal = primaryGoal,
        workoutsPerWeek = workoutsPerWeek,
        isCompleted = isCompleted,
        role = role,
        email = email,
        isGuest = isGuest,
        coachInviteCode = coachInviteCode,
        linkedCoachCode = linkedCoachCode,
        // [AI-TASK:TASK-025] Map passwordHash to domain model
        passwordHash = passwordHash,
        createdAt = createdAt
    )
}

fun com.gym.core.model.UserProfile.toEntity(): com.gym.core.database.entity.UserProfileEntity {
    return com.gym.core.database.entity.UserProfileEntity(
        id = id,
        name = name,
        gender = gender,
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        experience = experience,
        primaryGoal = primaryGoal,
        workoutsPerWeek = workoutsPerWeek,
        isCompleted = isCompleted,
        role = role,
        email = email,
        isGuest = isGuest,
        coachInviteCode = coachInviteCode,
        linkedCoachCode = linkedCoachCode,
        // [AI-TASK:TASK-025] Map passwordHash to database entity
        passwordHash = passwordHash,
        createdAt = createdAt
    )
}

fun com.gym.core.database.entity.WorkoutPlanWithDays.toDomain(
    templateTitlesById: Map<Long, String> = emptyMap()
): com.gym.core.model.WorkoutPlan {
    return com.gym.core.model.WorkoutPlan(
        id = plan.id,
        title = plan.title,
        description = plan.description,
        level = plan.level,
        daysPerWeek = plan.daysPerWeek,
        isActive = plan.isActive,
        createdAt = plan.createdAt,
        days = days.map { dayEntity ->
            com.gym.core.model.WorkoutPlanDay(
                id = dayEntity.id,
                planId = dayEntity.planId,
                dayOfWeek = dayEntity.dayOfWeek,
                dayNameRu = dayEntity.dayNameRu,
                templateId = dayEntity.templateId,
                templateTitle = dayEntity.templateId?.let { templateTitlesById[it] },
                isRestDay = dayEntity.isRestDay,
                focusDescription = dayEntity.focusDescription
            )
        }.sortedBy { it.dayOfWeek }
    )
}

// [START:TASK-024] Mappers for CoachClient, SetVideoReview, CoachAssignment, and EquipmentWeightProfile
fun com.gym.core.database.entity.SetVideoReviewEntity.toDomain(): com.gym.core.model.SetVideoReview {
    return com.gym.core.model.SetVideoReview(
        id = id,
        setId = setId,
        localVideoUri = localVideoUri,
        thumbnailUri = thumbnailUri,
        durationSeconds = durationSeconds,
        feedbackComment = feedbackComment,
        coachRating = coachRating,
        coachName = coachName,
        reviewedAt = reviewedAt,
        createdAt = createdAt
    )
}

fun com.gym.core.model.SetVideoReview.toEntity(): com.gym.core.database.entity.SetVideoReviewEntity {
    return com.gym.core.database.entity.SetVideoReviewEntity(
        id = id,
        setId = setId,
        localVideoUri = localVideoUri,
        thumbnailUri = thumbnailUri,
        durationSeconds = durationSeconds,
        feedbackComment = feedbackComment,
        coachRating = coachRating,
        coachName = coachName,
        reviewedAt = reviewedAt,
        createdAt = createdAt
    )
}

fun com.gym.core.database.entity.CoachClientEntity.toDomain(): com.gym.core.model.CoachClient {
    return com.gym.core.model.CoachClient(
        id = id,
        coachId = coachId,
        name = name,
        phone = phone,
        goal = goal,
        notes = notes,
        totalSessions = totalSessions,
        completedSessions = completedSessions,
        assignedProgramTitle = assignedProgramTitle,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun com.gym.core.model.CoachClient.toEntity(): com.gym.core.database.entity.CoachClientEntity {
    return com.gym.core.database.entity.CoachClientEntity(
        id = id,
        coachId = coachId,
        name = name,
        phone = phone,
        goal = goal,
        notes = notes,
        totalSessions = totalSessions,
        completedSessions = completedSessions,
        assignedProgramTitle = assignedProgramTitle,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun com.gym.core.database.entity.CoachAssignmentEntity.toDomain(): com.gym.core.model.CoachAssignment {
    return com.gym.core.model.CoachAssignment(
        id = id,
        coachId = coachId,
        coachName = coachName,
        athleteId = athleteId,
        athleteName = athleteName,
        templateId = templateId,
        targetRpe = targetRpe,
        coachNotes = coachNotes,
        assignedDate = assignedDate,
        isCompleted = isCompleted
    )
}

fun com.gym.core.model.CoachAssignment.toEntity(): com.gym.core.database.entity.CoachAssignmentEntity {
    return com.gym.core.database.entity.CoachAssignmentEntity(
        id = id,
        coachId = coachId,
        coachName = coachName,
        athleteId = athleteId,
        athleteName = athleteName,
        templateId = templateId,
        targetRpe = targetRpe,
        coachNotes = coachNotes,
        assignedDate = assignedDate,
        isCompleted = isCompleted
    )
}

fun com.gym.core.database.entity.EquipmentSettingsEntity.toDomain(): com.gym.core.model.EquipmentWeightProfile {
    return com.gym.core.model.EquipmentWeightProfile(
        equipment = equipment,
        smallWeightThreshold = smallWeightThreshold,
        smallWeightStep = smallWeightStep,
        defaultStep = defaultStep,
        barWeight = barWeight,
        minPlatesPairWeight = minPlatesPairWeight
    )
}

fun com.gym.core.model.EquipmentWeightProfile.toEntity(): com.gym.core.database.entity.EquipmentSettingsEntity {
    return com.gym.core.database.entity.EquipmentSettingsEntity(
        equipment = equipment,
        smallWeightThreshold = smallWeightThreshold,
        smallWeightStep = smallWeightStep,
        defaultStep = defaultStep,
        barWeight = barWeight,
        minPlatesPairWeight = minPlatesPairWeight
    )
}

// [START:TASK-042] Anthropometry body measurement mappers
fun com.gym.core.database.entity.BodyMeasurementEntity.toDomain(): com.gym.core.model.BodyMeasurement {
    return com.gym.core.model.BodyMeasurement(
        id = id,
        userId = userId,
        dateMillis = dateMillis,
        weightKg = weightKg,
        waistCm = waistCm,
        chestCm = chestCm,
        bicepsCm = bicepsCm,
        thighCm = thighCm,
        hipsCm = hipsCm,
        neckCm = neckCm,
        calvesCm = calvesCm,
        notes = notes
    )
}

fun com.gym.core.model.BodyMeasurement.toEntity(): com.gym.core.database.entity.BodyMeasurementEntity {
    return com.gym.core.database.entity.BodyMeasurementEntity(
        id = id,
        userId = userId,
        dateMillis = dateMillis,
        weightKg = weightKg,
        waistCm = waistCm,
        chestCm = chestCm,
        bicepsCm = bicepsCm,
        thighCm = thighCm,
        hipsCm = hipsCm,
        neckCm = neckCm,
        calvesCm = calvesCm,
        notes = notes
    )
}
// [END:TASK-042]
// [END:TASK-024]
