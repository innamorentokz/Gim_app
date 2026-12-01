package com.gym.core.data.repository

import com.gym.core.database.dao.BodyMeasurementDao
import com.gym.core.database.mapper.toDomain
import com.gym.core.database.mapper.toEntity
import com.gym.core.model.BodyMeasurement
import com.gym.core.model.repository.BodyMeasurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [AI-TASK:TASK-042] Оффлайн-реализация репозитория антропометрии атлета через Room.
 */
class OfflineFirstBodyMeasurementRepository(
    private val dao: BodyMeasurementDao
) : BodyMeasurementRepository {

    override fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurement>> {
        return dao.getAllMeasurementsFlow(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getLatestMeasurement(userId: String): BodyMeasurement? {
        return dao.getLatestMeasurement(userId)?.toDomain()
    }

    override suspend fun insertMeasurement(measurement: BodyMeasurement): Long {
        return dao.insertMeasurement(measurement.toEntity())
    }

    override suspend fun deleteMeasurement(id: Long) {
        dao.deleteMeasurement(id)
    }
}
