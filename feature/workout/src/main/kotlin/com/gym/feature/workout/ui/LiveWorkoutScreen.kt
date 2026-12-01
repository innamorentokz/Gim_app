package com.gym.feature.workout.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Equipment
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleGroup
import com.gym.core.model.MuscleReadinessState
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.ProgressionRecommendation
import com.gym.core.model.SetType
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutSet
import com.gym.core.ui.component.ExerciseDetailSheet
import com.gym.core.ui.component.PlateCalculatorDialog
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.workout.RestTimerState
import com.gym.feature.workout.WorkoutIntent
import com.gym.feature.workout.WorkoutUiState
import com.gym.feature.workout.WorkoutViewModel
import com.gym.feature.workout.ui.components.ConfirmTemplateSyncDialog
import com.gym.feature.workout.ui.components.ReplaceExerciseDialog
import com.gym.feature.workout.ui.components.RestTimerBanner
import com.gym.feature.workout.ui.components.SetEditDialog
import com.gym.feature.workout.ui.components.SetMaxWeightDialog
import com.gym.feature.workout.ui.components.WorkoutExerciseCard

// [START:TASK-024] Decomposed LiveWorkoutScreen (<320 lines) delegating cards, timer, and dialogs to components/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWorkoutScreen(
    viewModel: WorkoutViewModel,
    onFinishClick: (Long) -> Unit,
    onDiscardClick: () -> Unit = {},
    onAddExerciseClick: () -> Unit = {}
) {
    val screenState by viewModel.screenState.collectAsState()

    var editingSet by remember { mutableStateOf<WorkoutSet?>(null) }
    var selectedExerciseForDetail by remember { mutableStateOf<Exercise?>(null) }
    var replacingWorkoutExercise by remember { mutableStateOf<WorkoutExercise?>(null) }
    var configuringMaxWeightExercise by remember { mutableStateOf<Exercise?>(null) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showPlateCalculator by remember { mutableStateOf(false) }
    var plateCalcInitialWeight by remember { mutableDoubleStateOf(60.0) }
    // [AI-TASK:TASK-039] Active target set for contextual plate calculator binding
    var targetSetForPlateCalc by remember { mutableStateOf<WorkoutSet?>(null) }
    // [START:TASK-044] Template sync confirmation on finish workout
    var showTemplateSyncDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    // [END:TASK-044]

    when (val current = screenState.workoutState) {
        is WorkoutUiState.Idle -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GymDarkBackground),
                contentAlignment = Alignment.Center
            ) {
                Text("Нет активной тренировки", color = GymTextSecondary)
            }
        }
        is WorkoutUiState.Active -> {
            ActiveWorkoutContent(
                workout = current.workout,
                durationFlow = viewModel.workoutDurationSeconds,
                restTimer = screenState.restTimer,
                recommendations = screenState.recommendations,
                muscleReadiness = screenState.muscleReadiness,
                isAutoProgression = screenState.isAutoProgression,
                onToggleAutoProgression = { viewModel.handleIntent(WorkoutIntent.ToggleAutoProgression) },
                onApplyRecommendation = { exId, rec ->
                    viewModel.handleIntent(WorkoutIntent.ApplyRecommendation(exId, rec))
                },
                // [AI-TASK:TASK-044] Check for exercise differences before finishing workout
                onFinishClick = {
                    if (current.workout.templateId != null) {
                        coroutineScope.launch {
                            val hasDiff = viewModel.hasTemplateDifferences(current.workout)
                            if (hasDiff) {
                                showTemplateSyncDialog = true
                            } else {
                                viewModel.finishWorkout(current.workout.id) { finishedId ->
                                    onFinishClick(finishedId)
                                }
                            }
                        }
                    } else {
                        viewModel.finishWorkout(current.workout.id) { finishedId ->
                            onFinishClick(finishedId)
                        }
                    }
                },
                onDiscardClick = { showDiscardDialog = true },
                // [AI-TASK:TASK-039] Contextual target set detection for plate calculator
                onOpenPlateCalculator = {
                    val activeSet = current.workout.exercises
                        .flatMap { it.sets }
                        .firstOrNull { !it.isCompleted }
                        ?: current.workout.exercises.flatMap { it.sets }.lastOrNull()

                    targetSetForPlateCalc = activeSet
                    val initialWeight = activeSet?.weight ?: 60.0
                    plateCalcInitialWeight = if (initialWeight > 0.0) initialWeight else 60.0
                    // [AI-TASK:TASK-045] Log plate calculator usage
                    viewModel.handleIntent(WorkoutIntent.LogPlateCalculatorOpened(activeSet?.id, plateCalcInitialWeight))
                    showPlateCalculator = true
                },
                onAddSet = { exerciseId, count ->
                    viewModel.handleIntent(WorkoutIntent.AddSetToExercise(exerciseId, count))
                },
                // [AI-TASK:TASK-038] Warmup pyramid and setType quick-toggle
                onAddWarmup = { exId ->
                    viewModel.handleIntent(WorkoutIntent.AddWarmupPyramid(exId))
                },
                onToggleSetType = { setId, curType ->
                    viewModel.handleIntent(WorkoutIntent.ToggleSetType(setId, curType))
                },
                onConfigureMaxWeight = { ex ->
                    configuringMaxWeightExercise = ex
                },
                onAddExerciseClick = onAddExerciseClick,
                onEditSet = { set -> editingSet = set },
                onAttachVideo = { setId, uri ->
                    viewModel.handleIntent(WorkoutIntent.AttachVideoToSet(setId, uri))
                },
                onToggleSet = { setId, isCompleted, restSec ->
                    viewModel.handleIntent(WorkoutIntent.ToggleSetCompletion(setId, isCompleted, restSec))
                },
                onSelectEffort = { setId, effort ->
                    viewModel.handleIntent(WorkoutIntent.UpdateSetEffort(setId, effort))
                },
                onAdjustRestTimer = { delta -> viewModel.handleIntent(WorkoutIntent.AdjustRestTimer(delta)) },
                onSetRestTimer = { sec -> viewModel.handleIntent(WorkoutIntent.StartRestTimer(sec)) },
                onSkipRestTimer = { viewModel.handleIntent(WorkoutIntent.StopRestTimer) },
                onExerciseClick = { exercise -> selectedExerciseForDetail = exercise },
                onReplaceExerciseClick = { ex -> replacingWorkoutExercise = ex },
                onDeleteExerciseClick = { exId -> viewModel.handleIntent(WorkoutIntent.RemoveExerciseFromActive(exId)) }
            )

            if (showDiscardDialog) {
                AlertDialog(
                    onDismissRequest = { showDiscardDialog = false },
                    containerColor = GymDarkSurface,
                    title = {
                        Text("Отменить тренировку?", fontWeight = FontWeight.Bold, color = GymTextPrimary)
                    },
                    text = {
                        Text(
                            text = "Все подходы и данные текущей сессии будут удалены без сохранения.",
                            color = GymTextSecondary,
                            fontSize = 13.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDiscardDialog = false
                                viewModel.handleIntent(WorkoutIntent.DiscardWorkout(current.workout.id))
                                onDiscardClick()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GymAccentRed)
                        ) {
                            Text("Отменить сессию", color = GymTextPrimary, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDiscardDialog = false }) {
                            Text("Продолжить", color = GymTextSecondary)
                        }
                    }
                )
            }

            // [AI-TASK:TASK-039] Contextual plate calculator dialog with two-way weight sync
            if (showPlateCalculator) {
                PlateCalculatorDialog(
                    initialTargetWeight = plateCalcInitialWeight,
                    onDismiss = {
                        showPlateCalculator = false
                        targetSetForPlateCalc = null
                    },
                    onApplyWeight = { appliedWeight ->
                        targetSetForPlateCalc?.let { targetSet ->
                            viewModel.handleIntent(
                                WorkoutIntent.UpdateSet(
                                    setId = targetSet.id,
                                    weight = appliedWeight,
                                    reps = targetSet.reps,
                                    setType = targetSet.setType
                                )
                            )
                        }
                        showPlateCalculator = false
                        targetSetForPlateCalc = null
                    }
                )
            }

            val detailExercise = selectedExerciseForDetail
            if (detailExercise != null) {
                ExerciseDetailSheet(
                    exercise = detailExercise,
                    onDismiss = { selectedExerciseForDetail = null },
                    onSelectExercise = { selectedExerciseForDetail = null }
                )
            }

            val replacingEx = replacingWorkoutExercise
            if (replacingEx != null) {
                // [AI-TASK:TASK-044] Pass template title and updateTemplate flag to ReplaceExerciseDialog
                ReplaceExerciseDialog(
                    currentExercise = replacingEx.exercise,
                    allExercises = screenState.allActiveExercises,
                    templateTitle = if (current.workout.templateId != null) current.workout.title else null,
                    onDismiss = { replacingWorkoutExercise = null },
                    onSelect = { newExercise, updateTemplate ->
                        viewModel.handleIntent(
                            WorkoutIntent.ReplaceExerciseInActive(
                                workoutExerciseId = replacingEx.id,
                                newExercise = newExercise,
                                updateTemplate = updateTemplate
                            )
                        )
                        replacingWorkoutExercise = null
                    }
                )
            }

            // [START:TASK-044] Confirm template sync when ending workout with altered exercises
            if (showTemplateSyncDialog) {
                ConfirmTemplateSyncDialog(
                    templateTitle = current.workout.title,
                    onDismiss = { showTemplateSyncDialog = false },
                    onConfirmSync = {
                        current.workout.templateId?.let { tId ->
                            viewModel.syncWorkoutToTemplate(tId, current.workout.exercises)
                        }
                        showTemplateSyncDialog = false
                        viewModel.finishWorkout(current.workout.id) { finishedId ->
                            onFinishClick(finishedId)
                        }
                    },
                    onSkipSync = {
                        showTemplateSyncDialog = false
                        viewModel.finishWorkout(current.workout.id) { finishedId ->
                            onFinishClick(finishedId)
                        }
                    }
                )
            }
            // [END:TASK-044]

            val maxWeightEx = configuringMaxWeightExercise
            if (maxWeightEx != null) {
                SetMaxWeightDialog(
                    exerciseName = maxWeightEx.name,
                    currentMaxWeight = maxWeightEx.maxWeight,
                    onDismiss = { configuringMaxWeightExercise = null },
                    onSaveMaxWeight = { newMax ->
                        viewModel.handleIntent(WorkoutIntent.SetExerciseMaxWeight(maxWeightEx.id, newMax))
                        configuringMaxWeightExercise = null
                    }
                )
            }

            if (editingSet != null) {
                val exerciseForSet = current.workout.exercises.find { ex -> ex.sets.any { it.id == editingSet?.id } }
                val equipment = exerciseForSet?.exercise?.equipment ?: Equipment.BARBELL
                val profile = screenState.equipmentProfiles[equipment]
                val restSecondsForExercise = exerciseForSet?.exercise?.defaultRestSeconds ?: 90
                SetEditDialog(
                    set = editingSet!!,
                    equipment = equipment,
                    equipmentProfile = profile,
                    onDismiss = { editingSet = null },
                    onSave = { weight, reps, setType ->
                        viewModel.handleIntent(WorkoutIntent.UpdateSet(editingSet!!.id, weight, reps, setType))
                        editingSet = null
                    },
                    // [AI-TASK:TASK-045] One-tap Save & Complete from SetEditDialog
                    onSaveAndComplete = { weight, reps, setType ->
                        viewModel.handleIntent(
                            WorkoutIntent.SaveAndCompleteSet(
                                setId = editingSet!!.id,
                                weight = weight,
                                reps = reps,
                                setType = setType,
                                defaultRestSeconds = restSecondsForExercise
                            )
                        )
                        editingSet = null
                    },
                    onDelete = {
                        viewModel.handleIntent(WorkoutIntent.RemoveSet(editingSet!!.id))
                        editingSet = null
                    },
                    // [AI-TASK:TASK-039] Open plate calculator directly from set editor
                    onOpenPlateCalculator = { currentWeight ->
                        targetSetForPlateCalc = editingSet
                        plateCalcInitialWeight = if (currentWeight > 0.0) currentWeight else 60.0
                        // [AI-TASK:TASK-045] Log plate calculator usage from SetEditDialog
                        viewModel.handleIntent(WorkoutIntent.LogPlateCalculatorOpened(editingSet?.id, plateCalcInitialWeight))
                        editingSet = null
                        showPlateCalculator = true
                    }
                )
            }
        }
    }
}

