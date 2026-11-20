package com.gym.core.model.repository

import com.gym.core.model.telemetry.TelemetryRecord

// [START:TASK-034] Clean repository contract for logging, exporting, and managing offline test telemetry
interface TelemetryRepository {
    fun recordEvent(event: TelemetryRecord)
    suspend fun exportTelemetryJsonl(): String
    suspend fun clearTelemetryLogs()
    suspend fun getTelemetryEventCount(): Int
    fun getSessionId(): String
}
// [END:TASK-034]
