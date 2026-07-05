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
    fun settingsPanelToggled_flipsExpandedState() {
        val viewModel = CameraViewModel()

        assertTrue(viewModel.uiState.value.isSettingsPanelExpanded)

        viewModel.onEvent(CameraUiEvent.SettingsPanelToggled)
        assertFalse(viewModel.uiState.value.isSettingsPanelExpanded)

        viewModel.onEvent(CameraUiEvent.SettingsPanelToggled)
        assertTrue(viewModel.uiState.value.isSettingsPanelExpanded)
    }

    @Test
    fun advancedSettingsOpenedAndClosed_updatesVisibility() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.AdvancedSettingsOpened)
        assertTrue(viewModel.uiState.value.isAdvancedSettingsVisible)

        viewModel.onEvent(CameraUiEvent.AdvancedSettingsClosed)
        assertFalse(viewModel.uiState.value.isAdvancedSettingsVisible)
    }

    @Test
    fun compositionPickerOpenedAndClosed_updatesVisibility() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.CompositionPickerOpened)
        assertTrue(viewModel.uiState.value.isCompositionPickerVisible)

        viewModel.onEvent(CameraUiEvent.CompositionPickerClosed)
        assertFalse(viewModel.uiState.value.isCompositionPickerVisible)
    }

    @Test
    fun aspectRatioSelected_updatesState() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.AspectRatioSelected(AspectRatio.OneOne))

        assertEquals(AspectRatio.OneOne, viewModel.uiState.value.aspectRatio)
    }

    @Test
    fun zoomSelected_updatesState() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.ZoomSelected(ZoomLevel.Two))

        assertEquals(ZoomLevel.Two, viewModel.uiState.value.zoomLevel)
    }

    @Test
    fun compositionSelected_updatesGuideAndClosesPicker() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.CompositionPickerOpened)
        viewModel.onEvent(CameraUiEvent.CompositionSelected(CompositionGuide.GoldenRatio))

        val state = viewModel.uiState.value
        assertEquals(CompositionGuide.GoldenRatio, state.compositionGuide)
        assertFalse(state.isCompositionPickerVisible)
    }

    @Test
    fun guideToggles_updateGuideState() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.HorizonGuideToggled(false))
        viewModel.onEvent(CameraUiEvent.CompositionGuideToggled(false))
        viewModel.onEvent(CameraUiEvent.AiCoachToggled(false))

        val toggles = viewModel.uiState.value.guideToggles
        assertFalse(toggles.showHorizon)
        assertFalse(toggles.showCompositionGuide)
        assertFalse(toggles.showAiCoach)
    }
}
