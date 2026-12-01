package com.gym.core.data.repository

import android.content.Context
import com.gym.core.model.repository.TelemetryRepository
import com.gym.core.model.telemetry.TelemetryRecord
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.util.UUID

// [START:TASK-034] Offline-first rolling file telemetry repository with non-blocking async persistence
class OfflineFirstTelemetryRepository(
    private val context: Context? = null,
    baseDir: File? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    // [AI-TASK:TASK-049] Injectable IO dispatcher for deterministic unit testing
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TelemetryRepository {

    private val sessionId: String = UUID.randomUUID().toString().take(8)
    private val mutex = Mutex()

    private val telemetryDir: File by lazy {
        val dir = baseDir ?: File(requireNotNull(context) { "Either context or baseDir must be provided" }.filesDir, "telemetry")
        if (!dir.exists()) dir.mkdirs()
        dir
    }

    private val currentLogFile: File by lazy {
        File(telemetryDir, "events.jsonl")
    }

    private val rotatedLogFile: File by lazy {
        File(telemetryDir, "events.jsonl.old")
    }

    companion object {
        private const val MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024L // 5 MB rolling limit
    }

    override fun recordEvent(event: TelemetryRecord) {
        scope.launch {
            writeRecordToFile(event)
        }
    }

    override suspend fun exportTelemetryJsonl(): String = withContext(ioDispatcher) {
        mutex.withLock {
            val sb = StringBuilder()
            if (rotatedLogFile.exists()) {
                sb.append(rotatedLogFile.readText())
            }
            if (currentLogFile.exists()) {
                sb.append(currentLogFile.readText())
            }
            sb.toString()
        }
    }

    override suspend fun clearTelemetryLogs() = withContext(ioDispatcher) {
        mutex.withLock {
            if (currentLogFile.exists()) currentLogFile.delete()
            if (rotatedLogFile.exists()) rotatedLogFile.delete()
        }
    }

    override suspend fun getTelemetryEventCount(): Int = withContext(ioDispatcher) {
        mutex.withLock {
            var count = 0
            if (rotatedLogFile.exists()) {
                rotatedLogFile.forEachLine { if (it.isNotBlank()) count++ }
            }
            if (currentLogFile.exists()) {
                currentLogFile.forEachLine { if (it.isNotBlank()) count++ }
            }
            count
        }
    }

    override fun getSessionId(): String = sessionId

    private suspend fun writeRecordToFile(event: TelemetryRecord) {
        withContext(ioDispatcher) {
            mutex.withLock {
                try {
                    // Check file size for rolling
                    if (currentLogFile.exists() && currentLogFile.length() > MAX_FILE_SIZE_BYTES) {
                        if (rotatedLogFile.exists()) {
                            rotatedLogFile.delete()
                        }
                        currentLogFile.renameTo(rotatedLogFile)
                    }

                    val line = formatTelemetryRecordToJson(event, if (event.sessionId == "session_default") sessionId else event.sessionId)

                    FileWriter(currentLogFile, true).use { writer ->
                        writer.write(line)
                        writer.write("\n")
                    }
                } catch (e: Exception) {
                    // Fail silently in telemetry to never disrupt the core application
                }
            }
        }
    }

    private fun formatTelemetryRecordToJson(event: TelemetryRecord, activeSessionId: String): String {
        val sb = StringBuilder()
        sb.append("{")
        sb.append("\"timestamp\":").append(event.timestamp).append(",")
        sb.append("\"iso_time\":\"").append(escapeJson(event.isoTime)).append("\",")
        sb.append("\"event_type\":\"").append(escapeJson(event.eventType)).append("\",")
        sb.append("\"screen\":\"").append(escapeJson(event.screen)).append("\",")
        sb.append("\"session_id\":\"").append(escapeJson(activeSessionId)).append("\",")
        sb.append("\"payload\":{")
        val entries = event.payload.entries.toList()
        for (i in entries.indices) {
            val (k, v) = entries[i]
            sb.append("\"").append(escapeJson(k)).append("\":")
            sb.append(formatJsonValue(v))
            if (i < entries.size - 1) sb.append(",")
        }
        sb.append("}}")
        return sb.toString()
    }

    private fun formatJsonValue(v: Any?): String {
        return when (v) {
            null -> "null"
            is Number -> v.toString()
            is Boolean -> v.toString()
            is Map<*, *> -> {
                val innerEntries = v.entries.toList()
                buildString {
                    append("{")
                    for (j in innerEntries.indices) {
                        val (ik, iv) = innerEntries[j]
                        append("\"").append(escapeJson(ik.toString())).append("\":")
                        append(formatJsonValue(iv))
                        if (j < innerEntries.size - 1) append(",")
                    }
                    append("}")
                }
            }
            is Collection<*> -> {
                v.joinToString(prefix = "[", postfix = "]") { formatJsonValue(it) }
            }
            else -> "\"${escapeJson(v.toString())}\""
        }
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\b", "\\b")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
// [END:TASK-034]
