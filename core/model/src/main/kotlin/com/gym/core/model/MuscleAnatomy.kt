package com.gym.core.model

// [START:TASK-046] Anatomical muscle graph: antagonists, synergists, and effort fatigue multipliers
object MuscleAnatomy {

    const val PRIMARY_STIMULUS_WEIGHT = 1.0
    const val SECONDARY_STIMULUS_WEIGHT = 0.5
    const val FULL_BODY_STIMULUS_WEIGHT = 0.5

    fun antagonistsOf(group: MuscleGroup): Set<MuscleGroup> = when (group) {
        MuscleGroup.CHEST -> setOf(MuscleGroup.BACK)
        MuscleGroup.BACK -> setOf(MuscleGroup.CHEST)
        MuscleGroup.BICEPS -> setOf(MuscleGroup.TRICEPS)
        MuscleGroup.TRICEPS -> setOf(MuscleGroup.BICEPS)
        MuscleGroup.LEGS_QUADS -> setOf(MuscleGroup.LEGS_HAMSTRINGS)
        MuscleGroup.LEGS_HAMSTRINGS -> setOf(MuscleGroup.LEGS_QUADS)
        else -> emptySet()
    }

    fun defaultSynergistsOf(group: MuscleGroup): Set<MuscleGroup> = when (group) {
        MuscleGroup.CHEST -> setOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS)
        MuscleGroup.BACK -> setOf(MuscleGroup.BICEPS, MuscleGroup.CORE)
        MuscleGroup.SHOULDERS -> setOf(MuscleGroup.TRICEPS)
        MuscleGroup.LEGS_QUADS -> setOf(MuscleGroup.LEGS_HAMSTRINGS, MuscleGroup.CALVES, MuscleGroup.CORE)
        MuscleGroup.LEGS_HAMSTRINGS -> setOf(MuscleGroup.LEGS_QUADS, MuscleGroup.BACK, MuscleGroup.CORE)
        MuscleGroup.FULL_BODY -> setOf(
            MuscleGroup.CHEST,
            MuscleGroup.BACK,
            MuscleGroup.LEGS_QUADS,
            MuscleGroup.LEGS_HAMSTRINGS,
            MuscleGroup.SHOULDERS,
            MuscleGroup.CORE
        )
        else -> emptySet()
    }

    fun effectiveSecondaryMuscles(exercise: Exercise): Set<MuscleGroup> {
        val raw = if (exercise.secondaryMuscleGroups.isNotEmpty()) {
            exercise.secondaryMuscleGroups.toSet()
        } else {
            defaultSynergistsOf(exercise.primaryMuscleGroup)
        }
        return raw - exercise.primaryMuscleGroup
    }

    fun effortFatigueMultiplier(effort: PerceivedEffort?, setType: SetType): Double {
        if (setType == SetType.WARMUP) return 0.0
        if (setType == SetType.FAILURE || effort == PerceivedEffort.FAILURE) return 1.6
        if (setType == SetType.DROP) return 1.4
        return when (effort) {
            PerceivedEffort.HARD -> 1.25
            PerceivedEffort.OPTIMAL -> 1.0
            PerceivedEffort.EASY -> 0.7
            PerceivedEffort.FAILURE -> 1.6
            null -> 1.0
        }
    }
}
// [END:TASK-046]
