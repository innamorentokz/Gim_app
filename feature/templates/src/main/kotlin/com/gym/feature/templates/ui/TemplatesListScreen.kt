package com.gym.feature.templates.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.TrainingExperience
import com.gym.core.ui.component.GymBrandLogo
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentPurple
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.feature.templates.TemplatesViewModel
import com.gym.feature.templates.ui.components.EmptyTemplatesPlaceholder
import com.gym.feature.templates.ui.components.SelectPlanBottomSheet
import com.gym.feature.templates.ui.components.TemplateCardItem
import com.gym.feature.templates.ui.components.TodayWorkoutFocusCard

// [START:TASK-024] Decomposed TemplatesListScreen (<270 lines) with isolated cards and weekly plan components
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesListScreen(
    viewModel: TemplatesViewModel,
    onCreateTemplateClick: () -> Unit,
    onTemplateClick: (Long) -> Unit,
    onStartWorkoutClick: (Long) -> Unit,
    onStartEmptyWorkoutClick: () -> Unit = {},
    activeWorkoutTitle: String? = null,
    onResumeWorkoutClick: (() -> Unit)? = null,
    onViewSummaryClick: ((Long) -> Unit)? = null,
    onAnalyticsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onCoachReviewsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val state by viewModel.listUiState.collectAsState()
    var selectedLevelFilter by remember { mutableStateOf<TrainingExperience?>(null) }
    var showPlanSelectorSheet by remember { mutableStateOf(false) }
    val todayDayOfWeek = remember {
        try {
            java.time.LocalDate.now().dayOfWeek.value
        } catch (e: Exception) {
            1
        }
    }
    var selectedDayOfWeek by remember { mutableStateOf(todayDayOfWeek) }

    val displayedTemplates = remember(state.templates, selectedLevelFilter) {
        if (selectedLevelFilter == null) {
            state.templates
        } else {
            state.templates.filter { it.experienceLevel == selectedLevelFilter }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    GymBrandLogo(
                        size = 36.dp,
                        showWordmark = true,
                        subtitle = "Тренировочные программы"
                    )
                },
                actions = {
                    // [AI-TASK:TASK-023] Tactical Iron Hex unified top bar action badges (26dp in 44dp targets)
                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.Profile),
                            contentDescription = "Профиль атлета",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    IconButton(
                        onClick = onAnalyticsClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.NavAnalytics),
                            contentDescription = "Аналитика и прогресс",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    IconButton(
                        onClick = onCoachReviewsClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.Videocam),
                            contentDescription = "Кабинет тренера: видеоотчеты",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.EquipmentTune),
                            contentDescription = "Настройки оборудования",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymDarkBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateTemplateClick,
                containerColor = GymAccentGreen,
                contentColor = GymDarkBackground
            ) {
                Icon(Icons.Default.Add, contentDescription = "Создать шаблон")
            }
        },
        containerColor = GymDarkBackground
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GymAccentGreen)
            }
        } else if (state.templates.isEmpty()) {
            EmptyTemplatesPlaceholder(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                onCreateClick = onCreateTemplateClick,
                onStartEmptyClick = onStartEmptyWorkoutClick
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeWorkoutTitle != null && onResumeWorkoutClick != null) {
                    item(key = "active_workout_banner") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onResumeWorkoutClick() },
                            colors = CardDefaults.cardColors(containerColor = GymAccentGreen.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, GymAccentGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "⚡ ИДЕТ ТРЕНИРОВКА",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymAccentGreen
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = activeWorkoutTitle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymTextPrimary
                                    )
                                }
                                Button(
                                    onClick = onResumeWorkoutClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Вернуться", color = GymDarkBackground, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (state.activePlan != null) {
                    item(key = "today_workout_focus_card") {
                        TodayWorkoutFocusCard(
                            plan = state.activePlan!!,
                            todayDayOfWeek = todayDayOfWeek,
                            selectedDayOfWeek = selectedDayOfWeek,
                            onSelectDay = { selectedDayOfWeek = it },
                            onChangePlanClick = { showPlanSelectorSheet = true },
                            onStartWorkoutClick = onStartWorkoutClick,
                            completedWorkoutToday = state.completedWorkoutsToday.firstOrNull(),
                            completedDaysOfWeek = state.completedDaysOfWeek,
                            onViewSummaryClick = onViewSummaryClick,
                            onEditTemplateClick = onTemplateClick
                        )
                    }
                }

                item(key = "quick_start_button") {
                    Button(
                        onClick = onStartEmptyWorkoutClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GymDarkSurfaceVariant,
                            contentColor = GymAccentGreen
                        ),
                        border = BorderStroke(1.dp, GymAccentGreen.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Быстрый старт (Свободная тренировка)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item(key = "level_filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedLevelFilter == null,
                            onClick = { selectedLevelFilter = null },
                            label = { Text("Все (${state.templates.size})", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GymAccentGreen,
                                selectedLabelColor = GymDarkBackground,
                                containerColor = GymDarkSurfaceVariant,
                                labelColor = GymTextPrimary
                            )
                        )
                        FilterChip(
                            selected = selectedLevelFilter == TrainingExperience.BEGINNER,
                            onClick = { selectedLevelFilter = TrainingExperience.BEGINNER },
                            label = { Text("🟢 Новичок", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GymAccentGreen,
                                selectedLabelColor = GymDarkBackground,
                                containerColor = GymDarkSurfaceVariant,
                                labelColor = GymTextPrimary
                            )
                        )
                        FilterChip(
                            selected = selectedLevelFilter == TrainingExperience.INTERMEDIATE,
                            onClick = { selectedLevelFilter = TrainingExperience.INTERMEDIATE },
                            label = { Text("🔵 Средний", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GymAccentBlue,
                                selectedLabelColor = GymDarkBackground,
                                containerColor = GymDarkSurfaceVariant,
                                labelColor = GymTextPrimary
                            )
                        )
                        FilterChip(
                            selected = selectedLevelFilter == TrainingExperience.ADVANCED,
                            onClick = { selectedLevelFilter = TrainingExperience.ADVANCED },
                            label = { Text("🟣 Профи", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GymAccentPurple,
                                selectedLabelColor = GymDarkBackground,
                                containerColor = GymDarkSurfaceVariant,
                                labelColor = GymTextPrimary
                            )
                        )
                    }
                }

                items(displayedTemplates, key = { it.id }) { template ->
                    TemplateCardItem(
                        template = template,
                        onClick = { onTemplateClick(template.id) },
                        onStartClick = { onStartWorkoutClick(template.id) }
                    )
                }
            }
        }
    }

    if (showPlanSelectorSheet) {
        SelectPlanBottomSheet(
            plans = state.allPlans,
            activePlanId = state.activePlan?.id,
            onSelectPlan = { planId ->
                viewModel.selectActivePlan(planId)
                showPlanSelectorSheet = false
            },
            onDismiss = { showPlanSelectorSheet = false }
        )
    }
}
// [END:TASK-024]
