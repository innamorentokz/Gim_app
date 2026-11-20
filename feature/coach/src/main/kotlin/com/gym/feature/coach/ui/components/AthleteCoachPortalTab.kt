package com.gym.feature.coach.ui.components

import com.gym.core.ui.icon.GymIcons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Athlete Coach Portal Tab component
@Composable
fun AthleteCoachPortalTab(
    linkedCoachCode: String?,
    inviteCodeInput: String,
    inviteFeedbackMessage: String?,
    onInviteCodeChange: (String) -> Unit,
    onLinkCoachClick: () -> Unit,
    onUnlinkCoachClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(GymIcons.Vectors.FitnessCenter, contentDescription = null, tint = GymAccentGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ваш персональный тренер",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GymTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (linkedCoachCode.isNullOrBlank()) {
                        Text(
                            text = "Привяжите аккаунт вашего фитнес-тренера по 6-значному инвайт-коду, чтобы получать индивидуальные программы тренировок и видеоразбор техники подходов.",
                            fontSize = 13.sp,
                            color = GymTextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = inviteCodeInput,
                            onValueChange = onInviteCodeChange,
                            placeholder = { Text("Например: APEX77", color = GymTextSecondary) },
                            label = { Text("Инвайт-код тренера", color = GymAccentGreen) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GymTextPrimary,
                                unfocusedTextColor = GymTextPrimary,
                                focusedBorderColor = GymAccentGreen,
                                unfocusedBorderColor = GymDarkSurfaceVariant
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        inviteFeedbackMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(msg, color = GymAccentGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onLinkCoachClick,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Привязать тренера", color = GymDarkBackground, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Статус: Активен", color = GymAccentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Код тренера: $linkedCoachCode", color = GymTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            }

                            TextButton(onClick = onUnlinkCoachClick) {
                                Text("Отвязать", color = GymAccentRed, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = GymDarkSurfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Назначенная программа тренировок:", fontSize = 12.sp, color = GymTextSecondary)
                                Text("Сплит Верх / Низ (Upper / Lower)", fontWeight = FontWeight.Bold, color = GymAccentGreen, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Целевой RPE: 8.0 - 8.5 (1-2 повтора в запасе)", fontSize = 12.sp, color = GymTextPrimary)
                                Text("Заметка тренера: 'Соблюдай паузу 1 секунду в нижней точке жима'", fontSize = 11.sp, color = GymTextSecondary)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(GymIcons.Vectors.Videocam, contentDescription = null, tint = GymAccentBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Видеоаудит подходов",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GymTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Вы можете прикреплять видеозаписи подходов прямо во время тренировки. Тренер проверит углы в суставах, траекторию снаряда и выставит оценку с голосовыми или текстовыми подсказками.",
                        fontSize = 13.sp,
                        color = GymTextSecondary
                    )
                }
            }
        }
    }
}
// [END:TASK-024]
