package com.gym.feature.analytics.di

import com.gym.feature.analytics.AnalyticsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// [START:TASK-024] Koin module for :feature:analytics
val analyticsModule = module {
    // [AI-TASK:TASK-025] Provide UserProfileRepository to AnalyticsViewModel
    viewModel { AnalyticsViewModel(get(), get(), get(), get()) }
}
// [END:TASK-024]
