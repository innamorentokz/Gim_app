package com.gym.feature.onboarding.settings.components

import com.gym.core.ui.icon.GymIcons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated equipment calibration cards (Dumbbell, Cable, Barbell)
@Composable
fun DumbbellConfigCard(
    dumbbellThreshold: Double,
    dumbbellSmallStep: Double,
    dumbbellHeavyStep: Double,
    onThresholdChange: (Double) -> Unit
) {
    EquipmentConfigCard(
        title = "Гантельный ряд",
        subtitle = "Градация шага веса легких и тяжелых гантелей"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Порог легких гантелей: ${dumbbellThreshold.toInt()} кг", color = GymTextPrimary)
            }
            Slider(
                value = dumbbellThreshold.toFloat(),
                onValueChange = { onThresholdChange(it.toDouble()) },
                valueRange = 6f..14f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = GymAccentGreen,
                    activeTrackColor = GymAccentGreen
                )
            )

            Text("Шаг до ${dumbbellThreshold.toInt()} кг: $dumbbellSmallStep кг (1, 2, 3...)", color = GymTextSecondary, fontSize = 13.sp)
            Text("Шаг свыше ${dumbbellThreshold.toInt()} кг: $dumbbellHeavyStep кг (12, 14, 16...)", color = GymTextSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
fun CableConfigCard(
    cableStep: Double,
    onStepSelect: (Double) -> Unit
) {
    EquipmentConfigCard(
        title = "Блочные тренажеры (Cables / Stacks)",
        subtitle = "Шаг пластин в грузоблочных тренажерах"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Текущий шаг грузоблока: $cableStep кг", color = GymTextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepChip(label = "2.5 кг", isSelected = cableStep == 2.5) { onStepSelect(2.5) }
                StepChip(label = "5.0 кг", isSelected = cableStep == 5.0) { onStepSelect(5.0) }
                StepChip(label = "1.25 кг (с микроплиткой)", isSelected = cableStep == 1.25) { onStepSelect(1.25) }
            }
        }
    }
}

@Composable
fun BarbellConfigCard(
    barWeight: Double,
    minPlatesPair: Double,
    onBarWeightSelect: (Double) -> Unit,
    onPlatesPairSelect: (Double) -> Unit
) {
    EquipmentConfigCard(
        title = "Штанги и диски (Barbell)",
        subtitle = "Базовый вес грифа и минимальный шаг блинов"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Вес грифа: ${barWeight.toInt()} кг", color = GymTextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepChip(label = "20 кг (Мужской)", isSelected = barWeight == 20.0) { onBarWeightSelect(20.0) }
                StepChip(label = "15 кг (Женский)", isSelected = barWeight == 15.0) { onBarWeightSelect(15.0) }
                StepChip(label = "10 кг (EZ-гриф)", isSelected = barWeight == 10.0) { onBarWeightSelect(10.0) }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text("Минимальный шаг блинов на сторону: ${minPlatesPair / 2.0} кг (шаг штанги $minPlatesPair кг)", color = GymTextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepChip(label = "2 x 1.25 кг (шаг 2.5)", isSelected = minPlatesPair == 2.5) { onPlatesPairSelect(2.5) }
                StepChip(label = "2 x 0.5 кг (микродиски, шаг 1.0)", isSelected = minPlatesPair == 1.0) { onPlatesPairSelect(1.0) }
            }
        }
    }
}

@Composable
fun EquipmentConfigCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // [AI-TASK:TASK-033] Tactical Iron Hex Equipment Calibration Badge
                Icon(
                    painter = painterResource(GymIcons.EquipmentTune),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
            }
            Text(text = subtitle, fontSize = 12.sp, color = GymTextSecondary)
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun StepChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label, fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = GymAccentGreen,
            selectedLabelColor = GymDarkBackground,
            containerColor = GymDarkSurfaceVariant,
            labelColor = GymTextPrimary
        )
    )
}
// [END:TASK-024]
