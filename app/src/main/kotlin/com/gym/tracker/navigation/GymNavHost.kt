package com.gym.tracker.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentGreenDim
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymSurfaceBorder
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.analytics.AnalyticsViewModel
import com.gym.feature.analytics.ui.AnalyticsScreen
import com.gym.feature.coach.ui.CoachReviewScreen
import com.gym.feature.exercises.ExercisesViewModel
import com.gym.feature.exercises.ui.ExercisesScreen
import com.gym.feature.onboarding.OnboardingViewModel
import com.gym.feature.onboarding.auth.AuthScreen
import com.gym.feature.onboarding.auth.AuthViewModel
import com.gym.feature.onboarding.settings.EquipmentSettingsScreen
import com.gym.feature.onboarding.ui.OnboardingScreen
import com.gym.feature.templates.TemplateEditorIntent
import com.gym.feature.templates.TemplatesViewModel
import com.gym.feature.templates.ui.TemplateEditorScreen
import com.gym.feature.templates.ui.TemplatesListScreen
import com.gym.feature.workout.WorkoutIntent
import com.gym.feature.workout.WorkoutUiState
import com.gym.feature.workout.WorkoutViewModel
import com.gym.feature.workout.ui.LiveWorkoutScreen
import com.gym.feature.workout.ui.WorkoutHistoryScreen
import com.gym.feature.workout.ui.WorkoutSummaryScreen
import com.gym.tracker.MainViewModel
import org.koin.androidx.compose.koinViewModel

// [START:TASK-024] Clean GymNavHost using MainViewModel and feature ViewModels (zero direct DAO injections)
object Destinations {
    const val AUTH = "auth"
    const val ONBOARDING = "onboarding"
    const val TEMPLATES_LIST = "templates_list"
    const val WORKOUT_HISTORY = "workout_history"
    const val WORKOUT_SUMMARY = "workout_summary/{workoutId}"
    const val TEMPLATE_EDITOR = "template_editor/{templateId}"
    const val EXERCISE_PICKER = "exercise_picker?target={target}"
    const val LIVE_WORKOUT = "live_workout"
    const val EQUIPMENT_SETTINGS = "equipment_settings"
    const val COACH_REVIEWS = "coach_reviews"
    const val ANALYTICS = "analytics"

    fun templateEditorRoute(templateId: Long) = "template_editor/$templateId"
    fun exercisePickerRoute(target: String = "template") = "exercise_picker?target=$target"
    fun workoutSummaryRoute(workoutId: Long) = "workout_summary/$workoutId"
}

