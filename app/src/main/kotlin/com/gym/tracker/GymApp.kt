package com.gym.tracker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.gym.core.data.di.dataModule
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.telemetry.TelemetryRecord
import com.gym.feature.analytics.di.analyticsModule
import com.gym.feature.coach.di.coachModule
import com.gym.feature.exercises.di.exercisesModule
import com.gym.feature.onboarding.di.onboardingModule
import com.gym.feature.templates.di.templatesModule
import com.gym.feature.workout.di.workoutModule
import com.gym.tracker.reminder.WorkoutReminderWorker
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

// [START:TASK-024] App-level Koin wiring across all 11 modular boundaries
val appModule = module {
    // [AI-TASK:TASK-034] Optional TelemetryRepository injection for navigation tracking
    viewModel { MainViewModel(get(), getOrNull()) }
}

class GymApp : Application(), KoinComponent {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@GymApp)
            modules(
                dataModule,
                appModule,
                onboardingModule,
                templatesModule,
                exercisesModule,
                workoutModule,
                analyticsModule,
                coachModule
            )
        }

        setupUncaughtExceptionHandler()
        scheduleWorkoutReminders()
    }

    private fun setupUncaughtExceptionHandler() {
        // [AI-TASK:TASK-034] Intercept unhandled crashes to record them in offline telemetry
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val telemetryRepository: TelemetryRepository? = try { get() } catch (_: Exception) { null }
                telemetryRepository?.recordEvent(
                    TelemetryRecord.crash(throwable, screen = "UncaughtGlobal")
                )
                Thread.sleep(150)
            } catch (_: Exception) {
                // Fail silently in crash hook
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun scheduleWorkoutReminders() {
        val reminderRequest = PeriodicWorkRequestBuilder<WorkoutReminderWorker>(
            24, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WorkoutReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }
}
// [END:TASK-024]
