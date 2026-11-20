package com.gym.feature.coach.di

import com.gym.feature.coach.CoachViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// [START:TASK-024] Koin module for :feature:coach
val coachModule = module {
    viewModel { CoachViewModel(get(), get()) }
}
// [END:TASK-024]
