package com.gym.feature.analytics.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.BodyMeasurement
import com.gym.core.model.BodyMeasurementDeltas
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentAmber
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [AI-TASK:TASK-042] Секция антропометрии, состава тела и динамики объемов атлета.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyMeasurementsSection(
    measurements: List<BodyMeasurement>,
    latestMeasurement: BodyMeasurement?,
    deltas: BodyMeasurementDeltas?,
    bodyFatPercentage: Double?,
    leanBodyMassKg: Double?,
    waistToHipRatio: Double?,
    onOpenLogDialog: () -> Unit,
    onDeleteMeasurement: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Заголовок и кнопка добавления
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Антропометрия и объемы",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                    Text(
                        text = "Рекомпозиция, обхваты тела и расчет % жира",
                        fontSize = 11.sp,
                        color = GymTextSecondary
                    )
                }

                Button(
                    onClick = onOpenLogDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Замерить",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Замер",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            if (latestMeasurement == null) {
                // Пустое состояние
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
                            text = "💡 Зачем измерять объемы, а не только вес?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GymAccentBlue
                        )
                        Text(
                            text = "При силовых тренировках вес на весах часто стоит на месте из-за рекомпозиции: жир сжигается, а мышечная масса растет. Замеры талии, груди и бицепса покажут реальный прогресс трансформации тела.",
                            fontSize = 11.sp,
                            color = GymTextSecondary
                        )
                    }
                }
            } else {
                // 1. Карточки рекомпозиции (US Navy % жира, Сухая масса LBM, WHR)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (bodyFatPercentage != null) {
                        MetricCard(
                            label = "% Жира (Navy)",
                            value = "$bodyFatPercentage%",
                            subtext = "по шее и талии",
                            accentColor = if (bodyFatPercentage < 18.0) GymAccentGreen else GymAccentAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (leanBodyMassKg != null) {
                        MetricCard(
                            label = "Сухая масса (LBM)",
                            value = "$leanBodyMassKg кг",
                            subtext = "мышцы и скелет",
                            accentColor = GymAccentBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (waistToHipRatio != null) {
                        MetricCard(
                            label = "Талия / Таз",
                            value = "$waistToHipRatio",
                            subtext = if (waistToHipRatio < 0.90) "в норме" else "внимание",
                            accentColor = if (waistToHipRatio < 0.90) GymAccentGreen else GymAccentAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Сетка ключевых замеров с дельтами
                Text(
                    text = "Текущие обхваты тела и дельта:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GymTextPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    latestMeasurement.weightKg?.let {
                        GirthChip(name = "Вес", value = "$it кг", delta = deltas?.weightDeltaKg, isShrinkingGood = true)
                    }
                    latestMeasurement.waistCm?.let {
                        GirthChip(name = "Талия", value = "$it см", delta = deltas?.waistDeltaCm, isShrinkingGood = true)
                    }
                    latestMeasurement.chestCm?.let {
                        GirthChip(name = "Грудь", value = "$it см", delta = deltas?.chestDeltaCm, isShrinkingGood = false)
                    }
                    latestMeasurement.bicepsCm?.let {
                        GirthChip(name = "Бицепс", value = "$it см", delta = deltas?.bicepsDeltaCm, isShrinkingGood = false)
                    }
                    latestMeasurement.thighCm?.let {
                        GirthChip(name = "Бедро", value = "$it см", delta = deltas?.thighDeltaCm, isShrinkingGood = false)
                    }
                    latestMeasurement.hipsCm?.let {
                        GirthChip(name = "Таз", value = "$it см", delta = deltas?.hipsDeltaCm, isShrinkingGood = true)
                    }
                    latestMeasurement.neckCm?.let {
                        GirthChip(name = "Шея", value = "$it см", delta = deltas?.neckDeltaCm, isShrinkingGood = false)
                    }
                    latestMeasurement.calvesCm?.let {
                        GirthChip(name = "Икры", value = "$it см", delta = deltas?.calvesDeltaCm, isShrinkingGood = false)
                    }
                }

                // 3. Последние записи замеров
                val dateFormat = SimpleDateFormat("d MMMM yyyy", Locale("ru"))
                Text(
                    text = "История замеров (${measurements.size}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GymTextPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    measurements.take(3).forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymDarkSurfaceVariant.copy(alpha = 0.6f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = dateFormat.format(Date(m.dateMillis)),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GymTextPrimary
                                )
                                val summary = buildString {
                                    m.weightKg?.let { append("Вес: $it кг; ") }
                                    m.waistCm?.let { append("Талия: $it см; ") }
                                    m.bicepsCm?.let { append("Рука: $it см; ") }
                                    m.chestCm?.let { append("Грудь: $it см") }
                                }
                                Text(
                                    text = summary.ifBlank { "Замер зафиксирован" },
                                    fontSize = 10.sp,
                                    color = GymTextSecondary
                                )
                            }

                            IconButton(
                                onClick = { onDeleteMeasurement(m.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Удалить",
                                    tint = GymAccentRed.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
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
private fun MetricCard(
    label: String,
    value: String,
    subtext: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = label, fontSize = 10.sp, color = GymTextSecondary, maxLines = 1)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
            Text(text = subtext, fontSize = 9.sp, color = GymTextSecondary)
        }
    }
}

@Composable
private fun GirthChip(
    name: String,
    value: String,
    delta: Double?,
    isShrinkingGood: Boolean
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GymDarkSurfaceVariant)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "$name:", fontSize = 11.sp, color = GymTextSecondary)
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
            if (delta != null && delta != 0.0) {
                val isPositive = delta > 0.0
                val sign = if (isPositive) "+" else ""
                val isGood = if (isShrinkingGood) !isPositive else isPositive
                val deltaColor = if (isGood) GymAccentGreen else GymAccentAmber
                Text(
                    text = "($sign$delta)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = deltaColor
                )
            }
        }
    }
}
