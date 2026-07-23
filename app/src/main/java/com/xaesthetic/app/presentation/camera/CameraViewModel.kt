package com.xaesthetic.app.presentation.camera

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xaesthetic.app.data.local.ApiKeyManager
import com.xaesthetic.app.data.remote.GeminiClient
import com.xaesthetic.app.data.remote.RemotePreviewHintDataSourceImpl
import com.xaesthetic.app.data.remote.PreviewHintRepositoryImpl
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.OpticalLensOption
import com.xaesthetic.app.domain.PreviewCompositionGuide
import com.xaesthetic.app.domain.ProCameraSettings
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode
import com.xaesthetic.app.service.analysis.PreviewHintCoordinator
import com.xaesthetic.app.service.image.PreviewHintPreprocessorImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs
import kotlin.math.round

class CameraViewModel(
    private val previewHintCoordinator: PreviewHintCoordinator,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var pendingCapture: (() -> Unit)? = null
    private var previewHintJob: Job? = null
    private var previewHintCooldownUntilMs: Long = 0L
    private var activeSnapshotRequestId: Int = 0

    fun onEvent(event: CameraUiEvent) {
        when (event) {
            CameraUiEvent.FlashClicked, CameraUiEvent.TrayFlashClicked -> cycleFlash()
            CameraUiEvent.HorizonClicked -> toggleHorizon()
            CameraUiEvent.TrayRatioClicked -> openInlineOverlay(CameraOverlay.RatioPicker)
            CameraUiEvent.GridToggled -> toggleGridQuick()
            CameraUiEvent.GridLongPressed, CameraUiEvent.TrayGridClicked -> openOverlay(CameraOverlay.GridSelector)
            CameraUiEvent.StyleClicked -> toggleCaptureStyle()
            CameraUiEvent.StyleLongPressed, CameraUiEvent.TrayStyleClicked -> openOverlay(CameraOverlay.StyleSelector)
            CameraUiEvent.AiCoachToggled, CameraUiEvent.TrayAiGuideClicked -> toggleAiCoach()
            CameraUiEvent.PreviewHintDismissed -> clearPreviewHint()
            CameraUiEvent.PreviewHintRejected -> clearPreviewHint()
            CameraUiEvent.PreviewHintApplyAll -> applyPreviewHintRecommendations()
            CameraUiEvent.TraySettingsClicked -> {
                collapseTray()
                openOverlay(CameraOverlay.CameraSettings)
            }
            CameraUiEvent.TrayTimerClicked -> openInlineOverlay(CameraOverlay.TimerPicker)
            CameraUiEvent.FunctionTrayToggled -> {
                _uiState.update { current ->
                    current.copy(
                        isFunctionTrayExpanded = !current.isFunctionTrayExpanded,
                        activeOverlay = null,
                        reopenFunctionTrayAfterOverlay = false,
                    )
                }
            }
            CameraUiEvent.FunctionTrayClosed -> collapseTray()
            CameraUiEvent.OverlayDismissed -> dismissOverlays()
            CameraUiEvent.ViewfinderTapped -> closeViewfinderChrome()
            CameraUiEvent.CountdownCancelled -> cancelCountdown()
            CameraUiEvent.GalleryClicked -> Unit
            CameraUiEvent.FlipCameraClicked -> switchCamera()
            CameraUiEvent.CameraHintDismissed -> _uiState.update { it.copy(cameraHint = null) }
            is CameraUiEvent.ModeSelected -> {
                dismissOverlays()
                collapseTray()
                _uiState.update { current ->
                    current.copy(
                        cameraMode = event.mode,
                        activeProControl = null,
                        cameraHint = if (
                            event.mode == CameraMode.Professional &&
                            !current.cameraCapabilities.anyProControlSupported
                        ) {
                            "Professional controls are limited on this device."
                        } else {
                            null
                        },
                    )
                }
            }
            is CameraUiEvent.AspectRatioSelected -> {
                _uiState.update { current ->
                    current.copy(
                        aspectRatio = event.aspectRatio,
                        activeOverlay = null,
                        isFunctionTrayExpanded = current.reopenFunctionTrayAfterOverlay,
                        reopenFunctionTrayAfterOverlay = false,
                    )
                }
            }
            is CameraUiEvent.CompositionGuideSelected -> {
                _uiState.update { it.copy(compositionGuide = event.guide) }
                dismissOverlays()
            }
            is CameraUiEvent.CaptureStyleSelected -> {
                clearPreviewHint()
                _uiState.update {
                    it.copy(
                        captureStyle = event.style,
                        activeOverlay = null,
                        reopenFunctionTrayAfterOverlay = false,
                    )
                }
            }
            is CameraUiEvent.LensZoomSelected -> {
                _uiState.update { current ->
                    if (event.zoom in current.availableZoomOptions) {
                        current.copy(
                            selectedZoom = event.zoom,
                            // A physical tele/ultra-wide lens already provides the requested
                            // field of view. Its own CameraX zoom must remain at 1x.
                            zoomRatio = if (
                                event.zoom.isOptical && !event.zoom.usesLogicalZoom
                            ) {
                                1f
                            } else {
                                event.zoom.value
                            },
                            cameraHint = null
                        )
                    } else {
                        current.copy(cameraHint = "This zoom level is not supported on this device.")
                    }
                }
            }
            is CameraUiEvent.ZoomRatioChanged -> {
                _uiState.update { current ->
                    val minZoom = current.cameraCapabilities.zoomRatioRange.min
                    val maxZoom = current.cameraCapabilities.zoomRatioRange.max
                    val clampedRatio = event.ratio.coerceIn(minZoom, maxZoom)
                    val matchingZoom = current.availableZoomOptions.firstOrNull {
                        kotlin.math.abs(it.value - clampedRatio) < 0.05f
                    } ?: current.selectedZoom
                    current.copy(
                        zoomRatio = clampedRatio,
                        selectedZoom = matchingZoom,
                        cameraHint = null
                    )
                }
            }
            is CameraUiEvent.TimerModeSelected -> {
                _uiState.update { current ->
                    current.copy(
                        timerMode = event.timerMode,
                        activeOverlay = null,
                        isFunctionTrayExpanded = current.reopenFunctionTrayAfterOverlay,
                        reopenFunctionTrayAfterOverlay = false,
                    )
                }
            }
            is CameraUiEvent.HorizonToggled -> {
                _uiState.update { it.copy(horizonEnabled = event.enabled) }
            }
            is CameraUiEvent.HorizonAngleChanged -> {
                _uiState.update { it.copy(horizonAngleDegrees = event.degrees) }
            }
            is CameraUiEvent.CameraCapabilitiesUpdated -> updateCapabilities(event.capabilities)
            is CameraUiEvent.LiveCameraReadoutUpdated -> updateLiveReadout(event.readout)
            is CameraUiEvent.ProIsoSelected -> updateProIso(event.iso)
            is CameraUiEvent.ProExposureTimeSelected -> updateProExposureTime(event.exposureTimeNs)
            is CameraUiEvent.ProWhiteBalanceSelected -> updateProWhiteBalance(event.mode)
            is CameraUiEvent.ProWhiteBalanceTemperatureSelected -> updateProWhiteBalanceTemperature(event.kelvin)
            is CameraUiEvent.ProExposureCompensationChanged -> updateProExposureCompensation(event.compensation)
            is CameraUiEvent.ProFocusModeSelected -> updateProFocusMode(event.mode)
            is CameraUiEvent.ProFocusDistanceChanged -> updateProFocusDistance(event.distance)
            is CameraUiEvent.ProControlSelected -> {
                _uiState.update { current ->
                    current.copy(
                        activeProControl = event.control,
                        activeOverlay = null,
                        isFunctionTrayExpanded = false,
                        reopenFunctionTrayAfterOverlay = false,
                    )
                }
            }
            is CameraUiEvent.FocusPointSelected -> {
                _uiState.update { current ->
                    if (
                        current.cameraCapabilities.multiFocusSupported &&
                        current.proCameraSettings.focusMode == ProFocusMode.Multi
                    ) {
                        current.copy(focusPoint = FocusPoint(event.x, event.y), cameraHint = null)
                    } else {
                        current.copy(cameraHint = "AF-M is not supported on this device.")
                    }
                }
            }
        }
    }

    fun requestPreviewHintFromCamera() {
        if (previewHintJob?.isActive == true) return
        if (System.currentTimeMillis() < previewHintCooldownUntilMs) return

        activeSnapshotRequestId += 1
        _uiState.update {
            it.copy(
                previewHintState = PreviewHintUiState.Requesting,
                previewSnapshotRequestId = activeSnapshotRequestId,
            )
        }
    }

    private fun toggleAiCoach() {
        val hintState = _uiState.value.previewHintState
        val isHintVisible = _uiState.value.aiCoachActive ||
            hintState is PreviewHintUiState.Error
        if (isHintVisible) {
            clearPreviewHint()
        } else {
            requestPreviewHintFromCamera()
        }
    }

    fun deliverPreviewSnapshot(
        imageFilePath: String,
        requestId: Int,
        topBar: Float = 0f,
        bottomBar: Float = 0f,
        bottomControls: Float = 0f,
        modeSelectorTop: Float = 0f
    ) {
        if (requestId != activeSnapshotRequestId) {
            deleteSnapshotFile(imageFilePath)
            return
        }

        previewHintJob?.cancel()
        previewHintJob = viewModelScope.launch {
            try {
                val result = previewHintCoordinator.requestHintWithPhases(
                    imageFilePath = imageFilePath,
                    metadata = currentPreviewHintMetadata(topBar, bottomBar, bottomControls, modeSelectorTop),
                    targetStyle = _uiState.value.captureStyle.takeUnless(CaptureStyle::isNone)?.displayName,
                ) { phase ->
                    when (phase) {
                        is com.xaesthetic.app.service.analysis.PreviewHintPhase.Success -> {
                            _uiState.update {
                                it.copy(previewHintState = PreviewHintUiState.Success(phase.result))
                            }
                        }
                        is com.xaesthetic.app.service.analysis.PreviewHintPhase.Error -> {
                            _uiState.update {
                                it.copy(previewHintState = PreviewHintUiState.Error(phase.message))
                            }
                        }
                        else -> Unit
                    }
                }
                _uiState.update {
                    it.copy(previewHintState = PreviewHintUiState.Success(result))
                }
                previewHintCooldownUntilMs = System.currentTimeMillis() + PREVIEW_HINT_COOLDOWN_MS
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        previewHintState = PreviewHintUiState.Error(
                            e.message ?: "Không thể lấy gợi ý AI.",
                        ),
                    )
                }
                previewHintCooldownUntilMs = System.currentTimeMillis() + PREVIEW_HINT_COOLDOWN_MS
            } finally {
                deleteSnapshotFile(imageFilePath)
            }
        }
    }

    fun onPreviewSnapshotFailed(message: String?, requestId: Int) {
        if (requestId != activeSnapshotRequestId) return
        _uiState.update {
            it.copy(
                previewHintState = PreviewHintUiState.Error(
                    message ?: "Không thể chụp khung hình preview.",
                ),
            )
        }
        previewHintCooldownUntilMs = System.currentTimeMillis() + PREVIEW_HINT_COOLDOWN_MS
    }

    fun clearPreviewHint() {
        previewHintJob?.cancel()
        previewHintJob = null
        previewHintCooldownUntilMs = 0L
        activeSnapshotRequestId = 0
        _uiState.update {
            it.copy(
                previewHintState = PreviewHintUiState.Idle,
                previewSnapshotRequestId = 0,
            )
        }
    }

    /**
     * The camera destination keeps its ViewModel while another destination is visible.
     * Reset transient professional state explicitly so every new viewfinder session starts in AUTO.
     */
    fun resetForViewfinderExit() {
        previewHintJob?.cancel()
        previewHintJob = null
        previewHintCooldownUntilMs = 0L
        activeSnapshotRequestId = 0
        cancelCountdown()
        _uiState.update { current ->
            current.copy(
                cameraMode = CameraMode.Auto,
                captureStyle = CaptureStyle.None,
                proCameraSettings = ProCameraSettings.Default,
                activeProControl = null,
                focusPoint = null,
                liveCameraReadout = LiveCameraReadout.Empty,
                previewHintState = PreviewHintUiState.Idle,
                previewSnapshotRequestId = 0,
                cameraHint = null,
            )
        }
    }

    private fun applyPreviewHintRecommendations() {
        val current = _uiState.value
        val result = (current.previewHintState as? PreviewHintUiState.Success)?.result ?: return
        val suggestion = result.professionalSettings

        if (current.cameraMode != CameraMode.Professional) {
            _uiState.update {
                it.copy(cameraHint = "Gợi ý thông số chỉ áp dụng trong chế độ PROFESSIONAL.")
            }
            return
        }
        if (suggestion == null) {
            _uiState.update { it.copy(cameraHint = "AI chưa đề xuất thông số để áp dụng.") }
            return
        }

        val capabilities = current.cameraCapabilities
        var settings = current.proCameraSettings
        var appliedCount = 0
        val suggestedWhiteBalanceMode = suggestion?.whiteBalanceMode
        val suggestedWhiteBalanceTemperature = suggestion?.whiteBalanceTemperatureKelvin

        if (capabilities.manualExposureSupported) {
            suggestion?.iso?.let { iso ->
                settings = settings.copy(iso = capabilities.isoRange?.clamp(iso) ?: iso)
                appliedCount += 1
            }
            suggestion?.exposureTimeNs?.let { exposureTimeNs ->
                settings = settings.copy(
                    exposureTimeNs = capabilities.exposureTimeRangeNs?.clamp(exposureTimeNs)
                        ?: exposureTimeNs,
                )
                appliedCount += 1
            }
        }

        suggestion?.exposureCompensation?.let { compensation ->
            capabilities.exposureCompensationRange?.let { range ->
                settings = settings.copy(exposureCompensation = range.clamp(compensation))
                appliedCount += 1
            }
        }

        when {
            suggestedWhiteBalanceTemperature != null &&
                capabilities.manualWhiteBalanceSupported -> {
                settings = settings.copy(
                    whiteBalanceMode = suggestedWhiteBalanceMode
                        ?.takeIf { it in capabilities.whiteBalanceModes }
                        ?: WhiteBalanceMode.Daylight,
                    whiteBalanceTemperatureKelvin = capabilities.whiteBalanceTemperatureRange
                        .clamp(suggestedWhiteBalanceTemperature),
                )
                appliedCount += 1
            }
            suggestedWhiteBalanceMode != null &&
                suggestedWhiteBalanceMode in capabilities.whiteBalanceModes -> {
                settings = settings.copy(
                    whiteBalanceMode = suggestedWhiteBalanceMode,
                    whiteBalanceTemperatureKelvin = null,
                )
                appliedCount += 1
            }
        }

        val recommendedGuide = result.recommendedCompositionGuide?.toCameraCompositionGuide()
        clearPreviewHint()
        _uiState.update {
            it.copy(
                proCameraSettings = settings.clampedTo(capabilities),
                compositionGuide = recommendedGuide ?: it.compositionGuide,
                activeProControl = null,
                cameraHint = if (appliedCount > 0) {
                    "Đã áp dụng $appliedCount thông số AI ở chế độ PROFESSIONAL."
                } else {
                    "Thiết bị không hỗ trợ các thông số AI đề xuất."
                },
            )
        }
    }

    fun onCaptureClicked(onReady: () -> Unit) {
        if (_uiState.value.isCapturing || _uiState.value.countdownRemaining != null) {
            return
        }
        dismissOverlays()
        collapseTray()

        val timerSeconds = _uiState.value.timerMode.seconds
        if (timerSeconds <= 0) {
            onReady()
            return
        }

        pendingCapture = onReady
        startCountdown(timerSeconds)
    }

    fun onCaptureCountdownTap() {
        if (_uiState.value.countdownRemaining != null) {
            cancelCountdown()
        }
    }

    fun onPhotoCaptured(
        path: String,
        metadata: CaptureMetadata = currentCaptureMetadata(),
    ) {
        clearPreviewHint()
        _uiState.update {
            it.copy(
                lastCapturedPhotoPath = path,
                lastCaptureMetadata = metadata,
            )
        }
    }

    fun currentCaptureMetadata(
        topBar: Float = 0f,
        bottomBar: Float = 0f,
        bottomControls: Float = 0f,
        modeSelectorTop: Float = 0f
    ): CaptureMetadata {
        val state = _uiState.value
        val proSettings = state.proCameraSettings.takeIf {
            state.cameraMode == CameraMode.Professional
        }
        return CaptureMetadata(
            captureMode = state.cameraMode.label,
            aspectRatio = state.aspectRatio.label,
            compositionGuide = state.compositionGuide?.name,
            timerSeconds = state.timerMode.seconds.takeIf { it > 0 },
            iso = proSettings?.iso,
            exposureTimeNs = proSettings?.exposureTimeNs,
            whiteBalanceMode = proSettings?.whiteBalanceMode?.name,
            whiteBalanceTemperatureKelvin = proSettings?.whiteBalanceTemperatureKelvin,
            exposureCompensation = proSettings?.exposureCompensation,
            focusMode = proSettings?.focusMode?.name,
            focusDistance = proSettings?.focusDistance,
            horizonAngleDegrees = state.horizonAngleDegrees.takeIf { state.horizonEnabled },
            lensZoom = state.selectedZoom.label,
            flashMode = state.flashMode.label,
            targetStyle = state.captureStyle.takeUnless(CaptureStyle::isNone)?.displayName,
            viewfinderTopBarHeightPx = topBar.takeIf { it > 0f },
            viewfinderBottomBarHeightPx = bottomBar.takeIf { it > 0f },
            viewfinderBottomControlsHeightPx = bottomControls.takeIf { it > 0f },
            viewfinderModeSelectorTopPx = modeSelectorTop.takeIf { it > 0f },
        )
    }

    fun currentPreviewHintMetadata(
        topBar: Float = 0f,
        bottomBar: Float = 0f,
        bottomControls: Float = 0f,
        modeSelectorTop: Float = 0f
    ): CaptureMetadata {
        val base = currentCaptureMetadata(topBar, bottomBar, bottomControls, modeSelectorTop)
        val readout = _uiState.value.liveCameraReadout
        return base.copy(
            iso = base.iso ?: readout.iso,
            exposureTimeNs = base.exposureTimeNs ?: readout.exposureTimeNs,
            exposureCompensation = base.exposureCompensation ?: readout.exposureCompensation,
        )
    }

    fun onPermissionChecked(granted: Boolean) {
        _uiState.update { current ->
            current.copy(
                hasPermission = granted,
                error = if (granted) {
                    current.error.takeUnless { it is CameraError.PermissionDenied }
                } else {
                    CameraError.PermissionDenied
                },
            )
        }
    }

    fun onCameraReady() {
        _uiState.update {
            it.copy(
                isCameraReady = true,
                error = it.error.takeUnless { error -> error is CameraError.CameraUnavailable },
            )
        }
    }

    fun onCameraStopped() {
        _uiState.update {
            it.copy(
                isCameraReady = false,
                liveCameraReadout = LiveCameraReadout.Empty,
            )
        }
    }

    fun onCameraUnavailable(message: String) {
        _uiState.update {
            it.copy(
                isCameraReady = false,
                error = CameraError.CameraUnavailable(message),
            )
        }
    }

    fun onCaptureStarted() {
        clearPreviewHint()
        _uiState.update {
            it.copy(
                isCapturing = true,
                error = it.error.takeUnless { error -> error is CameraError.CaptureFailed },
            )
        }
    }

    fun onCaptureSucceeded() {
        _uiState.update { it.copy(isCapturing = false) }
    }

    fun onCaptureFailed(message: String) {
        _uiState.update {
            it.copy(
                isCapturing = false,
                error = CameraError.CaptureFailed(message),
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun cycleFlash() {
        _uiState.update { current ->
            if (!current.cameraCapabilities.flashSupported) {
                return@update current.copy(
                    flashMode = FlashMode.Off,
                    cameraHint = "Flash is not supported on this device.",
                )
            }
            val nextFlash = when (current.flashMode) {
                FlashMode.Off -> FlashMode.Auto
                FlashMode.Auto -> FlashMode.On
                FlashMode.On -> FlashMode.Off
            }
            current.copy(flashMode = nextFlash)
        }
    }

    private fun toggleGridQuick() {
        _uiState.update { current ->
            val nextGuide = if (current.compositionGuide == null) {
                CompositionGuide.RuleOfThirds
            } else {
                null
            }
            current.copy(compositionGuide = nextGuide)
        }
    }

    private fun toggleCaptureStyle() {
        clearPreviewHint()
        _uiState.update { current ->
            current.copy(
                captureStyle = if (current.captureStyle.isNone) {
                    CaptureStyle.Natural
                } else {
                    CaptureStyle.None
                },
            )
        }
    }

    private fun toggleHorizon() {
        _uiState.update { it.copy(horizonEnabled = !it.horizonEnabled) }
    }

    private fun switchCamera() {
        _uiState.update { current ->
            val nextFacing = when (current.lensFacing) {
                CameraLensFacing.Back -> CameraLensFacing.Front
                CameraLensFacing.Front -> CameraLensFacing.Back
            }
            val supported = when (nextFacing) {
                CameraLensFacing.Back -> current.cameraCapabilities.backCameraSupported
                CameraLensFacing.Front -> current.cameraCapabilities.frontCameraSupported
            }
            if (supported) {
                current.copy(
                    lensFacing = nextFacing,
                    isCameraReady = false,
                    flashMode = FlashMode.Off,
                    selectedZoom = LensZoom.OneX,
                    zoomRatio = 1.0f,
                    cameraHint = null,
                )
            } else {
                current.copy(cameraHint = "This device does not have a ${nextFacing.name.lowercase()} camera.")
            }
        }
    }

    private fun updateCapabilities(capabilities: CameraCapabilities) {
        _uiState.update { current ->
            val availableZoomOptions = buildLensZoomOptions(capabilities)
            val selectedZoom = availableZoomOptions.firstOrNull {
                abs(it.value - current.selectedZoom.value) < ZOOM_MATCH_TOLERANCE
            } ?: LensZoom.OneX
            val zoomRatio = current.zoomRatio.coerceIn(capabilities.zoomRatioRange.min, capabilities.zoomRatioRange.max)
            current.copy(
                cameraCapabilities = capabilities,
                availableZoomOptions = availableZoomOptions,
                selectedZoom = selectedZoom,
                zoomRatio = zoomRatio,
                flashMode = if (capabilities.flashSupported) current.flashMode else FlashMode.Off,
                proCameraSettings = defaultProSettings(
                    current.proCameraSettings,
                    capabilities,
                ).clampedTo(capabilities),
                liveCameraReadout = LiveCameraReadout.Empty,
                cameraHint = current.cameraHint.takeUnless {
                    current.cameraMode == CameraMode.Professional &&
                        capabilities.anyProControlSupported
                },
            )
        }
    }

    private fun updateLiveReadout(readout: LiveCameraReadout) {
        _uiState.update { current ->
            if (current.liveCameraReadout == readout) {
                current
            } else {
                current.copy(liveCameraReadout = readout)
            }
        }
    }

    private fun updateProIso(iso: Int?) {
        _uiState.update { current ->
            if (!current.cameraCapabilities.manualExposureSupported) {
                current.copy(cameraHint = "Manual ISO is not supported on this device.")
            } else {
                val resolvedIso = when {
                    iso == null -> null
                    current.proCameraSettings.iso == null -> {
                        current.liveCameraReadout.iso
                            ?.let { current.cameraCapabilities.isoRange?.clamp(it) }
                            ?: iso.let { current.cameraCapabilities.isoRange?.clamp(it) }
                    }
                    else -> iso.let { current.cameraCapabilities.isoRange?.clamp(it) }
                }
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(iso = resolvedIso),
                    cameraHint = null,
                )
            }
        }
    }

    private fun updateProExposureTime(exposureTimeNs: Long?) {
        _uiState.update { current ->
            if (!current.cameraCapabilities.manualExposureSupported) {
                current.copy(cameraHint = "Manual shutter speed is not supported on this device.")
            } else {
                val resolvedExposure = when {
                    exposureTimeNs == null -> null
                    current.proCameraSettings.exposureTimeNs == null -> {
                        current.liveCameraReadout.exposureTimeNs
                            ?.let { current.cameraCapabilities.exposureTimeRangeNs?.clamp(it) }
                            ?: exposureTimeNs.let {
                                current.cameraCapabilities.exposureTimeRangeNs?.clamp(it)
                            }
                    }
                    else -> exposureTimeNs.let {
                        current.cameraCapabilities.exposureTimeRangeNs?.clamp(it)
                    }
                }
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        exposureTimeNs = resolvedExposure,
                    ),
                    cameraHint = null,
                )
            }
        }
    }

    private fun updateProWhiteBalance(mode: WhiteBalanceMode) {
        _uiState.update { current ->
            if (mode !in current.cameraCapabilities.whiteBalanceModes) {
                current.copy(cameraHint = "This white balance option is not supported on this device.")
            } else {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        whiteBalanceMode = mode,
                        whiteBalanceTemperatureKelvin = null,
                    ),
                    cameraHint = null,
                )
            }
        }
    }

    private fun updateProWhiteBalanceTemperature(kelvin: Int?) {
        _uiState.update { current ->
            if (kelvin == null) {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        whiteBalanceMode = WhiteBalanceMode.Auto,
                        whiteBalanceTemperatureKelvin = null,
                    ),
                    cameraHint = null,
                )
            } else if (!current.cameraCapabilities.manualWhiteBalanceSupported) {
                current.copy(cameraHint = "Manual white balance is not supported on this device.")
            } else {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        whiteBalanceMode = WhiteBalanceMode.Daylight,
                        whiteBalanceTemperatureKelvin = current.cameraCapabilities
                            .whiteBalanceTemperatureRange
                            .clamp(kelvin),
                    ),
                    cameraHint = null,
                )
            }
        }
    }

    private fun updateProExposureCompensation(compensation: Float) {
        _uiState.update { current ->
            val range = current.cameraCapabilities.exposureCompensationRange
            if (range == null) {
                current.copy(cameraHint = "Exposure compensation is not supported on this device.")
            } else {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        exposureCompensation = range.clamp(compensation),
                    ),
                    cameraHint = null,
                )
            }
        }
    }

    private fun updateProFocusMode(mode: ProFocusMode) {
        _uiState.update { current ->
            val supported = when (mode) {
                ProFocusMode.Continuous -> current.cameraCapabilities.continuousFocusSupported
                ProFocusMode.Multi -> current.cameraCapabilities.multiFocusSupported
                ProFocusMode.Manual -> current.cameraCapabilities.manualFocusSupported
            }
            if (supported) {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(focusMode = mode),
                    focusPoint = current.focusPoint.takeIf { mode == ProFocusMode.Multi },
                    cameraHint = null,
                )
            } else {
                current.copy(cameraHint = "This focus mode is not supported on this device.")
            }
        }
    }

    private fun updateProFocusDistance(distance: Float?) {
        _uiState.update { current ->
            if (!current.cameraCapabilities.manualFocusSupported) {
                current.copy(cameraHint = "Manual focus is not supported on this device.")
            } else {
                current.copy(
                    proCameraSettings = current.proCameraSettings.copy(
                        focusDistance = distance?.let {
                            current.cameraCapabilities.focusDistanceRange?.clamp(it)
                        },
                        focusMode = ProFocusMode.Manual,
                    ),
                    cameraHint = null,
                )
            }
        }
    }

    private fun openOverlay(overlay: CameraOverlay) {
        _uiState.update { current ->
            current.copy(
                activeOverlay = overlay,
                reopenFunctionTrayAfterOverlay = false,
            )
        }
    }

    private fun openInlineOverlay(overlay: CameraOverlay) {
        _uiState.update { current ->
            current.copy(
                activeOverlay = overlay,
                isFunctionTrayExpanded = false,
                reopenFunctionTrayAfterOverlay = true,
            )
        }
    }

    private fun dismissOverlays() {
        _uiState.update { it.copy(activeOverlay = null, reopenFunctionTrayAfterOverlay = false) }
    }

    private fun collapseTray() {
        _uiState.update { it.copy(isFunctionTrayExpanded = false, reopenFunctionTrayAfterOverlay = false) }
    }

    private fun closeViewfinderChrome() {
        _uiState.update {
            it.copy(
                activeOverlay = null,
                activeProControl = null,
                isFunctionTrayExpanded = false,
                reopenFunctionTrayAfterOverlay = false,
            )
        }
    }

    private fun startCountdown(seconds: Int) {
        countdownJob?.cancel()
        _uiState.update { it.copy(countdownRemaining = seconds) }
        countdownJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                if (remaining > 0) {
                    _uiState.update { it.copy(countdownRemaining = remaining) }
                }
            }
            _uiState.update { it.copy(countdownRemaining = null) }
            pendingCapture?.invoke()
            pendingCapture = null
        }
    }

    private fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        pendingCapture = null
        _uiState.update { it.copy(countdownRemaining = null) }
    }

    private fun defaultProSettings(
        current: ProCameraSettings,
        capabilities: CameraCapabilities,
    ): ProCameraSettings {
        return current.copy(
            exposureCompensation = capabilities.exposureCompensationRange
                ?.clamp(current.exposureCompensation)
                ?: 0f,
            focusDistance = current.focusDistance ?: capabilities.focusDistanceRange?.min,
        )
    }

    private fun deleteSnapshotFile(path: String) {
        runCatching { File(path).delete() }
    }

    companion object {
        const val PREVIEW_HINT_COOLDOWN_MS = 8_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as Application
                val apiKeyManager = ApiKeyManager(application)
                val geminiClient = GeminiClient(apiKeyManager)
                val coordinator = PreviewHintCoordinator(
                    preprocessor = PreviewHintPreprocessorImpl(application),
                    previewHintRepository = PreviewHintRepositoryImpl(
                        remote = RemotePreviewHintDataSourceImpl(geminiClient),
                    ),
                )
                CameraViewModel(previewHintCoordinator = coordinator)
            }
        }
    }
}

