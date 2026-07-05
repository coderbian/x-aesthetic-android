package com.xaesthetic.app.presentation.camera

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CameraViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun onEvent(event: CameraUiEvent) {
        when (event) {
            CameraUiEvent.CloseClicked -> Unit
            CameraUiEvent.FlashClicked -> {
                _uiState.update { current ->
                    val nextFlash = when (current.flashMode) {
                        FlashMode.Off -> FlashMode.On
                        FlashMode.On -> FlashMode.Auto
                        FlashMode.Auto -> FlashMode.Off
                    }
                    current.copy(flashMode = nextFlash)
                }
            }
            CameraUiEvent.SettingsPanelToggled -> {
                _uiState.update { it.copy(isSettingsPanelExpanded = !it.isSettingsPanelExpanded) }
            }
            CameraUiEvent.GalleryClicked -> Unit
            CameraUiEvent.FlipCameraClicked -> Unit
            CameraUiEvent.AdvancedSettingsOpened -> {
                _uiState.update { it.copy(isAdvancedSettingsVisible = true) }
            }
            CameraUiEvent.AdvancedSettingsClosed -> {
                _uiState.update { it.copy(isAdvancedSettingsVisible = false) }
            }
            CameraUiEvent.CompositionPickerOpened -> {
                _uiState.update { it.copy(isCompositionPickerVisible = true) }
            }
            CameraUiEvent.CompositionPickerClosed -> {
                _uiState.update { it.copy(isCompositionPickerVisible = false) }
            }
            is CameraUiEvent.AspectRatioSelected -> {
                _uiState.update { it.copy(aspectRatio = event.aspectRatio) }
            }
            is CameraUiEvent.ZoomSelected -> {
                _uiState.update { it.copy(zoomLevel = event.zoomLevel) }
            }
            is CameraUiEvent.ModeSelected -> {
                _uiState.update { it.copy(cameraMode = event.mode) }
            }
            is CameraUiEvent.CompositionSelected -> {
                _uiState.update {
                    it.copy(
                        compositionGuide = event.guide,
                        isCompositionPickerVisible = false,
                    )
                }
            }
            is CameraUiEvent.HorizonGuideToggled -> {
                _uiState.update {
                    it.copy(guideToggles = it.guideToggles.copy(showHorizon = event.enabled))
                }
            }
            is CameraUiEvent.CompositionGuideToggled -> {
                _uiState.update {
                    it.copy(guideToggles = it.guideToggles.copy(showCompositionGuide = event.enabled))
                }
            }
            is CameraUiEvent.AiCoachToggled -> {
                _uiState.update {
                    it.copy(guideToggles = it.guideToggles.copy(showAiCoach = event.enabled))
                }
            }
            is CameraUiEvent.LocationToggled -> {
                _uiState.update { it.copy(saveLocationEnabled = event.enabled) }
            }
        }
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
}
