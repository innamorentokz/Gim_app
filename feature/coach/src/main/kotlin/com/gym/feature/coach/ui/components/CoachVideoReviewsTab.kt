package com.gym.feature.coach.ui.components

import com.gym.core.ui.icon.GymIcons
import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.gym.core.model.SetVideoReview
import com.gym.core.ui.theme.GymAccentAmber
import com.gym.core.ui.theme.GymAccentBlue
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymDarkSurface
import com.gym.core.ui.theme.GymDarkSurfaceVariant
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary

// [START:TASK-024] Isolated Coach Video Reviews Tab with ExoPlayer using SetVideoReview domain model
@OptIn(UnstableApi::class)
@Composable
fun CoachVideoReviewsTab(
    reviews: List<SetVideoReview>,
    activeReview: SetVideoReview?,
    feedbackText: String,
    rating: Int,
    onSelectReview: (SetVideoReview) -> Unit,
    onFeedbackChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    if (activeReview != null) {
        val review = activeReview
        val context = LocalContext.current
        var isPlaying by remember { mutableStateOf(false) }
        var playbackError by remember { mutableStateOf<String?>(null) }

        val exoPlayer = remember(review.id) {
            ExoPlayer.Builder(context).build().apply {
                try {
                    val uri = Uri.parse(review.localVideoUri)
                    setMediaItem(MediaItem.fromUri(uri))
                    prepare()
                    playWhenReady = true
                } catch (e: Exception) {
                    playbackError = e.localizedMessage
                }

                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        isPlaying = playing
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        playbackError = "Видеофайл недоступен или поврежден (${error.errorCodeName})"
                    }
                })
            }
        }

        DisposableEffect(review.id) {
            onDispose {
                exoPlayer.release()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (playbackError == null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    player = exoPlayer
                                    useController = true
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                }
                            },
                            update = { playerView ->
                                playerView.player = exoPlayer
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(GymIcons.Vectors.Videocam, contentDescription = null, tint = GymAccentBlue, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Видеозапись подхода #${review.setId}", fontWeight = FontWeight.Bold, color = GymTextPrimary, fontSize = 15.sp)
                            Text(review.localVideoUri.substringAfterLast("/"), color = GymTextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Оценка техники выполнения:", color = GymTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { onRatingChange(star) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Default.Star else GymIcons.Vectors.StarBorder,
                                contentDescription = "$star звезд",
                                tint = if (star <= rating) GymAccentAmber else GymTextSecondary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (rating) {
                            5 -> "Идеально (5/5)"
                            4 -> "Хорошо (4/5)"
                            3 -> "Удовлетворительно (3/5)"
                            2 -> "Много ошибок (2/5)"
                            else -> "Опасно (1/5)"
                        },
                        color = GymAccentAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Замечания и рекомендации тренера:", color = GymTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = onFeedbackChange,
                    placeholder = { Text("Например: держи темп 2-0-1, отличная траектория", color = GymTextSecondary, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = GymTextPrimary,
                        unfocusedTextColor = GymTextPrimary,
                        focusedBorderColor = GymAccentGreen,
                        unfocusedBorderColor = GymDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GymAccentGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = GymDarkBackground)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Сохранить и отправить отзыв", color = GymDarkBackground, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    } else if (reviews.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(GymIcons.Vectors.Videocam, contentDescription = null, tint = GymTextSecondary, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Все видеоотчеты проверены!", color = GymTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Новые видео подходов от атлетов появятся здесь автоматически.", color = GymTextSecondary, fontSize = 12.sp)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reviews, key = { it.id }) { review ->
                ReviewListItemCard(
                    review = review,
                    onClick = { onSelectReview(review) }
                )
            }
        }
    }
}

@Composable
fun ReviewListItemCard(
    review: SetVideoReview,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = GymDarkSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GymAccentBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(GymIcons.Vectors.Videocam, contentDescription = null, tint = GymAccentBlue)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Подход #${review.setId}",
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (review.feedbackComment == null) "Ожидает проверки тренером" else "Проверено: ${review.coachRating}/5 ⭐",
                        color = if (review.feedbackComment == null) GymAccentAmber else GymAccentGreen,
                        fontSize = 12.sp
                    )
                }
            }

            Text("Проверить >", color = GymAccentGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
// [END:TASK-024]
