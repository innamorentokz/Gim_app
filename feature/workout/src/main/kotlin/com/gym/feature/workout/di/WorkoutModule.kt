package com.gym.feature.workout.di

import com.gym.core.model.repository.RestTimerController
import com.gym.feature.workout.WorkoutViewModel
import com.gym.feature.workout.service.AndroidRestTimerController
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// [START:TASK-024] Clean Koin module for :feature:workout binding RestTimerController and WorkoutViewModel
val workoutModule = module {
    single<RestTimerController> { AndroidRestTimerController(androidContext()) }
    viewModel {
        WorkoutViewModel(
            workoutRepository = get(),
            templateRepository = get(),
            coachRepository = get(),
            userProfileRepository = getOrNull(),
            exerciseRepository = getOrNull(),
            backupRepository = getOrNull(),
            restTimerController = getOrNull(),
            telemetryRepository = getOrNull()
        )
    }
}
// [END:TASK-024]
