package com.gym.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gym.core.database.entity.BodyMeasurementEntity
import kotlinx.coroutines.flow.Flow

/**
 * [AI-TASK:TASK-042] Room DAO для антропометрических замеров тела атлета.
 */
@Dao
interface BodyMeasurementDao {

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY dateMillis DESC")
    fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY dateMillis DESC LIMIT 1")
    suspend fun getLatestMeasurement(userId: String): BodyMeasurementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(entity: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: Long)
}
