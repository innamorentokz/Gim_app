package com.gym.feature.templates.di

import com.gym.feature.templates.TemplatesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// [START:TASK-024] Focused Koin module for :feature:templates
val templatesModule = module {
    viewModel { TemplatesViewModel(get()) }
}
// [END:TASK-024]
