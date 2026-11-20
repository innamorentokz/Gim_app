package com.gym.core.data.repository

import com.gym.core.database.backup.BackupManager
import com.gym.core.model.BackupImportSummary
import com.gym.core.model.repository.BackupRepository

// [START:TASK-024] Offline-first BackupRepository implementation wrapping BackupManager
class OfflineFirstBackupRepository(
    private val backupManager: BackupManager
) : BackupRepository {

    override suspend fun exportBackupJson(): String =
        backupManager.exportBackupJson()

    override suspend fun exportWorkoutsCsv(): String =
        backupManager.exportWorkoutsCsv()

    override suspend fun importBackupJson(jsonString: String): Result<BackupImportSummary> =
        backupManager.importBackupJson(jsonString).map { summary ->
            BackupImportSummary(
                templatesRestored = summary.templatesRestored,
                workoutsRestored = summary.workoutsRestored,
                profileRestored = summary.profileRestored
            )
        }
}
// [END:TASK-024]
