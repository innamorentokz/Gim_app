package com.gym.feature.analytics.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.BodyMeasurement
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

/**
 * [AI-TASK:TASK-042] Эргономичный диалог фиксации антропометрических замеров тела атлета.
 * Крупные поля ввода (>=48dp), валидация числовых значений и предзаполнение прошлых замеров.
 */
@Composable
fun LogMeasurementDialog(
    latestMeasurement: BodyMeasurement?,
    onDismiss: () -> Unit,
    onSave: (BodyMeasurement) -> Unit
) {
    var weightText by remember { mutableStateOf(latestMeasurement?.weightKg?.toString() ?: "") }
    var waistText by remember { mutableStateOf(latestMeasurement?.waistCm?.toString() ?: "") }
    var chestText by remember { mutableStateOf(latestMeasurement?.chestCm?.toString() ?: "") }
    var bicepsText by remember { mutableStateOf(latestMeasurement?.bicepsCm?.toString() ?: "") }
    var thighText by remember { mutableStateOf(latestMeasurement?.thighCm?.toString() ?: "") }
    var hipsText by remember { mutableStateOf(latestMeasurement?.hipsCm?.toString() ?: "") }
    var neckText by remember { mutableStateOf(latestMeasurement?.neckCm?.toString() ?: "") }
    var calvesText by remember { mutableStateOf(latestMeasurement?.calvesCm?.toString() ?: "") }
    var notesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Text(
                text = "📏 Замер параметров тела",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GymTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Введите текущие обхваты (см) и вес (кг). Данные сохраняются оффлайн и используются для расчета процента жира и сухой мышечной массы.",
                    fontSize = 11.sp,
                    color = GymTextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MeasurementInputField(
                        label = "Вес тела (кг)",
                        value = weightText,
                        onValueChange = { weightText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementInputField(
                        label = "Талия (см)",
                        value = waistText,
                        onValueChange = { waistText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MeasurementInputField(
                        label = "Грудь (см)",
                        value = chestText,
                        onValueChange = { chestText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementInputField(
                        label = "Бицепс / Рука (см)",
                        value = bicepsText,
                        onValueChange = { bicepsText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MeasurementInputField(
                        label = "Бедро / Нога (см)",
                        value = thighText,
                        onValueChange = { thighText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementInputField(
                        label = "Таз / Ягодицы (см)",
                        value = hipsText,
                        onValueChange = { hipsText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MeasurementInputField(
                        label = "Шея (см) [для % жира]",
                        value = neckText,
                        onValueChange = { neckText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementInputField(
                        label = "Икры / Голень (см)",
                        value = calvesText,
                        onValueChange = { calvesText = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Заметка / самочувствие", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = GymTextPrimary,
                        unfocusedTextColor = GymTextPrimary,
                        focusedBorderColor = GymAccentGreen,
                        unfocusedBorderColor = GymDarkSurfaceVariant
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val measurement = BodyMeasurement(
                        weightKg = weightText.toDoubleOrNull(),
                        waistCm = waistText.toDoubleOrNull(),
                        chestCm = chestText.toDoubleOrNull(),
                        bicepsCm = bicepsText.toDoubleOrNull(),
                        thighCm = thighText.toDoubleOrNull(),
                        hipsCm = hipsText.toDoubleOrNull(),
                        neckCm = neckText.toDoubleOrNull(),
                        calvesCm = calvesText.toDoubleOrNull(),
                        notes = notesText.ifBlank { null }
                    )
                    onSave(measurement)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
            ) {
                Text("Сохранить", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = GymTextSecondary)
            }
        }
    )
}

@Composable
private fun MeasurementInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.height(60.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = GymTextPrimary,
            unfocusedTextColor = GymTextPrimary,
            focusedBorderColor = GymAccentGreen,
            unfocusedBorderColor = GymDarkSurfaceVariant
        )
    )
}
