package com.gym.core.model.repository

import com.gym.core.model.BackupImportSummary

// [START:TASK-024] Clean domain repository contract for JSON/CSV backup and restore
interface BackupRepository {
    suspend fun exportBackupJson(): String
    suspend fun exportWorkoutsCsv(): String
    suspend fun importBackupJson(jsonString: String): Result<BackupImportSummary>
}
// [END:TASK-024]
