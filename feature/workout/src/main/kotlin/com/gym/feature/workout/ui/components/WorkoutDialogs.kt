package com.gym.feature.workout.ui.components

import com.gym.core.ui.icon.GymIcons
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Equipment
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.model.Exercise
import com.gym.core.model.WorkoutSet
import com.gym.core.ui.component.ExerciseThumbnail
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated SetEditDialog and ReplaceExerciseDialog components
@Composable
fun SetEditDialog(
    set: WorkoutSet,
    equipment: Equipment = Equipment.BARBELL,
    equipmentProfile: EquipmentWeightProfile? = null,
    onDismiss: () -> Unit,
    onSave: (Double, Int) -> Unit,
    onDelete: () -> Unit
) {
    var weight by remember { mutableDoubleStateOf(set.weight) }
    var reps by remember { mutableIntStateOf(set.reps) }
    var weightText by remember { mutableStateOf(if (set.weight > 0) (if (set.weight % 1.0 == 0.0) set.weight.toInt().toString() else set.weight.toString()) else "") }
    var repsText by remember { mutableStateOf(if (set.reps > 0) set.reps.toString() else "") }

    val step = equipmentProfile?.getStepForWeight(weight) ?: when (equipment) {
        Equipment.DUMBBELL -> 1.0
        Equipment.BARBELL -> 2.5
        Equipment.CABLE, Equipment.MACHINE -> 2.5
        else -> 1.0
    }
    val stepLabel = if (step % 1.0 == 0.0) step.toInt().toString() else step.toString()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Text(
                text = "Подход #${set.setNumber} (${equipment.displayNameRu})",
                fontWeight = FontWeight.Bold,
                color = GymTextPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Вес снаряда (кг) [шаг: $stepLabel кг]:", fontSize = 13.sp, color = GymTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GymDarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                weight = (weight - step).coerceAtLeast(0.0)
                                weightText = if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text("-$stepLabel", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GymTextPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = weightText,
                        onValueChange = {
                            weightText = it
                            weight = it.toDoubleOrNull() ?: weight
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.width(130.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GymTextPrimary,
                            unfocusedTextColor = GymTextPrimary,
                            focusedBorderColor = GymAccentGreen,
                            unfocusedBorderColor = GymDarkSurfaceVariant
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GymDarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                weight = (weight + step).coerceAtLeast(0.0)
                                weightText = if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text("+$stepLabel", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GymAccentGreen)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Количество повторений:", fontSize = 13.sp, color = GymTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GymDarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                reps = (reps - 1).coerceAtLeast(0)
                                repsText = reps.toString()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(GymIcons.Vectors.Remove, contentDescription = null, tint = GymTextPrimary, modifier = Modifier.size(24.dp))
                        }
                    }

                    OutlinedTextField(
                        value = repsText,
                        onValueChange = {
                            repsText = it
                            reps = it.toIntOrNull() ?: reps
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(130.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GymTextPrimary,
                            unfocusedTextColor = GymTextPrimary,
                            focusedBorderColor = GymAccentGreen,
                            unfocusedBorderColor = GymDarkSurfaceVariant
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GymDarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                reps += 1
                                repsText = reps.toString()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = GymAccentGreen, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(weight, reps) },
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
            ) {
                Text("Сохранить", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Удалить подход", color = GymAccentRed)
                }
                TextButton(onClick = onDismiss) {
                    Text("Отмена", color = GymTextSecondary)
                }
            }
        }
    )
}

@Composable
fun ReplaceExerciseDialog(
    currentExercise: Exercise,
    allExercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSelect: (Exercise) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterSameMuscleOnly by remember { mutableStateOf(true) }

    val filteredList = remember(searchQuery, filterSameMuscleOnly, allExercises, currentExercise) {
        allExercises.filter { ex ->
            ex.id != currentExercise.id &&
            (!filterSameMuscleOnly || ex.primaryMuscleGroup == currentExercise.primaryMuscleGroup) &&
            (searchQuery.isBlank() || ex.name.contains(searchQuery, ignoreCase = true))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Column {
                Text(
                    text = "Заменить упражнение",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GymTextPrimary
                )
                Text(
                    text = "Текущее: ${currentExercise.name} (${currentExercise.primaryMuscleGroup.displayNameRu})",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterSameMuscleOnly,
                        onClick = { filterSameMuscleOnly = true },
                        label = { Text(currentExercise.primaryMuscleGroup.displayNameRu, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GymAccentGreen,
                            selectedLabelColor = GymDarkBackground,
                            containerColor = GymDarkSurfaceVariant,
                            labelColor = GymTextSecondary
                        )
                    )
                    FilterChip(
                        selected = !filterSameMuscleOnly,
                        onClick = { filterSameMuscleOnly = false },
                        label = { Text("Все группы", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GymAccentGreen,
                            selectedLabelColor = GymDarkBackground,
                            containerColor = GymDarkSurfaceVariant,
                            labelColor = GymTextSecondary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск упражнения...", color = GymTextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = GymTextPrimary,
                        unfocusedTextColor = GymTextPrimary,
                        focusedBorderColor = GymAccentGreen,
                        unfocusedBorderColor = GymDarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Упражнения не найдены", color = GymTextSecondary, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredList, key = { it.id }) { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GymDarkSurfaceVariant.copy(alpha = 0.5f))
                                    .clickable { onSelect(ex) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumbnail(
                                    thumbnailUrl = ex.thumbnailUrl,
                                    gifUrl = ex.gifUrl,
                                    primaryMuscleGroup = ex.primaryMuscleGroup,
                                    equipment = ex.equipment,
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    contentDescription = ex.name
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = GymTextPrimary
                                    )
                                    Text(
                                        text = "${ex.primaryMuscleGroup.displayNameRu} • ${ex.equipment.displayNameRu}",
                                        fontSize = 11.sp,
                                        color = GymTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = GymTextSecondary)
            }
        }
    )
}
// [END:TASK-024]