private fun buildLensZoomOptions(capabilities: CameraCapabilities): List<LensZoom> {
    fun closestOpticalLens(targetRatio: Float): OpticalLensOption? = capabilities.opticalLensOptions
        .minByOrNull { abs(it.zoomRatio - targetRatio) }
        ?.takeIf { abs(it.zoomRatio - targetRatio) / targetRatio <= OPTICAL_MATCH_TOLERANCE }

    fun standardOption(default: LensZoom): LensZoom {
        val opticalLens = closestOpticalLens(default.value)
        val usesLogicalZoom = capabilities.logicalMultiCameraSupported &&
            opticalLens?.usePhysicalCameraId == true
        return default.copy(
            cameraId = opticalLens?.cameraId?.takeUnless {
                it == capabilities.activeCameraId || usesLogicalZoom
            },
            isOptical = opticalLens != null,
            usePhysicalCameraId = opticalLens?.usePhysicalCameraId == true,
            usesLogicalZoom = usesLogicalZoom,
        )
    }

    val ultraWide = capabilities.opticalLensOptions
        .filter { it.zoomRatio < ULTRA_WIDE_MAX_RATIO }
        .map { lens ->
            val usesLogicalZoom = capabilities.logicalMultiCameraSupported && lens.usePhysicalCameraId
            LensZoom(
                label = lens.zoomRatio.toLensLabel(),
                value = lens.zoomRatio,
                cameraId = lens.cameraId.takeUnless { usesLogicalZoom },
                isOptical = true,
                usePhysicalCameraId = lens.usePhysicalCameraId,
                usesLogicalZoom = usesLogicalZoom,
            )
        }
    val standard = LensZoom.defaultOptions.map(::standardOption)
    val specialOptical = capabilities.opticalLensOptions
        .filter { lens ->
            lens.zoomRatio >= ULTRA_WIDE_MAX_RATIO &&
                standard.none { option ->
                    abs(option.value - lens.zoomRatio) / option.value <= OPTICAL_MATCH_TOLERANCE
                }
        }
        .map { lens ->
            val usesLogicalZoom = capabilities.logicalMultiCameraSupported && lens.usePhysicalCameraId
            LensZoom(
                label = lens.zoomRatio.toLensLabel(),
                value = lens.zoomRatio,
                cameraId = lens.cameraId.takeUnless { usesLogicalZoom },
                isOptical = true,
                usePhysicalCameraId = lens.usePhysicalCameraId,
                usesLogicalZoom = usesLogicalZoom,
            )
        }

    return (ultraWide + standard + specialOptical)
        .distinctBy { it.cameraId ?: it.value }
        .sortedBy { it.value }
}

private fun Float.toLensLabel(): String {
    val roundedToTenth = round(this * 10f) / 10f
    return if (abs(roundedToTenth - roundedToTenth.toInt()) < 0.01f) {
        roundedToTenth.toInt().toString()
    } else {
        "%.1f".format(java.util.Locale.US, roundedToTenth)
    }
}

private const val ULTRA_WIDE_MAX_RATIO = 0.85f
private const val OPTICAL_MATCH_TOLERANCE = 0.16f
private const val ZOOM_MATCH_TOLERANCE = 0.08f

private fun PreviewCompositionGuide.toCameraCompositionGuide(): CompositionGuide = when (this) {
    PreviewCompositionGuide.RULE_OF_THIRDS -> CompositionGuide.RuleOfThirds
    PreviewCompositionGuide.DIAGONAL -> CompositionGuide.Diagonal
    PreviewCompositionGuide.TRIANGLE -> CompositionGuide.Triangle
    PreviewCompositionGuide.L_SHAPE -> CompositionGuide.LShape
    PreviewCompositionGuide.RADIAL -> CompositionGuide.Radial
    PreviewCompositionGuide.CIRCLE -> CompositionGuide.Circle
    PreviewCompositionGuide.CENTERED -> CompositionGuide.Centered
}
