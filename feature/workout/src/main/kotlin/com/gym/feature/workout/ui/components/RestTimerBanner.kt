package com.gym.feature.workout.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.ui.icon.GymIcons
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.workout.RestTimerState

// [START:TASK-024] Isolated RestTimerBanner component
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestTimerBanner(
    timerState: RestTimerState,
    onAdjust: (Int) -> Unit,
    onSetTime: (Int) -> Unit,
    onSkip: () -> Unit
) {
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", mins, secs)
    val progress = if (timerState.totalSeconds > 0) {
        timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat()
    } else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(GymAccentBlue.copy(alpha = 0.5f)))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painter = painterResource(GymIcons.Timer), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Отдых между подходами:", fontSize = 13.sp, color = GymTextSecondary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timeFormatted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymAccentBlue,
                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onSkip, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Пропустить",
                            tint = GymTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = GymAccentBlue,
                trackColor = GymDarkSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = false,
                    onClick = { onAdjust(-15) },
                    label = { Text("-15с", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(containerColor = GymDarkSurfaceVariant, labelColor = GymTextPrimary)
                )
                FilterChip(
                    selected = false,
                    onClick = { onAdjust(30) },
                    label = { Text("+30с", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(containerColor = GymDarkSurfaceVariant, labelColor = GymTextPrimary)
                )
                listOf(60, 90, 120, 180).forEach { sec ->
                    FilterChip(
                        selected = timerState.totalSeconds == sec,
                        onClick = { onSetTime(sec) },
                        label = { Text("${sec}с", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GymAccentBlue,
                            selectedLabelColor = GymDarkBackground,
                            containerColor = GymDarkSurfaceVariant,
                            labelColor = GymTextSecondary
                        )
                    )
                }
            }
        }
    }
}
// [END:TASK-024]
