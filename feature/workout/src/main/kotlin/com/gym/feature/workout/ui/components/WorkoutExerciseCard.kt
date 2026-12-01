package com.gym.feature.workout.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Exercise
import com.gym.core.model.MuscleReadinessState
import com.gym.core.model.PerceivedEffort
import com.gym.core.model.ProgressionDecision
import com.gym.core.model.ProgressionRecommendation
import com.gym.core.model.SetType
import com.gym.core.model.WorkoutExercise
import com.gym.core.model.WorkoutSet
import com.gym.core.ui.component.ExerciseThumbnail
import com.gym.core.ui.component.PerceivedEffortSelector
import com.gym.core.ui.component.SetTypeBadge
import com.gym.core.ui.component.SupersetBadge
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentAmber
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentGreenVibrant
import com.gym.core.ui.theme.GymAccentPurple
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.workout.video.VideoRecordingHelper

// [START:TASK-024] Isolated WorkoutExerciseCard, WorkoutSetRow, and SmartProgressionBanner components
// [START:TASK-038] Warmup pyramid generator button, setType quick-toggle & machine stack limit
@Composable
fun WorkoutExerciseCard(
    exercise: WorkoutExercise,
    recommendation: ProgressionRecommendation? = null,
    muscleReadiness: MuscleReadinessState? = null,
    isAutoProgression: Boolean = false,
    onApplyRecommendation: (ProgressionRecommendation) -> Unit = {},
    onExerciseClick: (Exercise) -> Unit = {},
    onAddSetClick: () -> Unit,
    onAddWarmupClick: () -> Unit = {},
    onEditSet: (WorkoutSet) -> Unit,
    onToggleSetType: (Long, SetType) -> Unit = { _, _ -> },
    onAttachVideo: (Long, String) -> Unit,
    onToggleSet: (Long, Boolean) -> Unit,
    onSelectEffort: (Long, PerceivedEffort) -> Unit,
    onReplaceExerciseClick: () -> Unit = {},
    onConfigureMaxWeightClick: () -> Unit = {},
    onDeleteExerciseClick: () -> Unit = {}
) {
    // [START:TASK-017] Auto-collapse card only after full input: isCompleted, reps > 0, effort != null
    val isFullyLogged = exercise.sets.isNotEmpty() && exercise.sets.all {
        it.isCompleted && it.reps > 0 && it.effort != null
    }
    var isManuallyExpanded by rememberSaveable(exercise.id) { mutableStateOf<Boolean?>(null) }
    // [AI-TASK:TASK-022] When all sets are completed and logged, reset isManuallyExpanded so card auto-collapses
    LaunchedEffect(isFullyLogged) {
        if (isFullyLogged) {
            isManuallyExpanded = false
        }
    }
    val isExpanded = isManuallyExpanded ?: !isFullyLogged
    // [END:TASK-017]
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (exercise.isPartOfSuperset) {
                    Modifier.border(1.dp, GymAccentPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                } else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isFullyLogged && !isExpanded) GymDarkSurface.copy(alpha = 0.65f) else GymDarkSurface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        if (!isExpanded) {
                            isManuallyExpanded = true
                        } else {
                            onExerciseClick(exercise.exercise)
                        }
                    }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFullyLogged && !isExpanded) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GymAccentGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Завершено",
                                tint = GymAccentGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        ExerciseThumbnail(
                            thumbnailUrl = exercise.exercise.thumbnailUrl,
                            gifUrl = exercise.exercise.gifUrl,
                            primaryMuscleGroup = exercise.exercise.primaryMuscleGroup,
                            equipment = exercise.exercise.equipment,
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentDescription = exercise.exercise.name
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = exercise.exercise.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFullyLogged && !isExpanded) GymTextSecondary else GymTextPrimary
                            )
                            if (isExpanded) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Инструкция и техника",
                                    tint = GymAccentGreen.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (isFullyLogged && !isExpanded) {
                            Text(
                                text = "✓ Все подходы выполнены (${exercise.sets.size}/${exercise.sets.size})",
                                fontSize = 12.sp,
                                color = GymAccentGreen
                            )
                        } else {
                            val maxWeightTag = exercise.exercise.maxWeight?.let { " • МАКС: ${if (it % 1.0 == 0.0) it.toInt() else it} кг" } ?: ""
                            // [AI-TASK:TASK-046] Show compact muscle readiness % when historical sessions exist
                            val readinessTag = muscleReadiness?.takeIf { it.sessionsCount > 0 }
                                ?.let { " • Свежесть ${it.readinessPercent}%" } ?: ""
                            Text(
                                text = "${exercise.exercise.primaryMuscleGroup.displayNameRu} • ${exercise.exercise.equipment.displayNameRu}$maxWeightTag$readinessTag (отдых ${exercise.exercise.defaultRestSeconds}с)",
                                fontSize = 12.sp,
                                color = GymTextSecondary
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (exercise.isPartOfSuperset) {
                        SupersetBadge(groupLabel = "Суперсет")
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Опции",
                                tint = GymTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(GymDarkSurfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Задать предел веса", color = GymTextPrimary, fontSize = 13.sp) },
                                onClick = {
                                    showMenu = false
                                    onConfigureMaxWeightClick()
                                },
                                leadingIcon = {
                                    Icon(painter = painterResource(GymIcons.EquipmentTune), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Заменить упражнение", color = GymTextPrimary, fontSize = 13.sp) },
                                onClick = {
                                    showMenu = false
                                    onReplaceExerciseClick()
                                },
                                leadingIcon = {
                                    Icon(painter = painterResource(GymIcons.Swap), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить из тренировки", color = GymAccentRed, fontSize = 13.sp) },
                                onClick = {
                                    showMenu = false
                                    onDeleteExerciseClick()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = GymAccentRed, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                    }

                    IconButton(
                        onClick = { isManuallyExpanded = !isExpanded },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Свернуть" else "Развернуть",
                            tint = GymTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))

                    if (recommendation != null) {
                        SmartProgressionBanner(
                            recommendation = recommendation,
                            isAutoProgression = isAutoProgression,
                            onApplyClick = { onApplyRecommendation(recommendation) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("СЕТ", fontSize = 11.sp, color = GymTextSecondary, modifier = Modifier.width(36.dp))
                        Text("ВЕС", fontSize = 11.sp, color = GymTextSecondary, modifier = Modifier.weight(1f).padding(start = 6.dp))
                        Text("ПОВТОРЫ", fontSize = 11.sp, color = GymTextSecondary, modifier = Modifier.weight(1f))
                        Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(GymIcons.Videocam),
                                contentDescription = "Видео",
                                modifier = Modifier.size(16.dp),
                                tint = GymTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    exercise.sets.forEach { set ->
                        WorkoutSetRow(
                            set = set,
                            onToggleType = { onToggleSetType(set.id, set.setType) },
                            onEditClick = { onEditSet(set) },
                            onAttachVideo = { uri -> onAttachVideo(set.id, uri) },
                            onToggleCompleted = { onToggleSet(set.id, set.isCompleted) },
                            onSelectEffort = { effort -> onSelectEffort(set.id, effort) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // [AI-TASK:TASK-038] Dual-action set builder: Warmup pyramid ramp & Regular set
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAddWarmupClick,
                            colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+ Разминка", color = GymAccentAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onAddSetClick,
                            colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                            modifier = Modifier.weight(1.2f).height(46.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = GymAccentGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Подход", color = GymTextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutSetRow(
    set: WorkoutSet,
    onToggleType: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onAttachVideo: (String) -> Unit = {},
    onToggleCompleted: () -> Unit = {},
    onSelectEffort: (PerceivedEffort) -> Unit = {}
) {
    val context = LocalContext.current
    var currentVideoUri by remember { mutableStateOf<String?>(null) }
    var tempCaptureUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success && tempCaptureUri != null) {
            val uriStr = tempCaptureUri.toString()
            currentVideoUri = uriStr
            onAttachVideo(uriStr)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (set.isCompleted) GymAccentGreen.copy(alpha = 0.1f) else Color.Transparent)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // [AI-TASK:TASK-043] Open full set edit dialog on badge tap to prevent accidental cyclic toggles
            SetTypeBadge(
                setNumber = set.setNumber,
                setType = set.setType,
                onClick = onEditClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GymDarkSurfaceVariant)
                    .clickable { onEditClick() }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (set.weight > 0) "${set.weight} кг" else "0.0 кг",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (set.weight > 0) GymTextPrimary else GymTextSecondary,
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GymDarkSurfaceVariant)
                    .clickable { onEditClick() }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (set.reps > 0) "${set.reps} повт." else "0 повт.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (set.reps > 0) GymTextPrimary else GymTextSecondary,
                    style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                )
            }

            IconButton(
                onClick = {
                    val (_, uri) = VideoRecordingHelper.createVideoFileUri(context, set.id)
                    tempCaptureUri = uri
                    videoLauncher.launch(uri)
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (currentVideoUri != null) {
                            Modifier.border(1.dp, GymAccentGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .background(GymAccentGreen.copy(alpha = 0.12f))
                        } else Modifier
                    )
            ) {
                Icon(
                    painter = painterResource(GymIcons.Videocam),
                    contentDescription = "Записать видео подхода для тренера",
                    tint = if (currentVideoUri != null) GymAccentGreen else Color.Unspecified,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (set.isCompleted) GymAccentGreen.copy(alpha = 0.2f) else GymDarkSurfaceVariant)
                    .border(
                        width = if (set.isCompleted) 1.5.dp else 1.dp,
                        color = if (set.isCompleted) GymAccentGreen else Color(0xFF2E3545),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onToggleCompleted() },
                contentAlignment = Alignment.Center
            ) {
                if (set.isCompleted) {
                    Icon(
                        painter = painterResource(GymIcons.CheckHex),
                        contentDescription = "Завершить подход",
                        modifier = Modifier.size(34.dp),
                        tint = Color.Unspecified
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(1.5.dp, Color(0xFF5A6679), RoundedCornerShape(6.dp))
                    )
                }
            }
        }

        if (set.isCompleted) {
            Spacer(modifier = Modifier.height(4.dp))
            PerceivedEffortSelector(
                selectedEffort = set.effort,
                onEffortSelect = onSelectEffort
            )
        }
    }
}

@Composable
fun SmartProgressionBanner(
    recommendation: ProgressionRecommendation,
    isAutoProgression: Boolean = false,
    onApplyClick: () -> Unit
) {
    val borderColor = when (recommendation.decision) {
        ProgressionDecision.INCREASE_WEIGHT -> GymAccentGreen
        ProgressionDecision.DECREASE_WEIGHT -> Color(0xFFF59E0B)
        ProgressionDecision.MAINTAIN_WEIGHT -> GymDarkSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(GymIcons.AiBulb),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Рекомендация ИИ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymAccentGreen,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (recommendation.goalTitle.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val targetGoal = recommendation.goal
                            if (targetGoal != null) {
                                Icon(
                                    painter = painterResource(id = GymIcons.iconForGoal(targetGoal)),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = recommendation.goalTitle,
                                fontSize = 11.sp,
                                color = GymTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (isAutoProgression) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GymAccentGreen.copy(alpha = 0.2f))
                            .border(1.dp, GymAccentGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓ Применено ИИ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentGreenVibrant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    Button(
                        onClick = onApplyClick,
                        modifier = Modifier.height(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (recommendation.decision == ProgressionDecision.INCREASE_WEIGHT) GymAccentGreen else GymDarkSurfaceVariant,
                            contentColor = if (recommendation.decision == ProgressionDecision.INCREASE_WEIGHT) GymDarkBackground else GymTextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Применить",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${recommendation.suggestedWeight} кг • ${recommendation.suggestedReps} повт.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GymTextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = recommendation.rationaleRu,
                fontSize = 11.sp,
                color = GymTextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}
// [END:TASK-024]
