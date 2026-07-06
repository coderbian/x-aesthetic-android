package com.xaesthetic.app.presentation.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraViewModelTest {
    @Test
    fun onPermissionDenied_setsPermissionError() {
        val viewModel = CameraViewModel()

        viewModel.onPermissionChecked(granted = false)

        val state = viewModel.uiState.value
        assertFalse(state.hasPermission)
        assertEquals(CameraError.PermissionDenied, state.error)
    }

    @Test
    fun onCameraUnavailable_setsErrorAndDisablesReadyState() {
        val viewModel = CameraViewModel()

        viewModel.onCameraReady()
        viewModel.onCameraUnavailable("No camera available.")

        val state = viewModel.uiState.value
        assertFalse(state.isCameraReady)
        assertEquals(
            CameraError.CameraUnavailable("No camera available."),
            state.error,
        )
    }

    @Test
    fun onCaptureFailed_setsCaptureErrorAndStopsCapturing() {
        val viewModel = CameraViewModel()

        viewModel.onCaptureStarted()
        viewModel.onCaptureFailed("Failed to capture photo.")

        val state = viewModel.uiState.value
        assertFalse(state.isCapturing)
        assertEquals(
            CameraError.CaptureFailed("Failed to capture photo."),
            state.error,
        )
    }

    @Test
    fun clearError_removesCurrentError() {
        val viewModel = CameraViewModel()

        viewModel.onPermissionChecked(granted = false)
        viewModel.clearError()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun gridToggled_flipsGridEnabled() {
        val viewModel = CameraViewModel()

        assertFalse(viewModel.uiState.value.gridEnabled)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertTrue(viewModel.uiState.value.gridEnabled)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertFalse(viewModel.uiState.value.gridEnabled)
    }

    @Test
    fun aspectRatioClicked_cyclesRatio() {
        val viewModel = CameraViewModel()

        assertEquals(AspectRatio.ThreeFour, viewModel.uiState.value.aspectRatio)

        viewModel.onEvent(CameraUiEvent.AspectRatioClicked)
        assertEquals(AspectRatio.OneOne, viewModel.uiState.value.aspectRatio)

        viewModel.onEvent(CameraUiEvent.AspectRatioClicked)
        assertEquals(AspectRatio.Full, viewModel.uiState.value.aspectRatio)

        viewModel.onEvent(CameraUiEvent.AspectRatioClicked)
        assertEquals(AspectRatio.ThreeFour, viewModel.uiState.value.aspectRatio)
    }

    @Test
    fun aiCoachToggled_updatesState() {
        val viewModel = CameraViewModel()

        assertFalse(viewModel.uiState.value.aiCoachEnabled)

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        assertTrue(viewModel.uiState.value.aiCoachEnabled)
    }

    @Test
    fun modeSelected_updatesCameraMode() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))

        assertEquals(CameraMode.Professional, viewModel.uiState.value.cameraMode)
    }

    @Test
    fun flashClicked_cyclesFlashMode() {
        val viewModel = CameraViewModel()

        assertEquals(FlashMode.Off, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.On, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.Auto, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.Off, viewModel.uiState.value.flashMode)
    }
}
