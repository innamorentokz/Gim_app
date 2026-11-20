package com.gym.feature.analytics.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.CompoundPrTrophy
import com.gym.core.model.WeeklyVolumePoint
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.analytics.AnalyticsTimeRange
import java.util.Locale

// [START:TASK-024] Isolated TimeRange, KPI, Weekly Volume BarChart, and PR Trophies components
@Composable
fun TimeRangeSelector(
    selectedRange: AnalyticsTimeRange,
    onSelectRange: (AnalyticsTimeRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnalyticsTimeRange.values().forEach { range ->
            val isSelected = range == selectedRange
            FilterChip(
                selected = isSelected,
                onClick = { onSelectRange(range) },
                label = {
                    Text(
                        text = range.titleRu,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = GymDarkSurface,
                    labelColor = GymTextSecondary,
                    selectedContainerColor = GymAccentBlue,
                    selectedLabelColor = Color.Black
                ),
                shape = RoundedCornerShape(20.dp),
                border = null
            )
        }
    }
}

@Composable
fun KpiSummaryCards(
    totalVolumeKg: Double,
    totalWorkouts: Int,
    totalSets: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KpiCard(
            modifier = Modifier.weight(1.3f),
            title = "Общий тоннаж",
            value = if (totalVolumeKg >= 1000.0) {
                String.format(Locale.US, "%.1f т", totalVolumeKg / 1000.0)
            } else {
                "${totalVolumeKg.toInt()} кг"
            },
            subtitle = "${totalVolumeKg.toInt()} кг суммарно",
            icon = GymIcons.Vectors.FitnessCenter,
            accentColor = GymAccentBlue
        )

        KpiCard(
            modifier = Modifier.weight(1f),
            title = "Тренировок",
            value = "$totalWorkouts",
            subtitle = "завершено",
            icon = Icons.Default.CheckCircle,
            accentColor = GymAccentGreen
        )

        KpiCard(
            modifier = Modifier.weight(1f),
            title = "Подходов",
            value = "$totalSets",
            subtitle = "рабочих сетов",
            icon = GymIcons.Vectors.Repeat,
            accentColor = Color(0xFFFFB300)
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = GymTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GymTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = GymTextSecondary
            )
        }
    }
}

@Composable
fun WeeklyVolumeCanvasCard(weeklyVolumeHistory: List<WeeklyVolumePoint>) {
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
                        text = "Динамика тоннажа по неделям",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                    Text(
                        text = "Объем поднятого веса за последние 4 недели",
                        fontSize = 11.sp,
                        color = GymTextSecondary
                    )
                }
                Icon(
                    imageVector = GymIcons.Vectors.BarChart,
                    contentDescription = null,
                    tint = GymAccentBlue,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (weeklyVolumeHistory.isEmpty() || weeklyVolumeHistory.all { it.totalVolumeKg == 0.0 }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Завершите тренировки за текущую неделю для построения гистограммы объема.",
                        color = GymTextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GymDarkBackground.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxVolume = (weeklyVolumeHistory.maxOf { it.totalVolumeKg } * 1.25).coerceAtLeast(100.0)
                        val barWidth = 28.dp.toPx()
                        val spacing = (size.width - (barWidth * weeklyVolumeHistory.size)) / (weeklyVolumeHistory.size + 1)

                        weeklyVolumeHistory.forEachIndexed { index, weekPoint ->
                            val left = spacing + index * (barWidth + spacing)
                            val barHeight = ((weekPoint.totalVolumeKg / maxVolume) * (size.height - 24.dp.toPx())).toFloat()
                            val top = size.height - barHeight - 16.dp.toPx()

                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(GymAccentBlue, GymAccentGreen)
                                ),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight.coerceAtLeast(4f)),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        weeklyVolumeHistory.forEach { point ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${point.totalVolumeKg.toInt()} кг",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GymAccentGreen
                                )
                                Text(
                                    text = point.weekLabel,
                                    fontSize = 9.sp,
                                    color = GymTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompoundHallOfFameSection(trophies: List<CompoundPrTrophy>) {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(GymIcons.TrophyHex),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Зал Славы (PR Trophies)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }
                    Text(
                        text = "Максимальные достижения в базовых движениях",
                        fontSize = 11.sp,
                        color = GymTextSecondary
                    )
                }
                Icon(
                    imageVector = GymIcons.Vectors.MilitaryTech,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(24.dp)
                )
            }

            if (trophies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Выполните жим, приседания или тягу, чтобы открыть трофеи зала славы.",
                        color = GymTextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                trophies.forEach { trophy ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = trophy.exerciseName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GymTextPrimary
                                )
                                Text(
                                    text = "Пиковый 1RM: ${trophy.best1Rm} кг",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFD700)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TrophyStatChip(label = "Макс. вес", value = "${trophy.maxWeight} кг × ${trophy.maxWeightReps}")
                                trophy.max3RepsWeight?.let {
                                    TrophyStatChip(label = "3RM", value = "$it кг")
                                }
                                trophy.max5RepsWeight?.let {
                                    TrophyStatChip(label = "5RM", value = "$it кг")
                                }
                                trophy.max10RepsWeight?.let {
                                    TrophyStatChip(label = "10RM", value = "$it кг")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrophyStatChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(GymDarkBackground)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, fontSize = 9.sp, color = GymTextSecondary)
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
        }
    }
}
// [END:TASK-024]
