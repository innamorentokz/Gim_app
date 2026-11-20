package com.gym.feature.workout.service

import android.content.Context
import com.gym.core.model.repository.RestTimerController
import com.gym.core.model.repository.RestTimerDomainState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// [START:TASK-024] Android implementation of RestTimerController isolating Context and ForegroundService from WorkoutViewModel
class AndroidRestTimerController(
    private val context: Context
) : RestTimerController {

    private val controllerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val timerState: StateFlow<RestTimerDomainState> =
        RestTimerService.serviceTimerState
            .map { state ->
                RestTimerDomainState(
                    isRunning = state.isRunning,
                    totalSeconds = state.totalSeconds,
                    remainingSeconds = state.remainingSeconds
                )
            }
            .stateIn(
                scope = controllerScope,
                started = SharingStarted.Eagerly,
                initialValue = RestTimerDomainState()
            )

    override fun start(seconds: Int) {
        RestTimerService.start(context, seconds.coerceAtLeast(1))
    }

    override fun adjust(deltaSeconds: Int) {
        RestTimerService.adjust(context, deltaSeconds)
    }

    override fun stop() {
        RestTimerService.stop(context)
    }
}
// [END:TASK-024]
