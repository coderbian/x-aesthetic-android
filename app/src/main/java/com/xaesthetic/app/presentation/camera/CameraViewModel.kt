package com.xaesthetic.app.presentation.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
            CameraUiEvent.FlipCameraClicked -> Unit
            is CameraUiEvent.ModeSelected -> {
                dismissOverlays()
                collapseTray()
                _uiState.update { it.copy(cameraMode = event.mode) }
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
                _uiState.update { it.copy(selectedZoom = event.zoom) }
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

    fun onPhotoCaptured(path: String) {
        _uiState.update { it.copy(lastCapturedPhotoPath = path) }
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
            val nextFlash = when (current.flashMode) {
                FlashMode.Off -> FlashMode.On
                FlashMode.On -> FlashMode.Auto
                FlashMode.Auto -> FlashMode.Off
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
}
