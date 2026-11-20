package com.gym.feature.onboarding.di

import com.gym.feature.onboarding.OnboardingViewModel
import com.gym.feature.onboarding.auth.AuthViewModel
import com.gym.feature.onboarding.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// [START:TASK-024] Koin module for :feature:onboarding
val onboardingModule = module {
    viewModel { OnboardingViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    // [AI-TASK:TASK-034] Optional TelemetryRepository injection for diagnostic exports
    viewModel { SettingsViewModel(get(), get(), getOrNull()) }
}
// [END:TASK-024]
