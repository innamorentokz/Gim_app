package com.gym.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// [START:TASK-046] Unit tests for MuscleAnatomy graph and effort fatigue multipliers
class MuscleAnatomyTest {

    @Test
    fun testAntagonistPairsAreSymmetric() {
        assertEquals(setOf(MuscleGroup.BACK), MuscleAnatomy.antagonistsOf(MuscleGroup.CHEST))
        assertEquals(setOf(MuscleGroup.CHEST), MuscleAnatomy.antagonistsOf(MuscleGroup.BACK))
        assertEquals(setOf(MuscleGroup.TRICEPS), MuscleAnatomy.antagonistsOf(MuscleGroup.BICEPS))
        assertEquals(setOf(MuscleGroup.BICEPS), MuscleAnatomy.antagonistsOf(MuscleGroup.TRICEPS))
        assertEquals(setOf(MuscleGroup.LEGS_HAMSTRINGS), MuscleAnatomy.antagonistsOf(MuscleGroup.LEGS_QUADS))
        assertEquals(setOf(MuscleGroup.LEGS_QUADS), MuscleAnatomy.antagonistsOf(MuscleGroup.LEGS_HAMSTRINGS))
        assertTrue(MuscleAnatomy.antagonistsOf(MuscleGroup.CALVES).isEmpty())
    }

    @Test
    fun testEffectiveSecondaryMusclesUsesExplicitOrDefaultFallback() {
        val explicit = Exercise(
            id = 1L,
            name = "Жим лёжа",
            primaryMuscleGroup = MuscleGroup.CHEST,
            secondaryMuscleGroups = listOf(MuscleGroup.TRICEPS, MuscleGroup.CHEST),
            equipment = Equipment.BARBELL
        )
        assertEquals(setOf(MuscleGroup.TRICEPS), MuscleAnatomy.effectiveSecondaryMuscles(explicit))

        val customEmpty = Exercise(
            id = 2L,
            name = "Кастомный жим",
            primaryMuscleGroup = MuscleGroup.CHEST,
            secondaryMuscleGroups = emptyList(),
            equipment = Equipment.DUMBBELL
        )
        assertEquals(
            setOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
            MuscleAnatomy.effectiveSecondaryMuscles(customEmpty)
        )
    }

    @Test
    fun testEffortFatigueMultiplierWeights() {
        assertEquals(0.0, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.FAILURE, SetType.WARMUP), 0.001)
        assertEquals(1.6, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.OPTIMAL, SetType.FAILURE), 0.001)
        assertEquals(1.6, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.FAILURE, SetType.NORMAL), 0.001)
        assertEquals(1.4, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.OPTIMAL, SetType.DROP), 0.001)
        assertEquals(1.25, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.HARD, SetType.NORMAL), 0.001)
        assertEquals(1.0, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.OPTIMAL, SetType.NORMAL), 0.001)
        assertEquals(0.7, MuscleAnatomy.effortFatigueMultiplier(PerceivedEffort.EASY, SetType.NORMAL), 0.001)
        assertEquals(1.0, MuscleAnatomy.effortFatigueMultiplier(null, SetType.NORMAL), 0.001)
    }
}
// [END:TASK-046]
