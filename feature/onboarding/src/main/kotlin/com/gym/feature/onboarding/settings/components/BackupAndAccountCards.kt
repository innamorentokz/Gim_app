package com.gym.feature.onboarding.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.UserProfile
import com.gym.core.model.UserRole
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Backup/Restore, Account/Role, and Legal cards for EquipmentSettingsScreen
@Composable
fun BackupRestoreSectionCard(
    onExportJsonClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onOpenRestoreDialogClick: () -> Unit,
    onExportTelemetryClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(GymIcons.DatabaseBackup),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = GymAccentGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Резервное копирование и экспорт",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
            }
            Text(
                text = "Сохранение всех тренировок и шаблонов на телефон или в облако",
                fontSize = 12.sp,
                color = GymTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportJsonClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(GymIcons.Vectors.FileUpload, contentDescription = null, tint = GymAccentGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Бэкап JSON", fontSize = 12.sp, color = GymTextPrimary)
                }

                Button(
                    onClick = onExportCsvClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(GymIcons.Vectors.FileDownload, contentDescription = null, tint = GymAccentBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Таблица CSV", fontSize = 12.sp, color = GymTextPrimary)
                }
            }

            if (onExportTelemetryClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onExportTelemetryClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(GymIcons.Vectors.EventNote, contentDescription = null, tint = GymAccentBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Журнал телеметрии для AI (JSONL)", fontSize = 12.sp, color = GymTextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onOpenRestoreDialogClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Восстановить данные из бэкапа", color = GymAccentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun AccountAuthSectionCard(
    userProfile: UserProfile?,
    onNavigateToAuth: () -> Unit,
    onSignOutClick: () -> Unit,
    onSwitchRole: (UserRole) -> Unit
) {
    val isGuest = userProfile?.isGuest != false
    val currentRole = userProfile?.role ?: UserRole.ATHLETE

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // [AI-TASK:TASK-033] Tactical Iron Hex Profile Badge
                Icon(
                    painter = painterResource(GymIcons.Profile),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Аккаунт и авторизация",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isGuest) "Гостевой режим (Офлайн)" else "Личный аккаунт",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GymTextPrimary
                    )
                    Text(
                        text = if (isGuest) "Локальная база данных (SQLite Room)" else (userProfile?.email ?: "Авторизован"),
                        fontSize = 12.sp,
                        color = if (isGuest) GymTextSecondary else GymAccentGreen
                    )
                }

                Button(
                    onClick = {
                        if (isGuest) onNavigateToAuth() else onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGuest) GymAccentGreen else GymDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isGuest) "Войти" else "Выйти",
                        color = if (isGuest) GymDarkBackground else GymTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (currentRole == UserRole.COACH && !userProfile?.coachInviteCode.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(GymDarkSurfaceVariant)
                        .border(1.dp, GymAccentGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Инвайт-код для подопечных:", fontSize = 11.sp, color = GymTextSecondary)
                        Text(userProfile?.coachInviteCode ?: "", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GymAccentGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Текущая роль в приложении:",
                fontSize = 13.sp,
                color = GymTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepChip(
                    label = "🏋️ Атлет",
                    isSelected = currentRole == UserRole.ATHLETE
                ) {
                    onSwitchRole(UserRole.ATHLETE)
                }

                StepChip(
                    label = "👔 Тренер (CRM)",
                    isSelected = currentRole == UserRole.COACH
                ) {
                    onSwitchRole(UserRole.COACH)
                }
            }
        }
    }
}

@Composable
fun LegalInfoSectionCard(
    onOpenPrivacyClick: () -> Unit,
    onOpenTermsClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(GymIcons.Vectors.Shield, contentDescription = null, tint = GymAccentBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "The Iron Apex v1.0.0 (Release)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Безопасный трекинг тренировок. Все данные принадлежат вам и хранятся локально.",
                fontSize = 12.sp,
                color = GymTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenPrivacyClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Конфиденциальность", fontSize = 11.sp, color = GymTextPrimary)
                }

                Button(
                    onClick = onOpenTermsClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Условия сервиса", fontSize = 11.sp, color = GymTextPrimary)
                }
            }
        }
    }
}
// [END:TASK-024]
