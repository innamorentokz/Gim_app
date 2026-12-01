package com.gym.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [AI-TASK:TASK-042] Unit tests for AnthropometryCalculator (US Navy formula, WHR, LBM, deltas).
 */
class AnthropometryCalculatorTest {

    @Test
    fun testMaleBodyFatPercentageCalculation() {
        // Typical athletic male: Waist 82cm, Neck 39cm, Height 180cm
        // waist - neck = 43cm
        val bf = AnthropometryCalculator.calculateBodyFatPercentage(
            waistCm = 82.0,
            neckCm = 39.0,
            heightCm = 180.0,
            isFemale = false
        )

        assertNotNull(bf)
        // Expected Navy body fat ~14.0% - 15.5%
        assertTrue("Expected body fat between 12% and 17%, got $bf", bf!! in 12.0..17.0)
    }

    @Test
    fun testFemaleBodyFatPercentageCalculation() {
        // Female: Waist 70cm, Hips 98cm, Neck 33cm, Height 168cm
        val bf = AnthropometryCalculator.calculateBodyFatPercentage(
            waistCm = 70.0,
            neckCm = 33.0,
            heightCm = 168.0,
            hipsCm = 98.0,
            isFemale = true
        )

        assertNotNull(bf)
        assertTrue("Expected female body fat between 20% and 26%, got $bf", bf!! in 20.0..26.0)
    }

    @Test
    fun testInvalidInputsReturnNull() {
        assertNull(AnthropometryCalculator.calculateBodyFatPercentage(null, 39.0, 180.0))
        assertNull(AnthropometryCalculator.calculateBodyFatPercentage(82.0, null, 180.0))
        assertNull(AnthropometryCalculator.calculateBodyFatPercentage(82.0, 39.0, null))
        assertNull(AnthropometryCalculator.calculateBodyFatPercentage(30.0, 40.0, 180.0)) // Waist < Neck
    }

    @Test
    fun testLeanBodyMassCalculation() {
        // 80kg at 15% body fat -> 80 * 0.85 = 68.0 kg LBM
        val lbm = AnthropometryCalculator.calculateLeanBodyMass(80.0, 15.0)
        assertEquals(68.0, lbm!!, 0.01)
    }

    @Test
    fun testWaistToHipRatio() {
        // 82cm waist, 100cm hips -> 0.82
        val whr = AnthropometryCalculator.calculateWaistToHipRatio(82.0, 100.0)
        assertEquals(0.82, whr!!, 0.01)
    }

    @Test
    fun testMeasurementDeltas() {
        val prev = BodyMeasurement(
            weightKg = 85.0,
            waistCm = 86.0,
            bicepsCm = 38.0,
            chestCm = 105.0
        )
        val curr = BodyMeasurement(
            weightKg = 84.2,
            waistCm = 84.0,
            bicepsCm = 39.0,
            chestCm = 106.5
        )

        val deltas = AnthropometryCalculator.calculateDeltas(curr, prev)

        assertEquals(-0.8, deltas.weightDeltaKg!!, 0.01)
        assertEquals(-2.0, deltas.waistDeltaCm!!, 0.01)
        assertEquals(1.0, deltas.bicepsDeltaCm!!, 0.01)
        assertEquals(1.5, deltas.chestDeltaCm!!, 0.01)
    }
}
