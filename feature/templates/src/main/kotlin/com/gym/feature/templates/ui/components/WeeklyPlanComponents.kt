package com.gym.feature.templates.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Workout
import com.gym.core.model.WorkoutPlan
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymSurfaceBorder
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Weekly Workout Plan components (TodayWorkoutFocusCard & SelectPlanBottomSheet)
// [START:TASK-044] Added completion status, weekly indicators, summary CTA and template edit shortcut
@Composable
fun TodayWorkoutFocusCard(
    plan: WorkoutPlan,
    todayDayOfWeek: Int,
    selectedDayOfWeek: Int,
    onSelectDay: (Int) -> Unit,
    onChangePlanClick: () -> Unit,
    onStartWorkoutClick: (Long) -> Unit,
    completedWorkoutToday: Workout? = null,
    completedDaysOfWeek: Set<Int> = emptySet(),
    onViewSummaryClick: ((Long) -> Unit)? = null,
    onEditTemplateClick: ((Long) -> Unit)? = null
) {
    val selectedDay = plan.days.find { it.dayOfWeek == selectedDayOfWeek } ?: plan.days.firstOrNull()
    val isTodaySelected = selectedDayOfWeek == todayDayOfWeek

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        border = BorderStroke(1.dp, GymSurfaceBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.Bolt),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "АКТИВНАЯ ПРОГРАММА НА НЕДЕЛЮ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = plan.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GymAccentGreen.copy(alpha = 0.12f))
                        .border(1.dp, GymAccentGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable { onChangePlanClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = GymIcons.Vectors.SwapHoriz,
                            contentDescription = null,
                            tint = GymAccentGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Сменить",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentGreen
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..7).forEach { dayIndex ->
                    val dayData = plan.days.find { it.dayOfWeek == dayIndex }
                    val isSelected = dayIndex == selectedDayOfWeek
                    val isToday = dayIndex == todayDayOfWeek
                    val isRest = dayData?.isRestDay ?: true
                    val hasCompleted = dayIndex in completedDaysOfWeek

                    val dayLabel = when (dayIndex) {
                        1 -> "Пн"; 2 -> "Вт"; 3 -> "Ср"; 4 -> "Чт"; 5 -> "Пт"; 6 -> "Сб"; 7 -> "Вс"
                        else -> "$dayIndex"
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isSelected -> GymAccentGreen.copy(alpha = 0.2f)
                                    isToday -> GymDarkSurfaceVariant
                                    else -> Color.Transparent
                                }
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else if (isToday) 1.dp else 0.dp,
                                color = if (isSelected) GymAccentGreen else if (isToday) GymAccentGreen.copy(alpha = 0.5f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectDay(dayIndex) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = dayLabel,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) GymAccentGreen else if (isToday) GymTextPrimary else GymTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (hasCompleted) {
                            Text(
                                text = "✓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = GymAccentGreen
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (isRest) GymTextSecondary.copy(alpha = 0.3f) else GymAccentGreen
                                    )
                            )
                        }
                        if (isToday) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "сегодня",
                                fontSize = 8.sp,
                                color = GymAccentGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (selectedDay != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GymDarkSurfaceVariant)
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (selectedDay.isRestDay) GymIcons.Timer else GymIcons.NavWorkout
                                    ),
                                    contentDescription = null,
                                    tint = if (selectedDay.isRestDay) GymTextSecondary else GymAccentGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${selectedDay.dayTitleRu}${if (isTodaySelected) " (Сегодня)" else ""}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTodaySelected) GymAccentGreen else GymTextSecondary
                                )
                            }

                            val targetTemplateId = selectedDay.templateId
                            if (!selectedDay.isRestDay && targetTemplateId != null && onEditTemplateClick != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onEditTemplateClick(targetTemplateId) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Редактировать шаблон",
                                            tint = GymTextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Изменить",
                                            fontSize = 11.sp,
                                            color = GymTextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = selectedDay.dayNameRu,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymTextPrimary
                        )

                        selectedDay.focusDescription?.let { focus ->
                            Text(
                                text = focus,
                                fontSize = 12.sp,
                                color = GymTextSecondary
                            )
                        }

                        val targetTemplateId = selectedDay.templateId
                        if (!selectedDay.isRestDay && targetTemplateId != null) {
                            val isCompletedToday = isTodaySelected && completedWorkoutToday != null
                            Spacer(modifier = Modifier.height(4.dp))

                            if (isCompletedToday) {
                                val completedSets = completedWorkoutToday!!.exercises.flatMap { it.sets }.filter { it.isCompleted }
                                val totalTonnage = completedSets.sumOf { it.weight * it.reps }.toInt()
                                val totalSets = completedSets.size
                                val durationMin = (completedWorkoutToday.durationSeconds / 60).coerceAtLeast(1)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GymAccentGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = GymAccentGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "ТРЕНИРОВКА ДНЯ ВЫПОЛНЕНА",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymAccentGreen
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Время", fontSize = 11.sp, color = GymTextSecondary)
                                        Text("$durationMin мин", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Тоннаж", fontSize = 11.sp, color = GymTextSecondary)
                                        Text(
                                            if (totalTonnage >= 1000) String.format(java.util.Locale.US, "%,d кг", totalTonnage).replace(',', ' ') else "$totalTonnage кг",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GymTextPrimary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Подходы", fontSize = 11.sp, color = GymTextSecondary)
                                        Text("$totalSets", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
                                    }
                                }

                                Button(
                                    onClick = { onViewSummaryClick?.invoke(completedWorkoutToday.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = GymIcons.Vectors.BarChart,
                                        contentDescription = null,
                                        tint = GymDarkBackground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Посмотреть итоги",
                                        color = GymDarkBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                TextButton(
                                    onClick = { onStartWorkoutClick(targetTemplateId) },
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                ) {
                                    Icon(
                                        imageVector = GymIcons.Vectors.Repeat,
                                        contentDescription = null,
                                        tint = GymTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Повторить тренировку",
                                        color = GymTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onStartWorkoutClick(targetTemplateId) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = GymDarkBackground,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isTodaySelected) "Начать тренировку дня" else "Начать тренировку ${selectedDay.dayShortRu}",
                                        color = GymDarkBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectPlanBottomSheet(
    plans: List<WorkoutPlan>,
    activePlanId: Long?,
    onSelectPlan: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Выбор недельной программы",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
            }

            Text(
                text = "Выберите долгосрочный недельный сплит. Приложение будет автоматически планировать дни тренировок и отдыха на каждый день недели.",
                fontSize = 13.sp,
                color = GymTextSecondary
            )

            plans.forEach { plan ->
                val isActive = plan.id == activePlanId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectPlan(plan.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) GymAccentGreen.copy(alpha = 0.12f) else GymDarkSurfaceVariant
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) GymAccentGreen else GymSurfaceBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = plan.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) GymAccentGreen else GymTextPrimary
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GymAccentGreen)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "АКТИВНАЯ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymDarkBackground
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${plan.daysPerWeek} тренировок в неделю • ${plan.level.displayNameRu}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GymAccentBlue
                        )

                        Text(
                            text = plan.description,
                            fontSize = 12.sp,
                            color = GymTextSecondary
                        )

                        val trainingDays = plan.days.filter { !it.isRestDay }
                        if (trainingDays.isNotEmpty()) {
                            Text(
                                text = trainingDays.joinToString(" • ") { "${it.dayShortRu}: ${it.dayNameRu.substringBefore(':')}" },
                                fontSize = 11.sp,
                                color = GymTextPrimary.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
// [END:TASK-024]
