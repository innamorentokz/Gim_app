package com.gym.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// [START:TASK-025] Incremental Room database migrations preserving user workout history
object GymDatabaseMigrations {
    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE user_profiles ADD COLUMN passwordHash TEXT")
        }
    }

    // [START:TASK-028] Migration 9->10 adding composite indices for workouts, sets, and coach relations
    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workouts_userId_status_startTime` ON `workouts` (`userId`, `status`, `startTime`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_isCompleted_completedAt` ON `workout_sets` (`isCompleted`, `completedAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_assignments_coachId` ON `coach_assignments` (`coachId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_assignments_athleteId` ON `coach_assignments` (`athleteId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_assignments_templateId` ON `coach_assignments` (`templateId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_clients_coachId` ON `coach_clients` (`coachId`)")
        }
    }
    // [END:TASK-028]

    // [START:TASK-038] Migration 10->11 adding maxWeight column to exercises table
    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE exercises ADD COLUMN maxWeight REAL DEFAULT NULL")
        }
    }
    // [END:TASK-038]

    // [START:TASK-042] Migration 11->12 adding body_measurements table for athlete anthropometry
    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `body_measurements` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `dateMillis` INTEGER NOT NULL,
                    `weightKg` REAL,
                    `waistCm` REAL,
                    `chestCm` REAL,
                    `bicepsCm` REAL,
                    `thighCm` REAL,
                    `hipsCm` REAL,
                    `neckCm` REAL,
                    `calvesCm` REAL,
                    `notes` TEXT
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_body_measurements_userId_dateMillis` ON `body_measurements` (`userId`, `dateMillis`)")
        }
    }
    // [END:TASK-042]

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
}
// [END:TASK-025]
