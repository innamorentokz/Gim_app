package com.gym.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// [START:TASK-038] Unit tests for WarmupCalculator pyramid generation
class WarmupCalculatorTest {

    @Test
    fun testZeroOrNegativeWeightYieldsNoWarmup() {
        val sets = WarmupCalculator.calculateWarmupSets(0.0, Equipment.BARBELL)
        assertTrue(sets.isEmpty())

        val negSets = WarmupCalculator.calculateWarmupSets(-10.0, Equipment.BARBELL)
        assertTrue(negSets.isEmpty())
    }

    @Test
    fun testBarbellWarmupPyramid100Kg() {
        val targetWeight = 100.0
        val sets = WarmupCalculator.calculateWarmupSets(targetWeight, Equipment.BARBELL)

        // Должно быть 3 разминочных подхода (20 кг гриф, 55 кг, 77.5 кг)
        assertEquals(3, sets.size)

        assertTrue(sets.all { it.setType == SetType.WARMUP })
        assertTrue(sets.all { !it.isCompleted })

        // 1 подход: пустой гриф 20 кг x 10 повт
        assertEquals(20.0, sets[0].weight, 0.01)
        assertEquals(10, sets[0].reps)

        // 2 подход: ~55% -> 55.0 кг x 5 повт
        assertEquals(55.0, sets[1].weight, 0.01)
        assertEquals(5, sets[1].reps)

        // 3 подход: ~77% -> 77.5 кг x 3 повт
        assertEquals(77.5, sets[2].weight, 0.01)
        assertEquals(3, sets[2].reps)

        // Проверка возрастания весов и строго меньше целевого
        assertTrue(sets[0].weight < sets[1].weight)
        assertTrue(sets[1].weight < sets[2].weight)
        assertTrue(sets[2].weight < targetWeight)
    }

    @Test
    fun testBarbellWarmupHeavy140KgHasPapSingle() {
        val targetWeight = 140.0
        val sets = WarmupCalculator.calculateWarmupSets(targetWeight, Equipment.BARBELL)

        // При весе >= 110 кг добавляется 4-я ступень потенциации ЦНС на 1 повтор (~90%)
        assertEquals(4, sets.size)
        assertEquals(20.0, sets[0].weight, 0.01)
        assertEquals(10, sets[0].reps)

        val lastSet = sets.last()
        assertEquals(1, lastSet.reps)
        assertTrue(lastSet.weight >= 125.0 && lastSet.weight < targetWeight)
    }

    @Test
    fun testBarbellWarmupWhenTargetIsBarWeight() {
        val sets = WarmupCalculator.calculateWarmupSets(20.0, Equipment.BARBELL)
        assertEquals(1, sets.size)
        assertEquals(20.0, sets[0].weight, 0.01)
        assertEquals(10, sets[0].reps)
    }

    @Test
    fun testDumbbellWarmup24Kg() {
        val sets = WarmupCalculator.calculateWarmupSets(24.0, Equipment.DUMBBELL)
        // 2 подхода: ~12 кг x 8 повт, ~18 кг x 4 повт
        assertEquals(2, sets.size)
        assertEquals(12.0, sets[0].weight, 0.01)
        assertEquals(8, sets[0].reps)
        assertEquals(18.0, sets[1].weight, 0.01)
        assertEquals(4, sets[1].reps)
    }

    @Test
    fun testCableMachineWarmup100Kg() {
        val sets = WarmupCalculator.calculateWarmupSets(100.0, Equipment.CABLE)
        assertEquals(2, sets.size)
        assertEquals(50.0, sets[0].weight, 0.01)
        assertEquals(10, sets[0].reps)
        assertEquals(75.0, sets[1].weight, 0.01)
        assertEquals(5, sets[1].reps)
    }

    @Test
    fun testWeightedBodyweightWarmupUsesZeroWeight() {
        val sets = WarmupCalculator.calculateWarmupSets(20.0, Equipment.WEIGHTED_BODYWEIGHT)
        assertEquals(1, sets.size)
        assertEquals(0.0, sets[0].weight, 0.01)
        assertEquals(8, sets[0].reps)
    }

    // [START:TASK-046] Adaptive warmup pyramid modes
    @Test
    fun testAdaptiveWarmupPreWarmedTargetProducesSingleFeederSet() {
        val context = SessionMuscleContext(
            targetMuscle = MuscleGroup.CHEST,
            completedPrimarySetsToday = 3,
            completedSynergistSetsToday = 3.0,
            completedAntagonistSetsToday = 0,
            completedWarmupSetsToday = 2,
            isTargetWarmedUp = true,
            isJointWarmedByAntagonist = false,
            antagonistMuscleNamesRu = emptyList(),
            readiness = null
        )
        val plan = WarmupCalculator.calculateAdaptiveWarmupPlan(
            targetWeight = 100.0,
            equipment = Equipment.BARBELL,
            sessionContext = context
        )
        assertEquals(WarmupMode.PRE_WARMED_TARGET, plan.mode)
        assertEquals(1, plan.sets.size)
        assertEquals(72.5, plan.sets[0].weight, 0.01)
        assertEquals(3, plan.sets[0].reps)
        assertEquals(SetType.WARMUP, plan.sets[0].setType)
    }

    @Test
    fun testAdaptiveWarmupAntagonistPrimedSkipsEmptyBarAndUsesConciseRamp() {
        val context = SessionMuscleContext(
            targetMuscle = MuscleGroup.CHEST,
            completedPrimarySetsToday = 0,
            completedSynergistSetsToday = 0.0,
            completedAntagonistSetsToday = 3,
            completedWarmupSetsToday = 1,
            isTargetWarmedUp = false,
            isJointWarmedByAntagonist = true,
            antagonistMuscleNamesRu = listOf("Спина"),
            readiness = null
        )
        val plan = WarmupCalculator.calculateAdaptiveWarmupPlan(
            targetWeight = 100.0,
            equipment = Equipment.BARBELL,
            sessionContext = context
        )
        assertEquals(WarmupMode.ANTAGONIST_PRIMED, plan.mode)
        assertEquals(2, plan.sets.size)
        assertEquals(60.0, plan.sets[0].weight, 0.01)
        assertEquals(5, plan.sets[0].reps)
        assertEquals(80.0, plan.sets[1].weight, 0.01)
        assertEquals(2, plan.sets[1].reps)
    }
    // [END:TASK-046]
}
// [END:TASK-038]
