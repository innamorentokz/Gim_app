package com.gym.core.data.repository

import com.gym.core.model.telemetry.TelemetryRecord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

// [START:TASK-034] Unit tests for OfflineFirstTelemetryRepository validating logging and export
@OptIn(ExperimentalCoroutinesApi::class)
class OfflineFirstTelemetryRepositoryTest {

    private val tempDir: File = Files.createTempDirectory("telemetry_test").toFile().apply {
        deleteOnExit()
    }

    private val testDispatcher = UnconfinedTestDispatcher()

    @Test
    fun `recordEvent writes structured JSONL to disk and export outputs it`() = runTest(testDispatcher) {
        val repository = OfflineFirstTelemetryRepository(
            baseDir = tempDir,
            scope = this,
            ioDispatcher = testDispatcher
        )

        val record1 = TelemetryRecord.screenView(screen = "LiveWorkout", sessionId = "test-session")
        val record2 = TelemetryRecord.workoutLifecycle(
            action = "start",
            workoutId = 42L,
            screen = "LiveWorkout",
            sessionId = "test-session"
        )

        repository.recordEvent(record1)
        repository.recordEvent(record2)
        testScheduler.advanceUntilIdle()

        val count = repository.getTelemetryEventCount()
        assertEquals(2, count)

        val exported = repository.exportTelemetryJsonl()
        assertTrue(exported.contains("\"event_type\":\"screen_view\""))
        assertTrue(exported.contains("\"screen\":\"LiveWorkout\""))
        assertTrue(exported.contains("\"action\":\"start\""))
        assertTrue(exported.contains("\"workout_id\":42"))

        // Verify clear
        repository.clearTelemetryLogs()
        val countAfterClear = repository.getTelemetryEventCount()
        assertEquals(0, countAfterClear)
    }
}
// [END:TASK-034]
