package com.gym.feature.onboarding.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Restore JSON, Privacy Policy, and Terms of Service dialogs
@Composable
fun RestoreJsonDialog(
    restoreJsonInput: String,
    importStatusMessage: String?,
    onInputChange: (String) -> Unit,
    onConfirmRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Text("Восстановление из JSON", fontWeight = FontWeight.Bold, color = GymTextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Вставьте содержимое JSON-файла резервной копии для восстановления базы тренировок:",
                    fontSize = 13.sp,
                    color = GymTextSecondary
                )

                OutlinedTextField(
                    value = restoreJsonInput,
                    onValueChange = onInputChange,
                    placeholder = { Text("Вставьте JSON здесь...", color = GymTextSecondary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = GymTextPrimary,
                        unfocusedTextColor = GymTextPrimary,
                        focusedBorderColor = GymAccentGreen,
                        unfocusedBorderColor = GymDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                importStatusMessage?.let { status ->
                    Text(status, color = GymAccentGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmRestore,
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
            ) {
                Text("Восстановить", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = GymTextSecondary)
            }
        }
    )
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Text("Политика конфиденциальности", color = GymTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. Принцип Offline-First",
                    fontWeight = FontWeight.Bold,
                    color = GymAccentGreen,
                    fontSize = 14.sp
                )
                Text(
                    text = "The Iron Apex разработан по принципу нулевого сбора персональных данных. Все ваши тренировочные логи, шаблоны, рабочие веса и профили хранятся исключительно на вашем устройстве в локальной базе Room SQLite.",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "2. Безопасность и бэкапы",
                    fontWeight = FontWeight.Bold,
                    color = GymAccentGreen,
                    fontSize = 14.sp
                )
                Text(
                    text = "Экспорт данных (JSON/CSV) осуществляется только по вашей прямой команде через системный Android Share Sheet. Мы не передаем тренировочные дневники сторонним серверам или рекламным сетям.",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "3. Видеозаписи подходов",
                    fontWeight = FontWeight.Bold,
                    color = GymAccentGreen,
                    fontSize = 14.sp
                )
                Text(
                    text = "Медиафайлы разбора техники сохраняются в изолированном защищенном хранилище приложения на вашем телефоне.",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
            ) {
                Text("Понятно", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun TermsOfServiceDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GymDarkSurface,
        title = {
            Text("Условия использования (Terms)", color = GymTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. Ответственность за здоровье",
                    fontWeight = FontWeight.Bold,
                    color = GymAccentGreen,
                    fontSize = 14.sp
                )
                Text(
                    text = "Силовые тренировки с тяжелыми снарядами сопряжены с риском травм. Перед началом высокоинтенсивных тренировок проконсультируйтесь с врачом. Всегда соблюдайте правила безопасности и используйте страховочные упоры.",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "2. Алгоритмы автопрогрессии и RPE",
                    fontWeight = FontWeight.Bold,
                    color = GymAccentGreen,
                    fontSize = 14.sp
                )
                Text(
                    text = "Калькуляторы 1RM, подбора блинов и рекомендации шага весов носят вспомогательный расчетный характер. Окончательное решение о рабочем весе принимает атлет по самочувствию.",
                    fontSize = 12.sp,
                    color = GymTextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen)
            ) {
                Text("Принимаю", color = GymDarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    )
}
// [END:TASK-024]
