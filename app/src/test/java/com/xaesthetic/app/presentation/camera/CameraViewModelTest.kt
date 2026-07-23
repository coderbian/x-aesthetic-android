package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.LongValueRange
import com.xaesthetic.app.domain.OpticalLensOption
import com.xaesthetic.app.domain.PreviewCompositionGuide
import com.xaesthetic.app.domain.PreviewHintResult
import com.xaesthetic.app.domain.PreviewProfessionalSettings
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode
import com.xaesthetic.app.data.local.fake.FakePreviewHintPreprocessor
import com.xaesthetic.app.data.local.fake.FakePreviewHintRepository
import com.xaesthetic.app.service.analysis.PreviewHintCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        previewHintCoordinator: PreviewHintCoordinator = PreviewHintCoordinator(
            preprocessor = FakePreviewHintPreprocessor(),
            previewHintRepository = FakePreviewHintRepository(),
        ),
    ) = CameraViewModel(previewHintCoordinator = previewHintCoordinator)

    @Test
    fun onPermissionDenied_setsPermissionError() {
        val viewModel = createViewModel()

        viewModel.onPermissionChecked(granted = false)

        val state = viewModel.uiState.value
        assertFalse(state.hasPermission)
        assertEquals(CameraError.PermissionDenied, state.error)
    }

    @Test
    fun onCameraStopped_resetsReadyState() {
        val viewModel = createViewModel()

        viewModel.onCameraReady()
        assertTrue(viewModel.uiState.value.isCameraReady)

        viewModel.onCameraStopped()

        assertFalse(viewModel.uiState.value.isCameraReady)
    }

    @Test
    fun onCameraUnavailable_setsErrorAndDisablesReadyState() {
        val viewModel = createViewModel()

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
        val viewModel = createViewModel()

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
        val viewModel = createViewModel()

        viewModel.onPermissionChecked(granted = false)
        viewModel.clearError()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun gridToggled_togglesCompositionGuide() {
        val viewModel = createViewModel()

        assertNull(viewModel.uiState.value.compositionGuide)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertEquals(CompositionGuide.RuleOfThirds, viewModel.uiState.value.compositionGuide)

        viewModel.onEvent(CameraUiEvent.GridToggled)
        assertNull(viewModel.uiState.value.compositionGuide)
    }

    @Test
    fun captureStyle_defaultsToNone_togglesNaturalAndOpensSelectorOnLongPress() {
        val viewModel = createViewModel()

        assertEquals(CaptureStyle.None, viewModel.uiState.value.captureStyle)
        assertNull(viewModel.currentCaptureMetadata().targetStyle)

        viewModel.onEvent(CameraUiEvent.StyleClicked)

        assertEquals(CaptureStyle.Natural, viewModel.uiState.value.captureStyle)
        assertNull(viewModel.uiState.value.activeOverlay)

        viewModel.onEvent(CameraUiEvent.StyleClicked)

        assertEquals(CaptureStyle.None, viewModel.uiState.value.captureStyle)

        viewModel.onEvent(CameraUiEvent.StyleLongPressed)

        assertEquals(CameraOverlay.StyleSelector, viewModel.uiState.value.activeOverlay)
    }

    @Test
    fun captureStyleSelected_updatesStyleAndCaptureMetadata() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.StyleLongPressed)
        viewModel.onEvent(CameraUiEvent.CaptureStyleSelected(CaptureStyle.Film))

        assertEquals(CaptureStyle.Film, viewModel.uiState.value.captureStyle)
        assertEquals("Film", viewModel.currentCaptureMetadata().targetStyle)
        assertNull(viewModel.uiState.value.activeOverlay)
    }

    @Test
    fun trayRatioClicked_opensRatioPickerAndHidesTray() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)

        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)
        assertNull(viewModel.uiState.value.activeOverlay)

        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)

        assertEquals(CameraOverlay.RatioPicker, viewModel.uiState.value.activeOverlay)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun aspectRatioSelected_updatesRatioAndReturnsToTray() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)
        viewModel.onEvent(CameraUiEvent.AspectRatioSelected(AspectRatio.NineSixteen))

        assertEquals(AspectRatio.NineSixteen, viewModel.uiState.value.aspectRatio)
        assertNull(viewModel.uiState.value.activeOverlay)
        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun horizonClicked_togglesState() {
        val viewModel = createViewModel()

        assertFalse(viewModel.uiState.value.horizonEnabled)

        viewModel.onEvent(CameraUiEvent.HorizonClicked)
        assertTrue(viewModel.uiState.value.horizonEnabled)

        viewModel.onEvent(CameraUiEvent.HorizonClicked)
        assertFalse(viewModel.uiState.value.horizonEnabled)
    }

    @Test
    fun aiCoachToggled_startsPreviewHintRequest() = runTest {
        val viewModel = createViewModel()

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Requesting)
        assertEquals(1, viewModel.uiState.value.previewSnapshotRequestId)
    }

    @Test
    fun deliverPreviewSnapshot_populatesHintOnSuccess() = runTest {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Success)
    }

    @Test
    fun aiCoachToggled_whenActive_clearsPreviewHint() = runTest {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.aiCoachActive)

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)
        assertFalse(viewModel.uiState.value.aiCoachActive)
    }

    @Test
    fun previewHintApplyAll_appliesSupportedSuggestionsAndCompositionGuide() = runTest {
        val result = PreviewHintResult(
            message = "Thử cân bằng lại phơi sáng.",
            recommendedCompositionGuide = PreviewCompositionGuide.DIAGONAL,
            professionalSettings = PreviewProfessionalSettings(
                iso = 3200,
                exposureTimeNs = 50_000_000L,
                whiteBalanceMode = WhiteBalanceMode.Daylight,
                whiteBalanceTemperatureKelvin = 5600,
                exposureCompensation = 0.7f,
            ),
        )
        val viewModel = createViewModel(
            PreviewHintCoordinator(
                preprocessor = FakePreviewHintPreprocessor(),
                previewHintRepository = FakePreviewHintRepository(result = result),
            ),
        )
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 1600),
                    exposureTimeRangeNs = LongValueRange(min = 1_000_000L, max = 30_000_000L),
                    whiteBalanceModes = setOf(WhiteBalanceMode.Auto, WhiteBalanceMode.Daylight),
                    manualWhiteBalanceSupported = true,
                    whiteBalanceTemperatureRange = IntValueRange(min = 3000, max = 6000),
                    exposureCompensationRange = FloatValueRange(min = -1f, max = 1f),
                    continuousFocusSupported = true,
                ),
            ),
        )
        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))
        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        viewModel.onEvent(CameraUiEvent.PreviewHintApplyAll)

        val state = viewModel.uiState.value
        assertEquals(1600, state.proCameraSettings.iso)
        assertEquals(30_000_000L, state.proCameraSettings.exposureTimeNs)
        assertEquals(5600, state.proCameraSettings.whiteBalanceTemperatureKelvin)
        assertEquals(0.7f, state.proCameraSettings.exposureCompensation)
        assertEquals(CompositionGuide.Diagonal, state.compositionGuide)
        assertTrue(state.previewHintState is PreviewHintUiState.Idle)
    }

    @Test
    fun previewHintApplyAll_inAutoModeDoesNotApplyProfessionalSettings() = runTest {
        val result = PreviewHintResult(
            message = "Đề xuất thử nghiệm.",
            professionalSettings = PreviewProfessionalSettings(iso = 400),
        )
        val viewModel = createViewModel(
            PreviewHintCoordinator(
                preprocessor = FakePreviewHintPreprocessor(),
                previewHintRepository = FakePreviewHintRepository(result = result),
            ),
        )
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 1600),
                ),
            ),
        )
        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        viewModel.onEvent(CameraUiEvent.PreviewHintApplyAll)

        assertNull(viewModel.uiState.value.proCameraSettings.iso)
        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Success)
        assertTrue(viewModel.uiState.value.cameraHint.orEmpty().contains("PROFESSIONAL"))
    }

    @Test
    fun previewHintRejected_clearsSuggestion() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        viewModel.onEvent(CameraUiEvent.PreviewHintRejected)

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)
    }

    @Test
    fun previewHintDismissed_clearsAiCoachActive() = runTest {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.deliverPreviewSnapshot("/cache/preview_snapshot.jpg", requestId = 1)
        advanceUntilIdle()

        viewModel.onEvent(CameraUiEvent.PreviewHintDismissed)

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)
        assertFalse(viewModel.uiState.value.aiCoachActive)
    }

    @Test
    fun clearPreviewHint_resetsState() {
        val viewModel = createViewModel()
        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.clearPreviewHint()

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)
    }

    @Test
    fun onCaptureStarted_clearsPreviewHint() {
        val viewModel = createViewModel()
        viewModel.onEvent(CameraUiEvent.AiCoachToggled)
        viewModel.onCaptureStarted()

        assertTrue(viewModel.uiState.value.previewHintState is PreviewHintUiState.Idle)
    }

    @Test
    fun modeSelected_updatesCameraModeAndDismissesOverlays() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.TrayRatioClicked)
        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))

        assertEquals(CameraMode.Professional, viewModel.uiState.value.cameraMode)
        assertNull(viewModel.uiState.value.activeOverlay)
    }

    @Test
    fun modeSelected_professionalWithoutManualControls_setsLimitedSupportHint() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))

        val state = viewModel.uiState.value
        assertEquals(CameraMode.Professional, state.cameraMode)
        assertTrue(state.proPanelVisible)
        assertEquals("Professional controls are limited on this device.", state.cameraHint)
    }

    @Test
    fun cameraCapabilitiesUpdated_filtersZoomOptionsAndDisablesFlash() {
        val viewModel = createViewModel()
        val capabilities = CameraCapabilities(
            flashSupported = false,
            zoomRatioRange = FloatValueRange(min = 1f, max = 2f),
        )

        viewModel.onEvent(CameraUiEvent.FlashClicked)
        viewModel.onEvent(CameraUiEvent.LensZoomSelected(LensZoom.TwoX))
        viewModel.onEvent(CameraUiEvent.CameraCapabilitiesUpdated(capabilities))

        val state = viewModel.uiState.value
        assertEquals(FlashMode.Off, state.flashMode)
        assertEquals(listOf(LensZoom.OneX, LensZoom.TwoX, LensZoom.ThreeX), state.availableZoomOptions)
        assertEquals(LensZoom.TwoX, state.selectedZoom)
    }

    @Test
    fun proIsoSelected_clampsToCapabilityRange() {
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.ProIsoSelected(400))

        assertNull(viewModel.uiState.value.proCameraSettings.iso)
        assertEquals("Manual ISO is not supported on this device.", viewModel.uiState.value.cameraHint)
    }

    @Test
    fun proWhiteBalanceSelected_updatesWhenSupported() {
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.LensZoomSelected(LensZoom.TwoX))

        assertEquals(LensZoom.TwoX, viewModel.uiState.value.selectedZoom)
    }

    @Test
    fun cameraCapabilitiesUpdated_showsOnlyPhysicalUltraWideAndMapsOpticalTelephoto() {
        val viewModel = createViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    opticalLensOptions = listOf(
                        OpticalLensOption(cameraId = "ultra", zoomRatio = 0.6f),
                        OpticalLensOption(cameraId = "main", zoomRatio = 1f),
                        OpticalLensOption(cameraId = "tele", zoomRatio = 3f),
                        OpticalLensOption(cameraId = "periscope", zoomRatio = 5f),
                    ),
                ),
            ),
        )

        val options = viewModel.uiState.value.availableZoomOptions
        assertEquals(listOf("0.6", "1", "2", "3", "5"), options.map(LensZoom::label))
        assertEquals("tele", options.first { it.value == 3f }.cameraId)
        assertEquals("periscope", options.first { it.value == 5f }.cameraId)

        viewModel.onEvent(CameraUiEvent.LensZoomSelected(options.first { it.value == 3f }))
        assertEquals(1f, viewModel.uiState.value.zoomRatio)
    }

    @Test
    fun cameraCapabilitiesUpdated_snapsNearThreeXOpticalLensToThreeXChip() {
        val viewModel = createViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    opticalLensOptions = listOf(
                        OpticalLensOption(cameraId = "main", zoomRatio = 1f),
                        OpticalLensOption(cameraId = "tele", zoomRatio = 2.9f),
                    ),
                ),
            ),
        )

        val options = viewModel.uiState.value.availableZoomOptions
        assertEquals(listOf("1", "2", "3"), options.map(LensZoom::label))
        assertEquals("tele", options.first { it.value == 3f }.cameraId)
    }

    @Test
    fun logicalMultiCamera_usesCameraXZoomWithoutRebindingToPhysicalTelephoto() {
        val viewModel = createViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    activeCameraId = "logical-main",
                    logicalMultiCameraSupported = true,
                    opticalLensOptions = listOf(
                        OpticalLensOption(cameraId = "logical-main", zoomRatio = 1f),
                        OpticalLensOption(
                            cameraId = "physical-tele",
                            zoomRatio = 3f,
                            usePhysicalCameraId = true,
                        ),
                    ),
                ),
            ),
        )

        val telephoto = viewModel.uiState.value.availableZoomOptions.first { it.value == 3f }
        assertTrue(telephoto.usesLogicalZoom)
        assertNull(telephoto.cameraId)

        viewModel.onEvent(CameraUiEvent.LensZoomSelected(telephoto))
        assertEquals(3f, viewModel.uiState.value.zoomRatio)
    }

    @Test
    fun resetForViewfinderExit_clearsProfessionalStateAndReturnsToAuto() {
        val viewModel = createViewModel()
        viewModel.onEvent(
            CameraUiEvent.CameraCapabilitiesUpdated(
                CameraCapabilities(
                    manualExposureSupported = true,
                    isoRange = IntValueRange(min = 100, max = 1600),
                ),
            ),
        )
        viewModel.onEvent(CameraUiEvent.ModeSelected(CameraMode.Professional))
        viewModel.onEvent(CameraUiEvent.CaptureStyleSelected(CaptureStyle.Vintage))
        viewModel.onEvent(CameraUiEvent.ProIsoSelected(400))
        viewModel.onEvent(CameraUiEvent.ProControlSelected(ProControlType.Iso))

        viewModel.resetForViewfinderExit()

        val state = viewModel.uiState.value
        assertEquals(CameraMode.Auto, state.cameraMode)
        assertEquals(CaptureStyle.None, state.captureStyle)
        assertEquals(com.xaesthetic.app.domain.ProCameraSettings.Default, state.proCameraSettings)
        assertNull(state.activeProControl)
        assertTrue(state.previewHintState is PreviewHintUiState.Idle)
    }

    @Test
    fun functionTrayToggled_expandsAndCollapsesTray() {
        val viewModel = createViewModel()

        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        assertTrue(viewModel.uiState.value.isFunctionTrayExpanded)

        viewModel.onEvent(CameraUiEvent.FunctionTrayClosed)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun viewfinderTapped_closesTrayAndInlineOverlay() {
        val viewModel = createViewModel()

        viewModel.onEvent(CameraUiEvent.FunctionTrayToggled)
        viewModel.onEvent(CameraUiEvent.TrayTimerClicked)

        assertEquals(CameraOverlay.TimerPicker, viewModel.uiState.value.activeOverlay)

        viewModel.onEvent(CameraUiEvent.ViewfinderTapped)

        assertNull(viewModel.uiState.value.activeOverlay)
        assertFalse(viewModel.uiState.value.isFunctionTrayExpanded)
    }

    @Test
    fun cameraCapabilitiesUpdated_keepsIsoAndShutterInAuto() {
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()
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
        val viewModel = createViewModel()
        val readout = LiveCameraReadout(iso = 640, exposureTimeNs = 16_666_666L)

        viewModel.onEvent(CameraUiEvent.LiveCameraReadoutUpdated(readout))

        assertEquals(readout, viewModel.uiState.value.liveCameraReadout)
    }

    @Test
    fun onPhotoCaptured_updatesLastCapturedPhotoPath() {
        val viewModel = createViewModel()

        viewModel.onPhotoCaptured("/tmp/photo.jpg")

        assertEquals("/tmp/photo.jpg", viewModel.uiState.value.lastCapturedPhotoPath)
    }
}
