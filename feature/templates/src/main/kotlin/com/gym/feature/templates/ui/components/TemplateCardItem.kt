package com.gym.feature.templates.ui.components

import com.gym.core.ui.icon.GymIcons
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.TrainingExperience
import com.gym.core.model.WorkoutTemplate
import com.gym.core.ui.component.ExerciseThumbnail
import com.gym.core.ui.component.SupersetBadge
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentPurple
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated TemplateCardItem & EmptyTemplatesPlaceholder components
@Composable
fun TemplateCardItem(
    template: WorkoutTemplate,
    onClick: () -> Unit,
    onStartClick: () -> Unit
) {
    val hasSupersets = template.exercises.any { it.isPartOfSuperset }

    val levelBadgeColor = when (template.experienceLevel) {
        TrainingExperience.BEGINNER -> GymAccentGreen
        TrainingExperience.INTERMEDIATE -> GymAccentBlue
        TrainingExperience.ADVANCED -> GymAccentPurple
    }
    val levelBadgeText = when (template.experienceLevel) {
        TrainingExperience.BEGINNER -> "🟢 Новичок"
        TrainingExperience.INTERMEDIATE -> "🔵 Средний"
        TrainingExperience.ADVANCED -> "🟣 Профи"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GymDarkSurfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(levelBadgeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = levelBadgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = levelBadgeColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GymDarkSurfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${template.exercises.size} упр.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GymTextSecondary
                        )
                    }

                    if (hasSupersets) {
                        SupersetBadge(groupLabel = "Суперсеты")
                    }
                }

                IconButton(
                    onClick = onStartClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GymAccentGreen)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Начать тренировку",
                        tint = GymDarkBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = template.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GymTextPrimary
            )

            if (!template.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = template.description.orEmpty(),
                    fontSize = 13.sp,
                    color = GymTextSecondary,
                    lineHeight = 18.sp
                )
            }

            if (template.exercises.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    template.exercises.forEach { item ->
                        ExerciseThumbnail(
                            thumbnailUrl = item.exercise.thumbnailUrl,
                            gifUrl = item.exercise.gifUrl,
                            primaryMuscleGroup = item.exercise.primaryMuscleGroup,
                            equipment = item.exercise.equipment,
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentDescription = item.exercise.name
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = template.exercises.joinToString(" • ") { it.exercise.name },
                fontSize = 12.sp,
                color = GymTextSecondary.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyTemplatesPlaceholder(
    modifier: Modifier = Modifier,
    onCreateClick: () -> Unit,
    onStartEmptyClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = GymIcons.Vectors.FitnessCenter,
            contentDescription = null,
            tint = GymDarkSurfaceVariant,
            modifier = Modifier.height(72.dp).width(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "У вас пока нет шаблонов",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GymTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Создайте программу тренировок или начните свободную тренировку прямо сейчас",
            fontSize = 14.sp,
            color = GymTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onStartEmptyClick,
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = GymDarkBackground)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Свободная", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant, contentColor = GymTextPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Создать шаблон")
            }
        }
    }
}
// [END:TASK-024]
