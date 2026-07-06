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
            CameraUiEvent.AspectRatioClicked -> {
                _uiState.update { current ->
                    val nextRatio = when (current.aspectRatio) {
                        AspectRatio.ThreeFour -> AspectRatio.OneOne
                        AspectRatio.OneOne -> AspectRatio.Full
                        AspectRatio.Full -> AspectRatio.ThreeFour
                    }
                    current.copy(aspectRatio = nextRatio)
                }
            }
            CameraUiEvent.GridToggled -> {
                _uiState.update { it.copy(gridEnabled = !it.gridEnabled) }
            }
            CameraUiEvent.AiCoachToggled -> {
                _uiState.update { it.copy(aiCoachEnabled = !it.aiCoachEnabled) }
            }
            CameraUiEvent.GalleryClicked -> Unit
            CameraUiEvent.FlipCameraClicked -> Unit
            is CameraUiEvent.ModeSelected -> {
                _uiState.update { it.copy(cameraMode = event.mode) }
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
