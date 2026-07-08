package com.xaesthetic.app.presentation.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.LiveCameraReadout
import com.xaesthetic.app.domain.ProCameraSettings
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CameraViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var pendingCapture: (() -> Unit)? = null

    fun onEvent(event: CameraUiEvent) {
        when (event) {
            CameraUiEvent.FlashClicked, CameraUiEvent.TrayFlashClicked -> cycleFlash()
            CameraUiEvent.HorizonClicked -> toggleHorizon()
            CameraUiEvent.TrayRatioClicked -> openInlineOverlay(CameraOverlay.RatioPicker)
            CameraUiEvent.GridToggled -> toggleGridQuick()
            CameraUiEvent.GridLongPressed, CameraUiEvent.TrayGridClicked -> openOverlay(CameraOverlay.GridSelector)
            CameraUiEvent.AiCoachToggled -> toggleAiCoachQuick()
            CameraUiEvent.TrayAiGuideClicked -> toggleAiCoachQuick()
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
                _uiState.update {
                    it.copy(
                        compositionGuide = event.guide,
                        aiCoachEnabled = it.aiCoachEnabled,
                    )
                }
                dismissOverlays()
            }
            is CameraUiEvent.LensZoomSelected -> {
                _uiState.update { current ->
                    if (event.zoom in current.availableZoomOptions) {
                        current.copy(selectedZoom = event.zoom, cameraHint = null)
                    } else {
                        current.copy(cameraHint = "This zoom level is not supported on this device.")
                    }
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
        _uiState.update {
            it.copy(
                lastCapturedPhotoPath = path,
                lastCaptureMetadata = metadata,
            )
        }
    }

    fun currentCaptureMetadata(): CaptureMetadata {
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

    fun onCameraUnavailable(message: String) {
        _uiState.update {
            it.copy(
                isCameraReady = false,
                error = CameraError.CameraUnavailable(message),
            )
        }
    }

    fun onCaptureStarted() {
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

    private fun toggleAiCoachQuick() {
        _uiState.update { current ->
            current.copy(aiCoachEnabled = !current.aiCoachEnabled)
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
                    availableZoomOptions = listOf(LensZoom.OneX),
                    cameraHint = null,
                )
            } else {
                current.copy(cameraHint = "This device does not have a ${nextFacing.name.lowercase()} camera.")
            }
        }
    }

    private fun updateCapabilities(capabilities: CameraCapabilities) {
        _uiState.update { current ->
            val availableZoomOptions = LensZoom.entries
                .filter { capabilities.zoomRatioRange.max >= it.value }
                .ifEmpty { listOf(LensZoom.OneX) }
            val selectedZoom = current.selectedZoom.takeIf { it in availableZoomOptions }
                ?: availableZoomOptions.first()
            current.copy(
                cameraCapabilities = capabilities,
                availableZoomOptions = availableZoomOptions,
                selectedZoom = selectedZoom,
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
}
