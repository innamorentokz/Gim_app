package com.gym.feature.onboarding.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.FitnessGoal
import com.gym.core.model.TrainingExperience
import com.gym.core.model.UserRole
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymSurfaceBorder
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Step 2 of Onboarding (Experience, Goal, Frequency, Coach Invite Code)
@Composable
fun TrainingProfileStep(
    experience: TrainingExperience,
    goal: FitnessGoal,
    workoutsPerWeek: Int,
    recommendedProgram: String,
    role: UserRole,
    coachInviteCode: String?,
    linkedCoachCode: String?,
    onExperienceChange: (TrainingExperience) -> Unit,
    onGoalChange: (FitnessGoal) -> Unit,
    onWorkoutsChange: (Int) -> Unit,
    onLinkedCoachCodeChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (role == UserRole.COACH) {
            Card(
                colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📋 Кабинет наставника",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymAccentGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Вам доступны: ведение базы подопечных, учет абонементов, назначение тренировочных программ и видеорецензирование техники с таймкодами.",
                        fontSize = 13.sp,
                        color = GymTextSecondary,
                        lineHeight = 18.sp
                    )
                    if (!coachInviteCode.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymDarkSurface)
                                .border(1.dp, GymAccentGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("Ваш персональный инвайт-код для учеников:", fontSize = 11.sp, color = GymTextSecondary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(coachInviteCode, fontSize = 18.sp, fontWeight = FontWeight.Black, color = GymAccentGreen)
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = if (role == UserRole.COACH) "🎯 Профиль подготовки" else "🎯 Ваши цели",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = GymTextPrimary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Тренировочный опыт", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = GymTextPrimary)
            TrainingExperience.entries.forEach { exp ->
                val isSelected = exp == experience
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onExperienceChange(exp) }
                        .then(
                            if (isSelected) Modifier.border(2.dp, GymAccentGreen, RoundedCornerShape(12.dp))
                            else Modifier
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) GymDarkSurfaceVariant else GymDarkSurface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = exp.displayNameRu,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) GymAccentGreen else GymTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = exp.subtitleRu,
                            fontSize = 12.sp,
                            color = GymTextSecondary
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Главная цель", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = GymTextPrimary)
            FitnessGoal.entries.forEach { g ->
                val isSelected = g == goal
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onGoalChange(g) }
                        .then(
                            if (isSelected) Modifier.border(2.dp, GymAccentGreen, RoundedCornerShape(12.dp))
                            else Modifier
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) GymDarkSurfaceVariant else GymDarkSurface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) GymDarkBackground else GymDarkSurfaceVariant)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) GymAccentGreen else GymSurfaceBorder,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = GymIcons.iconForGoal(g)),
                                contentDescription = g.displayNameRu,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = g.displayNameRu,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) GymAccentGreen else GymTextPrimary
                            )
                            Text(
                                text = g.descriptionRu,
                                fontSize = 12.sp,
                                color = GymTextSecondary
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Тренировок в неделю", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = GymTextPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(2, 3, 4, 5).forEach { count ->
                    val isSelected = count == workoutsPerWeek
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onWorkoutsChange(count) }
                            .then(
                                if (isSelected) Modifier.border(2.dp, GymAccentGreen, RoundedCornerShape(10.dp))
                                else Modifier
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) GymDarkSurfaceVariant else GymDarkSurface
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "$count дня",
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GymAccentGreen else GymTextPrimary
                            )
                        }
                    }
                }
            }
        }

        if (recommendedProgram.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(GymIcons.AiBulb),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Рекомендованная программа:",
                            fontSize = 12.sp,
                            color = GymTextSecondary
                        )
                        Text(
                            text = recommendedProgram,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentGreen
                        )
                    }
                }
            }
        }

        if (role == UserRole.ATHLETE) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Персональный тренер",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GymTextPrimary
                )
                OutlinedTextField(
                    value = linkedCoachCode ?: "",
                    onValueChange = onLinkedCoachCodeChange,
                    placeholder = { Text("Инвайт-код тренера (напр. APEX-COACH-77)", color = GymTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GymAccentGreen,
                        unfocusedBorderColor = GymSurfaceBorder,
                        focusedTextColor = GymTextPrimary,
                        unfocusedTextColor = GymTextPrimary,
                        cursorColor = GymAccentGreen,
                        focusedContainerColor = GymDarkSurface,
                        unfocusedContainerColor = GymDarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
// [END:TASK-024]
