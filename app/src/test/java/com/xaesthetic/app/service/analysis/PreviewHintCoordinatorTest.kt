package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.local.fake.createFakePreviewHintCoordinator
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.PreviewHintCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewHintCoordinatorTest {
    @Test
    fun requestHintWithPhases_emitsExpectedPhaseOrder() = runBlocking {
        val coordinator = createFakePreviewHintCoordinator()
        val phases = mutableListOf<PreviewHintPhase>()
        val metadata = CaptureMetadata(captureMode = "AUTO", aspectRatio = "3:4")

        val result = coordinator.requestHintWithPhases(
            imageFilePath = "/cache/preview_snapshot.jpg",
            metadata = metadata,
        ) { phase ->
            phases.add(phase)
        }

        assertTrue(phases[0] is PreviewHintPhase.Preprocessing)
        assertTrue(phases[1] is PreviewHintPhase.Requesting)
        assertTrue(phases.last() is PreviewHintPhase.Success)
        assertTrue(result.message.isNotBlank())
    }

    @Test
    fun requestHintWithPhases_onError_emitsErrorPhase() = runBlocking {
        val coordinator = createFakePreviewHintCoordinator(shouldFail = true)
        val phases = mutableListOf<PreviewHintPhase>()
        val metadata = CaptureMetadata()

        try {
            coordinator.requestHintWithPhases(
                imageFilePath = "/cache/preview_snapshot.jpg",
                metadata = metadata,
            ) { phase ->
                phases.add(phase)
            }
            throw AssertionError("Expected failure")
        } catch (_: Exception) {
            assertTrue(phases.any { it is PreviewHintPhase.Error })
        }
    }

    @Test
    fun requestHint_proMetadata_returnsExposureCategory() = runBlocking {
        val coordinator = createFakePreviewHintCoordinator()
        val metadata = CaptureMetadata(
            captureMode = "PROFESSIONAL",
            iso = 200,
            exposureTimeNs = 2_000_000L,
        )

        val result = coordinator.requestHint(
            imageFilePath = "/cache/preview_snapshot.jpg",
            metadata = metadata,
        )

        assertEquals(PreviewHintCategory.EXPOSURE, result.category)
    }
}
