package com.gym.core.model.telemetry

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// [START:TASK-034] Pure domain models for offline-first test telemetry & diagnostic logs
data class TelemetryRecord(
    val timestamp: Long = System.currentTimeMillis(),
    val isoTime: String = formatUtcIso(timestamp),
    val eventType: String,
    val screen: String = "Unknown",
    val sessionId: String = "session_default",
    val payload: Map<String, Any?> = emptyMap()
) {
    companion object {
        fun formatUtcIso(timestamp: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date(timestamp))
        }

        fun screenView(screen: String, sessionId: String = "session_default"): TelemetryRecord =
            TelemetryRecord(
                eventType = "screen_view",
                screen = screen,
                sessionId = sessionId
            )

        // [AI-TASK:TASK-045] Standardized default screen name to "live_workout"
        fun workoutLifecycle(
            action: String,
            workoutId: Long,
            screen: String = "live_workout",
            durationSec: Int = 0,
            setsCount: Int = 0,
            tonnage: Double = 0.0,
            templateId: Long? = null,
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "workout_lifecycle",
            screen = screen,
            sessionId = sessionId,
            payload = buildMap {
                put("action", action)
                put("workout_id", workoutId)
                if (durationSec > 0) put("duration_sec", durationSec)
                if (setsCount > 0) put("sets_count", setsCount)
                if (tonnage > 0.0) put("tonnage", tonnage)
                if (templateId != null) put("template_id", templateId)
            }
        )

        // [AI-TASK:TASK-045] Added optional setType and standardized screen name to "live_workout"
        fun setInteraction(
            action: String,
            workoutId: Long,
            exerciseId: Long,
            setNumber: Int,
            weight: Double,
            reps: Int,
            isCompleted: Boolean = false,
            rpe: Double? = null,
            openedPlateCalc: Boolean = false,
            setType: String? = null,
            screen: String = "live_workout",
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "set_interaction",
            screen = screen,
            sessionId = sessionId,
            payload = buildMap {
                put("action", action)
                put("workout_id", workoutId)
                put("exercise_id", exerciseId)
                put("set_number", setNumber)
                put("weight", weight)
                put("reps", reps)
                put("is_completed", isCompleted)
                if (rpe != null) put("rpe", rpe)
                if (openedPlateCalc) put("opened_plate_calc", true)
                if (setType != null) put("set_type", setType)
            }
        )

        fun exerciseSearch(
            query: String,
            resultsCount: Int,
            screen: String = "ExercisePicker",
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "exercise_search",
            screen = screen,
            sessionId = sessionId,
            payload = mapOf(
                "query" to query,
                "results_count" to resultsCount
            )
        )

        // [AI-TASK:TASK-045] Standardized screen name to "live_workout"
        fun restTimer(
            action: String,
            targetSec: Int,
            actualRestSec: Int? = null,
            screen: String = "live_workout",
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "rest_timer",
            screen = screen,
            sessionId = sessionId,
            payload = buildMap {
                put("action", action)
                put("target_sec", targetSec)
                if (actualRestSec != null) put("actual_rest_sec", actualRestSec)
            }
        )

        // [AI-TASK:TASK-045] Feature adoption event helper
        fun featureUse(
            featureName: String,
            screen: String = "live_workout",
            details: Map<String, Any?> = emptyMap(),
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "feature_use",
            screen = screen,
            sessionId = sessionId,
            payload = buildMap {
                put("feature_name", featureName)
                putAll(details)
            }
        )

        fun friction(
            type: String,
            targetElement: String,
            screen: String,
            details: String = "",
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "friction",
            screen = screen,
            sessionId = sessionId,
            payload = mapOf(
                "type" to type,
                "target_element" to targetElement,
                "details" to details
            )
        )

        fun crash(
            throwable: Throwable,
            screen: String = "Global",
            sessionId: String = "session_default"
        ): TelemetryRecord = TelemetryRecord(
            eventType = "crash",
            screen = screen,
            sessionId = sessionId,
            payload = mapOf(
                "exception_class" to (throwable::class.simpleName ?: "UnknownException"),
                "message" to (throwable.message ?: "No message"),
                "stack_trace" to throwable.stackTraceToString()
            )
        )
    }
}
// [END:TASK-034]
