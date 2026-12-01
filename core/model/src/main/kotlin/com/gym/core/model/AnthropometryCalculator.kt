package com.gym.core.model

import kotlin.math.log10
import kotlin.math.roundToInt

data class BodyMeasurementDeltas(
    val weightDeltaKg: Double? = null,
    val waistDeltaCm: Double? = null,
    val chestDeltaCm: Double? = null,
    val bicepsDeltaCm: Double? = null,
    val thighDeltaCm: Double? = null,
    val hipsDeltaCm: Double? = null,
    val neckDeltaCm: Double? = null,
    val calvesDeltaCm: Double? = null
)

/**
 * [AI-TASK:TASK-042] Научно обоснованный калькулятор антропометрии и рекомпозиции тела атлета.
 */
object AnthropometryCalculator {

    /**
     * Расчет процента подкожного жира по формуле ВМС США (US Navy Body Fat Formula).
     * Точность метода сопоставима с гидростатическим взвешиванием и калипером.
     */
    fun calculateBodyFatPercentage(
        waistCm: Double?,
        neckCm: Double?,
        heightCm: Double?,
        hipsCm: Double? = null,
        isFemale: Boolean = false
    ): Double? {
        if (waistCm == null || neckCm == null || heightCm == null) return null
        if (waistCm <= 0 || neckCm <= 0 || heightCm <= 0) return null

        return if (!isFemale) {
            val diff = waistCm - neckCm
            if (diff <= 0) return null
            val denominator = 1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(heightCm)
            if (denominator <= 0) return null
            val rawBf = (495.0 / denominator) - 450.0
            val clamped = rawBf.coerceIn(3.0, 60.0)
            (clamped * 10.0).roundToInt() / 10.0
        } else {
            val hips = hipsCm ?: return null
            val sum = waistCm + hips - neckCm
            if (sum <= 0) return null
            val denominator = 1.29579 - 0.35004 * log10(sum) + 0.22100 * log10(heightCm)
            if (denominator <= 0) return null
            val rawBf = (495.0 / denominator) - 450.0
            val clamped = rawBf.coerceIn(8.0, 65.0)
            (clamped * 10.0).roundToInt() / 10.0
        }
    }

    /**
     * Расчет сухой мышечной массы тела (Lean Body Mass, LBM) в кг.
     */
    fun calculateLeanBodyMass(weightKg: Double?, bodyFatPercentage: Double?): Double? {
        if (weightKg == null || bodyFatPercentage == null || weightKg <= 0 || bodyFatPercentage <= 0) return null
        val lbm = weightKg * (1.0 - (bodyFatPercentage / 100.0))
        return (lbm * 10.0).roundToInt() / 10.0
    }

    /**
     * Расчет соотношения талии к бедрам (Waist-to-Hip Ratio, WHR).
     */
    fun calculateWaistToHipRatio(waistCm: Double?, hipsCm: Double?): Double? {
        if (waistCm == null || hipsCm == null || waistCm <= 0 || hipsCm <= 0) return null
        val whr = waistCm / hipsCm
        return (whr * 100.0).roundToInt() / 100.0
    }

    /**
     * Вычисляет дельту изменений между текущим и предыдущим замером.
     */
    fun calculateDeltas(current: BodyMeasurement, previous: BodyMeasurement): BodyMeasurementDeltas {
        fun diff(curr: Double?, prev: Double?): Double? {
            if (curr == null || prev == null) return null
            return ((curr - prev) * 10.0).roundToInt() / 10.0
        }

        return BodyMeasurementDeltas(
            weightDeltaKg = diff(current.weightKg, previous.weightKg),
            waistDeltaCm = diff(current.waistCm, previous.waistCm),
            chestDeltaCm = diff(current.chestCm, previous.chestCm),
            bicepsDeltaCm = diff(current.bicepsCm, previous.bicepsCm),
            thighDeltaCm = diff(current.thighCm, previous.thighCm),
            hipsDeltaCm = diff(current.hipsCm, previous.hipsCm),
            neckDeltaCm = diff(current.neckCm, previous.neckCm),
            calvesDeltaCm = diff(current.calvesCm, previous.calvesCm)
        )
    }
}
