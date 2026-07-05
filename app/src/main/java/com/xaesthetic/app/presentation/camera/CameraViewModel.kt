package com.xaesthetic.app.presentation.camera

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CameraViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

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