// [START:TASK-027] Isolated duration badge to avoid full-screen recomposition on every second tick
@Composable
fun WorkoutDurationBadge(
    durationFlow: kotlinx.coroutines.flow.StateFlow<Long>,
    modifier: Modifier = Modifier
) {
    val elapsedSeconds by durationFlow.collectAsState()
    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60
    val durationFormatted = if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
    Text(
        text = "⏱ $durationFormatted",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = GymAccentBlue,
        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
        modifier = modifier
    )
}
// [END:TASK-027]

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutContent(
    workout: Workout,
    durationFlow: kotlinx.coroutines.flow.StateFlow<Long>,
    restTimer: RestTimerState,
    recommendations: Map<Long, ProgressionRecommendation> = emptyMap(),
    muscleReadiness: Map<MuscleGroup, MuscleReadinessState> = emptyMap(),
    isAutoProgression: Boolean = false,
    onToggleAutoProgression: () -> Unit = {},
    onApplyRecommendation: (Long, ProgressionRecommendation) -> Unit = { _, _ -> },
    onFinishClick: () -> Unit,
    onDiscardClick: () -> Unit = {},
    onOpenPlateCalculator: () -> Unit = {},
    onAddSet: (Long, Int) -> Unit,
    // [START:TASK-038] Warmup pyramid and setType quick-toggle
    onAddWarmup: (Long) -> Unit = {},
    onToggleSetType: (Long, SetType) -> Unit = { _, _ -> },
    onConfigureMaxWeight: (Exercise) -> Unit = {},
    // [END:TASK-038]
    onAddExerciseClick: () -> Unit = {},
    onEditSet: (WorkoutSet) -> Unit = {},
    onAttachVideo: (Long, String) -> Unit = { _, _ -> },
    onToggleSet: (Long, Boolean, Int) -> Unit = { _, _, _ -> },
    onSelectEffort: (Long, PerceivedEffort) -> Unit = { _, _ -> },
    onAdjustRestTimer: (Int) -> Unit = {},
    onSetRestTimer: (Int) -> Unit = {},
    onSkipRestTimer: () -> Unit = {},
    onExerciseClick: (Exercise) -> Unit = {},
    onReplaceExerciseClick: (WorkoutExercise) -> Unit = {},
    onDeleteExerciseClick: (Long) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = workout.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymTextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WorkoutDurationBadge(durationFlow = durationFlow)
                            Text(
                                text = " • ${workout.totalVolume.toInt()} кг • Сеты: ${workout.totalCompletedSets}",
                                fontSize = 12.sp,
                                color = GymAccentGreen
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenPlateCalculator,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.PlateCalc),
                            contentDescription = "Калькулятор блинов",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(
                        onClick = onDiscardClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Отменить тренировку",
                            tint = GymTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Button(
                        onClick = onFinishClick,
                        colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
                    ) {
                        Text("Завершить", color = GymDarkBackground, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GymDarkBackground)
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = restTimer.isRunning || restTimer.remainingSeconds > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Surface(
                    color = GymDarkSurface,
                    tonalElevation = 8.dp,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        RestTimerBanner(
                            timerState = restTimer,
                            onAdjust = onAdjustRestTimer,
                            onSetTime = onSetRestTimer,
                            onSkip = onSkipRestTimer
                        )
                    }
                }
            }
        },
        containerColor = GymDarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isAutoProgression) GymAccentGreen.copy(alpha = 0.15f) else GymDarkSurfaceVariant.copy(alpha = 0.6f))
                        .clickable { onToggleAutoProgression() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(GymIcons.Bolt),
                            contentDescription = null,
                            tint = if (isAutoProgression) GymAccentGreen else GymTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAutoProgression) "ИИ Авто-прогрессия активна" else "Следовать подсказкам ИИ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isAutoProgression) GymAccentGreen else GymTextPrimary
                        )
                    }
                    Switch(
                        checked = isAutoProgression,
                        onCheckedChange = { onToggleAutoProgression() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GymDarkBackground,
                            checkedTrackColor = GymAccentGreen,
                            uncheckedThumbColor = GymTextSecondary,
                            uncheckedTrackColor = GymDarkSurface
                        )
                    )
                }
            }

            items(workout.exercises, key = { it.id }) { exercise ->
                val rec = recommendations[exercise.id]
                val readiness = muscleReadiness[exercise.exercise.primaryMuscleGroup]
                WorkoutExerciseCard(
                    recommendation = rec,
                    muscleReadiness = readiness,
                    isAutoProgression = isAutoProgression,
                    onApplyRecommendation = { onApplyRecommendation(exercise.id, it) },
                    exercise = exercise,
                    onExerciseClick = onExerciseClick,
                    onAddSetClick = { onAddSet(exercise.id, exercise.sets.size) },
                    onAddWarmupClick = { onAddWarmup(exercise.id) },
                    onToggleSetType = onToggleSetType,
                    onConfigureMaxWeightClick = { onConfigureMaxWeight(exercise.exercise) },
                    onEditSet = onEditSet,
                    onAttachVideo = onAttachVideo,
                    onToggleSet = { setId, isCompleted ->
                        onToggleSet(setId, isCompleted, exercise.exercise.defaultRestSeconds)
                    },
                    onSelectEffort = onSelectEffort,
                    onReplaceExerciseClick = { onReplaceExerciseClick(exercise) },
                    onDeleteExerciseClick = { onDeleteExerciseClick(exercise.id) }
                )
            }

            item {
                Button(
                    onClick = onAddExerciseClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = GymAccentGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "+ Добавить упражнение в тренировку",
                        color = GymTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
// [END:TASK-024]
