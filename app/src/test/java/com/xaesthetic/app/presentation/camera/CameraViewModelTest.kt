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
}
