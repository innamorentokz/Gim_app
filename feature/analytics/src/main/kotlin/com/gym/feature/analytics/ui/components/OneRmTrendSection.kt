package com.gym.feature.analytics.ui.components

import com.gym.core.ui.icon.GymIcons
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Exercise
import com.gym.core.model.OneRmTrendPoint
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.analytics.ExercisePrSummary
import com.gym.feature.analytics.QuickCompoundChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// [START:TASK-024] Isolated 1RM Trend Interactive Canvas Section and Line Chart
@Composable
fun OneRepMaxInteractiveCanvasSection(
    availableExercises: List<Exercise>,
    quickChips: List<QuickCompoundChip>,
    selectedExerciseId: Long?,
    summary: ExercisePrSummary?,
    onSelectExercise: (Long) -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Динамика силы (1ПМ)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                    Text(
                        text = "График предельного 1RM по датам и личные рекорды",
                        fontSize = 11.sp,
                        color = GymTextSecondary
                    )
                }
                Icon(
                    imageVector = GymIcons.Vectors.TrendingUp,
                    contentDescription = null,
                    tint = GymAccentGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(quickChips) { chip ->
                        val isSelected = chip.exerciseId != null && chip.exerciseId == selectedExerciseId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) GymAccentGreen else GymDarkSurfaceVariant
                                )
                                .clickable(enabled = chip.exerciseId != null) {
                                    chip.exerciseId?.let { onSelectExercise(it) }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = chip.displayName,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else GymTextPrimary
                            )
                        }
                    }
                }

                Box {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(GymDarkSurfaceVariant)
                            .clickable { dropdownExpanded = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Все", fontSize = 11.sp, color = GymAccentBlue, fontWeight = FontWeight.Bold)
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Выбрать упражнение",
                                tint = GymAccentBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(GymDarkSurface)
                    ) {
                        availableExercises.forEach { ex ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = ex.name,
                                        color = if (ex.id == selectedExerciseId) GymAccentGreen else GymTextPrimary,
                                        fontWeight = if (ex.id == selectedExerciseId) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectExercise(ex.id)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // [START:TASK-041] Presentation for Stretching and Bodyweight exercises
            if (summary != null && summary.isStretching) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Упражнение на растяжку и мобильность",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentBlue
                        )
                        Text(
                            text = "Для упражнений на растяжку, разогрев и суставную гимнастику расчет одноповторного максимума (1ПМ) не производится во избежание искажения силовой аналитики.",
                            fontSize = 11.sp,
                            color = GymTextSecondary
                        )
                    }
                }
            } else if (summary != null && summary.isBodyweight) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = GymIcons.Vectors.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "ЛИЧНЫЙ РЕКОРД (ПОВТОРЕНИЯ)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700),
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "${summary.maxBodyweightReps} повт.",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GymTextPrimary
                            )
                            Text(
                                text = "с собственным весом (0.0 кг)",
                                fontSize = 11.sp,
                                color = GymTextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymAccentGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = summary.exerciseName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GymAccentGreen
                            )
                        }
                    }
                }
            } else if (summary != null && summary.best1Rm > 0.0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = GymIcons.Vectors.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "ЛИЧНЫЙ РЕКОРД (PR)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700),
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "${summary.best1Rm} кг",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GymTextPrimary
                            )
                            Text(
                                text = "из сета ${summary.bestWeight} кг × ${summary.bestReps} повт.",
                                fontSize = 11.sp,
                                color = GymTextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymAccentGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = summary.exerciseName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GymAccentGreen
                            )
                        }
                    }
                }

                Text(
                    text = "График 1RM во времени",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GymTextPrimary
                )

                OneRepMaxCanvasLineChart(trendPoints = summary.trendPoints)

                val dateFormat = SimpleDateFormat("d MMM yyyy", Locale("ru"))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    summary.records.takeLast(4).reversed().forEach { record ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymDarkSurfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (record.isPr) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Рекорд",
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = dateFormat.format(Date(record.workoutDate)),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = GymTextPrimary
                                    )
                                    Text(
                                        text = "${record.weight} кг × ${record.reps} повт.",
                                        fontSize = 11.sp,
                                        color = GymTextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "1RM: ${record.estimated1Rm} кг",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (record.isPr) Color(0xFFFFD700) else GymAccentBlue
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "По этому упражнению еще нет завершенных рабочих сетов.",
                        color = GymTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OneRepMaxCanvasLineChart(trendPoints: List<OneRmTrendPoint>) {
    if (trendPoints.isEmpty()) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GymDarkBackground.copy(alpha = 0.7f))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val min1Rm = trendPoints.minOf { it.estimated1Rm } * 0.9
            val max1Rm = trendPoints.maxOf { it.estimated1Rm } * 1.1
            val range = if (max1Rm > min1Rm) (max1Rm - min1Rm).toFloat() else 1f

            val stepX = if (trendPoints.size > 1) width / (trendPoints.size - 1) else width / 2

            val gridLinesCount = 3
            for (i in 0..gridLinesCount) {
                val y = height * (i.toFloat() / gridLinesCount)
                drawLine(
                    color = GymDarkSurfaceVariant,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            }

            val linePath = Path()
            val fillPath = Path()

            trendPoints.forEachIndexed { index, point ->
                val x = if (trendPoints.size == 1) width / 2 else index * stepX
                val normalizedY = ((point.estimated1Rm - min1Rm) / range).toFloat()
                val y = height - (normalizedY * height).coerceIn(0f, height)

                if (index == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }

                if (index == trendPoints.lastIndex) {
                    fillPath.lineTo(x, height)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GymAccentGreen.copy(alpha = 0.35f),
                        GymAccentBlue.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = linePath,
                color = GymAccentGreen,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            trendPoints.forEachIndexed { index, point ->
                val x = if (trendPoints.size == 1) width / 2 else index * stepX
                val normalizedY = ((point.estimated1Rm - min1Rm) / range).toFloat()
                val y = height - (normalizedY * height).coerceIn(0f, height)

                if (point.isPersonalRecord) {
                    drawCircle(
                        color = Color(0xFFFFD700).copy(alpha = 0.3f),
                        radius = 8.dp.toPx(),
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color(0xFFFFD700),
                        radius = 4.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                } else {
                    drawCircle(
                        color = GymAccentBlue,
                        radius = 3.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
// [END:TASK-024]
