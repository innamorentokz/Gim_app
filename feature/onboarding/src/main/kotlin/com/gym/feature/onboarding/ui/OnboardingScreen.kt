package com.gym.feature.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.feature.onboarding.OnboardingIntent
import com.gym.feature.onboarding.OnboardingViewModel
import com.gym.feature.onboarding.TOTAL_STEPS
import com.gym.feature.onboarding.ui.components.AnthropometryStep
import com.gym.feature.onboarding.ui.components.OnboardingBottomBar
import com.gym.feature.onboarding.ui.components.PersonalInfoStep
import com.gym.feature.onboarding.ui.components.StepIndicator
import com.gym.feature.onboarding.ui.components.TrainingProfileStep

// [START:TASK-024] Decomposed OnboardingScreen (<110 lines) delegating steps to isolated components
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) {
            onOnboardingComplete()
        }
    }

    Scaffold(
        containerColor = GymDarkBackground,
        bottomBar = {
            OnboardingBottomBar(
                currentStep = state.currentStep,
                totalSteps = TOTAL_STEPS,
                canProceed = state.currentStep != 0 || state.name.isNotBlank(),
                isSaving = state.isSaving,
                onPreviousClick = { viewModel.handleIntent(OnboardingIntent.PreviousStep) },
                onNextClick = { viewModel.handleIntent(OnboardingIntent.NextStep) },
                onCompleteClick = { viewModel.handleIntent(OnboardingIntent.CompleteOnboarding) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            StepIndicator(
                currentStep = state.currentStep,
                totalSteps = TOTAL_STEPS
            )

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = state.currentStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step_transition",
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    0 -> PersonalInfoStep(
                        name = state.name,
                        gender = state.gender,
                        age = state.age,
                        role = state.role,
                        onNameChange = { viewModel.handleIntent(OnboardingIntent.SetName(it)) },
                        onGenderChange = { viewModel.handleIntent(OnboardingIntent.SetGender(it)) },
                        onAgeChange = { viewModel.handleIntent(OnboardingIntent.SetAge(it)) },
                        onRoleChange = { viewModel.handleIntent(OnboardingIntent.SetRole(it)) }
                    )
                    1 -> AnthropometryStep(
                        heightCm = state.heightCm,
                        weightKg = state.weightKg,
                        bmi = state.bmi,
                        onHeightChange = { viewModel.handleIntent(OnboardingIntent.SetHeight(it)) },
                        onWeightChange = { viewModel.handleIntent(OnboardingIntent.SetWeight(it)) }
                    )
                    2 -> TrainingProfileStep(
                        experience = state.experience,
                        goal = state.primaryGoal,
                        workoutsPerWeek = state.workoutsPerWeek,
                        recommendedProgram = state.recommendedProgram,
                        role = state.role,
                        coachInviteCode = state.coachInviteCode,
                        linkedCoachCode = state.linkedCoachCode,
                        onExperienceChange = { viewModel.handleIntent(OnboardingIntent.SetExperience(it)) },
                        onGoalChange = { viewModel.handleIntent(OnboardingIntent.SetGoal(it)) },
                        onWorkoutsChange = { viewModel.handleIntent(OnboardingIntent.SetWorkoutsPerWeek(it)) },
                        onLinkedCoachCodeChange = { viewModel.handleIntent(OnboardingIntent.SetLinkedCoachCode(it)) }
                    )
                }
            }
        }
    }
}
// [END:TASK-024]
