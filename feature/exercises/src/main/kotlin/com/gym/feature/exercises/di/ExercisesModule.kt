package com.gym.feature.exercises.di

import com.gym.feature.exercises.ExercisesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val exercisesModule = module {
    // [AI-TASK:TASK-034] Optional TelemetryRepository for catalog search analytics
    viewModel { ExercisesViewModel(get(), getOrNull()) }
}
