package com.gym.core.model.repository

import com.gym.core.model.BodyMeasurement
import kotlinx.coroutines.flow.Flow

/**
 * [AI-TASK:TASK-042] Контракт репозитория для сохранения и чтения антропометрических замеров тела атлета.
 */
interface BodyMeasurementRepository {
    fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurement>>
    suspend fun getLatestMeasurement(userId: String): BodyMeasurement?
    suspend fun insertMeasurement(measurement: BodyMeasurement): Long
    suspend fun deleteMeasurement(id: Long)
}
