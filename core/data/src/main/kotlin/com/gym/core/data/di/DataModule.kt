package com.gym.core.data.di

import com.gym.core.data.repository.OfflineFirstBackupRepository
import com.gym.core.data.repository.OfflineFirstBodyMeasurementRepository
import com.gym.core.data.repository.OfflineFirstCoachRepository
import com.gym.core.data.repository.OfflineFirstExerciseRepository
import com.gym.core.data.repository.OfflineFirstTelemetryRepository
import com.gym.core.data.repository.OfflineFirstTemplateRepository
import com.gym.core.data.repository.OfflineFirstUserProfileRepository
import com.gym.core.data.repository.OfflineFirstWorkoutRepository
import com.gym.core.database.di.databaseModule
import com.gym.core.model.repository.BackupRepository
import com.gym.core.model.repository.BodyMeasurementRepository
import com.gym.core.model.repository.CoachRepository
import com.gym.core.model.repository.ExerciseRepository
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.repository.TemplateRepository
import com.gym.core.model.repository.UserProfileRepository
import com.gym.core.model.repository.WorkoutRepository
import org.koin.dsl.module

// [START:TASK-024] Central Data Layer Koin module binding all clean repository interfaces
val dataModule = module {
    includes(databaseModule)

    single<ExerciseRepository> { OfflineFirstExerciseRepository(get()) }
    single<TemplateRepository> { OfflineFirstTemplateRepository(get(), get()) }
    single<WorkoutRepository> { OfflineFirstWorkoutRepository(get()) }
    single<UserProfileRepository> { OfflineFirstUserProfileRepository(get(), get()) }
    single<CoachRepository> { OfflineFirstCoachRepository(get(), get()) }
    single<BackupRepository> { OfflineFirstBackupRepository(get()) }
    // [AI-TASK:TASK-034] Offline-first test telemetry repository
    single<TelemetryRepository> { OfflineFirstTelemetryRepository(get()) }
    // [AI-TASK:TASK-042] Offline-first body measurements repository
    single<BodyMeasurementRepository> { OfflineFirstBodyMeasurementRepository(get()) }
}
// [END:TASK-024]
