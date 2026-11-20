package com.gym.feature.onboarding.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Step 1 of Onboarding (Height, Weight, BMI Summary)
@Composable
fun AnthropometryStep(
    heightCm: Float,
    weightKg: Float,
    bmi: Float,
    onHeightChange: (Float) -> Unit,
    onWeightChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "📏 Параметры тела",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = GymTextPrimary
        )

        Text(
            text = "Рост и вес используются для расчёта индекса массы тела (ИМТ) и корректной прогрессии нагрузок.",
            fontSize = 15.sp,
            color = GymTextSecondary,
            lineHeight = 22.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Рост", color = GymTextSecondary, fontSize = 14.sp)
                    Text(
                        text = "${heightCm.toInt()} см",
                        color = GymAccentGreen,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = heightCm,
                    onValueChange = { onHeightChange(it) },
                    valueRange = 140f..220f,
                    colors = SliderDefaults.colors(
                        thumbColor = GymAccentGreen,
                        activeTrackColor = GymAccentGreen,
                        inactiveTrackColor = GymDarkSurfaceVariant
                    )
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Текущий вес", color = GymTextSecondary, fontSize = 14.sp)
                    Text(
                        text = "${String.format("%.1f", weightKg)} кг",
                        color = GymAccentGreen,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = weightKg,
                    onValueChange = { onWeightChange(it) },
                    valueRange = 40f..180f,
                    steps = 279,
                    colors = SliderDefaults.colors(
                        thumbColor = GymAccentGreen,
                        activeTrackColor = GymAccentGreen,
                        inactiveTrackColor = GymDarkSurfaceVariant
                    )
                )
            }
        }

        val (bmiCategory, bmiColor) = when {
            bmi < 18.5f -> "Недостаточный вес" to GymAccentBlue
            bmi < 25.0f -> "Нормальный вес" to GymAccentGreen
            bmi < 30.0f -> "Избыточный вес" to Color(0xFFF59E0B)
            else -> "Ожирение" to Color(0xFFEF4444)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, bmiColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Индекс массы тела (ИМТ)", fontSize = 13.sp, color = GymTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bmiCategory,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = bmiColor
                    )
                }
                Text(
                    text = String.format("%.1f", bmi),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = bmiColor
                )
            }
        }
    }
}
// [END:TASK-024]
