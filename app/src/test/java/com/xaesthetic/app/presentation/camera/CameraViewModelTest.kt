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
    fun gridToggled_togglesCompositionGuide() {
        val viewModel = CameraViewModel()

        assertNull(viewModel.uiState.value.compositionGuide)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertEquals(CompositionGuide.RuleOfThirds, viewModel.uiState.value.compositionGuide)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertNull(viewModel.uiState.value.compositionGuide)
    }

    @Test
    fun trayRatioClicked_opensRatioPickerAndHidesTray() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)

        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)
        assertNull(viewModel.uiState.value.activeOverlay)

        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)

        assertEquals(CameraOverlay.RatioPicker, viewModel.uiState.value.activeOverlay)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun aspectRatioSelected_updatesRatioAndReturnsToTray() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)
        viewModel.onEvent(CameraUiEvent.AspectRatioSelected(AspectRatio.NineSixteen))

        assertEquals(AspectRatio.NineSixteen, viewModel.uiState.value.aspectRatio)
        assertNull(viewModel.uiState.value.activeOverlay)
        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun horizonClicked_togglesState() {
        val viewModel = CameraViewModel()

        assertFalse(viewModel.uiState.value.horizonEnabled)

        viewModel.onEvent(CameraUiEvent.HorizonClicked)
        assertTrue(viewModel.uiState.value.horizonEnabled)

        viewModel.onEvent(CameraUiEvent.HorizonClicked)
        assertFalse(viewModel.uiState.value.horizonEnabled)
    }

    @Test
    fun aiCoachToggled_updatesState() {
        val viewModel = CameraViewModel()

        assertFalse(viewModel.uiState.value.aiCoachEnabled)

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        assertTrue(viewModel.uiState.value.aiCoachEnabled)
    }

    @Test
    fun modeSelected_updatesCameraModeAndDismissesOverlays() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)
        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))

        assertEquals(CameraMode.Professional, viewModel.uiState.value.cameraMode)
        assertNull(viewModel.uiState.value.activeOverlay)
    }

    @Test
    fun flashClicked_cyclesFlashMode() {
        val viewModel = CameraViewModel()

        assertEquals(FlashMode.Off, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.Auto, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.On, viewModel.uiState.value.flashMode)

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        assertEquals(FlashMode.Off, viewModel.uiState.value.flashMode)
    }

    @Test
    fun lensZoomSelected_updatesSelectedZoom() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.LensZoomSelected(LensZoom.Two))

        assertEquals(LensZoom.Two, viewModel.uiState.value.selectedZoom)
    }

    @Test
    fun functionTrayToggled_expandsAndCollapsesTray() {
        val viewModel = CameraViewModel()

        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)

        viewModel.onEvent(CameraUiEvent.FunctionTrayClosed)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun viewfinderTapped_closesTrayAndInlineOverlay() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        viewModel.onEvent(CameraUiEvent.TrayTimerClicked)

        assertEquals(CameraOverlay.TimerPicker, viewModel.uiState.value.activeOverlay)

        viewModel.onEvent(CameraUiEvent.ViewfinderTapped)

        assertNull(viewModel.uiState.value.activeOverlay)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun onPhotoCaptured_updatesLastCapturedPhotoPath() {
        val viewModel = CameraViewModel()

        viewModel.onPhotoCaptured("/tmp/photo.jpg")

        assertEquals("/tmp/photo.jpg", viewModel.uiState.value.lastCapturedPhotoPath)
    }
}