@Composable
fun GymNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = koinViewModel()
) {
    val mainState by mainViewModel.uiState.collectAsState()

    if (mainState.isCheckingProfile) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(GymDarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GymAccentGreen)
        }
        return
    }

    val initialDestination = remember {
        if (mainState.hasCompletedProfile) Destinations.TEMPLATES_LIST else Destinations.AUTH
    }

    val templatesViewModel: TemplatesViewModel = koinViewModel()
    val exercisesViewModel: ExercisesViewModel = koinViewModel()
    val workoutViewModel: WorkoutViewModel = koinViewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentTargetArg = navBackStackEntry?.arguments?.getString("target")

    // [AI-TASK:TASK-034] Automated screen view telemetry logging on route change
    // [AI-TASK:TASK-045] Normalize parameterized routes before logging screen_view
    LaunchedEffect(currentRoute, currentTargetArg) {
        if (currentRoute != null) {
            val normalizedScreen = when {
                currentRoute.startsWith("workout_summary") -> "workout_summary"
                currentRoute.startsWith("template_editor") -> "template_editor"
                currentRoute.startsWith("exercise_picker") -> "exercise_picker_${currentTargetArg ?: "template"}"
                else -> currentRoute
            }
            mainViewModel.recordScreenView(normalizedScreen)
        }
    }

    val isTopLevelDestination = currentRoute in listOf(
        Destinations.TEMPLATES_LIST,
        Destinations.WORKOUT_HISTORY,
        Destinations.ANALYTICS,
        Destinations.COACH_REVIEWS
    ) || (currentRoute?.startsWith("exercise_picker") == true && currentTargetArg == "catalog")

    Scaffold(
        bottomBar = {
            if (isTopLevelDestination) {
                GymBottomNavigationBar(
                    currentRoute = currentRoute,
                    targetArg = currentTargetArg,
                    isCoach = mainState.isCoach,
                    onNavigate = { destination ->
                        navController.navigate(destination) {
                            popUpTo(Destinations.TEMPLATES_LIST) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        containerColor = GymDarkBackground
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = initialDestination,
            modifier = modifier.padding(innerPadding)
        ) {
            composable(Destinations.AUTH) {
                val authViewModel: AuthViewModel = koinViewModel()
                AuthScreen(
                    viewModel = authViewModel,
                    onAuthSuccess = {
                        navController.navigate(Destinations.ONBOARDING) {
                            popUpTo(Destinations.AUTH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Destinations.ONBOARDING) {
                val onboardingViewModel: OnboardingViewModel = koinViewModel()
                OnboardingScreen(
                    viewModel = onboardingViewModel,
                    onOnboardingComplete = {
                        if (navController.previousBackStackEntry != null) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(Destinations.TEMPLATES_LIST) {
                                popUpTo(Destinations.ONBOARDING) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Destinations.TEMPLATES_LIST) {
                val workoutState by workoutViewModel.uiState.collectAsState()
                val activeWorkout = (workoutState as? WorkoutUiState.Active)?.workout
                TemplatesListScreen(
                    viewModel = templatesViewModel,
                    activeWorkoutTitle = activeWorkout?.title,
                    onResumeWorkoutClick = if (activeWorkout != null) {
                        { navController.navigate(Destinations.LIVE_WORKOUT) }
                    } else null,
                    onCreateTemplateClick = {
                        templatesViewModel.clearEditorSession()
                        navController.navigate(Destinations.templateEditorRoute(0L))
                    },
                    onTemplateClick = { templateId ->
                        templatesViewModel.clearEditorSession()
                        navController.navigate(Destinations.templateEditorRoute(templateId))
                    },
                    onStartWorkoutClick = { templateId ->
                        workoutViewModel.handleIntent(WorkoutIntent.StartFromTemplate(templateId))
                        navController.navigate(Destinations.LIVE_WORKOUT)
                    },
                    // [AI-TASK:TASK-044] Direct navigation to workout summary from today's completed focus card
                    onViewSummaryClick = { workoutId ->
                        navController.navigate(Destinations.workoutSummaryRoute(workoutId))
                    },
                    onStartEmptyWorkoutClick = {
                        workoutViewModel.handleIntent(WorkoutIntent.StartEmptyWorkout())
                        navController.navigate(Destinations.LIVE_WORKOUT)
                    },
                    onSettingsClick = {
                        navController.navigate(Destinations.EQUIPMENT_SETTINGS)
                    },
                    onAnalyticsClick = {
                        navController.navigate(Destinations.ANALYTICS)
                    },
                    onCoachReviewsClick = {
                        navController.navigate(Destinations.COACH_REVIEWS)
                    },
                    onProfileClick = {
                        navController.navigate(Destinations.ONBOARDING)
                    }
                )
            }

            composable(Destinations.WORKOUT_HISTORY) {
                WorkoutHistoryScreen(
                    viewModel = workoutViewModel,
                    onWorkoutClick = { workoutId ->
                        navController.navigate(Destinations.workoutSummaryRoute(workoutId))
                    },
                    onRepeatWorkoutClick = { workout ->
                        workoutViewModel.handleIntent(WorkoutIntent.RepeatWorkout(workout))
                        navController.navigate(Destinations.LIVE_WORKOUT)
                    },
                    onStartEmptyWorkoutClick = {
                        workoutViewModel.handleIntent(WorkoutIntent.StartEmptyWorkout())
                        navController.navigate(Destinations.LIVE_WORKOUT)
                    }
                )
            }

            composable(
                route = Destinations.WORKOUT_SUMMARY,
                arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
            ) { backStackEntry ->
                val workoutId = backStackEntry.arguments?.getLong("workoutId") ?: 0L
                WorkoutSummaryScreen(
                    workoutId = workoutId,
                    viewModel = workoutViewModel,
                    onDoneClick = {
                        navController.navigate(Destinations.TEMPLATES_LIST) {
                            popUpTo(Destinations.TEMPLATES_LIST) { inclusive = false }
                        }
                    },
                    // [AI-TASK:TASK-045] Direct navigation from summary to analytics
                    onOpenAnalyticsClick = {
                        navController.navigate(Destinations.ANALYTICS) {
                            popUpTo(Destinations.TEMPLATES_LIST) {
                                inclusive = false
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Destinations.ANALYTICS) {
                val analyticsViewModel: AnalyticsViewModel = koinViewModel()
                AnalyticsScreen(
                    viewModel = analyticsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Destinations.EQUIPMENT_SETTINGS) {
                EquipmentSettingsScreen(
                    onBackClick = { navController.popBackStack() },
                    onNavigateToAuth = {
                        navController.navigate(Destinations.AUTH)
                    }
                )
            }

            composable(Destinations.COACH_REVIEWS) {
                CoachReviewScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Destinations.TEMPLATE_EDITOR,
                arguments = listOf(navArgument("templateId") { type = NavType.LongType })
            ) { backStackEntry ->
                val templateId = backStackEntry.arguments?.getLong("templateId") ?: 0L
                TemplateEditorScreen(
                    templateId = templateId,
                    viewModel = templatesViewModel,
                    onBackClick = { navController.popBackStack() },
                    onAddExerciseClick = { navController.navigate(Destinations.exercisePickerRoute("template")) },
                    onStartWorkout = { savedTemplateId ->
                        workoutViewModel.handleIntent(WorkoutIntent.StartFromTemplate(savedTemplateId))
                        navController.navigate(Destinations.LIVE_WORKOUT) {
                            popUpTo(Destinations.TEMPLATES_LIST) { inclusive = false }
                        }
                    }
                )
            }

            composable(
                route = Destinations.EXERCISE_PICKER,
                arguments = listOf(
                    navArgument("target") {
                        type = NavType.StringType
                        defaultValue = "template"
                    }
                )
            ) { backStackEntry ->
                val target = backStackEntry.arguments?.getString("target") ?: "template"
                ExercisesScreen(
                    viewModel = exercisesViewModel,
                    onBackClick = { navController.popBackStack() },
                    onExerciseSelect = { exercise ->
                        if (target == "workout") {
                            workoutViewModel.handleIntent(WorkoutIntent.AddExerciseToActive(exercise))
                            navController.popBackStack()
                        } else if (target == "template") {
                            templatesViewModel.handleIntent(TemplateEditorIntent.AddExercise(exercise))
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(Destinations.LIVE_WORKOUT) {
                LiveWorkoutScreen(
                    viewModel = workoutViewModel,
                    onFinishClick = { finishedId ->
                        navController.navigate(Destinations.workoutSummaryRoute(finishedId)) {
                            popUpTo(Destinations.TEMPLATES_LIST) { inclusive = false }
                        }
                    },
                    onDiscardClick = {
                        navController.popBackStack(Destinations.TEMPLATES_LIST, inclusive = false)
                    },
                    onAddExerciseClick = {
                        navController.navigate(Destinations.exercisePickerRoute("workout"))
                    }
                )
            }
        }
    }
}

@Composable
fun GymBottomNavigationBar(
    currentRoute: String?,
    targetArg: String?,
    isCoach: Boolean,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = GymDarkSurface,
        contentColor = GymTextPrimary,
        tonalElevation = 0.dp,
        modifier = Modifier.border(
            width = 1.dp,
            color = GymSurfaceBorder
        )
    ) {
        val navItems = listOf(
            NavigationItemData(
                route = Destinations.TEMPLATES_LIST,
                label = "Тренинг",
                iconRes = GymIcons.NavWorkout,
                isSelected = currentRoute == Destinations.TEMPLATES_LIST
            ),
            NavigationItemData(
                route = Destinations.WORKOUT_HISTORY,
                label = "История",
                iconRes = GymIcons.NavHistory,
                isSelected = currentRoute == Destinations.WORKOUT_HISTORY
            ),
            NavigationItemData(
                route = Destinations.exercisePickerRoute("catalog"),
                label = "Каталог",
                iconRes = GymIcons.NavCatalog,
                isSelected = currentRoute?.startsWith("exercise_picker") == true && targetArg == "catalog"
            ),
            NavigationItemData(
                route = Destinations.ANALYTICS,
                label = "Аналитика",
                iconRes = GymIcons.NavAnalytics,
                isSelected = currentRoute == Destinations.ANALYTICS
            ),
            NavigationItemData(
                route = Destinations.COACH_REVIEWS,
                label = if (isCoach) "Подопечные" else "Тренер",
                iconRes = GymIcons.NavCoach,
                isSelected = currentRoute == Destinations.COACH_REVIEWS
            )
        )

        navItems.forEach { item ->
            NavigationBarItem(
                selected = item.isSelected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier
                            .size(if (item.isSelected) 28.dp else 26.dp)
                            .then(
                                if (!item.isSelected) Modifier.graphicsLayer(alpha = 0.55f) else Modifier
                            ),
                        tint = Color.Unspecified
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = GymAccentGreen,
                    unselectedTextColor = GymTextSecondary,
                    indicatorColor = GymAccentGreenDim
                )
            )
        }
    }
}

private data class NavigationItemData(
    val route: String,
    val label: String,
    val iconRes: Int,
    val isSelected: Boolean
)
// [END:TASK-024]
