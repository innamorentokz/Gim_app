package com.gym.feature.workout.ui

import com.gym.core.ui.icon.GymIcons
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.Workout
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymAccentRed
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymSurfaceBorder
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.workout.WorkoutEffect
import com.gym.feature.workout.WorkoutIntent
import com.gym.feature.workout.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// [START:TASK-024] Clean WorkoutHistoryScreen without direct BackupManager / :core:database dependency
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutHistoryScreen(
    viewModel: WorkoutViewModel,
    onWorkoutClick: (Long) -> Unit,
    onRepeatWorkoutClick: (Workout) -> Unit,
    onStartEmptyWorkoutClick: () -> Unit
) {
    val completedWorkouts by viewModel.completedWorkouts.collectAsState()
    var workoutToDelete by remember { mutableStateOf<Workout?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("d MMMM yyyy, HH:mm", Locale("ru")) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            if (effect is WorkoutEffect.ShareExport) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                    putExtra(Intent.EXTRA_TEXT, effect.text)
                }
                context.startActivity(Intent.createChooser(sendIntent, effect.chooserTitle))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Дневник тренировок",
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                },
                actions = {
                    if (completedWorkouts.isNotEmpty()) {
                        IconButton(onClick = { showExportDialog = true }) {
                            Icon(
                                imageVector = GymIcons.Vectors.FileDownload,
                                contentDescription = "Экспорт тренировок",
                                tint = GymAccentGreen
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GymDarkBackground)
            )
        },
        containerColor = GymDarkBackground
    ) { paddingValues ->
        if (completedWorkouts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(GymDarkSurfaceVariant)
                            .border(1.dp, GymSurfaceBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = GymIcons.Vectors.EventNote,
                            contentDescription = null,
                            tint = GymAccentBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "История пока пуста",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Завершите вашу первую тренировку, чтобы видеть здесь динамику объемов и прогресс.",
                        fontSize = 13.sp,
                        color = GymTextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onStartEmptyWorkoutClick,
                        colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = GymDarkBackground)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Быстрый старт", color = GymDarkBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(completedWorkouts, key = { it.id }) { workout ->
                    val durationMinutes = workout.durationSeconds / 60
                    val durationHours = durationMinutes / 60
                    val remMins = durationMinutes % 60
                    val durationStr = if (durationHours > 0) "${durationHours}ч ${remMins}м" else "${remMins}м"
                    val dateStr = dateFormat.format(Date(workout.startTime))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GymSurfaceBorder, RoundedCornerShape(16.dp))
                            .clickable { onWorkoutClick(workout.id) },
                        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = workout.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymTextPrimary
                                    )
                                    Text(
                                        text = dateStr,
                                        fontSize = 12.sp,
                                        color = GymTextSecondary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { workoutToDelete = workout },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Удалить тренировку",
                                        tint = GymTextSecondary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GymDarkSurfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(GymIcons.Vectors.Timer, contentDescription = null, tint = GymAccentBlue, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = durationStr,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymTextPrimary,
                                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GymDarkSurfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(GymIcons.Vectors.TrendingUp, contentDescription = null, tint = GymAccentGreen, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${workout.totalVolume.toInt()} кг",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymTextPrimary,
                                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GymDarkSurfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(GymIcons.Vectors.FitnessCenter, contentDescription = null, tint = GymAccentBlue, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${workout.totalCompletedSets} сетов",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GymTextPrimary,
                                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                workout.exercises.take(3).forEach { ex ->
                                    val comp = ex.sets.filter { it.isCompleted }
                                    val summary = comp.joinToString(", ") { "${it.weight}x${it.reps}" }
                                    Text(
                                        text = "• ${ex.exercise.name}: ${if (summary.isNotBlank()) summary else "${ex.sets.size} сетов"}",
                                        fontSize = 12.sp,
                                        color = GymTextSecondary,
                                        maxLines = 1,
                                        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                                    )
                                }
                                if (workout.exercises.size > 3) {
                                    Text(
                                        text = "+ еще ${workout.exercises.size - 3} упражнений...",
                                        fontSize = 11.sp,
                                        color = GymAccentBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onRepeatWorkoutClick(workout) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GymDarkSurfaceVariant,
                                    contentColor = GymAccentGreen
                                )
                            ) {
                                Icon(GymIcons.Vectors.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Повторить тренировку", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    workoutToDelete?.let { workout ->
        AlertDialog(
            onDismissRequest = { workoutToDelete = null },
            containerColor = GymDarkSurface,
            title = {
                Text(
                    text = "Удалить тренировку?",
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary
                )
            },
            text = {
                Text(
                    text = "Тренировка «${workout.title}» будет безвозвратно удалена из дневника.",
                    color = GymTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.handleIntent(WorkoutIntent.DeleteCompletedWorkout(workout.id))
                        workoutToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GymAccentRed)
                ) {
                    Text("Удалить", color = GymTextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete = null }) {
                    Text("Отмена", color = GymTextSecondary)
                }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = GymDarkSurface,
            title = {
                Text(
                    text = "Экспорт дневника тренировок",
                    fontWeight = FontWeight.Bold,
                    color = GymTextPrimary,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Выберите формат для выгрузки истории или отправки в Telegram/почту:",
                        color = GymTextSecondary,
                        fontSize = 13.sp
                    )

                    // [AI-TASK:TASK-033] Tactical Vector Export Badges
                    Button(
                        onClick = {
                            viewModel.handleIntent(WorkoutIntent.ExportHistoryCsv)
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(GymIcons.ShareRecord),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Таблица CSV (Excel / Google Sheets)", color = GymAccentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.handleIntent(WorkoutIntent.ExportFullBackupJson)
                            showExportDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GymDarkSurfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(GymIcons.DatabaseBackup),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Полный резервный бэкап (JSON)", color = GymAccentBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Закрыть", color = GymTextSecondary)
                }
            }
        )
    }
}
// [END:TASK-024]
