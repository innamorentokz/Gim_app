package com.gym.feature.analytics.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.analytics.AnalyticsIntent
import com.gym.feature.analytics.AnalyticsViewModel
import com.gym.feature.analytics.ui.components.BodyMeasurementsSection
import com.gym.feature.analytics.ui.components.CompoundHallOfFameSection
import com.gym.feature.analytics.ui.components.KpiSummaryCards
import com.gym.feature.analytics.ui.components.LogMeasurementDialog
import com.gym.feature.analytics.ui.components.MuscleGroupBalanceCard
import com.gym.feature.analytics.ui.components.MuscleVolumeBreakdownCard
import com.gym.feature.analytics.ui.components.OneRepMaxInteractiveCanvasSection
import com.gym.feature.analytics.ui.components.TimeRangeSelector
import com.gym.feature.analytics.ui.components.WeeklyVolumeCanvasCard

// [START:TASK-024] Decomposed AnalyticsScreen (<130 lines) delegating charts and cards to components/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Аналитика и прогресс",
                            fontWeight = FontWeight.Bold,
                            color = GymTextPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Динамика 1ПМ, объем и баланс мышц",
                            color = GymTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = GymTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymDarkBackground
                )
            )
        },
        containerColor = GymDarkBackground,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TimeRangeSelector(
                    selectedRange = state.selectedTimeRange,
                    onSelectRange = { viewModel.handleIntent(AnalyticsIntent.SelectTimeRange(it)) }
                )
            }

            item {
                KpiSummaryCards(
                    totalVolumeKg = state.totalVolumeKg,
                    totalWorkouts = state.totalWorkoutsCount,
                    totalSets = state.totalCompletedSets
                )
            }

            // [AI-TASK:TASK-042] Athlete body anthropometry and recomposition section
            item {
                BodyMeasurementsSection(
                    measurements = state.bodyMeasurements,
                    latestMeasurement = state.latestMeasurement,
                    deltas = state.measurementDeltas,
                    bodyFatPercentage = state.bodyFatPercentage,
                    leanBodyMassKg = state.leanBodyMassKg,
                    waistToHipRatio = state.waistToHipRatio,
                    onOpenLogDialog = { viewModel.openLogMeasurementDialog() },
                    onDeleteMeasurement = { viewModel.deleteMeasurement(it) }
                )
            }

            item {
                OneRepMaxInteractiveCanvasSection(
                    availableExercises = state.availableExercises,
                    quickChips = state.quickCompoundChips,
                    selectedExerciseId = state.selectedExerciseId,
                    summary = state.selectedExercisePr,
                    onSelectExercise = { viewModel.handleIntent(AnalyticsIntent.SelectExercise(it)) }
                )
            }

            item {
                WeeklyVolumeCanvasCard(
                    weeklyVolumeHistory = state.weeklyVolumeHistory
                )
            }

            item {
                state.muscleBalance?.let { balance ->
                    MuscleGroupBalanceCard(
                        balance = balance,
                        balanceActionMessage = state.balanceActionMessage,
                        onAutoBalanceClick = { viewModel.handleIntent(AnalyticsIntent.AutoBalanceLaggingMuscles(it)) },
                        onDismissMessage = { viewModel.handleIntent(AnalyticsIntent.DismissBalanceMessage) }
                    )
                }
            }

            item {
                MuscleVolumeBreakdownCard(breakdown = state.muscleBreakdown)
            }

            item {
                CompoundHallOfFameSection(
                    trophies = state.compoundTrophies
                )
            }
        }
    }

    // [AI-TASK:TASK-042] Log measurement dialog
    if (state.isLogMeasurementDialogOpen) {
        LogMeasurementDialog(
            latestMeasurement = state.latestMeasurement,
            onDismiss = { viewModel.closeLogMeasurementDialog() },
            onSave = { measurement -> viewModel.saveMeasurement(measurement) }
        )
    }
}
// [END:TASK-024]
