package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.LongValueRange
import com.xaesthetic.app.domain.WhiteBalanceMode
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
    fun modeSelected_professionalWithoutManualControls_setsLimitedSupportHint() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))

        val state = viewModel.uiState.value
        assertEquals(CameraMode.Professional, state.cameraMode)
        assertTrue(state.proPanelVisible)
        assertEquals("Professional controls are limited on this device.", state.cameraHint)
    }

    @Test
    fun cameraCapabilitiesUpdated_filtersZoomOptionsAndDisablesFlash() {
        val viewModel = CameraViewModel()
        val capabilities = CameraCapabilities(
            flashSupported = false,
            zoomRatioRange = FloatValueRange(min = 1f, max = 2f),
        )

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        viewModel.onEvent(CameraUiEvent.LensZoomSelected(LensZoom.Three))
        viewModel.onEvent(CameraUiEvent.CameraCapabilitiesUpdated(capabilities))

        val state = viewModel.uiState.value
        assertEquals(FlashMode.Off, state.flashMode)
        assertEquals(listOf(LensZoom.OneX, LensZoom.Two), state.availableZoomOptions)
        assertEquals(LensZoom.OneX, state.selectedZoom)
    }

    @Test
    fun proIsoSelected_clampsToCapabilityRange() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 800),
                    exposureTimeRangeNs = LongValueRange(min = 1_000_000L, max = 1_000_000_000L),
                ),
            ),
        )

        viewModel.onEvent(CameraUiEvent.ProIsoSelected(1200))

        assertEquals(800, viewModel.uiState.value.proCameraSettings.iso)
        assertNull(viewModel.uiState.value.cameraHint)
    }

    @Test
    fun proIsoSelected_unsupportedSetsHint() {
        val viewModel = CameraViewModel()

        viewModel.onEvent(CameraUiEvent.ProIsoSelected(400))

        assertNull(viewModel.uiState.value.proCameraSettings.iso)
        assertEquals("Manual ISO is not supported on this device.", viewModel.uiState.value.cameraHint)
    }

    @Test
    fun proWhiteBalanceSelected_updatesWhenSupported() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    whiteBalanceModes = setOf(WhiteBalanceMode.Auto, WhiteBalanceMode.Daylight),
                ),
            ),
        )

        viewModel.onEvent(CameraUiEvent.ProWhiteBalanceSelected(WhiteBalanceMode.Daylight))

        assertEquals(WhiteBalanceMode.Daylight, viewModel.uiState.value.proCameraSettings.whiteBalanceMode)
    }

    @Test
    fun currentCaptureMetadata_includesProSettingsWhenProfessional() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 1600),
                    exposureTimeRangeNs = LongValueRange(min = 1_000_000L, max = 2_000_000_000L),
                ),
            ),
        )
        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))
        viewModel.onEvent(CameraUiEvent.ProIsoSelected(400))
        viewModel.onEvent(CameraUiEvent.ProExposureTimeSelected(30_000_000L))

        val metadata = viewModel.currentCaptureMetadata()

        assertEquals("PROFESSIONAL", metadata.captureMode)
        assertEquals(400, metadata.iso)
        assertEquals(30_000_000L, metadata.exposureTimeNs)
    }

    @Test
    fun flashClicked_cyclesFlashMode() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(flashSupported = true),
            ),
        )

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
    fun cameraCapabilitiesUpdated_keepsIsoAndShutterInAuto() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 3200),
                    exposureTimeRangeNs = LongValueRange(min = 1_000_000L, max = 1_000_000_000L),
                ),
            ),
        )

        val settings = viewModel.uiState.value.proCameraSettings
        assertNull(settings.iso)
        assertNull(settings.exposureTimeNs)
    }

    @Test
    fun proIsoSelected_fromAutoUsesLiveReadoutValue() {
        val viewModel = CameraViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 3200),
                ),
            ),
        )
        viewModel.onEvent(CameraUiEvent.LiveCameraReadoutUpdated(LiveCameraReadout(iso = 812)))

        viewModel.onEvent(CameraUiEvent.ProIsoSelected(400))

        assertEquals(812, viewModel.uiState.value.proCameraSettings.iso)
    }

    @Test
    fun liveCameraReadoutUpdated_updatesUiState() {
        val viewModel = CameraViewModel()
        val readout = LiveCameraReadout(iso = 640, exposureTimeNs = 16_666_666L)

        viewModel.onEvent(CameraUiEvent.LiveCameraReadoutUpdated(readout))

        assertEquals(readout, viewModel.uiState.value.liveCameraReadout)
    }

    @Test
    fun onPhotoCaptured_updatesLastCapturedPhotoPath() {
        val viewModel = CameraViewModel()

        viewModel.onPhotoCaptured("/tmp/photo.jpg")

        assertEquals("/tmp/photo.jpg", viewModel.uiState.value.lastCapturedPhotoPath)
    }
}
