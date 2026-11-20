package com.gym.feature.onboarding.ui.components

import com.gym.core.ui.icon.GymIcons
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Gender
import com.gym.core.model.UserRole
import com.gym.core.ui.component.GymBrandGraphicBanner
import com.gym.core.ui.component.GymBrandHeroBanner
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymSurfaceBorder
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Step 0 of Onboarding (Role, Name, Gender, Age)
@Composable
fun PersonalInfoStep(
    name: String,
    gender: Gender,
    age: Int,
    role: UserRole,
    onNameChange: (String) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onAgeChange: (Int) -> Unit,
    onRoleChange: (UserRole) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        GymBrandGraphicBanner(
            modifier = Modifier.fillMaxWidth()
        )

        GymBrandHeroBanner(
            modifier = Modifier.fillMaxWidth(),
            title = "THE IRON APEX",
            subtitle = if (role == UserRole.COACH) "Кабинет наставника и ведение подопечных" else "Персональный профиль атлета и калибровка прогрессии"
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ваша роль в приложении",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GymTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(UserRole.ATHLETE, UserRole.COACH).forEach { r ->
                    val isSelected = role == r
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) GymDarkSurfaceVariant else GymDarkSurface)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) GymAccentGreen else GymSurfaceBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onRoleChange(r) }
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (r == UserRole.ATHLETE) "🏋️ Атлет" else "📋 Тренер",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) GymAccentGreen else GymTextPrimary
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = GymAccentGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = r.descriptionRu,
                                fontSize = 11.sp,
                                color = GymTextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "👋 Добро пожаловать!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = GymTextPrimary
        )

        Text(
            text = if (role == UserRole.COACH) {
                "Настройте ваш профиль наставника для управления подопечными и назначения тренировочных программ."
            } else {
                "Расскажите немного о себе, чтобы тренировочные программы и алгоритм автопрогрессии были максимально точными."
            },
            fontSize = 15.sp,
            color = GymTextSecondary,
            lineHeight = 22.sp
        )

        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        val focusRequester = remember { FocusRequester() }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ваше имя или никнейм",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GymTextPrimary
            )
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = { Text("Введите имя", color = GymTextSecondary) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                ),
                trailingIcon = {
                    if (name.isNotBlank()) {
                        IconButton(onClick = { onNameChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Очистить",
                                tint = GymTextSecondary
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = GymTextPrimary,
                    unfocusedTextColor = GymTextPrimary,
                    focusedBorderColor = GymAccentGreen,
                    unfocusedBorderColor = GymDarkSurfaceVariant,
                    focusedContainerColor = GymDarkSurface,
                    unfocusedContainerColor = GymDarkSurface
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Пол",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GymTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Gender.entries.forEach { item ->
                    val isSelected = item == gender
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onGenderChange(item) }
                            .then(
                                if (isSelected) Modifier.border(2.dp, GymAccentGreen, RoundedCornerShape(12.dp))
                                else Modifier
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) GymDarkSurfaceVariant else GymDarkSurface
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (item == Gender.MALE) "♂ Мужской" else "♀ Женский",
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GymAccentGreen else GymTextPrimary
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Возраст (лет)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GymTextPrimary
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (age > 14) onAgeChange(age - 1) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GymDarkSurfaceVariant)
                        ) {
                            Icon(GymIcons.Vectors.Remove, contentDescription = "Меньше", tint = GymTextPrimary)
                        }

                        var ageInput by remember(age) { mutableStateOf(age.toString()) }
                        OutlinedTextField(
                            value = ageInput,
                            onValueChange = { newText ->
                                val digitsOnly = newText.filter { it.isDigit() }.take(3)
                                ageInput = digitsOnly
                                digitsOnly.toIntOrNull()?.let { num ->
                                    if (num in 10..100) {
                                        onAgeChange(num)
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = GymAccentGreen
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    val num = ageInput.toIntOrNull() ?: age
                                    val clamped = num.coerceIn(14, 95)
                                    onAgeChange(clamped)
                                    ageInput = clamped.toString()
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GymAccentGreen,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = GymDarkSurfaceVariant,
                                unfocusedContainerColor = GymDarkSurfaceVariant,
                                cursorColor = GymAccentGreen
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(96.dp)
                        )

                        IconButton(
                            onClick = { if (age < 95) onAgeChange(age + 1) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GymDarkSurfaceVariant)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Больше", tint = GymTextPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(18, 25, 35, 45, 55, 60, 70).forEach { presetAge ->
                            val isSelected = age == presetAge
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GymAccentGreen else GymDarkSurfaceVariant)
                                    .clickable { onAgeChange(presetAge) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$presetAge",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) GymDarkBackground else GymTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
// [END:TASK-024]
