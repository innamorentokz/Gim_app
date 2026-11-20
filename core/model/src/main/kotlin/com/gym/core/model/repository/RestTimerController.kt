package com.gym.core.model.repository

import kotlinx.coroutines.flow.StateFlow

// [START:TASK-024] Pure domain state and controller interface for the Rest Timer (decouples ViewModel from Android Service/Context)
data class RestTimerDomainState(
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90
)

interface RestTimerController {
    val timerState: StateFlow<RestTimerDomainState>
    fun start(seconds: Int)
    fun adjust(deltaSeconds: Int)
    fun stop()
}
// [END:TASK-024]
