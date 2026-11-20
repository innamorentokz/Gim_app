package com.gym.feature.coach.ui

import com.gym.core.ui.icon.GymIcons
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.coach.CoachIntent
import com.gym.feature.coach.CoachViewModel
import com.gym.feature.coach.ui.components.AddClientDialog
import com.gym.feature.coach.ui.components.AthleteCoachPortalTab
import com.gym.feature.coach.ui.components.CoachClientsCrmTab
import com.gym.feature.coach.ui.components.CoachVideoReviewsTab
import org.koin.androidx.compose.koinViewModel

// [START:TASK-024] Decomposed CoachReviewScreen (<155 lines) driven by CoachViewModel MVI
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachReviewScreen(
    onBackClick: () -> Unit,
    viewModel: CoachViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val isCoach = state.isCoach

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isCoach) "Кабинет тренера: The Iron Apex" else "Тренерский портал атлета",
                            fontWeight = FontWeight.Bold,
                            color = GymTextPrimary,
                            fontSize = 17.sp
                        )
                        Text(
                            text = if (isCoach) "CRM подопечных и аудит техники" else "Взаимодействие с персональным наставником",
                            fontSize = 11.sp,
                            color = GymTextSecondary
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
                actions = {
                    Button(
                        onClick = { viewModel.handleIntent(CoachIntent.ToggleRole) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCoach) GymAccentGreen.copy(alpha = 0.2f) else GymDarkSurfaceVariant
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = GymIcons.Vectors.SwapHoriz,
                            contentDescription = null,
                            tint = if (isCoach) GymAccentGreen else GymTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCoach) "Тренер" else "Атлет",
                            color = if (isCoach) GymAccentGreen else GymTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GymDarkBackground)
            )
        },
        containerColor = GymDarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isCoach) {
                TabRow(
                    selectedTabIndex = state.selectedTab,
                    containerColor = GymDarkSurface,
                    contentColor = GymAccentGreen,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[state.selectedTab]),
                            color = GymAccentGreen,
                            height = 3.dp
                        )
                    }
                ) {
                    Tab(
                        selected = state.selectedTab == 0,
                        onClick = { viewModel.handleIntent(CoachIntent.SelectTab(0)) },
                        text = {
                            Text(
                                text = "Подопечные CRM (${state.clients.size})",
                                fontWeight = if (state.selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                    Tab(
                        selected = state.selectedTab == 1,
                        onClick = { viewModel.handleIntent(CoachIntent.SelectTab(1)) },
                        text = {
                            Text(
                                text = "Видеоотчеты (${state.pendingReviews.size})",
                                fontWeight = if (state.selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }

                if (state.selectedTab == 0) {
                    CoachClientsCrmTab(
                        coachInviteCode = state.userProfile?.coachInviteCode ?: "APEX77",
                        clients = state.clients,
                        onOpenAddClientDialog = { viewModel.handleIntent(CoachIntent.SetShowAddClientDialog(true)) },
                        onIncrementSession = { viewModel.handleIntent(CoachIntent.IncrementClientCompletedSession(it)) },
                        onExtendSubscription = { viewModel.handleIntent(CoachIntent.ExtendClientSubscription(it, 10)) }
                    )
                } else {
                    CoachVideoReviewsTab(
                        reviews = state.pendingReviews,
                        activeReview = state.activeReview,
                        feedbackText = state.feedbackText,
                        rating = state.rating,
                        onSelectReview = { viewModel.handleIntent(CoachIntent.SelectReview(it)) },
                        onFeedbackChange = { viewModel.handleIntent(CoachIntent.ChangeFeedbackText(it)) },
                        onRatingChange = { viewModel.handleIntent(CoachIntent.ChangeRating(it)) },
                        onSubmit = { viewModel.handleIntent(CoachIntent.SubmitReviewFeedback) }
                    )
                }
            } else {
                AthleteCoachPortalTab(
                    linkedCoachCode = state.userProfile?.linkedCoachCode,
                    inviteCodeInput = state.inviteCodeInput,
                    inviteFeedbackMessage = state.inviteFeedbackMessage,
                    onInviteCodeChange = { viewModel.handleIntent(CoachIntent.ChangeInviteCodeInput(it)) },
                    onLinkCoachClick = { viewModel.handleIntent(CoachIntent.LinkCoachByCode) },
                    onUnlinkCoachClick = { viewModel.handleIntent(CoachIntent.UnlinkCoach) }
                )
            }
        }

        if (state.showAddClientDialog) {
            AddClientDialog(
                name = state.newClientName,
                phone = state.newClientPhone,
                goal = state.newClientGoal,
                notes = state.newClientNotes,
                totalSessions = state.newClientTotalSessions,
                onNameChange = { viewModel.handleIntent(CoachIntent.ChangeNewClientName(it)) },
                onPhoneChange = { viewModel.handleIntent(CoachIntent.ChangeNewClientPhone(it)) },
                onGoalChange = { viewModel.handleIntent(CoachIntent.ChangeNewClientGoal(it)) },
                onNotesChange = { viewModel.handleIntent(CoachIntent.ChangeNewClientNotes(it)) },
                onSessionsChange = { viewModel.handleIntent(CoachIntent.ChangeNewClientSessions(it)) },
                onConfirm = { viewModel.handleIntent(CoachIntent.ConfirmCreateClient) },
                onDismiss = { viewModel.handleIntent(CoachIntent.SetShowAddClientDialog(false)) }
            )
        }
    }
}
// [END:TASK-024]
