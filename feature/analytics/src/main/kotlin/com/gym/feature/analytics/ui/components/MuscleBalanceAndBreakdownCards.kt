package com.gym.feature.analytics.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.BalanceStatus
import com.gym.core.model.MuscleCategory
import com.gym.core.model.MuscleGroupBalance
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.analytics.MuscleCategoryVolume

// [START:TASK-024] Isolated MuscleGroupBalanceCard & MuscleVolumeBreakdownCard components
@Composable
fun MuscleGroupBalanceCard(
    balance: MuscleGroupBalance,
    balanceActionMessage: String? = null,
    onAutoBalanceClick: (BalanceStatus) -> Unit = {},
    onDismissMessage: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Баланс нагрузок (Push / Pull / Legs)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(end = 8.dp),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                val (badgeBg, badgeText) = when (balance.balanceStatus) {
                    BalanceStatus.OPTIMAL -> Pair(GymAccentGreen.copy(alpha = 0.2f), GymAccentGreen)
                    BalanceStatus.PUSH_DOMINANT -> Pair(Color(0xFFFF9100).copy(alpha = 0.2f), Color(0xFFFF9100))
                    BalanceStatus.PULL_DEFICIT, BalanceStatus.LEGS_DEFICIT -> Pair(Color(0xFFFF5252).copy(alpha = 0.2f), Color(0xFFFF5252))
                    BalanceStatus.NEEDS_MORE_DATA -> Pair(GymDarkSurfaceVariant, GymTextSecondary)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = balance.balanceStatus.titleRu,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(GymDarkSurfaceVariant)
            ) {
                if (balance.pushPercentage > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(balance.pushPercentage)
                            .background(GymAccentBlue)
                    )
                }
                if (balance.pullPercentage > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(balance.pullPercentage)
                            .background(Color(0xFFB388FF))
                    )
                }
                if (balance.legsPercentage > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(balance.legsPercentage)
                            .background(Color(0xFFFF5252))
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(GymAccentBlue, CircleShape))
                    Text(text = "Push: ${balance.pushPercentage}%", fontSize = 11.sp, color = GymTextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFB388FF), CircleShape))
                    Text(text = "Pull: ${balance.pullPercentage}%", fontSize = 11.sp, color = GymTextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFF5252), CircleShape))
                    Text(text = "Legs: ${balance.legsPercentage}%", fontSize = 11.sp, color = GymTextSecondary)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(GymDarkSurfaceVariant)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = GymAccentBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = balance.recommendation,
                        fontSize = 11.sp,
                        color = GymTextPrimary,
                        lineHeight = 16.sp
                    )
                }
            }

            // [START:TASK-019] Adaptive muscle group plan balancing UI banner and action
            AnimatedVisibility(
                visible = balanceActionMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (balanceActionMessage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = GymAccentGreen.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = GymAccentGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = balanceActionMessage,
                                    fontSize = 11.sp,
                                    color = GymTextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = onDismissMessage,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = GymTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (balanceActionMessage == null && (
                balance.balanceStatus == BalanceStatus.LEGS_DEFICIT ||
                balance.balanceStatus == BalanceStatus.PULL_DEFICIT ||
                balance.balanceStatus == BalanceStatus.PUSH_DOMINANT
            )) {
                Button(
                    onClick = { onAutoBalanceClick(balance.balanceStatus) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GymAccentGreen.copy(alpha = 0.2f),
                        contentColor = GymAccentGreen
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(GymAccentGreen.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = GymIcons.Vectors.AutoAwesome,
                                contentDescription = null,
                                tint = GymAccentGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Сбалансировать план на след. цикл",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GymAccentGreen
                            )
                            Text(
                                text = "Добавит +1 подход на отстающие группы мышц в шаблонах",
                                fontSize = 10.sp,
                                color = GymTextSecondary
                            )
                        }
                    }
                }
            }
            // [END:TASK-019]
        }
    }
}

@Composable
fun MuscleVolumeBreakdownCard(breakdown: List<MuscleCategoryVolume>) {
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
                Text(
                    text = "Распределение по мышцам",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
                Icon(
                    imageVector = GymIcons.Vectors.BarChart,
                    contentDescription = null,
                    tint = GymAccentBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (breakdown.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Завершите тренировку, чтобы увидеть баланс нагрузок по группам мышц.",
                        color = GymTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                breakdown.forEach { item ->
                    MuscleProgressRow(item = item)
                }
            }
        }
    }
}

@Composable
private fun MuscleProgressRow(item: MuscleCategoryVolume) {
    val barColor = when (item.category) {
        MuscleCategory.CHEST -> GymAccentBlue
        MuscleCategory.BACK -> Color(0xFFB388FF)
        MuscleCategory.LEGS -> Color(0xFFFF5252)
        MuscleCategory.SHOULDERS -> Color(0xFFFFD700)
        MuscleCategory.BICEPS, MuscleCategory.TRICEPS -> GymAccentGreen
        MuscleCategory.CORE -> Color(0xFFFF9100)
        MuscleCategory.OTHER -> Color(0xFF90A4AE)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(GymIcons.iconForCategory(item.category)),
                    contentDescription = item.category.displayNameRu,
                    tint = barColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = item.category.displayNameRu,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GymTextPrimary
                )
                Text(
                    text = "· ${item.percentage}%",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )
            }
            Text(
                text = "${item.volumeKg.toInt()} кг (${item.setsCount} п.)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GymTextSecondary
            )
        }

        LinearProgressIndicator(
            progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = GymDarkSurfaceVariant,
        )
    }
}
// [END:TASK-024]
