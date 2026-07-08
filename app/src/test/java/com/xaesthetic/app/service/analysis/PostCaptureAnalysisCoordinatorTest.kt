package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.local.fake.createFakeAnalysisCoordinator
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.CaptureMetadata
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCaptureAnalysisCoordinatorTest {
    @Test
    fun analyzeWithPhases_emitsExpectedPhaseOrder() = runBlocking {
        val coordinator = createFakeAnalysisCoordinator()
        val phases = mutableListOf<AnalysisPhase>()
        val photo = CapturedPhoto(
            id = "photo-1",
            filePath = "/cache/capture.jpg",
            metadata = CaptureMetadata(captureMode = "AUTO"),
        )

        val evaluation = coordinator.analyzeWithPhases(photo) { phase ->
            phases.add(phase)
        }

        assertTrue(phases[0] is AnalysisPhase.Preprocessing)
        assertTrue(phases[1] is AnalysisPhase.Analyzing)
        assertTrue(phases.last() is AnalysisPhase.Success)
        assertEquals(82, evaluation.overallScore)
    }

    @Test
    fun analyzeWithPhases_onError_emitsErrorPhase() = runBlocking {
        val coordinator = createFakeAnalysisCoordinator(shouldFail = true)
        val phases = mutableListOf<AnalysisPhase>()
        val photo = CapturedPhoto(
            id = "photo-1",
            filePath = "/cache/capture.jpg",
            metadata = CaptureMetadata(),
        )

        try {
            coordinator.analyzeWithPhases(photo) { phase ->
                phases.add(phase)
            }
            throw AssertionError("Expected failure")
        } catch (_: Exception) {
            assertTrue(phases.any { it is AnalysisPhase.Error })
        }
    }
}
